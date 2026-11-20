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

/**
 * 礼品卡卡次实体
 **/
@Getter
@Setter
@TableName("marketing_giftcard_batch")
public class MarketingGiftcardBatch extends CommonEntity {

    @TableId
    @Schema(description = "主键")
    private Long id;

    @Schema(description = "租户ID")
    private String tenantId;

    @Schema(description = "卡次名称")
    private String batchName;

    @Schema(description = "卡号前缀")
    private String cardPrefix;

    @Schema(description = "卡号后缀")
    private String cardSuffix;

    @Schema(description = "总量")
    private Integer totalCount;

    @Schema(description = "已用")
    private Integer usedCount;

    @TableField(exist = false)
    @Schema(description = "未使用数量")
    private Integer unusedCount;
}
