/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.biz.modular.mallmessage.result;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

/**
 * 商城消息状态统计
 */
@Getter
@Setter
public class BizMallMessageStatsResult {

    @Schema(description = "全部")
    private long all;

    @Schema(description = "草稿")
    private long draft;

    @Schema(description = "已发布")
    private long published;

    @Schema(description = "已撤回")
    private long withdrawn;
}
