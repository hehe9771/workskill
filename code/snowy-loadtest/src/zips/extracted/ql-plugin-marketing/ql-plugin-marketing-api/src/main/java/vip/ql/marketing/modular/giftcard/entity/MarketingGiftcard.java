/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.marketing.modular.giftcard.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import vip.ql.common.pojo.CommonEntity;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/**
 * 礼品卡实体
 **/
@Getter
@Setter
@TableName("marketing_giftcard")
public class MarketingGiftcard extends CommonEntity {

    @TableId
    @Schema(description = "主键")
    private Long id;

    @Schema(description = "租户ID")
    private String tenantId;

    @Schema(description = "礼品卡名称")
    private String giftcardName;

    @Schema(description = "礼品卡类型：BALANCE储值 EXCHANGE兑换")
    private String giftcardType;

    @Schema(description = "关联卡次ID")
    private Long batchId;

    @Schema(description = "发行总量")
    private Integer totalCount;

    @Schema(description = "已兑换")
    private Integer usedCount;

    @Schema(description = "封面图")
    private String coverImage;

    @Schema(description = "使用须知")
    private String instructions;

    @Schema(description = "有效期类型：PERMANENT永久 TIME_RANGE时间段")
    private String validType;

    @Schema(description = "有效开始时间")
    private Date validStartTime;

    @Schema(description = "有效结束时间")
    private Date validEndTime;

    @Schema(description = "储值金额")
    private BigDecimal balanceAmount;

    @Schema(description = "兑换模式：FIXED_BUNDLE固定套餐 PICK_N任选N件")
    private String exchangeMode;

    @Schema(description = "任选件数")
    private Integer pickCount;

    @Schema(description = "状态：ENABLED启用 DISABLED禁用")
    private String status;

    @Schema(description = "排序")
    private Integer sortCode;

    @TableField(exist = false)
    @Schema(description = "卡次名称")
    private String batchName;

    @TableField(exist = false)
    @Schema(description = "兑换商品列表")
    private List<MarketingGiftcardProduct> productList;

    @TableField(exist = false)
    @Schema(description = "卡号（C端校验返回）")
    private String cardNumber;

    @TableField(exist = false)
    @Schema(description = "卡密ID（C端校验返回）")
    private Long codeId;
}
