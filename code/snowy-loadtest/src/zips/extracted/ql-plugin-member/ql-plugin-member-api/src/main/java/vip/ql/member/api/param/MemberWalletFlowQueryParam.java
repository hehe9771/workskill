package vip.ql.member.api.param;

import lombok.Getter;
import lombok.Setter;

import java.util.Date;

/**
 * 青蓝集团3.0系统开发
 * 四本钱包流水区间查询，两端都含。
 */
@Getter
@Setter
public class MemberWalletFlowQueryParam {
    private Date start;
    private Date end;
}
