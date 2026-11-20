/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.shop.modular.producttag.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Param;
import vip.ql.shop.modular.producttag.entity.ShopProductTagRel;

/**
 * 商品-标签关联 Mapper
 **/
public interface ShopProductTagRelMapper extends BaseMapper<ShopProductTagRel> {

    @Delete("DELETE FROM shop_product_tag_rel WHERE product_id = #{productId}")
    int physicalDeleteByProductId(@Param("productId") Long productId);

    @Delete("DELETE FROM shop_product_tag_rel WHERE tag_id = #{tagId}")
    int physicalDeleteByTagId(@Param("tagId") Long tagId);
}
