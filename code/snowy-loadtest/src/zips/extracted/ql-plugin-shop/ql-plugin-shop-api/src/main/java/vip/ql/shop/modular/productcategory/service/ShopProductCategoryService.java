/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.shop.modular.productcategory.service;

import cn.hutool.json.JSONObject;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.web.multipart.MultipartFile;
import vip.ql.shop.modular.productcategory.entity.ShopProductCategory;
import vip.ql.shop.modular.productcategory.param.ShopProductCategoryAddParam;
import vip.ql.shop.modular.productcategory.param.ShopProductCategoryEditParam;
import vip.ql.shop.modular.productcategory.param.ShopProductCategoryIdParam;
import vip.ql.shop.modular.productcategory.param.ShopProductCategoryPageParam;
import java.io.Serializable;
import java.io.IOException;
import java.util.List;

/**
 * 商品分类Service接口
 *
 * @author 百花缭乱
 **/
public interface ShopProductCategoryService extends IService<ShopProductCategory> {

    /**
     * 获取商品分类分页
     *
     * @author 百花缭乱
     * @date  2026/06/13 22:35
     */
    Page<ShopProductCategory> page(ShopProductCategoryPageParam shopProductCategoryPageParam);

    /**
     * 获取商品分类树
     *
     * @author 百花缭乱
     * @date  2026/06/13 22:35
     */
    List<JSONObject> tree(ShopProductCategoryPageParam shopProductCategoryPageParam);

    /**
     * 获取C端启用商品分类。
     */
    List<ShopProductCategory> clientList();

    /**
     * 根据id列表获取祖先路径节点（用于懒加载树回显）
     *
     * @author 百花缭乱
     * @date  2026/06/13 22:35
     */
    List<JSONObject> getAncestorNodes(List<Long> idList);

    /**
     * 添加商品分类
     *
     * @author 百花缭乱
     * @date  2026/06/13 22:35
     */
    void add(ShopProductCategoryAddParam shopProductCategoryAddParam);

    /**
     * 编辑商品分类
     *
     * @author 百花缭乱
     * @date  2026/06/13 22:35
     */
    void edit(ShopProductCategoryEditParam shopProductCategoryEditParam);

    /**
     * 删除商品分类
     *
     * @author 百花缭乱
     * @date  2026/06/13 22:35
     */
    void delete(List<ShopProductCategoryIdParam> shopProductCategoryIdParamList);

    /**
     * 获取商品分类详情
     *
     * @author 百花缭乱
     * @date  2026/06/13 22:35
     */
    ShopProductCategory detail(ShopProductCategoryIdParam shopProductCategoryIdParam);

    /**
     * 获取商品分类详情
     *
     * @author 百花缭乱
     * @date  2026/06/13 22:35
     **/
    ShopProductCategory queryEntity(Serializable id);

    /**
     * 下载商品分类导入模板
     *
     * @author 百花缭乱
     * @date  2026/06/13 22:35
     */
    void downloadImportTemplate(HttpServletResponse response) throws IOException;

    /**
     * 导入商品分类
     *
     * @author 百花缭乱
     * @date  2026/06/13 22:35
     **/
    JSONObject importData(MultipartFile file);

    /**
     * 导出商品分类
     *
     * @author 百花缭乱
     * @date  2026/06/13 22:35
     */
    void exportData(List<ShopProductCategoryIdParam> shopProductCategoryIdParamList, HttpServletResponse response) throws IOException;
}
