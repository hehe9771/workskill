/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.shop.modular.productcategory.controller;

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
import vip.ql.shop.modular.productcategory.entity.ShopProductCategory;
import vip.ql.shop.modular.productcategory.param.ShopProductCategoryAddParam;
import vip.ql.shop.modular.productcategory.param.ShopProductCategoryEditParam;
import vip.ql.shop.modular.productcategory.param.ShopProductCategoryIdParam;
import vip.ql.shop.modular.productcategory.param.ShopProductCategoryPageParam;
import vip.ql.shop.modular.productcategory.service.ShopProductCategoryService;

import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import java.io.IOException;
import java.util.List;

/**
 * 商品分类控制器
 *
 * @author 百花缭乱
 */
@Tag(name = "商品分类控制器")
@RestController
@Validated
public class ShopProductCategoryController {

    @Resource
    private ShopProductCategoryService shopProductCategoryService;

    /**
     * 获取商品分类分页
     *
     * @author 百花缭乱
     * @date  2026/06/13 22:35
     */
    @Operation(summary = "获取商品分类分页")
    @SaCheckPermission("/shop/productcategory/page")
    @GetMapping("/shop/productcategory/page")
    public CommonResult<Page<ShopProductCategory>> page(ShopProductCategoryPageParam shopProductCategoryPageParam) {
        return CommonResult.data(shopProductCategoryService.page(shopProductCategoryPageParam));
    }

    /**
     * 商品分类树
     *
     * @author 百花缭乱
     * @date  2026/06/13 22:35
     **/
    @Operation(summary = "商品分类树")
    @SaCheckPermission("/shop/productcategory/tree")
    @GetMapping("/shop/productcategory/tree")
    public CommonResult<List<JSONObject>> tree(ShopProductCategoryPageParam shopProductCategoryPageParam) {
        return CommonResult.data(shopProductCategoryService.tree(shopProductCategoryPageParam));
    }

    /**
     * 根据id列表获取商品分类祖先路径节点
     *
     * @author 百花缭乱
     * @date  2026/06/13 22:35
     **/
    @Operation(summary = "根据id列表获取商品分类祖先路径节点")
    @PostMapping("/shop/productcategory/getAncestorNodes")
    public CommonResult<List<JSONObject>> getAncestorNodes(@RequestBody List<Long> idList) {
        return CommonResult.data(shopProductCategoryService.getAncestorNodes(idList));
    }

    /**
     * 添加商品分类
     *
     * @author 百花缭乱
     * @date  2026/06/13 22:35
     */
    @Operation(summary = "添加商品分类")
    @CommonLog("添加商品分类")
    @SaCheckPermission("/shop/productcategory/add")
    @PostMapping("/shop/productcategory/add")
    public CommonResult<String> add(@RequestBody @Valid ShopProductCategoryAddParam shopProductCategoryAddParam) {
        shopProductCategoryService.add(shopProductCategoryAddParam);
        return CommonResult.ok();
    }

    /**
     * 编辑商品分类
     *
     * @author 百花缭乱
     * @date  2026/06/13 22:35
     */
    @Operation(summary = "编辑商品分类")
    @CommonLog("编辑商品分类")
    @SaCheckPermission("/shop/productcategory/edit")
    @PostMapping("/shop/productcategory/edit")
    public CommonResult<String> edit(@RequestBody @Valid ShopProductCategoryEditParam shopProductCategoryEditParam) {
        shopProductCategoryService.edit(shopProductCategoryEditParam);
        return CommonResult.ok();
    }

    /**
     * 删除商品分类
     *
     * @author 百花缭乱
     * @date  2026/06/13 22:35
     */
    @Operation(summary = "删除商品分类")
    @CommonLog("删除商品分类")
    @SaCheckPermission("/shop/productcategory/delete")
    @PostMapping("/shop/productcategory/delete")
    public CommonResult<String> delete(@RequestBody @Valid @NotEmpty(message = "集合不能为空")
                                                   List<ShopProductCategoryIdParam> shopProductCategoryIdParamList) {
        shopProductCategoryService.delete(shopProductCategoryIdParamList);
        return CommonResult.ok();
    }

    /**
     * 获取商品分类详情
     *
     * @author 百花缭乱
     * @date  2026/06/13 22:35
     */
    @Operation(summary = "获取商品分类详情")
    @SaCheckPermission("/shop/productcategory/detail")
    @GetMapping("/shop/productcategory/detail")
    public CommonResult<ShopProductCategory> detail(@Valid ShopProductCategoryIdParam shopProductCategoryIdParam) {
        return CommonResult.data(shopProductCategoryService.detail(shopProductCategoryIdParam));
    }

    /**
     * 下载商品分类导入模板
     *
     * @author 百花缭乱
     * @date  2026/06/13 22:35
     */
    @Operation(summary = "下载商品分类导入模板")
    @GetMapping(value = "/shop/productcategory/downloadImportTemplate", produces = MediaType.APPLICATION_OCTET_STREAM_VALUE)
    public void downloadImportTemplate(HttpServletResponse response) throws IOException {
        shopProductCategoryService.downloadImportTemplate(response);
    }

    /**
     * 导入商品分类
     *
     * @author 百花缭乱
     * @date  2026/06/13 22:35
     */
    @Operation(summary = "导入商品分类")
    @CommonLog("导入商品分类")
    @SaCheckPermission("/shop/productcategory/importData")
    @PostMapping("/shop/productcategory/importData")
    public CommonResult<JSONObject> importData(@RequestPart("file") MultipartFile file) {
        return CommonResult.data(shopProductCategoryService.importData(file));
    }

    /**
     * 导出商品分类
     *
     * @author 百花缭乱
     * @date  2026/06/13 22:35
     */
    @Operation(summary = "导出商品分类")
    @SaCheckPermission("/shop/productcategory/exportData")
    @PostMapping(value = "/shop/productcategory/exportData", produces = MediaType.APPLICATION_OCTET_STREAM_VALUE)
    public void exportData(@RequestBody List<ShopProductCategoryIdParam> shopProductCategoryIdParamList, HttpServletResponse response) throws IOException {
        shopProductCategoryService.exportData(shopProductCategoryIdParamList, response);
    }
}
