package vip.ql.shop.modular.meeting;

import org.junit.jupiter.api.Test;
import vip.ql.common.exception.CommonException;

import java.time.Instant;
import java.util.Date;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

class MeetingSignupRulesTest {

    @Test
    void cidRejectsBlankAndNonInteger() {
        assertThrows(CommonException.class, () -> MeetingSignupRules.parseCid(""));
        assertThrows(CommonException.class, () -> MeetingSignupRules.parseCid("12a"));
        assertEquals(10001, MeetingSignupRules.parseCid("10001"));
    }

    @Test
    void nameFallsBackToNickname() {
        assertEquals("李四", MeetingSignupRules.memberName("", "李四"));
        CommonException ex = assertThrows(CommonException.class, () -> MeetingSignupRules.memberName(" ", null));
        assertEquals("该会员没有姓名，不能报名", ex.getMessage());
    }

    @Test
    void disabledMemberRejected() {
        CommonException ex = assertThrows(CommonException.class, () -> MeetingSignupRules.assertEnabled("DISABLE"));
        assertEquals("该会员已停用", ex.getMessage());
    }

    @Test
    void requiredSkuAndPhone() {
        CommonException sku = assertThrows(CommonException.class, () -> MeetingSignupRules.assertSku("Y", null));
        assertEquals("请选择套餐", sku.getMessage());
        MeetingSignupRules.assertSku("N", null);
        MeetingSignupRules.assertSku("Y", 1L);
        assertThrows(CommonException.class, () -> MeetingSignupRules.assertPhone("123"));
    }

    @Test
    void emptySignupEndStaysEmpty() {
        Date meetingStart = Date.from(Instant.parse("2026-11-01T02:00:00Z"));
        Date signupEnd = Date.from(Instant.parse("2026-10-20T00:00:00Z"));
        org.junit.jupiter.api.Assertions.assertNull(MeetingSignupRules.effectiveSignupEnd(null, meetingStart));
        assertEquals(signupEnd, MeetingSignupRules.effectiveSignupEnd(signupEnd, meetingStart));
    }

    @Test
    void windowMessages() {
        Date meetingStart = Date.from(Instant.parse("2026-11-01T00:00:00Z"));
        Date signupStart = Date.from(Instant.parse("2026-10-01T00:00:00Z"));
        Date signupEnd = Date.from(Instant.parse("2026-10-20T00:00:00Z"));
        CommonException early = assertThrows(CommonException.class,
                () -> MeetingSignupRules.assertWindow(Date.from(Instant.parse("2026-09-01T00:00:00Z")),
                        signupStart, signupEnd, meetingStart));
        assertEquals("报名未开始", early.getMessage());
        CommonException late = assertThrows(CommonException.class,
                () -> MeetingSignupRules.assertWindow(Date.from(Instant.parse("2026-10-21T00:00:00Z")),
                        signupStart, signupEnd, meetingStart));
        assertEquals("报名已截止", late.getMessage());
        MeetingSignupRules.assertWindow(signupEnd, signupStart, signupEnd, meetingStart);
        CommonException atMeetingStart = assertThrows(CommonException.class,
                () -> MeetingSignupRules.assertWindow(meetingStart, null, null, meetingStart));
        assertEquals("报名已截止", atMeetingStart.getMessage());
        MeetingSignupRules.assertWindow(Date.from(Instant.parse("2026-10-31T00:00:00Z")), null, null, meetingStart);
    }

    @Test
    void cidRejectsTenDigitsWithMissingUserMessage() {
        CommonException ex = assertThrows(CommonException.class, () -> MeetingSignupRules.parseCid("1000000000"));
        assertEquals("用户编码不存在", ex.getMessage());
    }

    @Test
    void namePrefersRealName() {
        assertEquals("张三", MeetingSignupRules.memberName("张三", "李四"));
    }

    @Test
    void enabledMemberPasses() {
        MeetingSignupRules.assertEnabled("ENABLE");
    }

    @Test
    void phoneAcceptsMainlandMobile() {
        CommonException ex = assertThrows(CommonException.class, () -> MeetingSignupRules.assertPhone("123"));
        assertEquals("请填写正确的手机号", ex.getMessage());
        MeetingSignupRules.assertPhone("13800138000");
    }

    @Test
    void genderOnlyMaleOrFemale() {
        MeetingSignupRules.assertGender("MALE");
        MeetingSignupRules.assertGender("FEMALE");
        CommonException ex = assertThrows(CommonException.class, () -> MeetingSignupRules.assertGender("M"));
        assertEquals("请选择性别", ex.getMessage());
    }

    @Test
    void regionRequiresAllThree() {
        CommonException ex = assertThrows(CommonException.class, () -> MeetingSignupRules.assertRegion("11", "1101", " "));
        assertEquals("请选择省市区", ex.getMessage());
        MeetingSignupRules.assertRegion("11", "1101", "110101");
    }

    @Test
    void scheduleRejectsEachViolationSeparately() {
        Date meetingStart = Date.from(Instant.parse("2026-11-01T00:00:00Z"));
        Date meetingEnd = Date.from(Instant.parse("2026-11-01T08:00:00Z"));
        CommonException endNotAfterStart = assertThrows(CommonException.class,
                () -> MeetingSignupRules.assertSchedule(meetingStart, meetingStart, null, null));
        assertEquals("会议结束时间必须晚于开始时间", endNotAfterStart.getMessage());

        CommonException signupEndsAtMeeting = assertThrows(CommonException.class,
                () -> MeetingSignupRules.assertSchedule(meetingStart, meetingEnd, null, meetingStart));
        assertEquals("报名结束必须早于会议开始", signupEndsAtMeeting.getMessage());

        CommonException signupStartsAtMeeting = assertThrows(CommonException.class,
                () -> MeetingSignupRules.assertSchedule(meetingStart, meetingEnd, meetingStart, null));
        assertEquals("报名开始必须早于会议开始", signupStartsAtMeeting.getMessage());

        Date signupStart = Date.from(Instant.parse("2026-10-20T00:00:00Z"));
        Date signupEndEarly = Date.from(Instant.parse("2026-10-19T00:00:00Z"));
        CommonException signupOrder = assertThrows(CommonException.class,
                () -> MeetingSignupRules.assertSchedule(meetingStart, meetingEnd, signupStart, signupEndEarly));
        assertEquals("报名结束必须晚于报名开始", signupOrder.getMessage());

        Date signupEnd = Date.from(Instant.parse("2026-10-25T00:00:00Z"));
        MeetingSignupRules.assertSchedule(meetingStart, meetingEnd, signupStart, signupEnd);
        MeetingSignupRules.assertSchedule(meetingStart, meetingEnd, null, null);
    }

    @Test
    void signupIntervalMustEndBeforeMeetingStart() {
        Date meetingStart = Date.from(Instant.parse("2026-11-01T00:00:00Z"));
        Date meetingEnd = Date.from(Instant.parse("2026-11-01T08:00:00Z"));
        CommonException ex = assertThrows(CommonException.class,
                () -> MeetingSignupRules.assertSchedule(meetingStart, meetingEnd, null, meetingStart));
        assertEquals("报名结束必须早于会议开始", ex.getMessage());
    }

    @Test
    void capacityZeroRejected() {
        assertThrows(CommonException.class, () -> MeetingSignupRules.capacity(0));
        assertNull(MeetingSignupRules.capacity(null));
        assertEquals(20, MeetingSignupRules.capacity(20));
    }

    @Test
    void lookupUsesCidOnly() {
        MeetingMemberQuery query = MeetingSignupRules.memberQuery("10001");
        assertEquals(10001, query.cid());
        assertEquals("10001", query.keyword());
    }

    @Test
    void lookupRejectsPhoneShapedCode() {
        assertThrows(CommonException.class, () -> MeetingSignupRules.memberQuery("13800138000"));
    }

    @Test
    void foundCidMustEqualRequestedCode() {
        MeetingSignupRules.assertFoundCid(10001, 10001);
        CommonException missing = assertThrows(CommonException.class,
                () -> MeetingSignupRules.assertFoundCid(null, 10001));
        assertEquals("用户编码不存在", missing.getMessage());
        CommonException other = assertThrows(CommonException.class,
                () -> MeetingSignupRules.assertFoundCid(20002, 10001));
        assertEquals("用户编码不存在", other.getMessage());
    }

    @Test
    void duplicateMemberInOneSubmitRejected() {
        CommonException ex = assertThrows(CommonException.class,
                () -> MeetingSignupRules.assertDistinct(List.of(7L, 7L)));
        assertEquals("参会人重复", ex.getMessage());
    }

    @Test
    void atLeastOneAttendee() {
        CommonException ex = assertThrows(CommonException.class,
                () -> MeetingSignupRules.assertDistinct(List.of()));
        assertEquals("请添加参会人", ex.getMessage());
    }
}
