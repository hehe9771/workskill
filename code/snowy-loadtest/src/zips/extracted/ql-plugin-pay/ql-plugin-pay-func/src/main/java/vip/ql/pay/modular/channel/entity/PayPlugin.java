/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.pay.modular.channel.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import vip.ql.common.pojo.CommonEntity;

/**
 * 支付插件注册
 */
@Getter
@Setter
@TableName("PAY_PLUGIN")
public class PayPlugin extends CommonEntity {

    @TableId
    @Schema(description = "主键")
    private String id;

    @Schema(description = "租户id")
    private String tenantId;

    @Schema(description = "插件编码 WXPAY/ALIPAY/LESHUA/ZJZF/CHINAUMS/JOINPAY/SAOMAFU/FASTMONEY")
    private String pluginCode;

    @Schema(description = "插件名称")
    private String pluginName;

    @Schema(description = "支持的支付平台，逗号分隔")
    private String payTypes;

    @Schema(description = "状态 0禁用 1启用")
    private Integer status;

    @Schema(description = "备注")
    private String remark;
}
