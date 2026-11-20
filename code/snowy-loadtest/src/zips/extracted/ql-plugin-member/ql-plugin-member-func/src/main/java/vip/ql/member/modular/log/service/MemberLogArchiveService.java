/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.member.modular.log.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionTemplate;
import vip.ql.member.modular.log.support.MemberLogArchiveSupport;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Date;
import java.util.List;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * 将超过热数据窗口的会员资产流水幂等归档到物理月表。
 *
 * @author lyq
 */
@Slf4j
@Service
public class MemberLogArchiveService {

    private static final String LOCK_NAME = "member_asset_log_monthly_archive";
    private static final Pattern YUANBAO_TABLE =
            Pattern.compile("^advertise_yuanbao_log(?:_\\d{6})?$");

    private final JdbcTemplate jdbcTemplate;
    private final DataSource dataSource;
    private final TransactionTemplate transactionTemplate;
    private final MemberLogArchiveSupport archiveSupport;

    @Value("${ql.member.log.archive.batch-size:2000}")
    private int batchSize;

    public MemberLogArchiveService(JdbcTemplate jdbcTemplate, DataSource dataSource,
                                   TransactionTemplate transactionTemplate,
                                   MemberLogArchiveSupport archiveSupport) {
        this.jdbcTemplate = jdbcTemplate;
        this.dataSource = dataSource;
        this.transactionTemplate = transactionTemplate;
        this.archiveSupport = archiveSupport;
    }

    public void archiveExpiredLogs() {
        try (Connection lockConnection = dataSource.getConnection()) {
            if (!acquireLock(lockConnection)) {
                log.info("会员资产流水归档已有实例执行，本次跳过");
                return;
            }
            try {
                archiveTable("BALANCE", "member_balance_log");
                archiveTable("POINTS", "member_points_log");
                archiveTable("SUBSIDY", "member_subsidy_log");
                archiveTable("REFUND_FUND", "member_refund_fund_log");
                archiveYuanbao();
            } finally {
                releaseLock(lockConnection);
            }
        } catch (Exception e) {
            log.error("会员资产流水归档失败", e);
        }
    }

    /**
     * 只搬当月 1 日之前的行。当月留在总表，新写入走月表。
     */
    static LocalDate historyCutoff(LocalDate today) {
        return today.withDayOfMonth(1);
    }

    private void archiveTable(String logType, String baseTable) {
        Date minTime;
        try {
            minTime = jdbcTemplate.queryForObject(
                    "SELECT MIN(create_time) FROM " + baseTable + " WHERE create_time IS NOT NULL",
                    Date.class);
        } catch (DataAccessException e) {
            log.warn("跳过无法读取的流水表 {}", baseTable);
            return;
        }
        if (minTime == null) {
            return;
        }
        LocalDate month = minTime.toInstant().atZone(ZoneId.systemDefault()).toLocalDate().withDayOfMonth(1);
        LocalDate cutoff = historyCutoff(LocalDate.now());
        while (month.isBefore(cutoff)) {
            archiveMonth(logType, baseTable, month);
            month = month.plusMonths(1);
        }
    }

    private void archiveYuanbao() {
        if (!tableExists("advertise_yuanbao_log")) {
            return;
        }
        Date minTime = jdbcTemplate.queryForObject(
                "SELECT MIN(create_time) FROM advertise_yuanbao_log WHERE create_time IS NOT NULL",
                Date.class);
        if (minTime == null) {
            return;
        }
        LocalDate month = minTime.toInstant().atZone(ZoneId.systemDefault()).toLocalDate().withDayOfMonth(1);
        LocalDate cutoff = historyCutoff(LocalDate.now());
        while (month.isBefore(cutoff)) {
            archiveYuanbaoMonth(month);
            month = month.plusMonths(1);
        }
    }

    private void archiveYuanbaoMonth(LocalDate month) {
        String archiveMonth = month.format(java.time.format.DateTimeFormatter.ofPattern("yyyyMM"));
        String archiveTable = "advertise_yuanbao_log_" + archiveMonth;
        if (!YUANBAO_TABLE.matcher(archiveTable).matches()) {
            throw new IllegalStateException(archiveTable);
        }
        archivePrepared("YUANBAO", "advertise_yuanbao_log", archiveTable, month, archiveMonth);
    }

    private void archiveMonth(String logType, String baseTable, LocalDate month) {
        String archiveTable = archiveSupport.archiveTable(baseTable, month);
        String archiveMonth = month.format(java.time.format.DateTimeFormatter.ofPattern("yyyyMM"));
        archivePrepared(logType, baseTable, archiveTable, month, archiveMonth);
    }

    private void archivePrepared(String logType, String baseTable, String archiveTable, LocalDate month,
                                 String archiveMonth) {
        Timestamp start = Timestamp.valueOf(month.atStartOfDay());
        Timestamp end = Timestamp.valueOf(month.plusMonths(1).atStartOfDay());
        jdbcTemplate.execute("CREATE TABLE IF NOT EXISTS " + archiveTable + " LIKE " + baseTable);
        ensureMonthIndexes(archiveTable);
        jdbcTemplate.update("""
                INSERT INTO member_log_archive_meta(
                    log_type, archive_month, table_name, status, start_time
                ) VALUES (?, ?, ?, 'RUNNING', NOW())
                ON DUPLICATE KEY UPDATE status='RUNNING', error_message=NULL,
                    start_time=COALESCE(start_time, NOW())
                """, logType, archiveMonth, archiveTable);
        try {
            int moved;
            do {
                Integer result = transactionTemplate.execute(status ->
                        archiveBatch(logType, archiveMonth, baseTable, archiveTable, start, end));
                moved = result == null ? 0 : result;
            } while (moved > 0);
            jdbcTemplate.update("""
                    UPDATE member_log_archive_meta
                       SET status='COMPLETED', finish_time=NOW(), error_message=NULL
                     WHERE log_type=? AND archive_month=?
                    """, logType, archiveMonth);
        } catch (Exception e) {
            jdbcTemplate.update("""
                    UPDATE member_log_archive_meta
                       SET status='FAILED', error_message=?, finish_time=NOW()
                     WHERE log_type=? AND archive_month=?
                    """, String.valueOf(e.getMessage()).substring(0,
                    Math.min(String.valueOf(e.getMessage()).length(), 1000)), logType, archiveMonth);
            throw e;
        }
    }

    private int archiveBatch(String logType, String archiveMonth, String baseTable, String archiveTable,
                             Timestamp start, Timestamp end) {
        List<Long> ids = jdbcTemplate.queryForList(
                "SELECT id FROM " + baseTable
                        + " WHERE create_time >= ? AND create_time < ?"
                        + " ORDER BY create_time, id LIMIT " + Math.max(1, batchSize),
                Long.class, start, end);
        if (ids.isEmpty()) {
            return 0;
        }
        String placeholders = ids.stream().map(id -> "?").collect(Collectors.joining(","));
        jdbcTemplate.update("INSERT IGNORE INTO " + archiveTable + " SELECT * FROM " + baseTable
                + " WHERE id IN (" + placeholders + ")", ids.toArray());
        Integer archived = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM " + archiveTable
                + " WHERE id IN (" + placeholders + ")", Integer.class, ids.toArray());
        if (archived == null || archived != ids.size()) {
            throw new IllegalStateException("归档批次校验失败: " + archiveTable);
        }
        int deleted = jdbcTemplate.update("DELETE FROM " + baseTable
                + " WHERE id IN (" + placeholders + ")", ids.toArray());
        if (deleted != ids.size()) {
            throw new IllegalStateException("归档删除行数与批次不一致: " + archiveTable);
        }
        jdbcTemplate.update("""
                UPDATE member_log_archive_meta
                   SET last_id=?, archived_rows=archived_rows+?, update_time=NOW()
                 WHERE log_type=? AND archive_month=?
                """, ids.get(ids.size() - 1), deleted, logType, archiveMonth);
        return deleted;
    }

    private void ensureMonthIndexes(String table) {
        if (!table.matches("^(member_(balance|subsidy|refund_fund|points)_log|advertise_yuanbao_log)_\\d{6}$")) {
            throw new IllegalStateException(table);
        }
        addIndexIfMissing(table, "idx_user_ctime_id", "`user_id`, `create_time`, `id`");
        if (columnExists(table, "scene") && columnExists(table, "biz_id")) {
            addIndexIfMissing(table, "idx_scene_biz_id", "`scene`, `biz_id`");
        }
    }

    private void addIndexIfMissing(String table, String indexName, String columns) {
        Integer count = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM information_schema.STATISTICS "
                        + "WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = ? AND INDEX_NAME = ?",
                Integer.class, table, indexName);
        if (count != null && count > 0) {
            return;
        }
        jdbcTemplate.execute("ALTER TABLE `" + table + "` ADD INDEX `" + indexName + "` (" + columns + ")");
    }

    private boolean columnExists(String table, String column) {
        Integer count = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM information_schema.COLUMNS "
                        + "WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = ? AND COLUMN_NAME = ?",
                Integer.class, table, column);
        return count != null && count > 0;
    }

    private boolean tableExists(String table) {
        Integer count = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM information_schema.TABLES "
                        + "WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = ?",
                Integer.class, table);
        return count != null && count > 0;
    }

    private boolean acquireLock(Connection connection) throws Exception {
        try (PreparedStatement statement = connection.prepareStatement("SELECT GET_LOCK(?, 0)")) {
            statement.setString(1, LOCK_NAME);
            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next() && resultSet.getInt(1) == 1;
            }
        }
    }

    private void releaseLock(Connection connection) {
        try (PreparedStatement statement = connection.prepareStatement("SELECT RELEASE_LOCK(?)")) {
            statement.setString(1, LOCK_NAME);
            statement.executeQuery();
        } catch (Exception e) {
            log.warn("释放会员资产流水归档锁失败", e);
        }
    }
}
