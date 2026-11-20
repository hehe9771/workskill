package vip.ql.shop.modular.product.support;

import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONArray;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import vip.ql.shop.modular.product.entity.ShopProduct;
import vip.ql.shop.modular.productsku.entity.ShopProductSku;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 供应商改价改库存先记在待审快照里。平台在售的价格和库存保持原值，审核通过再写回。
 */
public final class SupplierProductPriceHold {

    private SupplierProductPriceHold() {
    }

    /** 已上架、已下架，或已经有一份待审快照时，不能把新价格直接写到平台。 */
    public static boolean shouldHold(String status, String existingPending) {
        return "ON".equals(status) || "OFF".equals(status) || StrUtil.isNotBlank(existingPending);
    }

    public static String capture(List<ShopProductSku> skus, ShopProduct product) {
        JSONObject root = new JSONObject();
        root.set("product", productJson(product));
        JSONArray rows = new JSONArray();
        if (skus != null) {
            for (ShopProductSku sku : skus) {
                if (sku == null || sku.getId() == null) {
                    continue;
                }
                rows.add(skuJson(sku));
            }
        }
        root.set("skus", rows);
        return root.toString();
    }

    /** 按快照回写价格和库存。快照里没有的新规格先记 0，避免未审核就增加可售库存。 */
    public static void restore(List<ShopProductSku> skus, ShopProduct product, String snapshot) {
        if (StrUtil.isBlank(snapshot) || !JSONUtil.isTypeJSONObject(snapshot)) {
            return;
        }
        JSONObject root = JSONUtil.parseObj(snapshot);
        applyProduct(product, root.getJSONObject("product"));
        Map<Long, JSONObject> byId = new HashMap<>();
        JSONArray rows = root.getJSONArray("skus");
        if (rows != null) {
            for (Object item : rows) {
                if (!(item instanceof JSONObject row) || row.getLong("id") == null) {
                    continue;
                }
                byId.put(row.getLong("id"), row);
            }
        }
        if (skus == null) {
            return;
        }
        for (ShopProductSku sku : skus) {
            if (sku == null) {
                continue;
            }
            JSONObject row = sku.getId() == null ? null : byId.get(sku.getId());
            if (row == null) {
                sku.setFirstPrice(null);
                sku.setRepurchasePrice(null);
                sku.setStandardPrice(null);
                sku.setCostPrice(null);
                sku.setStock(0);
                sku.setFirstStock(0);
                sku.setRepurchaseStock(0);
                sku.setStandardStock(0);
                continue;
            }
            applySku(sku, row);
        }
    }

    /** 供应商编辑页看到自己提交的价格，不改库里的在售价。 */
    public static void overlayForSupplier(ShopProduct product) {
        if (product == null || StrUtil.isBlank(product.getPendingPriceStock())) {
            return;
        }
        restore(product.getSkuList(), product, product.getPendingPriceStock());
    }

    /** 审核列表展示待审价格。在售列表仍用库里的原价。 */
    public static void overlayForAuditList(ShopProduct product) {
        if (product == null || !"AUDIT_PENDING".equals(product.getStatus())) {
            return;
        }
        restore(null, product, product.getPendingPriceStock());
    }

    private static JSONObject productJson(ShopProduct product) {
        JSONObject json = new JSONObject();
        if (product == null) {
            return json;
        }
        json.set("firstPrice", money(product.getFirstPrice()));
        json.set("repurchasePrice", money(product.getRepurchasePrice()));
        json.set("standardPrice", money(product.getStandardPrice()));
        json.set("costPrice", money(product.getCostPrice()));
        json.set("stock", product.getStock());
        return json;
    }

    private static JSONObject skuJson(ShopProductSku sku) {
        JSONObject json = new JSONObject();
        json.set("id", sku.getId());
        json.set("firstPrice", money(sku.getFirstPrice()));
        json.set("repurchasePrice", money(sku.getRepurchasePrice()));
        json.set("standardPrice", money(sku.getStandardPrice()));
        json.set("costPrice", money(sku.getCostPrice()));
        json.set("stock", sku.getStock());
        json.set("firstStock", sku.getFirstStock());
        json.set("repurchaseStock", sku.getRepurchaseStock());
        json.set("standardStock", sku.getStandardStock());
        return json;
    }

    private static void applyProduct(ShopProduct product, JSONObject json) {
        if (product == null || json == null) {
            return;
        }
        product.setFirstPrice(moneyOf(json, "firstPrice"));
        product.setRepurchasePrice(moneyOf(json, "repurchasePrice"));
        product.setStandardPrice(moneyOf(json, "standardPrice"));
        product.setCostPrice(moneyOf(json, "costPrice"));
        product.setStock(json.getInt("stock"));
    }

    private static void applySku(ShopProductSku sku, JSONObject json) {
        sku.setFirstPrice(moneyOf(json, "firstPrice"));
        sku.setRepurchasePrice(moneyOf(json, "repurchasePrice"));
        sku.setStandardPrice(moneyOf(json, "standardPrice"));
        sku.setCostPrice(moneyOf(json, "costPrice"));
        sku.setStock(json.getInt("stock"));
        sku.setFirstStock(json.getInt("firstStock"));
        sku.setRepurchaseStock(json.getInt("repurchaseStock"));
        sku.setStandardStock(json.getInt("standardStock"));
    }

    private static String money(BigDecimal value) {
        return value == null ? null : value.stripTrailingZeros().toPlainString();
    }

    private static BigDecimal moneyOf(JSONObject json, String key) {
        String text = json.getStr(key);
        if (StrUtil.isBlank(text)) {
            return null;
        }
        return new BigDecimal(text);
    }
}
