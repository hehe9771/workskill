/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.member.api.result;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.Date;

@Getter
@Setter
public class MemberBalanceLogView {
    private Long id;
    private String tenantId;
    private Long userId;
    private String scene;
    private BigDecimal amount;
    private BigDecimal beforeBalance;
    private BigDecimal afterBalance;
    private String description;
    private String remark;
    private Long orderId;
    private String orderNo;
    private Long signPackageId;
    private String account;
    private Integer cid;
    private String userName;
    private String identityTagName;
    private Date createTime;
    private Date updateTime;
}
