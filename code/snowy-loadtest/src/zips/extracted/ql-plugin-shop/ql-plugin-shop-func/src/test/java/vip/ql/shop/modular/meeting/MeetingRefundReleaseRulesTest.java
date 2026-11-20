package vip.ql.shop.modular.meeting;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MeetingRefundReleaseRulesTest {

    @Test
    void partialRefundReleasesMatchedAttendeesOnly() {
        List<Long> released = MeetingRefundReleaseRules.attendeeIds(
                List.of(attendee(1L, 11L), attendee(2L, 12L), attendee(3L, null)),
                List.of(11L), false);
        assertEquals(List.of(1L), released);
    }

    @Test
    void fullRefundReleasesAttendeesWithoutProduct() {
        List<Long> released = MeetingRefundReleaseRules.attendeeIds(
                List.of(attendee(1L, 11L), attendee(3L, null)),
                List.of(11L), true);
        assertEquals(List.of(1L, 3L), released);
    }

    @Test
    void amountRefundWithoutLinesDoesNotGuess() {
        assertTrue(MeetingRefundReleaseRules.attendeeIds(
                List.of(attendee(1L, 11L)), List.of(), false).isEmpty());
    }

    @Test
    void fullRefundEmptyProductIdListReleasesEveryAttendee() {
        List<Long> released = MeetingRefundReleaseRules.attendeeIds(
                List.of(attendee(1L, 11L), attendee(3L, null)),
                List.of(), true);
        assertEquals(List.of(1L, 3L), released);
    }

    private static MeetingRefundReleaseRules.Attendee attendee(Long id, Long orderProductId) {
        return new MeetingRefundReleaseRules.Attendee(id, orderProductId);
    }
}
