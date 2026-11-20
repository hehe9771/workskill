/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.member.modular.log.support;

import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.StrUtil;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;
import vip.ql.common.exception.CommonException;

import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Base64;
import java.util.Date;
import java.util.List;
import java.util.regex.Pattern;

/**
 * 会员资产流水月表与游标公共支持。
 *
 * @author lyq
 */
@Component
public class MemberLogArchiveSupport {

    private static final Pattern TABLE_PATTERN =
            Pattern.compile("^(?:member_(?:balance|subsidy|refund_fund|points)_log|yuanbao_log)(?:_\\d{6})?$");
    private static final DateTimeFormatter MONTH_FORMAT = DateTimeFormatter.ofPattern("yyyyMM");
    private static final int HOT_MONTHS = 6;

    private final JdbcTemplate jdbcTemplate;

    public MemberLogArchiveSupport(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    /**
     * 可读表：热表最近 6 个月，更早的按归档元数据拼月表；DDL 未上线时忽略归档。
     */
    public List<String> readableTables(String baseTable, Date cursorTime) {
        validateTable(baseTable);
        Date hotStart = hotStart();
        List<String> result = new ArrayList<>(existingMonthTables(baseTable, hotStart, cursorTime));
        if (cursorTime == null || !cursorTime.before(hotStart)) {
            result.add(baseTable);
        }
        String maxMonth = cursorTime == null ? "999999" : DateUtil.format(cursorTime, "yyyyMM");
        try {
            List<String> tables = jdbcTemplate.queryForList(
                    "SELECT table_name FROM member_log_archive_meta "
                            + "WHERE table_name LIKE ? AND archive_month <= ? "
                            + "AND status IN ('RUNNING','COMPLETED') ORDER BY archive_month DESC",
                    String.class, baseTable + "\\_%", maxMonth);
            for (String table : tables) {
                validateTable(table);
                if (!result.contains(table)) {
                    result.add(table);
                }
            }
        } catch (DataAccessException ignored) {
            // 兼容归档DDL尚未部署的滚动发布阶段。
        }
        return result;
    }

    public List<String> readableTables(String baseTable, Date startTime, Date endTime) {
        validateTable(baseTable);
        Date hotStart = hotStart();
        Date liveStart = startTime == null || startTime.before(hotStart) ? hotStart : startTime;
        List<String> result = new ArrayList<>(existingMonthTables(baseTable, liveStart, endTime));
        if (endTime == null || !endTime.before(hotStart)) {
            result.add(baseTable);
        }
        String minMonth = startTime == null ? "000000" : DateUtil.format(startTime, "yyyyMM");
        String maxMonth = endTime == null ? "999999" : DateUtil.format(endTime, "yyyyMM");
        try {
            List<String> tables = jdbcTemplate.queryForList(
                    "SELECT table_name FROM member_log_archive_meta "
                            + "WHERE table_name LIKE ? AND archive_month BETWEEN ? AND ? "
                            + "AND status IN ('RUNNING','COMPLETED') ORDER BY archive_month DESC",
                    String.class, baseTable + "\\_%", minMonth, maxMonth);
            for (String table : tables) {
                validateTable(table);
                if (!result.contains(table)) {
                    result.add(table);
                }
            }
        } catch (DataAccessException ignored) {
            // 兼容归档DDL尚未部署的滚动发布阶段。
        }
        return result;
    }

    /**
     * 新流水直接写月表，不登记归档元数据。按库里实际存在的月表返回，月份倒序，总表放最后。
     */
    public List<String> writeTables(String baseTable, Date startTime, Date endTime) {
        List<String> result = new ArrayList<>(existingMonthTables(baseTable, startTime, endTime));
        result.add(baseTable);
        return result;
    }

    List<String> existingMonthTables(String baseTable, Date startTime, Date endTime) {
        validateTable(baseTable);
        if (jdbcTemplate == null) {
            return List.of();
        }
        String minMonth = startTime == null ? "000000" : DateUtil.format(startTime, "yyyyMM");
        String maxMonth = endTime == null ? "999999" : DateUtil.format(endTime, "yyyyMM");
        List<String> names;
        try {
            names = jdbcTemplate.queryForList(
                    "SELECT TABLE_NAME FROM information_schema.TABLES "
                            + "WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME LIKE ?",
                    String.class, baseTable.replace("_", "\\_") + "\\_%");
        } catch (DataAccessException ignored) {
            return List.of();
        }
        Pattern monthTable = Pattern.compile("^" + Pattern.quote(baseTable) + "_(\\d{6})$");
        List<String> result = new ArrayList<>();
        for (String name : names) {
            if (name == null) {
                continue;
            }
            java.util.regex.Matcher matcher = monthTable.matcher(name);
            if (!matcher.matches()) {
                continue;
            }
            String month = matcher.group(1);
            if (month.compareTo(minMonth) >= 0 && month.compareTo(maxMonth) <= 0) {
                result.add(name);
            }
        }
        result.sort(java.util.Comparator.reverseOrder());
        return result;
    }

    public Date hotStart() {
        LocalDate firstDay = LocalDate.now().withDayOfMonth(1).minusMonths(HOT_MONTHS - 1L);
        return Date.from(firstDay.atStartOfDay(ZoneId.systemDefault()).toInstant());
    }

    public String archiveTable(String baseTable, LocalDate month) {
        validateTable(baseTable);
        String table = baseTable + "_" + MONTH_FORMAT.format(month);
        validateTable(table);
        return table;
    }

    public void validateTable(String tableName) {
        if (StrUtil.isBlank(tableName) || !TABLE_PATTERN.matcher(tableName).matches()) {
            throw new CommonException("非法会员流水表名");
        }
    }

    public String encodeCursor(Date createTime, String id) {
        if (createTime == null || StrUtil.isBlank(id)) {
            return null;
        }
        String raw = createTime.getTime() + ":" + id;
        return Base64.getUrlEncoder().withoutPadding()
                .encodeToString(raw.getBytes(StandardCharsets.UTF_8));
    }

    public Cursor decodeCursor(String encoded) {
        if (StrUtil.isBlank(encoded)) {
            return new Cursor(null, null);
        }
        try {
            String raw = new String(Base64.getUrlDecoder().decode(encoded), StandardCharsets.UTF_8);
            int separator = raw.indexOf(':');
            if (separator <= 0 || separator == raw.length() - 1) {
                throw new IllegalArgumentException();
            }
            return new Cursor(new Date(Long.parseLong(raw.substring(0, separator))),
                    raw.substring(separator + 1));
        } catch (Exception e) {
            throw new CommonException("流水游标无效");
        }
    }

    public record Cursor(Date createTime, String id) {
    }
}
