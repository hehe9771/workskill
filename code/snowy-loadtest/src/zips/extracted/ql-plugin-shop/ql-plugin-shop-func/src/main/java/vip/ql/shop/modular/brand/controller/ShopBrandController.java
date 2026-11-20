/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.shop.modular.brand.controller;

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
import vip.ql.shop.modular.brand.entity.ShopBrand;
import vip.ql.shop.modular.brand.param.ShopBrandAddParam;
import vip.ql.shop.modular.brand.param.ShopBrandEditParam;
import vip.ql.shop.modular.brand.param.ShopBrandIdParam;
import vip.ql.shop.modular.brand.param.ShopBrandPageParam;
import vip.ql.shop.modular.brand.service.ShopBrandService;

import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import java.io.IOException;
import java.util.List;

/**
 * 品牌维护控制器
 *
 * @author 百花缭乱
 */
@Tag(name = "品牌维护控制器")
@RestController
@Validated
public class ShopBrandController {

    @Resource
    private ShopBrandService shopBrandService;

    /**
     * 获取品牌维护分页
     *
     * @author 百花缭乱
     * @date  2026/06/13 23:52
     */
    @Operation(summary = "获取品牌维护分页")
    @SaCheckPermission("/shop/brand/page")
    @GetMapping("/shop/brand/page")
    public CommonResult<Page<ShopBrand>> page(ShopBrandPageParam shopBrandPageParam) {
        return CommonResult.data(shopBrandService.page(shopBrandPageParam));
    }

    /**
     * 添加品牌维护
     *
     * @author 百花缭乱
     * @date  2026/06/13 23:52
     */
    @Operation(summary = "添加品牌维护")
    @CommonLog("添加品牌维护")
    @SaCheckPermission("/shop/brand/add")
    @PostMapping("/shop/brand/add")
    public CommonResult<String> add(@RequestBody @Valid ShopBrandAddParam shopBrandAddParam) {
        shopBrandService.add(shopBrandAddParam);
        return CommonResult.ok();
    }

    /**
     * 编辑品牌维护
     *
     * @author 百花缭乱
     * @date  2026/06/13 23:52
     */
    @Operation(summary = "编辑品牌维护")
    @CommonLog("编辑品牌维护")
    @SaCheckPermission("/shop/brand/edit")
    @PostMapping("/shop/brand/edit")
    public CommonResult<String> edit(@RequestBody @Valid ShopBrandEditParam shopBrandEditParam) {
        shopBrandService.edit(shopBrandEditParam);
        return CommonResult.ok();
    }

    /**
     * 删除品牌维护
     *
     * @author 百花缭乱
     * @date  2026/06/13 23:52
     */
    @Operation(summary = "删除品牌维护")
    @CommonLog("删除品牌维护")
    @SaCheckPermission("/shop/brand/delete")
    @PostMapping("/shop/brand/delete")
    public CommonResult<String> delete(@RequestBody @Valid @NotEmpty(message = "集合不能为空")
                                                   List<ShopBrandIdParam> shopBrandIdParamList) {
        shopBrandService.delete(shopBrandIdParamList);
        return CommonResult.ok();
    }

    /**
     * 获取品牌维护详情
     *
     * @author 百花缭乱
     * @date  2026/06/13 23:52
     */
    @Operation(summary = "获取品牌维护详情")
    @SaCheckPermission("/shop/brand/detail")
    @GetMapping("/shop/brand/detail")
    public CommonResult<ShopBrand> detail(@Valid ShopBrandIdParam shopBrandIdParam) {
        return CommonResult.data(shopBrandService.detail(shopBrandIdParam));
    }

    /**
     * 下载品牌维护导入模板
     *
     * @author 百花缭乱
     * @date  2026/06/13 23:52
     */
    @Operation(summary = "下载品牌维护导入模板")
    @GetMapping(value = "/shop/brand/downloadImportTemplate", produces = MediaType.APPLICATION_OCTET_STREAM_VALUE)
    public void downloadImportTemplate(HttpServletResponse response) throws IOException {
        shopBrandService.downloadImportTemplate(response);
    }

    /**
     * 导入品牌维护
     *
     * @author 百花缭乱
     * @date  2026/06/13 23:52
     */
    @Operation(summary = "导入品牌维护")
    @CommonLog("导入品牌维护")
    @SaCheckPermission("/shop/brand/importData")
    @PostMapping("/shop/brand/importData")
    public CommonResult<JSONObject> importData(@RequestPart("file") MultipartFile file) {
        return CommonResult.data(shopBrandService.importData(file));
    }

    /**
     * 导出品牌维护
     *
     * @author 百花缭乱
     * @date  2026/06/13 23:52
     */
    @Operation(summary = "导出品牌维护")
    @SaCheckPermission("/shop/brand/exportData")
    @PostMapping(value = "/shop/brand/exportData", produces = MediaType.APPLICATION_OCTET_STREAM_VALUE)
    public void exportData(@RequestBody List<ShopBrandIdParam> shopBrandIdParamList, HttpServletResponse response) throws IOException {
        shopBrandService.exportData(shopBrandIdParamList, response);
    }
}
