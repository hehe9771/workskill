/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.shop.modular.producttag.param;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

/**
 * 标签指定会员可见参数
 **/
@Getter
@Setter
public class ShopProductTagMemberParam {

    @Schema(description = "会员用户ID")
    private Long userId;

    @Schema(description = "本人可见 Y/N")
    private String seeSelf;

    @Schema(description = "直推可见 Y/N")
    private String seeDirect;

    @Schema(description = "团队可见 Y/N")
    private String seeTeam;

    @Schema(description = "可见用户身份码，空表示该范围内不限身份")
    private List<String> identityCodes;
}
