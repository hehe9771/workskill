/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.shop.modular.productcomment.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import vip.ql.auth.core.annotation.SaClientCheckLogin;
import vip.ql.auth.core.util.StpClientUtil;
import vip.ql.common.pojo.CommonResult;
import vip.ql.shop.modular.productcomment.param.ShopProductCommentClientAddParam;
import vip.ql.shop.modular.productcomment.param.ShopProductCommentClientPageParam;
import vip.ql.shop.modular.productcomment.result.ShopProductCommentClientResult;
import vip.ql.shop.modular.productcomment.service.ShopProductCommentClientService;

/**
 * C端商品评价
 *
 * @author lyq
 */
@Tag(name = "C端商品评价")
@RestController
@Validated
public class ShopProductCommentClientController {

    @Resource
    private ShopProductCommentClientService shopProductCommentClientService;

    @Operation(summary = "公开商品评价分页")
    @GetMapping("/shop/productcomment/client/page")
    public CommonResult<Page<ShopProductCommentClientResult>> page(
            @Valid ShopProductCommentClientPageParam param) {
        return CommonResult.data(shopProductCommentClientService.page(param));
    }

    @Operation(summary = "上传评价图片")
    @SaClientCheckLogin
    @PostMapping("/shop/productcomment/client/uploadImage")
    public CommonResult<String> uploadImage(@RequestPart("file") MultipartFile file) {
        return CommonResult.data(shopProductCommentClientService.uploadImage(file));
    }

    @Operation(summary = "发表商品评价")
    @SaClientCheckLogin
    @PostMapping("/shop/productcomment/client/add")
    public CommonResult<String> add(@RequestBody @Valid ShopProductCommentClientAddParam param) {
        shopProductCommentClientService.add(StpClientUtil.getLoginIdAsLong(), param);
        return CommonResult.ok();
    }
}
