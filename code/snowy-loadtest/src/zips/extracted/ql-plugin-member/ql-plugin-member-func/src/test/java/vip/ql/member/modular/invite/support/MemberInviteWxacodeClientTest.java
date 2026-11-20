package vip.ql.member.modular.invite.support;

import org.junit.jupiter.api.Test;
import vip.ql.common.exception.CommonException;

import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MemberInviteWxacodeClientTest {

    @Test
    void inviteScene_keepsAccount() {
        assertEquals("13800138000", MemberInviteWxacodeClient.inviteScene(" 13800138000 "));
    }

    @Test
    void inviteScene_rejectsBlankTooLongOrUnsupportedCharacters() {
        assertThrows(CommonException.class, () -> MemberInviteWxacodeClient.inviteScene(" "));
        assertThrows(CommonException.class, () -> MemberInviteWxacodeClient.inviteScene("a".repeat(33)));
        assertThrows(CommonException.class, () -> MemberInviteWxacodeClient.inviteScene("邀请人"));
    }

    @Test
    void jsonErrorBodyIsNotAnImage() {
        byte[] body = "{\"errcode\":41030,\"errmsg\":\"invalid page\"}".getBytes(StandardCharsets.UTF_8);
        assertTrue(MemberInviteWxacodeClient.isJsonPayload("application/json", body));
        assertTrue(MemberInviteWxacodeClient.isJsonPayload(null, body));
    }

    @Test
    void pngBodyIsAnImage() {
        byte[] body = new byte[] {(byte) 0x89, 0x50, 0x4e, 0x47};
        assertFalse(MemberInviteWxacodeClient.isJsonPayload("image/png", body));
    }
}
