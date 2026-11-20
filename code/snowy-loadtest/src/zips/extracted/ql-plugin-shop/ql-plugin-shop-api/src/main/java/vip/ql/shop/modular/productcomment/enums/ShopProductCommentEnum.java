/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.shop.modular.productcomment.enums;

import lombok.Getter;

/**
 * 商品评论表枚举
 *
 * @author 百花缭乱
 **/
@Getter
public enum ShopProductCommentEnum {

    /** 测试 */
    TEST("TEST");

    private final String value;

    ShopProductCommentEnum(String value) {
        this.value = value;
    }
}
