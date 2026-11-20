/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.member.modular.user.param;

import com.alibaba.excel.annotation.ExcelProperty;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 会员列表ExportRow
 */
@Getter
@Setter
public class MemberUserExportRow {

    @ExcelProperty("编号")
    private Long id;

    @ExcelProperty("用户编号")
    private Integer cid;

    @ExcelProperty("账号")
    private String account;

    @ExcelProperty("会员名称")
    private String name;

    @ExcelProperty("真实姓名")
    private String realName;

    @ExcelProperty("手机号")
    private String phone;

    @ExcelProperty("推荐人编号")
    private Integer referrerCid;

    @ExcelProperty("推荐人")
    private String referrerName;

    @ExcelProperty("角色")
    private String roleNames;

    @ExcelProperty("权益等级")
    private String levelName;

    @ExcelProperty("余额")
    private BigDecimal balance;

    @ExcelProperty("青元宝")
    private BigDecimal yuanbao;

    @ExcelProperty("现金收益")
    private BigDecimal cashIncome;

    @ExcelProperty("退款金")
    private BigDecimal refundCredit;

    @ExcelProperty("充值金")
    private BigDecimal rechargeCredit;

    @ExcelProperty("佣金")
    private BigDecimal commissionAmount;

    @ExcelProperty("欠款金额")
    private BigDecimal debtAmount;

    @ExcelProperty("已抽奖励金额")
    private BigDecimal lotteryAmount;

    @ExcelProperty("抽奖次数")
    private Integer lotteryCount;

    @ExcelProperty("订单数")
    private Long orderCount;

    @ExcelProperty("订单金额")
    private BigDecimal orderAmount;

    @ExcelProperty("注册时间")
    private Date createTime;

    @ExcelProperty("最后登录时间")
    private Date lastLoginTime;
}
