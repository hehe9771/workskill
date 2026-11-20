/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.shop.modular.productcategory.enums;

import lombok.Getter;

/**
 * 商品分类枚举
 *
 * @author 百花缭乱
 **/
@Getter
public enum ShopProductCategoryEnum {

    /** 测试 */
    TEST("TEST");

    private final String value;

    ShopProductCategoryEnum(String value) {
        this.value = value;
    }
}
