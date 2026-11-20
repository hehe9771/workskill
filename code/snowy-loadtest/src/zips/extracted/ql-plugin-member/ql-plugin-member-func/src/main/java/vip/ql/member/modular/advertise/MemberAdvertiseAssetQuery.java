package vip.ql.member.modular.advertise;

import cn.hutool.core.util.StrUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;
import vip.ql.ten.core.context.TenContextHolder;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * 青元宝、现金收益记在广告账户，不进会员扩展表。
 */
@Component
@RequiredArgsConstructor
public class MemberAdvertiseAssetQuery {

    private final JdbcTemplate jdbc;

    public Map<Long, MemberAdvertiseAsset> load(List<Long> userIds) {
        String tenant = TenContextHolder.get();
        if (StrUtil.isBlank(tenant) || userIds == null || userIds.isEmpty()) {
            return Collections.emptyMap();
        }
        List<Long> ids = userIds.stream().filter(Objects::nonNull).distinct().limit(50).toList();
        if (ids.isEmpty()) {
            return Collections.emptyMap();
        }
        Map<Long, MemberAdvertiseAsset> result = new HashMap<>();
        fill(result, tenant, ids, "advertise_yuanbao_account", true);
        fill(result, tenant, ids, "advertise_cash_account", false);
        return result;
    }

    private void fill(Map<Long, MemberAdvertiseAsset> result, String tenant, List<Long> ids,
                      String table, boolean yuanbao) {
        String marks = String.join(",", Collections.nCopies(ids.size(), "?"));
        List<Object> args = new ArrayList<>(ids.size() + 1);
        args.add(tenant);
        args.addAll(ids);
        try {
            jdbc.query(
                    "SELECT user_id, available FROM " + table
                            + " WHERE tenant_id=? AND delete_flag='NOT_DELETE' AND user_id IN (" + marks + ")",
                    rs -> {
                        MemberAdvertiseAsset asset = result.computeIfAbsent(rs.getLong("user_id"), key -> new MemberAdvertiseAsset());
                        BigDecimal available = rs.getBigDecimal("available");
                        if (yuanbao) {
                            asset.yuanbao = available == null ? BigDecimal.ZERO : available;
                        } else {
                            asset.cashIncome = available == null ? BigDecimal.ZERO : available;
                        }
                    },
                    args.toArray());
        } catch (DataAccessException ignored) {
            // 账户表未建时列表和详情仍可打开，余额按 0。
        }
    }

    public static final class MemberAdvertiseAsset {
        private BigDecimal yuanbao = BigDecimal.ZERO;
        private BigDecimal cashIncome = BigDecimal.ZERO;

        public BigDecimal yuanbao() {
            return yuanbao;
        }

        public BigDecimal cashIncome() {
            return cashIncome;
        }
    }
}
