/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.marketing.modular.giftcard.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import jakarta.annotation.Resource;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vip.ql.common.exception.CommonException;
import vip.ql.common.util.CommonCryptogramUtil;
import vip.ql.marketing.modular.giftcard.entity.MarketingGiftcard;
import vip.ql.marketing.modular.giftcard.entity.MarketingGiftcardCode;
import vip.ql.marketing.modular.giftcard.entity.MarketingGiftcardProduct;
import vip.ql.marketing.modular.giftcard.mapper.GiftcardCodeMapper;
import vip.ql.marketing.modular.giftcard.mapper.GiftcardMapper;
import vip.ql.marketing.modular.giftcard.param.MarketingGiftcardClientReceiveParam;
import vip.ql.marketing.modular.giftcard.param.MarketingGiftcardClientVerifyParam;
import vip.ql.marketing.modular.giftcard.param.MarketingGiftcardProductParam;
import vip.ql.marketing.modular.giftcard.result.MarketingGiftcardClientReceiveResult;
import vip.ql.marketing.modular.giftcard.result.MarketingGiftcardClientVerifyResult;
import vip.ql.marketing.modular.giftcard.service.MarketingGiftcardClientService;
import vip.ql.marketing.modular.giftcard.service.MarketingGiftcardProductService;
import vip.ql.member.api.MemberWalletApi;
import vip.ql.member.api.param.MemberWalletChangeParam;
import vip.ql.member.modular.user.enums.MemberBalanceSceneEnum;
import vip.ql.order.modular.client.command.ShopOrderCreateCommand;
import vip.ql.order.modular.client.command.ShopOrderItemCommand;
import vip.ql.order.modular.client.result.ShopOrderClientCreateResult;
import vip.ql.order.api.OrderApi;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Objects;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * C端礼品卡Service实现
 *
 * @author lyq
 **/
@Service
public class MarketingGiftcardClientServiceImpl implements MarketingGiftcardClientService {

    private static final String STATUS_ENABLED = "ENABLED";
    private static final String VALID_TIME_RANGE = "TIME_RANGE";
    private static final String CODE_STATUS_ALLOCATED = "ALLOCATED";
    private static final String GIFTCARD_TYPE_BALANCE = "BALANCE";
    private static final String GIFTCARD_TYPE_EXCHANGE = "EXCHANGE";
    private static final String EXCHANGE_MODE_PICK_N = "PICK_N";
    private static final String ORDER_SOURCE_GIFTCARD = "60";

    @Resource
    private GiftcardCodeMapper giftcardCodeMapper;

    @Resource
    private ObjectProvider<StringRedisTemplate> stringRedisTemplateProvider;

    @Resource
    private GiftcardMapper giftcardMapper;

    @Resource
    private MarketingGiftcardProductService marketingGiftcardProductService;

    @Resource
    private MemberWalletApi memberWalletApi;

    @Resource
    private OrderApi orderApi;

    @Override
    public MarketingGiftcardClientVerifyResult verify(MarketingGiftcardClientVerifyParam param) {
        VerifiedGiftcardContext context = resolveVerifiedContext(param.getCardNumber(), param.getCardPassword());
        MarketingGiftcard result = BeanUtil.copyProperties(context.giftcard, MarketingGiftcard.class);
        result.setProductList(context.productList);
        result.setCardNumber(context.code.getCardNumber());
        return MarketingGiftcardClientVerifyResult.from(result);
    }

    /**
     * 核销礼品卡：储值卡入余额；兑换卡按绑定商品生成 0 元订单，skipBusinessValidate 跳过商城业务校验。
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public MarketingGiftcardClientReceiveResult receive(Long userId, String userName,
                                                        MarketingGiftcardClientReceiveParam param) {
        if (StrUtil.isBlank(param.getCardNumber()) || StrUtil.isBlank(param.getCardPassword())) {
            throw new CommonException("请输入卡号与卡密");
        }
        VerifiedGiftcardContext context = resolveVerifiedContext(param.getCardNumber(), param.getCardPassword());
        MarketingGiftcard giftcard = context.giftcard;
        MarketingGiftcardCode code = context.code;
        List<MarketingGiftcardProduct> giftcardProducts = context.productList;

        MarketingGiftcardClientReceiveResult result = new MarketingGiftcardClientReceiveResult();

        if (GIFTCARD_TYPE_BALANCE.equals(giftcard.getGiftcardType())) {
            claimCode(code, userId);
            creditBalance(userId, giftcard, code);
            incrementUsedCount(giftcard);
            result.setReceiveType(GIFTCARD_TYPE_BALANCE);
            result.setMessage("领取成功，余额已到账");
            return result;
        }

        if (GIFTCARD_TYPE_EXCHANGE.equals(giftcard.getGiftcardType())) {
            if (ObjectUtil.isEmpty(giftcardProducts)) {
                throw new CommonException("礼品卡未绑定商品");
            }
            if (param.getAddressId() == null) {
                throw new CommonException("请选择收货地址");
            }
            validateExchangeProducts(giftcard, giftcardProducts, param.getProductList());
            List<ShopOrderItemCommand> orderItems = buildExchangeOrderItems(giftcard, giftcardProducts, param.getProductList());
            claimCode(code, userId);
            ShopOrderCreateCommand createParam = new ShopOrderCreateCommand();
            createParam.setAddressId(param.getAddressId());
            createParam.setPayPlatform(param.getPayPlatform());
            createParam.setDeliveryType(param.getDeliveryType());
            createParam.setStationId(param.getStationId());
            createParam.setOrderSource(ORDER_SOURCE_GIFTCARD);
            createParam.setSkipBusinessValidate(true);
            createParam.setAutoPayIfZero(true);
            createParam.setItems(orderItems);
            ShopOrderClientCreateResult orderResult = orderApi.clientCreate(userId, userName, createParam);
            incrementUsedCount(giftcard);
            result.setReceiveType(GIFTCARD_TYPE_EXCHANGE);
            result.setMessage("领取成功");
            result.setOrderId(orderResult.getOrderId());
            result.setOrderNo(orderResult.getOrderNo());
            result.setPayAmount(orderResult.getPayAmount());
            return result;
        }

        throw new CommonException("不支持的礼品卡类型");
    }

    private void creditBalance(Long userId, MarketingGiftcard giftcard, MarketingGiftcardCode code) {
        BigDecimal amount = giftcard.getBalanceAmount();
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new CommonException("礼品卡储值金额无效");
        }
        MemberWalletChangeParam param = new MemberWalletChangeParam();
        param.setUserId(userId);
        param.setAmount(amount);
        param.setScene(MemberBalanceSceneEnum.GIFTCARD.getValue());
        param.setOrderId(code.getId());
        param.setOrderNo(code.getCardNumber());
        param.setRemark("卡号:" + code.getCardNumber());
        memberWalletApi.creditBalancePlain(param);
    }

    private List<ShopOrderItemCommand> buildExchangeOrderItems(MarketingGiftcard giftcard,
                                                               List<MarketingGiftcardProduct> giftcardProducts,
                                                               List<MarketingGiftcardProductParam> selectedProducts) {
        List<MarketingGiftcardProduct> sourceProducts;
        if (EXCHANGE_MODE_PICK_N.equals(giftcard.getExchangeMode())) {
            Map<Long, MarketingGiftcardProduct> productMap = giftcardProducts.stream()
                    .filter(item -> item.getShopSkuId() != null)
                    .collect(Collectors.toMap(MarketingGiftcardProduct::getShopSkuId, Function.identity(), (a, b) -> a));
            sourceProducts = new ArrayList<>();
            for (MarketingGiftcardProductParam selected : selectedProducts) {
                MarketingGiftcardProduct matched = productMap.get(selected.getShopSkuId());
                if (matched != null) {
                    sourceProducts.add(matched);
                }
            }
        } else {
            sourceProducts = giftcardProducts;
        }
        List<ShopOrderItemCommand> items = new ArrayList<>();
        for (MarketingGiftcardProduct product : sourceProducts) {
            if (product.getShopSkuId() == null) {
                continue;
            }
            ShopOrderItemCommand item = new ShopOrderItemCommand();
            item.setSkuId(product.getShopSkuId());
            item.setQuantity(ObjectUtil.defaultIfNull(product.getGiftQuantity(), 1));
            item.setUnitPrice(BigDecimal.ZERO);
            item.setSkipShopStockCheck(false);
            items.add(item);
        }
        if (ObjectUtil.isEmpty(items)) {
            throw new CommonException("兑换商品无效");
        }
        return items;
    }

    /**
     * 验卡：卡密按哈希比对。旧明文卡校验通过后改写成哈希。
     */
    private VerifiedGiftcardContext resolveVerifiedContext(String cardNumber, String cardPassword) {
        assertGiftcardAttempts(cardNumber);
        String hashed = CommonCryptogramUtil.doHashValue(cardPassword);
        MarketingGiftcardCode code = giftcardCodeMapper.selectOne(new LambdaQueryWrapper<MarketingGiftcardCode>()
                .eq(MarketingGiftcardCode::getCardNumber, cardNumber)
                .last("LIMIT 1"));
        if (ObjectUtil.isEmpty(code) || (!hashed.equals(code.getCardPassword()) && !cardPassword.equals(code.getCardPassword()))) {
            recordGiftcardFailure(cardNumber);
            throw new CommonException("礼品卡卡号或密码错误");
        }
        if (cardPassword.equals(code.getCardPassword())) {
            code.setCardPassword(hashed);
            giftcardCodeMapper.updateById(code);
        }
        if (!CODE_STATUS_ALLOCATED.equals(code.getCodeStatus())) {
            throw new CommonException("礼品卡已被使用");
        }
        if (code.getGiftcardId() == null) {
            throw new CommonException("礼品卡未绑定");
        }
        MarketingGiftcard giftcard = giftcardMapper.selectById(code.getGiftcardId());
        if (ObjectUtil.isEmpty(giftcard)) {
            throw new CommonException("礼品卡不存在");
        }
        if (!STATUS_ENABLED.equals(giftcard.getStatus())) {
            throw new CommonException("礼品卡已失效");
        }
        validateValidTime(giftcard);
        List<MarketingGiftcardProduct> productList = marketingGiftcardProductService.listByGiftcardId(giftcard.getId());
        return new VerifiedGiftcardContext(code, giftcard, productList);
    }

    private void assertGiftcardAttempts(String cardNumber) {
        StringRedisTemplate redis = redis();
        if (redis == null || StrUtil.isBlank(cardNumber)) {
            return;
        }
        String raw = redis.opsForValue().get(giftcardAttemptKey(cardNumber));
        if (raw != null && Integer.parseInt(raw) >= 5) {
            throw new CommonException("尝试过多");
        }
    }

    private void recordGiftcardFailure(String cardNumber) {
        StringRedisTemplate redis = redis();
        if (redis == null || StrUtil.isBlank(cardNumber)) {
            return;
        }
        String key = giftcardAttemptKey(cardNumber);
        Long count = redis.opsForValue().increment(key);
        if (count != null && count == 1L) {
            redis.expire(key, java.time.Duration.ofMinutes(10));
        }
        if (count != null && count >= 5) {
            throw new CommonException("尝试过多");
        }
    }

    private StringRedisTemplate redis() {
        return stringRedisTemplateProvider == null ? null : stringRedisTemplateProvider.getIfAvailable();
    }

    private static String giftcardAttemptKey(String cardNumber) {
        return "giftcard:verify:" + cardNumber;
    }

    private void validateValidTime(MarketingGiftcard giftcard) {
        if (!VALID_TIME_RANGE.equals(giftcard.getValidType())) {
            return;
        }
        Date now = new Date();
        if (giftcard.getValidStartTime() != null && now.before(giftcard.getValidStartTime())) {
            throw new CommonException("请在有效期内激活~");
        }
        if (giftcard.getValidEndTime() != null && now.after(giftcard.getValidEndTime())) {
            throw new CommonException("请在有效期内激活~");
        }
    }

    private void validateExchangeProducts(MarketingGiftcard giftcard,
                                          List<MarketingGiftcardProduct> giftcardProducts,
                                          List<MarketingGiftcardProductParam> selectedProducts) {
        if (EXCHANGE_MODE_PICK_N.equals(giftcard.getExchangeMode())) {
            if (ObjectUtil.isEmpty(selectedProducts)) {
                throw new CommonException("请选择兑换商品");
            }
            int pickCount = ObjectUtil.defaultIfNull(giftcard.getPickCount(), 0);
            if (pickCount <= 0) {
                throw new CommonException("礼品卡任选件数配置无效");
            }
            if (selectedProducts.size() != pickCount) {
                throw new CommonException("请选择{}件商品", pickCount);
            }
            Set<Long> allowedSkuIds = giftcardProducts.stream()
                    .map(MarketingGiftcardProduct::getShopSkuId)
                    .filter(Objects::nonNull)
                    .collect(Collectors.toSet());
            for (MarketingGiftcardProductParam item : selectedProducts) {
                if (!allowedSkuIds.contains(item.getShopSkuId())) {
                    throw new CommonException("礼品卡商品不匹配");
                }
            }
            return;
        }
        if (ObjectUtil.isNotEmpty(selectedProducts)) {
            Set<Long> allowedSkuIds = giftcardProducts.stream()
                    .map(MarketingGiftcardProduct::getShopSkuId)
                    .filter(Objects::nonNull)
                    .collect(Collectors.toSet());
            for (MarketingGiftcardProductParam item : selectedProducts) {
                if (!allowedSkuIds.contains(item.getShopSkuId())) {
                    throw new CommonException("礼品卡商品不匹配");
                }
            }
        }
    }

    /** 条件更新抢卡，更新行数不是 1 说明已被别人核销。 */
    private void claimCode(MarketingGiftcardCode code, Long userId) {
        if (giftcardCodeMapper.claimAllocatedCode(code.getId(), userId, new Date()) != 1) {
            throw new CommonException("礼品卡已被使用");
        }
    }

    private void incrementUsedCount(MarketingGiftcard giftcard) {
        if (giftcardMapper.incrementUsedCount(giftcard.getId()) != 1) {
            throw new CommonException("礼品卡兑换次数更新失败");
        }
    }

    private static final class VerifiedGiftcardContext {
        private final MarketingGiftcardCode code;
        private final MarketingGiftcard giftcard;
        private final List<MarketingGiftcardProduct> productList;

        private VerifiedGiftcardContext(MarketingGiftcardCode code,
                                        MarketingGiftcard giftcard,
                                        List<MarketingGiftcardProduct> productList) {
            this.code = code;
            this.giftcard = giftcard;
            this.productList = productList;
        }
    }
}
