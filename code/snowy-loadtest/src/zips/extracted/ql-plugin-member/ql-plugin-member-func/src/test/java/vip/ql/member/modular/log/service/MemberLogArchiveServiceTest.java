package vip.ql.member.modular.log.service;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MemberLogArchiveServiceTest {

    @Test
    void historyMoveStopsAtTheFirstDayOfTheCurrentMonth() {
        LocalDate cutoff = MemberLogArchiveService.historyCutoff(LocalDate.of(2026, 10, 5));

        assertEquals(LocalDate.of(2026, 10, 1), cutoff);
        assertTrue(LocalDate.of(2026, 9, 1).isBefore(cutoff));
        assertFalse(LocalDate.of(2026, 10, 1).isBefore(cutoff));
    }
}
