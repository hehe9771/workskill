package vip.ql.client.modular.user.service.impl;

import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import org.apache.ibatis.builder.MapperBuilderAssistant;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import vip.ql.auth.core.util.StpClientUtil;
import vip.ql.client.core.util.ClientPasswordUtl;
import vip.ql.client.modular.user.entity.ClientUser;
import vip.ql.client.modular.user.param.ClientUserAddParam;
import vip.ql.client.modular.user.param.ClientUserUpdatePwdByOldParam;
import vip.ql.client.modular.user.service.ClientUserCidAllocator;
import vip.ql.client.modular.user.service.ClientUserExtService;
import vip.ql.client.modular.user.service.ClientUserPasswordService;
import vip.ql.actionlog.feign.ActionLogFeign;
import vip.ql.common.exception.CommonException;
import vip.ql.common.util.CommonCryptogramUtil;
import vip.ql.dev.api.DevConfigApi;

import java.lang.reflect.Field;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.verify;

/**
 * 登录密码首次设置/修改定向测试：未设置过密码的用户不校验原密码直接设置，已设置的用户保持原密码校验。
 */
class ClientUserPasswordUpdateTest {

    private static final Long LOGIN_ID = 1L;

    @BeforeAll
    static void initMybatisPlusLambdaCache() {
        // 纯单测环境无 Spring/MP 启动流程，手动初始化实体 TableInfo 以支持 LambdaUpdateWrapper
        TableInfoHelper.initTableInfo(new MapperBuilderAssistant(new MybatisConfiguration(), ""), ClientUser.class);
    }

    private final ClientUserExtService clientUserExtService = Mockito.mock(ClientUserExtService.class);
    private final ClientUserPasswordService clientUserPasswordService = Mockito.mock(ClientUserPasswordService.class);
    private final DevConfigApi devConfigApi = Mockito.mock(DevConfigApi.class);
    private final ActionLogFeign actionLogFeign = Mockito.mock(ActionLogFeign.class);

    private static void inject(Object target, String fieldName, Object value) throws Exception {
        Field field = target.getClass().getDeclaredField(fieldName);
        field.setAccessible(true);
        field.set(target, value);
    }

    private ClientUserServiceImpl serviceWith(ClientUser user) throws Exception {
        ClientUserServiceImpl service = spy(new ClientUserServiceImpl());
        doReturn(user).when(service).queryEntity(LOGIN_ID);
        doReturn(true).when(service).update(any(LambdaUpdateWrapper.class));
        inject(service, "clientUserExtService", clientUserExtService);
        inject(service, "clientUserPasswordService", clientUserPasswordService);
        inject(service, "devConfigApi", devConfigApi);
        inject(service, "actionLogFeign", actionLogFeign);
        return service;
    }

    private static ClientUser userWithPassword(String password) {
        ClientUser user = new ClientUser();
        user.setId(LOGIN_ID);
        user.setPassword(password);
        user.setAccount("13800000001");
        user.setName("测试用户");
        user.setPhone(null);
        user.setEmail(null);
        return user;
    }

    private static ClientUserUpdatePwdByOldParam param(String oldPassword, String newPassword) {
        ClientUserUpdatePwdByOldParam p = new ClientUserUpdatePwdByOldParam();
        p.setPassword(oldPassword);
        p.setNewPassword(newPassword);
        return p;
    }

    @Test
    void firstSetWithoutOldPasswordUpdatesDirectly() throws Exception {
        ClientUserServiceImpl service = serviceWith(userWithPassword(null));
        try (var passwordUtl = mockStatic(ClientPasswordUtl.class);
             var stp = mockStatic(StpClientUtil.class)) {
            passwordUtl.when(() -> ClientPasswordUtl.validUpdatePasswordValidType(anyString())).thenAnswer(inv -> null);
            passwordUtl.when(() -> ClientPasswordUtl.validNewPassword(any(ClientUser.class), anyString())).thenAnswer(inv -> null);
            stp.when(StpClientUtil::getLoginIdAsString).thenReturn("1");
            stp.when(() -> StpClientUtil.logout(anyString())).thenAnswer(inv -> null);

            service.updatePasswordByOld(param(null, "New@1234a"));

            verify(service).update(any(LambdaUpdateWrapper.class));
            // 首次设置不打断当前登录会话
            stp.verify(() -> StpClientUtil.logout(anyString()), never());
            verify(clientUserPasswordService).insertUserPasswordHistory(LOGIN_ID, "New@1234a");
            verify(clientUserExtService).updatePasswordLastTime(LOGIN_ID);
        }
    }

    @Test
    void wrongOldPasswordRejected() throws Exception {
        ClientUser user = userWithPassword(CommonCryptogramUtil.doHashValue("Old@1234a"));
        ClientUserServiceImpl service = serviceWith(user);
        try (var passwordUtl = mockStatic(ClientPasswordUtl.class);
             var stp = mockStatic(StpClientUtil.class)) {
            passwordUtl.when(() -> ClientPasswordUtl.validUpdatePasswordValidType(anyString())).thenAnswer(inv -> null);
            stp.when(StpClientUtil::getLoginIdAsString).thenReturn("1");

            assertThrows(CommonException.class, () -> service.updatePasswordByOld(param("Wrong@1234", "New@1234a")));
        }
        verify(service, never()).update(any(LambdaUpdateWrapper.class));
    }

    @Test
    void blankOldPasswordRejectedWhenAlreadySet() throws Exception {
        ClientUser user = userWithPassword(CommonCryptogramUtil.doHashValue("Old@1234a"));
        ClientUserServiceImpl service = serviceWith(user);
        try (var passwordUtl = mockStatic(ClientPasswordUtl.class);
             var stp = mockStatic(StpClientUtil.class)) {
            passwordUtl.when(() -> ClientPasswordUtl.validUpdatePasswordValidType(anyString())).thenAnswer(inv -> null);
            stp.when(StpClientUtil::getLoginIdAsString).thenReturn("1");

            assertThrows(CommonException.class, () -> service.updatePasswordByOld(param(null, "New@1234a")));
        }
        verify(service, never()).update(any(LambdaUpdateWrapper.class));
    }

    @Test
    void correctOldPasswordUpdatesAndLogsOut() throws Exception {
        ClientUser user = userWithPassword(CommonCryptogramUtil.doHashValue("Old@1234a"));
        ClientUserServiceImpl service = serviceWith(user);
        try (var passwordUtl = mockStatic(ClientPasswordUtl.class);
             var stp = mockStatic(StpClientUtil.class)) {
            passwordUtl.when(() -> ClientPasswordUtl.validUpdatePasswordValidType(anyString())).thenAnswer(inv -> null);
            passwordUtl.when(() -> ClientPasswordUtl.validNewPassword(any(ClientUser.class), anyString())).thenAnswer(inv -> null);
            stp.when(StpClientUtil::getLoginIdAsString).thenReturn("1");
            stp.when(() -> StpClientUtil.logout(anyString())).thenAnswer(inv -> null);

            service.updatePasswordByOld(param("Old@1234a", "New@1234a"));

            verify(service).update(any(LambdaUpdateWrapper.class));
            stp.verify(() -> StpClientUtil.logout("1"));
            verify(clientUserPasswordService).insertUserPasswordHistory(LOGIN_ID, "New@1234a");
        }
    }

    @Test
    void isUserPasswordSetReflectsPasswordPresence() throws Exception {
        ClientUserServiceImpl notSet = serviceWith(userWithPassword(null));
        ClientUserServiceImpl set = serviceWith(userWithPassword("somehash"));
        try (var stp = mockStatic(StpClientUtil.class)) {
            stp.when(StpClientUtil::getLoginIdAsString).thenReturn("1");
            assertFalse(notSet.isUserPasswordSet());
            assertTrue(set.isUserPasswordSet());
        }
    }

    @Test
    void addWithoutPassword_leavesPasswordNull() throws Exception {
        ClientUserServiceImpl service = serviceWith(userWithPassword(null));
        ClientUserCidAllocator cidAllocator = Mockito.mock(ClientUserCidAllocator.class);
        Mockito.when(cidAllocator.nextCid()).thenReturn(100001);
        inject(service, "clientUserCidAllocator", cidAllocator);
        doReturn(0L).when(service).count(any(Wrapper.class));
        doReturn(true).when(service).save(any(ClientUser.class));

        try (var passwordUtl = mockStatic(ClientPasswordUtl.class)) {
            service.add(addParam(null), "SYSTEM_ADD");
            // 未传密码不再取系统默认密码
            passwordUtl.verify(() -> ClientPasswordUtl.getDefaultPassword(), never());
        }

        var captor = org.mockito.ArgumentCaptor.forClass(ClientUser.class);
        verify(service).save(captor.capture());
        assertNull(captor.getValue().getPassword());
    }

    @Test
    void addWithPassword_hashesAndSaves() throws Exception {
        ClientUserServiceImpl service = serviceWith(userWithPassword(null));
        ClientUserCidAllocator cidAllocator = Mockito.mock(ClientUserCidAllocator.class);
        Mockito.when(cidAllocator.nextCid()).thenReturn(100001);
        inject(service, "clientUserCidAllocator", cidAllocator);
        doReturn(0L).when(service).count(any(Wrapper.class));
        doReturn(true).when(service).save(any(ClientUser.class));

        service.add(addParam("Pass@1234a"), "SYSTEM_ADD");

        var captor = org.mockito.ArgumentCaptor.forClass(ClientUser.class);
        verify(service).save(captor.capture());
        assertEquals(CommonCryptogramUtil.doHashValue("Pass@1234a"), captor.getValue().getPassword());
    }

    private static ClientUserAddParam addParam(String password) {
        ClientUserAddParam p = new ClientUserAddParam();
        p.setAccount("13800000001");
        p.setName("测试用户");
        p.setPassword(password);
        return p;
    }
}
