/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.member.modular.blacklist.service.impl;

import cn.hutool.core.collection.CollStreamUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vip.ql.auth.core.enums.ClientUserStatusEnum;
import vip.ql.auth.core.util.StpClientUtil;
import vip.ql.common.exception.CommonException;
import vip.ql.common.page.CommonPageRequest;
import vip.ql.member.modular.blacklist.entity.MemberUserBlacklist;
import vip.ql.member.modular.blacklist.mapper.MemberUserBlacklistMapper;
import vip.ql.member.modular.blacklist.param.*;
import vip.ql.member.modular.blacklist.service.MemberUserBlacklistService;
import vip.ql.member.modular.user.entity.MemberClientUser;
import vip.ql.member.modular.user.mapper.MemberClientUserMapper;
import vip.ql.member.modular.user.entity.MemberUserExt;
import vip.ql.member.modular.user.enums.MemberIdentityTagEnum;
import vip.ql.member.modular.user.mapper.MemberUserExtMapper;
import vip.ql.member.modular.user.support.MemberUserIdResolveSupport;

import java.io.Serializable;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 会员用户黑名单服务实现
 *
 * @author lyq
 */
@Service
public class MemberUserBlacklistServiceImpl extends ServiceImpl<MemberUserBlacklistMapper, MemberUserBlacklist>
        implements MemberUserBlacklistService {

    @Resource
    private MemberClientUserMapper memberClientUserMapper;

    @Resource
    private MemberUserExtMapper memberUserExtMapper;

    @Resource
    private MemberUserIdResolveSupport memberUserIdResolveSupport;

    @Override
    public Page<MemberUserBlacklist> page(MemberUserBlacklistPageParam pageParam) {
        QueryWrapper<MemberUserBlacklist> queryWrapper = new QueryWrapper<MemberUserBlacklist>().checkSqlInjection();
        if (ObjectUtil.isNotEmpty(pageParam.getUserId())) {
            queryWrapper.lambda().eq(MemberUserBlacklist::getUserId,
                    memberUserIdResolveSupport.resolveForFilter(pageParam.getUserId()));
        }
        queryWrapper.lambda().orderByDesc(MemberUserBlacklist::getCreateTime);
        Page<MemberUserBlacklist> page = this.page(CommonPageRequest.defaultPage(), queryWrapper);
        fillUserName(page.getRecords());
        return page;
    }

    /**
     * 拉黑：已在名单里拒绝重复加；disabled=Y 会同步禁登录并踢下线。
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public void add(MemberUserBlacklistAddParam addParam) {
        MemberClientUser clientUser = memberClientUserMapper.selectById(addParam.getUserId());
        if (ObjectUtil.isEmpty(clientUser)) {
            throw new CommonException("用户不存在，userId值为：{}", addParam.getUserId());
        }
        long exists = this.count(new LambdaQueryWrapper<MemberUserBlacklist>()
                .eq(MemberUserBlacklist::getUserId, addParam.getUserId()));
        if (exists > 0) {
            throw new CommonException("该用户已在黑名单中");
        }
        MemberUserBlacklist blacklist = new MemberUserBlacklist();
        blacklist.setUserId(addParam.getUserId());
        blacklist.setCanPay(normalizeFlag(addParam.getCanPay(), "N"));
        blacklist.setCanPointsExchange(normalizeFlag(addParam.getCanPointsExchange(), "N"));
        blacklist.setDisabled(normalizeFlag(addParam.getDisabled(), "N"));
        blacklist.setCanWithdraw(normalizeFlag(addParam.getCanWithdraw(), "N"));
        blacklist.setCanTransfer(normalizeFlag(addParam.getCanTransfer(), "N"));
        blacklist.setReasonCategory(addParam.getReasonCategory());
        blacklist.setReason(addParam.getReason());
        blacklist.setDuration(addParam.getDuration());
        blacklist.setOperatorName(addParam.getOperatorName());
        this.save(blacklist);
        syncLoginDisabled(addParam.getUserId(), blacklist.getDisabled());
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void edit(MemberUserBlacklistEditParam editParam) {
        MemberUserBlacklist blacklist = this.queryEntity(editParam.getId());
        if (ObjectUtil.isNotEmpty(editParam.getCanPay())) {
            blacklist.setCanPay(normalizeFlag(editParam.getCanPay(), blacklist.getCanPay()));
        }
        if (ObjectUtil.isNotEmpty(editParam.getCanPointsExchange())) {
            blacklist.setCanPointsExchange(normalizeFlag(editParam.getCanPointsExchange(), blacklist.getCanPointsExchange()));
        }
        if (ObjectUtil.isNotEmpty(editParam.getDisabled())) {
            blacklist.setDisabled(normalizeFlag(editParam.getDisabled(), blacklist.getDisabled()));
        }
        if (ObjectUtil.isNotEmpty(editParam.getCanWithdraw())) {
            blacklist.setCanWithdraw(normalizeFlag(editParam.getCanWithdraw(), blacklist.getCanWithdraw()));
        }
        if (ObjectUtil.isNotEmpty(editParam.getCanTransfer())) {
            blacklist.setCanTransfer(normalizeFlag(editParam.getCanTransfer(), blacklist.getCanTransfer()));
        }
        if (StrUtil.isNotBlank(editParam.getReasonCategory())) blacklist.setReasonCategory(editParam.getReasonCategory());
        if (StrUtil.isNotBlank(editParam.getReason())) blacklist.setReason(editParam.getReason());
        if (StrUtil.isNotBlank(editParam.getDuration())) blacklist.setDuration(editParam.getDuration());
        this.updateById(blacklist);
        syncLoginDisabled(blacklist.getUserId(), blacklist.getDisabled());
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void delete(List<MemberUserBlacklistIdParam> idParamList) {
        for (MemberUserBlacklistIdParam idParam : idParamList) {
            MemberUserBlacklist blacklist = this.getById(idParam.getId());
            this.removeById(idParam.getId());
            if (blacklist != null) {
                syncLoginDisabled(blacklist.getUserId(), "N");
            }
        }
    }

    @Override
    public MemberUserBlacklist detail(MemberUserBlacklistIdParam idParam) {
        MemberUserBlacklist blacklist = this.queryEntity(idParam.getId());
        fillUserName(List.of(blacklist));
        return blacklist;
    }

    @Override
    public MemberUserBlacklist queryEntity(Serializable id) {
        MemberUserBlacklist blacklist = this.getById(id);
        if (ObjectUtil.isEmpty(blacklist)) {
            throw new CommonException("黑名单记录不存在，id值为：{}", id);
        }
        return blacklist;
    }

    @Override
    public boolean canPay(Long userId) {
        return flagEnabled(getByUserId(userId), MemberUserBlacklist::getCanPay);
    }

    @Override
    public boolean canPointsExchange(Long userId) {
        return flagEnabled(getByUserId(userId), MemberUserBlacklist::getCanPointsExchange);
    }

    @Override
    public boolean canWithdraw(Long userId) {
        return flagEnabled(getByUserId(userId), MemberUserBlacklist::getCanWithdraw);
    }

    @Override
    public boolean canTransfer(Long userId) {
        return flagEnabled(getByUserId(userId), MemberUserBlacklist::getCanTransfer);
    }

    @Override
    public boolean isDisabled(Long userId) {
        MemberUserBlacklist blacklist = getByUserId(userId);
        return blacklist != null && "Y".equalsIgnoreCase(blacklist.getDisabled());
    }

    @Override
    public void assertCanPay(Long userId) {
        if (!canPay(userId)) {
            throw new CommonException("当前账号无法支付");
        }
    }

    @Override
    public void assertCanWithdraw(Long userId) {
        if (!canWithdraw(userId)) {
            throw new CommonException("当前账号无法提现");
        }
    }

    @Override
    public void assertCanTransfer(Long userId) {
        if (!canTransfer(userId)) {
            throw new CommonException("当前账号无法转赠");
        }
    }

    /**
     * 抽奖追回失败时冻结提现：已有名单只改 canWithdraw，没有就补一条只禁提现的记录。
     */
    @Transactional(rollbackFor = Exception.class, propagation = org.springframework.transaction.annotation.Propagation.REQUIRES_NEW)
    @Override
    public void freezeWithdraw(Long userId, String reason) {
        if (userId == null) {
            return;
        }
        String freezeReason = StrUtil.blankToDefault(reason, "首单抽奖追回失败");
        MemberUserBlacklist existing = getByUserId(userId);
        if (existing != null) {
            existing.setCanWithdraw("N");
            existing.setReason(freezeReason);
            if (StrUtil.isBlank(existing.getReasonCategory())) {
                existing.setReasonCategory("LOTTERY_CLAWBACK");
            }
            this.updateById(existing);
            return;
        }
        MemberUserBlacklist blacklist = new MemberUserBlacklist();
        blacklist.setUserId(userId);
        blacklist.setCanPay("Y");
        blacklist.setCanPointsExchange("Y");
        blacklist.setDisabled("N");
        blacklist.setCanWithdraw("N");
        blacklist.setCanTransfer("Y");
        blacklist.setReasonCategory("LOTTERY_CLAWBACK");
        blacklist.setReason(freezeReason);
        blacklist.setDuration("长期");
        blacklist.setOperatorName("SYSTEM");
        this.save(blacklist);
    }

    private MemberUserBlacklist getByUserId(Long userId) {
        if (userId == null) {
            return null;
        }
        return this.getOne(new LambdaQueryWrapper<MemberUserBlacklist>()
                .eq(MemberUserBlacklist::getUserId, userId), false);
    }

    private void fillUserName(List<MemberUserBlacklist> records) {
        if (ObjectUtil.isEmpty(records)) {
            return;
        }
        List<Long> userIds = CollStreamUtil.toList(records, MemberUserBlacklist::getUserId);
        Map<String, MemberClientUser> userMap = memberClientUserMapper.selectBatchIds(userIds).stream()
                .collect(Collectors.toMap(u -> String.valueOf(u.getId()), u -> u, (a, b) -> a));
        Map<String, MemberUserExt> extMap = memberUserExtMapper.selectBatchIds(userIds).stream()
                .collect(Collectors.toMap(item -> String.valueOf(item.getId()), item -> item, (a, b) -> a));
        for (MemberUserBlacklist record : records) {
            MemberClientUser user = userMap.get(record.getUserId() == null ? null : String.valueOf(record.getUserId()));
            if (user != null) {
                record.setUserName(StrUtil.blankToDefault(user.getNickname(), user.getName()));
                record.setCid(user.getCid());
            }
            MemberUserExt ext = extMap.get(record.getUserId() == null ? null : String.valueOf(record.getUserId()));
            record.setRoleType(ext == null ? "用户" : StrUtil.blankToDefault(MemberIdentityTagEnum.getLabel(ext.getIdentityTag()), "用户"));
        }
    }

    private String normalizeFlag(String value, String defaultValue) {
        if (StrUtil.isBlank(value)) {
            return defaultValue;
        }
        return "Y".equalsIgnoreCase(value) ? "Y" : "N";
    }

    private boolean flagEnabled(MemberUserBlacklist blacklist, java.util.function.Function<MemberUserBlacklist, String> getter) {
        if (blacklist == null) {
            return true;
        }
        return "Y".equalsIgnoreCase(getter.apply(blacklist));
    }

    /** 禁登录时踢 C 端会话；无登录态忽略。 */
    private void syncLoginDisabled(Long userId, String disabled) {
        if (userId == null) {
            return;
        }
        MemberClientUser clientUser = memberClientUserMapper.selectById(userId);
        if (clientUser == null) {
            return;
        }
        boolean disableLogin = "Y".equalsIgnoreCase(disabled);
        clientUser.setUserStatus(disableLogin
                ? ClientUserStatusEnum.DISABLED.getValue()
                : ClientUserStatusEnum.ENABLE.getValue());
        memberClientUserMapper.updateById(clientUser);
        if (disableLogin) {
            try {
                StpClientUtil.logout(userId);
            } catch (Exception ignored) {
                // 无登录态或测试环境未初始化 Sa-Token
            }
        }
    }
}
