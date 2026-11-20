package vip.ql.common.util;

import vip.ql.common.exception.CommonException;

/** 上楼信息的校验及旧客户端编辑兼容。 */
public final class AddressAccessUtil {
    private AddressAccessUtil() {}

    public record Access(String accessType, Integer floorNo) {}

    public static Access resolve(String previousType, Integer previousFloor, String type, Integer floor) {
        if (type == null && floor == null) {
            return new Access(previousType, previousFloor);
        }
        if (!"ELEVATOR".equals(type) && !"STAIRS".equals(type)) {
            throw new CommonException("请选择电梯或楼梯");
        }
        if ("ELEVATOR".equals(type)) {
            return new Access(type, null);
        }
        if (floor == null || floor < 1 || floor > 999) {
            throw new CommonException("楼梯楼层请输入1到999的整数");
        }
        return new Access(type, floor);
    }

    public static String text(String type, Integer floor) {
        if ("ELEVATOR".equals(type)) return "电梯";
        if ("STAIRS".equals(type)) return floor == null ? "楼梯 · 楼层未填写" : "楼梯 · " + floor + "楼";
        return "上楼信息未填写";
    }
}
