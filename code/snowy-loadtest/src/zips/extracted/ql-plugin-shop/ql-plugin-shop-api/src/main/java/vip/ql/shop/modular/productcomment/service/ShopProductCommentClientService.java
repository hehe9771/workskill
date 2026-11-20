/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.shop.modular.productcomment.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.springframework.web.multipart.MultipartFile;
import vip.ql.shop.modular.productcomment.param.ShopProductCommentClientAddParam;
import vip.ql.shop.modular.productcomment.param.ShopProductCommentClientPageParam;
import vip.ql.shop.modular.productcomment.result.ShopProductCommentClientResult;

/**
 * 商城商品评价C端服务
 *
 * @author lyq
 */
public interface ShopProductCommentClientService {

    Page<ShopProductCommentClientResult> page(ShopProductCommentClientPageParam param);

    String uploadImage(MultipartFile file);

    void add(Long userId, ShopProductCommentClientAddParam param);
}
