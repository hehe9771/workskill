/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.shop.modular.productsku.controller;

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
import vip.ql.shop.modular.productsku.entity.ShopProductSku;
import vip.ql.shop.modular.productsku.param.ShopProductSkuAddParam;
import vip.ql.shop.modular.productsku.param.ShopProductSkuEditParam;
import vip.ql.shop.modular.productsku.param.ShopProductSkuIdParam;
import vip.ql.shop.modular.productsku.param.ShopProductSkuPageParam;
import vip.ql.shop.modular.productsku.service.ShopProductSkuService;

import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import java.io.IOException;
import java.util.List;

/**
 * 商品SKU表控制器
 *
 * @author 百花缭乱
 */
@Tag(name = "商品SKU表控制器")
@RestController
@Validated
public class ShopProductSkuController {

    @Resource
    private ShopProductSkuService shopProductSkuService;

    /**
     * 获取商品SKU表分页
     *
     * @author 百花缭乱
     * @date  2026/06/14 00:26
     */
    @Operation(summary = "获取商品SKU表分页")
    @SaCheckPermission({"/shop/productsku/page", "/shop/sku/page"})
    @GetMapping({"/shop/productsku/page", "/shop/sku/page"})
    public CommonResult<Page<ShopProductSku>> page(ShopProductSkuPageParam shopProductSkuPageParam) {
        return CommonResult.data(shopProductSkuService.page(shopProductSkuPageParam));
    }

    /** 兼容旧路径 /shop/sku/list（同 page） */
    @Operation(summary = "获取商品SKU列表（兼容路径）")
    @SaCheckPermission({"/shop/productsku/page", "/shop/sku/page", "/shop/sku/list"})
    @GetMapping("/shop/sku/list")
    public CommonResult<Page<ShopProductSku>> listAlias(ShopProductSkuPageParam shopProductSkuPageParam) {
        return page(shopProductSkuPageParam);
    }

    /**
     * 添加商品SKU表
     *
     * @author 百花缭乱
     * @date  2026/06/14 00:26
     */
    @Operation(summary = "添加商品SKU表")
    @CommonLog("添加商品SKU表")
    @SaCheckPermission("/shop/productsku/add")
    @PostMapping("/shop/productsku/add")
    public CommonResult<String> add(@RequestBody @Valid ShopProductSkuAddParam shopProductSkuAddParam) {
        shopProductSkuService.add(shopProductSkuAddParam);
        return CommonResult.ok();
    }

    /**
     * 编辑商品SKU表
     *
     * @author 百花缭乱
     * @date  2026/06/14 00:26
     */
    @Operation(summary = "编辑商品SKU表")
    @CommonLog("编辑商品SKU表")
    @SaCheckPermission("/shop/productsku/edit")
    @PostMapping("/shop/productsku/edit")
    public CommonResult<String> edit(@RequestBody @Valid ShopProductSkuEditParam shopProductSkuEditParam) {
        shopProductSkuService.edit(shopProductSkuEditParam);
        return CommonResult.ok();
    }

    /**
     * 删除商品SKU表
     *
     * @author 百花缭乱
     * @date  2026/06/14 00:26
     */
    @Operation(summary = "删除商品SKU表")
    @CommonLog("删除商品SKU表")
    @SaCheckPermission("/shop/productsku/delete")
    @PostMapping("/shop/productsku/delete")
    public CommonResult<String> delete(@RequestBody @Valid @NotEmpty(message = "集合不能为空")
                                                   List<ShopProductSkuIdParam> shopProductSkuIdParamList) {
        shopProductSkuService.delete(shopProductSkuIdParamList);
        return CommonResult.ok();
    }

    /**
     * 获取商品SKU表详情
     *
     * @author 百花缭乱
     * @date  2026/06/14 00:26
     */
    @Operation(summary = "获取商品SKU表详情")
    @SaCheckPermission({"/shop/productsku/detail", "/shop/sku/detail"})
    @GetMapping({"/shop/productsku/detail", "/shop/sku/detail"})
    public CommonResult<ShopProductSku> detail(@Valid ShopProductSkuIdParam shopProductSkuIdParam) {
        return CommonResult.data(shopProductSkuService.detail(shopProductSkuIdParam));
    }

    /**
     * 下载商品SKU表导入模板
     *
     * @author 百花缭乱
     * @date  2026/06/14 00:26
     */
    @Operation(summary = "下载商品SKU表导入模板")
    @GetMapping(value = "/shop/productsku/downloadImportTemplate", produces = MediaType.APPLICATION_OCTET_STREAM_VALUE)
    public void downloadImportTemplate(HttpServletResponse response) throws IOException {
        shopProductSkuService.downloadImportTemplate(response);
    }

    /**
     * 导入商品SKU表
     *
     * @author 百花缭乱
     * @date  2026/06/14 00:26
     */
    @Operation(summary = "导入商品SKU表")
    @CommonLog("导入商品SKU表")
    @SaCheckPermission("/shop/productsku/importData")
    @PostMapping("/shop/productsku/importData")
    public CommonResult<JSONObject> importData(@RequestPart("file") MultipartFile file) {
        return CommonResult.data(shopProductSkuService.importData(file));
    }

    /**
     * 导出商品SKU表
     *
     * @author 百花缭乱
     * @date  2026/06/14 00:26
     */
    @Operation(summary = "导出商品SKU表")
    @SaCheckPermission("/shop/productsku/exportData")
    @PostMapping(value = "/shop/productsku/exportData", produces = MediaType.APPLICATION_OCTET_STREAM_VALUE)
    public void exportData(@RequestBody List<ShopProductSkuIdParam> shopProductSkuIdParamList, HttpServletResponse response) throws IOException {
        shopProductSkuService.exportData(shopProductSkuIdParamList, response);
    }
}
