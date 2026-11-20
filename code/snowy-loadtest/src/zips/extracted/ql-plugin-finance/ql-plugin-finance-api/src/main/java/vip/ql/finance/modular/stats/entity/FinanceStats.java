/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.stats.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import vip.ql.common.pojo.CommonEntity;

import java.util.Date;

/**
 * 财务汇总统计。
 */
@Getter
@Setter
@TableName("finance_stats")
public class FinanceStats extends CommonEntity {

    @TableId
    @Schema(description = "主键")
    private Long id;

    @Schema(description = "租户ID")
    private String tenantId;

    @Schema(description = "统计键")
    private String statKey;

    @Schema(description = "JSON统计结果")
    private String statPayload;

    @Schema(description = "失效时间")
    private Date expireTime;

    @Schema(description = "备注")
    private String remark;
}
