/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.shop.modular.diy.enums;

import lombok.Getter;

/**
 * 装修商品列表取数方式
 */
@Getter
public enum ShopDiyGoodsPickTypeEnum {

    /** 指定商品ID */
    BY_IDS(1),

    /** 指定品牌 */
    BY_BRAND(2),

    /** 指定分类 */
    BY_CATEGORY(3),

    /** 全部上架商品 */
    BY_ALL(4),

    /** 热门推荐 */
    BY_HOT(5);

    private final int value;

    ShopDiyGoodsPickTypeEnum(int value) {
        this.value = value;
    }

    public static ShopDiyGoodsPickTypeEnum of(Integer value) {
        if (value == null) {
            return BY_ALL;
        }
        for (ShopDiyGoodsPickTypeEnum item : values()) {
            if (item.value == value) {
                return item;
            }
        }
        return BY_ALL;
    }
}
