/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.common.cache;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.map.MapUtil;
import cn.hutool.core.util.StrUtil;
import jakarta.annotation.Resource;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * 通用Redis缓存操作器
 *
 * @author xuyuxiang
 **/
@Component
public class CommonCacheOperator {

    /** 所有缓存Key的前缀 */
    private static final String CACHE_KEY_PREFIX = "Cache:";

    private static final DefaultRedisScript<Long> REMOVE_IF_VALUE = new DefaultRedisScript<>(
            "if redis.call('get', KEYS[1]) == ARGV[1] then return redis.call('del', KEYS[1]) else return 0 end",
            Long.class);

    @Resource
    private RedisTemplate<String, Object> redisTemplate;

    /**
     * 无过期写入，key 会自动加 Cache: 前缀。
     */
    public void put(String key, Object value) {
        redisTemplate.boundValueOps(CACHE_KEY_PREFIX + key).set(value);
    }

    /**
     * 带秒级过期的写入。
     */
    public void put(String key, Object value, long timeoutSeconds) {
        redisTemplate.boundValueOps(CACHE_KEY_PREFIX + key).set(value, timeoutSeconds, TimeUnit.SECONDS);
    }

    public Object get(String key) {
        return redisTemplate.boundValueOps(CACHE_KEY_PREFIX + key).get();
    }

    /** 仅当 key 不存在时写入。抢到返回 true。 */
    public boolean putIfAbsent(String key, String value, long timeoutSeconds) {
        Boolean locked = redisTemplate.opsForValue()
                .setIfAbsent(CACHE_KEY_PREFIX + key, value, timeoutSeconds, TimeUnit.SECONDS);
        return Boolean.TRUE.equals(locked);
    }

    /** 值仍是本次写入的内容才删除，避免清掉别人刚抢到的锁。 */
    public void removeIfValue(String key, String value) {
        if (StrUtil.hasBlank(key, value)) {
            return;
        }
        redisTemplate.execute(REMOVE_IF_VALUE, List.of(CACHE_KEY_PREFIX + key), value);
    }

    /**
     * 批量删，入参是业务 key，内部再拼 Cache: 前缀。
     */
    public void remove(String... key) {
        ArrayList<String> keys = CollectionUtil.toList(key);
        List<String> withPrefixKeys = keys.stream().map(i -> CACHE_KEY_PREFIX + i).collect(Collectors.toList());
        redisTemplate.delete(withPrefixKeys);
    }

    public Collection<String> getAllKeys() {
        Set<String> keys = redisTemplate.keys(CACHE_KEY_PREFIX + "*");
        // 去掉缓存key的common prefix前缀
        return keys.stream().map(key -> StrUtil.removePrefix(key, CACHE_KEY_PREFIX)).collect(Collectors.toSet());
    }

    public Collection<Object> getAllValues() {
        Set<String> keys = redisTemplate.keys(CACHE_KEY_PREFIX + "*");
        return redisTemplate.opsForValue().multiGet(keys);
    }

    public Map<String, Object> getAllKeyValues() {
        Collection<String> allKeys = this.getAllKeys();
        HashMap<String, Object> results = MapUtil.newHashMap();
        for (String key : allKeys) {
            results.put(key, this.get(key));
        }
        return results;
    }

    /**
     * 按通配符批量删，例如 dev-config:TEN:*。
     */
    public void removeBatch(String pattern) {
        Set<String> keys = redisTemplate.keys(CACHE_KEY_PREFIX + pattern);
        redisTemplate.delete(keys);
    }
}
