/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.shop.modular.producttag.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Param;
import vip.ql.shop.modular.producttag.entity.ShopProductTagIdentity;

/**
 * 标签可见身份 Mapper
 **/
public interface ShopProductTagIdentityMapper extends BaseMapper<ShopProductTagIdentity> {

    @Delete("DELETE FROM shop_product_tag_identity WHERE tag_id = #{tagId}")
    int physicalDeleteByTagId(@Param("tagId") Long tagId);
}
