package vip.ql.member.modular.log.support;

import org.junit.jupiter.api.Test;
import org.springframework.jdbc.core.JdbcTemplate;
import vip.ql.common.exception.CommonException;

import java.util.Date;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class MemberLogArchiveSupportTest {

    private final MemberLogArchiveSupport support = new MemberLogArchiveSupport(new JdbcTemplate());

    @Test
    void cursorRoundTripKeepsTimestampAndId() {
        Date time = new Date(1785571200123L);
        String encoded = support.encodeCursor(time, "1930840123456789012");

        MemberLogArchiveSupport.Cursor cursor = support.decodeCursor(encoded);

        assertEquals(time, cursor.createTime());
        assertEquals("1930840123456789012", cursor.id());
    }

    @Test
    void rejectsMalformedCursorAndTableName() {
        assertThrows(CommonException.class, () -> support.decodeCursor("not-base64"));
        assertThrows(CommonException.class, () -> support.validateTable("member_balance_log;DROP TABLE x"));
    }
}
