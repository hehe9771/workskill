/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.shop.modular.horn.enums;

import lombok.Getter;

/**
 * 云喇叭绑定对象。编码与 2.0 HornType 一致。
 */
@Getter
public enum ShopHornModelEnum {

    SUPPLIER("supplier_horn", "商家"),
    STATION("station_horn", "配送站"),
    EMPLOYEE("employee_horn", "配送员"),
    WATER("water_horn", "水厂"),
    WAREHOUSE("warehouse_horn", "仓储中心"),
    PLAT("plat_horn", "平台");

    private final String code;
    private final String label;

    ShopHornModelEnum(String code, String label) {
        this.code = code;
        this.label = label;
    }

    public static ShopHornModelEnum of(String code) {
        if (code == null) {
            return null;
        }
        for (ShopHornModelEnum item : values()) {
            if (item.code.equals(code)) {
                return item;
            }
        }
        return null;
    }
}
