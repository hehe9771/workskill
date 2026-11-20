package vip.ql.member.modular.log.td;

import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONObject;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import vip.ql.common.tdengine.TdengineLogClient;
import vip.ql.common.tdengine.TdengineProperties;
import vip.ql.common.tdengine.TdengineRuntimeSwitch;
import vip.ql.member.api.result.MemberSignInRewardLogResult;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/**
 * 按会员子表和签到包读取红包签到事件。
 */
@Service
public class TdengineRedPacketSignReader {

    static final String HISTORY_START = "2024-11-01 00:00:00";

    private final ObjectProvider<TdengineLogClient> clientProvider;
    private final TdengineProperties properties;
    private final TdengineRuntimeSwitch runtimeSwitch;

    public TdengineRedPacketSignReader(ObjectProvider<TdengineLogClient> clientProvider, TdengineProperties properties) {
        this(clientProvider, properties, null);
    }

    @Autowired
    public TdengineRedPacketSignReader(ObjectProvider<TdengineLogClient> clientProvider, TdengineProperties properties,
                                       TdengineRuntimeSwitch runtimeSwitch) {
        this.clientProvider = clientProvider;
        this.properties = properties;
        this.runtimeSwitch = runtimeSwitch;
    }

    public boolean available() {
        return client() != null;
    }

    private TdengineLogClient client() {
        if (runtimeSwitch != null && !runtimeSwitch.enabled()) {
            return null;
        }
        return clientProvider.getIfAvailable();
    }

    public List<MemberSignInRewardLogResult> listByPackage(long userId, long packageId) {
        TdengineLogClient client = client();
        if (client == null) {
            return List.of();
        }
        String child = TdengineLogClient.child("rp", properties.getAppId(), userId);
        String end = DateUtil.formatDateTime(DateUtil.beginOfDay(DateUtil.offsetDay(new Date(), 1)));
        String sql = TdengineLogClient.queryRedPacketSignSql(child, HISTORY_START, end, packageId, 200);
        return client.querySqlRows(sql).stream().map(TdengineRedPacketSignReader::toReward).toList();
    }

    static MemberSignInRewardLogResult toReward(JSONObject row) {
        MemberSignInRewardLogResult result = new MemberSignInRewardLogResult();
        result.setId(longValue(row, "source_id"));
        result.setAmount(decimal(row.get("amount")));
        result.setCreateTime(displayTime(row));
        result.setAccount(row.getStr("account"));
        result.setSignedTimes(row.getInt("signed_times"));
        result.setTotalSignTimes(row.getInt("total_sign_times"));
        result.setDescription(describe(result.getAccount(), result.getSignedTimes(), result.getTotalSignTimes()));
        return result;
    }

    static String describe(String account, Integer signedTimes, Integer totalSignTimes) {
        String label = switch (account == null ? "" : account) {
            case "SUBSIDY" -> "补贴券";
            case "COMMISSION" -> "佣金";
            default -> "余额";
        };
        if (signedTimes == null || signedTimes <= 0) {
            return label;
        }
        if (totalSignTimes == null || totalSignTimes <= 0) {
            return label + " 第" + signedTimes + "次";
        }
        return label + " 第" + signedTimes + "/" + totalSignTimes + "次";
    }

    private static String displayTime(JSONObject row) {
        String source = row.getStr("source_create_time");
        if (StrUtil.isNotBlank(source)) {
            return source.length() >= 19 ? source.substring(0, 19) : source;
        }
        return row.getStr("ts");
    }

    private static Long longValue(JSONObject row, String key) {
        Object value = row.get(key);
        if (value == null || StrUtil.isBlank(String.valueOf(value))) {
            return null;
        }
        return Long.valueOf(String.valueOf(value));
    }

    private static BigDecimal decimal(Object value) {
        if (value == null || StrUtil.isBlank(String.valueOf(value))) {
            return BigDecimal.ZERO;
        }
        return new BigDecimal(String.valueOf(value));
    }
}
