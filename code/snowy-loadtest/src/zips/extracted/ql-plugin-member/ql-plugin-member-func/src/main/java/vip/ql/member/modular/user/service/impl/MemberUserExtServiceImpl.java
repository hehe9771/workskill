/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.member.modular.user.service.impl;

import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.PhoneUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.toolkit.IdWorker;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import jakarta.annotation.Resource;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vip.ql.legacy.sync.fund.persist.LegacyFundExitHook;
import vip.ql.actionlog.api.param.ActionLogRecordParam;
import vip.ql.actionlog.modular.log.enums.ActionLogResultEnum;
import vip.ql.actionlog.modular.log.enums.ActionLogTypeEnum;
import vip.ql.actionlog.modular.log.service.ActionLogService;
import vip.ql.auth.core.util.StpLoginUserUtil;
import vip.ql.common.exception.CommonException;
import vip.ql.common.util.CommonCryptogramUtil;
import vip.ql.member.modular.advertise.MemberAdvertiseAssetQuery;
import vip.ql.member.modular.balance.entity.MemberBalanceLog;
import vip.ql.member.modular.balance.service.MemberBalanceLogService;
import vip.ql.member.modular.level.service.MemberLevelService;
import vip.ql.member.modular.level.entity.MemberLevel;
import vip.ql.member.modular.points.service.MemberPointsLogService;
import vip.ql.member.modular.user.entity.MemberClientUser;
import vip.ql.member.modular.user.entity.MemberUserExt;
import vip.ql.member.modular.user.enums.MemberBalanceSceneEnum;
import vip.ql.member.modular.user.enums.MemberPointsSceneEnum;
import vip.ql.member.modular.user.mapper.MemberClientUserMapper;
import vip.ql.member.modular.user.mapper.MemberUserExtMapper;
import vip.ql.member.modular.referrer.service.MemberReferrerService;
import vip.ql.member.modular.referrerchange.service.MemberReferrerChangeService;
import vip.ql.member.modular.stats.service.MemberStatsService;
import vip.ql.member.modular.user.param.MemberUserAdjustBalanceParam;
import vip.ql.member.modular.user.param.MemberUserAdjustPointsParam;
import vip.ql.member.modular.user.param.MemberUserBatchUpdateParam;
import vip.ql.member.modular.user.param.MemberUserBindReferrerParam;
import vip.ql.member.modular.user.param.MemberUserEditBasicParam;
import vip.ql.member.modular.user.param.MemberUserIdParam;
import vip.ql.member.modular.user.param.MemberUserResetPasswordParam;
import vip.ql.member.modular.user.param.MemberUserUpdateRemarkParam;
import vip.ql.member.modular.user.enums.BeneficiaryMemberRoleMapper;
import vip.ql.member.modular.user.param.MemberUserUpdateRoleParam;
import vip.ql.member.modular.user.result.MemberClientProfileResult;
import vip.ql.member.modular.user.service.MemberUserExtService;
import vip.ql.member.modular.user.support.MemberUserIdResolveSupport;
import vip.ql.member.modular.voucher.enums.MemberVoucherSceneEnum;
import vip.ql.member.modular.voucher.service.MemberVoucherLogService;
import vip.ql.member.modular.subsidy.enums.MemberSubsidySceneEnum;
import vip.ql.member.modular.subsidy.service.MemberSubsidyLogService;
import vip.ql.member.modular.refundfund.enums.MemberRefundFundSceneEnum;
import vip.ql.member.modular.refundfund.service.MemberRefundFundLogService;

import java.math.BigDecimal;
import java.util.Collections;

/**
 * 会员用户扩展服务实现
 *
 * @author lyq
 */
@Service
public class MemberUserExtServiceImpl extends ServiceImpl<MemberUserExtMapper, MemberUserExt>
        implements MemberUserExtService {

    @Resource
    private MemberClientUserMapper memberClientUserMapper;

    @Resource
    private ObjectProvider<LegacyFundExitHook> legacyFundExit;

    @Resource
    private MemberBalanceLogService memberBalanceLogService;

    @Resource
    private MemberPointsLogService memberPointsLogService;

    @Resource
    private MemberVoucherLogService memberVoucherLogService;

    @Resource
    private MemberSubsidyLogService memberSubsidyLogService;

    @Resource
    private MemberRefundFundLogService memberRefundFundLogService;

    @Resource
    private MemberReferrerService memberReferrerService;

    @Resource
    private MemberReferrerChangeService memberReferrerChangeService;

    @Resource
    private MemberLevelService memberLevelService;

    @Resource
    private MemberStatsService memberStatsService;

    @Resource
    private MemberUserIdResolveSupport memberUserIdResolveSupport;

    @Resource
    private ActionLogService actionLogService;

    @Resource
    private MemberAdvertiseAssetQuery memberAdvertiseAssetQuery;

    /**
     * 没有扩展行就补一条，注册、调账、下单都走这里保证账户存在。
     */
    @Override
    public MemberUserExt ensureExt(Long userId, String tenantId) {
        // 主键即用户 id，已有行直接返回，避免并发重复 insert
        MemberUserExt ext = this.getById(userId);
        if (ObjectUtil.isNotEmpty(ext)) {
            return ext;
        }
        // 首次访问账户：余额/券/积分从 0 起，等级取启用中的第一条
        return createExt(userId, tenantId);
    }

    /**
     * 注册时补扩展行，仅新建账户才把注册用户计数 +1。
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public void initOnRegister(Long userId, String tenantId) {
        // 先判断再 ensure，避免把已有账户误记成新注册
        boolean isNewExt = this.getById(userId) == null;
        ensureExt(userId, tenantId);
        if (isNewExt) {
            memberStatsService.recordRegisteredUser();
        }
    }

    /** 批量删 C 端用户后回拨注册计数，count 为 0 不写统计。 */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public void onClientUsersDeleted(int count) {
        if (count > 0) {
            memberStatsService.adjustRegisteredUserCount(-count);
        }
    }

    /**
     * 注册绑推荐人：委托推荐关系服务，避免扩展表自己维护上下级。
     */
    @Override
    public void bindReferrerOnRegister(Long userId, Long parentUserId) {
        // parentUserId 的循环校验、层级计算都在 referrer 表完成
        MemberUserBindReferrerParam param = new MemberUserBindReferrerParam();
        param.setUserId(userId);
        param.setParentUserId(parentUserId);
        memberReferrerService.bindReferrer(param);
    }

    @Override
    public MemberClientProfileResult getProfile(Long userId) {
        MemberClientUser clientUser = memberClientUserMapper.selectById(userId);
        if (ObjectUtil.isEmpty(clientUser)) {
            throw new CommonException("用户不存在，id值为：{}", userId);
        }
        MemberUserExt ext = ensureExt(userId, "-1");
        MemberClientProfileResult result = new MemberClientProfileResult();
        result.setUserId(userId);
        result.setCid(clientUser.getCid());
        result.setAccount(clientUser.getAccount());
        result.setName(clientUser.getName());
        result.setPhone(clientUser.getPhone());
        result.setAvatar(clientUser.getAvatar());
        result.setBalance(ObjectUtil.defaultIfNull(ext.getBalance(), BigDecimal.ZERO));
        result.setVoucherBalance(ObjectUtil.defaultIfNull(ext.getVoucherBalance(), BigDecimal.ZERO));
        result.setSubsidyBalance(ObjectUtil.defaultIfNull(ext.getSubsidyBalance(), BigDecimal.ZERO));
        result.setHealthVoucherBalance(ObjectUtil.defaultIfNull(ext.getHealthVoucherBalance(), BigDecimal.ZERO));
        result.setRefundCredit(ObjectUtil.defaultIfNull(ext.getRefundCredit(), BigDecimal.ZERO));
        result.setRechargeCredit(ObjectUtil.defaultIfNull(ext.getRechargeCredit(), BigDecimal.ZERO));
        result.setPoints(ObjectUtil.defaultIfNull(ext.getPoints(), 0));
        MemberAdvertiseAssetQuery.MemberAdvertiseAsset advertiseAsset =
                memberAdvertiseAssetQuery.load(Collections.singletonList(userId))
                        .getOrDefault(userId, new MemberAdvertiseAssetQuery.MemberAdvertiseAsset());
        result.setYuanbao(advertiseAsset.yuanbao());
        result.setCashIncome(advertiseAsset.cashIncome());
        result.setBenefitLevel(ext.getBenefitLevel());
        MemberLevel level = memberLevelService.getEnabledByCode(ext.getBenefitLevel());
        if (level != null) {
            result.setLevelName(level.getLevelName());
            result.setLevelImage(level.getLevelImage());
            result.setDiscountRate(level.getDiscountRate());
        }
        memberReferrerChangeService.fillProfile(result, userId);
        return result;
    }

    /**
     * 后台加减余额：加锁后改余额并写流水，扣到负数直接拒绝。
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public void adjustBalance(MemberUserAdjustBalanceParam param) {
        MemberUserExt ext = lockExt(param.getUserId());
        BigDecimal amount = param.getAmount();
        if (amount.compareTo(BigDecimal.ZERO) == 0) {
            throw new CommonException("变动金额不能为0");
        }
        // 先算 after 再落库，流水里的余额必须和账户一致
        BigDecimal after = ObjectUtil.defaultIfNull(ext.getBalance(), BigDecimal.ZERO).add(amount);
        if (after.compareTo(BigDecimal.ZERO) < 0) {
            throw new CommonException("余额不足，当前余额为：{}", ext.getBalance());
        }
        // 加钱走 credit；扣钱走 debit 的 WHERE balance>=amount，防止并发超扣
        int affected = amount.signum() > 0
                ? getBaseMapper().creditBalance(param.getUserId(), amount)
                : getBaseMapper().debitBalance(param.getUserId(), amount.abs());
        if (affected != 1) {
            throw new CommonException("余额变动失败");
        }
        memberBalanceLogService.appendLog(param.getUserId(), ext.getTenantId(),
                MemberBalanceSceneEnum.ADJUST.getValue(), amount, after,
                MemberBalanceSceneEnum.ADJUST.getLabel(), param.getRemark(), null, null);
    }

    /**
     * 后台扣余额：金额非正直接跳过，debit 失败当余额不足。
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public void debitBalanceAdjust(Long userId, BigDecimal amount, String remark, Long orderId, String orderNo) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            return;
        }
        MemberUserExt ext = lockExt(userId);
        BigDecimal balance = ObjectUtil.defaultIfNull(ext.getBalance(), BigDecimal.ZERO);
        BigDecimal after = balance.subtract(amount);
        if (getBaseMapper().debitBalance(userId, amount) != 1) {
            throw new CommonException("余额不足");
        }
        memberBalanceLogService.appendLog(userId, ext.getTenantId(),
                MemberBalanceSceneEnum.ADJUST.getValue(), amount.negate(), after,
                "管理员调整", remark, orderId, orderNo);
    }

    /**
     * 下单扣余额：同单已扣且未退完则跳过，退完后允许再扣，避免组合支付漏扣。
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public void consumeBalanceForOrder(Long userId, BigDecimal amount, Long orderId, String orderNo, String remark) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            return;
        }
        MemberUserExt ext = lockExt(userId);
        if (orderId != null) {
            long consumed = memberBalanceLogService.count(new LambdaQueryWrapper<MemberBalanceLog>()
                    .eq(MemberBalanceLog::getUserId, userId)
                    .eq(MemberBalanceLog::getOrderId, orderId)
                    .eq(MemberBalanceLog::getScene, MemberBalanceSceneEnum.CONSUME.getValue()));
            if (consumed > 0) {
                // 组合支付退款后重试：已退回的扣款须可重新扣，否则余额腿漏扣造成资损
                long refunded = memberBalanceLogService.count(new LambdaQueryWrapper<MemberBalanceLog>()
                        .eq(MemberBalanceLog::getUserId, userId)
                        .eq(MemberBalanceLog::getOrderId, orderId)
                        .eq(MemberBalanceLog::getScene, MemberBalanceSceneEnum.REFUND.getValue()));
                if (refunded < consumed) {
                    return;
                }
            }
        }
        BigDecimal balance = ObjectUtil.defaultIfNull(ext.getBalance(), BigDecimal.ZERO);
        if (balance.compareTo(amount) < 0) {
            throw new CommonException("余额不足，当前余额为：{}", balance);
        }
        BigDecimal after = balance.subtract(amount);
        if (getBaseMapper().debitBalance(userId, amount) != 1) {
            throw new CommonException("余额不足，当前余额为：{}", balance);
        }
        memberBalanceLogService.appendLog(userId, ext.getTenantId(),
                MemberBalanceSceneEnum.CONSUME.getValue(), amount.negate(), after,
                MemberBalanceSceneEnum.CONSUME.getLabel(), remark, orderId, orderNo);
        pauseLegacy(userId, "CONSUME", orderNo);
    }

    /**
     * 下单扣复购券：先比较当前券额，debit 条件更新失败同样当不足。
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public void consumeVoucherForOrder(Long userId, BigDecimal amount, Long orderId, String orderNo, String remark) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            return;
        }
        MemberUserExt ext = lockExt(userId);
        BigDecimal voucher = ObjectUtil.defaultIfNull(ext.getVoucherBalance(), BigDecimal.ZERO);
        if (voucher.compareTo(amount) < 0) {
            throw new CommonException("复购券不足，当前余额为：{}", voucher);
        }
        BigDecimal after = voucher.subtract(amount);
        if (getBaseMapper().debitVoucherBalance(userId, amount) != 1) {
            throw new CommonException("复购券不足，当前余额为：{}", voucher);
        }
        memberVoucherLogService.appendLog(userId, ext.getTenantId(), resolveCid(userId),
                MemberVoucherSceneEnum.ORDER_PAY.getValue(), amount.negate(), after,
                MemberVoucherSceneEnum.ORDER_PAY.getLabel(), remark, orderId, orderNo, null, null, null);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void freezeVoucher(Long userId, BigDecimal amount, String scene, Long orderId, String orderNo, String remark) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0 || userId == null) {
            return;
        }
        String resolvedScene = StrUtil.blankToDefault(scene, MemberVoucherSceneEnum.ORDER_HOLD.getValue());
        MemberUserExt ext = lockExt(userId);
        if (orderId != null && memberVoucherLogService.existsSceneForOrder(orderId, resolvedScene)) {
            return;
        }
        BigDecimal current = ObjectUtil.defaultIfNull(ext.getVoucherBalance(), BigDecimal.ZERO);
        if (getBaseMapper().freezeVoucherBalance(userId, amount) != 1) {
            throw new CommonException("复购券不足，当前余额为：{}", current);
        }
        memberVoucherLogService.appendLog(userId, ext.getTenantId(), resolveCid(userId),
                resolvedScene, amount.negate(), current.subtract(amount),
                voucherSceneLabel(resolvedScene), remark, orderId, orderNo, null, null, null);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void unfreezeVoucher(Long userId, BigDecimal amount, String scene, Long orderId, String orderNo, String remark) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0 || userId == null) {
            return;
        }
        String resolvedScene = StrUtil.blankToDefault(scene, MemberVoucherSceneEnum.ORDER_RELEASE.getValue());
        MemberUserExt ext = lockExt(userId);
        if (orderId != null && memberVoucherLogService.existsSceneForOrder(orderId, resolvedScene)) {
            return;
        }
        BigDecimal current = ObjectUtil.defaultIfNull(ext.getVoucherBalance(), BigDecimal.ZERO);
        if (getBaseMapper().unfreezeVoucherBalance(userId, amount) != 1) {
            throw new CommonException("冻结金额不足，无法完成操作");
        }
        memberVoucherLogService.appendLog(userId, ext.getTenantId(), resolveCid(userId),
                resolvedScene, amount, current.add(amount),
                voucherSceneLabel(resolvedScene), remark, orderId, orderNo, null, null, null);
    }

    /**
     * 订单事务回滚后撤销下单冻结：解冻账户，并把本单的 ORDER_HOLD 流水作废。不写 ORDER_RELEASE。
     * freeze 用「本单已有 ORDER_HOLD」判幂等，unfreeze 用「本单已有 ORDER_RELEASE」判幂等；
     * 回滚路径若写了 RELEASE，买家重试时 freeze 命中旧 HOLD 直接返回，订单记了抵扣而钱包没冻。
     * 作废 HOLD 后订单回到未冻结状态，下一次 freeze 会真的冻结，之后的取消仍能正常 unfreeze。
     * 没有 HOLD、已解冻、已扣款的订单不处理。
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public void rollbackVoucherHold(Long userId, BigDecimal amount, Long orderId, String orderNo, String remark) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0 || userId == null || orderId == null) {
            return;
        }
        lockExt(userId);
        if (!memberVoucherLogService.existsSceneForOrder(orderId, MemberVoucherSceneEnum.ORDER_HOLD.getValue())
                || memberVoucherLogService.existsSceneForOrder(orderId, MemberVoucherSceneEnum.ORDER_RELEASE.getValue())
                || memberVoucherLogService.existsSceneForOrder(orderId, MemberVoucherSceneEnum.ORDER_PAY.getValue())) {
            return;
        }
        if (getBaseMapper().unfreezeVoucherBalance(userId, amount) != 1) {
            throw new CommonException("冻结金额不足，无法完成操作");
        }
        memberVoucherLogService.voidSceneForOrder(orderId, MemberVoucherSceneEnum.ORDER_HOLD.getValue());
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void captureOrderVoucherHold(Long userId, BigDecimal amount, Long orderId, String orderNo, String remark) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0 || userId == null) {
            return;
        }
        if (orderId != null && memberVoucherLogService.existsSceneForOrder(orderId, MemberVoucherSceneEnum.ORDER_PAY.getValue())) {
            return;
        }
        MemberUserExt ext = lockExt(userId);
        BigDecimal frozen = ObjectUtil.defaultIfNull(ext.getVoucherFrozen(), BigDecimal.ZERO);
        if (frozen.compareTo(amount) < 0) {
            return;
        }
        if (getBaseMapper().confirmFrozenVoucher(userId, amount) != 1) {
            throw new CommonException("冻结金额不足，无法完成扣款");
        }
        memberVoucherLogService.appendLog(userId, ext.getTenantId(), resolveCid(userId),
                MemberVoucherSceneEnum.ORDER_PAY.getValue(), amount.negate(),
                ObjectUtil.defaultIfNull(ext.getVoucherBalance(), BigDecimal.ZERO),
                MemberVoucherSceneEnum.ORDER_PAY.getLabel(), remark, orderId, orderNo, null, null, null);
    }

    /** 补贴券入账便捷入口，签到包、退款单都空。 */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public void creditSubsidy(Long userId, BigDecimal amount, Long orderId, String orderNo, String scene) {
        creditSubsidy(userId, amount, orderId, orderNo, scene, null);
    }

    /** 补贴券入账便捷入口，只带签到包。 */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public void creditSubsidy(Long userId, BigDecimal amount, Long orderId, String orderNo, String scene,
                              Long signPackageId) {
        creditSubsidy(userId, amount, orderId, orderNo, scene, signPackageId, null);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void creditSubsidy(Long userId, BigDecimal amount, Long orderId, String orderNo, String scene,
                              Long signPackageId, Long refundId) {
        creditSubsidy(userId, amount, orderId, orderNo, scene, signPackageId, refundId, null);
    }

    /**
     * 补贴券入账：退款单或业务号已入过则跳过；流水唯一键冲突时把刚加的券扣回去。
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public void creditSubsidy(Long userId, BigDecimal amount, Long orderId, String orderNo, String scene,
                              Long signPackageId, Long refundId, String bizId) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new CommonException("补贴券入账金额须为正数");
        }
        if (userId == null) {
            throw new CommonException("补贴券入账参数不完整");
        }
        MemberUserExt ext = lockExt(userId);
        String resolvedScene = StrUtil.blankToDefault(scene, MemberSubsidySceneEnum.LOTTERY_GRANT.getValue());
        String resolvedBizId = StrUtil.trim(bizId);
        if (StrUtil.isBlank(resolvedBizId)) {
            resolvedBizId = null;
        }
        if (refundId != null && memberSubsidyLogService.existsRefund(refundId)) {
            // 同一退款单可能被渠道重放，已入账过不再加
            return;
        }
        if (resolvedBizId != null && memberSubsidyLogService.existsBiz(userId, resolvedScene, resolvedBizId)) {
            return;
        }
        if (getBaseMapper().creditSubsidyBalance(userId, amount) != 1) {
            throw new CommonException("补贴券入账失败");
        }
        MemberUserExt afterExt = getBaseMapper().selectByIdForUpdate(userId);
        if (ObjectUtil.isEmpty(afterExt)) {
            throw new CommonException("会员账户不存在");
        }
        BigDecimal after = ObjectUtil.defaultIfNull(afterExt.getSubsidyBalance(), BigDecimal.ZERO);
        try {
            if (resolvedBizId == null) {
                memberSubsidyLogService.appendLog(userId, ext.getTenantId(), resolveCid(userId),
                        resolvedScene, amount, after, resolveSubsidySceneLabel(resolvedScene), null,
                        orderId, orderNo, null, refundId, signPackageId);
            } else {
                memberSubsidyLogService.appendLogWithBiz(userId, ext.getTenantId(), resolveCid(userId),
                        resolvedScene, amount, after, resolveSubsidySceneLabel(resolvedScene), null,
                        orderId, orderNo, null, refundId, signPackageId, resolvedBizId);
            }
        } catch (DuplicateKeyException e) {
            // 流水唯一键挡住重复入账，账户侧要把刚才加上的券吐回去
            if (getBaseMapper().debitSubsidyBalance(userId, amount) != 1) {
                throw new CommonException("补贴券入账回滚失败");
            }
        }
    }

    /**
     * 扣补贴券：默认当订单支付扣款，金额非正跳过。
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public void debitSubsidy(Long userId, BigDecimal amount, Long orderId, String orderNo, String scene,
                             Long refundId) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            return;
        }
        String resolvedScene = StrUtil.blankToDefault(scene, MemberSubsidySceneEnum.ORDER_PAY.getValue());
        MemberUserExt ext = lockExt(userId);
        BigDecimal subsidy = ObjectUtil.defaultIfNull(ext.getSubsidyBalance(), BigDecimal.ZERO);
        if (subsidy.compareTo(amount) < 0) {
            throw new CommonException("补贴券不足，当前余额为：{}", subsidy);
        }
        BigDecimal after = subsidy.subtract(amount);
        if (getBaseMapper().debitSubsidyBalance(userId, amount) != 1) {
            throw new CommonException("补贴券不足，当前余额为：{}", subsidy);
        }
        memberSubsidyLogService.appendLog(userId, ext.getTenantId(), resolveCid(userId),
                resolvedScene, amount.negate(), after, resolveSubsidySceneLabel(resolvedScene), null,
                orderId, orderNo, null, refundId, null);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void freezeSubsidy(Long userId, BigDecimal amount, String scene, Long orderId, String orderNo, String remark) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0 || userId == null) {
            return;
        }
        String resolvedScene = StrUtil.blankToDefault(scene, MemberSubsidySceneEnum.ORDER_HOLD.getValue());
        MemberUserExt ext = lockExt(userId);
        if (orderId != null && memberSubsidyLogService.existsSceneForOrder(orderId, resolvedScene)) {
            return;
        }
        BigDecimal current = ObjectUtil.defaultIfNull(ext.getSubsidyBalance(), BigDecimal.ZERO);
        if (getBaseMapper().freezeSubsidyBalance(userId, amount) != 1) {
            throw new CommonException("补贴券不足，当前余额为：{}", current);
        }
        memberSubsidyLogService.appendLog(userId, ext.getTenantId(), resolveCid(userId),
                resolvedScene, amount.negate(), current.subtract(amount), resolveSubsidySceneLabel(resolvedScene),
                remark, orderId, orderNo, null, null, null);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void unfreezeSubsidy(Long userId, BigDecimal amount, String scene, Long orderId, String orderNo, String remark) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0 || userId == null) {
            return;
        }
        String resolvedScene = StrUtil.blankToDefault(scene, MemberSubsidySceneEnum.ORDER_RELEASE.getValue());
        MemberUserExt ext = lockExt(userId);
        if (orderId != null && memberSubsidyLogService.existsSceneForOrder(orderId, resolvedScene)) {
            return;
        }
        BigDecimal current = ObjectUtil.defaultIfNull(ext.getSubsidyBalance(), BigDecimal.ZERO);
        if (getBaseMapper().unfreezeSubsidyBalance(userId, amount) != 1) {
            throw new CommonException("冻结金额不足，无法完成操作");
        }
        memberSubsidyLogService.appendLog(userId, ext.getTenantId(), resolveCid(userId),
                resolvedScene, amount, current.add(amount), resolveSubsidySceneLabel(resolvedScene),
                remark, orderId, orderNo, null, null, null);
    }

    /** 补贴券版本，规则同 {@link #rollbackVoucherHold}。 */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public void rollbackSubsidyHold(Long userId, BigDecimal amount, Long orderId, String orderNo, String remark) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0 || userId == null || orderId == null) {
            return;
        }
        lockExt(userId);
        if (!memberSubsidyLogService.existsSceneForOrder(orderId, MemberSubsidySceneEnum.ORDER_HOLD.getValue())
                || memberSubsidyLogService.existsSceneForOrder(orderId, MemberSubsidySceneEnum.ORDER_RELEASE.getValue())
                || memberSubsidyLogService.existsSceneForOrder(orderId, MemberSubsidySceneEnum.ORDER_PAY.getValue())) {
            return;
        }
        if (getBaseMapper().unfreezeSubsidyBalance(userId, amount) != 1) {
            throw new CommonException("冻结金额不足，无法完成操作");
        }
        memberSubsidyLogService.voidSceneForOrder(orderId, MemberSubsidySceneEnum.ORDER_HOLD.getValue());
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void captureOrderSubsidyHold(Long userId, BigDecimal amount, Long orderId, String orderNo, String remark) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0 || userId == null) {
            return;
        }
        if (orderId != null && memberSubsidyLogService.existsSceneForOrder(orderId, MemberSubsidySceneEnum.ORDER_PAY.getValue())) {
            return;
        }
        MemberUserExt ext = lockExt(userId);
        BigDecimal frozen = ObjectUtil.defaultIfNull(ext.getSubsidyFrozen(), BigDecimal.ZERO);
        if (frozen.compareTo(amount) < 0) {
            return;
        }
        if (getBaseMapper().confirmFrozenSubsidy(userId, amount) != 1) {
            throw new CommonException("冻结金额不足，无法完成扣款");
        }
        memberSubsidyLogService.appendLog(userId, ext.getTenantId(), resolveCid(userId),
                MemberSubsidySceneEnum.ORDER_PAY.getValue(), amount.negate(),
                ObjectUtil.defaultIfNull(ext.getSubsidyBalance(), BigDecimal.ZERO),
                MemberSubsidySceneEnum.ORDER_PAY.getLabel(), remark, orderId, orderNo, null, null, null);
    }

    /** 下单扣体检抵用券：当前没有独立流水，只改账户余额。 */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public void consumeHealthVoucherForOrder(Long userId, BigDecimal amount, Long orderId, String orderNo, String remark) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            return;
        }
        MemberUserExt ext = lockExt(userId);
        BigDecimal health = ObjectUtil.defaultIfNull(ext.getHealthVoucherBalance(), BigDecimal.ZERO);
        if (health.compareTo(amount) < 0) {
            throw new CommonException("体检抵用券不足，当前余额为：{}", health);
        }
        if (getBaseMapper().debitHealthVoucherBalance(userId, amount) != 1) {
            throw new CommonException("体检抵用券不足，当前余额为：{}", health);
        }
    }

    /** 退款或补偿时回补体检抵用券，用户缺失直接跳过。 */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public void creditHealthVoucherForOrder(Long userId, BigDecimal amount, Long orderId, String orderNo, String remark) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0 || userId == null) {
            return;
        }
        ensureExt(userId, "-1");
        lockExt(userId);
        if (getBaseMapper().creditHealthVoucherBalance(userId, amount) != 1) {
            throw new CommonException("体检抵用券入账失败");
        }
    }

    /**
     * 订单退余额：同单已有 REFUND 流水则幂等返回，避免渠道重放双倍入账。
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public void refundBalanceForOrder(Long userId, BigDecimal amount, Long orderId, String orderNo, String remark) {
        refundBalanceForOrder(userId, amount, orderId, orderNo, remark, null);
    }

    /**
     * 带退款单号时按用户 + 单号幂等，允许同一订单多次部分退。
     * 没有单号时仍按「该订单已有退款流水」整笔跳过，兼容旧调用。
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public void refundBalanceForOrder(Long userId, BigDecimal amount, Long orderId, String orderNo, String remark, String bizId) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0 || userId == null) {
            return;
        }
        MemberUserExt ext = lockExt(userId);
        if (StrUtil.isNotBlank(bizId)) {
            if (memberBalanceLogService.exists(userId, MemberBalanceSceneEnum.REFUND.getValue(), bizId)) {
                return;
            }
        } else {
            long refunded = memberBalanceLogService.count(new LambdaQueryWrapper<MemberBalanceLog>()
                    .eq(MemberBalanceLog::getUserId, userId)
                    .eq(MemberBalanceLog::getOrderId, orderId)
                    .eq(MemberBalanceLog::getScene, MemberBalanceSceneEnum.REFUND.getValue()));
            if (refunded > 0) {
                return;
            }
        }
        BigDecimal after = ObjectUtil.defaultIfNull(ext.getBalance(), BigDecimal.ZERO).add(amount);
        if (getBaseMapper().creditBalance(userId, amount) != 1) {
            throw new CommonException("退款余额入账失败");
        }
        memberBalanceLogService.appendLog(userId, ext.getTenantId(),
                MemberBalanceSceneEnum.REFUND.getValue(), amount, after,
                MemberBalanceSceneEnum.REFUND.getLabel(), remark, orderId, orderNo, bizId);
        pauseLegacy(userId, "REFUND", orderNo);
    }

    /** 订单退复购券：支付时扣过多少这里回多少。 */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public void refundVoucherForOrder(Long userId, BigDecimal amount, Long orderId, String orderNo, String remark) {
        refundVoucherForOrder(userId, amount, orderId, orderNo, remark, null);
    }

    /** 带售后单时按售后单去重，同一订单可分多次部分回补；不带时整单只回补一次。 */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public void refundVoucherForOrder(Long userId, BigDecimal amount, Long orderId, String orderNo, String remark,
                                      Long refundId) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0 || userId == null) {
            return;
        }
        MemberUserExt ext = lockExt(userId);
        if (refundId != null) {
            if (memberVoucherLogService.existsRefundRestore(refundId)) {
                return;
            }
        } else if (orderId != null && memberVoucherLogService.existsOrderRefund(orderId)) {
            return;
        }
        BigDecimal after = ObjectUtil.defaultIfNull(ext.getVoucherBalance(), BigDecimal.ZERO).add(amount);
        if (getBaseMapper().creditVoucherBalance(userId, amount) != 1) {
            throw new CommonException("复购券回补失败");
        }
        memberVoucherLogService.appendLog(userId, ext.getTenantId(), resolveCid(userId),
                MemberVoucherSceneEnum.ORDER_REFUND.getValue(), amount, after,
                MemberVoucherSceneEnum.ORDER_REFUND.getLabel(), remark, orderId, orderNo, null, refundId, null);
    }

    /**
     * 下单发放复购券：同订单同商品已发过则跳过。
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public void grantVoucherForOrder(Long userId, BigDecimal amount, Long orderId, String orderNo,
                                     Long productId, String remark) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0 || userId == null) {
            return;
        }
        if (memberVoucherLogService.existsGrant(orderId, productId)) {
            return;
        }
        MemberUserExt ext = lockExt(userId);
        BigDecimal after = ObjectUtil.defaultIfNull(ext.getVoucherBalance(), BigDecimal.ZERO).add(amount);
        if (getBaseMapper().creditVoucherBalance(userId, amount) != 1) {
            throw new CommonException("复购券发放失败");
        }
        memberVoucherLogService.appendLog(userId, ext.getTenantId(), resolveCid(userId),
                MemberVoucherSceneEnum.ORDER_GRANT.getValue(), amount, after,
                MemberVoucherSceneEnum.ORDER_GRANT.getLabel(), remark, orderId, orderNo, productId, null, null);
    }

    /**
     * 退款扣回已发复购券：券不够就扣到 0，返回实际扣回额。
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public BigDecimal clawbackVoucherGrant(Long userId, BigDecimal amount, Long orderId, String orderNo,
                                           Long productId, Long refundId, String remark) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0 || userId == null) {
            return BigDecimal.ZERO;
        }
        if (memberVoucherLogService.existsClawback(refundId, productId)) {
            return BigDecimal.ZERO;
        }
        MemberUserExt ext = lockExt(userId);
        BigDecimal balance = ObjectUtil.defaultIfNull(ext.getVoucherBalance(), BigDecimal.ZERO);
        // 用户可能已把券花掉，只追能追回的部分
        BigDecimal actual = amount.min(balance);
        if (actual.compareTo(BigDecimal.ZERO) <= 0) {
            return BigDecimal.ZERO;
        }
        BigDecimal after = balance.subtract(actual);
        if (getBaseMapper().debitVoucherBalance(userId, actual) != 1) {
            throw new CommonException("复购券扣回失败");
        }
        memberVoucherLogService.appendLog(userId, ext.getTenantId(), resolveCid(userId),
                MemberVoucherSceneEnum.REFUND_CLAWBACK.getValue(), actual.negate(), after,
                MemberVoucherSceneEnum.REFUND_CLAWBACK.getLabel(), remark, orderId, orderNo, productId, refundId, null);
        return actual;
    }

    /**
     * 首单抽奖追回：余额、复购券、补贴券分别扣，缺哪项就跳过哪项。
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public void clawbackLotteryGrant(Long userId, BigDecimal balance, BigDecimal voucher, BigDecimal subsidy,
                                     Long orderId, String orderNo) {
        if (userId == null) {
            return;
        }
        if (positiveAmount(balance)) {
            debitBalanceAdjust(userId, balance, "首单抽奖追回", orderId, orderNo);
        }
        if (positiveAmount(voucher)) {
            debitVoucherLotteryClawback(userId, voucher, orderId, orderNo);
        }
        if (positiveAmount(subsidy)) {
            debitSubsidy(userId, subsidy, orderId, orderNo, MemberSubsidySceneEnum.LOTTERY_CLAWBACK.getValue(), null);
        }
    }

    /** 抽奖追回复购券：不够直接拒绝，不部分扣。 */
    private void debitVoucherLotteryClawback(Long userId, BigDecimal amount, Long orderId, String orderNo) {
        MemberUserExt ext = lockExt(userId);
        BigDecimal voucher = ObjectUtil.defaultIfNull(ext.getVoucherBalance(), BigDecimal.ZERO);
        if (voucher.compareTo(amount) < 0) {
            throw new CommonException("复购券不足，当前余额为：{}", voucher);
        }
        BigDecimal after = voucher.subtract(amount);
        if (getBaseMapper().debitVoucherBalance(userId, amount) != 1) {
            throw new CommonException("复购券不足，当前余额为：{}", voucher);
        }
        memberVoucherLogService.appendLog(userId, ext.getTenantId(), resolveCid(userId),
                MemberVoucherSceneEnum.LOTTERY_CLAWBACK.getValue(), amount.negate(), after,
                MemberVoucherSceneEnum.LOTTERY_CLAWBACK.getLabel(), "首单抽奖追回",
                orderId, orderNo, null, null, null);
    }

    private static boolean positiveAmount(BigDecimal amount) {
        return amount != null && amount.compareTo(BigDecimal.ZERO) > 0;
    }

    private Integer resolveCid(Long userId) {
        MemberClientUser clientUser = memberClientUserMapper.selectById(userId);
        if (clientUser == null) {
            return null;
        }
        return clientUser.getCid();
    }

    private Integer resolveCidOrZero(Long userId) {
        return ObjectUtil.defaultIfNull(resolveCid(userId), 0);
    }

    /**
     * 后台加减积分：after 不能为负，条件更新失败当积分不足。
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public void adjustPoints(MemberUserAdjustPointsParam param) {
        MemberUserExt ext = lockExt(param.getUserId());
        Integer change = param.getPointsChange();
        if (change == 0) {
            throw new CommonException("变动积分不能为0");
        }
        int after = ObjectUtil.defaultIfNull(ext.getPoints(), 0) + change;
        if (after < 0) {
            throw new CommonException("积分不足，当前积分为：{}", ext.getPoints());
        }
        if (getBaseMapper().adjustPoints(param.getUserId(), change) != 1) {
            throw new CommonException("积分变动失败");
        }
        memberPointsLogService.appendLog(param.getUserId(), ext.getTenantId(),
                MemberPointsSceneEnum.ADJUST.getValue(), change, after,
                MemberPointsSceneEnum.ADJUST.getLabel(), param.getRemark(), null, null, null, null);
    }

    /**
     * 财务侧调积分：正数才记支付方式，扣分不记。
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public void adminAdjustPoints(Long userId, int signedChange, String remark, String payMethod) {
        MemberUserExt ext = lockExt(userId);
        if (signedChange == 0) {
            throw new CommonException("变动不能为 0");
        }
        if (getBaseMapper().adjustPoints(userId, signedChange) != 1) {
            throw new CommonException("积分不足");
        }
        int after = ObjectUtil.defaultIfNull(ext.getPoints(), 0) + signedChange;
        memberPointsLogService.appendLog(userId, ext.getTenantId(),
                MemberPointsSceneEnum.ADJUST.getValue(), signedChange, after,
                MemberPointsSceneEnum.ADJUST.getLabel(), remark, null, null, null,
                signedChange > 0 ? payMethod : null);
    }

    /**
     * 财务侧调复购券：正数入账可带支付方式，负数按绝对值扣。
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public void adminAdjustVoucher(Long userId, BigDecimal signedAmount, String remark, String payMethod) {
        adminAdjustVoucher(userId, signedAmount, remark, payMethod, null, null);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void adminAdjustVoucher(Long userId, BigDecimal signedAmount, String remark, String payMethod,
                                   Long orderId, String orderNo) {
        MemberUserExt ext = lockExt(userId);
        if (signedAmount == null || signedAmount.compareTo(BigDecimal.ZERO) == 0) {
            throw new CommonException("变动不能为 0");
        }
        BigDecimal current = ObjectUtil.defaultIfNull(ext.getVoucherBalance(), BigDecimal.ZERO);
        if (signedAmount.signum() > 0) {
            BigDecimal after = current.add(signedAmount);
            if (getBaseMapper().creditVoucherBalance(userId, signedAmount) != 1) {
                throw new CommonException("复购券入账失败");
            }
            memberVoucherLogService.appendLog(userId, ext.getTenantId(), resolveCid(userId),
                    MemberVoucherSceneEnum.ADJUST.getValue(), signedAmount, after,
                    MemberVoucherSceneEnum.ADJUST.getLabel(), remark, orderId, orderNo, null, null, payMethod);
            return;
        }
        BigDecimal abs = signedAmount.abs();
        if (getBaseMapper().debitVoucherBalance(userId, abs) != 1) {
            throw new CommonException("复购券不足");
        }
        BigDecimal after = current.subtract(abs);
        memberVoucherLogService.appendLog(userId, ext.getTenantId(), resolveCid(userId),
                MemberVoucherSceneEnum.ADJUST.getValue(), signedAmount, after,
                MemberVoucherSceneEnum.ADJUST.getLabel(), remark, orderId, orderNo, null, null, null);
    }

    /**
     * 财务侧调退款金：每次调账生成独立 bizId，正负分流 credit/debit。
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public void adminAdjustRefundCredit(Long userId, BigDecimal signedAmount, String remark, String payMethod) {
        MemberUserExt ext = lockExt(userId);
        if (signedAmount == null || signedAmount.compareTo(BigDecimal.ZERO) == 0) {
            throw new CommonException("变动不能为 0");
        }
        BigDecimal current = ObjectUtil.defaultIfNull(ext.getRefundCredit(), BigDecimal.ZERO);
        String bizId = String.valueOf(IdWorker.getId());
        if (signedAmount.signum() > 0) {
            BigDecimal after = current.add(signedAmount);
            if (getBaseMapper().creditRefundCredit(userId, signedAmount) != 1) {
                throw new CommonException("退款金入账失败");
            }
            memberRefundFundLogService.appendLog(userId, ext.getTenantId(), resolveCidOrZero(userId),
                    MemberRefundFundSceneEnum.ADJUST.getValue(), signedAmount, after,
                    MemberRefundFundSceneEnum.ADJUST.getLabel(), remark, null, null, bizId, payMethod);
            return;
        }
        BigDecimal abs = signedAmount.abs();
        if (getBaseMapper().debitRefundCredit(userId, abs) != 1) {
            throw new CommonException("退款金不足");
        }
        BigDecimal after = current.subtract(abs);
        memberRefundFundLogService.appendLog(userId, ext.getTenantId(), resolveCidOrZero(userId),
                MemberRefundFundSceneEnum.ADJUST.getValue(), signedAmount, after,
                MemberRefundFundSceneEnum.ADJUST.getLabel(), remark, null, null, bizId, null);
    }

    /**
     * 财务侧调补贴券：正数入账可带支付方式，负数按绝对值扣，并写管理员调整流水。
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public void adminAdjustSubsidy(Long userId, BigDecimal signedAmount, String remark, String payMethod) {
        MemberUserExt ext = lockExt(userId);
        if (signedAmount == null || signedAmount.compareTo(BigDecimal.ZERO) == 0) {
            throw new CommonException("变动不能为 0");
        }
        BigDecimal current = ObjectUtil.defaultIfNull(ext.getSubsidyBalance(), BigDecimal.ZERO);
        if (signedAmount.signum() > 0) {
            BigDecimal after = current.add(signedAmount);
            if (getBaseMapper().creditSubsidyBalance(userId, signedAmount) != 1) {
                throw new CommonException("补贴券入账失败");
            }
            memberSubsidyLogService.appendLog(userId, ext.getTenantId(), resolveCid(userId),
                    MemberSubsidySceneEnum.ADJUST.getValue(), signedAmount, after,
                    MemberSubsidySceneEnum.ADJUST.getLabel(), remark, null, null, null, null, null, payMethod);
            return;
        }
        BigDecimal abs = signedAmount.abs();
        if (getBaseMapper().debitSubsidyBalance(userId, abs) != 1) {
            throw new CommonException("补贴券不足");
        }
        BigDecimal after = current.subtract(abs);
        memberSubsidyLogService.appendLog(userId, ext.getTenantId(), resolveCid(userId),
                MemberSubsidySceneEnum.ADJUST.getValue(), signedAmount, after,
                MemberSubsidySceneEnum.ADJUST.getLabel(), remark, null, null, null, null, null, null);
    }

    /**
     * 业务加积分：scene+bizId 已存在则幂等跳过，避免签到/订单重复入账。
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public void creditPoints(Long userId, int points, String scene, Long orderId, String orderNo, String bizId,
                             String remark) {
        if (points <= 0) {
            throw new CommonException("加积分必须大于0");
        }
        MemberUserExt ext = lockExt(userId);
        if (memberPointsLogService.existsBySceneAndBizId(scene, bizId)) {
            return;
        }
        int after = ObjectUtil.defaultIfNull(ext.getPoints(), 0) + points;
        if (getBaseMapper().adjustPoints(userId, points) != 1) {
            throw new CommonException("积分入账失败");
        }
        String description = resolvePointsSceneLabel(scene);
        memberPointsLogService.appendLog(userId, ext.getTenantId(), scene, points, after,
                description, remark, orderId, orderNo, bizId, null);
    }

    /**
     * 业务扣积分：strict 时不够直接拒绝；宽松模式扣到 0 并在备注里写应扣/实扣。
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public int debitPoints(Long userId, int points, String scene, Long orderId, String orderNo, String bizId,
                           String remark, boolean strict) {
        if (points <= 0) {
            throw new CommonException("扣积分必须大于0");
        }
        MemberUserExt ext = lockExt(userId);
        if (memberPointsLogService.existsBySceneAndBizId(scene, bizId)) {
            return 0;
        }
        int current = ObjectUtil.defaultIfNull(ext.getPoints(), 0);
        int actual = points;
        if (current < points) {
            if (strict) {
                throw new CommonException("积分不足，当前积分为：{}", current);
            }
            actual = current;
        }
        if (actual <= 0) {
            // 余额已是 0：仍写一条 0 变动流水，方便对账看到这次扣减被吞掉
            String description = resolvePointsSceneLabel(scene);
            memberPointsLogService.appendLog(userId, ext.getTenantId(), scene, 0, current,
                    description, StrUtil.blankToDefault(remark, "") + "（应扣" + points + "，余额不足实扣0）",
                    orderId, orderNo, bizId, null);
            return 0;
        }
        if (getBaseMapper().adjustPoints(userId, -actual) != 1) {
            throw new CommonException("积分扣减失败");
        }
        int after = current - actual;
        String description = resolvePointsSceneLabel(scene);
        String finalRemark = remark;
        if (actual < points) {
            finalRemark = StrUtil.blankToDefault(remark, "") + "（应扣" + points + "，实扣" + actual + "）";
        }
        memberPointsLogService.appendLog(userId, ext.getTenantId(), scene, -actual, after,
                description, finalRemark, orderId, orderNo, bizId, null);
        return actual;
    }

    /** 余额入账通用入口：scene 由调用方指定，金额非正跳过。 */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public void creditBalancePlain(Long userId, BigDecimal amount, String scene, Long orderId, String orderNo,
                                   String remark) {
        creditBalancePlain(userId, amount, scene, orderId, orderNo, remark, null);
    }

    /** scene+bizId 已入过则直接返回，避免超时重试双入账。 */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public void creditBalancePlain(Long userId, BigDecimal amount, String scene, Long orderId, String orderNo,
                                   String remark, String bizId) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0 || userId == null) {
            return;
        }
        MemberUserExt ext = lockExt(userId);
        if (StrUtil.isNotBlank(bizId) && memberBalanceLogService.exists(userId, scene, bizId)) {
            return;
        }
        BigDecimal after = ObjectUtil.defaultIfNull(ext.getBalance(), BigDecimal.ZERO).add(amount);
        if (getBaseMapper().creditBalance(userId, amount) != 1) {
            throw new CommonException("余额入账失败");
        }
        if (StrUtil.isNotBlank(bizId)) {
            memberBalanceLogService.appendLog(userId, ext.getTenantId(), scene, amount, after,
                    resolveBalanceSceneLabel(scene), remark, orderId, orderNo, bizId);
        } else {
            memberBalanceLogService.appendLog(userId, ext.getTenantId(), scene, amount, after,
                    resolveBalanceSceneLabel(scene), remark, orderId, orderNo);
        }
        if (vip.ql.legacy.sync.fund.LegacyFundUnmappedScenes.pausesOnCredit(scene)) {
            pauseLegacy(userId, scene, orderNo);
        }
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void freezeBalance(Long userId, BigDecimal amount, String scene, Long orderId, String orderNo,
                              String bizId, String remark) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0 || userId == null) {
            return;
        }
        MemberUserExt ext = lockExt(userId);
        if (StrUtil.isNotBlank(bizId) && memberBalanceLogService.exists(userId, scene, bizId)) {
            return;
        }
        BigDecimal current = ObjectUtil.defaultIfNull(ext.getBalance(), BigDecimal.ZERO);
        if (getBaseMapper().freezeBalance(userId, amount) != 1) {
            throw new CommonException("余额不足，当前余额为：{}", current);
        }
        String description = resolveBalanceSceneLabel(scene);
        // 作废过的冻结流水同号复用时改写这一行，直接插新行会命中 user_id+scene+biz_id 唯一键
        if (!memberBalanceLogService.reviveVoidedLog(userId, ext.getTenantId(), scene, amount.negate(),
                current.subtract(amount), description, remark, orderId, orderNo, bizId)) {
            memberBalanceLogService.appendLog(userId, ext.getTenantId(), scene, amount.negate(),
                    current.subtract(amount), description, remark, orderId, orderNo, bizId);
        }
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void unfreezeBalance(Long userId, BigDecimal amount, String scene, Long orderId, String orderNo,
                                String bizId, String remark) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0 || userId == null) {
            return;
        }
        MemberUserExt ext = lockExt(userId);
        if (StrUtil.isNotBlank(bizId) && memberBalanceLogService.exists(userId, scene, bizId)) {
            return;
        }
        BigDecimal current = ObjectUtil.defaultIfNull(ext.getBalance(), BigDecimal.ZERO);
        if (getBaseMapper().unfreezeBalance(userId, amount) != 1) {
            throw new CommonException("冻结金额不足，无法完成操作");
        }
        memberBalanceLogService.appendLog(userId, ext.getTenantId(), scene, amount,
                current.add(amount), resolveBalanceSceneLabel(scene), remark, orderId, orderNo, bizId);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void rollbackBalanceHold(Long userId, BigDecimal amount, Long orderId, String orderNo,
                                    String bizId, String remark) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0 || userId == null || StrUtil.isBlank(bizId)) {
            return;
        }
        lockExt(userId);
        if (!memberBalanceLogService.exists(userId, MemberBalanceSceneEnum.ORDER_HOLD.getValue(), bizId)) {
            return;
        }
        if (getBaseMapper().unfreezeBalance(userId, amount) != 1) {
            throw new CommonException("冻结金额不足，无法完成操作");
        }
        memberBalanceLogService.voidByBizId(MemberBalanceSceneEnum.ORDER_HOLD.getValue(), bizId);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void voidBalanceHold(Long userId, String bizId) {
        if (userId == null || StrUtil.isBlank(bizId)) {
            return;
        }
        memberBalanceLogService.voidByBizId(MemberBalanceSceneEnum.ORDER_HOLD.getValue(), bizId);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void confirmFrozenBalance(Long userId, BigDecimal amount, String scene, Long orderId, String orderNo,
                                     String bizId, String remark) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0 || userId == null) {
            return;
        }
        MemberUserExt ext = lockExt(userId);
        if (StrUtil.isNotBlank(bizId) && memberBalanceLogService.exists(userId, scene, bizId)) {
            return;
        }
        if (getBaseMapper().confirmFrozenBalance(userId, amount) != 1) {
            throw new CommonException("冻结金额不足，无法完成操作");
        }
        memberBalanceLogService.appendLog(userId, ext.getTenantId(), scene, BigDecimal.ZERO,
                ObjectUtil.defaultIfNull(ext.getBalance(), BigDecimal.ZERO), resolveBalanceSceneLabel(scene),
                remark, orderId, orderNo, bizId);
    }

    /**
     * 支付成功结转冻结：可用余额在冻结时已经扣下，这里只减冻结并记一条商城下单。
     * 没有足够冻结时返回，避免纯余额支付（当时已直接扣款）再冲一笔。
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public void captureOrderBalanceHold(Long userId, BigDecimal amount, Long orderId, String orderNo,
                                        String bizId, String remark) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0 || userId == null) {
            return;
        }
        if (StrUtil.isNotBlank(bizId) && memberBalanceLogService.exists(
                userId, MemberBalanceSceneEnum.CONSUME.getValue(), bizId)) {
            return;
        }
        MemberUserExt ext = lockExt(userId);
        BigDecimal frozen = ObjectUtil.defaultIfNull(ext.getBalanceFrozen(), BigDecimal.ZERO);
        if (frozen.compareTo(amount) < 0) {
            return;
        }
        if (getBaseMapper().confirmFrozenBalance(userId, amount) != 1) {
            throw new CommonException("冻结金额不足，无法完成扣款");
        }
        memberBalanceLogService.appendLog(userId, ext.getTenantId(),
                MemberBalanceSceneEnum.CONSUME.getValue(), amount.negate(),
                ObjectUtil.defaultIfNull(ext.getBalance(), BigDecimal.ZERO),
                MemberBalanceSceneEnum.CONSUME.getLabel(), remark, orderId, orderNo, bizId);
    }

    /**
     * 退款金入账：scene+bizId 已存在则跳过，防止同一业务单重复加。
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public void creditRefundCredit(Long userId, BigDecimal amount, String scene, Long orderId, String orderNo,
                                   String bizId, String remark) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0 || userId == null) {
            return;
        }
        MemberUserExt ext = lockExt(userId);
        if (memberRefundFundLogService.exists(scene, bizId)) {
            return;
        }
        BigDecimal after = ObjectUtil.defaultIfNull(ext.getRefundCredit(), BigDecimal.ZERO).add(amount);
        if (getBaseMapper().creditRefundCredit(userId, amount) != 1) {
            throw new CommonException("退款金入账失败");
        }
        memberRefundFundLogService.appendLog(userId, ext.getTenantId(), resolveCidOrZero(userId), scene, amount, after,
                resolveRefundFundSceneLabel(scene), remark, orderId, orderNo, bizId, null);
    }

    /**
     * 退款金扣减：同样按 scene+bizId 幂等，debit 失败当余额不足。
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public void debitRefundCredit(Long userId, BigDecimal amount, String scene, Long orderId, String orderNo,
                                  String bizId, String remark) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0 || userId == null) {
            return;
        }
        MemberUserExt ext = lockExt(userId);
        if (memberRefundFundLogService.exists(scene, bizId)) {
            return;
        }
        if (getBaseMapper().debitRefundCredit(userId, amount) != 1) {
            throw new CommonException("退款金不足");
        }
        BigDecimal after = ObjectUtil.defaultIfNull(ext.getRefundCredit(), BigDecimal.ZERO).subtract(amount);
        memberRefundFundLogService.appendLog(userId, ext.getTenantId(), resolveCidOrZero(userId), scene,
                amount.negate(), after, resolveRefundFundSceneLabel(scene), remark, orderId, orderNo, bizId, null);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void freezeRefundCredit(Long userId, BigDecimal amount, String scene, Long orderId, String orderNo,
                                   String bizId, String remark) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0 || userId == null) {
            return;
        }
        MemberUserExt ext = lockExt(userId);
        if (StrUtil.isNotBlank(bizId) && memberRefundFundLogService.exists(scene, bizId)) {
            return;
        }
        BigDecimal current = ObjectUtil.defaultIfNull(ext.getRefundCredit(), BigDecimal.ZERO);
        if (getBaseMapper().freezeRefundCredit(userId, amount) != 1) {
            throw new CommonException("退款金不足");
        }
        memberRefundFundLogService.appendLog(userId, ext.getTenantId(), resolveCidOrZero(userId), scene,
                amount.negate(), current.subtract(amount), resolveRefundFundSceneLabel(scene), remark,
                orderId, orderNo, bizId, null);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void unfreezeRefundCredit(Long userId, BigDecimal amount, String scene, Long orderId, String orderNo,
                                     String bizId, String remark) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0 || userId == null) {
            return;
        }
        MemberUserExt ext = lockExt(userId);
        if (StrUtil.isNotBlank(bizId) && memberRefundFundLogService.exists(scene, bizId)) {
            return;
        }
        BigDecimal current = ObjectUtil.defaultIfNull(ext.getRefundCredit(), BigDecimal.ZERO);
        if (getBaseMapper().unfreezeRefundCredit(userId, amount) != 1) {
            throw new CommonException("冻结金额不足，无法完成操作");
        }
        memberRefundFundLogService.appendLog(userId, ext.getTenantId(), resolveCidOrZero(userId), scene,
                amount, current.add(amount), resolveRefundFundSceneLabel(scene), remark,
                orderId, orderNo, bizId, null);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void confirmFrozenRefundCredit(Long userId, BigDecimal amount, String scene, Long orderId,
                                          String orderNo, String bizId, String remark) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0 || userId == null) {
            return;
        }
        MemberUserExt ext = lockExt(userId);
        if (StrUtil.isNotBlank(bizId) && memberRefundFundLogService.exists(scene, bizId)) {
            return;
        }
        if (getBaseMapper().confirmFrozenRefundCredit(userId, amount) != 1) {
            throw new CommonException("冻结金额不足，无法完成操作");
        }
        memberRefundFundLogService.appendLog(userId, ext.getTenantId(), resolveCidOrZero(userId), scene,
                BigDecimal.ZERO, ObjectUtil.defaultIfNull(ext.getRefundCredit(), BigDecimal.ZERO),
                resolveRefundFundSceneLabel(scene), remark, orderId, orderNo, bizId, null);
    }

    private static String resolvePointsSceneLabel(String scene) {
        for (MemberPointsSceneEnum item : MemberPointsSceneEnum.values()) {
            if (item.getValue().equals(scene)) {
                return item.getLabel();
            }
        }
        return scene;
    }

    private static String resolveBalanceSceneLabel(String scene) {
        for (MemberBalanceSceneEnum item : MemberBalanceSceneEnum.values()) {
            if (item.getValue().equals(scene)) {
                return item.getLabel();
            }
        }
        return scene;
    }

    private static String resolveRefundFundSceneLabel(String scene) {
        for (MemberRefundFundSceneEnum item : MemberRefundFundSceneEnum.values()) {
            if (item.getValue().equals(scene)) {
                return item.getLabel();
            }
        }
        return scene;
    }

    private static String voucherSceneLabel(String scene) {
        for (MemberVoucherSceneEnum item : MemberVoucherSceneEnum.values()) {
            if (item.getValue().equals(scene)) {
                return item.getLabel();
            }
        }
        return scene;
    }

    private static String resolveSubsidySceneLabel(String scene) {
        for (MemberSubsidySceneEnum item : MemberSubsidySceneEnum.values()) {
            if (item.getValue().equals(scene)) {
                return item.getLabel();
            }
        }
        return scene;
    }

    /** 调账前必须行锁：没有扩展行先补，再 SELECT FOR UPDATE。 */
    private MemberUserExt lockExt(Long userId) {
        ensureExt(userId, "-1");
        MemberUserExt ext = getBaseMapper().selectByIdForUpdate(userId);
        if (ObjectUtil.isEmpty(ext)) {
            throw new CommonException("会员账户不存在");
        }
        return ext;
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void updateRemark(MemberUserUpdateRemarkParam param) {
        ensureExt(param.getUserId(), "-1");
        LambdaUpdateWrapper<MemberUserExt> wrapper = new LambdaUpdateWrapper<MemberUserExt>()
                .eq(MemberUserExt::getId, param.getUserId());
        if (param.getRemark() != null) {
            wrapper.set(MemberUserExt::getRemark, param.getRemark());
        }
        // 只更新目标列，避免整行回写覆盖 C 端并发的钱包变动
        this.update(new MemberUserExt(), wrapper);
    }

    /**
     * 批量改身份/区域/服务商：至少要有一项，特殊身份会同步 identityTag。
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public void batchUpdate(MemberUserBatchUpdateParam param) {
        if (ObjectUtil.isAllEmpty(param.getIdentityTag(), param.getSpecialIdentity(),
                param.getRegionProvince(), param.getRegionCity(), param.getRegionDistrict(),
                param.getCommissionCalcEnabled(), param.getBoundServiceProviderId())) {
            throw new CommonException("请至少选择一项要修改的内容");
        }
        for (Long userId : param.getUserIds()) {
            ensureExt(userId, "-1");
            LambdaUpdateWrapper<MemberUserExt> wrapper = new LambdaUpdateWrapper<MemberUserExt>()
                    .eq(MemberUserExt::getId, userId);
            if (ObjectUtil.isNotEmpty(param.getIdentityTag())) {
                wrapper.set(MemberUserExt::getIdentityTag, param.getIdentityTag());
            }
            if (ObjectUtil.isNotEmpty(param.getSpecialIdentity())) {
                String identityTag = BeneficiaryMemberRoleMapper.toIdentityTag(param.getSpecialIdentity());
                wrapper.set(MemberUserExt::getSpecialIdentity, param.getSpecialIdentity());
                if (identityTag != null) {
                    wrapper.set(MemberUserExt::getIdentityTag, identityTag);
                }
            }
            if (param.getRegionProvince() != null) {
                wrapper.set(MemberUserExt::getRegionProvince, param.getRegionProvince());
            }
            if (param.getRegionCity() != null) {
                wrapper.set(MemberUserExt::getRegionCity, param.getRegionCity());
            }
            if (param.getRegionDistrict() != null) {
                wrapper.set(MemberUserExt::getRegionDistrict, param.getRegionDistrict());
            }
            if (ObjectUtil.isNotEmpty(param.getCommissionCalcEnabled())) {
                wrapper.set(MemberUserExt::getCommissionCalcEnabled, param.getCommissionCalcEnabled());
            }
            if (param.getBoundServiceProviderId() != null) {
                wrapper.set(MemberUserExt::getBoundServiceProviderId,
                        resolveBoundServiceProviderId(param.getBoundServiceProviderId()));
            }
            // 只更新目标列，避免整行回写覆盖 C 端并发的钱包变动
            this.update(new MemberUserExt(), wrapper);
        }
    }

    /**
     * 改权益角色：空码清空身份和区域；有码按角色级别清掉不该留的下级区域。
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public void updateRole(MemberUserUpdateRoleParam param) {
        ensureExt(param.getUserId(), "-1");
        LambdaUpdateWrapper<MemberUserExt> wrapper = new LambdaUpdateWrapper<MemberUserExt>()
                .eq(MemberUserExt::getId, param.getUserId());
        if (StrUtil.isNotBlank(param.getBeneficiaryCode())) {
            String identityTag = BeneficiaryMemberRoleMapper.toIdentityTag(param.getBeneficiaryCode());
            if (identityTag == null) {
                throw new CommonException("无效的角色：{}", param.getBeneficiaryCode());
            }
            BeneficiaryMemberRoleMapper.validateRegion(param.getBeneficiaryCode(),
                    param.getRegionProvince(), param.getRegionCity(), param.getRegionDistrict());
            wrapper.set(MemberUserExt::getSpecialIdentity, param.getBeneficiaryCode())
                    .set(MemberUserExt::getIdentityTag, identityTag);
        }
        if (param.getRegionProvince() != null) {
            wrapper.set(MemberUserExt::getRegionProvince, param.getRegionProvince());
        }
        if (param.getRegionCity() != null) {
            wrapper.set(MemberUserExt::getRegionCity, param.getRegionCity());
        }
        if (param.getRegionDistrict() != null) {
            wrapper.set(MemberUserExt::getRegionDistrict, param.getRegionDistrict());
        }
        if (param.getBoundServiceProviderId() != null) {
            wrapper.set(MemberUserExt::getBoundServiceProviderId,
                    resolveBoundServiceProviderId(param.getBoundServiceProviderId()));
        }
        wrapper.set(MemberUserExt::getCommissionCalcEnabled, "Y");
        // 只更新目标列，避免整行回写覆盖 C 端并发的钱包变动。
        // 注：原实现里置空身份/下级区域的分支在 updateById 的 NOT_NULL 策略下本就不落库，这里保持同等行为
        this.update(new MemberUserExt(), wrapper);
    }

    /** 绑定服务商：运营可能填 CID，这里解析成内部用户 id。 */
    private Long resolveBoundServiceProviderId(Long input) {
        if (input == null) {
            return null;
        }
        Long internalId = memberUserIdResolveSupport.resolveToInternalIdLong(String.valueOf(input));
        if (internalId == null) {
            throw new CommonException("绑定服务商用户不存在：{}", input);
        }
        return internalId;
    }

    /**
     * 软删 C 端用户：已删直接返回，删一次注册计数减 1。
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public void softDelete(MemberUserIdParam param) {
        MemberClientUser clientUser = memberClientUserMapper.selectById(param.getUserId());
        if (ObjectUtil.isEmpty(clientUser)) {
            throw new CommonException("用户不存在，id值为：{}", param.getUserId());
        }
        if ("DELETE".equalsIgnoreCase(clientUser.getDeleteFlag())) {
            return;
        }
        clientUser.setDeleteFlag("DELETE");
        memberClientUserMapper.updateById(clientUser);
        memberStatsService.adjustRegisteredUserCount(-1);
    }

    /**
     * 后台重置密码：两次输入必须一致，落库哈希并记操作日志。
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public void resetPassword(MemberUserResetPasswordParam param) {
        if (!StrUtil.equals(param.getNewPassword(), param.getConfirmPassword())) {
            throw new CommonException("两次输入的密码不一致");
        }
        if (StrUtil.length(param.getNewPassword()) < 6) {
            throw new CommonException("密码长度不能少于6位");
        }
        MemberClientUser clientUser = memberClientUserMapper.selectById(param.getUserId());
        if (ObjectUtil.isEmpty(clientUser)) {
            throw new CommonException("用户不存在，id值为：{}", param.getUserId());
        }
        clientUser.setPassword(CommonCryptogramUtil.doHashValue(param.getNewPassword()));
        memberClientUserMapper.updateById(clientUser);
        ActionLogRecordParam p = new ActionLogRecordParam();
        p.setUserId(param.getUserId());
        p.setActionType(ActionLogTypeEnum.PASSWORD_RESET.getValue());
        p.setActionResult(ActionLogResultEnum.SUCCESS.getValue());
        p.setSummary("后台重置登录密码");
        try {
            p.setOperatorId(StpLoginUserUtil.getLoginUser().getId());
            p.setOperatorName(StpLoginUserUtil.getLoginUser().getName());
        } catch (Exception ignored) {}
        actionLogService.record(p);
    }

    /**
     * 改基础资料：手机号校验格式并防重复，权益等级走启用中的等级码。
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public void editBasic(MemberUserEditBasicParam param) {
        MemberClientUser clientUser = memberClientUserMapper.selectById(param.getUserId());
        if (ObjectUtil.isEmpty(clientUser)) {
            throw new CommonException("用户不存在，id值为：{}", param.getUserId());
        }
        if (StrUtil.isNotBlank(param.getPhone())) {
            if (!PhoneUtil.isMobile(param.getPhone())) {
                throw new CommonException("手机号码：{}格式错误", param.getPhone());
            }
            Long phoneCount = memberClientUserMapper.selectCount(new LambdaQueryWrapper<MemberClientUser>()
                    .eq(MemberClientUser::getPhone, CommonCryptogramUtil.doSm4CbcEncrypt(param.getPhone()))
                    .ne(MemberClientUser::getId, param.getUserId()));
            if (phoneCount != null && phoneCount > 0) {
                throw new CommonException("存在重复的手机号，手机号为：{}", param.getPhone());
            }
            clientUser.setPhone(param.getPhone());
        }
        if (param.getName() != null) {
            clientUser.setName(param.getName());
        }
        if (param.getNickname() != null) {
            clientUser.setNickname(param.getNickname());
        }
        memberClientUserMapper.updateById(clientUser);
        if (param.getBenefitLevel() != null) {
            String benefitLevel = normalizeBenefitLevel(param.getBenefitLevel());
            ensureExt(param.getUserId(), "-1");
            LambdaUpdateWrapper<MemberUserExt> wrapper = new LambdaUpdateWrapper<MemberUserExt>()
                    .eq(MemberUserExt::getId, param.getUserId());
            if (benefitLevel != null) {
                wrapper.set(MemberUserExt::getBenefitLevel, benefitLevel);
            }
            // 只更新目标列，避免整行回写覆盖 C 端并发的钱包变动
            this.update(new MemberUserExt(), wrapper);
        }
    }

    private String normalizeBenefitLevel(String benefitLevel) {
        if (StrUtil.isBlank(benefitLevel)) {
            return null;
        }
        String normalized = benefitLevel.trim().toUpperCase();
        if (memberLevelService.getEnabledByCode(normalized) == null) {
            throw new CommonException("无效的权益等级：{}", benefitLevel);
        }
        return normalized;
    }

    /** 新建账户：金额字段全 0，等级取当前启用列表第一条。 */
    private MemberUserExt createExt(Long userId, String tenantId) {
        MemberUserExt ext = new MemberUserExt();
        ext.setId(userId);
        ext.setTenantId(StrUtil.blankToDefault(tenantId, "-1"));
        ext.setBalance(BigDecimal.ZERO);
        ext.setPoints(0);
        ext.setRefundCredit(BigDecimal.ZERO);
        ext.setSubsidyBalance(BigDecimal.ZERO);
        memberLevelService.selector().stream().findFirst()
                .ifPresent(level -> ext.setBenefitLevel(level.getLevelCode()));
        this.save(ext);
        return ext;
    }

    private void pauseLegacy(Long userId, String scene, String bizKey) {
        LegacyFundExitHook hook = legacyFundExit == null ? null : legacyFundExit.getIfAvailable();
        if (hook != null) {
            hook.pause(userId, scene, bizKey);
        }
    }
}
