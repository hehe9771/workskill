/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.shop.modular.product.service;

import cn.hutool.json.JSONObject;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.web.multipart.MultipartFile;
import vip.ql.shop.modular.product.entity.ShopProduct;
import vip.ql.shop.modular.product.param.ShopProductAddParam;
import vip.ql.shop.modular.product.param.ShopProductEditParam;
import vip.ql.shop.modular.product.param.ShopProductIdParam;
import vip.ql.shop.modular.product.param.ShopProductBatchAuditRejectParam;
import vip.ql.shop.modular.product.param.ShopProductBatchIdsParam;
import vip.ql.shop.modular.product.param.ShopProductBatchMetaParam;
import vip.ql.shop.modular.product.param.ShopProductBatchStatusParam;
import vip.ql.shop.modular.product.param.ShopProductPageParam;
import vip.ql.shop.modular.product.param.ShopProductSupplierAuditParam;
import vip.ql.shop.modular.product.entity.ShopProductAuditLog;
import vip.ql.shop.modular.product.result.ShopProductStatisticsResult;
import vip.ql.shop.modular.product.result.ShopProductTabSummaryResult;
import java.io.Serializable;
import java.io.IOException;
import java.util.List;

/**
 * 商品维护Service接口
 *
 * @author 百花缭乱
 **/
public interface ShopProductService extends IService<ShopProduct> {

    /**
     * 获取商品维护分页
     *
     * @author 百花缭乱
     * @date  2026/06/13 23:57
     */
    Page<ShopProduct> page(ShopProductPageParam shopProductPageParam);

    /**
     * 商品维护统计概览
     */
    ShopProductStatisticsResult statistics();

    /**
     * 商品 Tab 数量统计
     */
    ShopProductTabSummaryResult tabSummary();

    /**
     * 从回收站恢复商品
     */
    void restore(List<ShopProductIdParam> shopProductIdParamList);

    /**
     * 添加商品维护
     *
     * @author 百花缭乱
     * @date  2026/06/13 23:57
     */
    ShopProduct add(ShopProductAddParam shopProductAddParam);

    /**
     * 编辑商品维护
     *
     * @author 百花缭乱
     * @date  2026/06/13 23:57
     */
    void edit(ShopProductEditParam shopProductEditParam);

    /**
     * 更新商品上架状态
     */
    void updateStatus(Long id, String status);

    /**
     * 平台审核通过供应商商品（配置分佣规则，可选上架）
     */
    void supplierAuditPass(ShopProductSupplierAuditParam param);

    /**
     * 平台审核驳回供应商商品
     */
    void supplierAuditReject(Long id, String rejectReason);

    /**
     * 供应商门户新增商品（不含分配规则）
     */
    ShopProduct supplierPortalAdd(ShopProductAddParam shopProductAddParam, Long supplierId);

    /**
     * 供应商门户编辑商品（不含分配规则）
     */
    void supplierPortalEdit(ShopProductEditParam shopProductEditParam, Long supplierId);

    /**
     * 删除商品维护
     *
     * @author 百花缭乱
     * @date  2026/06/13 23:57
     */
    void delete(List<ShopProductIdParam> shopProductIdParamList);

    /**
     * 获取商品维护详情
     *
     * @author 百花缭乱
     * @date  2026/06/13 23:57
     */
    ShopProduct detail(ShopProductIdParam shopProductIdParam);

    /**
     * 获取商品维护详情
     *
     * @author 百花缭乱
     * @date  2026/06/13 23:57
     **/
    ShopProduct queryEntity(Serializable id);

    /**
     * 下载商品维护导入模板
     *
     * @author 百花缭乱
     * @date  2026/06/13 23:57
     */
    void downloadImportTemplate(HttpServletResponse response) throws IOException;

    /**
     * 导入商品维护
     *
     * @author 百花缭乱
     * @date  2026/06/13 23:57
     **/
    JSONObject importData(MultipartFile file);

    /**
     * 导出商品维护
     *
     * @author 百花缭乱
     * @date  2026/06/13 23:57
     */
    void exportData(List<ShopProductIdParam> shopProductIdParamList, HttpServletResponse response) throws IOException;

    /**
     * 按当前筛选条件导出
     */
    void exportByFilter(ShopProductPageParam shopProductPageParam, HttpServletResponse response) throws IOException;

    /**
     * 批量更新上架状态
     */
    String batchUpdateStatus(ShopProductBatchStatusParam param);

    /**
     * 批量更新分类/热门/新品
     */
    String batchUpdateMeta(ShopProductBatchMetaParam param);

    /**
     * 批量驳回供应商商品审核
     */
    String batchSupplierAuditReject(ShopProductBatchAuditRejectParam param);

    /**
     * 复制商品
     */
    Long copyProduct(ShopProductIdParam shopProductIdParam);

    /**
     * 商品操作/审核日志
     */
    List<ShopProductAuditLog> auditLogList(ShopProductIdParam shopProductIdParam);

    /**
     * C端商品分页（仅上架商品）
     */
    Page<ShopProduct> clientPage(ShopProductPageParam shopProductPageParam);

    /**
     * C端商品详情（仅上架商品）
     */
    ShopProduct clientDetail(ShopProductIdParam shopProductIdParam);

    /**
     * C端热门体验专区分页（上架且热门）
     */
    Page<ShopProduct> clientHotExperience(ShopProductPageParam shopProductPageParam);

    /**
     * C 端可见性过滤（标签受众），不改变列表顺序；无额外分页补拉。
     */
    List<ShopProduct> filterClientVisibleProducts(List<ShopProduct> products);
}
