/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.member.modular.rechargefund.service.impl;

import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.PhoneUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.toolkit.IdWorker;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import jakarta.annotation.Resource;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vip.ql.legacy.sync.fund.LegacyFundPayloads;
import vip.ql.legacy.sync.fund.persist.LegacyFundExitHook;
import vip.ql.common.exception.CommonException;
import vip.ql.finance.api.FinanceMemberSupportApi;
import vip.ql.finance.modular.rule.result.FinanceTransferFeeRulesResult;
import vip.ql.member.api.param.MemberWalletChangeParam;
import vip.ql.member.api.result.MemberWalletFlowView;
import vip.ql.member.modular.rechargefund.entity.MemberRechargeFundLog;
import vip.ql.member.modular.rechargefund.param.MemberRechargeFundLogPageParam;
import vip.ql.member.modular.rechargefund.param.MemberRechargeFundTransferParam;
import vip.ql.member.modular.rechargefund.enums.MemberRechargeFundSceneEnum;
import vip.ql.member.modular.rechargefund.result.MemberRechargeFundProfileResult;
import vip.ql.member.modular.rechargefund.result.MemberRechargeFundRecordResult;
import vip.ql.member.modular.rechargefund.service.MemberRechargeFundLogService;
import vip.ql.member.modular.rechargefund.service.MemberRechargeFundService;
import vip.ql.member.modular.user.entity.MemberClientUser;
import vip.ql.member.modular.user.entity.MemberUserExt;
import vip.ql.member.modular.user.mapper.MemberClientUserMapper;
import vip.ql.member.modular.user.mapper.MemberUserExtMapper;
import vip.ql.member.modular.user.support.MemberUserIdResolveSupport;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * 充值金幂等加减。先锁会员扩展行，再按 scene+bizId 查流水；支出走 CAS 扣减，收入走累加，成功后再按变动后余额写流水。
 *
 * @author lyq
 */
@Service
public class MemberRechargeFundServiceImpl implements MemberRechargeFundService {

    /** decimal(12,2) 能放下的最大绝对值。 */
    private static final BigDecimal MAX_AMOUNT = new BigDecimal("9999999999.99");

    @Resource
    private MemberUserExtMapper extMapper;

    @Resource
    private MemberRechargeFundLogService logs;

    @Resource
    private MemberClientUserMapper memberClientUserMapper;

    @Resource
    private FinanceMemberSupportApi financeMemberSupportApi;

    @Resource
    private MemberUserIdResolveSupport memberUserIdResolveSupport;

    @Resource
    private ObjectProvider<LegacyFundExitHook> legacyFundExit;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void change(Long userId, MemberRechargeFundSceneEnum scene, BigDecimal signedAmount, String bizId,
                       String description, Long orderId, String orderNo) {
        apply(userId, scene, signedAmount, bizId, description, null, orderId, orderNo, null, null);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void debit(MemberWalletChangeParam param, MemberRechargeFundSceneEnum scene, String description) {
        if (param == null || param.getUserId() == null || scene == null) {
            return;
        }
        BigDecimal amount = param.getAmount();
        if (amount != null && amount.compareTo(BigDecimal.ZERO) <= 0) {
            return;
        }
        apply(param.getUserId(), scene, amount == null ? null : amount.negate(), param.getBizId(),
                StrUtil.blankToDefault(description, scene.getLabel()),
                param.getRemark(), param.getOrderId(), param.getOrderNo(), param.getPayMethod(), null);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void debit(MemberWalletChangeParam param) {
        if (param == null) {
            return;
        }
        MemberRechargeFundSceneEnum scene = requireScene(param.getScene(), null);
        debit(param, scene, StrUtil.blankToDefault(param.getRemark(), scene.getLabel()));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void credit(MemberWalletChangeParam param, MemberRechargeFundSceneEnum scene, String description) {
        if (param == null || param.getUserId() == null || scene == null) {
            return;
        }
        BigDecimal amount = param.getAmount();
        if (amount != null && amount.compareTo(BigDecimal.ZERO) <= 0) {
            return;
        }
        apply(param.getUserId(), scene, amount, param.getBizId(),
                StrUtil.blankToDefault(description, scene.getLabel()),
                param.getRemark(), param.getOrderId(), param.getOrderNo(), param.getPayMethod(), null);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void credit(MemberWalletChangeParam param) {
        if (param == null) {
            return;
        }
        MemberRechargeFundSceneEnum scene = requireScene(param.getScene(), MemberRechargeFundSceneEnum.RECHARGE);
        credit(param, scene, StrUtil.blankToDefault(param.getRemark(), scene.getLabel()));
    }

    @Override
    public boolean logExists(String scene, String bizId) {
        return logs.exists(scene, bizId);
    }

    @Override
    public MemberWalletFlowView logInfo(String scene, String bizId) {
        MemberRechargeFundLog log = logs.getBySceneAndBizId(scene, bizId);
        if (log == null) {
            return null;
        }
        MemberWalletFlowView view = new MemberWalletFlowView();
        view.setUserId(log.getUserId());
        view.setAmount(log.getAmount());
        view.setScene(log.getScene());
        view.setBizId(log.getBizId());
        return view;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void freeze(MemberWalletChangeParam param) {
        moveFrozen(param, true);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void unfreeze(MemberWalletChangeParam param) {
        moveFrozen(param, false);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void rollbackHold(MemberWalletChangeParam param) {
        if (param == null || param.getUserId() == null || StrUtil.isBlank(param.getBizId())) {
            return;
        }
        BigDecimal amount = param.getAmount();
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            return;
        }
        String bizId = StrUtil.trim(param.getBizId());
        if (!logs.exists(MemberRechargeFundSceneEnum.ORDER_HOLD.getValue(), bizId)) {
            return;
        }
        extMapper.selectByIdForUpdate(param.getUserId());
        if (extMapper.unfreezeRechargeCredit(param.getUserId(), amount) != 1) {
            throw new CommonException("冻结金额不足，无法完成操作");
        }
        logs.voidByBizId(MemberRechargeFundSceneEnum.ORDER_HOLD.getValue(), bizId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void voidHold(MemberWalletChangeParam param) {
        if (param == null || StrUtil.isBlank(param.getBizId())) {
            return;
        }
        logs.voidByBizId(MemberRechargeFundSceneEnum.ORDER_HOLD.getValue(), StrUtil.trim(param.getBizId()));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void captureOrderHold(MemberWalletChangeParam param) {
        if (param == null || param.getUserId() == null) {
            return;
        }
        BigDecimal amount = param.getAmount();
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0 || amount.scale() > 2
                || amount.compareTo(MAX_AMOUNT) > 0) {
            return;
        }
        String bizId = StrUtil.trim(param.getBizId());
        if (logs.exists(MemberRechargeFundSceneEnum.CONSUME.getValue(), bizId)) {
            return;
        }
        MemberUserExt ext = extMapper.selectByIdForUpdate(param.getUserId());
        if (ext == null) {
            return;
        }
        BigDecimal frozen = ObjectUtil.defaultIfNull(ext.getRechargeCreditFrozen(), BigDecimal.ZERO);
        if (frozen.compareTo(amount) < 0) {
            return;
        }
        if (extMapper.confirmFrozenRechargeCredit(param.getUserId(), amount) != 1) {
            throw new CommonException("冻结金额不足，无法完成扣款");
        }
        writeLog(param.getUserId(), StrUtil.blankToDefault(ext.getTenantId(), "-1"),
                resolveCid(param.getUserId()),
                MemberRechargeFundSceneEnum.CONSUME.getValue(), amount.negate(),
                ObjectUtil.defaultIfNull(ext.getRechargeCredit(), BigDecimal.ZERO),
                MemberRechargeFundSceneEnum.CONSUME.getLabel(), param.getRemark(),
                param.getOrderId(), param.getOrderNo(), StrUtil.isBlank(bizId) ? null : bizId,
                param.getPayMethod(), null);
    }

    private void moveFrozen(MemberWalletChangeParam param, boolean freeze) {
        if (param == null || param.getUserId() == null) {
            return;
        }
        BigDecimal amount = param.getAmount();
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0 || amount.scale() > 2
                || amount.compareTo(MAX_AMOUNT) > 0) {
            throw new CommonException("金额无效");
        }
        MemberRechargeFundSceneEnum scene = freeze
                ? MemberRechargeFundSceneEnum.ORDER_HOLD : MemberRechargeFundSceneEnum.ORDER_RELEASE;
        if (StrUtil.isNotBlank(param.getScene())) {
            MemberRechargeFundSceneEnum parsed = MemberRechargeFundSceneEnum.fromValue(param.getScene());
            if (parsed == null) {
                throw new CommonException("充值金场景无效");
            }
            scene = parsed;
        }
        String bizId = StrUtil.trim(param.getBizId());
        MemberUserExt ext = extMapper.selectByIdForUpdate(param.getUserId());
        if (logs.exists(scene.getValue(), bizId)) {
            return;
        }
        BigDecimal current = ext == null ? BigDecimal.ZERO
                : ObjectUtil.defaultIfNull(ext.getRechargeCredit(), BigDecimal.ZERO);
        String tenantId = ext == null ? "-1" : StrUtil.blankToDefault(ext.getTenantId(), "-1");
        int updated = freeze
                ? extMapper.freezeRechargeCredit(param.getUserId(), amount)
                : extMapper.unfreezeRechargeCredit(param.getUserId(), amount);
        if (updated != 1) {
            throw new CommonException(freeze ? "充值金不足" : "冻结金额不足，无法完成操作");
        }
        BigDecimal after = freeze ? current.subtract(amount) : current.add(amount);
        BigDecimal signed = freeze ? amount.negate() : amount;
        String description = StrUtil.blankToDefault(param.getRemark(), scene.getLabel());
        String logBizId = StrUtil.isBlank(bizId) ? null : bizId;
        Integer cid = resolveCid(param.getUserId());
        // 作废过的冻结流水同号复用时改写这一行，直接插新行会命中 scene+bizId 唯一键
        if (!logs.reviveVoided(param.getUserId(), tenantId, cid, scene.getValue(),
                signed, after, description, param.getRemark(), param.getOrderId(), param.getOrderNo(),
                logBizId, param.getPayMethod())) {
            writeLog(param.getUserId(), tenantId, cid, scene.getValue(), signed, after, description, param.getRemark(),
                    param.getOrderId(), param.getOrderNo(), logBizId, param.getPayMethod(), null);
        }
    }

    /**
     * 后台调账。bizId 优先用调用方传入值；没有则用本条流水主键，避免落到提现单 id 上。
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void adminAdjust(MemberWalletChangeParam param) {
        if (param == null || param.getUserId() == null) {
            throw new CommonException("用户不能为空");
        }
        if (param.getAmount() != null && param.getAmount().signum() == 0) {
            throw new CommonException("变动不能为 0");
        }
        Long presetLogId = null;
        String bizId = StrUtil.trim(param.getBizId());
        if (StrUtil.isBlank(bizId)) {
            presetLogId = IdWorker.getId();
            bizId = String.valueOf(presetLogId);
        }
        apply(param.getUserId(), MemberRechargeFundSceneEnum.ADJUST, param.getAmount(), bizId,
                MemberRechargeFundSceneEnum.ADJUST.getLabel(), param.getRemark(),
                param.getOrderId(), param.getOrderNo(), param.getPayMethod(), presetLogId);
    }

    /**
     * 开关读现有转账手续费规则。先锁转出账户再锁转入账户，两边都走 apply，不绕过行锁。
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void transfer(Long fromUserId, MemberRechargeFundTransferParam param) {
        FinanceTransferFeeRulesResult rules = financeMemberSupportApi.getTransferFeeRules();
        if (rules == null || !Boolean.TRUE.equals(rules.rechargeCreditTransferEnabled())) {
            throw new CommonException("充值金暂不可互转");
        }
        Long toUserId = resolveTransferTarget(param == null ? null : param.getToUserId());
        if (param == null || Objects.equals(fromUserId, toUserId)) {
            throw new CommonException("不能转给自己");
        }
        MemberClientUser target = memberClientUserMapper == null ? null : memberClientUserMapper.selectById(toUserId);
        if (target == null) {
            throw new CommonException("用户不存在");
        }
        assertTransferPhone(target, param.getToPhone());
        if (param.getAmount() == null || param.getAmount().signum() <= 0) {
            throw new CommonException("金额无效");
        }
        if (StrUtil.isBlank(param.getClientRequestId())) {
            throw new CommonException("clientRequestId不能为空");
        }
        String bizId = fromUserId + ":" + param.getClientRequestId();
        BigDecimal amount = param.getAmount();
        MemberUserExt fromExt = extMapper.selectById(fromUserId);
        MemberUserExt toExt = extMapper.selectById(toUserId);
        BigDecimal fromBefore = fromExt == null ? BigDecimal.ZERO
                : ObjectUtil.defaultIfNull(fromExt.getRechargeCredit(), BigDecimal.ZERO);
        BigDecimal toBefore = toExt == null ? BigDecimal.ZERO
                : ObjectUtil.defaultIfNull(toExt.getRechargeCredit(), BigDecimal.ZERO);
        apply(fromUserId, MemberRechargeFundSceneEnum.TRANSFER_OUT, amount.negate(), bizId,
                MemberRechargeFundSceneEnum.TRANSFER_OUT.getLabel(),
                transferPartyRemark(target.getCid()), null, null, null, null);
        apply(toUserId, MemberRechargeFundSceneEnum.TRANSFER_IN, amount, bizId,
                MemberRechargeFundSceneEnum.TRANSFER_IN.getLabel(), null, null, null, null, null);
        LegacyFundExitHook hook = legacyFundExit == null ? null : legacyFundExit.getIfAvailable();
        if (hook != null) {
            hook.enqueue(LegacyFundPayloads.transfer(fromUserId, toUserId, amount, BigDecimal.ZERO, amount,
                    fromBefore, toBefore, bizId));
        }
    }

    @Override
    public MemberRechargeFundProfileResult profile(Long userId) {
        MemberUserExt ext = userId == null || extMapper == null ? null : extMapper.selectById(userId);
        FinanceTransferFeeRulesResult rules = financeMemberSupportApi == null
                ? null : financeMemberSupportApi.getTransferFeeRules();
        MemberRechargeFundProfileResult result = new MemberRechargeFundProfileResult();
        result.setRechargeCredit(ext == null
                ? BigDecimal.ZERO
                : ObjectUtil.defaultIfNull(ext.getRechargeCredit(), BigDecimal.ZERO));
        result.setWithdrawEnabled(rules != null && Boolean.TRUE.equals(rules.getRechargeCreditWithdrawEnabled()));
        result.setTransferEnabled(rules != null && Boolean.TRUE.equals(rules.rechargeCreditTransferEnabled()));
        return result;
    }

    @Override
    public Page<MemberRechargeFundRecordResult> page(Long userId, MemberRechargeFundLogPageParam pageParam) {
        Page<MemberRechargeFundLog> source = logs.clientPage(userId, pageParam);
        Page<MemberRechargeFundRecordResult> result =
                new Page<>(source.getCurrent(), source.getSize(), source.getTotal());
        List<MemberRechargeFundLog> records = source.getRecords() == null ? List.of() : source.getRecords();
        Map<String, String> transferOutCodes = transferCounterpartyCodes(records,
                MemberRechargeFundSceneEnum.TRANSFER_OUT, MemberRechargeFundSceneEnum.TRANSFER_IN);
        Map<String, String> transferInCodes = transferCounterpartyCodes(records,
                MemberRechargeFundSceneEnum.TRANSFER_IN, MemberRechargeFundSceneEnum.TRANSFER_OUT);
        result.setRecords(records.stream().map(log -> {
            MemberRechargeFundRecordResult row = MemberRechargeFundRecordResult.from(log);
            if (MemberRechargeFundSceneEnum.TRANSFER_OUT.getValue().equals(log.getScene())) {
                String code = transferOutCodes.get(log.getBizId());
                row.setCounterpartyCode(StrUtil.blankToDefault(code, codeFromTransferRemark(log.getRemark())));
            } else if (MemberRechargeFundSceneEnum.TRANSFER_IN.getValue().equals(log.getScene())) {
                row.setCounterpartyCode(transferInCodes.get(log.getBizId()));
            }
            return row;
        }).toList());
        return result;
    }

    private void apply(Long userId, MemberRechargeFundSceneEnum scene, BigDecimal signedAmount, String bizId,
                       String description, String remark, Long orderId, String orderNo, String payMethod,
                       Long presetLogId) {
        if (signedAmount == null || signedAmount.scale() > 2 || signedAmount.abs().compareTo(MAX_AMOUNT) > 0) {
            throw new CommonException("金额无效");
        }
        if (userId == null || scene == null || signedAmount.signum() == 0) {
            throw new CommonException("变动不能为 0");
        }
        MemberUserExt ext = extMapper.selectByIdForUpdate(userId);
        String sceneValue = scene.getValue();
        if (logs.exists(sceneValue, bizId)) {
            return;
        }
        if (scene == MemberRechargeFundSceneEnum.ADJUST && withdrawBizIdTaken(bizId)) {
            throw new CommonException("调账业务号与提现单冲突");
        }
        BigDecimal current = BigDecimal.ZERO;
        String tenantId = "-1";
        if (ext != null) {
            current = ObjectUtil.defaultIfNull(ext.getRechargeCredit(), BigDecimal.ZERO);
            tenantId = StrUtil.blankToDefault(ext.getTenantId(), "-1");
        }
        String storedBizId = StrUtil.isBlank(bizId) ? null : bizId;
        String storedDescription = StrUtil.blankToDefault(description, scene.getLabel());
        if (signedAmount.signum() < 0) {
            BigDecimal abs = signedAmount.abs();
            if (extMapper.debitRechargeCredit(userId, abs) != 1) {
                throw new CommonException("充值金不足");
            }
            writeLog(userId, tenantId, resolveCid(userId), sceneValue, signedAmount, current.subtract(abs),
                    storedDescription, remark, orderId, orderNo, storedBizId, payMethod, presetLogId);
            return;
        }
        if (extMapper.creditRechargeCredit(userId, signedAmount) != 1) {
            throw new CommonException("充值金入账失败");
        }
        writeLog(userId, tenantId, resolveCid(userId), sceneValue, signedAmount, current.add(signedAmount),
                storedDescription, remark, orderId, orderNo, storedBizId, payMethod, presetLogId);
    }

    private void writeLog(Long userId, String tenantId, Integer cid, String scene, BigDecimal amount,
                          BigDecimal after, String description, String remark, Long orderId, String orderNo,
                          String bizId, String payMethod, Long presetLogId) {
        if (presetLogId == null) {
            logs.appendLog(userId, tenantId, cid, scene, amount, after, description, remark, orderId, orderNo,
                    bizId, payMethod);
            return;
        }
        logs.appendLog(userId, tenantId, cid, scene, amount, after, description, remark, orderId, orderNo,
                bizId, payMethod, presetLogId);
    }

    private boolean withdrawBizIdTaken(String bizId) {
        return logs.exists(MemberRechargeFundSceneEnum.WITHDRAW.getValue(), bizId)
                || logs.exists(MemberRechargeFundSceneEnum.WITHDRAW_REJECT.getValue(), bizId);
    }

    private MemberRechargeFundSceneEnum requireScene(String scene, MemberRechargeFundSceneEnum fallback) {
        if (StrUtil.isNotBlank(scene)) {
            MemberRechargeFundSceneEnum parsed = MemberRechargeFundSceneEnum.fromValue(scene);
            if (parsed == null) {
                throw new CommonException("充值金场景无效");
            }
            return parsed;
        }
        if (fallback != null) {
            return fallback;
        }
        throw new CommonException("充值金场景不能为空");
    }

    private String codeFromTransferRemark(String remark) {
        String prefix = "转给用户 ";
        if (remark == null || !remark.startsWith(prefix)) {
            return null;
        }
        String code = remark.substring(prefix.length()).trim();
        return code.matches("\\d{1,10}") ? code : null;
    }

    private String transferPartyRemark(Integer cid) {
        if (cid == null || cid <= 0) {
            return null;
        }
        return "转给用户 " + cid;
    }

    /**
     * 互转流水的对方用户编码。按自己一侧 scene 流水的 bizId 找对侧 scene 流水的持有人，再换算用户编码。
     */
    private Map<String, String> transferCounterpartyCodes(List<MemberRechargeFundLog> records,
            MemberRechargeFundSceneEnum selfScene, MemberRechargeFundSceneEnum counterpartScene) {
        List<String> bizIds = records.stream()
                .filter(log -> selfScene.getValue().equals(log.getScene()))
                .map(MemberRechargeFundLog::getBizId)
                .filter(StrUtil::isNotBlank)
                .distinct()
                .toList();
        if (bizIds.isEmpty()) {
            return Map.of();
        }
        Map<String, Long> counterpartyIds = new HashMap<>();
        for (MemberRechargeFundLog counterpart : logs.listBySceneAndBizIds(counterpartScene.getValue(), bizIds)) {
            if (StrUtil.isNotBlank(counterpart.getBizId()) && counterpart.getUserId() != null) {
                counterpartyIds.putIfAbsent(counterpart.getBizId(), counterpart.getUserId());
            }
        }
        Map<Long, Integer> cids = counterpartyIds.isEmpty() || memberUserIdResolveSupport == null
                ? Map.of()
                : memberUserIdResolveSupport.mapCidByLongIds(counterpartyIds.values());
        Map<String, String> codes = new HashMap<>();
        counterpartyIds.forEach((bizId, userId) -> {
            Integer cid = cids.get(userId);
            if (cid != null && cid > 0) {
                codes.put(bizId, String.valueOf(cid));
            }
        });
        return codes;
    }

    /**
     * 用户编号和手机号必须指向同一个人。不回显库里的手机号，避免被用来探测账号。
     */
    private void assertTransferPhone(MemberClientUser target, String rawPhone) {
        String input = normalizeMobile(rawPhone);
        String stored = normalizeMobile(target.getPhone());
        if (!PhoneUtil.isMobile(input) || !input.equals(stored)) {
            throw new CommonException("用户编号与手机号不匹配");
        }
    }

    private static String normalizeMobile(String raw) {
        String digits = StrUtil.blankToDefault(raw, "").replaceAll("\\D", "");
        if (digits.startsWith("86") && digits.length() == 13) {
            return digits.substring(2);
        }
        return digits;
    }

    private Long resolveTransferTarget(Long raw) {
        if (raw == null || memberUserIdResolveSupport == null) {
            return raw;
        }
        Long resolved = memberUserIdResolveSupport.resolveToInternalIdLong(String.valueOf(raw));
        return resolved == null ? raw : resolved;
    }

    private Integer resolveCid(Long userId) {
        if (memberClientUserMapper == null || userId == null) {
            return 0;
        }
        MemberClientUser clientUser = memberClientUserMapper.selectById(userId);
        if (clientUser == null || clientUser.getCid() == null) {
            return 0;
        }
        return clientUser.getCid();
    }
}
