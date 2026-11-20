/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.shop.modular.producttag.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Param;
import vip.ql.shop.modular.producttag.entity.ShopProductTagMember;

/**
 * 标签指定会员 Mapper
 **/
public interface ShopProductTagMemberMapper extends BaseMapper<ShopProductTagMember> {

    @Delete("DELETE FROM shop_product_tag_member WHERE tag_id = #{tagId}")
    int physicalDeleteByTagId(@Param("tagId") Long tagId);
}
