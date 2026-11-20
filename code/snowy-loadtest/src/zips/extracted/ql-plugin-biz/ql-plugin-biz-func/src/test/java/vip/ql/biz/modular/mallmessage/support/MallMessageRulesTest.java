/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.biz.modular.mallmessage.support;

import org.junit.jupiter.api.Test;
import vip.ql.common.exception.CommonException;

import java.util.Date;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MallMessageRulesTest {

    @Test
    void systemNoticeClearsAudienceAndJump() {
        MallMessageDraft draft = base();
        draft.setMessageType("SYSTEM");
        draft.setTargetType(10);
        draft.setJumpType("WAIT");
        draft.setJumpUrl("/pages/x");
        MallMessageDraft out = MallMessageRules.normalize(draft);
        assertEquals(0, out.getTargetType());
        assertEquals("", out.getJumpUrl());
    }

    @Test
    void scheduledSendRequiresTime() {
        MallMessageDraft draft = base();
        draft.setSendMode("SCHEDULED");
        draft.setSendTime(null);
        CommonException ex = assertThrows(CommonException.class, () -> MallMessageRules.validate(draft));
        assertEquals("请选择定时发送时间", ex.getMessage());
    }

    @Test
    void internalJumpRequiresUrl() {
        MallMessageDraft draft = base();
        draft.setJumpType("INTERNAL");
        draft.setJumpUrl("  ");
        CommonException ex = assertThrows(CommonException.class, () -> MallMessageRules.validate(draft));
        assertEquals("请输入跳转地址", ex.getMessage());
    }

    @Test
    void emptyRichTextRejected() {
        MallMessageDraft draft = base();
        draft.setContent("<p><br></p>");
        CommonException ex = assertThrows(CommonException.class, () -> MallMessageRules.validate(draft));
        assertEquals("请输入通知正文", ex.getMessage());
    }

    @Test
    void imageOnlyContentIsValid() {
        MallMessageDraft draft = base();
        draft.setContent("<p><img src=\"a.png\"></p>");
        assertDoesNotThrow(() -> MallMessageRules.validate(draft));
    }

    @Test
    void businessCannotTargetAll() {
        assertEquals(10, MallMessageRules.normalizeTarget("BUSINESS", 0));
        assertEquals(60, MallMessageRules.normalizeTarget("BUSINESS", 60));
        assertEquals(0, MallMessageRules.normalizeTarget("SYSTEM", 60));
        assertEquals(0, MallMessageRules.normalizeTarget("ACTIVITY", 0));
        assertEquals(10, MallMessageRules.normalizeTarget("MEETING", 0));
        assertEquals(10, MallMessageRules.normalizeTarget("MEETING", null));
    }

    @Test
    void gradeAndUsersRequired() {
        MallMessageDraft grade = base();
        grade.setMessageType("ACTIVITY");
        grade.setTargetType(10);
        grade.setTargetIds(List.of());
        assertEquals("请选择用户角色", assertThrows(CommonException.class, () -> MallMessageRules.validate(grade)).getMessage());
        MallMessageDraft users = base();
        users.setMessageType("ACTIVITY");
        users.setTargetType(60);
        users.setTargetIds(List.of());
        assertEquals("请选择指定人员", assertThrows(CommonException.class, () -> MallMessageRules.validate(users)).getMessage());
    }

    @Test
    void statusActions() {
        assertTrue(MallMessageRules.canEdit(10));
        assertTrue(MallMessageRules.canEdit(50));
        assertFalse(MallMessageRules.canEdit(30));
        assertTrue(MallMessageRules.canPublish(10));
        assertTrue(MallMessageRules.canPublish(50));
        assertFalse(MallMessageRules.canPublish(30));
        assertTrue(MallMessageRules.canWithdraw(30));
        assertFalse(MallMessageRules.canWithdraw(10));
    }

    @Test
    void homePushOnlyForHighPriority() {
        assertNull(MallMessageRules.homePushJson(1, 1, 1));
        assertEquals("{\"type\":2,\"popupCycle\":3}", MallMessageRules.homePushJson(2, 2, 3));
    }

    @Test
    void visibility() {
        Date now = new Date();
        MallMessageSnapshot published = snap(30, minutesAgo(now, 5), null, 0, List.of());
        assertTrue(MallMessageRules.visible(published, viewer("L1", "MEMBER", 9L), now));
        MallMessageSnapshot future = snap(30, minutesAgo(now, -30), null, 0, List.of());
        assertFalse(MallMessageRules.visible(future, viewer("L1", "MEMBER", 9L), now));
        MallMessageSnapshot expired = snap(30, minutesAgo(now, 60), minutesAgo(now, 1), 0, List.of());
        assertFalse(MallMessageRules.visible(expired, viewer("L1", "MEMBER", 9L), now));
        MallMessageSnapshot grade = snap(30, minutesAgo(now, 5), null, 10, List.of("providerB"));
        assertFalse(MallMessageRules.visible(grade, viewer("L1", "MEMBER", 9L), now));
        assertTrue(MallMessageRules.visible(grade, viewer("L1", "MEMBER", 9L, "providerB"), now));
        MallMessageSnapshot leader = snap(30, minutesAgo(now, 5), null, 10, List.of("custom_stationmaster"));
        assertTrue(MallMessageRules.visible(leader, viewer("L1", "MEMBER", 9L, "providerA"), now));
        MallMessageSnapshot agent = snap(30, minutesAgo(now, 5), null, 20, List.of());
        assertTrue(MallMessageRules.visible(agent, viewer("L1", "CITY_AGENT", 9L), now));
        assertFalse(MallMessageRules.visible(agent, viewer("L1", "MEMBER", 9L), now));
        MallMessageSnapshot named = snap(30, minutesAgo(now, 5), null, 60, List.of("9"));
        assertTrue(MallMessageRules.visible(named, viewer("L1", "MEMBER", 9L), now));
        assertFalse(MallMessageRules.visible(named, viewer("L1", "MEMBER", 8L), now));
        assertFalse(MallMessageRules.visible(snap(50, minutesAgo(now, 5), null, 0, List.of()), viewer("L1", "MEMBER", 9L), now));
    }

    private static MallMessageDraft base() {
        MallMessageDraft draft = new MallMessageDraft();
        draft.setTitle("公告");
        draft.setMessageType("SYSTEM");
        draft.setPriority(1);
        draft.setContent("<p>你好</p>");
        draft.setJumpType("WAIT");
        draft.setSendMode("IMMEDIATE");
        draft.setTargetType(0);
        return draft;
    }

    private static MallMessageSnapshot snap(int status, Date sendTime, Date expireTime, int targetType, List<String> targetIds) {
        MallMessageSnapshot snapshot = new MallMessageSnapshot();
        snapshot.setStatus(status);
        snapshot.setSendTime(sendTime);
        snapshot.setExpireTime(expireTime);
        snapshot.setTargetType(targetType);
        snapshot.setTargetIds(targetIds);
        return snapshot;
    }

    private static MallMessageViewer viewer(String benefitLevel, String identityTag, Long userId, String... roles) {
        MallMessageViewer viewer = new MallMessageViewer();
        viewer.setBenefitLevel(benefitLevel);
        viewer.setIdentityTag(identityTag);
        viewer.setUserId(userId);
        viewer.setRoleCodes(roles == null || roles.length == 0 ? Set.of() : Set.of(roles));
        return viewer;
    }

    private static Date minutesAgo(Date now, int minutes) {
        return new Date(now.getTime() - minutes * 60_000L);
    }
}
