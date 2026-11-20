package vip.ql.member.modular.log.td;

import cn.hutool.json.JSONObject;
import org.junit.jupiter.api.Test;
import vip.ql.member.api.result.MemberSignInRewardLogResult;

import static org.junit.jupiter.api.Assertions.assertEquals;

class TdengineRedPacketSignReaderTest {

    @Test
    void rewardRowKeepsPackageProgress() {
        JSONObject row = new JSONObject();
        row.set("source_id", 1007);
        row.set("amount", "1.25");
        row.set("account", "SUBSIDY");
        row.set("signed_times", 3);
        row.set("total_sign_times", 24);
        row.set("source_create_time", "2026-10-05 12:00:00");

        MemberSignInRewardLogResult result = TdengineRedPacketSignReader.toReward(row);

        assertEquals(1007L, result.getId());
        assertEquals("SUBSIDY", result.getAccount());
        assertEquals(3, result.getSignedTimes());
        assertEquals("补贴券 第3/24次", result.getDescription());
        assertEquals("2026-10-05 12:00:00", result.getCreateTime());
    }
}
