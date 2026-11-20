/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.payeechange.service.impl;

import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONArray;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.IdWorker;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vip.ql.common.exception.CommonException;
import vip.ql.common.page.CommonPageRequest;
import vip.ql.finance.modular.payeechange.entity.FinancePayeeChange;
import vip.ql.finance.modular.payeechange.mapper.FinancePayeeChangeMapper;
import vip.ql.finance.modular.payeechange.param.FinancePayeeChangePageParam;
import vip.ql.finance.modular.payeechange.param.FinancePayeeChangeSubmitParam;
import vip.ql.finance.modular.payeechange.service.FinancePayeeChangeService;
import vip.ql.member.api.MemberProfileApi;
import vip.ql.member.api.param.MemberClientUserExtParam;
import vip.ql.member.modular.user.entity.MemberClientUser;
import vip.ql.member.modular.user.mapper.MemberClientUserMapper;

import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 收款账户变更：审核通过前不改原账号。
 */
@Service
public class FinancePayeeChangeServiceImpl extends ServiceImpl<FinancePayeeChangeMapper, FinancePayeeChange>
        implements FinancePayeeChangeService {

    private static final String PENDING = "PENDING";
    private static final String APPROVED = "APPROVED";
    private static final String REJECTED = "REJECTED";

    @Resource
    private MemberProfileApi memberProfileApi;

    @Resource
    private MemberClientUserMapper memberClientUserMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void submit(FinancePayeeChangeSubmitParam param) {
        if (param == null || param.getUserId() == null || StrUtil.hasBlank(param.getPayeeType(), param.getPayeeId(),
                param.getAccountName(), param.getAccountNo())) {
            throw new CommonException("请完整填写变更后的账户");
        }
        FinancePayeeChange pending = findPending(param.getUserId(), param.getPayeeId());
        if (pending == null) {
            pending = new FinancePayeeChange();
            pending.setId(IdWorker.getId());
            pending.setUserId(param.getUserId());
            pending.setPayeeType(param.getPayeeType());
            pending.setPayeeId(param.getPayeeId());
            pending.setStatus(PENDING);
            copy(param, pending);
            this.save(pending);
            return;
        }
        copy(param, pending);
        pending.setRejectReason(null);
        this.updateById(pending);
    }

    @Override
    public FinancePayeeChange findPending(Long userId, String payeeId) {
        if (userId == null || StrUtil.isBlank(payeeId)) {
            return null;
        }
        return this.getOne(new LambdaQueryWrapper<FinancePayeeChange>()
                .eq(FinancePayeeChange::getUserId, userId)
                .eq(FinancePayeeChange::getPayeeId, payeeId)
                .eq(FinancePayeeChange::getStatus, PENDING)
                .orderByDesc(FinancePayeeChange::getId)
                .last("LIMIT 1"));
    }

    @Override
    public Page<FinancePayeeChange> page(FinancePayeeChangePageParam pageParam) {
        FinancePayeeChangePageParam query = pageParam == null ? new FinancePayeeChangePageParam() : pageParam;
        QueryWrapper<FinancePayeeChange> wrapper = new QueryWrapper<FinancePayeeChange>().checkSqlInjection();
        if (StrUtil.isNotBlank(query.getStatus())) {
            wrapper.lambda().eq(FinancePayeeChange::getStatus, query.getStatus());
        }
        if (StrUtil.isNotBlank(query.getPayeeType())) {
            wrapper.lambda().eq(FinancePayeeChange::getPayeeType, query.getPayeeType());
        }
        if (query.getUserId() != null && memberProfileApi != null) {
            Long userId = memberProfileApi.resolveForFilterLong(query.getUserId());
            if (userId == null) {
                return new Page<>();
            }
            wrapper.lambda().eq(FinancePayeeChange::getUserId, userId);
        }
        wrapper.lambda().orderByDesc(FinancePayeeChange::getCreateTime).orderByDesc(FinancePayeeChange::getId);
        Page<FinancePayeeChange> page = this.page(CommonPageRequest.defaultPage(), wrapper);
        fillUser(page.getRecords());
        return page;
    }

    @Override
    public FinancePayeeChange requirePending(Long id) {
        FinancePayeeChange change = id == null ? null : this.getById(id);
        if (change == null || !PENDING.equals(change.getStatus())) {
            throw new CommonException("没有待审核的账户变更");
        }
        return change;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void markApproved(Long id, String auditUserId) {
        FinancePayeeChange change = requirePending(id);
        change.setStatus(APPROVED);
        change.setAuditUser(auditUserId);
        change.setAuditTime(new Date());
        this.updateById(change);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void markRejected(Long id, String auditUserId, String reason) {
        if (StrUtil.isBlank(reason)) {
            throw new CommonException("请填写拒绝原因");
        }
        FinancePayeeChange change = requirePending(id);
        clearJsonPending(change);
        change.setStatus(REJECTED);
        change.setRejectReason(reason.trim());
        change.setAuditUser(auditUserId);
        change.setAuditTime(new Date());
        this.updateById(change);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void applyJsonAccount(FinancePayeeChange change) {
        updateJson(change, true);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void clearJsonPending(FinancePayeeChange change) {
        if (change == null || "bank".equalsIgnoreCase(change.getPayeeType())) {
            return;
        }
        updateJson(change, false);
    }

    private void updateJson(FinancePayeeChange change, boolean applyNew) {
        if (memberProfileApi == null || change == null || change.getUserId() == null) {
            return;
        }
        MemberClientUserExtParam ext = memberProfileApi.getOrCreateClientUserExt(change.getUserId());
        if (ext == null || StrUtil.isBlank(ext.getPayeeAccountsJson())) {
            if (applyNew) {
                throw new CommonException("原收款账户不存在");
            }
            return;
        }
        JSONArray accounts = JSONUtil.parseArray(ext.getPayeeAccountsJson());
        boolean found = false;
        for (int i = 0; i < accounts.size(); i++) {
            JSONObject account = JSONUtil.parseObj(accounts.get(i));
            if (!change.getPayeeId().equals(account.getStr("id"))) {
                continue;
            }
            found = true;
            if (applyNew) {
                account.set("accountNo", change.getAccountNo());
                account.set("accountName", change.getAccountName());
                if (StrUtil.isNotBlank(change.getBankName())) {
                    account.set("bankName", change.getBankName());
                }
                if (change.getBranchName() != null) {
                    account.set("branchName", change.getBranchName());
                }
            }
            account.remove("changeStatus");
            account.remove("pendingAccountNo");
            account.remove("pendingAccountName");
            account.remove("pendingBankName");
            account.remove("pendingBranchName");
            accounts.set(i, account);
            break;
        }
        if (applyNew && !found) {
            throw new CommonException("原收款账户不存在");
        }
        MemberClientUserExtParam update = new MemberClientUserExtParam();
        update.setUserId(change.getUserId());
        update.setPayeeAccountsJson(accounts.toString());
        memberProfileApi.upsertClientUserExt(update);
    }

    private void copy(FinancePayeeChangeSubmitParam param, FinancePayeeChange target) {
        target.setOldAccountName(StrUtil.trim(param.getOldAccountName()));
        target.setOldAccountNo(StrUtil.trim(param.getOldAccountNo()));
        target.setOldBankName(StrUtil.trim(param.getOldBankName()));
        target.setAccountName(StrUtil.trim(param.getAccountName()));
        target.setAccountNo(StrUtil.trim(param.getAccountNo()));
        target.setBankName(StrUtil.trim(param.getBankName()));
        target.setBranchName(StrUtil.trim(param.getBranchName()));
    }

    private void fillUser(List<FinancePayeeChange> records) {
        if (ObjectUtil.isEmpty(records) || memberClientUserMapper == null) {
            return;
        }
        List<Long> userIds = records.stream().map(FinancePayeeChange::getUserId).distinct().collect(Collectors.toList());
        Map<Long, MemberClientUser> users = memberClientUserMapper.selectBatchIds(userIds).stream()
                .collect(Collectors.toMap(MemberClientUser::getId, user -> user, (left, right) -> left));
        for (FinancePayeeChange record : records) {
            MemberClientUser user = users.get(record.getUserId());
            if (user == null) {
                continue;
            }
            record.setCid(user.getCid());
            record.setPhone(user.getPhone());
            record.setUserName(StrUtil.blankToDefault(user.getNickname(), user.getName()));
        }
    }
}
