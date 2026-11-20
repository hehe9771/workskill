/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.shop.modular.productsku.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;
import vip.ql.shop.modular.productsku.entity.ShopProductSku;

/**
 * 商品SKU表Mapper接口
 *
 * @author 百花缭乱
 **/
public interface ShopProductSkuMapper extends BaseMapper<ShopProductSku> {

    /**
     * 按 SKU 主键查所属商品（含已软删 SKU，用于详情接口回退到当前有效规格）
     */
    Long selectProductIdByIdIgnoreDelete(Long id);

    /**
     * 库存充足时原子扣减。
     */
    int deductStock(@Param("skuId") Long skuId, @Param("quantity") int quantity);

    /**
     * 原子累加 SKU 销量。
     */
    int increaseSales(@Param("skuId") Long skuId, @Param("quantity") int quantity);

    /**
     * 原子恢复库存。
     */
    int restoreStock(@Param("skuId") Long skuId, @Param("quantity") int quantity);

    /**
     * 扣减 SKU 总库存，并按购买场景扣减首购/标准/复购库存。scene 为空只扣总库存。
     */
    int deductSceneStock(@Param("skuId") Long skuId, @Param("quantity") int quantity, @Param("scene") String scene);

    /**
     * 恢复 SKU 总库存，并按购买场景恢复首购/标准/复购库存。scene 为空只恢复总库存。
     */
    int restoreSceneStock(@Param("skuId") Long skuId, @Param("quantity") int quantity, @Param("scene") String scene);
}
