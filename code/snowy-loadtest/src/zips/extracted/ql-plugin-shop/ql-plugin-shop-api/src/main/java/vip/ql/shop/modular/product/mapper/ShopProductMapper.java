/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.shop.modular.product.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Constants;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.apache.ibatis.annotations.Param;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import vip.ql.shop.modular.product.entity.ShopProduct;

import java.io.Serializable;

/**
 * 商品维护Mapper接口
 *
 * @author 百花缭乱
 **/
public interface ShopProductMapper extends BaseMapper<ShopProduct> {

    /**
     * 分页查询（含逻辑删除数据）
     */
    Page<ShopProduct> selectPageIncludeDeleted(IPage<ShopProduct> page, @Param(Constants.WRAPPER) Wrapper<ShopProduct> queryWrapper);

    /**
     * 计数（含逻辑删除数据）
     */
    Long countIncludeDeleted(@Param(Constants.WRAPPER) Wrapper<ShopProduct> queryWrapper);

    /**
     * 按主键查询（含逻辑删除数据）
     */
    ShopProduct selectByIdIncludeDeleted(@Param("id") Serializable id);

    /**
     * 从回收站恢复
     */
    int restoreProductById(@Param("id") Long id);

    int incrementFavoriteCount(@Param("productId") Long productId);

    int decrementFavoriteCount(@Param("productId") Long productId, @Param("quantity") int quantity);

    int refreshCommentStats(@Param("productId") Long productId);

    /**
     * 商品总库存充足时原子扣减。
     */
    int deductStock(@Param("productId") Long productId, @Param("quantity") int quantity);

    /**
     * 原子累加商品销量，销售总数同步累加。
     */
    int increaseSales(@Param("productId") Long productId, @Param("quantity") int quantity);

    /**
     * 原子恢复商品总库存。
     */
    int restoreStock(@Param("productId") Long productId, @Param("quantity") int quantity);
}
