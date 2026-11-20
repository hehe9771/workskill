/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.shop.modular.brand.enums;

import lombok.Getter;

/**
 * 品牌维护枚举
 *
 * @author 百花缭乱
 **/
@Getter
public enum ShopBrandEnum {

    /** 测试 */
    TEST("TEST");

    private final String value;

    ShopBrandEnum(String value) {
        this.value = value;
    }
}
