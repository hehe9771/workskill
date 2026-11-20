/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.shop.modular.physicalcoupon.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollStreamUtil;
import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.IdWorker;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import jakarta.annotation.Resource;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vip.ql.biz.modular.investment.api.BenefitIssueApi;
import vip.ql.biz.modular.investment.result.BenefitBoundProductRef;
import vip.ql.common.benefit.QlBenefitProperties;
import vip.ql.biz.modular.investment.entity.BizRole;
import vip.ql.biz.modular.investment.enums.BizBenefitTriggerEventEnum;
import vip.ql.biz.modular.investment.mapper.BizRoleMapper;
import vip.ql.common.enums.CommonSortOrderEnum;
import vip.ql.common.exception.CommonException;
import vip.ql.common.page.CommonPageRequest;
import vip.ql.finance.modular.roleaccount.service.FinanceRoleAccountService;
import vip.ql.member.api.MemberProfileApi;
import vip.ql.member.modular.user.enums.MemberIdentityTagEnum;
import vip.ql.member.api.result.MemberProfileSnapshot;
import vip.ql.signin.api.SignInApi;
import vip.ql.order.modular.manage.entity.ShopOrder;
import vip.ql.shop.modular.physicalcoupon.entity.ShopPhysicalCouponHolding;
import vip.ql.shop.modular.physicalcoupon.entity.ShopPhysicalCouponRedeem;
import vip.ql.shop.modular.physicalcoupon.entity.ShopPhysicalCouponTemplate;
import vip.ql.shop.modular.physicalcoupon.entity.ShopPhysicalCouponTransfer;
import vip.ql.shop.modular.physicalcoupon.entity.ShopPhysicalCouponTransferShare;
import vip.ql.shop.modular.physicalcoupon.mapper.ShopPhysicalCouponHoldingMapper;
import vip.ql.shop.modular.physicalcoupon.mapper.ShopPhysicalCouponRedeemMapper;
import vip.ql.shop.modular.physicalcoupon.mapper.ShopPhysicalCouponTemplateMapper;
import vip.ql.shop.modular.physicalcoupon.mapper.ShopPhysicalCouponTransferMapper;
import vip.ql.shop.modular.physicalcoupon.mapper.ShopPhysicalCouponTransferShareMapper;
import vip.ql.shop.modular.physicalcoupon.param.*;
import vip.ql.shop.modular.physicalcoupon.result.ShopPhysicalCouponProductResult;
import vip.ql.shop.modular.physicalcoupon.result.ShopPhysicalCouponTransferShareCreateResult;
import vip.ql.shop.modular.physicalcoupon.result.ShopPhysicalCouponTransferSharePreviewResult;
import vip.ql.shop.modular.physicalcoupon.result.ShopPhysicalCouponTransferShareQrcodeResult;
import vip.ql.shop.modular.physicalcoupon.service.ShopPhysicalCouponService;
import vip.ql.shop.modular.product.entity.ShopProduct;
import vip.ql.shop.modular.product.service.ShopProductService;
import vip.ql.shop.modular.productsku.entity.ShopProductSku;
import vip.ql.shop.modular.productsku.service.ShopProductSkuService;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Objects;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 实物券全链路：模板 CRUD、支付发放、转赠、核销与非下线红包额度划转。
 * <p>拓客名额赠送保持独立，本服务不触碰 RolePortal 权益名额。</p>
 *
 * @author lyq
 */
@Service
public class ShopPhysicalCouponServiceImpl extends ServiceImpl<ShopPhysicalCouponTemplateMapper, ShopPhysicalCouponTemplate>
        implements ShopPhysicalCouponService {

    private static final Set<String> REDEEMER_TAGS = Set.of(
            MemberIdentityTagEnum.SERVICE_PROVIDER.getValue(),
            MemberIdentityTagEnum.ALLIANCE_LEADER.getValue(),
            MemberIdentityTagEnum.PROMOTER.getValue());

    private static final String SCENE_REDEEM_RP = "PHYSICAL_COUPON_REDEEM_RP";
    private static final String BIZ_TYPE_REDEEM = "PHYSICAL_COUPON_REDEEM";
    private static final String SHARE_STATUS_ENABLE = "ENABLE";
    private static final String SHARE_STATUS_USED = "USED";
    private static final String SHARE_STATUS_CANCELLED = "CANCELLED";
    private static final String SHARE_STATUS_EXPIRED = "EXPIRED";

    @Resource
    private ShopPhysicalCouponHoldingMapper holdingMapper;
    @Resource
    private ShopPhysicalCouponTransferMapper transferMapper;
    @Resource
    private ShopPhysicalCouponTransferShareMapper transferShareMapper;
    @Resource
    private ShopPhysicalCouponRedeemMapper redeemMapper;
    @Value("${ql.client.h5-origin:}")
    private String h5Origin;
    @Value("${ql.physical-coupon.transfer-share-expire-days:7}")
    private int transferShareExpireDays;
    @Resource
    private SignInApi signInApi;
    @Resource
    private FinanceRoleAccountService financeRoleAccountService;
    @Resource
    private BizRoleMapper bizRoleMapper;
    @Resource
    private MemberProfileApi memberProfileApi;
    @Lazy
    @Resource
    private BenefitIssueApi benefitIssueApi;
    @Resource
    private QlBenefitProperties qlBenefitProperties;
    @Resource
    private ShopProductService shopProductService;
    @Resource
    private ShopProductSkuService shopProductSkuService;

    @Override
    public Page<ShopPhysicalCouponTemplate> page(ShopPhysicalCouponTemplatePageParam param) {
        QueryWrapper<ShopPhysicalCouponTemplate> qw = new QueryWrapper<ShopPhysicalCouponTemplate>().checkSqlInjection();
        if (ObjectUtil.isNotEmpty(param.getCouponName())) {
            qw.lambda().like(ShopPhysicalCouponTemplate::getCouponName, param.getCouponName());
        }
        if (ObjectUtil.isNotEmpty(param.getProductId())) {
            qw.lambda().eq(ShopPhysicalCouponTemplate::getProductId, param.getProductId());
        }
        if (ObjectUtil.isNotEmpty(param.getStatus())) {
            qw.lambda().eq(ShopPhysicalCouponTemplate::getStatus, param.getStatus());
        }
        if (ObjectUtil.isAllNotEmpty(param.getSortField(), param.getSortOrder())) {
            CommonSortOrderEnum.validate(param.getSortOrder());
            qw.orderBy(true, param.getSortOrder().equals(CommonSortOrderEnum.ASC.getValue()),
                    StrUtil.toUnderlineCase(param.getSortField()));
        } else {
            qw.lambda().orderByDesc(ShopPhysicalCouponTemplate::getCreateTime);
        }
        Page<ShopPhysicalCouponTemplate> page = this.page(CommonPageRequest.defaultPage(), qw);
        fillTemplateProductNames(page.getRecords());
        return page;
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void add(ShopPhysicalCouponTemplateAddParam param) {
        ShopPhysicalCouponTemplate entity = BeanUtil.toBean(param, ShopPhysicalCouponTemplate.class);
        entity.setId(IdWorker.getId());
        entity.setTenantId("-1");
        // 单位/状态没填时给默认，避免列表和核销按空值过滤丢券
        if (StrUtil.isBlank(entity.getUnit())) {
            entity.setUnit("盒");
        }
        if (StrUtil.isBlank(entity.getStatus())) {
            entity.setStatus("ENABLE");
        }
        if (entity.getIssueQty() == null || entity.getIssueQty() < 0) {
            throw new CommonException("发放数量不能为负");
        }
        this.save(entity);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void edit(ShopPhysicalCouponTemplateEditParam param) {
        ShopPhysicalCouponTemplate entity = queryTemplate(param.getId());
        BeanUtil.copyProperties(param, entity);
        this.updateById(entity);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void delete(List<ShopPhysicalCouponTemplateIdParam> idParamList) {
        this.removeByIds(CollStreamUtil.toList(idParamList, ShopPhysicalCouponTemplateIdParam::getId));
    }

    @Override
    public ShopPhysicalCouponTemplate detail(ShopPhysicalCouponTemplateIdParam idParam) {
        return queryTemplate(idParam.getId());
    }

    @Override
    public Page<ShopPhysicalCouponHolding> holdingPage(ShopPhysicalCouponHoldingPageParam param) {
        QueryWrapper<ShopPhysicalCouponHolding> qw = new QueryWrapper<ShopPhysicalCouponHolding>().checkSqlInjection();
        if (ObjectUtil.isNotEmpty(param.getUserId())) {
            qw.lambda().eq(ShopPhysicalCouponHolding::getUserId,
                    memberProfileApi.resolveForFilterLong(param.getUserId()));
        }
        if (ObjectUtil.isNotEmpty(param.getTemplateId())) {
            qw.lambda().eq(ShopPhysicalCouponHolding::getTemplateId, param.getTemplateId());
        }
        // 扣光的持仓行还在库里，列表只出 quantity>0
        qw.lambda().gt(ShopPhysicalCouponHolding::getQuantity, 0)
                .orderByDesc(ShopPhysicalCouponHolding::getUpdateTime);
        Page<ShopPhysicalCouponHolding> page = holdingMapper.selectPage(CommonPageRequest.defaultPage(), qw);
        fillHoldingNames(page.getRecords());
        fillHoldingCid(page.getRecords());
        return page;
    }

    @Override
    public Page<ShopPhysicalCouponRedeem> redeemPage(ShopPhysicalCouponRedeemPageParam param) {
        QueryWrapper<ShopPhysicalCouponRedeem> qw = new QueryWrapper<ShopPhysicalCouponRedeem>().checkSqlInjection();
        if (ObjectUtil.isNotEmpty(param.getHolderUserId())) {
            qw.lambda().eq(ShopPhysicalCouponRedeem::getHolderUserId,
                    memberProfileApi.resolveForFilterLong(param.getHolderUserId()));
        }
        if (ObjectUtil.isNotEmpty(param.getRedeemerUserId())) {
            qw.lambda().eq(ShopPhysicalCouponRedeem::getRedeemerUserId,
                    memberProfileApi.resolveForFilterLong(param.getRedeemerUserId()));
        }
        if (ObjectUtil.isNotEmpty(param.getTemplateId())) {
            qw.lambda().eq(ShopPhysicalCouponRedeem::getTemplateId, param.getTemplateId());
        }
        if (ObjectUtil.isNotEmpty(param.getStatus())) {
            qw.lambda().eq(ShopPhysicalCouponRedeem::getStatus, param.getStatus());
        }
        qw.lambda().orderByDesc(ShopPhysicalCouponRedeem::getCreateTime);
        Page<ShopPhysicalCouponRedeem> page = redeemMapper.selectPage(CommonPageRequest.defaultPage(), qw);
        fillRedeemCid(page.getRecords());
        return page;
    }

    @Override
    public List<ShopPhysicalCouponHolding> myHoldings(Long userId) {
        List<ShopPhysicalCouponHolding> list = holdingMapper.selectList(new LambdaQueryWrapper<ShopPhysicalCouponHolding>()
                .eq(ShopPhysicalCouponHolding::getUserId, userId)
                .gt(ShopPhysicalCouponHolding::getQuantity, 0)
                .orderByDesc(ShopPhysicalCouponHolding::getUpdateTime));
        fillHoldingNames(list);
        return list;
    }

    /**
     * 权益绑定的实物券商品：只出上架且有可售 SKU 的，价优先复购再首单。
     */
    @Override
    public List<ShopPhysicalCouponProductResult> listProducts(Long userId) {
        List<BenefitBoundProductRef> refs = benefitIssueApi.listProductsBoundToBenefitType(
                "PHYSICAL_COUPON", BizBenefitTriggerEventEnum.PAY_SUCCESS.getValue());
        if (refs == null || refs.isEmpty()) {
            return List.of();
        }
        List<ShopPhysicalCouponProductResult> results = new ArrayList<>();
        for (BenefitBoundProductRef ref : refs) {
            if (ref.getProductId() == null) {
                continue;
            }
            ShopProduct product = shopProductService.getById(ref.getProductId());
            if (product == null || !"ON".equals(product.getStatus())) {
                continue;
            }
            ShopProductSku sku = findSellableSku(product);
            if (sku == null) {
                continue;
            }
            ShopPhysicalCouponProductResult result = new ShopPhysicalCouponProductResult();
            result.setProductId(product.getId());
            result.setSkuId(sku.getId());
            result.setProductName(product.getProductName());
            result.setPrice(resolveListPrice(product, sku));
            result.setBenefitItemId(ref.getBenefitItemId() == null ? null : String.valueOf(ref.getBenefitItemId()));
            result.setEnabled("YES");
            results.add(result);
        }
        return results;
    }

    /**
     * 支付成功发券：已挂权益绑定或关掉 legacy 时本路径 no-op，避免和 Handler 双写。
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public void issueOnPaySuccess(ShopOrder order, Long productId, int lineQuantity) {
        if (order == null || productId == null) {
            return;
        }
        // 商品已挂权益引擎绑定 → 由 Handler 发放，本路径 no-op 避免双写
        if (benefitIssueApi != null
                && benefitIssueApi.hasProductBindings(productId, BizBenefitTriggerEventEnum.PAY_SUCCESS.getValue())) {
            return;
        }
        // legacy-fallback=false 且无绑定 → 不再读模板 product_id 直发
        if (qlBenefitProperties != null && !qlBenefitProperties.isLegacyFallback()) {
            return;
        }
        int lineQty = Math.max(lineQuantity, 1);
        List<ShopPhysicalCouponTemplate> templates = this.list(new LambdaQueryWrapper<ShopPhysicalCouponTemplate>()
                .eq(ShopPhysicalCouponTemplate::getProductId, productId)
                .eq(ShopPhysicalCouponTemplate::getStatus, "ENABLE")
                .gt(ShopPhysicalCouponTemplate::getIssueQty, 0));
        if (templates.isEmpty()) {
            return;
        }
        for (ShopPhysicalCouponTemplate tpl : templates) {
            // 约定：实发 = 模板 N × 订单行 quantity
            issueByTemplate(order, tpl.getId(), tpl.getIssueQty() * lineQty, null);
        }
    }

    /** 代付给代付人；同订单+模板+持有人已发过则跳过。 */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public void issueByTemplate(ShopOrder order, Long templateId, int quantity, String sourceBindingId) {
        if (order == null || templateId == null || quantity <= 0) {
            return;
        }
        // 代付场景归代付人；否则买家
        Long holderUserId = order.getProxyPayerId() != null
                ? order.getProxyPayerId() : order.getUserId();
        if (holderUserId == null) {
            return;
        }
        // 幂等：同订单+模板已发过则跳过（引擎侧另有 issue_log UK；binding 无持仓列）
        Long exists = holdingMapper.selectCount(new LambdaQueryWrapper<ShopPhysicalCouponHolding>()
                .eq(ShopPhysicalCouponHolding::getSourceOrderId, order.getId())
                .eq(ShopPhysicalCouponHolding::getTemplateId, templateId)
                .eq(ShopPhysicalCouponHolding::getUserId, holderUserId));
        if (exists != null && exists > 0) {
            return;
        }
        creditHolding(holderUserId, templateId, quantity, holderUserId, order.getId(), order.getTenantId());
    }

    /** 多条持仓数量相加；≤0 的行不计入。 */
    @Override
    public int countHolding(Long userId, Long templateId) {
        if (userId == null || templateId == null) {
            return 0;
        }
        List<ShopPhysicalCouponHolding> list = holdingMapper.selectList(new LambdaQueryWrapper<ShopPhysicalCouponHolding>()
                .eq(ShopPhysicalCouponHolding::getUserId, userId)
                .eq(ShopPhysicalCouponHolding::getTemplateId, templateId)
                .gt(ShopPhysicalCouponHolding::getQuantity, 0));
        if (list == null || list.isEmpty()) {
            return 0;
        }
        return list.stream().mapToInt(h -> ObjectUtil.defaultIfNull(h.getQuantity(), 0)).sum();
    }

    /** 后台直接加持仓：sourceOrderId=0 表示非订单发放。 */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public void issueToUser(Long userId, Long templateId, int qty) {
        if (userId == null || templateId == null || qty <= 0) {
            return;
        }
        creditHolding(userId, templateId, qty, userId, 0L, "-1");
    }

    /** 扣减持仓；超出当前可用直接拒绝。 */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public void revokeHolding(Long userId, Long templateId, int qty) {
        if (userId == null || templateId == null || qty <= 0) {
            return;
        }
        int holding = countHolding(userId, templateId);
        if (qty > holding) {
            throw new CommonException("最多可减少 " + holding);
        }
        debitAcrossHoldings(userId, templateId, null, qty);
    }

    /**
     * 转赠：FIFO 扣出发方，按原 issuer 入接收方；绑上级失败不回滚持仓。
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public void transfer(Long fromUserId, ShopPhysicalCouponTransferParam param) {
        Long toUserId = memberProfileApi.resolveToInternalIdLong(String.valueOf(param.getToUserId()));
        if (toUserId == null) {
            throw new CommonException("接收用户不存在");
        }
        if (Objects.equals(fromUserId, toUserId)) {
            throw new CommonException("不能转赠给自己");
        }
        queryTemplate(param.getTemplateId());
        List<HoldingDebit> debits = debitAcrossHoldings(fromUserId, param.getTemplateId(),
                param.getIssuerUserId(), param.getQuantity());
        ShopPhysicalCouponHolding first = debits.get(0).holding();
        for (HoldingDebit debit : debits) {
            creditHolding(toUserId, param.getTemplateId(), debit.qty(),
                    debit.holding().getIssuerUserId(), debit.holding().getSourceOrderId(),
                    debit.holding().getTenantId());
        }

        ShopPhysicalCouponTransfer log = new ShopPhysicalCouponTransfer();
        log.setId(IdWorker.getId());
        log.setTenantId(ObjectUtil.defaultIfNull(first.getTenantId(), "-1"));
        log.setFromUserId(fromUserId);
        log.setToUserId(toUserId);
        log.setTemplateId(param.getTemplateId());
        log.setQuantity(param.getQuantity());
        log.setIssuerUserId(first.getIssuerUserId());
        log.setRemark(param.getRemark());
        transferMapper.insert(log);

        // 上级=转赠人；已有上级不改；绑失败不回滚持仓
        memberProfileApi.bindIfAbsent(toUserId, fromUserId);
    }

    /** 生成转赠码前先扣持仓，避免码发出去库存还在。 */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public ShopPhysicalCouponTransferShareCreateResult createTransferShare(Long fromUserId,
                                                                          ShopPhysicalCouponTransferShareCreateParam param) {
        queryTemplate(param.getTemplateId());
        List<HoldingDebit> debits = debitAcrossHoldings(fromUserId, param.getTemplateId(),
                param.getIssuerUserId(), param.getQuantity());
        ShopPhysicalCouponHolding first = debits.get(0).holding();

        ShopPhysicalCouponTransferShare share = new ShopPhysicalCouponTransferShare();
        share.setId(IdWorker.getId());
        share.setShareCode(IdUtil.fastSimpleUUID());
        share.setFromUserId(fromUserId);
        share.setTemplateId(param.getTemplateId());
        share.setQuantity(param.getQuantity());
        share.setIssuerUserId((param.getIssuerUserId() != null ? param.getIssuerUserId() : first.getIssuerUserId()));
        share.setStatus(SHARE_STATUS_ENABLE);
        share.setExpireTime(expireAt(transferShareExpireDays));
        transferShareMapper.insert(share);

        ShopPhysicalCouponTransferShareCreateResult result = new ShopPhysicalCouponTransferShareCreateResult();
        result.setShareCode(share.getShareCode());
        result.setShareUrl(shareUrl(share.getShareCode()));
        return result;
    }

    /** 预览时顺带过期释放；不回传 fromUserId，上级绑定在领取时做。 */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public ShopPhysicalCouponTransferSharePreviewResult previewTransferShare(String shareCode) {
        ShopPhysicalCouponTransferShare share = requireShareByCode(shareCode);
        releaseIfExpired(share);
        if (!SHARE_STATUS_ENABLE.equals(share.getStatus())) {
            throw new CommonException("转赠码无效或已失效");
        }
        ShopPhysicalCouponTemplate tpl = queryTemplate(share.getTemplateId());
        ShopPhysicalCouponTransferSharePreviewResult result = new ShopPhysicalCouponTransferSharePreviewResult();
        result.setShareCode(share.getShareCode());
        result.setCouponName(tpl.getCouponName());
        result.setQuantity(share.getQuantity());
        result.setFromDisplay(maskFromDisplay(share.getFromUserId()));
        // 匿名预览不暴露 fromUserId；上级绑定在 accept 服务端完成
        result.setFromUserId(null);
        result.setStatus(share.getStatus());
        result.setExpireTime(share.getExpireTime());
        return result;
    }

    /** 领取：CAS 占码成功才入账，防止双领。 */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public void acceptTransferShare(Long accepterUserId, String shareCode) {
        ShopPhysicalCouponTransferShare share = requireShareByCode(shareCode);
        releaseIfExpired(share);
        if (!SHARE_STATUS_ENABLE.equals(share.getStatus())) {
            throw new CommonException("转赠码无效或已使用");
        }
        if (Objects.equals(accepterUserId, share.getFromUserId())) {
            throw new CommonException("不能领取自己的转赠");
        }
        queryTemplate(share.getTemplateId());
        // CAS 先占码，再入账，避免双领双加持仓
        if (transferShareMapper.claimUsed(share.getId(), accepterUserId) != 1) {
            throw new CommonException("转赠码无效或已使用");
        }
        share.setStatus(SHARE_STATUS_USED);
        share.setAcceptedUserId(accepterUserId);

        creditHolding(accepterUserId, share.getTemplateId(), share.getQuantity(),
                share.getIssuerUserId(), null, "-1");

        ShopPhysicalCouponTransfer log = new ShopPhysicalCouponTransfer();
        log.setId(IdWorker.getId());
        log.setTenantId("-1");
        log.setFromUserId(share.getFromUserId());
        log.setToUserId(accepterUserId);
        log.setTemplateId(share.getTemplateId());
        log.setQuantity(share.getQuantity());
        log.setIssuerUserId(share.getIssuerUserId());
        log.setRemark("扫码转赠");
        transferMapper.insert(log);

        share.setTransferLogId(log.getId());
        transferShareMapper.updateById(share);

        // 上级=转赠人；已有上级不改；绑失败不回滚持仓
        memberProfileApi.bindIfAbsent(accepterUserId, share.getFromUserId());
    }

    /** 撤销：CAS 改 CANCELLED 成功后退回预占。 */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public void cancelTransferShare(Long fromUserId, String shareCode) {
        ShopPhysicalCouponTransferShare share = requireShareByCode(shareCode);
        if (!Objects.equals(fromUserId, share.getFromUserId())) {
            throw new CommonException("转赠码不存在");
        }
        if (!SHARE_STATUS_ENABLE.equals(share.getStatus())) {
            throw new CommonException("转赠码不可撤销");
        }
        if (transferShareMapper.claimCancelled(share.getId()) != 1) {
            throw new CommonException("转赠码不可撤销");
        }
        share.setStatus(SHARE_STATUS_CANCELLED);
        creditHolding(share.getFromUserId(), share.getTemplateId(), share.getQuantity(),
                share.getIssuerUserId(), null, "-1");
    }

    /** 仅转赠人可取码；过期码先释放再报无效。 */
    @Override
    public ShopPhysicalCouponTransferShareQrcodeResult qrcodeTransferShare(Long userId, String shareCode) {
        ShopPhysicalCouponTransferShare share = requireShareByCode(shareCode);
        if (!Objects.equals(userId, share.getFromUserId()) || !SHARE_STATUS_ENABLE.equals(share.getStatus())) {
            throw new CommonException("转赠码无效");
        }
        releaseIfExpired(share);
        if (!SHARE_STATUS_ENABLE.equals(share.getStatus())) {
            throw new CommonException("转赠码无效或已过期");
        }
        ShopPhysicalCouponTransferShareQrcodeResult result = new ShopPhysicalCouponTransferShareQrcodeResult();
        result.setShareCode(share.getShareCode());
        result.setShareUrl(shareUrl(share.getShareCode()));
        result.setQrImageUrl(null);
        return result;
    }

    /**
     * 核销：仅盟主/服务商；非下线才划转待抽红包额度到核销角色账户。
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public ShopPhysicalCouponRedeem redeem(Long redeemerUserId, ShopPhysicalCouponRedeemParam param) {
        assertRedeemer(redeemerUserId, param.getRedeemerRoleId());
        Long holderUserId = memberProfileApi.resolveToInternalIdLong(String.valueOf(param.getHolderUserId()));
        if (holderUserId == null) {
            throw new CommonException("持券人不存在");
        }
        param.setHolderUserId(holderUserId);
        queryTemplate(param.getTemplateId());
        List<HoldingDebit> debits = debitAcrossHoldings(holderUserId, param.getTemplateId(),
                param.getIssuerUserId(), param.getQuantity());
        ShopPhysicalCouponHolding first = debits.get(0).holding();

        Long issuerUserId = first.getIssuerUserId();
        boolean downline = memberProfileApi.isDownlineOf(issuerUserId, param.getHolderUserId());

        ShopPhysicalCouponRedeem redeem = new ShopPhysicalCouponRedeem();
        redeem.setId(IdWorker.getId());
        redeem.setTenantId(ObjectUtil.defaultIfNull(first.getTenantId(), "-1"));
        redeem.setHolderUserId(param.getHolderUserId());
        redeem.setRedeemerUserId(redeemerUserId);
        redeem.setRedeemerRoleId(param.getRedeemerRoleId());
        redeem.setTemplateId(param.getTemplateId());
        redeem.setQuantity(param.getQuantity());
        redeem.setIssuerUserId(issuerUserId);
        redeem.setOfflineDelivered("Y");
        redeem.setDownlineOfIssuer(downline ? "Y" : "N");
        redeem.setStatus("DONE");
        redeem.setRemark(param.getRemark());
        redeem.setRedPacketTransferred("N");
        redeem.setRedPacketAmount(BigDecimal.ZERO);

        if (!downline) {
            // 下线核销不划红包，避免服务商吃自己体系的待抽额度
            BigDecimal pending = transferPendingRedPacketQuota(param.getHolderUserId(), param.getRedeemerRoleId(), redeem.getId());
            if (pending.compareTo(BigDecimal.ZERO) > 0) {
                redeem.setRedPacketTransferred("Y");
                redeem.setRedPacketAmount(pending);
            }
        }
        redeemMapper.insert(redeem);
        return redeem;
    }

    /**
     * 待抽红包额度 = ACTIVE 签到包 remainBalance 之和；入核销方角色账户；包内额度标记已抽完。
     */
    BigDecimal transferPendingRedPacketQuota(Long holderUserId, Long redeemerRoleId, Long redeemId) {
        BigDecimal totalPending = ObjectUtil.defaultIfNull(
                signInApi.transferPendingRedPacketQuota(holderUserId), BigDecimal.ZERO);
        if (totalPending.compareTo(BigDecimal.ZERO) > 0) {
            financeRoleAccountService.ensureAccount(bizRoleMapper.selectById(redeemerRoleId));
            financeRoleAccountService.creditIfAbsent(redeemerRoleId, totalPending, SCENE_REDEEM_RP,
                    BIZ_TYPE_REDEEM, String.valueOf(redeemId), "实物券核销-非下线待抽红包划转");
        }
        return totalPending;
    }

    /** 核销人必须是角色所属用户，且身份是服务商/盟主/推广员。 */
    private void assertRedeemer(Long redeemerUserId, Long redeemerRoleId) {
        BizRole role = bizRoleMapper.selectById(redeemerRoleId);
        if (role == null || !"active".equalsIgnoreCase(role.getStatus())) {
            throw new CommonException("核销角色不存在或未激活");
        }
        if (!Objects.equals(redeemerUserId, role.getUserId())) {
            throw new CommonException("核销角色不属于当前用户");
        }
        MemberProfileSnapshot ext = memberProfileApi.getSnapshot(redeemerUserId);
        if (ext == null || !REDEEMER_TAGS.contains(ext.getIdentityTag())) {
            throw new CommonException("仅盟主或服务商可核销实物券");
        }
    }

    private ShopPhysicalCouponTransferShare requireShareByCode(String shareCode) {
        if (shareCode == null) {
            throw new CommonException("分享码不能为空");
        }
        ShopPhysicalCouponTransferShare share = transferShareMapper.selectOne(
                new LambdaQueryWrapper<ShopPhysicalCouponTransferShare>()
                        .eq(ShopPhysicalCouponTransferShare::getShareCode, shareCode)
                        .last("LIMIT 1"));
        if (share == null) {
            throw new CommonException("转赠码不存在");
        }
        return share;
    }

    /** ENABLE 且已过期：CAS 标 EXPIRED 成功后再退回预占。 */
    private void releaseIfExpired(ShopPhysicalCouponTransferShare share) {
        if (!SHARE_STATUS_ENABLE.equals(share.getStatus())) {
            return;
        }
        if (share.getExpireTime() == null || !share.getExpireTime().before(new Date())) {
            return;
        }
        if (transferShareMapper.claimExpired(share.getId()) != 1) {
            // 已被领取/撤销，不得退回持仓；刷新内存状态供后续校验
            ShopPhysicalCouponTransferShare latest = transferShareMapper.selectById(share.getId());
            if (latest != null) {
                share.setStatus(latest.getStatus());
            } else {
                share.setStatus(SHARE_STATUS_USED);
            }
            return;
        }
        share.setStatus(SHARE_STATUS_EXPIRED);
        creditHolding(share.getFromUserId(), share.getTemplateId(), share.getQuantity(),
                share.getIssuerUserId(), null, "-1");
    }

    private String shareUrl(String shareCode) {
        return StrUtil.blankToDefault(h5Origin, "") + "/physical-coupon/transfer?code=" + shareCode;
    }

    /** 匿名预览脱敏：尾号 4 位，缺省「转赠人」。 */
    private static String maskFromDisplay(Long fromUserId) {
        if (fromUserId == null) {
            return "转赠人";
        }
        String s = String.valueOf(fromUserId);
        if (s.length() <= 4) {
            return "****";
        }
        return "****" + s.substring(s.length() - 4);
    }

    /** 先默认 SKU，不可售再按 sort 取第一条启用规格。 */
    private ShopProductSku findSellableSku(ShopProduct product) {
        if (product.getDefaultSkuId() != null) {
            ShopProductSku sku = shopProductSkuService.getById(product.getDefaultSkuId());
            if (isSellableSku(sku)) {
                return sku;
            }
        }
        List<ShopProductSku> skus = shopProductSkuService.list(new LambdaQueryWrapper<ShopProductSku>()
                .eq(ShopProductSku::getProductId, product.getId())
                .in(ShopProductSku::getStatus, "ENABLE", "ON")
                .orderByAsc(ShopProductSku::getSortCode)
                .orderByAsc(ShopProductSku::getId));
        return skus == null || skus.isEmpty() ? null : skus.get(0);
    }

    private static boolean isSellableSku(ShopProductSku sku) {
        return sku != null && Set.of("ENABLE", "ON").contains(sku.getStatus());
    }

    /** 展示价优先复购，没有再首单。 */
    private static BigDecimal resolveListPrice(ShopProduct product, ShopProductSku sku) {
        BigDecimal price = ObjectUtil.defaultIfNull(sku.getRepurchasePrice(), sku.getFirstPrice());
        if (price == null) {
            price = ObjectUtil.defaultIfNull(product.getRepurchasePrice(), product.getFirstPrice());
        }
        return price;
    }

    private static Date expireAt(int days) {
        Calendar cal = Calendar.getInstance();
        cal.add(Calendar.DAY_OF_MONTH, Math.max(days, 1));
        return cal.getTime();
    }

    /**
     * 按创建时间 FIFO 跨多条持仓扣减，直到凑齐 qty。
     */
    private List<HoldingDebit> debitAcrossHoldings(Long userId, Long templateId, Long issuerUserId, int qty) {
        if (qty <= 0) {
            throw new CommonException("数量至少为1");
        }
        LambdaQueryWrapper<ShopPhysicalCouponHolding> qw = new LambdaQueryWrapper<ShopPhysicalCouponHolding>()
                .eq(ShopPhysicalCouponHolding::getUserId, userId)
                .eq(ShopPhysicalCouponHolding::getTemplateId, templateId)
                .gt(ShopPhysicalCouponHolding::getQuantity, 0)
                .orderByAsc(ShopPhysicalCouponHolding::getCreateTime);
        if (issuerUserId != null) {
            qw.eq(ShopPhysicalCouponHolding::getIssuerUserId, issuerUserId);
        }
        List<ShopPhysicalCouponHolding> list = holdingMapper.selectList(qw);
        if (list.isEmpty()) {
            throw new CommonException("实物券持仓不存在");
        }
        int available = list.stream().mapToInt(h -> ObjectUtil.defaultIfNull(h.getQuantity(), 0)).sum();
        if (available < qty) {
            throw new CommonException("实物券持仓不足，当前可用：{}", available);
        }
        List<HoldingDebit> debits = new java.util.ArrayList<>();
        int remain = qty;
        for (ShopPhysicalCouponHolding h : list) {
            if (remain <= 0) {
                break;
            }
            int have = ObjectUtil.defaultIfNull(h.getQuantity(), 0);
            if (have <= 0) {
                continue;
            }
            int take = Math.min(have, remain);
            if (holdingMapper.debitQty(h.getId(), take) != 1) {
                throw new CommonException("实物券持仓不足");
            }
            debits.add(new HoldingDebit(h, take));
            remain -= take;
        }
        if (remain > 0) {
            throw new CommonException("实物券持仓不足");
        }
        return debits;
    }

    private record HoldingDebit(ShopPhysicalCouponHolding holding, int qty) {
    }

    /** 同用户+模板+发放人合并一行；没有则新建。 */
    private void creditHolding(Long userId, Long templateId, int qty, Long issuerUserId,
                               Long sourceOrderId, String tenantId) {
        Long issuerKey = (issuerUserId != null ? issuerUserId : userId);
        ShopPhysicalCouponHolding existing = holdingMapper.selectOne(new LambdaQueryWrapper<ShopPhysicalCouponHolding>()
                .eq(ShopPhysicalCouponHolding::getUserId, userId)
                .eq(ShopPhysicalCouponHolding::getTemplateId, templateId)
                .eq(ShopPhysicalCouponHolding::getIssuerUserId, issuerKey)
                .last("LIMIT 1"));
        if (existing != null) {
            holdingMapper.creditQty(existing.getId(), qty);
            return;
        }
        ShopPhysicalCouponHolding holding = new ShopPhysicalCouponHolding();
        holding.setId(IdWorker.getId());
        holding.setTenantId(ObjectUtil.defaultIfNull(tenantId, "-1"));
        holding.setUserId(userId);
        holding.setTemplateId(templateId);
        holding.setQuantity(qty);
        holding.setIssuerUserId(issuerKey);
        holding.setSourceOrderId(sourceOrderId);
        holdingMapper.insert(holding);
    }

    private ShopPhysicalCouponTemplate queryTemplate(Long id) {
        ShopPhysicalCouponTemplate entity = this.getById(id);
        if (ObjectUtil.isEmpty(entity)) {
            throw new CommonException("实物券模板不存在，id值为：{}", id);
        }
        return entity;
    }

    private void fillHoldingNames(List<ShopPhysicalCouponHolding> list) {
        if (list == null || list.isEmpty()) {
            return;
        }
        Set<Long> ids = list.stream().map(ShopPhysicalCouponHolding::getTemplateId).collect(Collectors.toSet());
        Map<Long, ShopPhysicalCouponTemplate> map = this.listByIds(ids).stream()
                .collect(Collectors.toMap(ShopPhysicalCouponTemplate::getId, t -> t, (a, b) -> a));
        for (ShopPhysicalCouponHolding h : list) {
            ShopPhysicalCouponTemplate t = map.get(h.getTemplateId());
            if (t != null) {
                h.setCouponName(t.getCouponName());
                h.setUnit(t.getUnit());
            }
        }
    }

    private void fillHoldingCid(List<ShopPhysicalCouponHolding> list) {
        if (list == null || list.isEmpty()) {
            return;
        }
        List<Long> userIds = list.stream()
                .flatMap(h -> java.util.stream.Stream.of(h.getUserId(), h.getIssuerUserId()))
                .filter(Objects::nonNull)
                .distinct()
                .toList();
        Map<Long, Integer> cidMap = memberProfileApi.mapCidByLongIds(userIds);
        list.forEach(h -> {
            h.setCid(cidMap.get(h.getUserId()));
            h.setIssuerCid(cidMap.get(h.getIssuerUserId()));
        });
    }

    private void fillRedeemCid(List<ShopPhysicalCouponRedeem> list) {
        if (list == null || list.isEmpty()) {
            return;
        }
        List<Long> userIds = list.stream()
                .flatMap(r -> java.util.stream.Stream.of(r.getHolderUserId(), r.getRedeemerUserId(), r.getIssuerUserId()))
                .filter(Objects::nonNull)
                .distinct()
                .toList();
        Map<Long, Integer> cidMap = memberProfileApi.mapCidByLongIds(userIds);
        list.forEach(r -> {
            r.setHolderCid(cidMap.get(r.getHolderUserId()));
            r.setRedeemerCid(cidMap.get(r.getRedeemerUserId()));
            r.setIssuerCid(cidMap.get(r.getIssuerUserId()));
        });
    }

    private void fillTemplateProductNames(List<ShopPhysicalCouponTemplate> list) {
        if (list == null || list.isEmpty()) {
            return;
        }
        Set<Long> productIds = list.stream()
                .map(ShopPhysicalCouponTemplate::getProductId)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());
        if (productIds.isEmpty()) {
            return;
        }
        Map<Long, String> nameMap = shopProductService.listByIds(productIds).stream()
                .collect(Collectors.toMap(ShopProduct::getId, ShopProduct::getProductName, (a, b) -> a));
        for (ShopPhysicalCouponTemplate t : list) {
            if (t.getProductId() != null) {
                t.setProductName(nameMap.get(t.getProductId()));
            }
        }
    }
}
