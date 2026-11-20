/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.shop.modular.productsku.service;

import cn.hutool.json.JSONObject;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.web.multipart.MultipartFile;
import vip.ql.shop.modular.productsku.entity.ShopProductSku;
import vip.ql.shop.modular.productsku.param.ShopProductSkuAddParam;
import vip.ql.shop.modular.productsku.param.ShopProductSkuEditParam;
import vip.ql.shop.modular.productsku.param.ShopProductSkuIdParam;
import vip.ql.shop.modular.productsku.param.ShopProductSkuPageParam;
import java.io.Serializable;
import java.io.IOException;
import java.util.List;

/**
 * 商品SKU表Service接口
 *
 * @author 百花缭乱
 **/
public interface ShopProductSkuService extends IService<ShopProductSku> {

    /**
     * 获取商品SKU表分页
     *
     * @author 百花缭乱
     * @date  2026/06/14 00:26
     */
    Page<ShopProductSku> page(ShopProductSkuPageParam shopProductSkuPageParam);

    /**
     * 添加商品SKU表
     *
     * @author 百花缭乱
     * @date  2026/06/14 00:26
     */
    void add(ShopProductSkuAddParam shopProductSkuAddParam);

    /**
     * 编辑商品SKU表
     *
     * @author 百花缭乱
     * @date  2026/06/14 00:26
     */
    void edit(ShopProductSkuEditParam shopProductSkuEditParam);

    /**
     * 删除商品SKU表
     *
     * @author 百花缭乱
     * @date  2026/06/14 00:26
     */
    void delete(List<ShopProductSkuIdParam> shopProductSkuIdParamList);

    /**
     * 获取商品SKU表详情
     *
     * @author 百花缭乱
     * @date  2026/06/14 00:26
     */
    ShopProductSku detail(ShopProductSkuIdParam shopProductSkuIdParam);

    /**
     * 获取商品SKU表详情
     *
     * @author 百花缭乱
     * @date  2026/06/14 00:26
     **/
    ShopProductSku queryEntity(Serializable id);

    /**
     * 下载商品SKU表导入模板
     *
     * @author 百花缭乱
     * @date  2026/06/14 00:26
     */
    void downloadImportTemplate(HttpServletResponse response) throws IOException;

    /**
     * 导入商品SKU表
     *
     * @author 百花缭乱
     * @date  2026/06/14 00:26
     **/
    JSONObject importData(MultipartFile file);

    /**
     * 导出商品SKU表
     *
     * @author 百花缭乱
     * @date  2026/06/14 00:26
     */
    void exportData(List<ShopProductSkuIdParam> shopProductSkuIdParamList, HttpServletResponse response) throws IOException;
}
