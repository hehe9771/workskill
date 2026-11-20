/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.member.modular.stats.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import vip.ql.common.pojo.CommonEntity;

/**
 * 会员统计指标
 */
@Getter
@Setter
@TableName("member_stats")
public class MemberStats extends CommonEntity {

    @TableId
    @Schema(description = "主键")
    private Long id;

    @Schema(description = "租户ID")
    private String tenantId;

    @Schema(description = "指标键")
    private String statKey;

    @Schema(description = "指标值")
    private Long statValue;

    @Schema(description = "备注")
    private String remark;
}
