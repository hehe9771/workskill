package vip.ql.member.modular.log.support;

import com.baomidou.mybatisplus.core.toolkit.IdWorker;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.BadSqlGrammarException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;
import vip.ql.member.modular.balance.entity.MemberBalanceLog;
import vip.ql.member.modular.points.entity.MemberPointsLog;
import vip.ql.member.modular.refundfund.entity.MemberRefundFundLog;
import vip.ql.member.modular.subsidy.entity.MemberSubsidyLog;

import java.sql.Timestamp;
import java.util.Date;
import java.util.List;

/**
 * 把资产流水写入物理月表，并在当月、上月两张表上做幂等查询。
 */
@Component
public class MemberMonthLogStore {

    private static final String NOT_DELETE = "NOT_DELETE";

    private final JdbcTemplate jdbcTemplate;
    private final MemberLogMonthRouter monthRouter;

    public MemberMonthLogStore(JdbcTemplate jdbcTemplate, MemberLogMonthRouter monthRouter) {
        this.jdbcTemplate = jdbcTemplate;
        this.monthRouter = monthRouter;
    }

    public void insertBalance(MemberBalanceLog log) {
        if (log.getId() == null) {
            log.setId(IdWorker.getId());
        }
        Date now = stamp(log);
        String table = prepare("member_balance_log", now);
        jdbcTemplate.update("INSERT INTO " + table + " (id, tenant_id, user_id, scene, amount, after_balance, "
                        + "description, remark, order_id, order_no, sign_package_id, biz_id, delete_flag, "
                        + "create_time, create_user, update_time, update_user) "
                        + "VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)",
                log.getId(), log.getTenantId(), log.getUserId(), log.getScene(), log.getAmount(),
                log.getAfterBalance(), log.getDescription(), log.getRemark(), log.getOrderId(), log.getOrderNo(),
                log.getSignPackageId(), log.getBizId(), log.getDeleteFlag(), time(log.getCreateTime()),
                log.getCreateUser(), time(log.getUpdateTime()), log.getUpdateUser());
    }

    public void insertSubsidy(MemberSubsidyLog log) {
        if (log.getId() == null) {
            log.setId(IdWorker.getId());
        }
        Date now = stamp(log);
        String table = prepare("member_subsidy_log", now);
        jdbcTemplate.update("INSERT INTO " + table + " (id, tenant_id, user_id, cid, scene, amount, "
                        + "after_subsidy_balance, description, remark, pay_method, order_id, order_no, product_id, "
                        + "refund_id, sign_package_id, biz_id, delete_flag, create_time, create_user, update_time, "
                        + "update_user) "
                        + "VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)",
                log.getId(), log.getTenantId(), log.getUserId(), log.getCid(), log.getScene(), log.getAmount(),
                log.getAfterSubsidyBalance(), log.getDescription(), log.getRemark(), log.getPayMethod(),
                log.getOrderId(), log.getOrderNo(), log.getProductId(), log.getRefundId(), log.getSignPackageId(),
                log.getBizId(), log.getDeleteFlag(), time(log.getCreateTime()), log.getCreateUser(),
                time(log.getUpdateTime()), log.getUpdateUser());
    }

    public void insertRefundFund(MemberRefundFundLog log) {
        if (log.getId() == null) {
            log.setId(IdWorker.getId());
        }
        Date now = stamp(log);
        String table = prepare("member_refund_fund_log", now);
        jdbcTemplate.update("INSERT INTO " + table + " (id, tenant_id, user_id, cid, scene, amount, "
                        + "after_refund_credit, description, remark, pay_method, order_id, order_no, biz_id, "
                        + "delete_flag, create_time, create_user, update_time, update_user) "
                        + "VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)",
                log.getId(), log.getTenantId(), log.getUserId(), log.getCid(), log.getScene(), log.getAmount(),
                log.getAfterRefundCredit(), log.getDescription(), log.getRemark(), log.getPayMethod(),
                log.getOrderId(), log.getOrderNo(), log.getBizId(), log.getDeleteFlag(), time(log.getCreateTime()),
                log.getCreateUser(), time(log.getUpdateTime()), log.getUpdateUser());
    }

    public void insertPoints(MemberPointsLog log) {
        if (log.getId() == null) {
            log.setId(IdWorker.getId());
        }
        Date now = stamp(log);
        String table = prepare("member_points_log", now);
        jdbcTemplate.update("INSERT INTO " + table + " (id, tenant_id, user_id, scene, points_change, after_points, "
                        + "description, remark, pay_method, order_id, order_no, biz_id, delete_flag, create_time, "
                        + "create_user, update_time, update_user) VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)",
                log.getId(), log.getTenantId(), log.getUserId(), log.getScene(), log.getPointsChange(),
                log.getAfterPoints(), log.getDescription(), log.getRemark(), log.getPayMethod(), log.getOrderId(),
                log.getOrderNo(), log.getBizId(), log.getDeleteFlag(), time(log.getCreateTime()), log.getCreateUser(),
                time(log.getUpdateTime()), log.getUpdateUser());
    }

    /** 当月、上月两张余额月表里找一条未删除流水。月表不存在视为没有。 */
    public MemberBalanceLog findBalance(String clause, Object... args) {
        for (String table : monthRouter.idempotentTables("member_balance_log", new Date())) {
            try {
                List<MemberBalanceLog> rows = jdbcTemplate.query(
                        "SELECT user_id, amount, scene, biz_id FROM " + table + " WHERE " + clause + " LIMIT 1",
                        (rs, rowNum) -> {
                            MemberBalanceLog log = new MemberBalanceLog();
                            log.setUserId(rs.getLong("user_id"));
                            if (rs.wasNull()) {
                                log.setUserId(null);
                            }
                            log.setAmount(rs.getBigDecimal("amount"));
                            log.setScene(rs.getString("scene"));
                            log.setBizId(rs.getString("biz_id"));
                            return log;
                        }, args);
                if (!rows.isEmpty()) {
                    return rows.get(0);
                }
            } catch (DataAccessException ignored) {
                // 月表尚未建立时视为没有命中。
            }
        }
        return null;
    }

    public boolean exists(String baseTable, Date when, String clause, Object... args) {
        for (String table : monthRouter.idempotentTables(baseTable, when == null ? new Date() : when)) {
            try {
                Integer count = jdbcTemplate.queryForObject(
                        "SELECT COUNT(*) FROM " + table + " WHERE " + clause, Integer.class, args);
                if (count != null && count > 0) {
                    return true;
                }
            } catch (DataAccessException ignored) {
                // 月表尚未建立时视为没有命中。
            }
        }
        return false;
    }

    /** 把命中条件的未删除流水标成已删除（当月、上月两张表），返回作废条数。月表不存在视为没有命中。 */
    public int markDeleted(String baseTable, Date when, String clause, Object... args) {
        Object[] params = new Object[args.length];
        System.arraycopy(args, 0, params, 0, args.length);
        int total = 0;
        for (String table : monthRouter.idempotentTables(baseTable, when == null ? new Date() : when)) {
            try {
                total += jdbcTemplate.update("UPDATE " + table + " SET delete_flag = 'DELETED' WHERE " + clause
                        + " AND delete_flag = '" + NOT_DELETE + "'", params);
            } catch (DataAccessException ignored) {
                // 月表尚未建立时视为没有命中。
            }
        }
        return total;
    }

    /**
     * 复活已作废的余额流水。冻结按 user_id+scene+biz_id 做唯一键，作废后同号重新冻结时改写这一行，
     * 不再插新行。只处理当月表，跨月的作废流水留在原月表、由新表另插一行，避免行落到非本月表里。
     */
    public int reviveBalance(MemberBalanceLog log) {
        String table = monthRouter.monthTable("member_balance_log", new Date());
        try {
            return jdbcTemplate.update("UPDATE " + table + " SET delete_flag = '" + NOT_DELETE + "', "
                            + "tenant_id = ?, scene = ?, amount = ?, after_balance = ?, description = ?, "
                            + "remark = ?, order_id = ?, order_no = ?, sign_package_id = ?, biz_id = ?, "
                            + "create_time = NOW(), update_time = NOW() "
                            + "WHERE user_id = ? AND scene = ? AND biz_id = ? AND delete_flag = 'DELETED'",
                    log.getTenantId(), log.getScene(), log.getAmount(), log.getAfterBalance(),
                    log.getDescription(), log.getRemark(), log.getOrderId(), log.getOrderNo(),
                    log.getSignPackageId(), log.getBizId(),
                    log.getUserId(), log.getScene(), log.getBizId());
        } catch (BadSqlGrammarException ignored) {
            // 月表尚未建立时视为没有命中；其余数据访问异常照常抛出，避免瞬时故障被吞后落到插新行撞唯一键。
            return 0;
        }
    }

    private String prepare(String baseTable, Date createTime) {
        String table = monthRouter.monthTable(baseTable, createTime);
        jdbcTemplate.execute("CREATE TABLE IF NOT EXISTS " + table + " LIKE " + baseTable);
        return table;
    }

    private static Date stamp(vip.ql.common.pojo.CommonEntity log) {
        Date now = log.getCreateTime() == null ? new Date() : log.getCreateTime();
        if (log.getCreateTime() == null) {
            log.setCreateTime(now);
        }
        if (log.getUpdateTime() == null) {
            log.setUpdateTime(now);
        }
        if (log.getDeleteFlag() == null) {
            log.setDeleteFlag(NOT_DELETE);
        }
        return now;
    }

    private static Timestamp time(Date value) {
        return value == null ? null : new Timestamp(value.getTime());
    }

}
