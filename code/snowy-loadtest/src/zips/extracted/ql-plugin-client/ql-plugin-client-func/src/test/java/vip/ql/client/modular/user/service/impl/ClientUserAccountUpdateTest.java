package vip.ql.client.modular.user.service.impl;

import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import org.apache.ibatis.builder.MapperBuilderAssistant;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import vip.ql.auth.core.util.StpClientUtil;
import vip.ql.client.modular.user.entity.ClientUser;
import vip.ql.client.modular.user.param.ClientUserUpdateInfoParam;
import vip.ql.common.exception.CommonException;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.verify;

/**
 * 个人资料编辑：用户名（account）修改与重复检测定向测试。
 */
class ClientUserAccountUpdateTest {

    private static final Long LOGIN_ID = 1L;

    @BeforeAll
    static void initMybatisPlusLambdaCache() {
        // 纯单测环境无 Spring/MP 启动流程，手动初始化实体 TableInfo 以支持 LambdaUpdateWrapper
        TableInfoHelper.initTableInfo(new MapperBuilderAssistant(new MybatisConfiguration(), ""), ClientUser.class);
    }

    private static ClientUserServiceImpl serviceReturning(ClientUser user, long duplicateCount) {
        ClientUserServiceImpl service = spy(new ClientUserServiceImpl());
        doReturn(user).when(service).queryEntity(LOGIN_ID);
        doReturn(duplicateCount).when(service).count(any(Wrapper.class));
        doReturn(true).when(service).update(any(LambdaUpdateWrapper.class));
        return service;
    }

    private static ClientUser currentUser(String account) {
        ClientUser user = new ClientUser();
        user.setId(LOGIN_ID);
        user.setAccount(account);
        return user;
    }

    private static ClientUserUpdateInfoParam param(String account) {
        ClientUserUpdateInfoParam p = new ClientUserUpdateInfoParam();
        p.setId(LOGIN_ID);
        p.setName("张三");
        p.setNickname("张三");
        p.setAccount(account);
        return p;
    }

    @Test
    void updateUserInfo_duplicateAccountRejected() {
        ClientUserServiceImpl service = serviceReturning(currentUser("old"), 1L);
        try (var mocked = mockStatic(StpClientUtil.class)) {
            mocked.when(StpClientUtil::getLoginIdAsString).thenReturn("1");
            assertThrows(CommonException.class, () -> service.updateUserInfo(param("taken")));
        }
        verify(service, never()).update(any(LambdaUpdateWrapper.class));
    }

    @Test
    void updateUserInfo_freeAccountUpdates() {
        ClientUserServiceImpl service = serviceReturning(currentUser("old"), 0L);
        try (var mocked = mockStatic(StpClientUtil.class)) {
            mocked.when(StpClientUtil::getLoginIdAsString).thenReturn("1");
            service.updateUserInfo(param("fresh"));
        }
        verify(service).update(any(LambdaUpdateWrapper.class));
    }

    @Test
    void checkAccountUsable_sameAsOwnAccountReturnsTrue() {
        ClientUserServiceImpl service = serviceReturning(currentUser("mine"), 1L);
        try (var mocked = mockStatic(StpClientUtil.class)) {
            mocked.when(StpClientUtil::getLoginIdAsString).thenReturn("1");
            assertTrue(service.checkAccountUsable("mine"));
        }
        // 与自己账号相同不触发查重
        verify(service, never()).count(any(Wrapper.class));
    }

    @Test
    void checkAccountUsable_occupiedReturnsFalse() {
        ClientUserServiceImpl service = serviceReturning(currentUser("mine"), 1L);
        try (var mocked = mockStatic(StpClientUtil.class)) {
            mocked.when(StpClientUtil::getLoginIdAsString).thenReturn("1");
            assertFalse(service.checkAccountUsable("taken"));
        }
    }

    @Test
    void checkAccountUsable_freeReturnsTrue() {
        ClientUserServiceImpl service = serviceReturning(currentUser("mine"), 0L);
        try (var mocked = mockStatic(StpClientUtil.class)) {
            mocked.when(StpClientUtil::getLoginIdAsString).thenReturn("1");
            assertTrue(service.checkAccountUsable("fresh"));
        }
    }

    @Test
    void updateUserInfo_accountTrimmedBeforeWrite() {
        ClientUserServiceImpl service = serviceReturning(currentUser("old"), 0L);
        try (var mocked = mockStatic(StpClientUtil.class)) {
            mocked.when(StpClientUtil::getLoginIdAsString).thenReturn("1");
            service.updateUserInfo(param(" fresh "));
        }
        var captor = org.mockito.ArgumentCaptor.forClass(LambdaUpdateWrapper.class);
        verify(service).update(captor.capture());
        var params = captor.getValue().getParamNameValuePairs();
        assertTrue(params.containsValue("fresh"));
        assertFalse(params.containsValue(" fresh "));
    }

    @Test
    void checkAccountUsable_trimsInputBeforeCompare() {
        ClientUserServiceImpl service = serviceReturning(currentUser("mine"), 0L);
        try (var mocked = mockStatic(StpClientUtil.class)) {
            mocked.when(StpClientUtil::getLoginIdAsString).thenReturn("1");
            // 带空格输入与自己的账号 trim 后相同，视为可用且不触发查重
            assertTrue(service.checkAccountUsable(" mine "));
        }
        verify(service, never()).count(any(Wrapper.class));
    }
}
