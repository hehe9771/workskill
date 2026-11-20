/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.marketing.modular.points.product.enums;

import cn.hutool.core.util.StrUtil;
import lombok.Getter;
import vip.ql.common.exception.CommonException;

/**
 * 营销积分商品C端Range枚举
 */
@Getter
public enum MarketingPointsProductClientRangeEnum {

    R_0_99("0_99", 0, 99),
    R_100_500("100_500", 100, 500),
    R_501_1000("501_1000", 501, 1000);

    private final String code;
    private final int minPoints;
    private final int maxPoints;

    MarketingPointsProductClientRangeEnum(String code, int minPoints, int maxPoints) {
        this.code = code;
        this.minPoints = minPoints;
        this.maxPoints = maxPoints;
    }

    /**
     * @return null 表示全部；非法值抛业务异常
     */
    public static MarketingPointsProductClientRangeEnum resolve(String range) {
        if (StrUtil.isBlank(range)) {
            return null;
        }
        String code = range.trim();
        for (MarketingPointsProductClientRangeEnum item : values()) {
            if (item.code.equals(code)) {
                return item;
            }
        }
        throw new CommonException("积分档位无效，可选：0_99、100_500、501_1000");
    }
}
