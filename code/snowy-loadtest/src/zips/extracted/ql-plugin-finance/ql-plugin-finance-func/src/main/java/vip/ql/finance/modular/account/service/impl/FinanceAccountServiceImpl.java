/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.account.service.impl;

import cn.hutool.core.date.DatePattern;
import cn.hutool.core.date.DateTime;
import cn.hutool.core.io.FileUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.excel.EasyExcel;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import vip.ql.common.exception.CommonException;
import vip.ql.common.page.CommonPageRequest;
import vip.ql.common.util.CommonDownloadUtil;
import vip.ql.common.util.CommonResponseUtil;
import vip.ql.finance.modular.account.param.FinanceAccountExportRow;
import vip.ql.finance.modular.account.param.FinanceAccountPageParam;
import vip.ql.finance.modular.account.result.FinanceAccountRoleCountResult;
import vip.ql.finance.modular.account.result.FinanceAccountSummaryResult;
import vip.ql.finance.modular.account.result.FinanceAccountView;
import vip.ql.finance.modular.account.service.FinanceAccountService;
import vip.ql.finance.modular.debt.service.FinanceDebtService;
import vip.ql.finance.modular.cash.entity.FinanceUserCash;
import vip.ql.finance.modular.cash.enums.FinanceCashApplyStatusEnum;
import vip.ql.finance.modular.cash.service.FinanceUserCashService;
import vip.ql.finance.modular.currency.entity.FinanceUserCurrencyAccount;
import vip.ql.finance.modular.currency.service.FinanceCurrencyAccountService;
import vip.ql.finance.modular.roleaccount.entity.FinanceRoleAccount;
import vip.ql.finance.modular.roleaccount.service.FinanceRoleAccountService;
import vip.ql.biz.modular.investment.entity.BizEarningRecord;
import vip.ql.biz.modular.investment.mapper.BizEarningRecordMapper;
import vip.ql.member.modular.user.entity.MemberClientUser;
import vip.ql.member.modular.user.entity.MemberUserExt;
import vip.ql.member.modular.user.enums.MemberIdentityTagEnum;
import vip.ql.member.modular.user.mapper.MemberClientUserMapper;
import vip.ql.member.modular.user.mapper.MemberUserExtMapper;
import vip.ql.member.api.MemberProfileApi;
import vip.ql.order.api.OrderApi;
import vip.ql.order.modular.business.entity.ShopOrderAllocDetail;

import java.io.File;
import java.io.IOException;
import java.math.BigDecimal;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import cn.hutool.core.date.DateUtil;

/**
 * 财务Account服务实现
 *
 * @author lyq
 */
@Slf4j
@Service
public class FinanceAccountServiceImpl implements FinanceAccountService {

    @Resource
    private MemberUserExtMapper memberUserExtMapper;

    @Resource
    private MemberClientUserMapper memberClientUserMapper;

    @Resource
    private OrderApi orderApi;

    @Resource
    private FinanceUserCashService financeUserCashService;

    @Resource
    private FinanceCurrencyAccountService financeCurrencyAccountService;

    @Resource
    private FinanceDebtService financeDebtService;

    @Resource
    private FinanceRoleAccountService financeRoleAccountService;

    @Resource
    private MemberProfileApi memberProfileApi;

    @Resource
    private BizEarningRecordMapper bizEarningRecordMapper;

    @Override
    public Page<FinanceAccountView> page(FinanceAccountPageParam pageParam) {
        QueryWrapper<MemberUserExt> queryWrapper = buildBaseWrapper(pageParam);
        applyUserFilters(queryWrapper, pageParam);
        queryWrapper.lambda().orderByDesc(MemberUserExt::getId);
        Page<MemberUserExt> extPage = memberUserExtMapper.selectPage(CommonPageRequest.defaultPage(), queryWrapper);
        Page<FinanceAccountView> result = new Page<>(extPage.getCurrent(), extPage.getSize(), extPage.getTotal());
        result.setRecords(buildAccountViews(extPage.getRecords()));
        return result;
    }

    @Override
    public void export(FinanceAccountPageParam pageParam, HttpServletResponse response) throws IOException {
        QueryWrapper<MemberUserExt> queryWrapper = buildBaseWrapper(pageParam);
        applyUserFilters(queryWrapper, pageParam);
        queryWrapper.lambda().orderByDesc(MemberUserExt::getId);
        queryWrapper.last("LIMIT 5000");
        List<MemberUserExt> extList = memberUserExtMapper.selectList(queryWrapper);
        if (ObjectUtil.isEmpty(extList)) {
            throw new CommonException("没有可导出的数据");
        }
        List<FinanceAccountExportRow> rows = buildAccountViews(extList).stream().map(view -> {
            FinanceAccountExportRow row = new FinanceAccountExportRow();
            row.setUserId(view.getUserId());
            row.setCid(view.getCid());
            row.setAccount(view.getAccount());
            row.setUserName(view.getUserName());
            row.setIdentityTagName(view.getIdentityTagName());
            row.setRegionProvince(view.getRegionProvince());
            row.setRegionCity(view.getRegionCity());
            row.setPendingAmount(view.getPendingAmount());
            row.setSettledAmount(view.getSettledAmount());
            row.setCommissionAmount(view.getCommissionAmount());
            row.setCommissionBalance(view.getCommissionBalance());
            row.setBalance(view.getBalance());
            row.setWithdrawnAmount(view.getWithdrawnAmount());
            row.setFrozenAmount(view.getFrozenAmount());
            row.setDebtAmount(view.getDebtAmount());
            row.setUserStatus("ENABLE".equals(view.getUserStatus()) ? "正常" : view.getUserStatus());
            row.setCreateTime(view.getCreateTime());
            return row;
        }).collect(Collectors.toList());

        File tempFile = null;
        try {
            String fileName = "财务账户_" + DateUtil.format(DateTime.now(), DatePattern.PURE_DATETIME_PATTERN) + ".xlsx";
            tempFile = FileUtil.file(FileUtil.getTmpDir() + FileUtil.FILE_SEPARATOR + fileName);
            EasyExcel.write(tempFile.getPath(), FinanceAccountExportRow.class).sheet("财务账户").doWrite(rows);
            CommonDownloadUtil.download(tempFile, response);
        } catch (Exception e) {
            log.error(">>> 财务账户导出失败：", e);
            CommonResponseUtil.renderError(response, "财务账户导出失败");
        } finally {
            FileUtil.del(tempFile);
        }
    }

    /**
     * 分页与导出共用的用户编号/身份过滤。
     */
    private void applyUserFilters(QueryWrapper<MemberUserExt> queryWrapper, FinanceAccountPageParam pageParam) {
        if (pageParam.getUserId() != null) {
            Long resolvedUserId = memberProfileApi.resolveToInternalIdLong(pageParam.getUserId() == null ? null : String.valueOf(pageParam.getUserId()));
            if (resolvedUserId == null) {
                queryWrapper.apply("1=0");
            } else {
                queryWrapper.lambda().eq(MemberUserExt::getId, resolvedUserId);
            }
        }
        if (ObjectUtil.isNotEmpty(pageParam.getIdentityTag())) {
            queryWrapper.lambda().eq(MemberUserExt::getIdentityTag, pageParam.getIdentityTag());
        }
    }

    /**
     * 会员扩展信息转账户视图：多表聚合各金额字段（与页面口径一致）。
     */
    private List<FinanceAccountView> buildAccountViews(List<MemberUserExt> extList) {
        List<Long> userIds = extList.stream().map(e -> e.getId()).collect(Collectors.toList());
        Map<Long, MemberClientUser> userMap = userIds.isEmpty() ? Collections.emptyMap()
                : memberClientUserMapper.selectBatchIds(userIds).stream()
                .collect(Collectors.toMap(MemberClientUser::getId, u -> u, (a, b) -> a));
        Map<String, BigDecimal> pendingMap = sumAllocByUser(userIds, "PENDING");
        Map<String, BigDecimal> settledMap = sumAllocByUser(userIds, "SETTLED");
        Map<String, BigDecimal> bizPendingMap = sumBizEarningByUser(userIds, "pending");
        Map<String, BigDecimal> bizSettledMap = sumBizEarningByUser(userIds, "settled", "received");
        Map<Long, BigDecimal> withdrawnMap = sumCashByUser(userIds);
        Map<Long, BigDecimal> frozenMap = sumFrozenByUser(userIds);
        Map<Long, BigDecimal> debtMap = financeDebtService.sumUnpaidByUser(userIds);
        Map<Long, BigDecimal> roleBalMap = sumRoleBalanceByUser(userIds);
        return extList.stream().map(ext -> {
            FinanceAccountView view = new FinanceAccountView();
            view.setUserId(ext.getId());
            MemberClientUser user = userMap.get(ext.getId());
            if (user != null) {
                view.setCid(user.getCid());
                view.setAccount(user.getAccount());
                view.setUserName(user.getName());
                view.setUserStatus(user.getUserStatus());
                view.setCreateTime(user.getCreateTime());
            }
            view.setIdentityTag(ext.getIdentityTag());
            view.setIdentityTagName(MemberIdentityTagEnum.getLabel(ext.getIdentityTag()));
            view.setRegionProvince(ext.getRegionProvince());
            view.setRegionCity(ext.getRegionCity());
            view.setBalance(ObjectUtil.defaultIfNull(ext.getBalance(), BigDecimal.ZERO));
            String userKey = ext.getId() == null ? null : String.valueOf(ext.getId());
            view.setPendingAmount(pendingMap.getOrDefault(userKey, BigDecimal.ZERO)
                    .add(bizPendingMap.getOrDefault(userKey, BigDecimal.ZERO)));
            view.setSettledAmount(settledMap.getOrDefault(userKey, BigDecimal.ZERO)
                    .add(bizSettledMap.getOrDefault(userKey, BigDecimal.ZERO)));
            // 佣金 = 已入账；待入账单独字段，不计入佣金
            view.setCommissionAmount(view.getSettledAmount());
            view.setWithdrawnAmount(withdrawnMap.getOrDefault(ext.getId(), BigDecimal.ZERO));
            view.setFrozenAmount(frozenMap.getOrDefault(ext.getId(), BigDecimal.ZERO));
            view.setDebtAmount(debtMap.getOrDefault(ext.getId(), BigDecimal.ZERO));
            view.setCommissionBalance(roleBalMap.getOrDefault(ext.getId(), BigDecimal.ZERO));
            return view;
        }).collect(Collectors.toList());
    }

    @Override
    public FinanceAccountSummaryResult summary(String identityTag) {
        FinanceAccountSummaryResult result = new FinanceAccountSummaryResult();
        LambdaQueryWrapper<MemberUserExt> wrapper = new LambdaQueryWrapper<MemberUserExt>()
                .isNotNull(MemberUserExt::getIdentityTag).ne(MemberUserExt::getIdentityTag, "");
        if (StrUtil.isNotBlank(identityTag)) {
            wrapper.eq(MemberUserExt::getIdentityTag, identityTag);
        }
        long total = memberUserExtMapper.selectCount(wrapper);
        result.setTotalCount(total);
		List<String> accountUserIds = memberUserExtMapper.selectList(wrapper)
				.stream().map(e -> String.valueOf(e.getId())).toList();
		long active = accountUserIds.isEmpty() ? 0 : memberClientUserMapper.selectCount(new LambdaQueryWrapper<MemberClientUser>()
				.in(MemberClientUser::getId, accountUserIds).eq(MemberClientUser::getUserStatus, "ENABLE"));
		long frozen = accountUserIds.isEmpty() ? 0 : financeCurrencyAccountService.list(new LambdaQueryWrapper<FinanceUserCurrencyAccount>()
				.in(FinanceUserCurrencyAccount::getUserId, accountUserIds.stream().map(Long::valueOf).toList())
				.gt(FinanceUserCurrencyAccount::getFrozenBalance, BigDecimal.ZERO)).stream()
				.map(FinanceUserCurrencyAccount::getUserId).distinct().count();
		result.setActiveCount(active);
		result.setFrozenCount(frozen);
        // 全部角色时保持原全局欠款统计口径；指定角色时按角色账户过滤
        result.setDebtCount(StrUtil.isBlank(identityTag)
                ? financeDebtService.countUnpaidUsers()
                : financeDebtService.countUnpaidUsersIn(accountUserIds.stream().filter(java.util.Objects::nonNull).map(Long::valueOf).toList()));
        return result;
    }

    @Override
    public List<FinanceAccountRoleCountResult> roleCounts(FinanceAccountPageParam pageParam) {
        // 数据库侧聚合，避免全量加载后 JVM 分组
        List<Map<String, Object>> rows = memberUserExtMapper.selectMaps(buildBaseWrapper(pageParam)
                .select("identity_tag", "COUNT(*) AS count")
                .groupBy("identity_tag"));
        return rows.stream().map(row -> {
            FinanceAccountRoleCountResult result = new FinanceAccountRoleCountResult();
            result.setIdentityTag(StrUtil.toString(row.get("identity_tag")));
            Object count = row.get("count");
            result.setCount(count instanceof Number ? ((Number) count).longValue() : 0L);
            return result;
        }).collect(Collectors.toList());
    }

    /**
     * 构建账户基础过滤条件（用户关键字/创建时间反查、区域条件、身份标签非空）
     */
    private QueryWrapper<MemberUserExt> buildBaseWrapper(FinanceAccountPageParam pageParam) {
        QueryWrapper<MemberUserExt> queryWrapper = new QueryWrapper<MemberUserExt>().checkSqlInjection();
        if (ObjectUtil.isNotEmpty(pageParam.getUserName()) || ObjectUtil.isNotEmpty(pageParam.getCreateTimeStart())
                || ObjectUtil.isNotEmpty(pageParam.getCreateTimeEnd())) {
            LambdaQueryWrapper<MemberClientUser> userQuery = new LambdaQueryWrapper<>();
            if (ObjectUtil.isNotEmpty(pageParam.getUserName())) {
                userQuery.like(MemberClientUser::getName, pageParam.getUserName());
            }
            if (ObjectUtil.isNotEmpty(pageParam.getCreateTimeStart())) {
                userQuery.ge(MemberClientUser::getCreateTime, DateUtil.parse(pageParam.getCreateTimeStart()));
            }
            if (ObjectUtil.isNotEmpty(pageParam.getCreateTimeEnd())) {
                userQuery.le(MemberClientUser::getCreateTime, DateUtil.endOfDay(DateUtil.parse(pageParam.getCreateTimeEnd())));
            }
            List<Long> matchedUserIds = memberClientUserMapper.selectList(userQuery).stream()
                    .map(vip.ql.member.modular.user.entity.MemberClientUser::getId)
                    .filter(java.util.Objects::nonNull)
                    .toList();
            if (matchedUserIds.isEmpty()) {
                queryWrapper.apply("1=0");
                return queryWrapper;
            }
            queryWrapper.lambda().in(MemberUserExt::getId, matchedUserIds);
        }
        if (ObjectUtil.isNotEmpty(pageParam.getRegionProvince())) {
            queryWrapper.lambda().eq(MemberUserExt::getRegionProvince, pageParam.getRegionProvince());
        }
        if (ObjectUtil.isNotEmpty(pageParam.getRegionCity())) {
            queryWrapper.lambda().eq(MemberUserExt::getRegionCity, pageParam.getRegionCity());
        }
        if (ObjectUtil.isNotEmpty(pageParam.getRegionDistrict())) {
            queryWrapper.lambda().eq(MemberUserExt::getRegionDistrict, pageParam.getRegionDistrict());
        }
        queryWrapper.lambda().isNotNull(MemberUserExt::getIdentityTag).ne(MemberUserExt::getIdentityTag, "");
        return queryWrapper;
    }

    /** 招商分佣：pending 进待入账，settled/received 进已入账。 */
    private Map<String, BigDecimal> sumBizEarningByUser(List<Long> userIds, String... statuses) {
        if (bizEarningRecordMapper == null || ObjectUtil.isEmpty(userIds) || statuses == null || statuses.length == 0) {
            return Collections.emptyMap();
        }
        return bizEarningRecordMapper.selectList(new LambdaQueryWrapper<BizEarningRecord>()
                        .in(BizEarningRecord::getUserId, userIds)
                        .eq(BizEarningRecord::getEarnType, "biz_order")
                        .in(BizEarningRecord::getStatus, java.util.Arrays.asList(statuses)))
                .stream()
                .filter(record -> record.getUserId() != null)
                .collect(Collectors.groupingBy(record -> String.valueOf(record.getUserId()),
                        Collectors.reducing(BigDecimal.ZERO,
                                record -> ObjectUtil.defaultIfNull(record.getEarnAmount(), BigDecimal.ZERO),
                                BigDecimal::add)));
    }

    private Map<String, BigDecimal> sumAllocByUser(List<Long> userIds, String status) {
        if (ObjectUtil.isEmpty(userIds)) {
            return Collections.emptyMap();
        }
        List<ShopOrderAllocDetail> list = orderApi.listAllocDetailsByBeneficiaryUserIds(
                        userIds.stream().filter(java.util.Objects::nonNull).toList()).stream()
                .filter(d -> status.equals(d.getSettleStatus()))
                .toList();
        return list.stream().collect(Collectors.groupingBy(
                d -> String.valueOf(d.getBeneficiaryUserId()),
                Collectors.reducing(BigDecimal.ZERO, d -> ObjectUtil.defaultIfNull(d.getAllocAmount(), BigDecimal.ZERO), BigDecimal::add)));
    }

    private Map<Long, BigDecimal> sumCashByUser(List<Long> userIds) {
        if (ObjectUtil.isEmpty(userIds)) {
            return Collections.emptyMap();
        }
        List<FinanceUserCash> list = financeUserCashService.list(new LambdaQueryWrapper<FinanceUserCash>()
                .in(FinanceUserCash::getUserId, userIds)
                .eq(FinanceUserCash::getApplyStatus, FinanceCashApplyStatusEnum.APPROVED.getValue()));
        return list.stream().collect(Collectors.groupingBy(FinanceUserCash::getUserId,
                Collectors.reducing(BigDecimal.ZERO, c -> ObjectUtil.defaultIfNull(c.getMoney(), BigDecimal.ZERO), BigDecimal::add)));
    }

    private Map<Long, BigDecimal> sumFrozenByUser(List<Long> userIds) {
        if (ObjectUtil.isEmpty(userIds)) {
            return Collections.emptyMap();
        }
        List<FinanceUserCurrencyAccount> list = financeCurrencyAccountService.list(new LambdaQueryWrapper<FinanceUserCurrencyAccount>()
                .in(FinanceUserCurrencyAccount::getUserId, userIds));
        return list.stream().collect(Collectors.groupingBy(FinanceUserCurrencyAccount::getUserId,
                Collectors.reducing(BigDecimal.ZERO, a -> ObjectUtil.defaultIfNull(a.getFrozenBalance(), BigDecimal.ZERO), BigDecimal::add)));
    }

    /** 按用户汇总角色账户可用余额（finance_role_account.balance） */
    private Map<Long, BigDecimal> sumRoleBalanceByUser(List<Long> userIds) {
        if (ObjectUtil.isEmpty(userIds)) {
            return Collections.emptyMap();
        }
        return financeRoleAccountService.list(new LambdaQueryWrapper<FinanceRoleAccount>()
                        .in(FinanceRoleAccount::getUserId, userIds))
                .stream()
                .collect(Collectors.groupingBy(FinanceRoleAccount::getUserId,
                        Collectors.reducing(BigDecimal.ZERO,
                                a -> ObjectUtil.defaultIfNull(a.getBalance(), BigDecimal.ZERO),
                                BigDecimal::add)));
    }
}
