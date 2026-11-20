package vip.ql.member.modular.invite.service.impl;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;
import vip.ql.common.exception.CommonException;
import vip.ql.member.modular.invite.result.MemberInvitePreviewResult;
import vip.ql.member.modular.invite.result.MemberInviteQrcodeResult;
import vip.ql.member.modular.invite.support.MemberInviteWxacodeClient;
import vip.ql.member.modular.user.entity.MemberClientUser;
import vip.ql.member.modular.user.mapper.MemberClientUserMapper;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class MemberInviteServiceImplTest {

    private MemberClientUserMapper mapper;
    private MemberInviteWxacodeClient wxacodeClient;
    private MemberInviteServiceImpl service;

    @BeforeEach
    void setUp() {
        mapper = mock(MemberClientUserMapper.class);
        wxacodeClient = mock(MemberInviteWxacodeClient.class);
        service = new MemberInviteServiceImpl();
        ReflectionTestUtils.setField(service, "memberClientUserMapper", mapper);
        ReflectionTestUtils.setField(service, "memberInviteWxacodeClient", wxacodeClient);
        ReflectionTestUtils.setField(service, "h5Origin", "https://h5.example.com");
        when(wxacodeClient.createInviteCode("13800138000")).thenReturn("aW1hZ2U=");
    }

    @Test
    void qrcode_usesAccountAsInviteCode() {
        MemberClientUser user = new MemberClientUser();
        user.setId(1L);
        user.setAccount("13800138000");
        user.setName("测试用");
        user.setAvatar("https://img/a.png");
        when(mapper.selectById(1L)).thenReturn(user);

        MemberInviteQrcodeResult result = service.qrcode(1L);

        assertEquals("13800138000", result.getInviteCode());
        assertEquals("https://h5.example.com/pages/auth/register/index?invite=13800138000", result.getInviteUrl());
        assertEquals("aW1hZ2U=", result.getImageBase64());
        verify(wxacodeClient).createInviteCode("13800138000");
        assertNull(result.getQrImageUrl());
        assertEquals("测试用", result.getNickname());
        assertEquals("https://img/a.png", result.getAvatar());
    }

    @Test
    void qrcode_blankAccount_throws() {
        MemberClientUser user = new MemberClientUser();
        user.setId(1L);
        user.setAccount(" ");
        when(mapper.selectById(1L)).thenReturn(user);

        assertThrows(CommonException.class, () -> service.qrcode(1L));
    }

    @Test
    void preview_validAccount() {
        MemberClientUser user = new MemberClientUser();
        user.setAccount("alice");
        user.setNickname("爱丽丝");
        when(mapper.selectOne(any())).thenReturn(user);

        MemberInvitePreviewResult result = service.preview("alice");

        assertTrue(result.isValid());
        assertEquals("alice", result.getInviteCode());
        assertEquals("爱丽丝", result.getNickname());
    }

    @Test
    void preview_invalidAccount() {
        when(mapper.selectOne(any())).thenReturn(null);

        MemberInvitePreviewResult result = service.preview("nobody");

        assertFalse(result.isValid());
        assertEquals("nobody", result.getInviteCode());
    }
}
