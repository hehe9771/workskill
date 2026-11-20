/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.client.modular.user.service.impl;

import cn.hutool.captcha.CaptchaUtil;
import cn.hutool.captcha.CircleCaptcha;
import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollStreamUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.convert.Convert;
import cn.hutool.core.date.DateTime;
import cn.hutool.core.img.ImgUtil;
import cn.hutool.core.io.FileUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.PhoneUtil;
import cn.hutool.core.util.RandomUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.toolkit.IdWorker;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.ObjectProvider;
import vip.ql.legacy.sync.member.LegacyMemberRegisterSync;
import vip.ql.legacy.sync.member.persist.LegacyMemberRecorder;
import org.dromara.trans.service.impl.TransService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import vip.ql.ten.core.context.TenContextHolder;
import vip.ql.actionlog.api.param.ActionLogRecordParam;
import vip.ql.actionlog.feign.ActionLogFeign;
import vip.ql.actionlog.modular.log.enums.ActionLogResultEnum;
import vip.ql.actionlog.modular.log.enums.ActionLogTypeEnum;
import vip.ql.auth.core.enums.ClientUserStatusEnum;
import vip.ql.auth.core.pojo.ClientLoginUser;
import vip.ql.auth.core.util.StpClientUtil;
import vip.ql.biz.api.MemberUserExtApi;
import vip.ql.client.core.enums.ClientYesOrNoEnum;
import vip.ql.client.core.util.ClientEmailFormatUtl;
import vip.ql.client.core.util.ClientPasswordUtl;
import vip.ql.client.modular.user.entity.ClientUser;
import vip.ql.client.modular.user.entity.ClientUserExt;
import vip.ql.client.modular.user.enums.ClientUpdatePasswordValidTypeEnum;
import vip.ql.client.modular.user.enums.ClientUserSourceFromTypeEnum;
import vip.ql.client.modular.user.mapper.ClientUserMapper;
import vip.ql.client.modular.user.param.*;
import vip.ql.client.modular.user.result.ClientUserPicValidCodeResult;
import vip.ql.client.modular.user.service.ClientUserCidAllocator;
import vip.ql.client.modular.user.service.ClientUserExtService;
import vip.ql.client.modular.user.service.ClientUserPasswordService;
import vip.ql.client.modular.user.service.ClientUserService;
import vip.ql.common.cache.CommonCacheOperator;
import vip.ql.common.enums.CommonGenderEnum;
import vip.ql.common.enums.CommonSortOrderEnum;
import vip.ql.common.exception.CommonException;
import vip.ql.common.page.CommonPageRequest;
import vip.ql.common.util.*;
import vip.ql.dev.api.DevConfigApi;
import vip.ql.dev.api.DevEmailApi;
import vip.ql.dev.api.DevSmsApi;

import java.awt.image.BufferedImage;
import java.io.IOException;
import java.util.List;
import java.util.Objects;

/**
 * C端用户Service接口实现类
 *
 * @author xuyuxiang
 **/
@Service
@Slf4j
public class ClientUserServiceImpl extends ServiceImpl<ClientUserMapper, ClientUser> implements ClientUserService {

    /** C端验证码失效时间（适用图片验证码和短信验证码，单位：分钟，默认5分钟有效） */
    private static final String QL_SYS_DEFAULT_CAPTCHA_EXPIRED_DURATION_FOR_C_KEY = "QL_SYS_DEFAULT_CAPTCHA_EXPIRED_DURATION_FOR_C";

    /** C端重置密码验证码短信消息模板 */
    private static final String QL_SMS_TEMPLATE_VALID_CODE_RESET_PASSWORD_FOR_C_KEY = "QL_SMS_TEMPLATE_VALID_CODE_RESET_PASSWORD_FOR_C";

    /** C端重置密码验证码邮件消息模板 */
    private static final String QL_EMAIL_TEMPLATE_VALID_CODE_RESET_PASSWORD_FOR_C_KEY = "QL_EMAIL_TEMPLATE_VALID_CODE_RESET_PASSWORD_FOR_C";

    /** C端修改密码验证码短信消息模板 */
    private static final String QL_SMS_TEMPLATE_VALID_CODE_UPDATE_PASSWORD_FOR_C_KEY = "QL_SMS_TEMPLATE_VALID_CODE_UPDATE_PASSWORD_FOR_C";

    /** C端修改密码验证码邮件消息模板 */
    private static final String QL_EMAIL_TEMPLATE_VALID_CODE_UPDATE_PASSWORD_FOR_C_KEY = "QL_EMAIL_TEMPLATE_VALID_CODE_UPDATE_PASSWORD_FOR_C";

    /** C端重置密码成功短信消息模板 */
    private static final String QL_SMS_TEMPLATE_NOTICE_PASSWORD_RESET_SUCCESS_FOR_C_KEY = "QL_SMS_TEMPLATE_NOTICE_PASSWORD_RESET_SUCCESS_FOR_C";

    /** C端重置密码成功邮件消息模板 */
    private static final String QL_EMAIL_TEMPLATE_NOTICE_PASSWORD_RESET_SUCCESS_FOR_C_KEY = "QL_EMAIL_TEMPLATE_NOTICE_PASSWORD_RESET_SUCCESS_FOR_C";

    /** C端密码即将到期短信消息模板 */
    private static final String QL_SMS_TEMPLATE_NOTICE_PASSWORD_EXPIRED_FOR_C_KEY = "QL_SMS_TEMPLATE_NOTICE_PASSWORD_EXPIRED_FOR_C";

    /** C端密码即将到期邮件消息模板 */
    private static final String QL_EMAIL_TEMPLATE_NOTICE_PASSWORD_EXPIRED_FOR_C_KEY = "QL_EMAIL_TEMPLATE_NOTICE_PASSWORD_EXPIRED_FOR_C";

    /** C端绑定手机验证码短信消息模板 */
    private static final String QL_SMS_TEMPLATE_VALID_CODE_BINDING_PHONE_FOR_C_KEY = "QL_SMS_TEMPLATE_VALID_CODE_BINDING_PHONE_FOR_C";

    /** C端绑定邮箱验证码邮件消息模板 */
    private static final String QL_EMAIL_TEMPLATE_VALID_CODE_BINDING_EMAIL_FOR_C_KEY = "QL_EMAIL_TEMPLATE_VALID_CODE_BINDING_EMAIL_FOR_C";

    /** C端修改绑定手机验证码短信消息模板 */
    private static final String QL_SMS_TEMPLATE_VALID_CODE_UPDATE_BINDING_PHONE_FOR_C_KEY = "QL_SMS_TEMPLATE_VALID_CODE_UPDATE_BINDING_PHONE_FOR_C";

    /** C端修改绑定邮箱验证码邮件消息模板 */
    private static final String QL_EMAIL_TEMPLATE_VALID_CODE_UPDATE_BINDING_EMAIL_FOR_C_KEY = "QL_EMAIL_TEMPLATE_VALID_CODE_UPDATE_BINDING_EMAIL_FOR_C";

    /** C端注册账号成功短信消息模板 */
    private static final String QL_SMS_TEMPLATE_NOTICE_REGISTER_SUCCESS_FOR_C_KEY = "QL_SMS_TEMPLATE_NOTICE_REGISTER_SUCCESS_FOR_C";

    /** C端注册账号成功邮件消息模板 */
    private static final String QL_EMAIL_TEMPLATE_NOTICE_REGISTER_SUCCESS_FOR_C_KEY = "QL_EMAIL_TEMPLATE_NOTICE_REGISTER_SUCCESS_FOR_C";

    /** C端注册后是否需要绑定手机号 */
    private static final String QL_SYS_DEFAULT_REGISTER_NEED_BIND_PHONE_FOR_C_KEY = "QL_SYS_DEFAULT_REGISTER_NEED_BIND_PHONE_FOR_C";

    /** C端注册后是否需要绑定邮箱 */
    private static final String QL_SYS_DEFAULT_REGISTER_NEED_BIND_EMAIL_FOR_C_KEY = "QL_SYS_DEFAULT_REGISTER_NEED_BIND_EMAIL_FOR_C";

    /** 验证码缓存前缀 */
    private static final String USER_VALID_CODE_CACHE_KEY = "user-validCode:";

    @Resource
    private CommonCacheOperator commonCacheOperator;

    @Resource
    private DevSmsApi devSmsApi;

    @Resource
    private TransService transService;

    @Resource
    private DevEmailApi devEmailApi;

    @Resource
    private DevConfigApi devConfigApi;

    @Resource
    private ClientUserExtService clientUserExtService;

    @Resource
    private ClientUserCidAllocator clientUserCidAllocator;

    @Resource
    private ClientUserPasswordService clientUserPasswordService;

    @Resource
    private MemberUserExtApi memberUserExtApi;

    @Resource
    private ActionLogFeign actionLogFeign;

    @Resource
    private ObjectProvider<LegacyMemberRecorder> legacyMemberRecorderProvider;

    /** 按 id 查登录用户，做字典翻译后拷成 ClientLoginUser。 */
    @Override
    public ClientLoginUser getUserById(String id) {
        ClientUser clientUser = this.getById(parseId(id));
        if(ObjectUtil.isNotEmpty(clientUser)) {
            return toLoginUser(clientUser);
        }
        return null;
    }

    /** 按账号查登录用户，没有返回 null。 */
    @Override
    public ClientLoginUser getUserByAccount(String account) {
        ClientUser clientUser = this.getOne(new LambdaQueryWrapper<ClientUser>().eq(ClientUser::getAccount, account));
        if(ObjectUtil.isNotEmpty(clientUser)) {
            return toLoginUser(clientUser);
        }
        return null;
    }

    /**
     * 按手机号查登录用户。新数据 phone 列是 SM4 密文；历史数据大量是明文，
     * 还有账号等于手机号但 phone 列为空的。只查密文会漏掉已有用户，登录时再去新建就会撞账号。
     */
    @Override
    public ClientLoginUser getUserByPhone(String phone) {
        if (StrUtil.isBlank(phone)) {
            return null;
        }
        String encrypted = CommonCryptogramUtil.doSm4CbcEncrypt(phone);
        ClientUser clientUser = findSingleUser(new LambdaQueryWrapper<ClientUser>().eq(ClientUser::getPhone, encrypted));
        if (clientUser == null) {
            clientUser = findSingleUser(new LambdaQueryWrapper<ClientUser>().eq(ClientUser::getPhone, phone));
        }
        if (clientUser == null) {
            clientUser = findSingleUser(new LambdaQueryWrapper<ClientUser>().eq(ClientUser::getAccount, phone));
        }
        if (ObjectUtil.isNotEmpty(clientUser)) {
            return toLoginUser(clientUser);
        }
        return null;
    }

    /** 最多命中一条；多条说明手机号数据重复，不能随便登录其中一个。 */
    private ClientUser findSingleUser(LambdaQueryWrapper<ClientUser> wrapper) {
        List<ClientUser> matched = this.list(wrapper.last("LIMIT 2"));
        if (matched.isEmpty()) {
            return null;
        }
        if (matched.size() > 1) {
            throw new CommonException("手机号码对应多个用户，请联系管理员");
        }
        return matched.get(0);
    }

    /** 按邮箱查登录用户。 */
    @Override
    public ClientLoginUser getUserByEmail(String email) {
        ClientUser clientUser = this.getOne(new LambdaQueryWrapper<ClientUser>().eq(ClientUser::getEmail, email));
        if(ObjectUtil.isNotEmpty(clientUser)) {
            return toLoginUser(clientUser);
        }
        return null;
    }

    /** 字典翻译可能走 JSON 拷贝，先取出密码再拷到登录对象。 */
    private ClientLoginUser toLoginUser(ClientUser clientUser) {
        String password = clientUser.getPassword();
        transService.transOne(clientUser);
        ClientLoginUser loginUser = BeanUtil.copyProperties(clientUser, ClientLoginUser.class);
        loginUser.setPassword(password);
        return loginUser;
    }

    @Override
    public Page<ClientUser> page(ClientUserPageParam clientUserPageParam) {
        QueryWrapper<ClientUser> queryWrapper = new QueryWrapper<ClientUser>().checkSqlInjection();
        if(ObjectUtil.isNotEmpty(clientUserPageParam.getSearchKey())) {
            queryWrapper.lambda().and(q -> q.like(ClientUser::getName, clientUserPageParam.getSearchKey())
                    .or().like(ClientUser::getAccount, clientUserPageParam.getSearchKey()));
        }
        if(ObjectUtil.isAllNotEmpty(clientUserPageParam.getSortField(), clientUserPageParam.getSortOrder())) {
            CommonSortOrderEnum.validate(clientUserPageParam.getSortOrder());
            queryWrapper.orderBy(true, clientUserPageParam.getSortOrder().equals(CommonSortOrderEnum.ASC.getValue()),
                    StrUtil.toUnderlineCase(clientUserPageParam.getSortField()));
        } else {
            queryWrapper.lambda().orderByAsc(ClientUser::getSortCode);
        }
        return this.page(CommonPageRequest.defaultPage(), queryWrapper);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public ClientUser add(ClientUserAddParam clientUserAddParam, String sourceFromType) {
        checkParam(clientUserAddParam);
        ClientUser clientUser = BeanUtil.toBean(clientUserAddParam, ClientUser.class);
        if(ObjectUtil.isEmpty(clientUser.getAvatar())) {
            // 设置默认头像
            clientUser.setAvatar(CommonAvatarUtil.generateImg(clientUser.getName()));
        }
        if(ObjectUtil.isNotEmpty(clientUser.getPassword())) {
            // 设置传入的密码；未传则不设默认密码，由用户在C端首次设置登录密码
            clientUser.setPassword(CommonCryptogramUtil.doHashValue(clientUser.getPassword()));
        }
        // 设置状态
        clientUser.setUserStatus(ClientUserStatusEnum.ENABLE.getValue());
        // 分配对外用户编号 CID
        clientUser.setCid(clientUserCidAllocator.nextCid());
        if (StrUtil.isBlank(clientUser.getTenantId())) {
            clientUser.setTenantId(StrUtil.blankToDefault(TenContextHolder.get(), "-1"));
        }
        // 保存用户
        this.save(clientUser);
        // 插入扩展信息
        clientUserExtService.createExtInfo(clientUser.getId(), sourceFromType);
        // 初始化商城会员扩展
        try {
            memberUserExtApi.initOnRegister(String.valueOf(clientUser.getId()), clientUser.getTenantId());
        } catch (Exception ex) {
            log.warn("init member_user_ext failed, userId={}", clientUser.getId(), ex);
        }
        return clientUser;
    }

    private void checkParam(ClientUserAddParam clientUserAddParam) {
        if (this.count(new LambdaQueryWrapper<ClientUser>()
                .eq(ClientUser::getAccount, clientUserAddParam.getAccount())) > 0) {
            throw new CommonException("存在重复的账号，账号为：{}", clientUserAddParam.getAccount());
        }
        if(ObjectUtil.isNotEmpty(clientUserAddParam.getPhone())) {
            if(!PhoneUtil.isMobile(clientUserAddParam.getPhone())) {
                throw new CommonException("手机号码：{}格式错误", clientUserAddParam.getPhone());
            }
            if (this.count(new LambdaQueryWrapper<ClientUser>()
                    .eq(ClientUser::getPhone, CommonCryptogramUtil.doSm4CbcEncrypt(clientUserAddParam.getPhone()))) > 0) {
                throw new CommonException("存在重复的手机号，手机号为：{}", clientUserAddParam.getPhone());
            }
        }
        if(ObjectUtil.isNotEmpty(clientUserAddParam.getEmail())) {
            if(CommonEmailUtil.isNotEmail(clientUserAddParam.getEmail())) {
                throw new CommonException("邮箱：{}格式错误", clientUserAddParam.getEmail());
            }
            if (this.count(new LambdaQueryWrapper<ClientUser>()
                    .eq(ClientUser::getEmail, clientUserAddParam.getEmail())) > 0) {
                throw new CommonException("存在重复的邮箱，邮箱为：{}", clientUserAddParam.getEmail());
            }
        }
    }

    @Override
    public void edit(ClientUserEditParam clientUserEditParam) {
        ClientUser clientUser = this.queryEntity(clientUserEditParam.getId());
        checkParam(clientUserEditParam);
        BeanUtil.copyProperties(clientUserEditParam, clientUser);
        this.updateById(clientUser);
    }

    private void checkParam(ClientUserEditParam clientUserEditParam) {
        if (this.count(new LambdaQueryWrapper<ClientUser>()
                .eq(ClientUser::getAccount, clientUserEditParam.getAccount())
                .ne(ClientUser::getId, clientUserEditParam.getId())) > 0) {
            throw new CommonException("存在重复的账号，账号为：{}", clientUserEditParam.getAccount());
        }
        if(ObjectUtil.isNotEmpty(clientUserEditParam.getPhone())) {
            if(!PhoneUtil.isMobile(clientUserEditParam.getPhone())) {
                throw new CommonException("手机号码：{}格式错误", clientUserEditParam.getPhone());
            }
            if (this.count(new LambdaQueryWrapper<ClientUser>()
                    .eq(ClientUser::getPhone, CommonCryptogramUtil.doSm4CbcEncrypt(clientUserEditParam.getPhone()))
                    .ne(ClientUser::getId, clientUserEditParam.getId())) > 0) {
                throw new CommonException("存在重复的手机号，手机号为：{}", clientUserEditParam.getPhone());
            }
        }
        if(ObjectUtil.isNotEmpty(clientUserEditParam.getEmail())) {
            if(CommonEmailUtil.isNotEmail(clientUserEditParam.getEmail())) {
                throw new CommonException("邮箱：{}格式错误", clientUserEditParam.getEmail());
            }
            if (this.count(new LambdaQueryWrapper<ClientUser>()
                    .eq(ClientUser::getEmail, clientUserEditParam.getEmail())
                    .ne(ClientUser::getId, clientUserEditParam.getId())) > 0) {
                throw new CommonException("存在重复的邮箱，邮箱为：{}", clientUserEditParam.getEmail());
            }
        }
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void delete(List<ClientUserIdParam> clientUserIdParamList) {
        List<Long> ids = CollStreamUtil.toList(clientUserIdParamList, ClientUserIdParam::getId);
        if (CollUtil.isEmpty(ids)) {
            return;
        }
        long liveCount = this.count(new LambdaQueryWrapper<ClientUser>()
                .in(ClientUser::getId, ids));
        this.removeByIds(ids);
        if (liveCount > 0) {
            try {
                memberUserExtApi.onClientUsersDeleted((int) liveCount);
            } catch (Exception ex) {
                log.warn("adjust registered user stats failed, count={}", liveCount, ex);
            }
        }
    }

    @Override
    public ClientUser detail(ClientUserIdParam clientUserIdParam) {
        return this.queryEntity(clientUserIdParam.getId());
    }

    /** 禁用 C 端用户，只改状态。 */
    @Override
    public void disableUser(ClientUserIdParam clientUserIdParam) {
        ClientUser clientUser = this.queryEntity(clientUserIdParam.getId());
        clientUser.setUserStatus(ClientUserStatusEnum.DISABLED.getValue());
        this.updateById(clientUser);
        StpClientUtil.logout(String.valueOf(clientUser.getId()));
    }

    /** 启用 C 端用户。 */
    @Override
    public void enableUser(ClientUserIdParam clientUserIdParam) {
        ClientUser clientUser = this.queryEntity(clientUserIdParam.getId());
        clientUser.setUserStatus(ClientUserStatusEnum.ENABLE.getValue());
        this.updateById(clientUser);
    }

    /**
     * 登录成功：上次登录字段前移，再写本次 IP/地址/设备，并记操作日志。
     */
    @Override
    public void updateUserLoginInfo(Long userId, String device) {
        updateUserLoginInfo(userId, device, null);
    }

    @Override
    public void updateUserLoginInfo(Long userId, String device, String loginChannel) {
        ClientUser clientUser = this.queryEntity(userId);
        clientUser.setLastLoginTime(clientUser.getLatestLoginTime());
        clientUser.setLastLoginIp(clientUser.getLatestLoginIp());
        clientUser.setLastLoginAddress(clientUser.getLatestLoginAddress());
        clientUser.setLastLoginDevice(clientUser.getLatestLoginDevice());
        clientUser.setLatestLoginTime(DateTime.now());
        String ip = CommonIpAddressUtil.getIp(CommonServletUtil.getRequest());
        clientUser.setLatestLoginIp(ip);
        clientUser.setLatestLoginAddress(CommonIpAddressUtil.getCityInfo(ip));
        clientUser.setLatestLoginDevice(device);
        this.updateById(clientUser);
        String channel = StrUtil.isBlank(loginChannel) ? currentClientLoginChannel() : loginChannel;
        recordActionLog(userId, "LOGIN", "SUCCESS", "登录成功（" + loginChannelLabel(channel) + "）",
                channel, JSONUtil.createObj().set("loginChannel", channel).toString(), null, "ok");
    }

    /**
     * 只在调用方没带渠道时，才从当前请求读 C 端 token。
     * 后台和 H5 同域时，请求里可能是 B 端 JWT，解析会抛 loginType 无效，不能让它中断登录。
     */
    private String currentClientLoginChannel() {
        try {
            return StrUtil.blankToDefault(Convert.toStr(StpClientUtil.getExtra("loginChannel")), "ID");
        } catch (RuntimeException ex) {
            log.warn("skip loginChannel from request token: {}", ex.getClass().getSimpleName());
            return "ID";
        }
    }

    /** 密码错误登录失败写操作日志，不抛回登录主流程。 */
    @Override
    public void recordClientLoginFail(Long userId) {
        recordClientLoginFail(userId, "PASSWORD");
    }

    @Override
    public void recordClientLoginFail(Long userId, String loginChannel) {
        String channel = StrUtil.blankToDefault(loginChannel, "PASSWORD");
        String summary = "PASSWORD".equals(channel)
                ? "登录失败（密码错误）"
                : "登录失败（" + loginChannelLabel(channel) + "）";
        recordActionLog(userId, "LOGIN_FAIL", "FAIL", summary, channel,
                JSONUtil.createObj().set("loginChannel", channel).toString(), null, summary);
    }

    /** 退出/踢下线/顶号记会话事件。会话没有请求，报文留空。 */
    @Override
    public void recordClientSessionEvent(Long userId, String actionType) {
        String summary = switch (actionType) {
            case "LOGOUT" -> "退出登录";
            case "KICKOUT" -> "被踢下线";
            case "REPLACED" -> "被顶号";
            default -> actionType;
        };
        recordActionLog(userId, actionType, "SUCCESS", summary, null, null, null, null);
    }

    private String loginChannelLabel(String loginChannel) {
        return switch (loginChannel) {
            case "PASSWORD" -> "账号密码";
            case "PHONE" -> "手机验证码";
            case "WX_MINI" -> "微信小程序";
            case "EMAIL" -> "邮箱";
            case "OTP" -> "动态口令";
            default -> loginChannel;
        };
    }

    /** Feign 记操作日志失败只打 error；请求已结束时 IP/UA 取不到就跳过。 */
    private void recordActionLog(Long userId, String actionType, String actionResult, String summary,
                                 String loginChannel, String extJson, String requestBody, String responseBody) {
        ActionLogRecordParam param = new ActionLogRecordParam();
        try {
            param.setUserId(userId);
            param.setActionType(actionType);
            param.setActionResult(actionResult);
            param.setSummary(summary);
            param.setLoginChannel(loginChannel);
            param.setExtJson(extJson);
            param.setRequestBody(requestBody);
            param.setResponseBody(responseBody);
            fillClientContext(param);
            actionLogFeign.record(param);
        } catch (Exception e) {
            log.error("action log record failed, userId={}, action={}", userId, actionType, e);
        }
    }

    /** 从当前请求补客户端上下文。deviceModel 只取请求头，不写浏览器名。 */
    private void fillClientContext(ActionLogRecordParam param) {
        try {
            var request = CommonServletUtil.getRequest();
            param.setOpIp(CommonIpAddressUtil.getIp(request));
            param.setOpDevice(CommonUaUtil.getBrowser(request));
            String opOs = firstHeader(request, "opOs");
            param.setOpOs(StrUtil.isNotBlank(opOs) ? opOs : CommonUaUtil.getOs(request));
            param.setPlatform(firstHeader(request, "platform"));
            param.setClientId(firstHeader(request, "clientId", "client-id", "client_id"));
            param.setDeviceModel(firstHeader(request, "deviceModel"));
            param.setAppVersion(firstHeader(request, "appVersion"));
            param.setRequestUri(request.getRequestURI());
        } catch (Exception ignored) {
            // Session events can be emitted after the HTTP request has ended.
        }
    }

    private String firstHeader(jakarta.servlet.http.HttpServletRequest request, String... names) {
        for (String name : names) {
            String value = request.getHeader(name);
            if (StrUtil.isNotBlank(value)) {
                return value;
            }
        }
        return null;
    }

    @Override
    public void updateUserInfo(ClientUserUpdateInfoParam clientUserUpdateInfoParam) {
        Long loginId = loginIdAsLong();
        if (!Objects.equals(loginId, clientUserUpdateInfoParam.getId())){
            throw new CommonException("被修改用户与当前登录用户不匹配");
        }
        ClientUser clientUser = this.queryEntity(clientUserUpdateInfoParam.getId());
        LambdaUpdateWrapper<ClientUser> lambdaUpdateWrapper = new LambdaUpdateWrapper<ClientUser>().eq(ClientUser::getId, clientUser.getId());
        String account = StrUtil.trim(clientUserUpdateInfoParam.getAccount());
        if(StrUtil.isNotBlank(account)) {
            checkAccountNotOccupied(account, clientUser.getId());
            lambdaUpdateWrapper.set(ClientUser::getAccount, account);
        }
        if(ObjectUtil.isNotEmpty(clientUserUpdateInfoParam.getName())) {
            lambdaUpdateWrapper.set(ClientUser::getName, clientUserUpdateInfoParam.getName());
        }
        if(ObjectUtil.isNotEmpty(clientUserUpdateInfoParam.getNickname())) {
            lambdaUpdateWrapper.set(ClientUser::getNickname, clientUserUpdateInfoParam.getNickname());
        }
        if(ObjectUtil.isNotEmpty(clientUserUpdateInfoParam.getGender())) {
            lambdaUpdateWrapper.set(ClientUser::getGender, clientUserUpdateInfoParam.getGender());
        }
        if(ObjectUtil.isNotEmpty(clientUserUpdateInfoParam.getBirthday())) {
            lambdaUpdateWrapper.set(ClientUser::getBirthday, clientUserUpdateInfoParam.getBirthday());
        }
        // 更新指定字段
        this.update(lambdaUpdateWrapper);
    }

    /** 用户名（账号）被其他用户占用时抛出异常，与现有账号查重口径一致 */
    private void checkAccountNotOccupied(String account, Long selfId) {
        if (this.count(new LambdaQueryWrapper<ClientUser>()
                .eq(ClientUser::getAccount, account)
                .ne(ClientUser::getId, selfId)) > 0) {
            throw new CommonException("存在重复的账号，账号为：{}", account);
        }
    }

    @Override
    public Boolean checkAccountUsable(String account) {
        Long loginId = loginIdAsLong();
        ClientUser clientUser = this.queryEntity(loginId);
        // 与更新时写入的 trim 口径保持一致，避免“检测可用、提交被占”的口径错位
        account = StrUtil.trim(account);
        // 与当前登录用户账号相同视为可用（未修改或改回原值）
        if (Objects.equals(clientUser.getAccount(), account)) {
            return true;
        }
        return this.count(new LambdaQueryWrapper<ClientUser>().eq(ClientUser::getAccount, account)) == 0;
    }

    @Override
    public String getAvatarById(ClientUserIdParam clientUserIdParam) {
        return this.detail(clientUserIdParam).getAvatar();
    }

    @Override
    public ClientUser queryEntity(Long id) {
        ClientUser clientUser = this.getById(id);
        if(ObjectUtil.isEmpty(clientUser)) {
            throw new CommonException("用户不存在，id值为：{}", id);
        }
        return clientUser;
    }

    @Override
    public ClientUserPicValidCodeResult getPicCaptcha() {
        // 生成验证码，随机4位字符
        CircleCaptcha circleCaptcha = CaptchaUtil.createCircleCaptcha(100, 38, 4, 10);
        // 定义返回结果
        ClientUserPicValidCodeResult clientUserPicValidCodeResult = new ClientUserPicValidCodeResult();
        // 获取验证码的值
        String validCode = circleCaptcha.getCode();
        // 获取验证码的base64
        String validCodeBase64 = circleCaptcha.getImageBase64Data();
        // 生成请求号
        String validCodeReqNo = IdWorker.getIdStr();
        // 将base64返回前端
        clientUserPicValidCodeResult.setValidCodeBase64(validCodeBase64);
        // 将请求号返回前端
        clientUserPicValidCodeResult.setValidCodeReqNo(validCodeReqNo);
        // 获取验证码失效时间（单位：秒）
        long validCodeExpiredDuration = this.getValidCodeExpiredDuration();
        // 将请求号作为key，验证码的值作为value放到redis，用于校验
        commonCacheOperator.put(USER_VALID_CODE_CACHE_KEY + validCodeReqNo, validCode, validCodeExpiredDuration);
        return clientUserPicValidCodeResult;
    }

    /**
     * 校验验证码
     *
     * @author xuyuxiang
     * @date 2026/7/24 17:18
     **/
    private void validValidCode(String phoneOrEmail, String validCode, String validCodeReqNo) {
        // 依据请求号，取出缓存中的验证码进行校验
        Object existValidCode;
        if(ObjectUtil.isEmpty(phoneOrEmail)) {
            existValidCode = commonCacheOperator.get(USER_VALID_CODE_CACHE_KEY + validCodeReqNo);
        } else {
            existValidCode = commonCacheOperator.get(USER_VALID_CODE_CACHE_KEY + phoneOrEmail + StrUtil.UNDERLINE + validCodeReqNo);
        }
        // 为空则直接验证码错误
        if (ObjectUtil.isEmpty(existValidCode)) {
            throw new CommonException("验证码错误");
        }
        // 移除该验证码
        if(ObjectUtil.isEmpty(phoneOrEmail)) {
            commonCacheOperator.remove(USER_VALID_CODE_CACHE_KEY + validCodeReqNo);
        } else {
            commonCacheOperator.remove(USER_VALID_CODE_CACHE_KEY + phoneOrEmail + StrUtil.UNDERLINE + validCodeReqNo);
        }
        // 不一致则直接验证码错误
        if (!validCode.equalsIgnoreCase(Convert.toStr(existValidCode))) {
            throw new CommonException("验证码错误");
        }
    }

    @Override
    public String findPasswordGetPhoneValidCode(ClientUserGetPhoneValidCodeParam clientUserGetPhoneValidCodeParam) {
        return this.getPhoneValidCode(clientUserGetPhoneValidCodeParam, "重置密码验证码短信消息模板编码", QL_SMS_TEMPLATE_VALID_CODE_RESET_PASSWORD_FOR_C_KEY);
    }

    /**
     * 获取手机验证码
     *
     * @author xuyuxiang
     * @date 2026/8/23 16:18
     **/
    private String getPhoneValidCode(ClientUserGetPhoneValidCodeParam clientUserGetPhoneValidCodeParam, String templateCodeName, String templateCodeValue) {
        // 手机号
        String phone = clientUserGetPhoneValidCodeParam.getPhone();
        // 验证码正确则校验手机号格式
        if (!PhoneUtil.isMobile(phone)) {
            throw new CommonException("手机号码：{}格式错误", phone);
        }
        // 执行校验验证码
        validValidCode(null, clientUserGetPhoneValidCodeParam.getValidCode(), clientUserGetPhoneValidCodeParam.getValidCodeReqNo());
        // 根据手机号获取用户信息，判断用户是否存在
        if (ObjectUtil.isEmpty(this.getUserByPhone(phone))) {
            throw new CommonException("手机码：{}不存在", phone);
        }
        // 生成手机验证码的值，随机6为数字
        String phoneValidCode = RandomUtil.randomNumbers(6);
        // 生成手机验证码的请求号
        String phoneValidCodeReqNo = IdWorker.getIdStr();
        // 验证码短信消息模板编码
        String smsTemplateCode = devConfigApi.getValueByKey(templateCodeValue);
        if(ObjectUtil.isEmpty(smsTemplateCode)){
            throw new CommonException("请联系管理员配置{}", templateCodeName);
        }
        // 获取验证码失效时间（单位：秒）
        long validCodeExpiredDuration = this.getValidCodeExpiredDuration();
        // 模板内容转为JSONObject
        JSONObject contentJSONObject = JSONUtil.parseObj(smsTemplateCode);
        // 定义变量参数
        JSONObject paramMap = JSONUtil.createObj().set("userPhone", phone).set("validCode", phoneValidCode).set("validTime", validCodeExpiredDuration/60);
        // 获取编码
        String codeValue = contentJSONObject.getStr("code");
        paramMap.set("smsContent", contentJSONObject.getStr("content"));
        // 发送短信
        devSmsApi.sendDynamicSms(phone, codeValue, paramMap);
        // 将请求号作为key，验证码的值作为value放到redis，用于校验
        commonCacheOperator.put(USER_VALID_CODE_CACHE_KEY + phone + StrUtil.UNDERLINE + phoneValidCodeReqNo, phoneValidCode, validCodeExpiredDuration);
        // 返回请求号
        return phoneValidCodeReqNo;
    }

    @Override
    public String findPasswordGetEmailValidCode(ClientUserGetEmailValidCodeParam clientUserGetEmailValidCodeParam) {
        return this.getEmailValidCode(clientUserGetEmailValidCodeParam, "重置密码验证码邮件消息模板内容", QL_EMAIL_TEMPLATE_VALID_CODE_RESET_PASSWORD_FOR_C_KEY);
    }

    /**
     * 获取邮箱验证码
     *
     * @author xuyuxiang
     * @date 2026/7/16 13:06
     **/
    private String getEmailValidCode(ClientUserGetEmailValidCodeParam clientUserGetEmailValidCodeParam, String templateContentName, String templateContentValue) {
        // 邮箱
        String email = clientUserGetEmailValidCodeParam.getEmail();
        // 验证码正确则校验邮箱格式
        if (CommonEmailUtil.isNotEmail(email)) {
            throw new CommonException("邮箱：{}格式错误", email);
        }
        // 执行校验验证码
        validValidCode(null, clientUserGetEmailValidCodeParam.getValidCode(), clientUserGetEmailValidCodeParam.getValidCodeReqNo());
        // 根据邮箱获取用户信息，判断用户是否存在
        if (ObjectUtil.isEmpty(this.getUserByEmail(email))) {
            throw new CommonException("邮箱：{}不存在", email);
        }
        // 生成邮箱验证码的值，随机6为数字
        String emailValidCode = RandomUtil.randomNumbers(6);
        // 生成邮箱验证码的请求号
        String emailValidCodeReqNo = IdWorker.getIdStr();
        // 重置密码验证码邮件消息模板内容
        String emailTemplateContent = devConfigApi.getValueByKey(templateContentValue);
        if(ObjectUtil.isEmpty(emailTemplateContent)){
            throw new CommonException("请联系管理员配置{}", templateContentName);
        }
        // 获取验证码失效时间（单位：秒）
        long validCodeExpiredDuration = this.getValidCodeExpiredDuration();
        // 模板内容转为JSONObject
        JSONObject contentJSONObject = JSONUtil.parseObj(emailTemplateContent);
        // 定义变量参数
        JSONObject paramMap = JSONUtil.createObj().set("userEmail", email).set("validCode", emailValidCode).set("validTime", validCodeExpiredDuration/60);
        // 获取格式化后的主题
        String subject = ClientEmailFormatUtl.format(contentJSONObject.getStr("subject"), paramMap);;
        // 获取格式化后的内容
        String content = ClientEmailFormatUtl.format(contentJSONObject.getStr("content"), paramMap);;
        // 发送邮件
        devEmailApi.sendDynamicHtmlEmail(email, subject, content);
        // 将请求号作为key，验证码的值作为value放到redis，用于校验
        commonCacheOperator.put(USER_VALID_CODE_CACHE_KEY + email + StrUtil.UNDERLINE + emailValidCodeReqNo, emailValidCode, validCodeExpiredDuration);
        // 返回请求号
        return emailValidCodeReqNo;
    }

    @Override
    public void findPasswordByPhone(ClientUserFindPwdByPhoneParam clientUserFindPwdByPhoneParam) {
        // 再次校验手机号是否合法
        String phone = clientUserFindPwdByPhoneParam.getPhone();
        // 校验手机号格式
        if (!PhoneUtil.isMobile(phone)) {
            throw new CommonException("手机号码：{}格式错误", phone);
        }
        // 根据手机号获取用户信息，判断用户是否存在
        ClientLoginUser clientLoginUser = this.getUserByPhone(phone);
        if (ObjectUtil.isEmpty(clientLoginUser)) {
            throw new CommonException("手机号码：{}不存在对应用户", phone);
        }
        String requestBody = JSONUtil.toJsonStr(clientUserFindPwdByPhoneParam);
        String newPassword;
        try {
            // 执行校验验证码
            validValidCode(phone, clientUserFindPwdByPhoneParam.getValidCode(), clientUserFindPwdByPhoneParam.getValidCodeReqNo());
            // 获取新密码
            newPassword = resolvePassword(clientUserFindPwdByPhoneParam.getNewPassword());
            // 校验新密码
            ClientPasswordUtl.validNewPassword(clientLoginUser, newPassword);
            // 修改密码
            this.update(new LambdaUpdateWrapper<ClientUser>().eq(ClientUser::getPhone,
                    CommonCryptogramUtil.doSm4CbcEncrypt(phone)).set(ClientUser::getPassword,
                    CommonCryptogramUtil.doHashValue(newPassword)));
            StpClientUtil.logout(clientLoginUser.getId());
            // 更新用户最新修改密码时间
            clientUserExtService.updatePasswordLastTime(parseId(clientLoginUser.getId()));
            // 追加用户历史密码信息
            clientUserPasswordService.insertUserPasswordHistory(parseId(clientLoginUser.getId()), newPassword);
        } catch (CommonException e) {
            recordActionLog(parseId(clientLoginUser.getId()), ActionLogTypeEnum.PASSWORD_CHANGE.getValue(),
                    ActionLogResultEnum.FAIL.getValue(), "修改登录密码失败", null, null, requestBody, e.getMessage());
            throw e;
        }
        recordActionLog(parseId(clientLoginUser.getId()), ActionLogTypeEnum.PASSWORD_CHANGE.getValue(),
                ActionLogResultEnum.SUCCESS.getValue(), "修改登录密码", null, null, requestBody, "ok");
        // 重置密码成功短信消息模板编码
        String smsTemplateCode = devConfigApi.getValueByKey(QL_SMS_TEMPLATE_NOTICE_PASSWORD_RESET_SUCCESS_FOR_C_KEY);
        // 不为空才发送
        if(ObjectUtil.isNotEmpty(smsTemplateCode)){
            // 模板内容转为JSONObject
            JSONObject contentJSONObject = JSONUtil.parseObj(smsTemplateCode);
            // 定义变量参数
            JSONObject paramMap = JSONUtil.createObj().set("userPhone", phone).set("userNewPassword", newPassword);
            // 获取编码
            String codeValue = contentJSONObject.getStr("code");
            paramMap.set("smsContent", contentJSONObject.getStr("content"));
            // 发送短信
            devSmsApi.sendDynamicSms(phone, codeValue, paramMap);
        }
    }

    @Override
    public void findPasswordByEmail(ClientUserFindPwdByEmailParam clientUserFindPwdByEmailParam) {
        // 再次校验邮箱是否合法
        String email = clientUserFindPwdByEmailParam.getEmail();
        // 校验邮箱格式
        if (CommonEmailUtil.isNotEmail(email)) {
            throw new CommonException("邮箱：{}格式错误", email);
        }
        // 根据邮箱获取用户信息，判断用户是否存在
        ClientLoginUser clientLoginUser = this.getUserByEmail(email);
        if (ObjectUtil.isEmpty(clientLoginUser)) {
            throw new CommonException("邮箱：{}不存在对应用户", email);
        }
        String requestBody = JSONUtil.toJsonStr(clientUserFindPwdByEmailParam);
        String newPassword;
        try {
            // 执行校验验证码
            validValidCode(email, clientUserFindPwdByEmailParam.getValidCode(), clientUserFindPwdByEmailParam.getValidCodeReqNo());
            // 获取新密码
            newPassword = resolvePassword(clientUserFindPwdByEmailParam.getNewPassword());
            // 校验新密码
            ClientPasswordUtl.validNewPassword(clientLoginUser, newPassword);
            // 修改密码
            this.update(new LambdaUpdateWrapper<ClientUser>().eq(ClientUser::getEmail, email).set(ClientUser::getPassword,
                    CommonCryptogramUtil.doHashValue(newPassword)));
            StpClientUtil.logout(clientLoginUser.getId());
            // 更新用户最新修改密码时间
            clientUserExtService.updatePasswordLastTime(parseId(clientLoginUser.getId()));
            // 追加用户历史密码信息
            clientUserPasswordService.insertUserPasswordHistory(parseId(clientLoginUser.getId()), newPassword);
        } catch (CommonException e) {
            recordActionLog(parseId(clientLoginUser.getId()), ActionLogTypeEnum.PASSWORD_CHANGE.getValue(),
                    ActionLogResultEnum.FAIL.getValue(), "修改登录密码失败", null, null, requestBody, e.getMessage());
            throw e;
        }
        recordActionLog(parseId(clientLoginUser.getId()), ActionLogTypeEnum.PASSWORD_CHANGE.getValue(),
                ActionLogResultEnum.SUCCESS.getValue(), "修改登录密码", null, null, requestBody, "ok");
        // 重置密码成功邮件消息模板内容
        String emailTemplateContent = devConfigApi.getValueByKey(QL_EMAIL_TEMPLATE_NOTICE_PASSWORD_RESET_SUCCESS_FOR_C_KEY);
        // 不为空才发送
        if(ObjectUtil.isNotEmpty(emailTemplateContent)){
            // 模板内容转为JSONObject
            JSONObject contentJSONObject = JSONUtil.parseObj(emailTemplateContent);
            // 定义变量参数
            JSONObject paramMap = JSONUtil.createObj().set("userEmail", clientUserFindPwdByEmailParam.getEmail()).set("userNewPassword", newPassword);
            // 获取格式化后的主题
            String subject = ClientEmailFormatUtl.format(contentJSONObject.getStr("subject"), paramMap);;
            // 获取格式化后的内容
            String content = ClientEmailFormatUtl.format(contentJSONObject.getStr("content"), paramMap);;
            // 发送邮件
            devEmailApi.sendDynamicHtmlEmail(email, subject, content);
        }
    }

    @Override
    public String updatePasswordGetPhoneValidCode(ClientUserGetPhoneValidCodeParam clientUserGetPhoneValidCodeParam) {
        // 判断密码验证方式
        ClientPasswordUtl.validUpdatePasswordValidType(ClientUpdatePasswordValidTypeEnum.PHONE.getValue());
        return this.getPhoneValidCode(clientUserGetPhoneValidCodeParam, "修改密码验证码短信消息模板编码", QL_SMS_TEMPLATE_VALID_CODE_UPDATE_PASSWORD_FOR_C_KEY);
    }

    @Override
    public String updatePasswordGetEmailValidCode(ClientUserGetEmailValidCodeParam clientUserGetEmailValidCodeParam) {
        // 判断密码验证方式
        ClientPasswordUtl.validUpdatePasswordValidType(ClientUpdatePasswordValidTypeEnum.EMAIL.getValue());
        return this.getEmailValidCode(clientUserGetEmailValidCodeParam, "修改密码验证码邮件消息模板内容", QL_EMAIL_TEMPLATE_VALID_CODE_UPDATE_PASSWORD_FOR_C_KEY);
    }

    @Override
    public void updatePasswordByOld(ClientUserUpdatePwdByOldParam clientUserUpdatePwdByOldParam) {
        // 判断密码验证方式
        ClientPasswordUtl.validUpdatePasswordValidType(ClientUpdatePasswordValidTypeEnum.OLD.getValue());
        ClientUser clientUser = this.queryEntity(loginIdAsLong());
        String requestBody = JSONUtil.toJsonStr(clientUserUpdatePwdByOldParam);
        String newPassword = resolvePassword(clientUserUpdatePwdByOldParam.getNewPassword());
        // 未设置过登录密码的用户（新注册）视为首次设置
        boolean firstSetPassword = StrUtil.isBlank(clientUser.getPassword());
        // 产品口径：修改密码不再校验原密码，凭登录态直接生效；旧版客户端回传的 password 字段仅作兼容，不再校验
        // 校验新密码
        ClientPasswordUtl.validNewPassword(clientUser, newPassword);
        // 修改密码
        this.update(new LambdaUpdateWrapper<ClientUser>().eq(ClientUser::getId,
                clientUser.getId()).set(ClientUser::getPassword,
                CommonCryptogramUtil.doHashValue(newPassword)));
        // 首次设置密码不打断当前登录会话，已有密码的修改保持原登出逻辑
        if (!firstSetPassword) {
            StpClientUtil.logout(String.valueOf(clientUser.getId()));
        }
        // 更新用户最新修改密码时间
        clientUserExtService.updatePasswordLastTime(clientUser.getId());
        // 追加用户历史密码信息
        clientUserPasswordService.insertUserPasswordHistory(clientUser.getId(), newPassword);
        recordActionLog(clientUser.getId(), ActionLogTypeEnum.PASSWORD_CHANGE.getValue(),
                ActionLogResultEnum.SUCCESS.getValue(), firstSetPassword ? "设置登录密码" : "修改登录密码", null, null, requestBody, "ok");
        // 获取手机号
        String phone = clientUser.getPhone();
        // 手机号不为空则发送密码重置成功短信
        if(ObjectUtil.isNotEmpty(phone)){
            // 重置密码成功短信消息模板编码
            String smsTemplateCode = devConfigApi.getValueByKey(QL_SMS_TEMPLATE_NOTICE_PASSWORD_RESET_SUCCESS_FOR_C_KEY);
            // 不为空才发送
            if(ObjectUtil.isNotEmpty(smsTemplateCode)){
                // 模板内容转为JSONObject
                JSONObject contentJSONObject = JSONUtil.parseObj(smsTemplateCode);
                // 定义变量参数
                JSONObject paramMap = JSONUtil.createObj().set("userPhone", phone).set("userNewPassword", newPassword);
                // 获取编码
                String codeValue = contentJSONObject.getStr("code");
                paramMap.set("smsContent", contentJSONObject.getStr("content"));
                // 编码不为空
                if(ObjectUtil.isNotEmpty(codeValue) || "WEIQU".equals(devConfigApi.getValueByKey("QL_SYS_DEFAULT_SMS_ENGINE"))){
                    try {
                        // 发送短信
                        devSmsApi.sendDynamicSms(phone, codeValue, paramMap);
                    } catch (Exception e) {
                        log.error(">>> 短信发送失败", e);
                    }
                }
            }
        }
        // 获取手机号
        String email = clientUser.getEmail();
        // 密码不为空则发送密码重置成功邮件
        if(ObjectUtil.isNotEmpty(email)){
            // 重置密码成功邮件消息模板内容
            String emailTemplateContent = devConfigApi.getValueByKey(QL_EMAIL_TEMPLATE_NOTICE_PASSWORD_RESET_SUCCESS_FOR_C_KEY);
            // 不为空才发送
            if(ObjectUtil.isNotEmpty(emailTemplateContent)){
                // 模板内容转为JSONObject
                JSONObject contentJSONObject = JSONUtil.parseObj(emailTemplateContent);
                // 定义变量参数
                JSONObject paramMap = JSONUtil.createObj().set("userEmail", email).set("userNewPassword", newPassword);
                // 获取格式化后的主题
                String subject = ClientEmailFormatUtl.format(contentJSONObject.getStr("subject"), paramMap);;
                // 获取格式化后的内容
                String content = ClientEmailFormatUtl.format(contentJSONObject.getStr("content"), paramMap);;
                try {
                    // 发送邮件
                    devEmailApi.sendDynamicHtmlEmail(email, subject, content);
                } catch (Exception e) {
                    log.error(">>> 邮件发送失败", e);
                }
            }
        }
    }

    @Override
    public void updatePasswordByPhone(ClientUserUpdatePwdByPhoneParam clientUserUpdatePwdByPhoneParam) {
        // 判断密码验证方式
        ClientPasswordUtl.validUpdatePasswordValidType(ClientUpdatePasswordValidTypeEnum.PHONE.getValue());
        ClientUserFindPwdByPhoneParam clientUserFindPwdByPhoneParam = new ClientUserFindPwdByPhoneParam();
        BeanUtil.copyProperties(clientUserUpdatePwdByPhoneParam, clientUserFindPwdByPhoneParam);
        this.findPasswordByPhone(clientUserFindPwdByPhoneParam);
    }

    @Override
    public void updatePasswordByEmail(ClientUserUpdatePwdByEmailParam clientUserUpdatePwdByEmailParam) {
        // 判断密码验证方式
        ClientPasswordUtl.validUpdatePasswordValidType(ClientUpdatePasswordValidTypeEnum.EMAIL.getValue());
        ClientUserFindPwdByEmailParam clientUserFindPwdByEmailParam = new ClientUserFindPwdByEmailParam();
        BeanUtil.copyProperties(clientUserUpdatePwdByEmailParam, clientUserFindPwdByEmailParam);
        this.findPasswordByEmail(clientUserFindPwdByEmailParam);
    }

    @Override
    public String bindPhoneGetPhoneValidCode(String phone) {
        // 校验手机号格式
        if (!PhoneUtil.isMobile(phone)) {
            throw new CommonException("手机号码：{}格式错误", phone);
        }
        rejectPhoneOwnedByOther(phone, loginIdAsLong());
        // 生成手机验证码的值，随机6为数字
        String phoneValidCode = RandomUtil.randomNumbers(6);
        // 生成手机验证码的请求号
        String phoneValidCodeReqNo = IdWorker.getIdStr();
        // 绑定手机验证码短信消息模板编码
        String smsTemplateCode = devConfigApi.getValueByKey(QL_SMS_TEMPLATE_VALID_CODE_BINDING_PHONE_FOR_C_KEY);
        if(ObjectUtil.isEmpty(smsTemplateCode)){
            throw new CommonException("请联系管理员配置绑定手机验证码短信消息模板编码");
        }
        // 获取验证码失效时间（单位：秒）
        long validCodeExpiredDuration = this.getValidCodeExpiredDuration();
        // 模板内容转为JSONObject
        JSONObject contentJSONObject = JSONUtil.parseObj(smsTemplateCode);
        // 定义变量参数
        JSONObject paramMap = JSONUtil.createObj().set("userPhone", phone).set("validCode", phoneValidCode)
                .set("validTime", validCodeExpiredDuration/60);
        // 获取编码
        String codeValue = contentJSONObject.getStr("code");
        paramMap.set("smsContent", contentJSONObject.getStr("content"));
        // 发送短信
        devSmsApi.sendDynamicSms(phone, codeValue, paramMap);
        // 将请求号作为key，验证码的值作为value放到redis，用于校验
        commonCacheOperator.put(USER_VALID_CODE_CACHE_KEY + phone + StrUtil.UNDERLINE + phoneValidCodeReqNo, phoneValidCode, validCodeExpiredDuration);
        // 返回请求号
        return phoneValidCodeReqNo;
    }

    @Override
    public String updateBindPhoneGetPhoneValidCode(String phone) {
        // 校验手机号格式
        if (!PhoneUtil.isMobile(phone)) {
            throw new CommonException("手机号码：{}格式错误", phone);
        }
        rejectPhoneOwnedByOther(phone, loginIdAsLong());
        // 生成手机验证码的值，随机6为数字
        String phoneValidCode = RandomUtil.randomNumbers(6);
        // 生成手机验证码的请求号
        String phoneValidCodeReqNo = IdWorker.getIdStr();
        // 修改绑定手机验证码短信消息模板编码
        String smsTemplateCode = devConfigApi.getValueByKey(QL_SMS_TEMPLATE_VALID_CODE_UPDATE_BINDING_PHONE_FOR_C_KEY);
        if(ObjectUtil.isEmpty(smsTemplateCode)){
            throw new CommonException("请联系管理员配置修改绑定手机验证码短信消息模板编码");
        }
        // 获取验证码失效时间（单位：秒）
        long validCodeExpiredDuration = this.getValidCodeExpiredDuration();
        // 模板内容转为JSONObject
        JSONObject contentJSONObject = JSONUtil.parseObj(smsTemplateCode);
        // 定义变量参数
        JSONObject paramMap = JSONUtil.createObj().set("userPhone", phone).set("validCode", phoneValidCode)
                .set("validTime", validCodeExpiredDuration/60);
        // 获取编码
        String codeValue = contentJSONObject.getStr("code");
        paramMap.set("smsContent", contentJSONObject.getStr("content"));
        // 发送短信
        devSmsApi.sendDynamicSms(phone, codeValue, paramMap);
        // 将请求号作为key，验证码的值作为value放到redis，用于校验
        commonCacheOperator.put(USER_VALID_CODE_CACHE_KEY + phone + StrUtil.UNDERLINE + phoneValidCodeReqNo, phoneValidCode, validCodeExpiredDuration);
        // 返回请求号
        return phoneValidCodeReqNo;
    }

    @Override
    public void bindPhone(ClientUserBindPhoneParam clientUserBindPhoneParam) {
        String phone = clientUserBindPhoneParam.getPhone();
        Long userId = loginIdAsLong();
        ClientUser current = this.getById(userId);
        String oldPhone = current == null ? null : current.getPhone();
        String actionType = StrUtil.isNotBlank(oldPhone)
                ? ActionLogTypeEnum.PHONE_CHANGE.getValue()
                : ActionLogTypeEnum.PHONE_BIND.getValue();
        String requestBody = JSONUtil.toJsonStr(clientUserBindPhoneParam);
        try {
            // 再次校验手机号是否合法
            if (!PhoneUtil.isMobile(phone)) {
                throw new CommonException("手机号码：{}格式错误", phone);
            }
            rejectPhoneOwnedByOther(phone, userId);
            // 执行校验验证码
            validValidCode(phone, clientUserBindPhoneParam.getValidCode(), clientUserBindPhoneParam.getValidCodeReqNo());
            // 修改手机号
            this.update(new LambdaUpdateWrapper<ClientUser>().eq(ClientUser::getId, userId)
                    .set(ClientUser::getPhone, CommonCryptogramUtil.doSm4CbcEncrypt(phone)));
            syncFirstPhoneBind(current, phone);
            recordActionLog(userId, actionType,
                    ActionLogResultEnum.SUCCESS.getValue(), "换绑手机 " + StrUtil.hide(phone, 3, 7),
                    null, null, requestBody, "ok");
        } catch (CommonException e) {
            recordActionLog(userId, actionType,
                    ActionLogResultEnum.FAIL.getValue(), "绑定手机失败", null, null, requestBody, e.getMessage());
            throw e;
        }
    }

    /** 手机号属于当前用户时允许补写，只拒绝别人占用。账号等于手机号也会被 getUserByPhone 命中。 */
    private void rejectPhoneOwnedByOther(String phone, Long userId) {
        ClientLoginUser owner = this.getUserByPhone(phone);
        if (owner != null && owner.getId() != null && !String.valueOf(userId).equals(owner.getId())) {
            throw new CommonException("手机号码：{}已存在对应用户", phone);
        }
    }

    /** 第一次绑手机创建 2.0 会员；已经创建过且号码变了才改手机号。失败不影响绑手机。 */
    private void syncFirstPhoneBind(ClientUser current, String phone) {
        LegacyMemberRecorder recorder = legacyMemberRecorderProvider == null ? null : legacyMemberRecorderProvider.getIfAvailable();
        if (current == null) {
            return;
        }
        try {
            String nickname = StrUtil.blankToDefault(current.getNickname(), current.getName());
            LegacyMemberRegisterSync.afterPhoneBound(recorder, current.getId(), current.getCid(),
                    nickname, current.getAvatar(), current.getPhone(), phone);
        } catch (RuntimeException ex) {
            log.warn("会员回切入队失败，绑手机继续 userId={}", current.getId(), ex);
        }
    }

    @Override
    public String bindEmailGetEmailValidCode(ClientUserGetEmailValidCodeParam clientUserGetEmailValidCodeParam) {
        // 邮箱
        String email = clientUserGetEmailValidCodeParam.getEmail();
        // 校验邮箱格式
        if (CommonEmailUtil.isNotEmail(email)) {
            throw new CommonException("邮箱：{}格式错误", email);
        }
        // 执行校验验证码
        validValidCode(null, clientUserGetEmailValidCodeParam.getValidCode(), clientUserGetEmailValidCodeParam.getValidCodeReqNo());
        // 根据邮箱获取用户信息，判断用户是否存在，如果存在则不能绑定该邮箱
        if (ObjectUtil.isNotEmpty(this.getUserByEmail(email))) {
            throw new CommonException("邮箱：{}已存在对应用户", email);
        }
        // 生成邮箱验证码的值，随机6为数字
        String emailValidCode = RandomUtil.randomNumbers(6);
        // 生成邮箱验证码的请求号
        String emailValidCodeReqNo = IdWorker.getIdStr();
        // 绑定邮箱验证码邮件消息模板内容
        String emailTemplateContent = devConfigApi.getValueByKey(QL_EMAIL_TEMPLATE_VALID_CODE_BINDING_EMAIL_FOR_C_KEY);
        if(ObjectUtil.isEmpty(emailTemplateContent)){
            throw new CommonException("请联系管理员配置绑定邮箱验证码邮件消息模板内容");
        }
        // 获取验证码失效时间（单位：秒）
        long validCodeExpiredDuration = this.getValidCodeExpiredDuration();
        // 模板内容转为JSONObject
        JSONObject contentJSONObject = JSONUtil.parseObj(emailTemplateContent);
        // 定义变量参数
        JSONObject paramMap = JSONUtil.createObj().set("userEmail", email).set("validCode", emailValidCode)
                .set("validTime", validCodeExpiredDuration/60);
        // 获取格式化后的主题
        String subject = ClientEmailFormatUtl.format(contentJSONObject.getStr("subject"), paramMap);;
        // 获取格式化后的内容
        String content = ClientEmailFormatUtl.format(contentJSONObject.getStr("content"), paramMap);;
        // 发送邮件
        devEmailApi.sendDynamicHtmlEmail(email, subject, content);
        // 将请求号作为key，验证码的值作为value放到redis，用于校验
        commonCacheOperator.put(USER_VALID_CODE_CACHE_KEY + email + StrUtil.UNDERLINE + emailValidCodeReqNo, emailValidCode, validCodeExpiredDuration);
        // 返回请求号
        return emailValidCodeReqNo;
    }

    @Override
    public String updateBindEmailGetEmailValidCode(ClientUserGetEmailValidCodeParam clientUserGetEmailValidCodeParam) {
        // 邮箱
        String email = clientUserGetEmailValidCodeParam.getEmail();
        // 校验邮箱格式
        if (CommonEmailUtil.isNotEmail(email)) {
            throw new CommonException("邮箱：{}格式错误", email);
        }
        // 执行校验验证码
        validValidCode(null, clientUserGetEmailValidCodeParam.getValidCode(), clientUserGetEmailValidCodeParam.getValidCodeReqNo());
        // 根据邮箱获取用户信息，判断用户是否存在，如果存在则不能绑定该邮箱
        if (ObjectUtil.isNotEmpty(this.getUserByEmail(email))) {
            throw new CommonException("邮箱：{}已存在对应用户", email);
        }
        // 生成邮箱验证码的值，随机6为数字
        String emailValidCode = RandomUtil.randomNumbers(6);
        // 生成邮箱验证码的请求号
        String emailValidCodeReqNo = IdWorker.getIdStr();
        // 修改绑定邮箱验证码邮件消息模板内容
        String emailTemplateContent = devConfigApi.getValueByKey(QL_EMAIL_TEMPLATE_VALID_CODE_UPDATE_BINDING_EMAIL_FOR_C_KEY);
        if(ObjectUtil.isEmpty(emailTemplateContent)){
            throw new CommonException("请联系管理员配置修改绑定邮箱验证码邮件消息模板内容");
        }
        // 获取验证码失效时间（单位：秒）
        long validCodeExpiredDuration = this.getValidCodeExpiredDuration();
        // 模板内容转为JSONObject
        JSONObject contentJSONObject = JSONUtil.parseObj(emailTemplateContent);
        // 定义变量参数
        JSONObject paramMap = JSONUtil.createObj().set("userEmail", email).set("validCode", emailValidCode)
                .set("validTime", validCodeExpiredDuration/60);
        // 获取格式化后的主题
        String subject = ClientEmailFormatUtl.format(contentJSONObject.getStr("subject"), paramMap);;
        // 获取格式化后的内容
        String content = ClientEmailFormatUtl.format(contentJSONObject.getStr("content"), paramMap);;
        // 发送邮件
        devEmailApi.sendDynamicHtmlEmail(email, subject, content);
        // 将请求号作为key，验证码的值作为value放到redis，用于校验
        commonCacheOperator.put(USER_VALID_CODE_CACHE_KEY + email + StrUtil.UNDERLINE + emailValidCodeReqNo, emailValidCode, validCodeExpiredDuration);
        // 返回请求号
        return emailValidCodeReqNo;
    }

    @Override
    public void bindEmail(ClientUserBindEmailParam clientUserBindEmailParam) {
        // 再次校验邮箱是否合法
        String email = clientUserBindEmailParam.getEmail();
        // 校验邮箱格式
        if (CommonEmailUtil.isNotEmail(email)) {
            throw new CommonException("邮箱：{}格式错误", email);
        }
        // 根据邮箱获取用户信息，判断用户是否存在，如果存在则不能绑定该邮箱
        if (ObjectUtil.isNotEmpty(this.getUserByEmail(email))) {
            throw new CommonException("邮箱：{}已存在对应用户", email);
        }
        // 执行校验验证码
        validValidCode(email, clientUserBindEmailParam.getValidCode(), clientUserBindEmailParam.getValidCodeReqNo());
        // 修改邮箱
        this.update(new LambdaUpdateWrapper<ClientUser>().eq(ClientUser::getId, loginIdAsLong())
                .set(ClientUser::getEmail, email));
    }

    @Override
    public String updateAvatar(MultipartFile file) {
        ClientUser clientUser = this.queryEntity(loginIdAsLong());
        try {
            String suffix = Objects.requireNonNull(FileUtil.getSuffix(file.getOriginalFilename())).toLowerCase();
            BufferedImage image = ImgUtil.toImage(file.getBytes());
            String base64;
            if(image.getWidth() <= 200 && image.getHeight() <= 200) {
                base64 = ImgUtil.toBase64DataUri(image, suffix);
            } else {
                base64 = ImgUtil.toBase64DataUri(ImgUtil.scale(image, 200, 200, null), suffix);
            }
            this.update(new LambdaUpdateWrapper<ClientUser>().eq(ClientUser::getId,
                    clientUser.getId()).set(ClientUser::getAvatar, base64));
            return base64;
        } catch (IOException e) {
            log.error(">>> 头像修改失败：", e);
            throw new CommonException("头像修改失败，用户id值为：{}", clientUser.getId());
        }
    }

    /**
     * 与登录接口保持一致：明显为明文的密码直接使用，SM2 密文才执行解密。
     */
    private String resolvePassword(String password) {
        if (StrUtil.isBlank(password)) {
            return password;
        }
        String trimmed = password.trim();
        boolean maybeSm2Cipher = trimmed.length() >= 80 && trimmed.matches("(?i)^[0-9a-f]+$");
        if (!maybeSm2Cipher) {
            return trimmed;
        }
        try {
            String decrypted = CommonCryptogramUtil.doSm2Decrypt(trimmed);
            if (StrUtil.isNotBlank(decrypted)) {
                return decrypted.trim();
            }
        } catch (Exception e) {
            throw new CommonException("密码解密失败");
        }
        throw new CommonException("密码解密失败");
    }

    @Override
    public void updateSignature(ClientUserSignatureParam clientUserSignatureParam) {
        ClientUser clientUser = this.queryEntity(loginIdAsLong());
        String clientUserSignatureStr = clientUserSignatureParam.getSignature();
        if(clientUserSignatureParam.getSignature().contains(StrUtil.COMMA)) {
            clientUserSignatureStr = StrUtil.split(clientUserSignatureStr, StrUtil.COMMA).get(1);
        }
        String base64 = ImgUtil.toBase64DataUri(ImgUtil.scale(ImgUtil.toImage(clientUserSignatureStr),
                100, 50, null), ImgUtil.IMAGE_TYPE_PNG);
        // 更新指定字段
        this.update(new LambdaUpdateWrapper<ClientUser>().eq(ClientUser::getId, clientUser.getId())
                .set(ClientUser::getSignature, base64));
    }

    /**
     * 手机号注册：账号/姓名都用手机号，再走 add 发注册成功短信。
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public ClientUser createUserWithPhone(String phone) {
        ClientLoginUser existing = this.getUserByPhone(phone);
        if (existing != null && ClientUserStatusEnum.CANCELLED.getValue().equals(existing.getUserStatus())) {
            restoreCancelledAccount(Long.valueOf(existing.getId()));
            return this.queryEntity(Long.valueOf(existing.getId()));
        }
        ClientUserAddParam clientUserAddParam = new ClientUserAddParam();
        clientUserAddParam.setAccount(phone);
        clientUserAddParam.setName(phone);
        clientUserAddParam.setPhone(phone);
        clientUserAddParam.setGender(CommonGenderEnum.UNKNOWN.getValue());
        // 保存用户
        ClientUser clientUser = this.add(clientUserAddParam, ClientUserSourceFromTypeEnum.SYSTEM_REGISTER.getValue());
        // 发送注册成功短信
        String smsTemplateCode = devConfigApi.getValueByKey(QL_SMS_TEMPLATE_NOTICE_REGISTER_SUCCESS_FOR_C_KEY);
        // 不为空才发送
        if(ObjectUtil.isNotEmpty(smsTemplateCode)){
            // 模板内容转为JSONObject
            JSONObject contentJSONObject = JSONUtil.parseObj(smsTemplateCode);
            String content = contentJSONObject.getStr("content");
            if (StrUtil.isBlank(content)) {
                log.warn(">>> 注册成功短信模板内容为空，跳过发送");
            } else {
                JSONObject paramMap = JSONUtil.createObj().set("userPhone", phone);
                String codeValue = contentJSONObject.getStr("code");
                paramMap.set("smsContent", content);
                try {
                    devSmsApi.sendDynamicSms(phone, codeValue, paramMap);
                } catch (Exception e) {
                    log.warn(">>> 注册成功短信发送失败，不影响开户：{}", e.getMessage());
                }
            }
        }
        // 返回用户
        return clientUser;
    }

    /**
     * 微信授权新用户：账号用 wx_ 加 unionid，不写手机号，不发注册成功短信。
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public ClientUser createUserForWx(String unionId) {
        if (StrUtil.isBlank(unionId)) {
            throw new CommonException("微信unionid不能为空");
        }
        String account = "wx_" + unionId.trim();
        ClientLoginUser existing = this.getUserByAccount(account);
        if (existing != null && StrUtil.isNotBlank(existing.getId())) {
            return this.queryEntity(Long.valueOf(existing.getId()));
        }
        ClientUserAddParam clientUserAddParam = new ClientUserAddParam();
        clientUserAddParam.setAccount(account);
        clientUserAddParam.setName("微信用户");
        clientUserAddParam.setNickname("微信用户");
        clientUserAddParam.setGender(CommonGenderEnum.UNKNOWN.getValue());
        try {
            ClientUser created = this.add(clientUserAddParam, ClientUserSourceFromTypeEnum.SYSTEM_REGISTER.getValue());
            // 开户会画一张文字头像。微信新用户还没授权，头像必须留空，否则登录会当成已经授权过。
            this.lambdaUpdate().eq(ClientUser::getId, created.getId()).set(ClientUser::getAvatar, "").update();
            created.setAvatar(null);
            return created;
        } catch (CommonException ex) {
            ClientLoginUser raced = this.getUserByAccount(account);
            if (raced != null && StrUtil.isNotBlank(raced.getId())) {
                return this.queryEntity(Long.valueOf(raced.getId()));
            }
            throw ex;
        }
    }

    @Override
    public void applyWxProfile(Long userId, String nickname, String avatar, String phone) {
        if (userId == null) {
            return;
        }
        ClientUser clientUser = this.getById(userId);
        if (clientUser == null) {
            return;
        }
        if (StrUtil.isNotBlank(nickname)) {
            clientUser.setNickname(nickname.trim());
            clientUser.setName(nickname.trim());
        }
        if (StrUtil.isNotBlank(avatar)) {
            clientUser.setAvatar(avatar.trim());
        }
        if (StrUtil.isNotBlank(phone) && StrUtil.isBlank(clientUser.getPhone())) {
            String incoming = phone.trim();
            ClientLoginUser owner = this.getUserByPhone(incoming);
            if (owner != null && owner.getId() != null && !String.valueOf(userId).equals(owner.getId())) {
                throw new CommonException("该手机号已绑定其他账号");
            }
            clientUser.setPhone(incoming);
        }
        this.updateById(clientUser);
    }

    /**
     * 邮箱注册：账号/姓名都用邮箱，再走 add 发注册成功邮件。
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public ClientUser createUserWithEmail(String email) {
        ClientUserAddParam clientUserAddParam = new ClientUserAddParam();
        clientUserAddParam.setAccount(email);
        clientUserAddParam.setName(email);
        clientUserAddParam.setEmail(email);
        clientUserAddParam.setGender(CommonGenderEnum.UNKNOWN.getValue());
        // 保存用户
        ClientUser clientUser = this.add(clientUserAddParam, ClientUserSourceFromTypeEnum.SYSTEM_REGISTER.getValue());
        // 发送注册成功邮件
        String emailTemplateContent = devConfigApi.getValueByKey(QL_EMAIL_TEMPLATE_NOTICE_REGISTER_SUCCESS_FOR_C_KEY);
        // 不为空才发送
        if(ObjectUtil.isNotEmpty(emailTemplateContent)) {
            // 模板内容转为JSONObject
            JSONObject contentJSONObject = JSONUtil.parseObj(emailTemplateContent);
            // 定义变量参数
            JSONObject paramMap = JSONUtil.createObj().set("userEmail", email);
            // 获取格式化后的主题
            String subject = ClientEmailFormatUtl.format(contentJSONObject.getStr("subject"), paramMap);
            // 获取格式化后的内容
            String content = ClientEmailFormatUtl.format(contentJSONObject.getStr("content"), paramMap);
            // 发送邮件
            devEmailApi.sendDynamicHtmlEmail(email, subject, content);
        }
        // 返回用户
        return clientUser;
    }

    /**
     * 账号注册：账号本身是手机号时顺带写入 phone 字段。
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public ClientUser createUserWithAccount(String account, String password) {
        ClientUserAddParam clientUserAddParam = new ClientUserAddParam();
        clientUserAddParam.setAccount(account);
        clientUserAddParam.setName(account);
        clientUserAddParam.setPassword(password);
        if (PhoneUtil.isMobile(account)) {
            clientUserAddParam.setPhone(account);
        }
        clientUserAddParam.setGender(CommonGenderEnum.UNKNOWN.getValue());
        // 保存用户
        return this.add(clientUserAddParam, ClientUserSourceFromTypeEnum.SYSTEM_REGISTER.getValue());
    }

    /** 当前登录用户密码是否过期。 */
    @Override
    public Boolean isUserPasswordExpired() {
        return ClientPasswordUtl.isUserPasswordExpired(loginIdAsLong());
    }

    /** 当前登录用户是否已设置过登录密码。 */
    @Override
    public Boolean isUserPasswordSet() {
        ClientUser clientUser = this.queryEntity(loginIdAsLong());
        return StrUtil.isNotBlank(clientUser.getPassword());
    }

    /**
     * 注册来源且还没绑手机时，看配置要不要强制绑。
     */
    @Override
    public Boolean isUserNeedBindPhone() {
        // 获取当前用户id
        Long loginId = loginIdAsLong();
        // 获取当前用户
        ClientUser clientUser = this.queryEntity(loginId);
        // 查询当前用户是否注册的
        ClientUserExt clientUserExt = clientUserExtService.getOne(new LambdaQueryWrapper<ClientUserExt>()
                .eq(ClientUserExt::getUserId, loginId)
                .eq(ClientUserExt::getSourceFromType, ClientUserSourceFromTypeEnum.SYSTEM_REGISTER.getValue()));
        // 判断是否需要绑定手机号
        return ObjectUtil.isNotEmpty(clientUserExt)
                && ObjectUtil.isEmpty(clientUser.getPhone())
                ? Convert.toBool(devConfigApi.getValueByKey(QL_SYS_DEFAULT_REGISTER_NEED_BIND_PHONE_FOR_C_KEY), false)
                : false;
    }

    /**
     * 注册来源且还没绑邮箱时，看配置要不要强制绑。
     */
    @Override
    public Boolean isUserNeedBindEmail() {
        // 获取当前用户id
        Long loginId = loginIdAsLong();
        // 获取当前用户
        ClientUser clientUser = this.queryEntity(loginId);
        // 查询当前用户是否注册的
        ClientUserExt clientUserExt = clientUserExtService.getOne(new LambdaQueryWrapper<ClientUserExt>()
                .eq(ClientUserExt::getUserId,loginId)
                .eq(ClientUserExt::getSourceFromType, ClientUserSourceFromTypeEnum.SYSTEM_REGISTER.getValue()));
        // 判断是否需要绑定邮箱
        return ObjectUtil.isNotEmpty(clientUserExt)
                && ObjectUtil.isEmpty(clientUser.getEmail())
                ? Convert.toBool(devConfigApi.getValueByKey(QL_SYS_DEFAULT_REGISTER_NEED_BIND_EMAIL_FOR_C_KEY), false)
                : false;
    }

    /** 今日到期提醒用户：有手机发短信，有邮箱发邮件，发送失败只打日志。 */
    @Override
    public void noticeUserPasswordAboutToExpired() {
        // 密码即将到期短信消息模板
        String smsTemplateCode = devConfigApi.getValueByKey(QL_SMS_TEMPLATE_NOTICE_PASSWORD_EXPIRED_FOR_C_KEY);
        // 密码即将到期邮件消息模板
        String emailTemplateContent = devConfigApi.getValueByKey(QL_EMAIL_TEMPLATE_NOTICE_PASSWORD_EXPIRED_FOR_C_KEY);
        // 获取今日需要提醒密码到期的用户集合
        ClientPasswordUtl.thisDayPasswordExpiredNeedNoticeUserIdList().forEach(clientUser -> {
            // 获取手机号
            String phone = clientUser.getPhone();
            // 不为空才发送
            if(ObjectUtil.isAllNotEmpty(phone, smsTemplateCode)){
                // 模板内容转为JSONObject
                JSONObject contentJSONObject = JSONUtil.parseObj(smsTemplateCode);
                // 定义变量参数
                JSONObject paramMap = JSONUtil.createObj().set("userPhone", phone);
                // 获取编码
                String codeValue = contentJSONObject.getStr("code");
                paramMap.set("smsContent", contentJSONObject.getStr("content"));
                // 编码不为空
                if(ObjectUtil.isNotEmpty(codeValue) || "WEIQU".equals(devConfigApi.getValueByKey("QL_SYS_DEFAULT_SMS_ENGINE"))){
                    try {
                        // 发送短信
                        devSmsApi.sendDynamicSms(phone, codeValue, paramMap);
                    } catch (Exception e) {
                        log.error(">>> 短信发送失败", e);
                    }
                }
            }
            // 获取邮箱
            String email = clientUser.getEmail();
            // 不为空才发送
            if(ObjectUtil.isAllNotEmpty(email, emailTemplateContent)){
                // 模板内容转为JSONObject
                JSONObject contentJSONObject = JSONUtil.parseObj(emailTemplateContent);
                // 定义变量参数
                JSONObject paramMap = JSONUtil.createObj().set("userEmail", email);
                // 获取格式化后的主题
                String subject = ClientEmailFormatUtl.format(contentJSONObject.getStr("subject"), paramMap);;
                // 获取格式化后的内容
                String content = ClientEmailFormatUtl.format(contentJSONObject.getStr("content"), paramMap);;
                try {
                    // 发送邮件
                    devEmailApi.sendDynamicHtmlEmail(email, subject, content);
                } catch (Exception e) {
                    log.error(">>> 邮件发送失败", e);
                }
            }
        });
    }

    /** 无推荐人时走三参注册，parentUserId 传空。 */
    @Override
    public void doRegister(String account, String password) {
        doRegister(account, password, null);
    }

    /**
     * 注册可带推荐人。注意：本方法不加外层事务。
     * 先完成建用户（提交后 biz 侧才能查到 CLIENT_USER），再 Feign 绑定推荐关系；
     * 若绑定失败则删除刚建用户。
     */
    @Override
    public void doRegister(String account, String password, Long parentUserId) {
        // 校验账号
        ClientLoginUser clientLoginUser = this.getUserByAccount(account);
        if (ObjectUtil.isNotEmpty(clientLoginUser)) {
            if (ClientUserStatusEnum.CANCELLED.getValue().equals(clientLoginUser.getUserStatus())) {
                ClientPasswordUtl.validNewPassword(password);
                restoreCancelledAccount(Long.valueOf(clientLoginUser.getId()));
                this.update(new LambdaUpdateWrapper<ClientUser>()
                        .eq(ClientUser::getId, Long.valueOf(clientLoginUser.getId()))
                        .set(ClientUser::getPassword, CommonCryptogramUtil.doHashValue(password)));
                return;
            }
            throw new CommonException("账号已存在");
        }
        // 校验密码
        ClientPasswordUtl.validNewPassword(password);
        // 根据账号密码创建用户（须先提交，供跨服务 bind 可见）
        ClientUser clientUser = this.createUserWithAccount(account, password);
        // 没带推荐人到此结束，不调跨服务绑定
        if (parentUserId == null) {
            return;
        }
        try {
            memberUserExtApi.bindReferrerOnRegister(String.valueOf(clientUser.getId()), String.valueOf(parentUserId));
        } catch (Exception ex) {
            // 绑定失败：删除刚创建用户和扩展行，避免孤儿账号
            this.removeById(clientUser.getId());
            clientUserExtService.remove(new LambdaQueryWrapper<ClientUserExt>()
                    .eq(ClientUserExt::getUserId, clientUser.getId()));
            if (ex instanceof CommonException) {
                throw (CommonException) ex;
            }
            throw new CommonException("绑定推荐人失败：{}", ex.getMessage());
        }
    }

    /**
     * 没有扩展行就补一条；有行但没 OTP 密钥则现场生成并加密保存。
     */
    @Override
    public ClientUserExt getOrCreateClientUserExt(Long userId) {
        ClientUserExt clientUserExt = clientUserExtService.getOne(new LambdaQueryWrapper<ClientUserExt>().eq(ClientUserExt::getUserId, userId));
        if(ObjectUtil.isEmpty(clientUserExt)){
            clientUserExt = clientUserExtService.createExtInfo(userId, ClientUserSourceFromTypeEnum.SYSTEM_ADD.getValue());
        } else {
            if(ObjectUtil.isEmpty(clientUserExt.getOtpSecretKey())){
                String otpSecretKeyEncrypt = CommonCryptogramUtil.doSm4CbcEncrypt(CommonOtpUtil.generateSecretKey());
                clientUserExt.setOtpSecretKey(otpSecretKeyEncrypt);
                clientUserExt.setHasBindOtp(ClientYesOrNoEnum.NO.getValue());
                clientUserExtService.updateById(clientUserExt);
            }
        }
        return clientUserExt;
    }

    /**
     * 获取验证码失效时间（单位：秒）
     *
     * @author xuyuxiang
     * @date 2026/7/24 11:30
     **/
    private long getValidCodeExpiredDuration() {
        // 默认5分钟
        int defaultExpiredTime = 5;
        // 获取配置验证码失效时间
        String configCaptchaExpiredDuration = devConfigApi.getValueByKey(QL_SYS_DEFAULT_CAPTCHA_EXPIRED_DURATION_FOR_C_KEY);
        // 判断是否为空
        if(ObjectUtil.isNotEmpty(configCaptchaExpiredDuration)){
            // 配置了则使用配置的失效时间
            defaultExpiredTime = Convert.toInt(configCaptchaExpiredDuration);
        }
        // 转为秒
        return defaultExpiredTime * 60L;
    }

    private static Long parseId(String id) {
        if (StrUtil.isBlank(id)) {
            return null;
        }
        return Long.valueOf(id);
    }

    private Long loginIdAsLong() {
        return parseId(StpClientUtil.getLoginIdAsString());
    }

    @Override
    public String cancelGetPhoneValidCode(String phone) {
        ClientUser clientUser = this.queryEntity(loginIdAsLong());
        requireOwnPhone(clientUser, phone);
        String phoneValidCode = RandomUtil.randomNumbers(6);
        String phoneValidCodeReqNo = IdWorker.getIdStr();
        long validCodeExpiredDuration = this.getValidCodeExpiredDuration();
        String smsTemplateCode = devConfigApi.getValueByKey(QL_SMS_TEMPLATE_VALID_CODE_RESET_PASSWORD_FOR_C_KEY);
        if (ObjectUtil.isEmpty(smsTemplateCode)) {
            throw new CommonException("请联系管理员配置重置密码验证码短信消息模板编码");
        }
        JSONObject contentJSONObject = JSONUtil.parseObj(smsTemplateCode);
        JSONObject paramMap = JSONUtil.createObj().set("userPhone", phone).set("validCode", phoneValidCode)
                .set("validTime", validCodeExpiredDuration / 60);
        paramMap.set("smsContent", contentJSONObject.getStr("content"));
        devSmsApi.sendDynamicSms(phone, contentJSONObject.getStr("code"), paramMap);
        commonCacheOperator.put(USER_VALID_CODE_CACHE_KEY + phone + StrUtil.UNDERLINE + phoneValidCodeReqNo,
                phoneValidCode, validCodeExpiredDuration);
        return phoneValidCodeReqNo;
    }

    @Override
    public void cancelAccount(String phone, String validCode, String validCodeReqNo) {
        ClientUser clientUser = this.queryEntity(loginIdAsLong());
        requireOwnPhone(clientUser, phone);
        validValidCode(phone, validCode, validCodeReqNo);
        this.update(new LambdaUpdateWrapper<ClientUser>()
                .eq(ClientUser::getId, clientUser.getId())
                .set(ClientUser::getUserStatus, ClientUserStatusEnum.CANCELLED.getValue()));
        StpClientUtil.logout(String.valueOf(clientUser.getId()));
    }

    @Override
    public void restoreCancelledAccount(Long userId) {
        if (userId == null) {
            return;
        }
        ClientUser clientUser = this.getById(userId);
        if (clientUser == null || !ClientUserStatusEnum.CANCELLED.getValue().equals(clientUser.getUserStatus())) {
            return;
        }
        this.update(new LambdaUpdateWrapper<ClientUser>()
                .eq(ClientUser::getId, userId)
                .set(ClientUser::getUserStatus, ClientUserStatusEnum.ENABLE.getValue()));
    }

    private void requireOwnPhone(ClientUser clientUser, String phone) {
        if (!PhoneUtil.isMobile(phone)) {
            throw new CommonException("手机号码：{}格式错误", phone);
        }
        String bound = StrUtil.blankToDefault(clientUser.getPhone(), clientUser.getAccount());
        if (!phone.equals(bound)) {
            throw new CommonException("请输入当前绑定手机号");
        }
    }
}
