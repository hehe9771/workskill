/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.shop.modular.physicalcoupon.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import vip.ql.order.modular.manage.entity.ShopOrder;
import vip.ql.shop.modular.physicalcoupon.entity.ShopPhysicalCouponHolding;
import vip.ql.shop.modular.physicalcoupon.entity.ShopPhysicalCouponRedeem;
import vip.ql.shop.modular.physicalcoupon.entity.ShopPhysicalCouponTemplate;
import vip.ql.shop.modular.physicalcoupon.param.*;
import vip.ql.shop.modular.physicalcoupon.result.ShopPhysicalCouponProductResult;
import vip.ql.shop.modular.physicalcoupon.result.ShopPhysicalCouponTransferShareCreateResult;
import vip.ql.shop.modular.physicalcoupon.result.ShopPhysicalCouponTransferSharePreviewResult;
import vip.ql.shop.modular.physicalcoupon.result.ShopPhysicalCouponTransferShareQrcodeResult;

import java.util.List;

/**
 * 实物券模板 CRUD + 发放/转赠/核销
 * @author lyq
 */
public interface ShopPhysicalCouponService extends IService<ShopPhysicalCouponTemplate> {

    Page<ShopPhysicalCouponTemplate> page(ShopPhysicalCouponTemplatePageParam param);

    void add(ShopPhysicalCouponTemplateAddParam param);

    void edit(ShopPhysicalCouponTemplateEditParam param);

    void delete(List<ShopPhysicalCouponTemplateIdParam> idParamList);

    ShopPhysicalCouponTemplate detail(ShopPhysicalCouponTemplateIdParam idParam);

    Page<ShopPhysicalCouponHolding> holdingPage(ShopPhysicalCouponHoldingPageParam param);

    Page<ShopPhysicalCouponRedeem> redeemPage(ShopPhysicalCouponRedeemPageParam param);

    List<ShopPhysicalCouponHolding> myHoldings(Long userId);

    /**
     * 可购实物套餐商品：绑定 PHYSICAL_COUPON + PAY_SUCCESS 的上架商品 + 默认可售 SKU + 价格。
     */
    List<ShopPhysicalCouponProductResult> listProducts(Long userId);

    /**
     * 套餐商品支付成功：按模板绑定发放到代付人（有则）否则买家。
     * <p>实发数量 = 模板 issueQty(N) × 订单行 quantity（每单位 N 张）。</p>
     * <p>若商品已有 PAY_SUCCESS 权益引擎绑定则 no-op（避免双写）。</p>
     */
    void issueOnPaySuccess(ShopOrder order, Long productId, int lineQuantity);

    /**
     * 权益引擎发放：按模板 ID 入持仓；数量已由调用方算好。
     * <p>issuer 规则与 {@link #issueOnPaySuccess} 相同（代付人优先）。</p>
     * <p>幂等：持仓侧按 source_order_id + template_id（+ binding 若有）防重；同时依赖 issue_log。</p>
     */
    void issueByTemplate(ShopOrder order, Long templateId, int quantity, String sourceBindingId);

    /**
     * 转赠：任意用户 → 任意用户；保留 issuer_user_id。
     */
    void transfer(Long fromUserId, ShopPhysicalCouponTransferParam param);

    /**
     * 创建转赠分享码：立即从持仓预扣（预占），生成 ENABLE 分享码与 H5 链接。
     */
    ShopPhysicalCouponTransferShareCreateResult createTransferShare(Long fromUserId,
                                                                   ShopPhysicalCouponTransferShareCreateParam param);

    /**
     * 预览转赠码（匿名可读）：券名/数量/转出人展示；过期则惰性释放预占。
     */
    ShopPhysicalCouponTransferSharePreviewResult previewTransferShare(String shareCode);

    /**
     * 接受转赠：入接收人持仓、写转赠流水、码置 USED。
     */
    void acceptTransferShare(Long accepterUserId, String shareCode);

    /**
     * 撤销转赠码：预占退回转出人持仓，码置 CANCELLED。
     */
    void cancelTransferShare(Long fromUserId, String shareCode);

    /**
     * 转赠二维码信息：shareCode/shareUrl；qrImageUrl 可空。
     */
    ShopPhysicalCouponTransferShareQrcodeResult qrcodeTransferShare(Long userId, String shareCode);

    /**
     * 盟主/服务商核销：扣持仓、写核销单、线下交付；非下线则划转待抽红包额度。
     */
    ShopPhysicalCouponRedeem redeem(Long redeemerUserId, ShopPhysicalCouponRedeemParam param);

    int countHolding(Long userId, Long templateId);

    void issueToUser(Long userId, Long templateId, int qty);

    void revokeHolding(Long userId, Long templateId, int qty);
}
