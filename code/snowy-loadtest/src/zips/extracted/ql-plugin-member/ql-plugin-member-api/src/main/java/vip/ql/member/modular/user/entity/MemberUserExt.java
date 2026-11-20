/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.member.modular.user.entity;

import com.baomidou.mybatisplus.annotation.FieldStrategy;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import vip.ql.common.pojo.CommonEntity;

import java.math.BigDecimal;

/**
 * 会员扩展实体
 */
@Getter
@Setter
@TableName("member_user_ext")
public class MemberUserExt extends CommonEntity {

    @TableId
    @Schema(description = "主键，同client_user.id")
    private Long id;

    @Schema(description = "租户ID")
    private String tenantId;

    @Schema(description = "余额")
    private BigDecimal balance;

    @Schema(description = "余额在途冻结")
    private BigDecimal balanceFrozen;

    @Schema(description = "积分")
    private Integer points;

    @Schema(description = "合并用户ID")
    private String mergeUserId;

    @Schema(description = "备注")
    private String remark;

    @Schema(description = "会员特殊身份")
    private String specialIdentity;

    @Schema(description = "active业务角色JSON")
    private String roleCodesJson;

    /** 生成列：有业务角色 JSON 时为 1，用于避免 role_codes_json 全表 LIKE */
    @Schema(description = "是否有业务角色JSON（生成列）")
    @TableField(value = "role_codes_present", insertStrategy = FieldStrategy.NEVER, updateStrategy = FieldStrategy.NEVER)
    private Integer roleCodesPresent;

    @Schema(description = "身份标签")
    private String identityTag;

    @Schema(description = "会员等级编码")
    private String benefitLevel;

    @Schema(description = "管辖省")
    private String regionProvince;

    @Schema(description = "管辖市")
    private String regionCity;

    @Schema(description = "管辖区县")
    private String regionDistrict;

    @Schema(description = "佣金计算开关 Y/N")
    private String commissionCalcEnabled;

    @Schema(description = "代金券余额")
    private java.math.BigDecimal voucherBalance;

    @Schema(description = "复购券在途冻结")
    private java.math.BigDecimal voucherFrozen;

    @Schema(description = "补贴券余额")
    private java.math.BigDecimal subsidyBalance;

    @Schema(description = "补贴券在途冻结")
    private java.math.BigDecimal subsidyFrozen;

    @Schema(description = "体检抵用券余额（仅复购可扣）")
    private java.math.BigDecimal healthVoucherBalance;

    @Schema(description = "退款金")
    private java.math.BigDecimal refundCredit;

    @Schema(description = "退款金在途冻结")
    private java.math.BigDecimal refundCreditFrozen;

    @Schema(description = "身份累计业绩")
    private BigDecimal performanceAmount;

    @Schema(description = "充值金")
    private java.math.BigDecimal rechargeCredit;

    @Schema(description = "充值金历史冻结")
    private java.math.BigDecimal rechargeCreditFrozen;

    @Schema(description = "绑定服务商ID")
    private Long boundServiceProviderId;

    @Schema(description = "绑定服务商用户编号（CID）")
    @TableField(exist = false)
    private Integer boundServiceProviderCid;

    @Schema(description = "账号")
    @TableField(exist = false)
    private String account;

    @Schema(description = "用户编号（来自 client_user.cid）")
    @TableField(exist = false)
    private Integer cid;

    @Schema(description = "昵称")
    @TableField(exist = false)
    private String name;

    @Schema(description = "真实姓名")
    @TableField(exist = false)
    private String realName;

    @Schema(description = "注册来源编码")
    @TableField(exist = false)
    private String registerSource;

    @Schema(description = "注册来源名称")
    @TableField(exist = false)
    private String registerSourceName;

    @Schema(description = "绑定服务商名称")
    @TableField(exist = false)
    private String serviceProviderName;

    @Schema(description = "佣金总额")
    @TableField(exist = false)
    private BigDecimal commissionAmount;

    @Schema(description = "已抽奖金额")
    @TableField(exist = false)
    private BigDecimal lotteryAmount;

    @Schema(description = "抽奖次数")
    @TableField(exist = false)
    private Integer lotteryCount;

    @Schema(description = "已完成订单数")
    @TableField(exist = false)
    private Long orderCount;

    @Schema(description = "已完成订单金额")
    @TableField(exist = false)
    private BigDecimal orderAmount;

    @Schema(description = "最近登录时间")
    @TableField(exist = false)
    private java.util.Date lastLoginTime;

    @Schema(description = "手机号")
    @TableField(exist = false)
    private String phone;

    @Schema(description = "头像")
    @TableField(exist = false)
    private String avatar;

    @Schema(description = "注册时间（展示用，来自 client_user）")
    @TableField(exist = false)
    @JsonProperty("createTime")
    private java.util.Date userCreateTime;

    @Schema(description = "推荐人用户ID")
    @TableField(exist = false)
    private Long referrerUserId;

    @Schema(description = "推荐人昵称")
    @TableField(exist = false)
    private String referrerName;

    @Schema(description = "推荐人用户编号（来自 client_user.cid）")
    @TableField(exist = false)
    private Integer referrerCid;

    @Schema(description = "身份标签名称")
    @TableField(exist = false)
    private String identityTagName;

    @Schema(description = "角色编码（展示用，存于 specialIdentity）")
    @TableField(exist = false)
    private String beneficiaryCode;

    @Schema(description = "角色名称")
    @TableField(exist = false)
    private String beneficiaryName;

    @Schema(description = "用户状态 ENABLE/DISABLE")
    @TableField(exist = false)
    private String userStatus;

    @Schema(description = "未还欠款")
    @TableField(exist = false)
    private BigDecimal debtAmount;

    @Schema(description = "角色账户可用佣金余额合计")
    @TableField(exist = false)
    private BigDecimal commissionBalance;

    @Schema(description = "伞下人数")
    @TableField(exist = false)
    private Integer teamCount;

    @Schema(description = "伞下业绩")
    @TableField(exist = false)
    private BigDecimal teamAmount;

    @Schema(description = "是否购买拓客套餐")
    @TableField(exist = false)
    private String acquisitionPackage;
}
