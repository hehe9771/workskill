/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.common.degrade;

import cn.hutool.core.util.StrUtil;
import jakarta.annotation.Resource;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;
import vip.ql.common.exception.CommonException;
import vip.ql.common.util.ClientRequestInfoUtil;
import vip.ql.common.util.CommonServletUtil;

import java.time.Duration;
import java.util.Locale;
import java.util.UUID;

/**
 * 按用户把签到、提现、登录的频率记到 Redis，多实例共用同一份计数。
 * 已在惩罚期内的请求直接拒绝，不再把 90 秒顺延。
 */
@Component
public class UserActionRateLimiter {

    private static final String KEY_PREFIX = "Degrade:UserAction:";

    @Resource
    private StringRedisTemplate stringRedisTemplate;

    @Resource
    private QlDegradeProperties degradeProperties;

    public void checkSignIn(String userId) {
        admit(UserActionRatePolicy.Kind.SIGN_IN, "c:" + required(userId), currentIp());
    }

    /** 会员提现和角色门户提现共用会员用户编号。 */
    public void checkWithdraw(String userId) {
        admit(UserActionRatePolicy.Kind.WITHDRAW, "c:" + required(userId), currentIp());
    }

    public void checkSupplierWithdraw(String supplierId) {
        admit(UserActionRatePolicy.Kind.WITHDRAW, "s:" + required(supplierId), currentIp());
    }

    public void checkLogin(String clientType, String account) {
        if (StrUtil.isBlank(account)) {
            return;
        }
        String identity = StrUtil.trim(account).toLowerCase(Locale.ROOT);
        if (identity.length() > 128) {
            identity = identity.substring(0, 128);
        }
        String type = StrUtil.blankToDefault(clientType, "u");
        admit(UserActionRatePolicy.Kind.LOGIN, type + ":" + identity, currentIp());
    }

    private void admit(UserActionRatePolicy.Kind kind, String userKey, String ip) {
        if (degradeProperties.getUserActionLockSeconds() <= 0) {
            return;
        }
        String key = KEY_PREFIX + kind.name() + ":" + userKey;
        String mutexKey = key + ":mutex";
        String token = UUID.randomUUID().toString();
        if (!acquire(mutexKey, token)) {
            throw new CommonException("当前访问人数较多，请稍后再试");
        }
        try {
            long now = System.currentTimeMillis();
            UserActionRateState state = UserActionRateState.decode(stringRedisTemplate.opsForValue().get(key));
            boolean alreadyPenalized = state.getPenaltyUntilMillis() > now;
            String message = UserActionRatePolicy.inspect(state, kind, ip, now, degradeProperties);
            if (!alreadyPenalized) {
                int ttl = Math.max(120, degradeProperties.getUserActionLockSeconds() + 30);
                stringRedisTemplate.opsForValue().set(key, state.encode(), Duration.ofSeconds(ttl));
            }
            if (message != null) {
                throw new CommonException(message);
            }
        } finally {
            release(mutexKey, token);
        }
    }

    private boolean acquire(String mutexKey, String token) {
        for (int i = 0; i < 8; i++) {
            Boolean locked = stringRedisTemplate.opsForValue()
                    .setIfAbsent(mutexKey, token, Duration.ofSeconds(3));
            if (Boolean.TRUE.equals(locked)) {
                return true;
            }
            try {
                Thread.sleep(25L);
            } catch (InterruptedException ex) {
                Thread.currentThread().interrupt();
                return false;
            }
        }
        return false;
    }

    private void release(String mutexKey, String token) {
        String current = stringRedisTemplate.opsForValue().get(mutexKey);
        if (token.equals(current)) {
            stringRedisTemplate.delete(mutexKey);
        }
    }

    private static String required(String userId) {
        String value = StrUtil.trim(userId);
        if (StrUtil.isBlank(value)) {
            throw new CommonException("当前访问人数较多，请稍后再试");
        }
        return value;
    }

    private static String currentIp() {
        if (!CommonServletUtil.isWeb()) {
            return "unknown";
        }
        return StrUtil.blankToDefault(ClientRequestInfoUtil.clientIp(CommonServletUtil.getRequest()), "unknown");
    }
}
