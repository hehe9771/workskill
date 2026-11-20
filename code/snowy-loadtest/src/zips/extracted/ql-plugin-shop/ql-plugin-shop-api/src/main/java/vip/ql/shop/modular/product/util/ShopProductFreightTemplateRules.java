/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.shop.modular.product.util;

import cn.hutool.core.util.StrUtil;
import vip.ql.common.exception.CommonException;
import vip.ql.shop.modular.product.entity.ShopProduct;

import java.util.Objects;

/**
 * 商品运费模板归属：有供应商只能用该供应商的启用模板，平台商品只能用平台模板。
 * 编辑时模板和供应商都没变，保留原来的绑定。
 */
public final class ShopProductFreightTemplateRules {

    private ShopProductFreightTemplateRules() {
    }

    public static void apply(ShopProduct product, Long previousTemplateId, Long previousSupplierId, TemplateLookup lookup) {
        if (product == null) {
            return;
        }
        if (ShopProductFormHelper.isVirtual(product)) {
            product.setDeliveryMode(null);
            product.setFreightTemplateId(null);
            return;
        }
        if (!needsMallFreight(product.getDeliveryMode())) {
            product.setFreightTemplateId(null);
            return;
        }
        Long incoming = product.getFreightTemplateId();
        boolean unchanged = Objects.equals(previousTemplateId, incoming)
                && Objects.equals(previousSupplierId, product.getSupplierId());
        if (previousTemplateId != null && unchanged) {
            return;
        }
        if (incoming == null) {
            throw new CommonException("请选择运费模板");
        }
        TemplateView template = lookup == null ? null : lookup.find(incoming);
        if (template == null || !"ENABLE".equals(template.getStatus())) {
            throw new CommonException("运费模板不存在或未启用");
        }
        if (product.getSupplierId() != null) {
            if (!product.getSupplierId().equals(template.getSupplierId())) {
                throw new CommonException("请选择该供应商的运费模板");
            }
            return;
        }
        if (template.getSupplierId() != null) {
            throw new CommonException("请选择平台运费模板");
        }
    }

    public static boolean needsMallFreight(String deliveryMode) {
        if (StrUtil.isBlank(deliveryMode)) {
            return false;
        }
        for (String part : deliveryMode.split(",")) {
            if ("MALL".equalsIgnoreCase(part.trim())) {
                return true;
            }
        }
        return false;
    }

    @FunctionalInterface
    public interface TemplateLookup {
        TemplateView find(Long templateId);
    }

    public static final class TemplateView {
        private final Long supplierId;
        private final String status;

        public TemplateView(Long supplierId, String status) {
            this.supplierId = supplierId;
            this.status = status;
        }

        public Long getSupplierId() {
            return supplierId;
        }

        public String getStatus() {
            return status;
        }
    }
}
