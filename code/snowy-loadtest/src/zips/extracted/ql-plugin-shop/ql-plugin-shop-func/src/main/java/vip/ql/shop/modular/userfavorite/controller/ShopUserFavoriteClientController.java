/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.shop.modular.userfavorite.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import vip.ql.auth.core.annotation.SaClientCheckLogin;
import vip.ql.auth.core.util.StpClientUtil;
import vip.ql.common.pojo.CommonResult;
import vip.ql.shop.modular.userfavorite.param.ShopUserFavoriteClientAddParam;
import vip.ql.shop.modular.userfavorite.param.ShopUserFavoriteClientPageParam;
import vip.ql.shop.modular.userfavorite.param.ShopUserFavoriteIdParam;
import vip.ql.shop.modular.userfavorite.result.ShopUserFavoriteClientResult;
import vip.ql.shop.modular.userfavorite.service.ShopUserFavoriteClientService;

import java.util.List;

/**
 * C端商品收藏
 *
 * @author lyq
 */
@Tag(name = "C端商品收藏")
@RestController
@Validated
public class ShopUserFavoriteClientController {

    @Resource
    private ShopUserFavoriteClientService shopUserFavoriteClientService;

    @Operation(summary = "当前用户收藏分页")
    @SaClientCheckLogin
    @GetMapping("/shop/userfavorite/client/page")
    public CommonResult<Page<ShopUserFavoriteClientResult>> page(ShopUserFavoriteClientPageParam param) {
        return CommonResult.data(shopUserFavoriteClientService.page(StpClientUtil.getLoginIdAsLong(), param));
    }

    @Operation(summary = "添加收藏")
    @SaClientCheckLogin
    @PostMapping("/shop/userfavorite/client/add")
    public CommonResult<Long> add(@RequestBody @Valid ShopUserFavoriteClientAddParam param) {
        return CommonResult.data(shopUserFavoriteClientService.add(StpClientUtil.getLoginIdAsLong(), param));
    }

    @Operation(summary = "取消收藏")
    @SaClientCheckLogin
    @PostMapping("/shop/userfavorite/client/delete")
    public CommonResult<String> delete(
            @RequestBody @Valid @NotEmpty(message = "集合不能为空") @Size(max = 100, message = "单次最多删除100条")
            List<ShopUserFavoriteIdParam> params) {
        shopUserFavoriteClientService.delete(StpClientUtil.getLoginIdAsLong(),
                params.stream().map(ShopUserFavoriteIdParam::getId).toList());
        return CommonResult.ok();
    }
}
