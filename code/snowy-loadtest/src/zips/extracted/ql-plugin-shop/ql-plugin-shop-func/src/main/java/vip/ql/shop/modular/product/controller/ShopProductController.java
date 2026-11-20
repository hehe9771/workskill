/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.shop.modular.product.controller;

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
import vip.ql.common.annotation.CommonNoRepeat;
import vip.ql.common.annotation.CommonLog;
import vip.ql.common.pojo.CommonResult;
import vip.ql.biz.modular.investment.entity.BizAllocationRule;
import vip.ql.biz.modular.investment.mapper.BizAllocationRuleMapper;
import vip.ql.biz.modular.investment.support.AllocationRuleQuerySupport;
import vip.ql.shop.modular.product.entity.ShopProduct;
import vip.ql.shop.modular.product.entity.ShopProductAuditLog;
import vip.ql.shop.modular.product.param.ShopProductAddParam;
import vip.ql.shop.modular.product.param.ShopProductEditParam;
import vip.ql.shop.modular.product.param.ShopProductIdParam;
import vip.ql.shop.modular.product.param.ShopProductPageParam;
import vip.ql.shop.modular.product.param.ShopProductBatchAuditRejectParam;
import vip.ql.shop.modular.product.param.ShopProductBatchMetaParam;
import vip.ql.shop.modular.product.param.ShopProductBatchStatusParam;
import vip.ql.shop.modular.product.param.ShopProductSupplierAuditParam;
import vip.ql.shop.modular.product.result.ShopProductStatisticsResult;
import vip.ql.shop.modular.product.result.ShopProductTabSummaryResult;
import vip.ql.shop.modular.product.service.ShopProductService;
import vip.ql.shop.modular.product.util.ShopProductFormHelper;
import vip.ql.shop.modular.productsku.entity.ShopProductSku;
import vip.ql.shop.modular.productsku.service.ShopProductSkuService;
import vip.ql.shop.modular.productbundle.result.ShopBundleComponentOption;
import cn.hutool.core.util.StrUtil;

import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import java.io.IOException;
import java.util.List;
import java.util.ArrayList;

/**
 * 商品维护控制器
 *
 * @author 百花缭乱
 */
@Tag(name = "商品维护控制器")
@RestController
@Validated
public class ShopProductController {

    @Resource
    private ShopProductService shopProductService;

    @Resource
    private ShopProductSkuService shopProductSkuService;

    @Resource
    private BizAllocationRuleMapper bizAllocationRuleMapper;

    /**
     * 获取商品维护分页
     *
     * @author 百花缭乱
     * @date  2026/06/13 23:57
     */
    @Operation(summary = "获取商品维护分页")
    @SaCheckPermission("/shop/product/page")
    @GetMapping("/shop/product/page")
    public CommonResult<Page<ShopProduct>> page(ShopProductPageParam shopProductPageParam) {
        return CommonResult.data(shopProductService.page(shopProductPageParam));
    }

    /**
     * 商品维护统计概览
     */
    @Operation(summary = "商品维护统计概览")
    @SaCheckPermission("/shop/product/page")
    @GetMapping("/shop/product/statistics")
    public CommonResult<ShopProductStatisticsResult> statistics() {
        return CommonResult.data(shopProductService.statistics());
    }

    @Operation(summary = "商品 Tab 数量统计")
    @SaCheckPermission("/shop/product/page")
    @GetMapping("/shop/product/tabSummary")
    public CommonResult<ShopProductTabSummaryResult> tabSummary() {
        return CommonResult.data(shopProductService.tabSummary());
    }

    @Operation(summary = "从回收站恢复商品")
    @CommonLog("恢复商品")
    @SaCheckPermission("/shop/product/edit")
    @PostMapping("/shop/product/restore")
    public CommonResult<String> restore(@RequestBody @Valid @NotEmpty(message = "集合不能为空")
                                                    List<ShopProductIdParam> shopProductIdParamList) {
        shopProductService.restore(shopProductIdParamList);
        return CommonResult.ok();
    }

    /**
     * 添加商品维护
     *
     * @author 百花缭乱
     * @date  2026/06/13 23:57
     */
    @Operation(summary = "添加商品维护")
    @CommonLog("添加商品维护")
    @SaCheckPermission("/shop/product/add")
    @PostMapping("/shop/product/add")
    public CommonResult<Long> add(@RequestBody @Valid ShopProductAddParam shopProductAddParam) {
        ShopProduct shopProduct = shopProductService.add(shopProductAddParam);
        return CommonResult.data(shopProduct.getId());
    }

    /**
     * 编辑商品维护
     *
     * @author 百花缭乱
     * @date  2026/06/13 23:57
     */
    @Operation(summary = "编辑商品维护")
    @CommonLog("编辑商品维护")
    @SaCheckPermission("/shop/product/edit")
    @PostMapping("/shop/product/edit")
    public CommonResult<String> edit(@RequestBody @Valid ShopProductEditParam shopProductEditParam) {
        shopProductService.edit(shopProductEditParam);
        return CommonResult.ok();
    }

    /**
     * 更新商品上架状态
     *
     * @author 百花缭乱
     * @date  2026/06/14 01:55
     */
    @Operation(summary = "更新商品上架状态")
    @CommonLog("更新商品上架状态")
    @SaCheckPermission("/shop/product/edit")
    @PostMapping("/shop/product/updateStatus")
    public CommonResult<String> updateStatus(@RequestBody JSONObject param) {
        Long id = param.getLong("id");
        String status = param.getStr("status");
        shopProductService.updateStatus(id, status);
        return CommonResult.ok();
    }

    @Operation(summary = "供应商商品审核通过")
    @CommonLog("供应商商品审核通过")
    @CommonNoRepeat(interval = 3000)
    @SaCheckPermission("/shop/product/supplierAuditPass")
    @PostMapping("/shop/product/supplierAuditPass")
    public CommonResult<String> supplierAuditPass(@RequestBody @Valid ShopProductSupplierAuditParam param) {
        shopProductService.supplierAuditPass(param);
        return CommonResult.ok();
    }

    @Operation(summary = "供应商商品审核驳回")
    @CommonLog("供应商商品审核驳回")
    @CommonNoRepeat(interval = 3000)
    @SaCheckPermission("/shop/product/supplierAuditReject")
    @PostMapping("/shop/product/supplierAuditReject")
    public CommonResult<String> supplierAuditReject(@RequestBody @Valid ShopProductSupplierAuditParam param) {
        shopProductService.supplierAuditReject(param.getId(), param.getRejectReason());
        return CommonResult.ok();
    }

    /**
     * 删除商品维护
     *
     * @author 百花缭乱
     * @date  2026/06/13 23:57
     */
    @Operation(summary = "删除商品维护")
    @CommonLog("删除商品维护")
    @SaCheckPermission("/shop/product/delete")
    @PostMapping("/shop/product/delete")
    public CommonResult<String> delete(@RequestBody @Valid @NotEmpty(message = "集合不能为空")
                                                   List<ShopProductIdParam> shopProductIdParamList) {
        shopProductService.delete(shopProductIdParamList);
        return CommonResult.ok();
    }

    /**
     * 获取商品维护详情
     *
     * @author 百花缭乱
     * @date  2026/06/13 23:57
     */
    @Operation(summary = "获取商品维护详情")
    @SaCheckPermission("/shop/product/detail")
    @GetMapping("/shop/product/detail")
    public CommonResult<ShopProduct> detail(@Valid ShopProductIdParam shopProductIdParam) {
        return CommonResult.data(shopProductService.detail(shopProductIdParam));
    }

    @Operation(summary = "获取可作为套餐组成的SKU")
    @SaCheckPermission("/shop/product/detail")
    @GetMapping("/shop/product/bundle/componentOptions")
    public CommonResult<List<ShopBundleComponentOption>> bundleComponentOptions(
            @RequestParam(required = false) String keyword) {
        List<ShopProductSku> skus = shopProductSkuService.lambdaQuery()
                .eq(ShopProductSku::getBundleComponentEnabled, "Y")
                .in(ShopProductSku::getStatus, "ENABLE", "ON")
                .orderByAsc(ShopProductSku::getSortCode)
                .list();
        List<ShopBundleComponentOption> result = new ArrayList<>();
        for (ShopProductSku sku : skus) {
            ShopProduct product = shopProductService.getById(sku.getProductId());
            if (product == null || !ShopProductFormHelper.canBeBundleComponent(product.getProductForm())) {
                continue;
            }
            if (StrUtil.isNotBlank(keyword)
                    && !StrUtil.containsIgnoreCase(product.getProductName(), keyword)
                    && !StrUtil.containsIgnoreCase(sku.getSkuCode(), keyword)
                    && !StrUtil.containsIgnoreCase(sku.getSpecDesc(), keyword)) {
                continue;
            }
            ShopBundleComponentOption option = new ShopBundleComponentOption();
            option.setProductId(product.getId());
            option.setProductName(product.getProductName());
            option.setProductType(product.getProductType());
            option.setSkuId(sku.getId());
            option.setSkuCode(sku.getSkuCode());
            option.setSpecDesc(sku.getSpecDesc());
            option.setSaleUnit(sku.getSaleUnit());
            option.setBaseBarrelQty(sku.getBaseBarrelQty());
            option.setStock(sku.getStock());
            option.setMainImage(sku.getMainImage());
            result.add(option);
        }
        return CommonResult.data(result);
    }

    /**
     * 招商中心商城场景分配规则下拉
     */
    @Operation(summary = "获取商城分配规则选项")
    @SaCheckPermission("/shop/product/detail")
    @GetMapping("/shop/product/allocationRuleOptions")
    public CommonResult<List<BizAllocationRule>> allocationRuleOptions(@RequestParam(value = "includeDeleted", required = false) Boolean includeDeleted) {
        return CommonResult.data(new AllocationRuleQuerySupport(bizAllocationRuleMapper)
                .listMallOptions(Boolean.TRUE.equals(includeDeleted)));
    }

    /**
     * 下载商品维护导入模板
     *
     * @author 百花缭乱
     * @date  2026/06/13 23:57
     */
    @Operation(summary = "下载商品维护导入模板")
    @GetMapping(value = "/shop/product/downloadImportTemplate", produces = MediaType.APPLICATION_OCTET_STREAM_VALUE)
    public void downloadImportTemplate(HttpServletResponse response) throws IOException {
        shopProductService.downloadImportTemplate(response);
    }

    /**
     * 导入商品维护
     *
     * @author 百花缭乱
     * @date  2026/06/13 23:57
     */
    @Operation(summary = "导入商品维护")
    @CommonLog("导入商品维护")
    @SaCheckPermission("/shop/product/importData")
    @PostMapping("/shop/product/importData")
    public CommonResult<JSONObject> importData(@RequestPart("file") MultipartFile file) {
        return CommonResult.data(shopProductService.importData(file));
    }

    /**
     * 导出商品维护
     *
     * @author 百花缭乱
     * @date  2026/06/13 23:57
     */
    @Operation(summary = "导出商品维护")
    @SaCheckPermission("/shop/product/exportData")
    @PostMapping(value = "/shop/product/exportData", produces = MediaType.APPLICATION_OCTET_STREAM_VALUE)
    public void exportData(@RequestBody List<ShopProductIdParam> shopProductIdParamList, HttpServletResponse response) throws IOException {
        shopProductService.exportData(shopProductIdParamList, response);
    }

    @Operation(summary = "按筛选条件导出商品")
    @SaCheckPermission("/shop/product/exportData")
    @PostMapping(value = "/shop/product/exportByFilter", produces = MediaType.APPLICATION_OCTET_STREAM_VALUE)
    public void exportByFilter(@RequestBody ShopProductPageParam shopProductPageParam, HttpServletResponse response) throws IOException {
        shopProductService.exportByFilter(shopProductPageParam, response);
    }

    @Operation(summary = "批量更新上架状态")
    @CommonLog("批量更新商品上架状态")
    @SaCheckPermission("/shop/product/edit")
    @PostMapping("/shop/product/batchUpdateStatus")
    public CommonResult<String> batchUpdateStatus(@RequestBody @Valid ShopProductBatchStatusParam param) {
        return CommonResult.data(shopProductService.batchUpdateStatus(param));
    }

    @Operation(summary = "批量更新分类/热门/新品")
    @CommonLog("批量更新商品属性")
    @SaCheckPermission("/shop/product/edit")
    @PostMapping("/shop/product/batchUpdateMeta")
    public CommonResult<String> batchUpdateMeta(@RequestBody @Valid ShopProductBatchMetaParam param) {
        return CommonResult.data(shopProductService.batchUpdateMeta(param));
    }

    @Operation(summary = "批量驳回供应商商品审核")
    @CommonLog("批量驳回商品审核")
    @CommonNoRepeat(interval = 3000)
    @SaCheckPermission("/shop/product/supplierAuditReject")
    @PostMapping("/shop/product/batchSupplierAuditReject")
    public CommonResult<String> batchSupplierAuditReject(@RequestBody @Valid ShopProductBatchAuditRejectParam param) {
        return CommonResult.data(shopProductService.batchSupplierAuditReject(param));
    }

    @Operation(summary = "复制商品")
    @CommonLog("复制商品")
    @SaCheckPermission("/shop/product/add")
    @PostMapping("/shop/product/copy")
    public CommonResult<Long> copy(@RequestBody @Valid ShopProductIdParam shopProductIdParam) {
        return CommonResult.data(shopProductService.copyProduct(shopProductIdParam));
    }

    @Operation(summary = "商品操作/审核日志")
    @SaCheckPermission("/shop/product/detail")
    @GetMapping("/shop/product/auditLogList")
    public CommonResult<List<ShopProductAuditLog>> auditLogList(@Valid ShopProductIdParam shopProductIdParam) {
        return CommonResult.data(shopProductService.auditLogList(shopProductIdParam));
    }
}
