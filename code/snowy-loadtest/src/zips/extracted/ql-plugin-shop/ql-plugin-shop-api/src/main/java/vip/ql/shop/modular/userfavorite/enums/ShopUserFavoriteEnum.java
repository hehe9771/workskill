/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.shop.modular.userfavorite.enums;

import lombok.Getter;

/**
 * 用户收藏枚举
 *
 * @author 百花缭乱
 **/
@Getter
public enum ShopUserFavoriteEnum {

    /** 测试 */
    TEST("TEST");

    private final String value;

    ShopUserFavoriteEnum(String value) {
        this.value = value;
    }
}
