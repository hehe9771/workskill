/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.shop.modular.productcomment.service;

import cn.hutool.json.JSONObject;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.web.multipart.MultipartFile;
import vip.ql.shop.modular.productcomment.entity.ShopProductComment;
import vip.ql.shop.modular.productcomment.param.ShopProductCommentAddParam;
import vip.ql.shop.modular.productcomment.param.ShopProductCommentEditParam;
import vip.ql.shop.modular.productcomment.param.ShopProductCommentIdParam;
import vip.ql.shop.modular.productcomment.param.ShopProductCommentPageParam;
import java.io.Serializable;
import java.io.IOException;
import java.util.List;

/**
 * 商品评论表Service接口
 *
 * @author 百花缭乱
 **/
public interface ShopProductCommentService extends IService<ShopProductComment> {

    /**
     * 获取商品评论表分页
     *
     * @author 百花缭乱
     * @date  2026/06/15 22:01
     */
    Page<ShopProductComment> page(ShopProductCommentPageParam shopProductCommentPageParam);

    /**
     * 添加商品评论表
     *
     * @author 百花缭乱
     * @date  2026/06/15 22:01
     */
    void add(ShopProductCommentAddParam shopProductCommentAddParam);

    /**
     * 编辑商品评论表
     *
     * @author 百花缭乱
     * @date  2026/06/15 22:01
     */
    void edit(ShopProductCommentEditParam shopProductCommentEditParam);

    /**
     * 删除商品评论表
     *
     * @author 百花缭乱
     * @date  2026/06/15 22:01
     */
    void delete(List<ShopProductCommentIdParam> shopProductCommentIdParamList);

    /**
     * 获取商品评论表详情
     *
     * @author 百花缭乱
     * @date  2026/06/15 22:01
     */
    ShopProductComment detail(ShopProductCommentIdParam shopProductCommentIdParam);

    /**
     * 获取商品评论表详情
     *
     * @author 百花缭乱
     * @date  2026/06/15 22:01
     **/
    ShopProductComment queryEntity(Serializable id);

    /**
     * 下载商品评论表导入模板
     *
     * @author 百花缭乱
     * @date  2026/06/15 22:01
     */
    void downloadImportTemplate(HttpServletResponse response) throws IOException;

    /**
     * 导入商品评论表
     *
     * @author 百花缭乱
     * @date  2026/06/15 22:01
     **/
    JSONObject importData(MultipartFile file);

    /**
     * 导出商品评论表
     *
     * @author 百花缭乱
     * @date  2026/06/15 22:01
     */
    void exportData(List<ShopProductCommentIdParam> shopProductCommentIdParamList, HttpServletResponse response) throws IOException;
}
