/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.pay.modular.channel.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import vip.ql.common.pojo.CommonEntity;

import java.math.BigDecimal;

/**
 * 支付商户
 */
@Getter
@Setter
@TableName("PAY_MERCHANT")
public class PayMerchant extends CommonEntity {

    @TableId
    @Schema(description = "主键")
    private Long id;

    @Schema(description = "租户id")
    private String tenantId;

    @Schema(description = "插件编码")
    private String pluginCode;

    @Schema(description = "商户号")
    private String mchId;

    @Schema(description = "商户名称")
    private String mchName;

    @Schema(description = "回调地址")
    private String notifyUrl;

    @Schema(description = "扩展参数 JSON")
    private String extraParams;

    @Schema(description = "状态 0禁用 1启用")
    private Integer status;

    @Schema(description = "权重")
    private Integer weight;

    @Schema(description = "单笔最小金额")
    private BigDecimal minAmount;

    @Schema(description = "单笔最大金额")
    private BigDecimal maxAmount;

    @Schema(description = "商户日收款额度 NULL或<=0不限")
    private BigDecimal dailyQuota;
}
