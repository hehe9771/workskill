/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.shop.modular.product.enums;

import lombok.Getter;

/**
 * 商品维护枚举
 *
 * @author 百花缭乱
 **/
@Getter
public enum ShopProductEnum {

    /** 测试 */
    TEST("TEST");

    private final String value;

    ShopProductEnum(String value) {
        this.value = value;
    }
}
