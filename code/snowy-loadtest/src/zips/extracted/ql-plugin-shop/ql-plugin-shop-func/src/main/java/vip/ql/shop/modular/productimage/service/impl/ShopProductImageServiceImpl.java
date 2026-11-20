/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.shop.modular.productimage.service.impl;

import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vip.ql.shop.core.ShopSerialIdUtil;
import vip.ql.shop.modular.product.param.ShopProductImageParam;
import vip.ql.shop.modular.productimage.entity.ShopProductImage;
import vip.ql.shop.modular.productimage.mapper.ShopProductImageMapper;
import vip.ql.shop.modular.productimage.service.ShopProductImageService;

import java.util.List;

/**
 * 商城商品图片服务实现
 *
 * @author lyq
 */
@Service
public class ShopProductImageServiceImpl extends ServiceImpl<ShopProductImageMapper, ShopProductImage>
        implements ShopProductImageService {

    private static final String IMAGE_TYPE_MAIN = "MAIN";

    /** 多图整表替换；空 URL 跳过，类型缺省 MAIN。 */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public void replaceByProductId(Long productId, List<ShopProductImageParam> imageList) {
        removeByProductId(productId);
        if (ObjectUtil.isEmpty(imageList)) {
            return;
        }
        int sort = 0;
        for (ShopProductImageParam param : imageList) {
            if (StrUtil.isBlank(param.getImageUrl())) {
                continue;
            }
            ShopProductImage image = new ShopProductImage();
            image.setId(ShopSerialIdUtil.nextSerialId(this));
            image.setProductId(productId);
            image.setImageUrl(param.getImageUrl());
            image.setImageType(ObjectUtil.defaultIfBlank(param.getImageType(), IMAGE_TYPE_MAIN));
            image.setSortCode(param.getSortCode() != null ? param.getSortCode() : sort++);
            this.save(image);
        }
    }

    @Override
    public List<ShopProductImage> listByProductId(Long productId) {
        return this.list(new LambdaQueryWrapper<ShopProductImage>()
                .eq(ShopProductImage::getProductId, productId)
                .orderByAsc(ShopProductImage::getSortCode)
                .orderByAsc(ShopProductImage::getId));
    }

    @Override
    public void removeByProductId(Long productId) {
        this.remove(new LambdaQueryWrapper<ShopProductImage>().eq(ShopProductImage::getProductId, productId));
    }

    /** 取首张主图 URL，用于同步 shop_product.main_image */
    @Override
    public String resolveMainImage(List<ShopProductImageParam> imageList) {
        if (ObjectUtil.isEmpty(imageList)) {
            return null;
        }
        for (ShopProductImageParam param : imageList) {
            if (StrUtil.isNotBlank(param.getImageUrl())
                    && (StrUtil.isBlank(param.getImageType()) || IMAGE_TYPE_MAIN.equals(param.getImageType()))) {
                return param.getImageUrl();
            }
        }
        return imageList.stream()
                .map(ShopProductImageParam::getImageUrl)
                .filter(StrUtil::isNotBlank)
                .findFirst()
                .orElse(null);
    }
}
