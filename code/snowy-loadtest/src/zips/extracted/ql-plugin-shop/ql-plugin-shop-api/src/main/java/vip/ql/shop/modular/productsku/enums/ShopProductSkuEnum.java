/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.shop.modular.productsku.enums;

import lombok.Getter;

/**
 * 商品SKU表枚举
 *
 * @author 百花缭乱
 **/
@Getter
public enum ShopProductSkuEnum {

    /** 测试 */
    TEST("TEST");

    private final String value;

    ShopProductSkuEnum(String value) {
        this.value = value;
    }
}
