/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.shop.modular.diy.enums;

import cn.hutool.core.util.StrUtil;
import lombok.Getter;
import vip.ql.common.exception.CommonException;

/**
 * 固定页装修模板编码
 */
@Getter
public enum ShopDiyFixedCodeEnum {

    MEMBER("member", "个人中心"),
    CATEGORY("category", "商品分类"),
    PRODUCT_DETAIL("product_detail", "商品详情");

    private final String code;
    private final String label;

    ShopDiyFixedCodeEnum(String code, String label) {
        this.code = code;
        this.label = label;
    }

    public static ShopDiyFixedCodeEnum require(String code) {
        if (code == null) {
            throw new CommonException("固定页模板编码无效");
        }
        for (ShopDiyFixedCodeEnum item : values()) {
            if (item.code.equals(code)) {
                return item;
            }
        }
        throw new CommonException("固定页模板编码无效：{}", code);
    }

    /**
     * C 端匿名接口：空编码默认个人中心；忽略大小写与连字符。
     */
    public static ShopDiyFixedCodeEnum resolveClientCode(String code) {
        if (StrUtil.isBlank(code)) {
            return MEMBER;
        }
        String normalized = code.trim().toLowerCase().replace('-', '_');
        for (ShopDiyFixedCodeEnum item : values()) {
            if (item.code.equals(normalized)) {
                return item;
            }
        }
        throw new CommonException("固定页模板编码无效：{}", code);
    }
}
