package vip.ql.member.modular.log.support;

import cn.hutool.core.collection.CollUtil;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 签到抽奖流水跨月表读取。余额、补贴券流水按月写物理表，总表只剩切换前的旧行。
 */
@Component
public class MemberSignRewardLogStore {

    public static final String ORDER_ID = "order_id";
    public static final String SIGN_PACKAGE_ID = "sign_package_id";

    private final JdbcTemplate jdbcTemplate;
    private final MemberLogArchiveSupport archiveSupport;

    public MemberSignRewardLogStore(JdbcTemplate jdbcTemplate, MemberLogArchiveSupport archiveSupport) {
        this.jdbcTemplate = jdbcTemplate;
        this.archiveSupport = archiveSupport;
    }

    /** 按订单或签到包分组计数，同一 id 在搬迁过程中出现两次只算一次。 */
    public Map<Long, Long> countByKey(String baseTable, String scene, String keyColumn, Long userId,
                                      Collection<Long> keys, Date fromInclusive, Date toInclusive) {
        checkKey(keyColumn);
        if (userId == null || CollUtil.isEmpty(keys)) {
            return Map.of();
        }
        List<Long> keyList = new ArrayList<>(new HashSet<>(keys));
        String placeholders = String.join(",", java.util.Collections.nCopies(keyList.size(), "?"));
        Set<Long> seen = new HashSet<>();
        Map<Long, Long> result = new HashMap<>();
        for (String table : archiveSupport.writeTables(baseTable, fromInclusive, toInclusive)) {
            List<Object> args = new ArrayList<>();
            args.add(userId);
            args.add(scene);
            args.addAll(keyList);
            StringBuilder sql = new StringBuilder("SELECT id, ").append(keyColumn).append(" AS k FROM ")
                    .append(table).append(" WHERE user_id = ? AND scene = ? AND ").append(keyColumn)
                    .append(" IN (").append(placeholders).append(") AND delete_flag = 'NOT_DELETE'");
            appendTime(sql, args, fromInclusive, toInclusive);
            for (Map<String, Object> row : query(sql.toString(), args)) {
                Long id = toLong(row.get("id"));
                Long key = toLong(row.get("k"));
                if (id == null || key == null || !seen.add(id)) {
                    continue;
                }
                result.merge(key, 1L, Long::sum);
            }
        }
        return result;
    }

    public List<Row> list(String baseTable, String scene, String keyColumn, Long userId, Long key) {
        checkKey(keyColumn);
        if (userId == null || key == null) {
            return List.of();
        }
        Set<Long> seen = new HashSet<>();
        List<Row> result = new ArrayList<>();
        for (String table : archiveSupport.writeTables(baseTable, null, null)) {
            String sql = "SELECT id, amount, description, create_time FROM " + table
                    + " WHERE user_id = ? AND scene = ? AND " + keyColumn + " = ? AND delete_flag = 'NOT_DELETE'";
            for (Map<String, Object> row : query(sql, List.of(userId, scene, key))) {
                Long id = toLong(row.get("id"));
                if (id == null || !seen.add(id)) {
                    continue;
                }
                Object amount = row.get("amount");
                result.add(new Row(id,
                        amount == null ? BigDecimal.ZERO : new BigDecimal(String.valueOf(amount)),
                        row.get("description") == null ? null : String.valueOf(row.get("description")),
                        toDate(row.get("create_time"))));
            }
        }
        return result;
    }

    private List<Map<String, Object>> query(String sql, List<Object> args) {
        try {
            return jdbcTemplate.queryForList(sql, args.toArray());
        } catch (DataAccessException ignored) {
            // 月表在建表前后短暂不存在时按无数据处理。
            return List.of();
        }
    }

    private static void appendTime(StringBuilder sql, List<Object> args, Date from, Date to) {
        if (from != null) {
            sql.append(" AND create_time >= ?");
            args.add(new Timestamp(from.getTime()));
        }
        if (to != null) {
            sql.append(" AND create_time <= ?");
            args.add(new Timestamp(to.getTime()));
        }
    }

    private static void checkKey(String keyColumn) {
        if (!ORDER_ID.equals(keyColumn) && !SIGN_PACKAGE_ID.equals(keyColumn)) {
            throw new IllegalArgumentException("非法签到流水关联列");
        }
    }

    private static Date toDate(Object value) {
        if (value instanceof Date date) {
            return date;
        }
        if (value instanceof java.time.LocalDateTime time) {
            return Timestamp.valueOf(time);
        }
        return null;
    }

    private static Long toLong(Object value) {
        if (value instanceof Number number) {
            return number.longValue();
        }
        return value == null ? null : Long.valueOf(String.valueOf(value));
    }

    public record Row(Long id, BigDecimal amount, String description, Date createTime) {
    }
}
