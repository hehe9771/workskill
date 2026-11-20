package vip.ql.member.modular.log.support;

import org.junit.jupiter.api.Test;
import org.springframework.jdbc.core.JdbcTemplate;
import vip.ql.member.modular.balance.entity.MemberBalanceLog;
import vip.ql.member.modular.points.entity.MemberPointsLog;
import vip.ql.member.modular.refundfund.entity.MemberRefundFundLog;
import vip.ql.member.modular.subsidy.entity.MemberSubsidyLog;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MemberMonthLogStoreTest {

    @Test
    void writesEachAssetLogIntoTheCreateTimeMonth() {
        RecordingJdbc jdbc = new RecordingJdbc();
        MemberMonthLogStore store = new MemberMonthLogStore(jdbc,
                new MemberLogMonthRouter(new MemberLogArchiveSupport(jdbc)));
        Date october = Date.from(LocalDate.of(2026, 10, 5).atStartOfDay(ZoneId.systemDefault()).toInstant());

        MemberBalanceLog balance = new MemberBalanceLog();
        balance.setCreateTime(october);
        balance.setUserId(7L);
        balance.setScene("CONSUME");
        balance.setAmount(new BigDecimal("-2.00"));
        balance.setAfterBalance(BigDecimal.ZERO);
        store.insertBalance(balance);

        MemberSubsidyLog subsidy = new MemberSubsidyLog();
        subsidy.setCreateTime(october);
        subsidy.setUserId(7L);
        subsidy.setScene("ORDER_PAY");
        subsidy.setAmount(BigDecimal.ONE);
        subsidy.setAfterSubsidyBalance(BigDecimal.TEN);
        store.insertSubsidy(subsidy);

        MemberRefundFundLog refund = new MemberRefundFundLog();
        refund.setCreateTime(october);
        refund.setUserId(7L);
        refund.setScene("AFTER_SALE");
        refund.setAmount(BigDecimal.ONE);
        refund.setAfterRefundCredit(BigDecimal.ONE);
        store.insertRefundFund(refund);

        MemberPointsLog points = new MemberPointsLog();
        points.setCreateTime(october);
        points.setUserId(7L);
        points.setScene("ORDER_GIFT");
        points.setPointsChange(3);
        points.setAfterPoints(3);
        store.insertPoints(points);

        String sql = String.join("\n", jdbc.sql);
        assertTrue(sql.contains("INSERT INTO member_balance_log_202610"));
        assertTrue(sql.contains("INSERT INTO member_subsidy_log_202610"));
        assertTrue(sql.contains("INSERT INTO member_refund_fund_log_202610"));
        assertTrue(sql.contains("INSERT INTO member_points_log_202610"));
        assertTrue(!sql.contains("INSERT INTO member_balance_log ("));
        for (Update update : jdbc.updates) {
            long placeholders = update.sql.chars().filter(ch -> ch == '?').count();
            assertEquals(update.args.length, placeholders, update.sql);
        }
    }

    private record Update(String sql, Object[] args) {
    }

    private static final class RecordingJdbc extends JdbcTemplate {
        private final List<String> sql = new ArrayList<>();
        private final List<Update> updates = new ArrayList<>();

        @Override
        public void execute(String sql) {
            this.sql.add(sql);
        }

        @Override
        public int update(String sql, Object... args) {
            this.sql.add(sql);
            this.updates.add(new Update(sql, args));
            return 1;
        }
    }
}
