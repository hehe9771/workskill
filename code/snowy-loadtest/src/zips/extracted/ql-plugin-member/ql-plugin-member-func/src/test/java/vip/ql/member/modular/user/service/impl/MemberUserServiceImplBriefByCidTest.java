package vip.ql.member.modular.user.service.impl;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;
import vip.ql.common.exception.CommonException;
import vip.ql.member.modular.user.entity.MemberClientUser;
import vip.ql.member.modular.user.mapper.MemberClientUserMapper;
import vip.ql.member.modular.user.result.MemberUserBriefResult;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class MemberUserServiceImplBriefByCidTest {

    private MemberUserServiceImpl service;
    private MemberClientUserMapper clientUserMapper;

    @BeforeEach
    void setUp() {
        service = new MemberUserServiceImpl();
        clientUserMapper = mock(MemberClientUserMapper.class);
        ReflectionTestUtils.setField(service, "memberClientUserMapper", clientUserMapper);
    }

    @Test
    void briefByCid_returnsUserMatchedByCode() {
        MemberClientUser user = new MemberClientUser();
        user.setId(88L);
        user.setCid(10086);
        user.setNickname("青蓝");
        user.setPhone("13800000000");
        user.setAccount("ql");
        user.setAvatar("avatar.png");
        user.setUserStatus("ENABLE");
        when(clientUserMapper.selectBriefByCid(10086)).thenReturn(user);

        MemberUserBriefResult result = service.briefByCid(" 10086 ");

        assertEquals(88L, result.getId());
        assertEquals(10086, result.getCid());
        assertEquals("青蓝", result.getNickname());
        assertEquals("13800000000", result.getPhone());
        assertEquals("ql", result.getAccount());
    }

    @Test
    void briefByCid_rejectsSnowflakeId() {
        CommonException ex = assertThrows(CommonException.class,
                () -> service.briefByCid("1987654321098765432"));

        assertEquals("请输入用户编码", ex.getMessage());
        verify(clientUserMapper, never()).selectBriefByCid(org.mockito.ArgumentMatchers.any());
    }

    @Test
    void briefByCid_rejectsUnknownCode() {
        when(clientUserMapper.selectBriefByCid(999)).thenReturn(null);

        CommonException ex = assertThrows(CommonException.class, () -> service.briefByCid("999"));

        assertEquals("未找到该用户", ex.getMessage());
    }
}
