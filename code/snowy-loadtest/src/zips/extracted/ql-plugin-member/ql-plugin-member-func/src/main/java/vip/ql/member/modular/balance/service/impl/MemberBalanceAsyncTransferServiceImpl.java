/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.member.modular.balance.service.impl;

import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import cn.hutool.json.JSONUtil;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionTemplate;
import vip.ql.auth.core.util.StpLoginUserUtil;
import vip.ql.biz.modular.investment.entity.BizRole;
import vip.ql.common.exception.CommonException;
import vip.ql.common.page.CommonPageRequest;
import vip.ql.finance.api.FinanceMemberSupportApi;
import vip.ql.finance.modular.roleaccount.entity.FinanceRoleAccount;
import vip.ql.finance.modular.roleaccount.enums.FinanceRoleFlowSceneEnum;
import vip.ql.finance.modular.rule.result.FinanceTransferFeeItemResult;
import vip.ql.finance.modular.rule.result.FinanceTransferFeeRulesResult;
import vip.ql.finance.modular.rule.result.FinanceTransferLimitRulesResult;
import vip.ql.finance.modular.rule.support.FinanceTransferFeeSupport;
import com.baomidou.mybatisplus.core.toolkit.IdWorker;
import vip.ql.member.modular.balance.entity.MemberBalanceTransfer;
import vip.ql.member.modular.balance.enums.MemberBalanceTransferRelationEnum;
import vip.ql.member.modular.balance.enums.MemberBalanceTransferRiskEnum;
import vip.ql.member.modular.balance.mapper.MemberBalanceTransferMapper;
import vip.ql.member.modular.balance.param.MemberBalanceAsyncTransferParam;
import vip.ql.member.modular.balance.param.MemberBalanceTransferPageParam;
import vip.ql.member.modular.balance.param.MemberBalanceTransferParam;
import vip.ql.member.modular.balance.result.MemberBalanceLookupResult;
import vip.ql.member.modular.balance.result.MemberUserBalanceSummaryResult;
import vip.ql.member.modular.balance.service.MemberBalanceAsyncTransferService;
import vip.ql.member.modular.balance.service.MemberBalanceLogService;
import vip.ql.member.modular.balance.service.MemberTransferActionLog;
import vip.ql.member.modular.balance.service.MemberTransferRelationService;
import vip.ql.member.modular.user.entity.MemberClientUser;
import vip.ql.member.modular.user.entity.MemberUserExt;
import vip.ql.member.modular.user.enums.MemberBalanceSceneEnum;
import vip.ql.member.modular.user.mapper.MemberClientUserMapper;
import vip.ql.member.modular.user.mapper.MemberUserExtMapper;
import vip.ql.member.modular.user.service.MemberUserExtService;
import vip.ql.member.modular.user.support.MemberUserIdResolveSupport;
import vip.ql.mq.constant.QlMqConstant;
import vip.ql.legacy.sync.fund.persist.LegacyFundExitHook;
import vip.ql.mq.service.QlMqOutboxService;

import java.util.Comparator;
import java.util.HashMap;
import java.util.Map;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * 会员余额异步转账服务实现
 *
 * @author lyq
 */
@Slf4j
@Service
public class MemberBalanceAsyncTransferServiceImpl extends ServiceImpl<MemberBalanceTransferMapper, MemberBalanceTransfer>
        implements MemberBalanceAsyncTransferService {

    private static final String STATUS_PENDING = "PENDING";
    private static final String STATUS_PROCESSING = "PROCESSING";
    private static final String STATUS_SUCCESS = "SUCCESS";
    private static final String STATUS_REFUNDED = "REFUNDED";
    private static final String STATUS_RISK_REJECTED = "RISK_REJECTED";
    private static final int MAX_RETRY = 5;
    private static final int[] RETRY_DELAY_SECONDS = {30, 120, 300, 600, 1800};

    @Resource
    private MemberUserExtService memberUserExtService;

    @Resource
    private MemberUserExtMapper memberUserExtMapper;

    @Resource
    private MemberBalanceLogService memberBalanceLogService;

    @Resource
    private MemberClientUserMapper memberClientUserMapper;

    @Resource
    private MemberUserIdResolveSupport memberUserIdResolveSupport;

    @Resource
    private MemberTransferRelationService memberTransferRelationService;

    @Resource
    private MemberTransferActionLog memberTransferActionLog;

    @Resource
    private TransactionTemplate transactionTemplate;

    @Resource
    private FinanceMemberSupportApi financeMemberSupportApi;

    @Resource
    private ObjectProvider<QlMqOutboxService> qlMqOutboxServiceProvider;

    @Resource
    private ObjectProvider<LegacyFundExitHook> legacyFundExit;

    @Value("${ql.mq.enabled:false}")
    private boolean mqEnabled;

    @Value("${ql.member.balance.transfer.async.mq-trigger-enabled:true}")
    private boolean mqTriggerEnabled;

    @Override
    public MemberUserBalanceSummaryResult summary(Long userId, String roleId) {
        BizRole role = financeMemberSupportApi.requireOwnedActiveRole(
                userId, roleId == null || roleId.isBlank() ? null : Long.valueOf(roleId));
        FinanceRoleAccount account = financeMemberSupportApi.getByRoleId(role.getId());
        if (account == null) {
            account = financeMemberSupportApi.ensureAccount(role);
        }
        MemberUserBalanceSummaryResult result = new MemberUserBalanceSummaryResult();
        result.setUserId(userId);
        result.setRoleId(role.getId());
        result.setBalance(ObjectUtil.defaultIfNull(account.getBalance(), BigDecimal.ZERO)
                .setScale(2, RoundingMode.HALF_UP));
        return result;
    }

    @Override
    public MemberBalanceLookupResult lookup(Long fromUserId, Long toUserId) {
        Long toId = requireExistingUserId(toUserId);
        String relation = memberTransferRelationService.resolveAllowedRelation(fromUserId, toId);
        MemberClientUser user = memberClientUserMapper.selectById(toId);
        if (ObjectUtil.isEmpty(user)) {
            throw new CommonException("用户不存在");
        }
        MemberBalanceLookupResult result = new MemberBalanceLookupResult();
        result.setUserId(toId);
        result.setCid(user.getCid());
        result.setName(StrUtil.blankToDefault(user.getName(), user.getNickname()));
        result.setAccount(user.getAccount());
        result.setPhoneMasked(maskPhone(user.getPhone()));
        result.setRelationType(relation);
        result.setRelationLabel(relationLabel(relation));
        return result;
    }

    /**
     * 角色余额转用户：预扣角色账户后挂 PENDING，MQ/定时任务再入对方账。
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public MemberBalanceTransfer submit(Long fromUserId, MemberBalanceAsyncTransferParam param) {
        if (StrUtil.isBlank(param.getClientRequestId())) {
            throw new CommonException("clientRequestId不能为空");
        }
        if (param.getFromRoleId() == null) {
            throw new CommonException("转出角色不能为空");
        }
        MemberBalanceTransfer existed = this.lambdaQuery()
                .eq(MemberBalanceTransfer::getClientRequestId, param.getClientRequestId())
                .last("LIMIT 1")
                .one();
        if (existed != null) {
            if (!java.util.Objects.equals(existed.getFromUserId(), fromUserId)) {
                throw new CommonException("幂等键已被使用");
            }
            return existed;
        }

        validateUserExists(fromUserId);
        validateUserExists(param.getToUserId());
        BizRole fromRole = financeMemberSupportApi.requireOwnedActiveRole(
                fromUserId, param.getFromRoleId());
        String relation = memberTransferRelationService.resolveAllowedRelation(fromUserId, param.getToUserId());
        if (param.getAmount() == null || param.getAmount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new CommonException("转账金额必须大于0");
        }
        BigDecimal amount = param.getAmount().setScale(2, RoundingMode.HALF_UP);
        FinanceTransferFeeRulesResult feeRules = financeMemberSupportApi.getTransferFeeRules();
        FinanceTransferFeeItemResult feeRule = FinanceTransferFeeSupport.mergeItem(
                feeRules == null ? null : feeRules.getCommissionToBalance());
        FinanceTransferFeeSupport.validateForTransfer(feeRule, amount);
        BigDecimal fee = FinanceTransferFeeSupport.calcFee(feeRule, amount);

        FinanceRoleAccount fromAccount = financeMemberSupportApi.getByRoleId(fromRole.getId());
        if (fromAccount == null) {
            fromAccount = financeMemberSupportApi.ensureAccount(fromRole);
        }
        // 角色账户加锁后再查幂等，避免并发双预扣
        FinanceRoleAccount locked = lockRoleAccount(fromRole.getId());
        MemberBalanceTransfer existedAfterLock = this.lambdaQuery()
                .eq(MemberBalanceTransfer::getClientRequestId, param.getClientRequestId())
                .last("LIMIT 1")
                .one();
        if (existedAfterLock != null) {
            if (!java.util.Objects.equals(existedAfterLock.getFromUserId(), fromUserId)) {
                throw new CommonException("幂等键已被使用");
            }
            return existedAfterLock;
        }

        BigDecimal fromBefore = ObjectUtil.defaultIfNull(locked.getBalance(), BigDecimal.ZERO);
        if (fromBefore.compareTo(amount) < 0) {
            throw new CommonException("角色可用余额不足，当前可用余额为 ¥{}",
                    fromBefore.setScale(2, RoundingMode.HALF_UP));
        }
        BigDecimal fromAfter = fromBefore.subtract(amount);

        String transferNo = "BT" + DateUtil.format(new Date(), "yyyyMMddHHmmss") + (System.currentTimeMillis() % 100000);
        MemberBalanceTransfer record = new MemberBalanceTransfer();
        record.setId(IdWorker.getId());
        record.setTenantId(StrUtil.blankToDefault(locked.getTenantId(), "-1"));
        record.setTransferNo(transferNo);
        record.setClientRequestId(param.getClientRequestId());
        record.setFromUserId(fromUserId);
        record.setFromRoleId(fromRole.getId());
        record.setToUserId(param.getToUserId());
        record.setRelationType(relation);
        record.setAmount(amount);
        record.setServiceFee(fee);
        record.setFeeMode(feeRule.getMode());
        record.setFromBeforeBalance(fromBefore);
        record.setFromAfterBalance(fromAfter);
        record.setStatus(STATUS_PENDING);
        record.setRetryCount(0);
        record.setNextRetryAt(new Date());
        record.setRiskFlag("N");
        record.setRemark(param.getRemark());

        try {
            this.save(record);
        } catch (DuplicateKeyException e) {
            throw new CommonException("请求处理中，请勿重复提交");
        }

        financeMemberSupportApi.debit(fromRole.getId(), amount,
                FinanceRoleFlowSceneEnum.TRANSFER_OUT.getValue(),
                "ROLE_TO_USER_TRANSFER", record.getId() == null ? null : String.valueOf(record.getId()),
                StrUtil.blankToDefault(param.getRemark(), "角色余额转出预扣→用户余额"));

        // MQ 最小接入：同事务写 Outbox，由 Relay 投递；关闭开关时仅 Scheduled 兜底
        if (mqEnabled && mqTriggerEnabled) {
            QlMqOutboxService outboxService = qlMqOutboxServiceProvider.getIfAvailable();
            if (outboxService != null) {
                Map<String, Object> payload = new HashMap<>(4);
                payload.put("bizType", QlMqConstant.BIZ_TYPE_BALANCE_TRANSFER);
                payload.put("transferId", record.getId());
                payload.put("clientRequestId", record.getClientRequestId());
                outboxService.saveInTx(
                        QlMqConstant.EXCHANGE_BIZ,
                        QlMqConstant.RK_BALANCE_TRANSFER_PENDING,
                        JSONUtil.toJsonStr(payload),
                        record.getToUserId());
            }
        }
        return record;
    }

    /**
     * 会员钱包异步转账：同步扣出方，入账仍走 PENDING 队列。
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public MemberBalanceTransfer submitMemberWallet(MemberBalanceTransferParam param) {
        Long fromUserId = param.getFromUserId();
        if (fromUserId == null) {
            throw new CommonException("转出用户不能为空");
        }
        if (java.util.Objects.equals(fromUserId, param.getToUserId())) {
            throw new CommonException("不能向自己转账");
        }
        if (param.getAmount() == null || param.getAmount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new CommonException("转账金额必须大于0");
        }
        if (StrUtil.isBlank(param.getClientRequestId())) {
            throw new CommonException("clientRequestId不能为空");
        }
        BigDecimal amount = param.getAmount().setScale(2, RoundingMode.HALF_UP);
        param.setAmount(amount);

        MemberBalanceTransfer existing = findIdempotentTransfer(param.getClientRequestId());
        if (existing != null) {
            return finishAndLog(requireSameIdempotentRequest(existing, fromUserId, param));
        }
        validateUserExists(fromUserId);
        validateUserExists(param.getToUserId());

        Map<Long, MemberUserExt> lockedAccounts = lockAccounts(fromUserId, param.getToUserId());
        existing = findIdempotentTransfer(param.getClientRequestId());
        if (existing != null) {
            return finishAndLog(requireSameIdempotentRequest(existing, fromUserId, param));
        }
        MemberUserExt fromExt = lockedAccounts.get(fromUserId);
        BigDecimal fromBefore = ObjectUtil.defaultIfNull(fromExt.getBalance(), BigDecimal.ZERO);

        MemberBalanceTransfer record = new MemberBalanceTransfer();
        record.setId(IdWorker.getId());
        record.setTenantId(StrUtil.blankToDefault(fromExt.getTenantId(), "-1"));
        record.setTransferNo("BT" + DateUtil.format(new Date(), "yyyyMMddHHmmss")
                + (System.currentTimeMillis() % 100000));
        record.setClientRequestId(param.getClientRequestId());
        record.setClientIp(param.getClientIp());
        record.setDeviceId(param.getDeviceId());
        record.setFromUserId(fromUserId);
        record.setFromRoleId(null);
        record.setToUserId(param.getToUserId());
        record.setAmount(amount);
        record.setFromBeforeBalance(fromBefore);
        record.setRemark(param.getRemark());

        String riskCode = evaluateRisk(fromUserId, amount, fromBefore);
        if (StrUtil.isNotBlank(riskCode)) {
            return finishAndLog(rejectTransfer(record, riskCode));
        }

        FinanceTransferFeeRulesResult feeRules = financeMemberSupportApi.getTransferFeeRules();
        FinanceTransferFeeItemResult feeRule = FinanceTransferFeeSupport.mergeItem(
                feeRules == null ? null : feeRules.getBalanceTransfer());
        FinanceTransferFeeSupport.validateForTransfer(feeRule, amount);
        BigDecimal fee = FinanceTransferFeeSupport.calcFee(feeRule, amount);
        BigDecimal arrive = FinanceTransferFeeSupport.arriveAmount(amount, fee);
        record.setServiceFee(fee);
        record.setFeeMode(feeRule.getMode());
        record.setArriveAmount(arrive);

        if (memberUserExtMapper.debitBalance(fromUserId, amount) != 1) {
            throw new CommonException("余额不足");
        }
        BigDecimal fromAfter = fromBefore.subtract(amount);
        record.setFromAfterBalance(fromAfter);
        record.setStatus(STATUS_PENDING);
        record.setRetryCount(0);
        record.setNextRetryAt(new Date());
        record.setRiskFlag("N");

        try {
            this.save(record);
        } catch (DuplicateKeyException e) {
            throw new CommonException("请求处理中，请勿重复提交");
        }

        memberBalanceLogService.appendLog(fromUserId, fromExt.getTenantId(),
                MemberBalanceSceneEnum.TRANSFER_OUT.getValue(), amount.negate(), fromAfter,
                MemberBalanceSceneEnum.TRANSFER_OUT.getLabel(), param.getRemark(),
                record.getId(), record.getTransferNo());
        pauseOne(fromUserId, "TRANSFER_OUT", record.getTransferNo());

        if (mqEnabled && mqTriggerEnabled) {
            QlMqOutboxService outboxService = qlMqOutboxServiceProvider.getIfAvailable();
            if (outboxService != null) {
                Map<String, Object> payload = new HashMap<>(4);
                payload.put("bizType", QlMqConstant.BIZ_TYPE_BALANCE_TRANSFER);
                payload.put("transferId", record.getId());
                payload.put("clientRequestId", record.getClientRequestId());
                outboxService.saveInTx(
                        QlMqConstant.EXCHANGE_BIZ,
                        QlMqConstant.RK_BALANCE_TRANSFER_PENDING,
                        JSONUtil.toJsonStr(payload),
                        record.getToUserId());
            }
        }
        return finishAndLog(record);
    }

    private MemberBalanceTransfer finishAndLog(MemberBalanceTransfer record) {
        String operatorId = null, operatorName = null;
        try {
            operatorId = StpLoginUserUtil.getLoginUser().getId();
            operatorName = StpLoginUserUtil.getLoginUser().getName();
        } catch (Exception ignored) {}
        memberTransferActionLog.onTransfer(record, operatorId, operatorName);
        return record;
    }

    @Override
    public Page<MemberBalanceTransfer> page(Long userId, MemberBalanceTransferPageParam pageParam) {
        QueryWrapper<MemberBalanceTransfer> queryWrapper = new QueryWrapper<MemberBalanceTransfer>().checkSqlInjection();
        queryWrapper.lambda().and(w -> w.eq(MemberBalanceTransfer::getFromUserId, userId)
                .or().eq(MemberBalanceTransfer::getToUserId, userId));
        if (ObjectUtil.isNotEmpty(pageParam.getFromRoleId())) {
            queryWrapper.lambda().eq(MemberBalanceTransfer::getFromRoleId, pageParam.getFromRoleId());
        }
        if (ObjectUtil.isNotEmpty(pageParam.getStatus())) {
            queryWrapper.lambda().eq(MemberBalanceTransfer::getStatus, pageParam.getStatus());
        }
        queryWrapper.lambda().orderByDesc(MemberBalanceTransfer::getCreateTime);
        Page<MemberBalanceTransfer> requestPage = (pageParam != null
                && pageParam.getCurrent() != null && pageParam.getSize() != null)
                ? new Page<>(pageParam.getCurrent(), pageParam.getSize())
                : CommonPageRequest.defaultPage();
        Page<MemberBalanceTransfer> page = this.page(requestPage, queryWrapper);
        fillUserInfo(page.getRecords());
        return page;
    }

    @Override
    public MemberBalanceTransfer detail(Long userId, String id) {
        MemberBalanceTransfer record = this.getById(id);
        if (record == null) {
            throw new CommonException("转账单不存在");
        }
        if (!java.util.Objects.equals(record.getFromUserId(), userId) && !java.util.Objects.equals(record.getToUserId(), userId)) {
            throw new CommonException("无权查看该转账单");
        }
        fillUserInfo(List.of(record));
        return record;
    }

    @Override
    public void processPendingBatch(int limit) {
        Date now = new Date();
        List<MemberBalanceTransfer> pending = this.lambdaQuery()
                .eq(MemberBalanceTransfer::getStatus, STATUS_PENDING)
                .and(w -> w.isNull(MemberBalanceTransfer::getNextRetryAt)
                        .or().le(MemberBalanceTransfer::getNextRetryAt, now))
                .orderByAsc(MemberBalanceTransfer::getCreateTime)
                .last("LIMIT " + Math.max(1, Math.min(limit, 100)))
                .list();
        for (MemberBalanceTransfer item : pending) {
            try {
                processOne(item.getId() == null ? null : String.valueOf(item.getId()));
            } catch (Exception ignored) {
                // processOne 内已记日志并 markRetry；继续下一条
            }
        }
    }

    /**
     * 处理一条 PENDING：CAS 抢成 PROCESSING，失败回滚后按次数重试或退回。
     */
    @Override
    public void processOne(String transferId) {
        try {
            transactionTemplate.executeWithoutResult(status -> doProcessOne(transferId));
        } catch (Exception e) {
            log.warn("异步转账入账失败 id={} err={}", transferId, e.getMessage());
            try {
                transactionTemplate.executeWithoutResult(status ->
                        markRetryOrRefund(transferId, e.getMessage()));
            } catch (Exception markEx) {
                log.warn("异步转账标记重试失败 id={} err={}", transferId, markEx.getMessage());
            }
            throw e instanceof RuntimeException ? (RuntimeException) e : new CommonException(e.getMessage());
        }
    }

    /** CAS 认领 PENDING；认领失败说明别人在处理，直接返回。 */
    private void doProcessOne(String id) {
        boolean claimed = this.update(new LambdaUpdateWrapper<MemberBalanceTransfer>()
                .eq(MemberBalanceTransfer::getId, id)
                .eq(MemberBalanceTransfer::getStatus, STATUS_PENDING)
                .set(MemberBalanceTransfer::getStatus, STATUS_PROCESSING)
                .set(MemberBalanceTransfer::getProcessTime, new Date()));
        if (!claimed) {
            return;
        }
        MemberBalanceTransfer record = this.getById(id);
        if (record == null) {
            return;
        }
        creditToUser(record);
    }

    /** 入对方余额；状态已不是 PROCESSING 则整笔回滚，避免重复入账。 */
    private void creditToUser(MemberBalanceTransfer record) {
        MemberUserExt toExt = lockUserExt(record.getToUserId());
        BigDecimal toBefore = ObjectUtil.defaultIfNull(toExt.getBalance(), BigDecimal.ZERO);
        BigDecimal fee = ObjectUtil.defaultIfNull(record.getServiceFee(), BigDecimal.ZERO);
        BigDecimal arrive = FinanceTransferFeeSupport.arriveAmount(record.getAmount(), fee);
        BigDecimal toAfter = toBefore.add(arrive);
        toExt.setBalance(toAfter);
        memberUserExtService.updateById(toExt);

        boolean finished = this.update(new LambdaUpdateWrapper<MemberBalanceTransfer>()
                .eq(MemberBalanceTransfer::getId, record.getId())
                .eq(MemberBalanceTransfer::getStatus, STATUS_PROCESSING)
                .set(MemberBalanceTransfer::getStatus, STATUS_SUCCESS)
                .set(MemberBalanceTransfer::getToBeforeBalance, toBefore)
                .set(MemberBalanceTransfer::getToAfterBalance, toAfter)
                .set(MemberBalanceTransfer::getFinishTime, new Date())
                .set(MemberBalanceTransfer::getFailReason, null));
        if (!finished) {
            throw new CommonException("转账单状态已变更，跳过入账");
        }
        memberBalanceLogService.appendLog(record.getToUserId(), toExt.getTenantId(),
                MemberBalanceSceneEnum.TRANSFER_IN.getValue(), arrive, toAfter,
                MemberBalanceSceneEnum.TRANSFER_IN.getLabel(), record.getRemark(),
                record.getId(), record.getTransferNo());
        pauseOne(record.getToUserId(), "TRANSFER_IN", record.getTransferNo());
    }

    /**
     * 入账事务回滚后执行：单据仍为 PENDING，累加重试或最终退回。
     */
    private void markRetryOrRefund(String id, String rawReason) {
        MemberBalanceTransfer record = this.getById(id);
        if (record == null || !StrUtil.equals(record.getStatus(), STATUS_PENDING)) {
            return;
        }
        int retry = ObjectUtil.defaultIfNull(record.getRetryCount(), 0) + 1;
        String reason = StrUtil.maxLength(StrUtil.blankToDefault(rawReason, "入账失败"), 250);
        if (retry >= MAX_RETRY) {
            boolean claimed = this.update(new LambdaUpdateWrapper<MemberBalanceTransfer>()
                    .eq(MemberBalanceTransfer::getId, id)
                    .eq(MemberBalanceTransfer::getStatus, STATUS_PENDING)
                    .set(MemberBalanceTransfer::getStatus, STATUS_PROCESSING)
                    .set(MemberBalanceTransfer::getRetryCount, retry)
                    .set(MemberBalanceTransfer::getFailReason, reason)
                    .set(MemberBalanceTransfer::getProcessTime, new Date()));
            if (!claimed) {
                return;
            }
            refundToRole(this.getById(id), reason);
            return;
        }
        Date next = DateUtil.offsetSecond(new Date(),
                RETRY_DELAY_SECONDS[Math.min(retry - 1, RETRY_DELAY_SECONDS.length - 1)]);
        this.update(new LambdaUpdateWrapper<MemberBalanceTransfer>()
                .eq(MemberBalanceTransfer::getId, id)
                .eq(MemberBalanceTransfer::getStatus, STATUS_PENDING)
                .set(MemberBalanceTransfer::getRetryCount, retry)
                .set(MemberBalanceTransfer::getNextRetryAt, next)
                .set(MemberBalanceTransfer::getFailReason, reason));
    }

    /** 没角色 id 说明是会员钱包转出，退回会员余额而不是角色账户。 */
    private void refundToRole(MemberBalanceTransfer record, String reason) {
        if (record == null) {
            return;
        }
        if (record.getFromRoleId() == null) {
            refundToMemberWallet(record, reason);
            return;
        }
        lockRoleAccount(record.getFromRoleId());
        financeMemberSupportApi.credit(record.getFromRoleId(), record.getAmount(),
                FinanceRoleFlowSceneEnum.TRANSFER_IN.getValue(),
                "ROLE_TO_USER_TRANSFER_REFUND",
                record.getId() == null ? null : String.valueOf(record.getId()),
                StrUtil.blankToDefault(reason, "角色转出失败退回"));
        markRefunded(record.getId(), reason);
    }

    private void refundToMemberWallet(MemberBalanceTransfer record, String reason) {
        MemberUserExt fromExt = lockUserExt(record.getFromUserId());
        BigDecimal before = ObjectUtil.defaultIfNull(fromExt.getBalance(), BigDecimal.ZERO);
        if (memberUserExtMapper.creditBalance(record.getFromUserId(), record.getAmount()) != 1) {
            throw new CommonException("退回会员余额失败");
        }
        BigDecimal after = before.add(record.getAmount());
        memberBalanceLogService.appendLog(record.getFromUserId(), fromExt.getTenantId(),
                MemberBalanceSceneEnum.TRANSFER_IN.getValue(), record.getAmount(), after,
                MemberBalanceSceneEnum.TRANSFER_IN.getLabel(), "转账失败退回",
                record.getId(), record.getTransferNo());
        pauseOne(record.getFromUserId(), "TRANSFER_IN", record.getTransferNo());
        markRefunded(record.getId(), reason);
    }

    private void markRefunded(Long id, String reason) {
        boolean refunded = this.update(new LambdaUpdateWrapper<MemberBalanceTransfer>()
                .eq(MemberBalanceTransfer::getId, id)
                .eq(MemberBalanceTransfer::getStatus, STATUS_PROCESSING)
                .set(MemberBalanceTransfer::getStatus, STATUS_REFUNDED)
                .set(MemberBalanceTransfer::getFailReason, reason)
                .set(MemberBalanceTransfer::getFinishTime, new Date()));
        if (!refunded) {
            throw new CommonException("转账单状态已变更，跳过退回");
        }
    }

    private MemberUserExt lockUserExt(Long userId) {
        memberUserExtService.ensureExt(userId, "-1");
        MemberUserExt locked = memberUserExtService.getOne(new QueryWrapper<MemberUserExt>()
                .lambda().eq(MemberUserExt::getId, userId).last("LIMIT 1 FOR UPDATE"));
        if (locked == null) {
            throw new CommonException("用户余额账户不存在");
        }
        return locked;
    }

    private FinanceRoleAccount lockRoleAccount(Long roleId) {
        FinanceRoleAccount locked = financeMemberSupportApi.lockByRoleId(roleId);
        if (locked == null) {
            throw new CommonException("角色账户不存在，roleId={}", roleId);
        }
        return locked;
    }

    private Long requireExistingUserId(Long input) {
        if (input == null) {
            throw new CommonException("用户不存在");
        }
        Long userId = memberUserIdResolveSupport.resolveToInternalIdLong(String.valueOf(input));
        if (userId == null) {
            throw new CommonException("用户不存在");
        }
        validateUserExists(userId);
        return userId;
    }

    private void validateUserExists(Long userId) {
        MemberClientUser user = memberClientUserMapper.selectById(userId);
        if (ObjectUtil.isEmpty(user)) {
            throw new CommonException("用户不存在，id值为：{}", userId);
        }
    }

    private MemberBalanceTransfer findIdempotentTransfer(String clientRequestId) {
        if (StrUtil.isBlank(clientRequestId)) {
            return null;
        }
        return this.lambdaQuery()
                .eq(MemberBalanceTransfer::getClientRequestId, clientRequestId)
                .last("LIMIT 1")
                .one();
    }

    private MemberBalanceTransfer requireSameIdempotentRequest(MemberBalanceTransfer existing, Long fromUserId,
                                                                 MemberBalanceTransferParam param) {
        boolean sameRequest = java.util.Objects.equals(existing.getFromUserId(), fromUserId)
                && java.util.Objects.equals(existing.getToUserId(), param.getToUserId())
                && existing.getAmount() != null && existing.getAmount().compareTo(param.getAmount()) == 0;
        if (!sameRequest) {
            throw new CommonException("幂等键已被其他转账请求使用");
        }
        return existing;
    }

    private Map<Long, MemberUserExt> lockAccounts(Long fromUserId, Long toUserId) {
        List<Long> userIds = Stream.of(fromUserId, toUserId).distinct().sorted(Comparator.naturalOrder()).toList();
        userIds.forEach(userId -> memberUserExtService.ensureExt(userId, "-1"));
        Map<Long, MemberUserExt> result = userIds.stream()
                .map(memberUserExtMapper::selectByIdForUpdate)
                .filter(ObjectUtil::isNotEmpty)
                .collect(Collectors.toMap(MemberUserExt::getId, item -> item));
        if (result.size() != userIds.size()) {
            throw new CommonException("用户余额账户不存在");
        }
        return result;
    }

    private String evaluateRisk(Long fromUserId, BigDecimal amount, BigDecimal fromBefore) {
        if (fromBefore.compareTo(amount) < 0) {
            return MemberBalanceTransferRiskEnum.R5.getCode();
        }
        FinanceTransferLimitRulesResult limits = financeMemberSupportApi.getTransferLimitRules();
        if (limits != null && limits.getSingleLimit() != null && amount.compareTo(limits.getSingleLimit()) > 0) {
            return MemberBalanceTransferRiskEnum.R4.getCode();
        }
        if (limits != null && exceedsAccumulatedLimit(fromUserId, amount, limits.getDailyLimit(), true)) {
            return MemberBalanceTransferRiskEnum.R4.getCode();
        }
        if (limits != null && exceedsAccumulatedLimit(fromUserId, amount, limits.getMonthlyLimit(), false)) {
            return MemberBalanceTransferRiskEnum.R4.getCode();
        }
        return null;
    }

    private boolean exceedsAccumulatedLimit(Long userId, BigDecimal amount, BigDecimal limit, boolean daily) {
        if (limit == null) {
            return false;
        }
        Date now = new Date();
        Date start = daily ? DateUtil.beginOfDay(now) : DateUtil.beginOfMonth(now);
        QueryWrapper<MemberBalanceTransfer> wrapper = new QueryWrapper<>();
        wrapper.lambda().eq(MemberBalanceTransfer::getFromUserId, userId)
                .eq(MemberBalanceTransfer::getStatus, STATUS_SUCCESS)
                .ge(MemberBalanceTransfer::getCreateTime, start);
        wrapper.select("IFNULL(SUM(amount),0) AS totalAmount");
        Map<String, Object> totalMap = this.getMap(wrapper);
        BigDecimal used = toBigDecimal(totalMap == null ? null : totalMap.get("totalAmount"));
        return used.add(amount).compareTo(limit) > 0;
    }

    private MemberBalanceTransfer rejectTransfer(MemberBalanceTransfer record, String riskCode) {
        record.setStatus(STATUS_RISK_REJECTED);
        record.setRiskFlag("Y");
        record.setRiskCode(riskCode);
        record.setRiskReason(MemberBalanceTransferRiskEnum.labelOf(riskCode));
        record.setFromAfterBalance(record.getFromBeforeBalance());
        try {
            this.save(record);
        } catch (DuplicateKeyException e) {
            throw new CommonException("请求处理中，请勿重复提交");
        }
        financeMemberSupportApi.triggerAlert("TRANSFER",
                record.getId(),
                record.getFromUserId(),
                "R4".equals(riskCode) || "R5".equals(riskCode) ? "high" : "medium",
                record.getRiskReason(), "R4".equals(riskCode) ? "ABNORMAL_AMOUNT" : "FREQUENT_TRANSFER");
        return record;
    }

    private BigDecimal toBigDecimal(Object value) {
        if (value == null) {
            return BigDecimal.ZERO;
        }
        if (value instanceof BigDecimal decimal) {
            return decimal;
        }
        return new BigDecimal(String.valueOf(value));
    }

    private void fillUserInfo(List<MemberBalanceTransfer> records) {
        if (ObjectUtil.isEmpty(records)) {
            return;
        }
        List<Long> userIds = records.stream()
                .flatMap(r -> Stream.of(r.getFromUserId(), r.getToUserId()))
                .filter(java.util.Objects::nonNull)
                .distinct()
                .collect(Collectors.toList());
        Map<String, MemberClientUser> userMap = memberClientUserMapper.selectBatchIds(userIds).stream()
                .collect(Collectors.toMap(u -> String.valueOf(u.getId()), u -> u, (a, b) -> a));
        records.forEach(record -> {
            MemberClientUser fromUser = userMap.get(record.getFromUserId() == null ? null : String.valueOf(record.getFromUserId()));
            if (ObjectUtil.isNotEmpty(fromUser)) {
                record.setFromAccount(fromUser.getAccount());
                record.setFromUserName(StrUtil.blankToDefault(fromUser.getName(), fromUser.getNickname()));
            }
            MemberClientUser toUser = userMap.get(record.getToUserId() == null ? null : String.valueOf(record.getToUserId()));
            if (ObjectUtil.isNotEmpty(toUser)) {
                record.setToAccount(toUser.getAccount());
                record.setToUserName(StrUtil.blankToDefault(toUser.getName(), toUser.getNickname()));
            }
        });
    }

    private String relationLabel(String relation) {
        return Arrays.stream(MemberBalanceTransferRelationEnum.values())
                .filter(e -> StrUtil.equals(e.getValue(), relation))
                .map(MemberBalanceTransferRelationEnum::getLabel)
                .findFirst()
                .orElse(relation);
    }

    private String maskPhone(String phone) {
        if (StrUtil.isBlank(phone) || phone.length() < 7) {
            return StrUtil.blankToDefault(phone, "");
        }
        if (phone.length() == 11 && StrUtil.isNumeric(phone)) {
            return phone.substring(0, 3) + "****" + phone.substring(7);
        }
        // 加密存储的手机号不展示明文
        return "****";
    }

    private void pauseOne(Long userId, String scene, String bizKey) {
        LegacyFundExitHook hook = legacyFundExit == null ? null : legacyFundExit.getIfAvailable();
        if (hook != null) {
            hook.pause(userId, scene, bizKey);
        }
    }
}
