package vip.ql.member.api.result;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 青蓝集团3.0系统开发
 * 四本钱包流水逐笔记录。金额保留正负。
 */
@Getter
@Setter
public class MemberWalletFlowView {
    private String asset;
    private String scene;
    private BigDecimal amount;
    private Long userId;
    private String orderNo;
    private String bizId;
    private String payMethod;
    private Date createTime;
}
