/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.bankcard;

import cn.hutool.core.util.StrUtil;
import vip.ql.common.exception.CommonException;
import vip.ql.finance.modular.bankcard.entity.FinanceUserBankCard;

import java.util.Set;

/**
 * 银行卡状态与卡号占用规则。已绑定、解绑待审、已解绑的卡号只归一个用户。
 */
public final class FinanceUserBankCardRules {

    public static final String BIND_PENDING = "BIND_PENDING";
    public static final String BOUND = "BOUND";
    public static final String BIND_REJECTED = "BIND_REJECTED";
    public static final String UNBIND_PENDING = "UNBIND_PENDING";
    public static final String UNBOUND = "UNBOUND";

    public static final Set<String> LOCKED = Set.of(BIND_PENDING, BOUND, UNBIND_PENDING, UNBOUND);
    public static final Set<String> USABLE = Set.of(BOUND, UNBIND_PENDING);

    private FinanceUserBankCardRules() {
    }

    public static String normalizeCardNo(String raw) {
        String digits = StrUtil.blankToDefault(raw, "").replaceAll("\\D", "");
        if (digits.length() < 8 || digits.length() > 30) {
            throw new CommonException("请填写正确的银行卡号");
        }
        return digits;
    }

    public static String statusLabel(String status) {
        if (BIND_PENDING.equals(status)) {
            return "绑定待审";
        }
        if (BOUND.equals(status)) {
            return "已绑定";
        }
        if (BIND_REJECTED.equals(status)) {
            return "绑定已拒绝";
        }
        if (UNBIND_PENDING.equals(status)) {
            return "解绑待审";
        }
        if (UNBOUND.equals(status)) {
            return "已解绑";
        }
        return StrUtil.blankToDefault(status, "-");
    }

    /**
     * 同一卡号已有占用记录时，决定是拦住还是把原记录改回绑定待审。
     * 返回 null 表示应新增；返回原记录表示原用户重新绑定已解绑的卡。
     */
    public static FinanceUserBankCard prepareResubmit(FinanceUserBankCard occupied, Long userId) {
        if (occupied == null) {
            return null;
        }
        if (userId == null || !userId.equals(occupied.getUserId())) {
            throw new CommonException("该银行卡已绑定过其他用户，不能再次绑定");
        }
        String status = occupied.getStatus();
        if (BIND_PENDING.equals(status) || UNBIND_PENDING.equals(status)) {
            throw new CommonException("该银行卡正在审核中");
        }
        if (BOUND.equals(status)) {
            throw new CommonException("该银行卡已绑定");
        }
        if (UNBOUND.equals(status)) {
            return occupied;
        }
        throw new CommonException("该银行卡当前不能提交绑定");
    }
}
