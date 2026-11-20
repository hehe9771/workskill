package vip.ql.shop.modular.product.util;

import cn.hutool.core.util.StrUtil;

import java.math.BigDecimal;

/**
 * 标准桶的入库数量就是分佣用的折合桶数。标准件不把件数写进桶数。
 */
public final class SkuInventoryBarrelAlign {

    private SkuInventoryBarrelAlign() {}

    public static BigDecimal align(String inventoryUnit, Integer inventoryQty, BigDecimal baseBarrelQty) {
        if (!isPiece(inventoryUnit) && inventoryQty != null && inventoryQty >= 1) {
            return BigDecimal.valueOf(inventoryQty);
        }
        if (baseBarrelQty == null || baseBarrelQty.compareTo(BigDecimal.ZERO) <= 0) {
            return BigDecimal.ONE;
        }
        return baseBarrelQty;
    }

    private static boolean isPiece(String inventoryUnit) {
        return "PIECE".equalsIgnoreCase(StrUtil.trim(inventoryUnit));
    }
}
