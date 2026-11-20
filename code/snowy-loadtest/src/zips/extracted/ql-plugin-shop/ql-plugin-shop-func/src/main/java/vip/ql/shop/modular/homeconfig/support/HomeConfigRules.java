/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.shop.modular.homeconfig.support;

import cn.hutool.core.util.StrUtil;
import vip.ql.common.exception.CommonException;

public final class HomeConfigRules {

    public static final String ENABLE = "ENABLE";
    public static final String DISABLE = "DISABLE";
    public static final String TYPE_PAGE = "PAGE";
    public static final String TYPE_MINIPROGRAM = "MINIPROGRAM";
    public static final String TYPE_H5 = "H5";

    private HomeConfigRules() {
    }

    public static void validateLink(String linkType, String pagePath, String miniAppId, String miniPath, String h5Url) {
        if (StrUtil.isBlank(linkType)) {
            return;
        }
        if (TYPE_PAGE.equals(linkType)) {
            if (StrUtil.isBlank(pagePath)) {
                throw new CommonException("本小程序路径不能为空");
            }
            return;
        }
        if (TYPE_MINIPROGRAM.equals(linkType)) {
            if (StrUtil.isBlank(miniAppId) || StrUtil.isBlank(miniPath)) {
                throw new CommonException("其他小程序AppID和路径不能为空");
            }
            return;
        }
        if (TYPE_H5.equals(linkType)) {
            if (StrUtil.isBlank(h5Url)) {
                throw new CommonException("H5地址不能为空");
            }
            return;
        }
        throw new CommonException("跳转类型不支持");
    }

    public static int weight(Integer weight) {
        return weight == null ? 0 : weight;
    }

    public static String status(String status) {
        if (StrUtil.isBlank(status)) {
            return ENABLE;
        }
        String value = status.trim();
        if (ENABLE.equals(value) || DISABLE.equals(value)) {
            return value;
        }
        throw new CommonException("状态不正确");
    }
}
