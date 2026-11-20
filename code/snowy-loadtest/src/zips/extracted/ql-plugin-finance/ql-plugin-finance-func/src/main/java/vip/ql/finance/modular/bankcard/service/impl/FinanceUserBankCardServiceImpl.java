/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.bankcard.service.impl;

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
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vip.ql.common.exception.CommonException;
import vip.ql.common.page.CommonPageRequest;
import vip.ql.finance.modular.bankcard.FinanceUserBankCardRules;
import vip.ql.finance.modular.bankcard.entity.FinanceUserBankCard;
import vip.ql.finance.modular.bankcard.mapper.FinanceUserBankCardMapper;
import vip.ql.finance.modular.bankcard.param.FinanceUserBankCardAuditParam;
import vip.ql.finance.modular.bankcard.param.FinanceUserBankCardPageParam;
import vip.ql.finance.modular.bankcard.param.FinanceUserBankCardSubmitParam;
import vip.ql.finance.modular.bankcard.result.FinanceUserBankCardClientResult;
import vip.ql.finance.modular.bankcard.service.FinanceUserBankCardService;
import vip.ql.finance.modular.payeechange.param.FinancePayeeChangeSubmitParam;
import vip.ql.finance.modular.payeechange.service.FinancePayeeChangeService;
import vip.ql.member.api.MemberProfileApi;
import vip.ql.member.api.param.MemberClientUserExtParam;
import vip.ql.member.modular.user.entity.MemberClientUser;
import vip.ql.member.modular.user.entity.MemberClientUserExt;
import vip.ql.member.modular.user.mapper.MemberClientUserExtMapper;
import vip.ql.member.modular.user.mapper.MemberClientUserMapper;

import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.stream.Collectors;

/**
 * 用户银行卡：绑定和解绑都要审核，卡号占用后不能给其他用户。
 */
@Slf4j
@Service
public class FinanceUserBankCardServiceImpl extends ServiceImpl<FinanceUserBankCardMapper, FinanceUserBankCard>
        implements FinanceUserBankCardService {

    private final AtomicBoolean legacyImported = new AtomicBoolean(false);

    @Resource
    private MemberProfileApi memberProfileApi;

    @Resource
    private MemberClientUserExtMapper memberClientUserExtMapper;

    @Resource
    private MemberClientUserMapper memberClientUserMapper;

    @Resource
    private FinancePayeeChangeService financePayeeChangeService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void submit(Long userId, FinanceUserBankCardSubmitParam param) {
        if (userId == null || param == null) {
            throw new CommonException("请填写银行卡信息");
        }
        if (StrUtil.isBlank(param.getAccountName()) || StrUtil.isBlank(param.getBankName())) {
            throw new CommonException("请完整填写持卡人和开户银行");
        }
        importLegacyOnce();
        String cardNo = FinanceUserBankCardRules.normalizeCardNo(param.getAccountNo());
        FinanceUserBankCard editing = findOwn(userId, param.getId());
        if (editing != null && FinanceUserBankCardRules.BIND_PENDING.equals(editing.getStatus())) {
            rewritePending(editing, param, cardNo);
            return;
        }
        if (editing != null && FinanceUserBankCardRules.BOUND.equals(editing.getStatus())) {
            if (sameBoundCard(editing, param, cardNo)) {
                return;
            }
            FinancePayeeChangeSubmitParam change = new FinancePayeeChangeSubmitParam();
            change.setUserId(userId);
            change.setPayeeType("bank");
            change.setPayeeId(editing.getPayeeId());
            change.setOldAccountName(editing.getAccountName());
            change.setOldAccountNo(editing.getCardNo());
            change.setOldBankName(editing.getBankName());
            change.setAccountName(param.getAccountName());
            change.setAccountNo(cardNo);
            change.setBankName(param.getBankName());
            change.setBranchName(param.getBranchName());
            financePayeeChangeService.submit(change);
            return;
        }
        if (editing != null && FinanceUserBankCardRules.USABLE.contains(editing.getStatus())) {
            throw new CommonException("已绑定的银行卡不能直接修改，请先申请解绑");
        }
        FinanceUserBankCard occupied = findLocked(cardNo);
        FinanceUserBankCard reusable = FinanceUserBankCardRules.prepareResubmit(occupied, userId);
        if (reusable != null) {
            fillSubmit(reusable, param, cardNo);
            reusable.setStatus(FinanceUserBankCardRules.BIND_PENDING);
            reusable.setRejectReason(null);
            reusable.setSubmitTime(new Date());
            this.updateById(reusable);
            return;
        }
        FinanceUserBankCard created = new FinanceUserBankCard();
        created.setId(IdWorker.getId());
        created.setUserId(userId);
        created.setPayeeId(String.valueOf(created.getId()));
        fillSubmit(created, param, cardNo);
        created.setStatus(FinanceUserBankCardRules.BIND_PENDING);
        created.setSubmitTime(new Date());
        try {
            this.save(created);
        } catch (DuplicateKeyException ex) {
            throw new CommonException("该银行卡已有绑定记录，不能重复提交");
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean handleClientRemove(Long userId, String payeeId) {
        importLegacyOnce();
        FinanceUserBankCard card = findOwn(userId, payeeId);
        if (card == null) {
            return false;
        }
        if (FinanceUserBankCardRules.BIND_PENDING.equals(card.getStatus())) {
            card.setStatus(FinanceUserBankCardRules.BIND_REJECTED);
            card.setRejectReason("用户撤回绑定申请");
            card.setAuditTime(new Date());
            this.updateById(card);
            return true;
        }
        if (FinanceUserBankCardRules.UNBIND_PENDING.equals(card.getStatus())) {
            throw new CommonException("解绑审核中，请等待");
        }
        if (FinanceUserBankCardRules.UNBOUND.equals(card.getStatus())) {
            throw new CommonException("该银行卡已解绑");
        }
        if (!FinanceUserBankCardRules.BOUND.equals(card.getStatus())) {
            throw new CommonException("该银行卡当前不能解绑");
        }
        card.setStatus(FinanceUserBankCardRules.UNBIND_PENDING);
        card.setRejectReason(null);
        card.setSubmitTime(new Date());
        this.updateById(card);
        return true;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean markDefaultIfBank(Long userId, String payeeId) {
        importLegacyOnce();
        FinanceUserBankCard card = findOwn(userId, payeeId);
        if (card == null) {
            return false;
        }
        if (!FinanceUserBankCardRules.USABLE.contains(card.getStatus())
                && !FinanceUserBankCardRules.BIND_PENDING.equals(card.getStatus())) {
            throw new CommonException("该银行卡当前不能设为默认");
        }
        List<FinanceUserBankCard> mine = this.list(new LambdaQueryWrapper<FinanceUserBankCard>()
                .eq(FinanceUserBankCard::getUserId, userId)
                .in(FinanceUserBankCard::getStatus, FinanceUserBankCardRules.BIND_PENDING,
                        FinanceUserBankCardRules.BOUND, FinanceUserBankCardRules.UNBIND_PENDING));
        for (FinanceUserBankCard item : mine) {
            item.setIsDefault(Objects.equals(item.getId(), card.getId()) ? "Y" : "N");
        }
        this.updateBatchById(mine);
        if (FinanceUserBankCardRules.USABLE.contains(card.getStatus())) {
            syncPayeeJson(userId);
        }
        return true;
    }

    @Override
    public List<FinanceUserBankCardClientResult> listClient(Long userId) {
        importLegacyOnce();
        if (userId == null) {
            return List.of();
        }
        return this.list(new LambdaQueryWrapper<FinanceUserBankCard>()
                        .eq(FinanceUserBankCard::getUserId, userId)
                        .orderByDesc(FinanceUserBankCard::getSubmitTime)
                        .orderByDesc(FinanceUserBankCard::getId))
                .stream()
                .map(this::toClient)
                .collect(Collectors.toList());
    }

    @Override
    public Page<FinanceUserBankCard> page(FinanceUserBankCardPageParam pageParam) {
        importLegacyOnce();
        FinanceUserBankCardPageParam query = pageParam == null ? new FinanceUserBankCardPageParam() : pageParam;
        QueryWrapper<FinanceUserBankCard> wrapper = new QueryWrapper<FinanceUserBankCard>().checkSqlInjection();
        if (query.getUserId() != null && memberProfileApi != null) {
            Long userId = memberProfileApi.resolveForFilterLong(query.getUserId());
            if (userId == null) {
                return new Page<>();
            }
            wrapper.lambda().eq(FinanceUserBankCard::getUserId, userId);
        }
        if (StrUtil.isNotBlank(query.getStatus())) {
            wrapper.lambda().eq(FinanceUserBankCard::getStatus, query.getStatus());
        }
        if (StrUtil.isNotBlank(query.getCardNo())) {
            String digits = query.getCardNo().replaceAll("\\D", "");
            if (StrUtil.isNotBlank(digits)) {
                wrapper.lambda().like(FinanceUserBankCard::getCardNo, digits);
            }
        }
        wrapper.lambda().orderByDesc(FinanceUserBankCard::getSubmitTime).orderByDesc(FinanceUserBankCard::getId);
        Page<FinanceUserBankCard> page = this.page(CommonPageRequest.defaultPage(), wrapper);
        fillUser(page.getRecords());
        return page;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void auditPass(String auditUserId, FinanceUserBankCardAuditParam param) {
        FinanceUserBankCard card = require(param.getId());
        Date now = new Date();
        if (FinanceUserBankCardRules.BIND_PENDING.equals(card.getStatus())) {
            card.setStatus(FinanceUserBankCardRules.BOUND);
        } else if (FinanceUserBankCardRules.UNBIND_PENDING.equals(card.getStatus())) {
            card.setStatus(FinanceUserBankCardRules.UNBOUND);
            card.setIsDefault("N");
        } else {
            throw new CommonException("当前状态不能审核通过");
        }
        card.setAuditUser(auditUserId);
        card.setAuditTime(now);
        card.setRejectReason(StrUtil.blankToDefault(param.getAuditRemark(), null));
        this.updateById(card);
        syncPayeeJson(card.getUserId());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void auditReject(String auditUserId, FinanceUserBankCardAuditParam param) {
        FinanceUserBankCard card = require(param.getId());
        if (StrUtil.isBlank(param.getAuditRemark())) {
            throw new CommonException("请填写拒绝原因");
        }
        if (FinanceUserBankCardRules.BIND_PENDING.equals(card.getStatus())) {
            card.setStatus(FinanceUserBankCardRules.BIND_REJECTED);
        } else if (FinanceUserBankCardRules.UNBIND_PENDING.equals(card.getStatus())) {
            card.setStatus(FinanceUserBankCardRules.BOUND);
        } else {
            throw new CommonException("当前状态不能拒绝");
        }
        card.setAuditUser(auditUserId);
        card.setAuditTime(new Date());
        card.setRejectReason(param.getAuditRemark());
        this.updateById(card);
        if (FinanceUserBankCardRules.BOUND.equals(card.getStatus())) {
            syncPayeeJson(card.getUserId());
        }
    }

    private void rewritePending(FinanceUserBankCard editing, FinanceUserBankCardSubmitParam param, String cardNo) {
        if (!cardNo.equals(editing.getCardNo())) {
            FinanceUserBankCard occupied = findLocked(cardNo);
            if (occupied != null && !Objects.equals(occupied.getId(), editing.getId())) {
                FinanceUserBankCardRules.prepareResubmit(occupied, editing.getUserId());
            }
        }
        fillSubmit(editing, param, cardNo);
        editing.setSubmitTime(new Date());
        editing.setRejectReason(null);
        try {
            this.updateById(editing);
        } catch (DuplicateKeyException ex) {
            throw new CommonException("该银行卡已有绑定记录，不能重复提交");
        }
    }

    private void fillSubmit(FinanceUserBankCard card, FinanceUserBankCardSubmitParam param, String cardNo) {
        card.setAccountName(param.getAccountName().trim());
        card.setBankName(param.getBankName().trim());
        card.setCardNo(cardNo);
        card.setBranchName(StrUtil.trim(param.getBranchName()));
        card.setIsDefault(Boolean.TRUE.equals(param.getIsDefault()) ? "Y" : "N");
    }

    private FinanceUserBankCard require(Long id) {
        FinanceUserBankCard card = id == null ? null : this.getById(id);
        if (card == null) {
            throw new CommonException("银行卡记录不存在");
        }
        return card;
    }

    private FinanceUserBankCard findOwn(Long userId, String payeeId) {
        if (userId == null || StrUtil.isBlank(payeeId)) {
            return null;
        }
        return this.getOne(new LambdaQueryWrapper<FinanceUserBankCard>()
                .eq(FinanceUserBankCard::getUserId, userId)
                .eq(FinanceUserBankCard::getPayeeId, payeeId)
                .last("LIMIT 1"));
    }

    private FinanceUserBankCard findLocked(String cardNo) {
        return this.getOne(new LambdaQueryWrapper<FinanceUserBankCard>()
                .eq(FinanceUserBankCard::getCardNo, cardNo)
                .in(FinanceUserBankCard::getStatus, FinanceUserBankCardRules.LOCKED)
                .last("LIMIT 1"));
    }

    private FinanceUserBankCardClientResult toClient(FinanceUserBankCard card) {
        FinanceUserBankCardClientResult result = new FinanceUserBankCardClientResult();
        result.setId(card.getPayeeId());
        result.setAccountName(card.getAccountName());
        result.setBankName(card.getBankName());
        result.setAccountNo(card.getCardNo());
        result.setBranchName(card.getBranchName());
        result.setIsDefault("Y".equalsIgnoreCase(card.getIsDefault()));
        result.setAuditStatus(card.getStatus());
        result.setAuditStatusLabel(FinanceUserBankCardRules.statusLabel(card.getStatus()));
        result.setRejectReason(card.getRejectReason());
        if (financePayeeChangeService != null
                && financePayeeChangeService.findPending(card.getUserId(), card.getPayeeId()) != null) {
            result.setChangeStatus("PENDING");
        }
        return result;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void applyBoundChange(Long userId, String payeeId, String accountName, String bankName, String accountNo,
                                 String branchName) {
        importLegacyOnce();
        FinanceUserBankCard card = findOwn(userId, payeeId);
        if (card == null || !FinanceUserBankCardRules.BOUND.equals(card.getStatus())) {
            throw new CommonException("银行卡不存在或未绑定");
        }
        String cardNo = FinanceUserBankCardRules.normalizeCardNo(accountNo);
        if (!cardNo.equals(card.getCardNo())) {
            FinanceUserBankCard occupied = findLocked(cardNo);
            if (occupied != null && !occupied.getId().equals(card.getId())) {
                throw new CommonException("该银行卡已绑定过其他用户，不能再次绑定");
            }
        }
        card.setAccountName(StrUtil.trim(accountName));
        card.setBankName(StrUtil.trim(bankName));
        card.setCardNo(cardNo);
        card.setBranchName(StrUtil.trim(branchName));
        this.updateById(card);
        syncPayeeJson(userId);
    }

    private boolean sameBoundCard(FinanceUserBankCard card, FinanceUserBankCardSubmitParam param, String cardNo) {
        return cardNo.equals(card.getCardNo())
                && StrUtil.equals(StrUtil.trim(param.getAccountName()), StrUtil.trim(card.getAccountName()))
                && StrUtil.equals(StrUtil.trim(param.getBankName()), StrUtil.trim(card.getBankName()))
                && StrUtil.equals(StrUtil.trim(param.getBranchName()), StrUtil.trim(card.getBranchName()));
    }

    private void fillUser(List<FinanceUserBankCard> records) {
        if (ObjectUtil.isEmpty(records) || memberClientUserMapper == null) {
            return;
        }
        List<Long> userIds = records.stream().map(FinanceUserBankCard::getUserId).distinct().collect(Collectors.toList());
        Map<Long, MemberClientUser> users = memberClientUserMapper.selectBatchIds(userIds).stream()
                .collect(Collectors.toMap(MemberClientUser::getId, user -> user, (left, right) -> left));
        for (FinanceUserBankCard record : records) {
            MemberClientUser user = users.get(record.getUserId());
            if (user == null) {
                continue;
            }
            record.setCid(user.getCid());
            record.setPhone(user.getPhone());
            record.setUserName(StrUtil.blankToDefault(user.getNickname(), user.getName()));
        }
    }

    /** 审核通过的卡写入收款账户，解绑通过后从收款账户移除。待审绑定先不给提现用。 */
    private void syncPayeeJson(Long userId) {
        if (memberProfileApi == null || userId == null) {
            return;
        }
        MemberClientUserExtParam ext = memberProfileApi.getOrCreateClientUserExt(userId);
        if (ext == null) {
            return;
        }
        JSONArray stored = StrUtil.isBlank(ext.getPayeeAccountsJson())
                ? new JSONArray() : JSONUtil.parseArray(ext.getPayeeAccountsJson());
        List<FinanceUserBankCard> usable = this.list(new LambdaQueryWrapper<FinanceUserBankCard>()
                .eq(FinanceUserBankCard::getUserId, userId)
                .in(FinanceUserBankCard::getStatus, FinanceUserBankCardRules.USABLE)
                .orderByAsc(FinanceUserBankCard::getId));
        int defaultIndex = 0;
        for (int i = 0; i < usable.size(); i++) {
            if ("Y".equalsIgnoreCase(usable.get(i).getIsDefault())) {
                defaultIndex = i;
                break;
            }
        }
        JSONArray next = new JSONArray();
        for (Object item : stored) {
            JSONObject account = JSONUtil.parseObj(item);
            if (!"bank".equalsIgnoreCase(account.getStr("type"))) {
                next.add(account);
            }
        }
        for (int i = 0; i < usable.size(); i++) {
            FinanceUserBankCard card = usable.get(i);
            boolean isDefault = i == defaultIndex;
            String flag = isDefault ? "Y" : "N";
            if (!flag.equalsIgnoreCase(card.getIsDefault())) {
                card.setIsDefault(flag);
                this.updateById(card);
            }
            next.add(toPayeeJson(card, isDefault));
        }
        MemberClientUserExtParam update = new MemberClientUserExtParam();
        update.setUserId(userId);
        update.setPayeeAccountsJson(next.toString());
        memberProfileApi.upsertClientUserExt(update);
    }

    private JSONObject toPayeeJson(FinanceUserBankCard card, boolean isDefault) {
        JSONObject account = new JSONObject();
        account.set("id", card.getPayeeId());
        account.set("type", "bank");
        account.set("bankName", card.getBankName());
        account.set("accountNo", card.getCardNo());
        account.set("accountName", card.getAccountName());
        account.set("branchName", card.getBranchName());
        account.set("isDefault", isDefault);
        return account;
    }

    private void importLegacyOnce() {
        if (memberClientUserExtMapper == null || !legacyImported.compareAndSet(false, true)) {
            return;
        }
        try {
            List<MemberClientUserExt> rows = memberClientUserExtMapper.selectList(new LambdaQueryWrapper<MemberClientUserExt>()
                    .select(MemberClientUserExt::getUserId, MemberClientUserExt::getPayeeAccountsJson)
                    .like(MemberClientUserExt::getPayeeAccountsJson, "\"bank\""));
            for (MemberClientUserExt row : rows) {
                importUserBanks(row);
            }
        } catch (RuntimeException ex) {
            legacyImported.set(false);
            log.warn("导入历史银行卡失败", ex);
        }
    }

    private void importUserBanks(MemberClientUserExt row) {
        if (row == null || row.getUserId() == null || StrUtil.isBlank(row.getPayeeAccountsJson())) {
            return;
        }
        JSONArray accounts;
        try {
            accounts = JSONUtil.parseArray(row.getPayeeAccountsJson());
        } catch (RuntimeException ex) {
            return;
        }
        for (Object item : accounts) {
            JSONObject account = JSONUtil.parseObj(item);
            if (!"bank".equalsIgnoreCase(account.getStr("type"))) {
                continue;
            }
            String cardNo;
            try {
                cardNo = FinanceUserBankCardRules.normalizeCardNo(account.getStr("accountNo"));
            } catch (CommonException ex) {
                continue;
            }
            if (findLocked(cardNo) != null || StrUtil.isBlank(account.getStr("id"))) {
                continue;
            }
            FinanceUserBankCard card = new FinanceUserBankCard();
            card.setId(IdWorker.getId());
            card.setUserId(row.getUserId());
            card.setPayeeId(account.getStr("id"));
            card.setAccountName(StrUtil.blankToDefault(account.getStr("accountName"), "持卡人"));
            card.setBankName(StrUtil.blankToDefault(account.getStr("bankName"), "银行卡"));
            card.setCardNo(cardNo);
            card.setBranchName(account.getStr("branchName"));
            card.setStatus(FinanceUserBankCardRules.BOUND);
            card.setIsDefault(Boolean.TRUE.equals(account.getBool("isDefault")) ? "Y" : "N");
            card.setSubmitTime(new Date());
            try {
                this.save(card);
            } catch (DuplicateKeyException ex) {
                log.info("历史银行卡号已被占用，跳过 userId={} cardNo={}", row.getUserId(), cardNo);
            }
        }
    }
}
