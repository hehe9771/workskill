/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.shop.modular.productcomment.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import cn.hutool.json.JSONObject;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.MediaType;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import vip.ql.common.annotation.CommonLog;
import vip.ql.common.pojo.CommonResult;
import vip.ql.shop.modular.productcomment.entity.ShopProductComment;
import vip.ql.shop.modular.productcomment.param.ShopProductCommentAddParam;
import vip.ql.shop.modular.productcomment.param.ShopProductCommentEditParam;
import vip.ql.shop.modular.productcomment.param.ShopProductCommentIdParam;
import vip.ql.shop.modular.productcomment.param.ShopProductCommentPageParam;
import vip.ql.shop.modular.productcomment.service.ShopProductCommentService;

import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import java.io.IOException;
import java.util.List;

/**
 * 商品评论表控制器
 *
 * @author 百花缭乱
 */
@Tag(name = "商品评论表控制器")
@RestController
@Validated
public class ShopProductCommentController {

    @Resource
    private ShopProductCommentService shopProductCommentService;

    /**
     * 获取商品评论表分页
     *
     * @author 百花缭乱
     * @date  2026/06/15 22:01
     */
    @Operation(summary = "获取商品评论表分页")
    @SaCheckPermission("/shop/productcomment/page")
    @GetMapping("/shop/productcomment/page")
    public CommonResult<Page<ShopProductComment>> page(ShopProductCommentPageParam shopProductCommentPageParam) {
        return CommonResult.data(shopProductCommentService.page(shopProductCommentPageParam));
    }

    /**
     * 添加商品评论表
     *
     * @author 百花缭乱
     * @date  2026/06/15 22:01
     */
    @Operation(summary = "添加商品评论表")
    @CommonLog("添加商品评论表")
    @SaCheckPermission("/shop/productcomment/add")
    @PostMapping("/shop/productcomment/add")
    public CommonResult<String> add(@RequestBody @Valid ShopProductCommentAddParam shopProductCommentAddParam) {
        shopProductCommentService.add(shopProductCommentAddParam);
        return CommonResult.ok();
    }

    /**
     * 编辑商品评论表
     *
     * @author 百花缭乱
     * @date  2026/06/15 22:01
     */
    @Operation(summary = "编辑商品评论表")
    @CommonLog("编辑商品评论表")
    @SaCheckPermission("/shop/productcomment/edit")
    @PostMapping("/shop/productcomment/edit")
    public CommonResult<String> edit(@RequestBody @Valid ShopProductCommentEditParam shopProductCommentEditParam) {
        shopProductCommentService.edit(shopProductCommentEditParam);
        return CommonResult.ok();
    }

    /**
     * 删除商品评论表
     *
     * @author 百花缭乱
     * @date  2026/06/15 22:01
     */
    @Operation(summary = "删除商品评论表")
    @CommonLog("删除商品评论表")
    @SaCheckPermission("/shop/productcomment/delete")
    @PostMapping("/shop/productcomment/delete")
    public CommonResult<String> delete(@RequestBody @Valid @NotEmpty(message = "集合不能为空")
                                                   List<ShopProductCommentIdParam> shopProductCommentIdParamList) {
        shopProductCommentService.delete(shopProductCommentIdParamList);
        return CommonResult.ok();
    }

    /**
     * 获取商品评论表详情
     *
     * @author 百花缭乱
     * @date  2026/06/15 22:01
     */
    @Operation(summary = "获取商品评论表详情")
    @SaCheckPermission("/shop/productcomment/detail")
    @GetMapping("/shop/productcomment/detail")
    public CommonResult<ShopProductComment> detail(@Valid ShopProductCommentIdParam shopProductCommentIdParam) {
        return CommonResult.data(shopProductCommentService.detail(shopProductCommentIdParam));
    }

    /**
     * 下载商品评论表导入模板
     *
     * @author 百花缭乱
     * @date  2026/06/15 22:01
     */
    @Operation(summary = "下载商品评论表导入模板")
    @GetMapping(value = "/shop/productcomment/downloadImportTemplate", produces = MediaType.APPLICATION_OCTET_STREAM_VALUE)
    public void downloadImportTemplate(HttpServletResponse response) throws IOException {
        shopProductCommentService.downloadImportTemplate(response);
    }

    /**
     * 导入商品评论表
     *
     * @author 百花缭乱
     * @date  2026/06/15 22:01
     */
    @Operation(summary = "导入商品评论表")
    @CommonLog("导入商品评论表")
    @SaCheckPermission("/shop/productcomment/importData")
    @PostMapping("/shop/productcomment/importData")
    public CommonResult<JSONObject> importData(@RequestPart("file") MultipartFile file) {
        return CommonResult.data(shopProductCommentService.importData(file));
    }

    /**
     * 导出商品评论表
     *
     * @author 百花缭乱
     * @date  2026/06/15 22:01
     */
    @Operation(summary = "导出商品评论表")
    @SaCheckPermission("/shop/productcomment/exportData")
    @PostMapping(value = "/shop/productcomment/exportData", produces = MediaType.APPLICATION_OCTET_STREAM_VALUE)
    public void exportData(@RequestBody List<ShopProductCommentIdParam> shopProductCommentIdParamList, HttpServletResponse response) throws IOException {
        shopProductCommentService.exportData(shopProductCommentIdParamList, response);
    }
}
