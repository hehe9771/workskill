/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.member.modular.user.result;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 管理端会员详情
 */
@Getter
@Setter
public class MemberUserDetailResult {

    @Schema(description = "用户ID（雪花主键）")
    private Long userId;

    @Schema(description = "用户编号")
    private Integer cid;

    @Schema(description = "账号")
    private String account;

    @Schema(description = "昵称")
    private String nickname;

    @Schema(description = "真实姓名")
    private String realName;

    @Schema(description = "手机号")
    private String phone;

    @Schema(description = "头像")
    private String avatar;

    @Schema(description = "注册来源编码")
    private String registerSource;

    @Schema(description = "注册来源名称")
    private String registerSourceName;

    @Schema(description = "注册时间")
    private Date createTime;

    @Schema(description = "最近登录时间")
    private Date lastLoginTime;

    @Schema(description = "用户状态")
    private String userStatus;

    @Schema(description = "备注")
    private String remark;

    @Schema(description = "身份标签")
    private String identityTag;

    @Schema(description = "身份标签名称")
    private String identityTagName;

    @Schema(description = "会员等级编码")
    private String benefitLevel;

    @Schema(description = "角色编码")
    private String beneficiaryCode;

    @Schema(description = "角色名称")
    private String beneficiaryName;

    @Schema(description = "多角色JSON（含中文名）")
    private String roleCodesJson;

    @Schema(description = "管辖省")
    private String regionProvince;

    @Schema(description = "管辖市")
    private String regionCity;

    @Schema(description = "管辖区县")
    private String regionDistrict;

    @Schema(description = "绑定服务商ID")
    private Long boundServiceProviderId;

    @Schema(description = "绑定服务商用户编号（CID）")
    private Integer boundServiceProviderCid;

    @Schema(description = "绑定服务商名称")
    private String serviceProviderName;

    @Schema(description = "推荐人用户ID")
    private Long referrerUserId;

    @Schema(description = "推荐人用户编号（cid）")
    private Integer referrerCid;

    @Schema(description = "推荐人昵称")
    private String referrerName;

    @Schema(description = "佣金计算开关")
    private String commissionCalcEnabled;

    @Schema(description = "余额")
    private BigDecimal balance;

    @Schema(description = "积分")
    private Integer points;

    @Schema(description = "青元宝")
    private BigDecimal yuanbao;

    @Schema(description = "现金收益")
    private BigDecimal cashIncome;

    @Schema(description = "代金券余额")
    private BigDecimal voucherBalance;

    @Schema(description = "身份累计业绩")
    private BigDecimal performanceAmount;

    @Schema(description = "补贴券余额")
    private BigDecimal subsidyBalance;

    @Schema(description = "已打款提现金额")
    private BigDecimal withdrawAmount;

    @Schema(description = "体检抵用券余额")
    private BigDecimal healthVoucherBalance;

    @Schema(description = "退款金")
    private BigDecimal refundCredit;

    @Schema(description = "充值金")
    private BigDecimal rechargeCredit;

    @Schema(description = "充值金历史冻结")
    private BigDecimal rechargeCreditFrozen;

    @Schema(description = "佣金（已入账，不含待入账）")
    private BigDecimal commissionAmount;

    @Schema(description = "待入账佣金")
    private BigDecimal pendingCommission;

    @Schema(description = "已入账佣金")
    private BigDecimal settledCommission;

    @Schema(description = "未还欠款")
    private BigDecimal debtAmount;

    @Schema(description = "角色账户可用佣金余额合计")
    private BigDecimal commissionBalance;

    @Schema(description = "已抽奖金额")
    private BigDecimal lotteryAmount;

    @Schema(description = "抽奖次数")
    private Integer lotteryCount;

    @Schema(description = "已完成订单数")
    private Long orderCount;

    @Schema(description = "已完成订单金额")
    private BigDecimal orderAmount;

    @Schema(description = "配送站ID")
    private String deliveryStationId;

    @Schema(description = "配送站名称")
    private String deliveryStationName;

    @Schema(description = "仓储中心ID")
    private String warehouseId;

    @Schema(description = "仓储中心名称")
    private String warehouseName;
}
