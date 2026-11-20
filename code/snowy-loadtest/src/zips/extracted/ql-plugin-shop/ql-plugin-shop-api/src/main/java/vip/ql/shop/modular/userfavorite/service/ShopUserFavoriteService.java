/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.shop.modular.userfavorite.service;

import cn.hutool.json.JSONObject;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.web.multipart.MultipartFile;
import vip.ql.shop.modular.userfavorite.entity.ShopUserFavorite;
import vip.ql.shop.modular.userfavorite.param.ShopUserFavoriteAddParam;
import vip.ql.shop.modular.userfavorite.param.ShopUserFavoriteEditParam;
import vip.ql.shop.modular.userfavorite.param.ShopUserFavoriteIdParam;
import vip.ql.shop.modular.userfavorite.param.ShopUserFavoritePageParam;
import java.io.Serializable;
import java.io.IOException;
import java.util.List;

/**
 * 用户收藏Service接口
 *
 * @author 百花缭乱
 **/
public interface ShopUserFavoriteService extends IService<ShopUserFavorite> {

    /**
     * 获取用户收藏分页
     *
     * @author 百花缭乱
     * @date  2026/06/15 21:58
     */
    Page<ShopUserFavorite> page(ShopUserFavoritePageParam shopUserFavoritePageParam);

    /**
     * 添加用户收藏
     *
     * @author 百花缭乱
     * @date  2026/06/15 21:58
     */
    void add(ShopUserFavoriteAddParam shopUserFavoriteAddParam);

    /**
     * 编辑用户收藏
     *
     * @author 百花缭乱
     * @date  2026/06/15 21:58
     */
    void edit(ShopUserFavoriteEditParam shopUserFavoriteEditParam);

    /**
     * 删除用户收藏
     *
     * @author 百花缭乱
     * @date  2026/06/15 21:58
     */
    void delete(List<ShopUserFavoriteIdParam> shopUserFavoriteIdParamList);

    /**
     * 获取用户收藏详情
     *
     * @author 百花缭乱
     * @date  2026/06/15 21:58
     */
    ShopUserFavorite detail(ShopUserFavoriteIdParam shopUserFavoriteIdParam);

    /**
     * 获取用户收藏详情
     *
     * @author 百花缭乱
     * @date  2026/06/15 21:58
     **/
    ShopUserFavorite queryEntity(Serializable id);

    /**
     * 下载用户收藏导入模板
     *
     * @author 百花缭乱
     * @date  2026/06/15 21:58
     */
    void downloadImportTemplate(HttpServletResponse response) throws IOException;

    /**
     * 导入用户收藏
     *
     * @author 百花缭乱
     * @date  2026/06/15 21:58
     **/
    JSONObject importData(MultipartFile file);

    /**
     * 导出用户收藏
     *
     * @author 百花缭乱
     * @date  2026/06/15 21:58
     */
    void exportData(List<ShopUserFavoriteIdParam> shopUserFavoriteIdParamList, HttpServletResponse response) throws IOException;
}
