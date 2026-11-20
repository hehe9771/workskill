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

import java.util.Date;

/**
 * 礼品卡卡密实体
 **/
@Getter
@Setter
@TableName("marketing_giftcard_code")
public class MarketingGiftcardCode extends CommonEntity {

    @TableId
    @Schema(description = "主键")
    private Long id;

    @Schema(description = "租户ID")
    private String tenantId;

    @Schema(description = "卡次ID")
    private Long batchId;

    @Schema(description = "礼品卡ID")
    private Long giftcardId;

    @Schema(description = "卡号")
    private String cardNumber;

    @Schema(description = "卡密")
    private String cardPassword;

    @Schema(description = "卡类型：BALANCE/EXCHANGE")
    private String cardType;

    @Schema(description = "兑换用户ID")
    private Long userId;

    @Schema(description = "状态：UNUSED/USED/ALLOCATED/EXPIRED")
    private String codeStatus;

    @Schema(description = "激活时间")
    private Date activeTime;

    @Schema(description = "到期时间")
    private Date expireTime;

    @Schema(description = "备注")
    private String remark;

    @TableField(exist = false)
    @Schema(description = "卡次名称")
    private String batchName;

    @TableField(exist = false)
    @Schema(description = "礼品卡名称")
    private String giftcardName;
}
