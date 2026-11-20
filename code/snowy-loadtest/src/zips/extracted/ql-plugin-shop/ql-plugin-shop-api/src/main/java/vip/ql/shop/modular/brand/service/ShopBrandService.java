/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.shop.modular.brand.service;

import cn.hutool.json.JSONObject;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.web.multipart.MultipartFile;
import vip.ql.shop.modular.brand.entity.ShopBrand;
import vip.ql.shop.modular.brand.param.ShopBrandAddParam;
import vip.ql.shop.modular.brand.param.ShopBrandEditParam;
import vip.ql.shop.modular.brand.param.ShopBrandIdParam;
import vip.ql.shop.modular.brand.param.ShopBrandPageParam;
import java.io.Serializable;
import java.io.IOException;
import java.util.List;

/**
 * 品牌维护Service接口
 *
 * @author 百花缭乱
 **/
public interface ShopBrandService extends IService<ShopBrand> {

    /**
     * 获取品牌维护分页
     *
     * @author 百花缭乱
     * @date  2026/06/13 23:52
     */
    Page<ShopBrand> page(ShopBrandPageParam shopBrandPageParam);

    /**
     * 添加品牌维护
     *
     * @author 百花缭乱
     * @date  2026/06/13 23:52
     */
    void add(ShopBrandAddParam shopBrandAddParam);

    /**
     * 编辑品牌维护
     *
     * @author 百花缭乱
     * @date  2026/06/13 23:52
     */
    void edit(ShopBrandEditParam shopBrandEditParam);

    /**
     * 删除品牌维护
     *
     * @author 百花缭乱
     * @date  2026/06/13 23:52
     */
    void delete(List<ShopBrandIdParam> shopBrandIdParamList);

    /**
     * 获取品牌维护详情
     *
     * @author 百花缭乱
     * @date  2026/06/13 23:52
     */
    ShopBrand detail(ShopBrandIdParam shopBrandIdParam);

    /**
     * 获取品牌维护详情
     *
     * @author 百花缭乱
     * @date  2026/06/13 23:52
     **/
    ShopBrand queryEntity(Serializable id);

    /**
     * 下载品牌维护导入模板
     *
     * @author 百花缭乱
     * @date  2026/06/13 23:52
     */
    void downloadImportTemplate(HttpServletResponse response) throws IOException;

    /**
     * 导入品牌维护
     *
     * @author 百花缭乱
     * @date  2026/06/13 23:52
     **/
    JSONObject importData(MultipartFile file);

    /**
     * 导出品牌维护
     *
     * @author 百花缭乱
     * @date  2026/06/13 23:52
     */
    void exportData(List<ShopBrandIdParam> shopBrandIdParamList, HttpServletResponse response) throws IOException;
}
