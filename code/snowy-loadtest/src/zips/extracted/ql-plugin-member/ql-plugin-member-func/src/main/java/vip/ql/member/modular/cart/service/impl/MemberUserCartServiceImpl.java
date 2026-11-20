/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.member.modular.cart.service.impl;

import cn.hutool.core.collection.CollStreamUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vip.ql.common.exception.CommonException;
import vip.ql.member.modular.cart.entity.MemberUserCart;
import vip.ql.member.modular.cart.mapper.MemberUserCartMapper;
import vip.ql.member.modular.cart.param.MemberUserCartAddParam;
import vip.ql.member.modular.cart.param.MemberUserCartEditParam;
import vip.ql.member.modular.cart.param.MemberUserCartIdParam;
import vip.ql.member.modular.cart.result.MemberUserCartCheckoutResult;
import vip.ql.member.modular.cart.service.MemberUserCartService;
import vip.ql.member.modular.cart.support.MemberCartLineRules;
import vip.ql.order.api.OrderApi;
import vip.ql.order.api.param.ShopProductAccessLine;
import vip.ql.shop.modular.product.entity.ShopProduct;
import vip.ql.shop.modular.product.util.ShopProductQtyRules;
import vip.ql.shop.modular.product.mapper.ShopProductMapper;
import vip.ql.shop.modular.productsku.entity.ShopProductSku;
import vip.ql.shop.modular.productsku.mapper.ShopProductSkuMapper;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;

/**
 * 购物车Service接口实现类
 *
 * @author lyq
 */
@Service
public class MemberUserCartServiceImpl extends ServiceImpl<MemberUserCartMapper, MemberUserCart>
        implements MemberUserCartService {

    @Resource
    private ShopProductSkuMapper shopProductSkuMapper;

    @Resource
    private ShopProductMapper shopProductMapper;

    @Resource
    private OrderApi orderApi;

    @Override
    public List<MemberUserCart> listByUser(Long userId) {
        List<MemberUserCart> cartList = this.list(new LambdaQueryWrapper<MemberUserCart>()
                .eq(MemberUserCart::getUserId, userId)
                .orderByDesc(MemberUserCart::getCreateTime));
        for (MemberUserCart cart : cartList) {
            ShopProduct product = shopProductMapper.selectById(cart.getProductId());
            ShopProductSku sku = shopProductSkuMapper.selectById(cart.getSkuId());
            String scene = "STANDARD";
            cart.setMinBuyQty(ObjectUtil.isEmpty(product) ? 1 : ShopProductQtyRules.minQty(product.getMinBuyQty()));
            if (ObjectUtil.isNotEmpty(product)) {
                cart.setProductName(product.getProductName());
                cart.setProductForm(product.getProductForm());
                cart.setDeliveryMode(product.getDeliveryMode());
                cart.setSupplierId(product.getSupplierId());
                scene = orderApi.resolvePurchaseScene(userId, product.getId());
                if (ObjectUtil.isNotEmpty(sku)) {
                    cart.setPrice(orderApi.resolveUnitPrice(userId, product.getId(), cart.getSkuId()));
                }
            }
            String reason = MemberCartLineRules.invalidReason(
                    product == null ? "OFF" : product.getStatus(),
                    sku == null ? "DISABLE" : sku.getStatus(),
                    sku == null ? null : sku.getStock(),
                    cart.getQuantity() == null ? 0 : cart.getQuantity(),
                    scene);
            cart.setInvalidReason(reason);
            cart.setInvalidMessage(MemberCartLineRules.message(reason, cart.getProductName(),
                    sku == null ? null : sku.getStock()));
            if (ObjectUtil.isNotEmpty(sku)) {
                cart.setSpecDesc(sku.getSpecDesc());
                cart.setMainImage(sku.getMainImage());
                cart.setSkuStock(sku.getStock());
            }
        }
        return cartList;
    }

    @Override
    public MemberUserCartCheckoutResult checkout(Long userId, List<Long> cartIds) {
        Map<Long, MemberUserCart> owned = new LinkedHashMap<>();
        for (MemberUserCart cart : this.listByUser(userId)) {
            owned.put(cart.getId(), cart);
        }
        List<MemberUserCartCheckoutResult.MemberUserCartCheckoutLine> lines = new ArrayList<>();
        boolean ok = true;
        for (Long cartId : cartIds) {
            MemberUserCart cart = owned.get(cartId);
            if (cart == null) {
                throw new CommonException("购物车项无效");
            }
            MemberUserCartCheckoutResult.MemberUserCartCheckoutLine line =
                    new MemberUserCartCheckoutResult.MemberUserCartCheckoutLine();
            line.setCartId(cart.getId());
            line.setProductName(cart.getProductName());
            line.setInvalidReason(cart.getInvalidReason());
            if (MemberCartLineRules.OK.equals(cart.getInvalidReason())) {
                line.setInvalidMessage("");
            } else {
                ok = false;
                line.setInvalidMessage(cart.getInvalidMessage());
            }
            lines.add(line);
        }
        MemberUserCartCheckoutResult result = new MemberUserCartCheckoutResult();
        result.setOk(ok);
        result.setLines(lines);
        return result;
    }

    /**
     * 加购：同 SKU 累加数量，库存不够整单拒绝。
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public void add(Long userId, MemberUserCartAddParam addParam) {
        requirePositiveQuantity(addParam.getQuantity());
        OnShelfSku shelf = queryEnabledSkuAndProduct(addParam.getSkuId());
        ShopProductSku sku = shelf.sku();
        if (!java.util.Objects.equals(sku.getProductId(), addParam.getProductId())) {
            throw new CommonException("商品与SKU不匹配");
        }
        assertCanAddScene(userId, addParam.getProductId());
        int already = sumProductQty(userId, sku.getProductId());
        int quantity = MemberCartLineRules.quantityToAdd(
                addParam.getQuantity(), already, ShopProductQtyRules.minQty(shelf.product().getMinBuyQty()));
        MemberUserCart exist = this.getOne(new LambdaQueryWrapper<MemberUserCart>()
                .eq(MemberUserCart::getUserId, userId)
                .eq(MemberUserCart::getSkuId, addParam.getSkuId()), false);
        if (ObjectUtil.isNotEmpty(exist)) {
            int newQty = exist.getQuantity() + quantity;
            if (ObjectUtil.isEmpty(sku.getStock()) || sku.getStock() < newQty) {
                throw new CommonException("商品库存不足");
            }
            assertCartQtyAndAudience(userId, sku.getProductId(), already + quantity);
            exist.setProductId(sku.getProductId());
            exist.setQuantity(newQty);
            this.updateById(exist);
            return;
        }
        if (ObjectUtil.isEmpty(sku.getStock()) || sku.getStock() < quantity) {
            throw new CommonException("商品库存不足");
        }
        java.util.LinkedHashSet<Long> productIds = new java.util.LinkedHashSet<>();
        if (sku.getProductId() != null) {
            productIds.add(sku.getProductId());
        }
        List<MemberUserCart> existingRows = this.list(new LambdaQueryWrapper<MemberUserCart>()
                .eq(MemberUserCart::getUserId, userId)
                .select(MemberUserCart::getProductId));
        for (MemberUserCart row : existingRows) {
            if (row.getProductId() != null) {
                productIds.add(row.getProductId());
            }
        }
        orderApi.assertBuyGate(userId, productIds);
        assertCartQtyAndAudience(userId, sku.getProductId(), already + quantity);
        MemberUserCart cart = new MemberUserCart();
        cart.setUserId(userId);
        cart.setProductId(sku.getProductId());
        cart.setSkuId(addParam.getSkuId());
        cart.setQuantity(quantity);
        this.save(cart);
    }

    /** 改数量：只能改自己的行，并重新校验上架和库存。 */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public void edit(Long userId, MemberUserCartEditParam editParam) {
        requirePositiveQuantity(editParam.getQuantity());
        MemberUserCart cart = this.queryEntity(editParam.getId());
        if (!userId.equals(cart.getUserId())) {
            throw new CommonException("无权编辑该购物车项");
        }
        OnShelfSku shelf = queryEnabledSkuAndProduct(cart.getSkuId());
        ShopProductSku sku = shelf.sku();
        assertCanAddScene(userId, cart.getProductId());
        int min = ShopProductQtyRules.minQty(shelf.product().getMinBuyQty());
        int productTotal = sumProductQty(userId, cart.getProductId());
        int current = cart.getQuantity() == null ? 0 : cart.getQuantity();
        int floor = MemberCartLineRules.lineQuantityFloor(min, Math.max(0, productTotal - current));
        if (editParam.getQuantity() < floor) {
            throw new CommonException(ShopProductQtyRules.MSG_MIN, min);
        }
        if (ObjectUtil.isEmpty(sku.getStock()) || sku.getStock() < editParam.getQuantity()) {
            throw new CommonException("商品库存不足");
        }
        int focusQtyAfter = productTotal - current + editParam.getQuantity();
        assertCartQtyAndAudience(userId, cart.getProductId(), focusQtyAfter);
        cart.setProductId(sku.getProductId());
        cart.setQuantity(editParam.getQuantity());
        this.updateById(cart);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void delete(Long userId, List<MemberUserCartIdParam> idParamList) {
        for (MemberUserCartIdParam idParam : idParamList) {
            MemberUserCart cart = this.queryEntity(idParam.getId());
            if (!userId.equals(cart.getUserId())) {
                throw new CommonException("无权删除该购物车项，id值为：{}", idParam.getId());
            }
        }
        this.removeByIds(CollStreamUtil.toList(idParamList, MemberUserCartIdParam::getId));
    }

    @Override
    public MemberUserCart queryEntity(Serializable id) {
        MemberUserCart cart = this.getById(id);
        if (ObjectUtil.isEmpty(cart)) {
            throw new CommonException("购物车项不存在，id值为：{}", id);
        }
        return cart;
    }

    private void assertCartQtyAndAudience(Long userId, Long focusProductId, int focusQtyAfter) {
        Map<Long, Integer> qty = new LinkedHashMap<>();
        for (MemberUserCart row : listCartRowsByUserId(userId)) {
            if (row.getProductId() == null || row.getQuantity() == null) {
                continue;
            }
            qty.merge(row.getProductId(), row.getQuantity(), Integer::sum);
        }
        qty.merge(focusProductId, 0, Integer::sum);
        qty.put(focusProductId, focusQtyAfter);
        List<ShopProductAccessLine> lines = qty.entrySet().stream()
                .filter(e -> e.getKey() != null && e.getValue() != null && e.getValue() > 0)
                .map(e -> {
                    ShopProductAccessLine line = new ShopProductAccessLine();
                    line.setProductId(e.getKey());
                    line.setQuantity(e.getValue());
                    return line;
                })
                .toList();
        orderApi.assertBuyQtyAndAudience(userId, lines);
    }

    private int sumProductQty(Long userId, Long productId) {
        if (productId == null) {
            return 0;
        }
        int total = 0;
        for (MemberUserCart row : listCartRowsByUserId(userId)) {
            if (productId.equals(row.getProductId()) && row.getQuantity() != null) {
                total += row.getQuantity();
            }
        }
        return total;
    }

    private List<MemberUserCart> listCartRowsByUserId(Long userId) {
        return this.list(new LambdaQueryWrapper<MemberUserCart>()
                .eq(MemberUserCart::getUserId, userId)
                .select(MemberUserCart::getProductId, MemberUserCart::getQuantity));
    }

    private OnShelfSku queryEnabledSkuAndProduct(Long skuId) {
        ShopProductSku sku = shopProductSkuMapper.selectById(skuId);
        if (ObjectUtil.isEmpty(sku) || !StrUtil.equalsAnyIgnoreCase(sku.getStatus(), "ENABLE", "ON")) {
            throw new CommonException("商品SKU未启用或不存在，skuId值为：{}", skuId);
        }
        ShopProduct product = shopProductMapper.selectById(sku.getProductId());
        if (ObjectUtil.isEmpty(product) || !"ON".equalsIgnoreCase(product.getStatus())) {
            throw new CommonException("商品未上架或不存在，productId值为：{}", sku.getProductId());
        }
        return new OnShelfSku(sku, product);
    }

    private record OnShelfSku(ShopProductSku sku, ShopProduct product) {
    }

    private void requirePositiveQuantity(Integer quantity) {
        if (quantity == null || quantity <= 0) {
            throw new CommonException("商品数量必须大于0");
        }
    }

    private void assertCanAddScene(Long userId, Long productId) {
        String scene = orderApi.resolvePurchaseScene(userId, productId);
        if (!MemberCartLineRules.canAdd(scene)) {
            throw new CommonException(MemberCartLineRules.message(
                    MemberCartLineRules.FIRST_EXPERIENCE, null, null));
        }
    }
}
