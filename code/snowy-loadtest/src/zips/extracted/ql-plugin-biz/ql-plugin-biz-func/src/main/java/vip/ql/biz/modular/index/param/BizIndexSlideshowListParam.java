/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.biz.modular.index.param;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

/**
 * 轮播图列表参数
 *
 * @author yubaoshan
 **/
@Getter
@Setter
public class BizIndexSlideshowListParam {

    /** 位置" */
    @Schema(description = "位置")
    private String place;
}
