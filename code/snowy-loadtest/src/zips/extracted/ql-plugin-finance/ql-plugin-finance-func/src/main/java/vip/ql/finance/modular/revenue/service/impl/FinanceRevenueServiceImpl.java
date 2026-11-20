/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.revenue.service.impl;

import cn.hutool.core.date.DatePattern;
import cn.hutool.core.date.DateTime;
import cn.hutool.core.date.DateUtil;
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
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import vip.ql.common.exception.CommonException;
import vip.ql.common.page.CommonPageRequest;
import vip.ql.common.util.CommonDownloadUtil;
import vip.ql.common.util.CommonResponseUtil;
import vip.ql.finance.modular.revenue.param.FinanceRevenueBatchSettleParam;
import vip.ql.finance.modular.revenue.param.FinanceRevenueExportRow;
import vip.ql.finance.modular.revenue.param.FinanceRevenuePageParam;
import vip.ql.finance.modular.revenue.param.FinanceRevenueSettleParam;
import vip.ql.finance.modular.revenue.result.FinanceRevenueSummaryResult;
import vip.ql.finance.modular.revenue.result.FinanceRevenueView;
import vip.ql.finance.modular.revenue.service.FinanceAllocSettleService;
import vip.ql.finance.modular.revenue.service.FinanceRevenueService;
import vip.ql.finance.modular.revenue.enums.FinanceRevenueTypeEnum;
import vip.ql.finance.modular.roleaccount.service.FinanceRoleResolveService;
import vip.ql.finance.modular.todo.enums.FinanceTodoSourceTypeEnum;
import vip.ql.finance.modular.todo.service.FinanceTodoService;
import vip.ql.biz.modular.investment.entity.BizEarningRecord;
import vip.ql.biz.modular.investment.entity.BizRole;
import vip.ql.biz.modular.investment.enums.BizRoleCategoryEnum;
import vip.ql.biz.modular.investment.mapper.BizEarningRecordMapper;
import vip.ql.biz.modular.investment.mapper.BizRoleMapper;
import vip.ql.member.modular.user.entity.MemberClientUser;
import vip.ql.member.modular.user.enums.MemberIdentityTagEnum;
import vip.ql.order.modular.business.enums.ProductAllocRoleEnum;
import vip.ql.member.modular.user.mapper.MemberClientUserMapper;
import vip.ql.member.api.MemberProfileApi;
import vip.ql.member.api.result.MemberProfileSnapshot;
import vip.ql.order.api.OrderApi;
import vip.ql.order.api.param.OrderAllocDetailPageParam;
import vip.ql.order.api.result.ShopOrderAllocRangeStatResult;
import vip.ql.order.modular.business.entity.ShopOrderAllocDetail;

import java.io.File;
import java.io.IOException;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * 财务分润服务实现
 *
 * @author lyq
 */
@Slf4j
@Service
public class FinanceRevenueServiceImpl implements FinanceRevenueService {

    @Resource
    private OrderApi orderApi;

    @Resource
    private MemberClientUserMapper memberClientUserMapper;

    @Resource
    private FinanceAllocSettleService financeAllocSettleService;

    @Lazy
    @Resource
    private FinanceRevenueServiceImpl self;

    @Lazy
    @Resource
    private FinanceTodoService financeTodoService;

    @Resource
    private MemberProfileApi memberProfileApi;

    @Resource
    private FinanceRoleResolveService financeRoleResolveService;

    @Resource
    private BizEarningRecordMapper bizEarningRecordMapper;

    @Resource
    private BizRoleMapper bizRoleMapper;

    @Override
    public Page<FinanceRevenueView> page(FinanceRevenuePageParam pageParam) {
        OrderAllocDetailPageParam allocParam = new OrderAllocDetailPageParam();
        Page<?> defaultPage = CommonPageRequest.defaultPage();
        allocParam.setCurrent((int) defaultPage.getCurrent());
        allocParam.setSize((int) defaultPage.getSize());
        applyPageFilters(allocParam, pageParam);
        Page<ShopOrderAllocDetail> detailPage = orderApi.pageAllocDetails(allocParam);
        Page<FinanceRevenueView> result = new Page<>(detailPage.getCurrent(), detailPage.getSize(), detailPage.getTotal());
        result.setRecords(buildAllocViews(detailPage.getRecords(), pageParam));
        List<FinanceRevenueView> bizViews = listBizRevenueViews(pageParam);
        if (defaultPage.getCurrent() == 1 && !bizViews.isEmpty()) {
            List<FinanceRevenueView> merged = new ArrayList<>(bizViews);
            merged.addAll(result.getRecords());
            result.setRecords(merged);
        }
        result.setTotal(result.getTotal() + bizViews.size());
        return result;
    }

    @Override
    public void export(FinanceRevenuePageParam pageParam, HttpServletResponse response) throws IOException {
        OrderAllocDetailPageParam allocParam = new OrderAllocDetailPageParam();
        allocParam.setCurrent(1);
        allocParam.setSize(5000);
        applyPageFilters(allocParam, pageParam);
        Page<ShopOrderAllocDetail> detailPage = orderApi.pageAllocDetails(allocParam);
        List<FinanceRevenueView> views = new ArrayList<>(buildAllocViews(detailPage.getRecords(), pageParam));
        views.addAll(listBizRevenueViews(pageParam));
        if (views.isEmpty()) {
            throw new CommonException("没有可导出的数据");
        }
        List<FinanceRevenueExportRow> rows = views.stream().map(view -> {
            FinanceRevenueExportRow row = new FinanceRevenueExportRow();
            row.setId(view.getId());
            row.setOrderNo(view.getOrderNo());
            row.setCid(view.getCid());
            row.setAccount(view.getAccount());
            row.setUserName(view.getUserName());
            row.setIdentityTagName(view.getIdentityTagName());
            row.setRoleName(view.getRoleName());
            row.setAllocAmount(view.getAllocAmount());
            row.setSettleStatusName(view.getSettleStatusName());
            row.setFailReason(view.getFailReason());
            row.setRetryCount(view.getRetryCount());
            row.setRegionProvince(view.getRegionProvince());
            row.setRegionCity(view.getRegionCity());
            row.setCreateTime(view.getCreateTime());
            row.setUpdateTime(view.getUpdateTime());
            return row;
        }).collect(Collectors.toList());

        File tempFile = null;
        try {
            String fileName = "入账明细_" + DateUtil.format(DateTime.now(), DatePattern.PURE_DATETIME_PATTERN) + ".xlsx";
            tempFile = FileUtil.file(FileUtil.getTmpDir() + FileUtil.FILE_SEPARATOR + fileName);
            EasyExcel.write(tempFile.getPath(), FinanceRevenueExportRow.class).sheet("入账明细").doWrite(rows);
            CommonDownloadUtil.download(tempFile, response);
        } catch (Exception e) {
            log.error(">>> 入账明细导出失败：", e);
            CommonResponseUtil.renderError(response, "入账明细导出失败");
        } finally {
            FileUtil.del(tempFile);
        }
    }

    /**
     * 分页与导出共用的查询条件填充。
     */
    private void applyPageFilters(OrderAllocDetailPageParam allocParam, FinanceRevenuePageParam pageParam) {
        if (pageParam.getUserId() != null) {
            Long resolvedUserId = memberProfileApi.resolveForFilterLong(pageParam.getUserId());
            if (resolvedUserId != null) {
                allocParam.setUserId(resolvedUserId);
            }
        }
        if (StrUtil.isNotBlank(pageParam.getRoleCode())) {
            allocParam.setRoleCodes(expandRoleFilter(pageParam.getRoleCode()));
        }
        allocParam.setSettleStatus(pageParam.getSettleStatus());
        allocParam.setCreateTimeStart(pageParam.getCreateTimeStart());
        allocParam.setCreateTimeEnd(pageParam.getCreateTimeEnd());
    }

    /**
     * 分账明细转视图：补受益人资料并按地区过滤（与页面口径一致）。
     */
    private List<FinanceRevenueView> buildAllocViews(List<ShopOrderAllocDetail> details, FinanceRevenuePageParam pageParam) {
        List<Long> userIds = details.stream()
                .map(ShopOrderAllocDetail::getBeneficiaryUserId)
                .filter(Objects::nonNull)
                .distinct()
                .collect(Collectors.toList());
        Map<Long, MemberClientUser> userMap = userIds.isEmpty() ? java.util.Collections.emptyMap()
                : memberClientUserMapper.selectBatchIds(userIds).stream()
                .collect(Collectors.toMap(MemberClientUser::getId, u -> u, (a, b) -> a));
        Map<Long, MemberProfileSnapshot> extMap = userIds.isEmpty() ? java.util.Collections.emptyMap()
                : memberProfileApi.listSnapshots(userIds).stream()
                .collect(Collectors.toMap(MemberProfileSnapshot::getUserId, e -> e, (a, b) -> a));
        return details.stream().map(detail -> {
            FinanceRevenueView view = new FinanceRevenueView();
            view.setId(detail.getId());
            view.setOrderId(detail.getOrderId());
            view.setOrderNo(detail.getOrderNo());
            view.setBeneficiaryUserId(detail.getBeneficiaryUserId());
            view.setRoleCode(detail.getRoleCode());
            view.setRoleName(displayAllocRole(detail.getRoleCode(), detail.getRevenueType()));
            view.setAllocAmount(detail.getAllocAmount());
            view.setSettleStatus(detail.getSettleStatus());
            view.setSettleStatusName(settleStatusName(detail.getSettleStatus()));
            view.setRemark(detail.getRemark());
            view.setFailReason(detail.getFailReason());
            view.setRetryCount(detail.getRetryCount());
            view.setCreateTime(detail.getCreateTime());
            view.setUpdateTime(detail.getUpdateTime());
            MemberClientUser user = userMap.get(detail.getBeneficiaryUserId());
            MemberProfileSnapshot ext = extMap.get(detail.getBeneficiaryUserId());
            applyBeneficiaryProfile(view, user, ext);
            if (ext != null) {
                if (ObjectUtil.isNotEmpty(pageParam.getRegionProvince())
                        && !pageParam.getRegionProvince().equals(ext.getProvince())) {
                    return null;
                }
                if (ObjectUtil.isNotEmpty(pageParam.getRegionCity())
                        && !pageParam.getRegionCity().equals(ext.getCity())) {
                    return null;
                }
                if (ObjectUtil.isNotEmpty(pageParam.getRegionDistrict())
                        && !pageParam.getRegionDistrict().equals(ext.getDistrict())) {
                    return null;
                }
            }
            return view;
        }).filter(ObjectUtil::isNotEmpty).collect(Collectors.toList());
    }

    /**
     * 用户编号、姓名优先用本地会员表；实名称为空时用昵称。
     * 本地查不到时改用会员资料快照（财务服务与会员库不一致时仍能带出）。
     */
    static void applyBeneficiaryProfile(FinanceRevenueView view, MemberClientUser user, MemberProfileSnapshot ext) {
        if (user != null) {
            view.setCid(user.getCid());
            view.setAccount(user.getAccount());
            view.setUserName(StrUtil.blankToDefault(user.getName(), user.getNickname()));
        }
        if (ext == null) {
            return;
        }
        if (view.getCid() == null) {
            view.setCid(ext.getCid());
        }
        if (StrUtil.isBlank(view.getUserName())) {
            view.setUserName(ext.getName());
        }
        view.setIdentityTag(ext.getIdentityTag());
        view.setIdentityTagName(MemberIdentityTagEnum.getLabel(ext.getIdentityTag()));
        view.setRoleCodesJson(ext.getRoleCodesJson());
        view.setSpecialIdentity(ext.getSpecialIdentity());
        view.setRegionProvince(ext.getProvince());
        view.setRegionCity(ext.getCity());
    }

    @Override
    public FinanceRevenueSummaryResult summary() {
        Date now = new Date();
        String todayStart = DateUtil.formatDateTime(DateUtil.beginOfDay(now));
        String todayEnd = DateUtil.formatDateTime(DateUtil.endOfDay(now));
        String monthStart = DateUtil.formatDateTime(DateUtil.beginOfMonth(now));
        FinanceRevenueSummaryResult result = new FinanceRevenueSummaryResult();
        ShopOrderAllocRangeStatResult todaySettled = orderApi.settledAllocStatUpdatedBetween(
                DateUtil.parseDateTime(todayStart), DateUtil.parseDateTime(todayEnd));
        result.setTodaySettledCount(statCount(todaySettled));
        result.setTodaySettledAmount(statAmount(todaySettled));
        // PENDING/SETTLED/FAILED 一律库内 COUNT+SUM，禁止 listPendingAllocDetails 整表回传。
        ShopOrderAllocRangeStatResult pending = orderApi.allocStatBySettleStatus("PENDING");
        result.setPendingCount(statCount(pending));
        result.setPendingAmount(statAmount(pending).add(sumBizEarningPending()));
        result.setMonthCount(orderApi.countAllocDetailsCreatedSince(DateUtil.parseDateTime(monthStart)));
        ShopOrderAllocRangeStatResult monthSettled = orderApi.settledAllocStatUpdatedBetween(
                DateUtil.beginOfMonth(now), DateUtil.endOfMonth(now));
        result.setMonthSettledCount(statCount(monthSettled));
        ShopOrderAllocRangeStatResult settled = orderApi.allocStatBySettleStatus("SETTLED");
        ShopOrderAllocRangeStatResult failed = orderApi.allocStatBySettleStatus("FAILED");
        result.setSettledAmount(statAmount(settled));
        result.setFailedAmount(statAmount(failed));
        result.setFailedCount(statCount(failed));
        result.setTotalCommissionAmount(result.getPendingAmount()
                .add(result.getSettledAmount()).add(result.getFailedAmount()));
        result.setTotalCommissionCount(result.getPendingCount()
                + statCount(settled)
                + result.getFailedCount());
        return result;
    }

    @Override
    public FinanceRevenueSummaryResult pendingSnapshot() {
        ShopOrderAllocRangeStatResult pending = orderApi.allocStatBySettleStatus("PENDING");
        FinanceRevenueSummaryResult result = new FinanceRevenueSummaryResult();
        result.setPendingCount(statCount(pending));
        result.setPendingAmount(statAmount(pending).add(sumBizEarningPending()));
        return result;
    }

    private BigDecimal sumBizEarningPending() {
        if (bizEarningRecordMapper == null) {
            return BigDecimal.ZERO;
        }
        QueryWrapper<BizEarningRecord> wrapper = new QueryWrapper<BizEarningRecord>().checkSqlInjection();
        wrapper.select("IFNULL(SUM(earn_amount),0) AS total");
        wrapper.eq("earn_type", "biz_order").eq("status", "pending");
        List<Map<String, Object>> rows = bizEarningRecordMapper.selectMaps(wrapper);
        if (rows == null || rows.isEmpty() || rows.get(0) == null) {
            return BigDecimal.ZERO;
        }
        Object total = rows.get(0).get("total");
        if (total == null) {
            for (Map.Entry<String, Object> entry : rows.get(0).entrySet()) {
                if (entry.getKey() != null && entry.getKey().equalsIgnoreCase("total")) {
                    total = entry.getValue();
                    break;
                }
            }
        }
        if (total == null) {
            return BigDecimal.ZERO;
        }
        return total instanceof BigDecimal bigDecimal ? bigDecimal : new BigDecimal(String.valueOf(total));
    }

    private static long statCount(ShopOrderAllocRangeStatResult stat) {
        return stat == null || stat.getCount() == null ? 0L : stat.getCount();
    }

    private static BigDecimal statAmount(ShopOrderAllocRangeStatResult stat) {
        return stat == null || stat.getAmount() == null ? BigDecimal.ZERO : stat.getAmount();
    }

    /**
     * 佣金管理按分佣角色筛选时，一并带上红包签到写入的会员角色编码。
     */
    private List<String> expandRoleFilter(String roleCode) {
        LinkedHashSet<String> codes = new LinkedHashSet<>();
        codes.add(roleCode);
        if (financeRoleResolveService != null) {
            codes.addAll(financeRoleResolveService.beneficiaryCodesForAllocRole(roleCode));
        }
        return new ArrayList<>(codes);
    }

    static String displayAllocRole(String roleCode, String revenueType) {
        String label = switch (StrUtil.blankToDefault(roleCode, "")) {
            case "providerA", "custom_stationmaster", "custom_meng" -> "盟主";
            case "providerB" -> "服务商";
            case "deliveryStation", "custom_car", "curtom_carrier" -> "配送站";
            case "deliveryWarehouse", "custom_waterfactory", "curstom_waterfactory" -> "仓储中心";
            case "agentDistrict" -> "区县代理";
            case "agentCity", "citycompany" -> "市代理";
            case "agentProvince" -> "省代理";
            case "investment" -> "招商中心";
            case "branch", "branchNation" -> "分公司";
            case "shareholder" -> "股东";
            case "cofounder" -> "联创";
            default -> ProductAllocRoleEnum.getLabel(roleCode);
        };
        if (FinanceRevenueTypeEnum.FIRST_ORDER_LOTTERY.getValue().equals(revenueType)) {
            return label + " · 红包签到";
        }
        return label;
    }

    static List<ShopOrderAllocDetail> excludeFirstOrderLottery(List<ShopOrderAllocDetail> details) {
        if (details == null || details.isEmpty()) {
            return List.of();
        }
        // 首单抽奖不进分润看板汇总
        String lottery = FinanceRevenueTypeEnum.FIRST_ORDER_LOTTERY.getValue();
        return details.stream()
                .filter(detail -> detail == null || !lottery.equals(detail.getRevenueType()))
                .collect(Collectors.toList());
    }

    /**
     * 人工确认入账：失败捕获后改 FAILED 并推待办。
     */
    @Override
    public void confirmSettle(String operatorId, FinanceRevenueSettleParam settleParam) {
        settleWithFailCapture(settleParam.getId(), settleParam.getRemark(), false);
    }

    /**
     * 批量确认入账，单条失败会抛出让调用方感知。
     */
    @Override
    public void batchConfirmSettle(String operatorId, FinanceRevenueBatchSettleParam batchParam) {
        for (Long id : batchParam.getIds()) {
            settleWithFailCapture(id, batchParam.getRemark(), false);
        }
    }

    /**
     * 入账失败重试：只允许 FAILED 状态走 settleDetail(fromRetry=true)。
     */
    @Override
    public void retry(String operatorId, FinanceRevenueSettleParam settleParam) {
        settleWithFailCapture(settleParam.getId(), settleParam.getRemark(), true);
    }

    /**
     * 批量重试失败入账。
     */
    @Override
    public void batchRetry(String operatorId, FinanceRevenueBatchSettleParam batchParam) {
        for (Long id : batchParam.getIds()) {
            settleWithFailCapture(id, batchParam.getRemark(), true);
        }
    }

    /**
     * 入账失败捕获：业务异常原样抛出，系统异常先改 FAILED 再包装。
     */
    private void settleWithFailCapture(Long id, String remark, boolean fromRetry) {
        try {
            self.executeSettle(id, remark, fromRetry);
        } catch (CommonException e) {
            throw e;
        } catch (Exception e) {
            self.markSettleFailed(id, e.getMessage());
            throw new CommonException("入账失败：{}", StrUtil.blankToDefault(e.getMessage(), e.getClass().getSimpleName()));
        }
    }

    /**
     * 真正入账：委托分佣结算，和失败标记拆事务。
     */
    @Transactional(rollbackFor = Exception.class)
    public void executeSettle(Long id, String remark, boolean fromRetry) {
        rejectManualBizEarning(id);
        financeAllocSettleService.settleDetail(id, remark, fromRetry);
    }

    /**
     * 独立事务打失败标：重试计数 +30 分钟后再试，并推入账失败待办。
     */
    @Transactional(propagation = Propagation.REQUIRES_NEW, rollbackFor = Exception.class)
    public void markSettleFailed(Long id, String failReason) {
        ShopOrderAllocDetail detail = orderApi.getAllocDetailById(id);
        if (detail == null) {
            return;
        }
        detail.setSettleStatus("FAILED");
        detail.setFailReason(StrUtil.maxLength(StrUtil.blankToDefault(failReason, "未知错误"), 256));
        detail.setRetryCount(ObjectUtil.defaultIfNull(detail.getRetryCount(), 0) + 1);
        detail.setNextRetryTime(DateUtil.offsetMinute(new Date(), 30));
        orderApi.updateAllocDetail(detail);
        financeTodoService.pushTodo(FinanceTodoSourceTypeEnum.REVENUE_FAIL.getValue(), id,
                "入账失败：" + StrUtil.blankToDefault(failReason, "未知错误"));
    }

    private void rejectManualBizEarning(Long id) {
        if (id == null || bizEarningRecordMapper == null) {
            return;
        }
        BizEarningRecord record = bizEarningRecordMapper.selectById(id);
        if (record != null && "biz_order".equals(record.getEarnType())) {
            throw new CommonException("招商分佣按冷静期自动入账，无需手工确认");
        }
    }

    /** 招商分佣待入账/已入账并入佣金管理列表。手工确认入账不适用，到期由定时任务入账。 */
    private List<FinanceRevenueView> listBizRevenueViews(FinanceRevenuePageParam pageParam) {
        if (bizEarningRecordMapper == null || pageParam == null) {
            return List.of();
        }
        LambdaQueryWrapper<BizEarningRecord> qw = new LambdaQueryWrapper<BizEarningRecord>()
                .eq(BizEarningRecord::getEarnType, "biz_order")
                .orderByDesc(BizEarningRecord::getCreateTime);
        if (pageParam.getUserId() != null && memberProfileApi != null) {
            Long resolvedUserId = memberProfileApi.resolveForFilterLong(pageParam.getUserId());
            if (resolvedUserId != null) {
                qw.eq(BizEarningRecord::getUserId, resolvedUserId);
            }
        }
        if (StrUtil.isNotBlank(pageParam.getCreateTimeStart())) {
            qw.ge(BizEarningRecord::getCreateTime, DateUtil.parseDateTime(pageParam.getCreateTimeStart()));
        }
        if (StrUtil.isNotBlank(pageParam.getCreateTimeEnd())) {
            qw.le(BizEarningRecord::getCreateTime, DateUtil.parseDateTime(pageParam.getCreateTimeEnd()));
        }
        List<BizEarningRecord> records = bizEarningRecordMapper.selectList(qw).stream()
                .filter(record -> bizStatusMatches(pageParam.getSettleStatus(), record.getStatus()))
                .collect(Collectors.toList());
        if (records.isEmpty()) {
            return List.of();
        }
        List<Long> roleIds = records.stream().map(BizEarningRecord::getRoleId).filter(Objects::nonNull).distinct().collect(Collectors.toList());
        Map<Long, BizRole> roleMap = roleIds.isEmpty() || bizRoleMapper == null ? java.util.Collections.emptyMap()
                : bizRoleMapper.selectBatchIds(roleIds).stream()
                .collect(Collectors.toMap(BizRole::getId, role -> role, (a, b) -> a));
        List<String> roleFilter = StrUtil.isBlank(pageParam.getRoleCode()) ? List.of() : expandRoleFilter(pageParam.getRoleCode());
        List<Long> userIds = records.stream().map(BizEarningRecord::getUserId).filter(Objects::nonNull).distinct().collect(Collectors.toList());
        Map<Long, MemberClientUser> userMap = userIds.isEmpty() ? java.util.Collections.emptyMap()
                : memberClientUserMapper.selectBatchIds(userIds).stream()
                .collect(Collectors.toMap(MemberClientUser::getId, user -> user, (a, b) -> a));
        Map<Long, MemberProfileSnapshot> extMap = userIds.isEmpty() || memberProfileApi == null ? java.util.Collections.emptyMap()
                : memberProfileApi.listSnapshots(userIds).stream()
                .collect(Collectors.toMap(MemberProfileSnapshot::getUserId, ext -> ext, (a, b) -> a));
        List<FinanceRevenueView> views = new ArrayList<>();
        for (BizEarningRecord record : records) {
            BizRole role = record.getRoleId() == null ? null : roleMap.get(record.getRoleId());
            String beneficiaryCode = role == null ? "" : StrUtil.blankToDefault(BizRoleCategoryEnum.resolveBeneficiaryCode(role), "");
            if (!roleFilter.isEmpty() && !roleFilter.contains(beneficiaryCode)) {
                continue;
            }
            MemberProfileSnapshot ext = extMap.get(record.getUserId());
            if (ext != null) {
                if (ObjectUtil.isNotEmpty(pageParam.getRegionProvince())
                        && !pageParam.getRegionProvince().equals(ext.getProvince())) {
                    continue;
                }
                if (ObjectUtil.isNotEmpty(pageParam.getRegionCity())
                        && !pageParam.getRegionCity().equals(ext.getCity())) {
                    continue;
                }
                if (ObjectUtil.isNotEmpty(pageParam.getRegionDistrict())
                        && !pageParam.getRegionDistrict().equals(ext.getDistrict())) {
                    continue;
                }
            }
            FinanceRevenueView view = new FinanceRevenueView();
            view.setId(record.getId());
            view.setOrderNo(record.getSourceOrderNo());
            view.setBeneficiaryUserId(record.getUserId());
            view.setRoleCode(beneficiaryCode);
            String roleName = displayAllocRole(beneficiaryCode, null);
            view.setRoleName(StrUtil.isBlank(roleName) ? "招商分佣" : roleName + " · 招商分佣");
            view.setAllocAmount(ObjectUtil.defaultIfNull(record.getEarnAmount(), BigDecimal.ZERO));
            view.setSettleStatus(toAllocSettleStatus(record.getStatus()));
            view.setSettleStatusName(settleStatusName(view.getSettleStatus()));
            view.setRemark("招商分佣，到期自动入账");
            view.setManualSettle(Boolean.FALSE);
            view.setCreateTime(record.getCreateTime());
            view.setUpdateTime(record.getSettledAt() != null ? record.getSettledAt() : record.getUpdateTime());
            applyBeneficiaryProfile(view, userMap.get(record.getUserId()), ext);
            views.add(view);
        }
        return views;
    }

    static boolean bizStatusMatches(String filterStatus, String earnStatus) {
        if (StrUtil.isBlank(filterStatus)) {
            return !"failed".equalsIgnoreCase(StrUtil.blankToDefault(earnStatus, ""));
        }
        return filterStatus.equals(toAllocSettleStatus(earnStatus));
    }

    static String toAllocSettleStatus(String earnStatus) {
        String value = StrUtil.blankToDefault(earnStatus, "").trim();
        if ("settled".equalsIgnoreCase(value) || "received".equalsIgnoreCase(value)) {
            return "SETTLED";
        }
        if ("failed".equalsIgnoreCase(value)) {
            return "FAILED";
        }
        return "PENDING";
    }

    private static String settleStatusName(String status) {
        if ("PENDING".equals(status)) {
            return "待入账";
        }
        if ("SETTLED".equals(status)) {
            return "已入账";
        }
        if ("FAILED".equals(status)) {
            return "入账失败";
        }
        return status;
    }
}
