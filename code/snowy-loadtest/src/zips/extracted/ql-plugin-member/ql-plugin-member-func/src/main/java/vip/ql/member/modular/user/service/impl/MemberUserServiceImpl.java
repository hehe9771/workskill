/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.member.modular.user.service.impl;

import cn.hutool.core.collection.CollStreamUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.DatePattern;
import cn.hutool.core.date.DateTime;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.io.FileUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONArray;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.alibaba.excel.EasyExcel;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.context.request.RequestAttributes;
import org.springframework.web.context.request.RequestContextHolder;
import vip.ql.biz.modular.investment.entity.BizAllocationBeneficiary;
import vip.ql.biz.modular.investment.entity.BizEarningRecord;
import vip.ql.biz.modular.investment.entity.BizRole;
import vip.ql.biz.modular.investment.mapper.BizAllocationBeneficiaryMapper;
import vip.ql.biz.modular.investment.mapper.BizEarningRecordMapper;
import vip.ql.biz.modular.investment.mapper.BizRoleMapper;
import vip.ql.member.api.MemberSignInSupportApi;
import vip.ql.member.api.param.MemberSignInRewardQueryParam;
import vip.ql.member.api.result.MemberSignInRewardLogResult;
import vip.ql.member.modular.level.entity.MemberLevel;
import vip.ql.member.modular.level.mapper.MemberLevelMapper;
import vip.ql.member.modular.referrer.entity.MemberReferrer;
import vip.ql.member.modular.referrer.mapper.MemberReferrerMapper;
import vip.ql.common.exception.CommonException;
import vip.ql.common.page.CommonPageRequest;
import vip.ql.common.util.CommonCryptogramUtil;
import vip.ql.common.util.CommonDownloadUtil;
import vip.ql.common.util.CommonResponseUtil;
import vip.ql.delivery.modular.local.entity.DeliveryStation;
import vip.ql.delivery.modular.local.mapper.DeliveryStationMapper;
import vip.ql.finance.api.FinanceMemberSupportApi;
import vip.ql.finance.modular.roleaccount.entity.FinanceRoleAccount;
import vip.ql.logistics.modular.warehouse.entity.LogisticsWarehouse;
import vip.ql.logistics.modular.warehouse.mapper.LogisticsWarehouseMapper;
import vip.ql.member.modular.user.entity.MemberClientUser;
import vip.ql.member.modular.user.entity.MemberClientUserExt;
import vip.ql.member.modular.user.entity.MemberUserExt;
import vip.ql.member.modular.user.enums.BeneficiaryMemberRoleMapper;
import vip.ql.member.modular.user.enums.MemberIdentityTagEnum;
import vip.ql.member.modular.user.enums.MemberRegisterSourceEnum;
import vip.ql.member.modular.user.mapper.MemberClientUserExtMapper;
import vip.ql.member.modular.user.mapper.MemberClientUserMapper;
import vip.ql.member.modular.user.mapper.MemberUserExtMapper;
import vip.ql.finance.modular.cash.entity.FinanceUserCash;
import vip.ql.finance.modular.cash.result.FinanceUserCashUserPageResult;
import vip.ql.member.modular.user.param.MemberUserCashPageParam;
import vip.ql.member.modular.user.param.MemberUserCommissionPageParam;
import vip.ql.member.modular.user.param.MemberUserExportRow;
import vip.ql.member.modular.user.result.MemberUserCashItemResult;
import vip.ql.member.modular.user.result.MemberUserCashPageResult;
import vip.ql.member.modular.user.param.MemberUserCursorParam;
import vip.ql.member.modular.user.param.MemberUserLotteryDetailParam;
import vip.ql.member.modular.user.param.MemberUserLotteryPageParam;
import vip.ql.member.modular.user.param.MemberUserPageParam;
import vip.ql.member.modular.user.result.MemberUserCommissionItemResult;
import vip.ql.member.modular.user.result.MemberUserCursorResult;
import vip.ql.member.modular.user.result.MemberUserBriefResult;
import vip.ql.member.modular.user.result.MemberUserDetailResult;
import vip.ql.member.modular.user.result.MemberUserLotteryDetailResult;
import vip.ql.member.modular.user.result.MemberUserLotteryDrawRecordResult;
import vip.ql.member.modular.user.result.MemberUserLotteryItemResult;
import vip.ql.member.modular.advertise.MemberAdvertiseAssetQuery;
import vip.ql.member.modular.user.result.MemberUserAssetStatResult;
import vip.ql.member.modular.user.result.MemberUserLotteryStatResult;
import vip.ql.member.modular.user.service.MemberUserService;
import vip.ql.member.modular.user.support.MemberListCursorSupport;
import vip.ql.member.modular.user.support.MemberUserIdResolveSupport;
import vip.ql.order.api.param.OrderAllocDetailPageParam;
import vip.ql.order.modular.business.entity.ShopOrderAllocDetail;
import vip.ql.order.modular.manage.entity.ShopOrder;
import vip.ql.order.modular.manage.entity.ShopOrderProduct;
import vip.ql.order.modular.manage.param.ShopOrderPageParam;
import vip.ql.order.modular.manage.result.ShopOrderManagePageWrapResult;
import vip.ql.signin.api.SignInApi;
import vip.ql.signin.api.param.SignInPackageQueryParam;
import vip.ql.signin.api.result.SignInUserLotteryStatResult;
import vip.ql.signin.modular.packagesign.entity.MemberFirstOrderSign;
import vip.ql.order.api.OrderApi;

import java.io.File;
import java.io.IOException;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;

/**
 * 会员用户服务实现
 *
 * @author lyq
 */
@Slf4j
@Service
public class MemberUserServiceImpl extends ServiceImpl<MemberUserExtMapper, MemberUserExt>
        implements MemberUserService {

    private static final String NOT_DELETE = "NOT_DELETE";

    @Resource
    private MemberClientUserMapper memberClientUserMapper;

    @Resource
    private MemberUserIdResolveSupport memberUserIdResolveSupport;

    @Resource
    private MemberClientUserExtMapper memberClientUserExtMapper;

    @Resource
    private MemberReferrerMapper memberReferrerMapper;

    @Resource
    private OrderApi orderApi;

    @Resource
    private vip.ql.member.modular.team.mapper.UserTeamClosureMapper userTeamClosureMapper;

    @Resource
    private vip.ql.member.modular.team.mapper.UserTeamStatMapper userTeamStatMapper;

    @Resource
    private SignInApi signInApi;

    @Resource
    private MemberSignInSupportApi memberSignInSupportApi;

    @Resource
    private BizAllocationBeneficiaryMapper bizAllocationBeneficiaryMapper;

    @Resource
    private BizRoleMapper bizRoleMapper;

    @Resource
    private BizEarningRecordMapper bizEarningRecordMapper;

    @Resource
    private DeliveryStationMapper deliveryStationMapper;

    @Resource
    private LogisticsWarehouseMapper logisticsWarehouseMapper;

    @Resource
    private vip.ql.member.modular.stats.service.MemberStatsService memberStatsService;

    @Resource
    private FinanceMemberSupportApi financeMemberSupportApi;

    @Resource
    private MemberAdvertiseAssetQuery memberAdvertiseAssetQuery;

    @Resource
    private MemberLevelMapper memberLevelMapper;

    @Override
    public Page<MemberUserExt> page(MemberUserPageParam pageParam) {
        Set<Long> extFilterIds = resolvePageFilterIds(pageParam);
        if (extFilterIds != null && extFilterIds.isEmpty()) {
            return emptyPage();
        }

        LambdaQueryWrapper<MemberClientUser> clientQuery = buildClientQuery(pageParam, extFilterIds, true);
        selectListFields(clientQuery);

        Page<MemberClientUser> pageReq = CommonPageRequest.defaultPage();
        Long statsTotal = null;
        if (isUnfilteredAllQuery(pageParam, extFilterIds)) {
            statsTotal = memberStatsService.getRegisteredUserCount();
            pageReq.setSearchCount(false);
        }
        // 选择器等轻量调用仍走 OFFSET；深翻页请使用 cursorPage
        Page<MemberClientUser> clientPage = memberClientUserMapper.selectPage(pageReq, clientQuery);
        if (statsTotal != null) {
            clientPage.setTotal(statsTotal);
        }
        Page<MemberUserExt> enriched = enrichClientPage(clientPage);
        if (pageParam.getTeamAncestorUserId() != null) {
            fillTeamStats(enriched.getRecords());
        }
        return enriched;
    }

    @Override
    public void export(MemberUserPageParam pageParam, HttpServletResponse response) throws IOException {
        Set<Long> extFilterIds = intersectFilterIds(resolveExtFilterIds(pageParam),
                resolveReferrerFilterIds(pageParam.getReferrerUserId()));
        if (extFilterIds != null && extFilterIds.isEmpty()) {
            throw new CommonException("没有可导出的数据");
        }
        LambdaQueryWrapper<MemberClientUser> clientQuery = buildClientQuery(pageParam, extFilterIds, true);
        selectListFields(clientQuery);
        clientQuery.last("LIMIT 5000");
        List<MemberClientUser> clientUsers = memberClientUserMapper.selectList(clientQuery);
        if (ObjectUtil.isEmpty(clientUsers)) {
            throw new CommonException("没有可导出的数据");
        }
        Page<MemberClientUser> clientPage = new Page<>(1, clientUsers.size(), false);
        clientPage.setRecords(clientUsers);
        List<MemberUserExt> records = enrichClientPage(clientPage).getRecords();

        List<Long> userIds = CollStreamUtil.toList(records, MemberUserExt::getId);
        Map<Long, LotteryStat> lotteryStatMap = loadLotteryStatMap(userIds);
        Map<Long, MemberAdvertiseAssetQuery.MemberAdvertiseAsset> assetMap = memberAdvertiseAssetQuery.load(userIds);
        Map<String, String> levelNameMap = loadLevelNameMap();
        List<MemberUserExportRow> rows = records.stream().map(user -> {
            MemberUserExportRow row = new MemberUserExportRow();
            row.setId(user.getId());
            row.setCid(user.getCid());
            row.setAccount(user.getAccount());
            row.setName(user.getName());
            row.setRealName(user.getRealName());
            row.setPhone(user.getPhone());
            row.setReferrerCid(user.getReferrerCid());
            row.setReferrerName(user.getReferrerName());
            row.setRoleNames(resolveRoleNames(user.getRoleCodesJson()));
            if (StrUtil.isNotBlank(user.getBenefitLevel())) {
                row.setLevelName(StrUtil.blankToDefault(levelNameMap.get(user.getBenefitLevel()), "未知等级"));
            }
            row.setBalance(user.getBalance());
            MemberAdvertiseAssetQuery.MemberAdvertiseAsset asset = assetMap.getOrDefault(user.getId(),
                    new MemberAdvertiseAssetQuery.MemberAdvertiseAsset());
            row.setYuanbao(asset.yuanbao());
            row.setCashIncome(asset.cashIncome());
            row.setRefundCredit(user.getRefundCredit());
            row.setRechargeCredit(user.getRechargeCredit());
            row.setCommissionAmount(user.getCommissionAmount());
            row.setDebtAmount(user.getDebtAmount());
            LotteryStat stat = lotteryStatMap.getOrDefault(user.getId(), LotteryStat.empty());
            row.setLotteryAmount(stat.amount);
            row.setLotteryCount(stat.count);
            row.setOrderCount(user.getOrderCount());
            row.setOrderAmount(user.getOrderAmount());
            row.setCreateTime(user.getUserCreateTime());
            row.setLastLoginTime(user.getLastLoginTime());
            return row;
        }).collect(Collectors.toList());
        File tempFile = null;
        try {
            String fileName = "会员列表_" + DateUtil.format(DateTime.now(), DatePattern.PURE_DATETIME_PATTERN) + ".xlsx";
            tempFile = FileUtil.file(FileUtil.getTmpDir() + FileUtil.FILE_SEPARATOR + fileName);
            EasyExcel.write(tempFile.getPath(), MemberUserExportRow.class).sheet("会员列表").doWrite(rows);
            CommonDownloadUtil.download(tempFile, response);
        } catch (Exception e) {
            log.error(">>> 会员列表导出失败：", e);
            CommonResponseUtil.renderError(response, "会员列表导出失败");
        } finally {
            FileUtil.del(tempFile);
        }
    }

    /**
     * 游标翻页：首页才 COUNT；create_time+id 倒序，多取一条判断 hasMore。
     */
    @Override
    public MemberUserCursorResult cursorPage(MemberUserCursorParam cursorParam) {
        MemberUserPageParam pageParam = cursorParam.toPageParam();
        Set<Long> extFilterIds = intersectFilterIds(resolveExtFilterIds(pageParam),
                resolveReferrerFilterIds(pageParam.getReferrerUserId()));
        if (extFilterIds != null && extFilterIds.isEmpty()) {
            return new MemberUserCursorResult(Collections.emptyList(), null, false, 0L);
        }

        int size = cursorParam.getSize() == null ? 20 : Math.max(1, Math.min(cursorParam.getSize(), 50));
        MemberListCursorSupport.Cursor cursor = MemberListCursorSupport.decode(cursorParam.getCursor());
        boolean firstPage = cursor.createTime() == null || StrUtil.isBlank(cursor.id());

        // 总数只在首页统计；翻页复用前端已缓存 total，避免每次 COUNT 拖垮连接
        CompletableFuture<Long> totalFuture = firstPage
                ? CompletableFuture.supplyAsync(() -> {
                    try {
                        return count(pageParam);
                    } catch (Exception e) {
                        log.warn("会员列表总数统计失败，列表仍返回: {}", e.getMessage());
                        return -1L;
                    }
                })
                : CompletableFuture.completedFuture(-1L);

        LambdaQueryWrapper<MemberClientUser> clientQuery = buildClientQuery(pageParam, extFilterIds, true);
        selectListFields(clientQuery);
        if (!firstPage) {
            Date cursorTime = cursor.createTime();
            String cursorId = cursor.id();
            Long cursorPk = cursorId == null || cursorId.isBlank() ? null : Long.valueOf(cursorId);
            clientQuery.and(q -> q.lt(MemberClientUser::getCreateTime, cursorTime)
                    .or(w -> w.eq(MemberClientUser::getCreateTime, cursorTime)
                            .lt(MemberClientUser::getId, cursorPk)));
        }
        clientQuery.last("LIMIT " + (size + 1));

        List<MemberClientUser> fetched = memberClientUserMapper.selectList(clientQuery);
        boolean hasMore = fetched.size() > size;
        List<MemberClientUser> pageUsers = hasMore ? fetched.subList(0, size) : fetched;

        Page<MemberClientUser> clientPage = new Page<>(1, size, false);
        clientPage.setRecords(pageUsers);
        Page<MemberUserExt> enriched = enrichClientPage(clientPage);

        String nextCursor = null;
        if (hasMore && CollUtil.isNotEmpty(pageUsers)) {
            MemberClientUser last = pageUsers.get(pageUsers.size() - 1);
            nextCursor = MemberListCursorSupport.encode(last.getCreateTime(), last.getId());
        }
        long total = totalFuture.join();
        return new MemberUserCursorResult(enriched.getRecords(), nextCursor, hasMore, total);
    }

    private Page<MemberUserExt> enrichClientPage(Page<MemberClientUser> clientPage) {
        Page<MemberUserExt> page = new Page<>(clientPage.getCurrent(), clientPage.getSize(), clientPage.getTotal());
        if (CollUtil.isEmpty(clientPage.getRecords())) {
            return page;
        }

        List<Long> userIdList = CollStreamUtil.toList(clientPage.getRecords(), MemberClientUser::getId);

        // 本地库查询与订单 Feign 全部并行
        RequestAttributes requestAttributes = RequestContextHolder.getRequestAttributes();
        CompletableFuture<Map<Long, MemberUserExt>> extFuture = CompletableFuture.supplyAsync(
                () -> this.listByIds(userIdList).stream()
                        .collect(Collectors.toMap(MemberUserExt::getId, e -> e, (a, b) -> a)));
        CompletableFuture<Map<Long, MemberReferrer>> agentFuture = CompletableFuture.supplyAsync(
                () -> memberReferrerMapper.selectList(new LambdaQueryWrapper<MemberReferrer>()
                                .in(MemberReferrer::getUserId, userIdList))
                        .stream()
                        .collect(Collectors.toMap(MemberReferrer::getUserId, a -> a, (a, b) -> a)));
        CompletableFuture<Map<Long, OrderStat>> orderFuture = CompletableFuture.supplyAsync(
                () -> withRequestAttributes(requestAttributes, () -> loadOrderStatMap(userIdList)));
        CompletableFuture<Map<Long, CommissionStat>> commissionFuture = CompletableFuture.supplyAsync(
                () -> withRequestAttributes(requestAttributes, () -> loadCommissionStatMap(userIdList)));
        CompletableFuture<Map<Long, String>> sourceFuture = CompletableFuture.supplyAsync(
                () -> loadSourceMap(userIdList));

        Map<Long, MemberUserExt> extMap = extFuture.join();
        Map<Long, MemberReferrer> agentMap = agentFuture.join();
        Set<Long> referrerIds = agentMap.values().stream()
                .map(MemberReferrer::getParentUserId)
                .filter(java.util.Objects::nonNull)
                .collect(Collectors.toSet());
        Map<Long, MemberClientUser> referrerMap = referrerIds.isEmpty() ? Collections.emptyMap()
                : memberClientUserMapper.selectList(new LambdaQueryWrapper<MemberClientUser>()
                        .select(MemberClientUser::getId, MemberClientUser::getCid, MemberClientUser::getName, MemberClientUser::getNickname)
                        .in(MemberClientUser::getId, referrerIds))
                .stream()
                .collect(Collectors.toMap(MemberClientUser::getId, u -> u, (a, b) -> a));

        Map<Long, String> serviceProviderNameMap = loadServiceProviderNameMap(
                extMap.values().stream().map(MemberUserExt::getBoundServiceProviderId).filter(java.util.Objects::nonNull).collect(Collectors.toSet()));
        Map<String, String> beneficiaryNameMap = loadBeneficiaryNameMap(collectBeneficiaryCodes(extMap.values()));
        Map<Long, String> sourceMap = sourceFuture.join();
        Map<Long, OrderStat> orderStatMap = orderFuture.join();
        Map<Long, CommissionStat> commissionStatMap = commissionFuture.join();
        Map<Long, BigDecimal> debtMap = financeMemberSupportApi.sumUnpaidByUser(userIdList);
        Map<Long, BigDecimal> roleBalMap = sumRoleBalanceByUser(userIdList);

        List<MemberUserExt> records = clientPage.getRecords().stream()
                .map(cu -> buildRecord(cu, extMap, agentMap, referrerMap, sourceMap,
                        orderStatMap, commissionStatMap, serviceProviderNameMap, beneficiaryNameMap))
                .collect(Collectors.toList());
        Map<Long, Integer> boundSpCidMap = memberUserIdResolveSupport.mapCidByLongIds(records.stream()
                .map(MemberUserExt::getBoundServiceProviderId)
                .filter(java.util.Objects::nonNull)
                .collect(Collectors.toSet()));
        records.forEach(r -> {
            r.setBoundServiceProviderCid(boundSpCidMap.get(r.getBoundServiceProviderId()));
            r.setDebtAmount(debtMap.getOrDefault(r.getId(), BigDecimal.ZERO));
            r.setCommissionBalance(roleBalMap.getOrDefault(r.getId(), BigDecimal.ZERO));
        });
        page.setRecords(records);
        return page;
    }

    private void selectListFields(LambdaQueryWrapper<MemberClientUser> query) {
        // 列表只需展示字段，避免拉密码/证件号触发多余 SM4 解密
        query.select(MemberClientUser::getId, MemberClientUser::getCid, MemberClientUser::getAccount, MemberClientUser::getName,
                MemberClientUser::getNickname, MemberClientUser::getPhone, MemberClientUser::getAvatar,
                MemberClientUser::getUserStatus, MemberClientUser::getCreateTime,
                MemberClientUser::getLatestLoginTime);
    }

    @Override
    public long count(MemberUserPageParam pageParam) {
        Set<Long> extFilterIds = intersectFilterIds(resolveExtFilterIds(pageParam),
                resolveReferrerFilterIds(pageParam.getReferrerUserId()));
        if (extFilterIds != null && extFilterIds.isEmpty()) {
            return 0L;
        }
        if (isUnfilteredAllQuery(pageParam, extFilterIds)) {
            return memberStatsService.getRegisteredUserCount();
        }
        Long total = memberClientUserMapper.selectCount(buildClientQuery(pageParam, extFilterIds, false));
        return total == null ? 0L : total;
    }

    private boolean isUnfilteredAllQuery(MemberUserPageParam pageParam, Set<Long> extFilterIds) {
        if (extFilterIds != null) {
            return false;
        }
        return ObjectUtil.isAllEmpty(
                pageParam.getUserId(),
                pageParam.getSearchKey(),
                pageParam.getName(),
                pageParam.getPhone(),
                pageParam.getStartCreateTime(),
                pageParam.getEndCreateTime(),
                pageParam.getSpecialIdentity(),
                pageParam.getIdentityTag(),
                pageParam.getBeneficiaryCode(),
                pageParam.getReferrerUserId());
    }

    /**
     * @param withOrder COUNT 查询禁止带 ORDER BY，否则大表易慢到断连
     */
    private LambdaQueryWrapper<MemberClientUser> buildClientQuery(MemberUserPageParam pageParam,
                                                                  Set<Long> extFilterIds,
                                                                  boolean withOrder) {
        LambdaQueryWrapper<MemberClientUser> clientQuery = new LambdaQueryWrapper<>();
        // 仅用等值条件，便于命中 (DELETE_FLAG, CREATE_TIME) 索引；OR IS NULL 会退化为 filesort 全表扫描
        clientQuery.eq(MemberClientUser::getDeleteFlag, NOT_DELETE);

        if (extFilterIds != null) {
            clientQuery.in(MemberClientUser::getId, extFilterIds);
        }
        String userCode = requireNumericCode(pageParam.getUserId(), "输入用户编码有误，请重新输入");
        if (userCode != null) {
            clientQuery.eq(MemberClientUser::getId, memberUserIdResolveSupport.resolveForFilter(userCode));
        }
        if (ObjectUtil.isNotEmpty(pageParam.getSearchKey())) {
            String key = pageParam.getSearchKey();
            clientQuery.and(q -> q.like(MemberClientUser::getAccount, key)
                    .or().like(MemberClientUser::getName, key)
                    .or().like(MemberClientUser::getNickname, key)
                    .or().like(MemberClientUser::getPhone, key)
                    .or().like(MemberClientUser::getId, key));
        }
        if (ObjectUtil.isNotEmpty(pageParam.getName())) {
            String name = pageParam.getName();
            clientQuery.and(q -> q.like(MemberClientUser::getName, name)
                    .or().like(MemberClientUser::getNickname, name));
        }
        if (ObjectUtil.isNotEmpty(pageParam.getPhone())) {
            String phoneKey = pageParam.getPhone().trim();
            // 手机号只做精确匹配：PHONE 为 SM4 密文，同时兼容账号即手机号
            String phoneCipher = CommonCryptogramUtil.doSm4CbcEncrypt(phoneKey);
            clientQuery.and(q -> q.eq(MemberClientUser::getPhone, phoneCipher)
                    .or().eq(MemberClientUser::getPhone, phoneKey)
                    .or().eq(MemberClientUser::getAccount, phoneKey));
        }
        if (ObjectUtil.isAllNotEmpty(pageParam.getStartCreateTime(), pageParam.getEndCreateTime())) {
            Date start = DateUtil.parse(pageParam.getStartCreateTime());
            Date end = DateUtil.parse(pageParam.getEndCreateTime());
            clientQuery.ge(MemberClientUser::getCreateTime, start).le(MemberClientUser::getCreateTime, end);
        }
        if (withOrder) {
            clientQuery.orderByDesc(MemberClientUser::getCreateTime).orderByDesc(MemberClientUser::getId);
        }
        return clientQuery;
    }

    private static <T> T withRequestAttributes(RequestAttributes attributes, java.util.function.Supplier<T> supplier) {
        RequestAttributes previous = RequestContextHolder.getRequestAttributes();
        try {
            if (attributes != null) {
                RequestContextHolder.setRequestAttributes(attributes, true);
            }
            return supplier.get();
        } finally {
            if (previous != null) {
                RequestContextHolder.setRequestAttributes(previous, true);
            } else {
                RequestContextHolder.resetRequestAttributes();
            }
        }
    }

    @Override
    public MemberUserCashPageResult cashPage(MemberUserCashPageParam pageParam) {
        long current = pageParam.getCurrent() == null ? 1L : pageParam.getCurrent();
        long size = pageParam.getSize() == null ? 10L : pageParam.getSize();
        FinanceUserCashUserPageResult source = financeMemberSupportApi.pageUserCash(
                pageParam.getUserId(), current, size, pageParam.getAssetType(), pageParam.getApplyStatus(),
                pageParam.getPayStatus(), pageParam.getCreateTimeStart(), pageParam.getCreateTimeEnd());
        MemberUserCashPageResult result = new MemberUserCashPageResult();
        if (source == null || source.getRecords() == null) {
            return result;
        }
        result.setTotal(source.getTotal());
        result.setRecords(source.getRecords().stream().map(this::toCashItem).toList());
        return result;
    }

    private MemberUserCashItemResult toCashItem(FinanceUserCash cash) {
        MemberUserCashItemResult item = new MemberUserCashItemResult();
        item.setId(cash.getId());
        item.setCreateTime(cash.getCreateTime());
        item.setCashNo(cash.getCashNo());
        item.setAssetType(cash.getAssetType());
        item.setRoleId(cash.getRoleId());
        item.setAssetTypeLabel(cash.getAssetTypeLabel());
        item.setMoney(cash.getMoney());
        item.setServiceFee(cash.getServiceFee());
        item.setActualMoney(cash.getActualMoney());
        item.setPayeeType(cash.getPayeeType());
        item.setPayeeBankName(cash.getPayeeBankName());
        item.setPayeeAccountNo(cash.getPayeeAccountNo());
        item.setPayeeAccountName(cash.getPayeeAccountName());
        item.setApplyStatus(cash.getApplyStatus());
        item.setPayStatus(cash.getPayStatus());
        return item;
    }

    @Override
    public Page<MemberUserCommissionItemResult> commissionPage(MemberUserCommissionPageParam pageParam) {
        OrderAllocDetailPageParam orderParam = new OrderAllocDetailPageParam();
        orderParam.setUserId(pageParam.getUserId());
        orderParam.setCurrent(pageParam.getCurrent());
        orderParam.setSize(pageParam.getSize());
        orderParam.setBuyerCid(pageParam.getBuyerCid());
        orderParam.setOrderNo(pageParam.getOrderNo());
        orderParam.setAllocOrderType(pageParam.getOrderType());
        orderParam.setCommissionScene(pageParam.getScene());
        Page<ShopOrderAllocDetail> allocPage = orderApi.pageAllocDetails(orderParam);

        List<MemberUserCommissionItemResult> records = new ArrayList<>();
        if (CollUtil.isNotEmpty(allocPage.getRecords())) {
            List<Long> orderIds = collectOrderIdsFromAllocDetails(allocPage.getRecords());
            Map<Long, ShopOrder> orderMap = loadOrderMap(orderIds);
            Map<Long, String> productSummaryMap = loadProductSummaryMap(orderIds);
            records.addAll(allocPage.getRecords().stream()
                    .map(alloc -> buildCommissionRow(alloc, orderMap, productSummaryMap))
                    .collect(Collectors.toList()));
            Map<Long, Integer> buyerCidMap = memberUserIdResolveSupport.mapCidByLongIds(records.stream()
                    .map(MemberUserCommissionItemResult::getBuyerUserId)
                    .filter(java.util.Objects::nonNull)
                    .collect(Collectors.toSet()));
            records.forEach(r -> r.setBuyerCid(buyerCidMap.get(r.getBuyerUserId())));
        }

        // 合并招商身份分佣（biz_earning_record，仅 biz_order 类型，避免与商城明细重复计数）。
        // 招商记录没有下单人/订单类型/场景概念，命中这些筛选时不参与合并。
        long total = allocPage.getTotal();
        boolean mallOnlyFilter = StrUtil.isNotBlank(pageParam.getBuyerCid())
                || StrUtil.isNotBlank(pageParam.getOrderType())
                || StrUtil.isNotBlank(pageParam.getScene());
        long pageCurrent = pageParam.getCurrent() == null ? 1L : pageParam.getCurrent().longValue();
        long pageSize = pageParam.getSize() == null ? 10L : pageParam.getSize().longValue();
        if (!mallOnlyFilter && pageParam.getUserId() != null) {
            Page<BizEarningRecord> bizPage = bizEarningRecordMapper.selectPage(
                    new Page<>(pageCurrent, pageSize),
                    new LambdaQueryWrapper<BizEarningRecord>()
                            .eq(BizEarningRecord::getUserId, pageParam.getUserId())
                            .eq(BizEarningRecord::getEarnType, EARN_TYPE_BIZ_ORDER)
                            .like(StrUtil.isNotBlank(pageParam.getOrderNo()),
                                    BizEarningRecord::getSourceOrderNo, pageParam.getOrderNo())
                            .orderByDesc(BizEarningRecord::getCreateTime)
                            .orderByDesc(BizEarningRecord::getId));
            total += bizPage.getTotal();
            if (CollUtil.isNotEmpty(bizPage.getRecords())) {
                bizPage.getRecords().forEach(record -> records.add(buildBizCommissionRow(record)));
            }
        }

        records.sort(Comparator.comparing(MemberUserCommissionItemResult::getCreateTime,
                Comparator.nullsLast(Comparator.reverseOrder())));
        int size = (int) Math.max(1L, pageSize);
        List<MemberUserCommissionItemResult> pageRecords = records.size() > size
                ? records.subList(0, size) : records;
        Page<MemberUserCommissionItemResult> result = new Page<>(pageCurrent, size, total);
        result.setRecords(pageRecords);
        return result;
    }

    @Override
    public Page<MemberUserLotteryItemResult> lotteryPage(MemberUserLotteryPageParam pageParam) {
        SignInPackageQueryParam query = new SignInPackageQueryParam();
        query.setUserId(pageParam.getUserId());
        query.setCurrent(pageCurrent(pageParam.getCurrent()));
        query.setSize(pageSize(pageParam.getSize()));
        Page<MemberFirstOrderSign> signPage = signInApi.pagePackages(query);

        Page<MemberUserLotteryItemResult> result = new Page<>(signPage.getCurrent(), signPage.getSize(),
                signPage.getTotal());
        if (CollUtil.isEmpty(signPage.getRecords())) {
            result.setRecords(Collections.emptyList());
            return result;
        }

        Map<Long, ShopOrder> orderMap = loadOrderMap(collectOrderIdsFromSigns(signPage.getRecords()));
        result.setRecords(signPage.getRecords().stream()
                .map(sign -> buildLotteryRow(sign, orderMap, new MemberUserLotteryItemResult()))
                .collect(Collectors.toList()));
        return result;
    }

    @Override
    public ShopOrderManagePageWrapResult pointsExchangePage(ShopOrderPageParam pageParam) {
        if (pageParam == null) {
            pageParam = new ShopOrderPageParam();
        }
        pageParam.setIsPointsOrder("Y");
        return orderApi.managePage(pageParam);
    }

    @Override
    public MemberUserLotteryDetailResult lotteryDetail(MemberUserLotteryDetailParam param) {
        MemberFirstOrderSign sign = signInApi.getPackageById(param.getId());
        if (sign == null) {
            throw new CommonException("抽奖记录不存在");
        }
        if (!java.util.Objects.equals(sign.getUserId(), param.getUserId())) {
            throw new CommonException("无权查看该抽奖记录");
        }

        Map<Long, ShopOrder> orderMap = loadOrderMap(sign.getOrderId() == null
                ? Collections.emptyList() : List.of(sign.getOrderId()));
        MemberUserLotteryDetailResult result = buildLotteryRow(sign, orderMap, new MemberUserLotteryDetailResult());
        result.setRecords(loadLotteryDrawLogs(sign).stream()
                .map(this::buildLotteryDrawRecord)
                .collect(Collectors.toList()));
        return result;
    }

    /**
     * 明细按签到包取余额、补贴券和佣金入账。包上没有流水时再按订单补一次，兼容只写了订单号的旧数据。
     */
    private List<MemberSignInRewardLogResult> loadLotteryDrawLogs(MemberFirstOrderSign sign) {
        if (memberSignInSupportApi == null || sign.getUserId() == null) {
            return List.of();
        }
        List<MemberSignInRewardLogResult> logs = List.of();
        if (sign.getId() != null) {
            MemberSignInRewardQueryParam query = new MemberSignInRewardQueryParam();
            query.setUserId(sign.getUserId());
            query.setSignPackageId(sign.getId());
            logs = CollUtil.emptyIfNull(memberSignInSupportApi.listRewardLogs(query));
        }
        if (CollUtil.isEmpty(logs) && sign.getOrderId() != null) {
            MemberSignInRewardQueryParam query = new MemberSignInRewardQueryParam();
            query.setUserId(sign.getUserId());
            query.setOrderId(sign.getOrderId());
            logs = CollUtil.emptyIfNull(memberSignInSupportApi.listRewardLogs(query));
        }
        return logs;
    }

    public static String mapAllocSettleStatus(String settleStatus) {
        String s = StrUtil.blankToDefault(settleStatus, "").trim();
        if ("SETTLED".equalsIgnoreCase(s)) {
            return "settled";
        }
        if ("FAILED".equalsIgnoreCase(s)) {
            return "failed";
        }
        return "pending";
    }

    @Override
    public MemberUserBriefResult briefByCid(String cidText) {
        String key = StrUtil.trim(cidText);
        if (StrUtil.isBlank(key) || !key.matches("\\d{1,10}")) {
            throw new CommonException("请输入用户编码");
        }
        long parsed;
        try {
            parsed = Long.parseLong(key);
        } catch (NumberFormatException ex) {
            throw new CommonException("请输入用户编码");
        }
        if (parsed > Integer.MAX_VALUE) {
            throw new CommonException("请输入用户编码");
        }
        MemberClientUser user = memberClientUserMapper.selectBriefByCid((int) parsed);
        if (user == null || user.getId() == null) {
            throw new CommonException("未找到该用户");
        }
        MemberUserBriefResult result = new MemberUserBriefResult();
        result.setId(user.getId());
        result.setCid(user.getCid());
        result.setAccount(user.getAccount());
        result.setNickname(StrUtil.blankToDefault(user.getNickname(), user.getName()));
        result.setPhone(user.getPhone());
        result.setAvatar(user.getAvatar());
        result.setUserStatus(user.getUserStatus());
        return result;
    }

    @Override
    public MemberUserDetailResult detail(Long userId) {
        MemberClientUser clientUser = memberClientUserMapper.selectById(userId);
        if (ObjectUtil.isEmpty(clientUser)) {
            throw new CommonException("用户不存在，id值为：{}", userId);
        }
        MemberUserExt ext = this.getById(userId);
        if (ext == null) {
            ext = new MemberUserExt();
            ext.setId(userId);
            ext.setBalance(BigDecimal.ZERO);
            ext.setPoints(0);
            ext.setRefundCredit(BigDecimal.ZERO);
            ext.setRechargeCredit(BigDecimal.ZERO);
            ext.setRechargeCreditFrozen(BigDecimal.ZERO);
        }

        Map<Long, String> sourceMap = loadSourceMap(Collections.singletonList(userId));
        Map<Long, OrderStat> orderStatMap = loadOrderStatMap(Collections.singletonList(userId));
        Map<Long, CommissionStat> commissionStatMap = loadCommissionStatMap(Collections.singletonList(userId));
        Map<Long, LotteryStat> lotteryStatMap = loadLotteryStatMap(Collections.singletonList(userId));
        Set<Long> spIds = ext.getBoundServiceProviderId() != null
                ? Collections.singleton(ext.getBoundServiceProviderId()) : Collections.emptySet();
        Map<Long, String> serviceProviderNameMap = loadServiceProviderNameMap(spIds);

        MemberReferrer agent = memberReferrerMapper.selectOne(new LambdaQueryWrapper<MemberReferrer>()
                .eq(MemberReferrer::getUserId, userId).last("LIMIT 1"));
        Long referrerUserId = agent != null ? agent.getParentUserId() : null;
        MemberClientUser referrer = referrerUserId != null
                ? memberClientUserMapper.selectById(referrerUserId) : null;

        MemberUserDetailResult result = new MemberUserDetailResult();
        result.setUserId(userId);
        result.setCid(clientUser.getCid());
        result.setAccount(clientUser.getAccount());
        result.setNickname(StrUtil.blankToDefault(clientUser.getNickname(), clientUser.getName()));
        result.setRealName(clientUser.getName());
        result.setPhone(resolvePlainPhone(clientUser));
        result.setAvatar(clientUser.getAvatar());
        result.setCreateTime(clientUser.getCreateTime());
        result.setLastLoginTime(clientUser.getLatestLoginTime());
        result.setUserStatus(ObjectUtil.defaultIfNull(clientUser.getUserStatus(), "ENABLE"));
        result.setRemark(ext.getRemark());
        result.setBalance(ObjectUtil.defaultIfNull(ext.getBalance(), BigDecimal.ZERO));
        result.setPoints(ObjectUtil.defaultIfNull(ext.getPoints(), 0));
        result.setVoucherBalance(ObjectUtil.defaultIfNull(ext.getVoucherBalance(), BigDecimal.ZERO));
        result.setPerformanceAmount(ObjectUtil.defaultIfNull(ext.getPerformanceAmount(), BigDecimal.ZERO));
        result.setSubsidyBalance(ObjectUtil.defaultIfNull(ext.getSubsidyBalance(), BigDecimal.ZERO));
        result.setWithdrawAmount(financeMemberSupportApi.sumCompletedWithdraw(userId));
        result.setHealthVoucherBalance(ObjectUtil.defaultIfNull(ext.getHealthVoucherBalance(), BigDecimal.ZERO));
        result.setRefundCredit(ObjectUtil.defaultIfNull(ext.getRefundCredit(), BigDecimal.ZERO));
        result.setRechargeCredit(ObjectUtil.defaultIfNull(ext.getRechargeCredit(), BigDecimal.ZERO));
        result.setRechargeCreditFrozen(ObjectUtil.defaultIfNull(ext.getRechargeCreditFrozen(), BigDecimal.ZERO));
        result.setCommissionCalcEnabled(ext.getCommissionCalcEnabled());
        result.setRegionProvince(ext.getRegionProvince());
        result.setRegionCity(ext.getRegionCity());
        result.setRegionDistrict(ext.getRegionDistrict());
        result.setBoundServiceProviderId(ext.getBoundServiceProviderId());
        if (ext.getBoundServiceProviderId() != null) {
            Map<Long, Integer> spCidMap = memberUserIdResolveSupport.mapCidByLongIds(
                    Collections.singletonList(ext.getBoundServiceProviderId()));
            result.setBoundServiceProviderCid(spCidMap.get(ext.getBoundServiceProviderId()));
        }
        result.setIdentityTag(ext.getIdentityTag());
        result.setIdentityTagName(MemberIdentityTagEnum.getLabel(ext.getIdentityTag()));
        result.setBenefitLevel(ext.getBenefitLevel());

        String source = sourceMap.get(userId);
        result.setRegisterSource(source);
        result.setRegisterSourceName(MemberRegisterSourceEnum.getLabel(source));

        if (ext.getBoundServiceProviderId() != null) {
            result.setServiceProviderName(serviceProviderNameMap.get(ext.getBoundServiceProviderId()));
        }

        String beneficiaryCode = StrUtil.blankToDefault(ext.getSpecialIdentity(),
                BeneficiaryMemberRoleMapper.inferBeneficiaryFromIdentity(ext.getIdentityTag()));
        result.setBeneficiaryCode(beneficiaryCode);
        Map<String, String> beneficiaryNameMap = loadBeneficiaryNameMap(collectBeneficiaryCodes(Collections.singletonList(ext)));
        if (StrUtil.isNotBlank(beneficiaryCode)) {
            result.setBeneficiaryName(beneficiaryNameMap.get(beneficiaryCode));
        }
        // 角色开通时间与管辖区域（biz_role 真实来源，按 roleId/beneficiaryCode 关联）
        Map<String, String> roleOpenTimeByRoleId = new HashMap<>();
        Map<String, String> roleOpenTimeByCode = new HashMap<>();
        Map<String, String> roleRegionByRoleId = new HashMap<>();
        Map<String, String> roleRegionByCode = new HashMap<>();
        for (BizRole role : bizRoleMapper.selectList(new LambdaQueryWrapper<BizRole>()
                .eq(BizRole::getUserId, userId)
                .eq(BizRole::getStatus, "active"))) {
            if (role.getCreateTime() != null) {
                String openTime = DateUtil.formatDateTime(role.getCreateTime());
                if (role.getId() != null) {
                    roleOpenTimeByRoleId.put(String.valueOf(role.getId()), openTime);
                }
                if (StrUtil.isNotBlank(role.getBeneficiaryCode())) {
                    roleOpenTimeByCode.put(role.getBeneficiaryCode(), openTime);
                }
            }
            List<String> regionParts = new ArrayList<>();
            if (StrUtil.isNotBlank(role.getProvince())) {
                regionParts.add(role.getProvince());
            }
            if (StrUtil.isNotBlank(role.getCity())) {
                regionParts.add(role.getCity());
            }
            if (StrUtil.isNotBlank(role.getDistrict())) {
                regionParts.add(role.getDistrict());
            }
            if (!regionParts.isEmpty()) {
                String region = String.join(" / ", regionParts);
                if (role.getId() != null) {
                    roleRegionByRoleId.put(String.valueOf(role.getId()), region);
                }
                if (StrUtil.isNotBlank(role.getBeneficiaryCode())) {
                    roleRegionByCode.put(role.getBeneficiaryCode(), region);
                }
            }
        }
        result.setRoleCodesJson(enrichRoleCodesJson(ext.getRoleCodesJson(), beneficiaryCode, beneficiaryNameMap,
                roleOpenTimeByRoleId, roleOpenTimeByCode, roleRegionByRoleId, roleRegionByCode));

        if (referrerUserId != null) {
            result.setReferrerUserId(referrerUserId);
            if (referrer != null) {
                result.setReferrerCid(referrer.getCid());
                result.setReferrerName(StrUtil.blankToDefault(referrer.getNickname(), referrer.getName()));
            }
        }

        OrderStat orderStat = orderStatMap.getOrDefault(userId, OrderStat.empty());
        result.setOrderCount(orderStat.count);
        result.setOrderAmount(orderStat.amount);

        CommissionStat commissionStat = commissionStatMap.getOrDefault(userId, CommissionStat.empty());
        result.setPendingCommission(commissionStat.pending);
        result.setSettledCommission(commissionStat.settled);
        result.setCommissionAmount(commissionStat.settled);

        Map<Long, BigDecimal> debtMap = financeMemberSupportApi.sumUnpaidByUser(Collections.singletonList(userId));
        Map<Long, BigDecimal> roleBalMap = sumRoleBalanceByUser(Collections.singletonList(userId));
        result.setDebtAmount(debtMap.getOrDefault(userId, BigDecimal.ZERO));
        result.setCommissionBalance(roleBalMap.getOrDefault(userId, BigDecimal.ZERO));

        LotteryStat lotteryStat = lotteryStatMap.getOrDefault(userId, LotteryStat.empty());
        result.setLotteryAmount(lotteryStat.amount);
        result.setLotteryCount(lotteryStat.count);

        MemberAdvertiseAssetQuery.MemberAdvertiseAsset advertiseAsset =
                memberAdvertiseAssetQuery.load(Collections.singletonList(userId))
                        .getOrDefault(userId, new MemberAdvertiseAssetQuery.MemberAdvertiseAsset());
        result.setYuanbao(advertiseAsset.yuanbao());
        result.setCashIncome(advertiseAsset.cashIncome());

        DeliveryStation station = deliveryStationMapper.selectOne(new LambdaQueryWrapper<DeliveryStation>()
                .eq(DeliveryStation::getUserId, userId)
                .orderByDesc(DeliveryStation::getCreateTime)
                .last("LIMIT 1"));
        if (station != null) {
            result.setDeliveryStationId(station.getId() == null ? null : String.valueOf(station.getId()));
            result.setDeliveryStationName(station.getStationName());
        }
        LogisticsWarehouse warehouse = logisticsWarehouseMapper.selectOne(new LambdaQueryWrapper<LogisticsWarehouse>()
                .eq(LogisticsWarehouse::getUserId, userId)
                .orderByDesc(LogisticsWarehouse::getCreateTime)
                .last("LIMIT 1"));
        if (warehouse != null) {
            result.setWarehouseId(warehouse.getId() == null ? null : String.valueOf(warehouse.getId()));
            result.setWarehouseName(warehouse.getWarehouseName());
        }
        return result;
    }

    /** 招商身份分佣收益类型（biz_earning_record.earn_type） */
    private static final String EARN_TYPE_BIZ_ORDER = "biz_order";

    private MemberUserCommissionItemResult buildCommissionRow(ShopOrderAllocDetail alloc,
                                                              Map<Long, ShopOrder> orderMap,
                                                              Map<Long, String> productSummaryMap) {
        ShopOrder order = orderMap.get(alloc.getOrderId());
        MemberUserCommissionItemResult row = new MemberUserCommissionItemResult();
        row.setId(alloc.getId());
        row.setOrderId(alloc.getOrderId());
        row.setOrderNo(StrUtil.blankToDefault(order != null ? order.getOrderNo() : null, alloc.getOrderNo()));
        row.setBuyerUserId(order != null ? order.getUserId() : null);
        row.setProductSummary("FIRST_ORDER_LOTTERY".equals(alloc.getRevenueType())
                ? "红包签到"
                : StrUtil.blankToDefault(productSummaryMap.get(alloc.getOrderId()), "商城订单"));
        row.setPayAmount(order != null ? order.getPayAmount() : null);
        row.setOrderTypeLabel(commissionOrderTypeLabel(alloc.getAllocOrderType()));
        row.setSceneLabel(commissionSceneLabel(alloc.getRevenueType()));
        row.setCommissionAmount(ObjectUtil.defaultIfNull(alloc.getAllocAmount(), BigDecimal.ZERO));
        row.setStatus(mapAllocSettleStatus(alloc.getSettleStatus()));
        row.setSourceType("mall");
        row.setCreateTime(formatDateTime(alloc.getCreateTime()));
        return row;
    }

    /** 招商身份分佣（biz_earning_record）转佣金明细行；无下单人与订单类型/场景概念 */
    private MemberUserCommissionItemResult buildBizCommissionRow(BizEarningRecord record) {
        MemberUserCommissionItemResult row = new MemberUserCommissionItemResult();
        row.setId(record.getId());
        row.setOrderNo(record.getSourceOrderNo());
        row.setProductSummary("招商订单");
        row.setOrderTypeLabel("");
        row.setSceneLabel("招商分佣");
        row.setCommissionAmount(ObjectUtil.defaultIfNull(record.getEarnAmount(), BigDecimal.ZERO));
        row.setStatus(mapBizEarningStatus(record.getStatus()));
        row.setSourceType("biz");
        row.setCreateTime(formatDateTime(record.getCreateTime()));
        return row;
    }

    static String mapBizEarningStatus(String status) {
        return switch (StrUtil.blankToDefault(status, "").trim().toLowerCase()) {
            case "settled" -> "settled";
            case "cancelled", "reversed" -> "failed";
            default -> "pending";
        };
    }

    static String commissionOrderTypeLabel(String allocOrderType) {
        return switch (StrUtil.blankToDefault(allocOrderType, "").trim().toUpperCase()) {
            case "FIRST" -> "体验单";
            case "REPURCHASE" -> "复购单";
            default -> "";
        };
    }

    static String commissionSceneLabel(String revenueType) {
        return switch (StrUtil.blankToDefault(revenueType, "").trim().toUpperCase()) {
            case "PROMOTION_COMMISSION" -> "推广佣金";
            case "COMMISSION_ADJUST" -> "后台操作";
            case "FIRST_ORDER_LOTTERY" -> "签到佣金";
            case "ACQUISITION_COMMISSION" -> "拓客佣金";
            case "SHOP_ORDER" -> "商城分润";
            case "DELIVERY_ORDER" -> "配送费";
            case "DELIVERY_FEE" -> "仓储费";
            default -> "";
        };
    }

    private <T extends MemberUserLotteryItemResult> T buildLotteryRow(MemberFirstOrderSign sign,
                                                                      Map<Long, ShopOrder> orderMap,
                                                                      T row) {
        ShopOrder order = orderMap.get(sign.getOrderId());
        int totalChance = ObjectUtil.defaultIfNull(sign.getTotalSignTimes(), 0);
        int usedChance = ObjectUtil.defaultIfNull(sign.getSignedTimes(), 0);
        row.setId(sign.getId());
        row.setOrderId(sign.getOrderId());
        row.setOrderNo(order != null ? order.getOrderNo() : null);
        row.setTotalChance(totalChance);
        row.setUsedChance(usedChance);
        row.setRemainingChance(Math.max(0, totalChance - usedChance));
        row.setGrantedAmount(vip.ql.signin.api.support.LotteryCreditSupport.grantedTotal(
                sign.getGrantedBalance(), sign.getGrantedSubsidy(), sign.getGrantedCommission()));
        row.setStatus(sign.getStatus());
        row.setStatusLabel(lotteryStatusLabel(sign.getStatus()));
        row.setCreateTime(formatDateTime(sign.getCreateTime()));
        return row;
    }

    private String lotteryStatusLabel(String status) {
        String s = StrUtil.blankToDefault(status, "").trim();
        if ("ACTIVE".equalsIgnoreCase(s)) {
            return "进行中";
        }
        if ("COMPLETED".equalsIgnoreCase(s)) {
            return "已完成";
        }
        if ("CANCELLED".equalsIgnoreCase(s)) {
            return "已失效";
        }
        return null;
    }

    private MemberUserLotteryDrawRecordResult buildLotteryDrawRecord(MemberSignInRewardLogResult log) {
        MemberUserLotteryDrawRecordResult row = new MemberUserLotteryDrawRecordResult();
        row.setId(log.getId());
        row.setAmount(ObjectUtil.defaultIfNull(log.getAmount(), BigDecimal.ZERO));
        row.setCreateTime(log.getCreateTime());
        row.setDescription(log.getDescription());
        row.setAccount(log.getAccount());
        row.setSignedTimes(log.getSignedTimes());
        row.setTotalSignTimes(log.getTotalSignTimes());
        return row;
    }

    private Map<Long, ShopOrder> loadOrderMap(List<Long> orderIds) {
        if (CollUtil.isEmpty(orderIds)) {
            return Collections.emptyMap();
        }
        return CollUtil.emptyIfNull(orderApi.listByIds(orderIds)).stream()
                .filter(order -> order.getId() != null)
                .collect(Collectors.toMap(ShopOrder::getId, order -> order, (a, b) -> a));
    }

    private Map<Long, String> loadProductSummaryMap(List<Long> orderIds) {
        if (CollUtil.isEmpty(orderIds)) {
            return Collections.emptyMap();
        }
        Map<Long, String> result = new HashMap<>();
        for (ShopOrderProduct product : CollUtil.emptyIfNull(orderApi.listProductsByOrderIds(orderIds))) {
            if (product.getOrderId() == null || StrUtil.isBlank(product.getProductName())) {
                continue;
            }
            result.putIfAbsent(product.getOrderId(), product.getProductName());
        }
        return result;
    }

    private List<Long> collectOrderIdsFromAllocDetails(List<ShopOrderAllocDetail> records) {
        List<Long> orderIds = new ArrayList<>();
        for (ShopOrderAllocDetail record : CollUtil.emptyIfNull(records)) {
            addOrderId(orderIds, record.getOrderId());
        }
        return orderIds;
    }

    private List<Long> collectOrderIdsFromSigns(List<MemberFirstOrderSign> records) {
        List<Long> orderIds = new ArrayList<>();
        for (MemberFirstOrderSign record : CollUtil.emptyIfNull(records)) {
            addOrderId(orderIds, record.getOrderId());
        }
        return orderIds;
    }

    private void addOrderId(List<Long> orderIds, Long orderId) {
        if (orderId != null && !orderIds.contains(orderId)) {
            orderIds.add(orderId);
        }
    }

    private long pageCurrent(Integer current) {
        return current == null || current < 1 ? 1L : current.longValue();
    }

    private long pageSize(Integer size) {
        return size == null || size < 1 ? 10L : size.longValue();
    }

    private String formatDateTime(Date date) {
        return date == null ? null : DateUtil.formatDateTime(date);
    }

    private Page<MemberUserExt> emptyPage() {
        Page<MemberUserExt> page = new Page<>(1, 10, 0);
        page.setRecords(Collections.emptyList());
        return page;
    }

    /**
     * 推荐人筛选仅取直推下级。全量伞下请走 {@code /member/user/team/members} 闭包 keyset，禁止一次 IN 全树。
     */
    private Set<Long> resolveReferrerFilterIds(String referrerCode) {
        String code = requireNumericCode(referrerCode, "输入推荐人编码有误，请重新输入");
        if (code == null) {
            return null;
        }
        Long referrerUserId = memberUserIdResolveSupport.resolveToInternalIdLong(code);
        if (referrerUserId == null) {
            return Collections.emptySet();
        }
        return memberReferrerMapper.selectList(new LambdaQueryWrapper<MemberReferrer>()
                        .eq(MemberReferrer::getParentUserId, referrerUserId))
                .stream()
                .map(MemberReferrer::getUserId)
                .filter(java.util.Objects::nonNull)
                .collect(Collectors.toCollection(HashSet::new));
    }

    /**
     * 用户编码、推荐人编码只接受数字。含其他字符时直接提示，避免 Spring 把字符串转 Long 失败。
     */
    private String requireNumericCode(String raw, String invalidMessage) {
        if (StrUtil.isBlank(raw)) {
            return null;
        }
        String code = raw.trim();
        if (!StrUtil.isNumeric(code) || code.length() > 19) {
            throw new CommonException(invalidMessage);
        }
        try {
            Long.parseLong(code);
        } catch (NumberFormatException ex) {
            throw new CommonException(invalidMessage);
        }
        return code;
    }

    private Set<Long> resolvePageFilterIds(MemberUserPageParam pageParam) {
        return intersectFilterIds(
                intersectFilterIds(resolveExtFilterIds(pageParam), resolveReferrerFilterIds(pageParam.getReferrerUserId())),
                resolveTeamScopeIds(pageParam));
    }

    private Set<Long> resolveTeamScopeIds(MemberUserPageParam pageParam) {
        if (pageParam == null || pageParam.getTeamAncestorUserId() == null) {
            return null;
        }
        LambdaQueryWrapper<vip.ql.member.modular.team.entity.UserTeamClosure> wrapper =
                new LambdaQueryWrapper<vip.ql.member.modular.team.entity.UserTeamClosure>()
                        .select(vip.ql.member.modular.team.entity.UserTeamClosure::getDescendantId)
                        .eq(vip.ql.member.modular.team.entity.UserTeamClosure::getAncestorId, pageParam.getTeamAncestorUserId());
        String relation = StrUtil.blankToDefault(pageParam.getTeamRelation(), "").trim().toUpperCase();
        if ("DIRECT".equals(relation)) {
            wrapper.eq(vip.ql.member.modular.team.entity.UserTeamClosure::getDepth, 1);
        } else if ("INDIRECT".equals(relation)) {
            wrapper.gt(vip.ql.member.modular.team.entity.UserTeamClosure::getDepth, 1);
        }
        Set<Long> ids = userTeamClosureMapper.selectList(wrapper).stream()
                .map(vip.ql.member.modular.team.entity.UserTeamClosure::getDescendantId)
                .filter(java.util.Objects::nonNull)
                .collect(Collectors.toCollection(HashSet::new));
        String pack = StrUtil.blankToDefault(pageParam.getAcquisitionPackage(), "").trim().toUpperCase();
        if (("Y".equals(pack) || "N".equals(pack)) && !ids.isEmpty()) {
            Set<Long> buyers = new HashSet<>(ObjectUtil.defaultIfNull(
                    orderApi.acquisitionBuyerIds(new java.util.ArrayList<>(ids)), Set.of()));
            if ("Y".equals(pack)) {
                ids.retainAll(buyers);
            } else {
                ids.removeAll(buyers);
            }
        }
        return ids;
    }

    private void fillTeamStats(List<MemberUserExt> records) {
        if (CollUtil.isEmpty(records)) {
            return;
        }
        List<Long> userIds = records.stream().map(MemberUserExt::getId).filter(java.util.Objects::nonNull).toList();
        if (userIds.isEmpty()) {
            return;
        }
        Map<Long, vip.ql.member.modular.team.entity.UserTeamStat> statMap = userTeamStatMapper.selectList(
                        new LambdaQueryWrapper<vip.ql.member.modular.team.entity.UserTeamStat>()
                                .in(vip.ql.member.modular.team.entity.UserTeamStat::getUserId, userIds))
                .stream()
                .filter(stat -> stat.getUserId() != null)
                .collect(Collectors.toMap(vip.ql.member.modular.team.entity.UserTeamStat::getUserId, stat -> stat, (a, b) -> a));
        Set<Long> buyers = Set.of();
        try {
            buyers = new HashSet<>(ObjectUtil.defaultIfNull(orderApi.acquisitionBuyerIds(userIds), Set.of()));
        } catch (RuntimeException ex) {
            log.warn("团队成员拓客套餐标记失败: {}", ex.getMessage());
        }
        for (MemberUserExt record : records) {
            vip.ql.member.modular.team.entity.UserTeamStat stat = statMap.get(record.getId());
            record.setTeamCount(stat == null || stat.getTeamCount() == null ? 0 : stat.getTeamCount());
            record.setTeamAmount(stat == null || stat.getTeamAmount() == null ? BigDecimal.ZERO : stat.getTeamAmount());
            record.setAcquisitionPackage(buyers.contains(record.getId()) ? "Y" : "N");
        }
    }

    private Set<Long> intersectFilterIds(Set<Long> first, Set<Long> second) {
        if (first == null) {
            return second;
        }
        if (second == null) {
            return first;
        }
        Set<Long> merged = new HashSet<>(first);
        merged.retainAll(second);
        return merged;
    }

    private Set<Long> resolveExtFilterIds(MemberUserPageParam pageParam) {
        if (ObjectUtil.isAllEmpty(pageParam.getSpecialIdentity(),
                pageParam.getIdentityTag(), pageParam.getBeneficiaryCode())) {
            return null;
        }
        LambdaQueryWrapper<MemberUserExt> wrapper = new LambdaQueryWrapper<>();
        if (ObjectUtil.isNotEmpty(pageParam.getBeneficiaryCode())) {
            // 按角色编码精确筛：specialIdentity 主身份，或 role_codes_json 含该角色。
            // 禁止仅用 identityTag：仓储中心与水厂等同映射 WAREHOUSE_CENTER，会串数据。
            // 盟主兼容历史 providerA 与现行 custom_stationmaster。
            java.util.Set<String> codes = BeneficiaryMemberRoleMapper.expandFilterCodes(pageParam.getBeneficiaryCode());
            wrapper.and(w -> {
                boolean first = true;
                for (String code : codes) {
                    String jsonNeedle = "\"beneficiaryCode\":\"" + code + "\"";
                    if (first) {
                        w.eq(MemberUserExt::getSpecialIdentity, code)
                                .or(q -> q.eq(MemberUserExt::getRoleCodesPresent, 1)
                                        .like(MemberUserExt::getRoleCodesJson, jsonNeedle));
                        first = false;
                    } else {
                        w.or().eq(MemberUserExt::getSpecialIdentity, code)
                                .or(q -> q.eq(MemberUserExt::getRoleCodesPresent, 1)
                                        .like(MemberUserExt::getRoleCodesJson, jsonNeedle));
                    }
                }
            });
            Set<Long> ids = this.list(wrapper.select(MemberUserExt::getId)).stream().map(MemberUserExt::getId)
                    .collect(Collectors.toCollection(HashSet::new));
            // 配送站 Tab：业务真源 delivery_station，站长即配送站角色（即使尚未写入 role_codes_json）
            if (codes.contains("deliveryStation")) {
                deliveryStationMapper.selectList(new LambdaQueryWrapper<DeliveryStation>()
                                .select(DeliveryStation::getUserId)
                                .isNotNull(DeliveryStation::getUserId))
                        .stream()
                        .map(DeliveryStation::getUserId)
                        .filter(java.util.Objects::nonNull)
                        .forEach(ids::add);
            }
            return ids;
        } else if (ObjectUtil.isNotEmpty(pageParam.getSpecialIdentity())) {
            wrapper.eq(MemberUserExt::getSpecialIdentity, pageParam.getSpecialIdentity());
        }
        if (ObjectUtil.isNotEmpty(pageParam.getIdentityTag())) {
            wrapper.eq(MemberUserExt::getIdentityTag, pageParam.getIdentityTag());
        }
        return this.list(wrapper.select(MemberUserExt::getId)).stream().map(MemberUserExt::getId)
                .collect(Collectors.toCollection(HashSet::new));
    }

    /** 按用户汇总角色账户可用余额（finance_role_account.balance） */
    private Map<Long, BigDecimal> sumRoleBalanceByUser(List<Long> userIds) {
        if (ObjectUtil.isEmpty(userIds)) {
            return Collections.emptyMap();
        }
        return financeMemberSupportApi.listAccountsByUserIds(userIds)
                .stream()
                .collect(Collectors.groupingBy(FinanceRoleAccount::getUserId,
                        Collectors.reducing(BigDecimal.ZERO,
                                a -> ObjectUtil.defaultIfNull(a.getBalance(), BigDecimal.ZERO),
                                BigDecimal::add)));
    }

    private MemberUserExt buildRecord(MemberClientUser cu, Map<Long, MemberUserExt> extMap,
                                      Map<Long, MemberReferrer> agentMap,
                                      Map<Long, MemberClientUser> referrerMap, Map<Long, String> sourceMap,
                                      Map<Long, OrderStat> orderStatMap,
                                      Map<Long, CommissionStat> commissionStatMap,
                                      Map<Long, String> serviceProviderNameMap,
                                      Map<String, String> beneficiaryNameMap) {
        MemberUserExt ext = extMap.getOrDefault(cu.getId(), new MemberUserExt());
        ext.setId(cu.getId());
        ext.setCid(cu.getCid());
        ext.setAccount(cu.getAccount());
        ext.setName(StrUtil.blankToDefault(cu.getNickname(), cu.getName()));
        ext.setRealName(cu.getName());
        ext.setPhone(resolvePlainPhone(cu));
        ext.setAvatar(cu.getAvatar());
        ext.setUserStatus(ObjectUtil.defaultIfNull(cu.getUserStatus(), "ENABLE"));
        ext.setUserCreateTime(cu.getCreateTime());
        ext.setLastLoginTime(cu.getLatestLoginTime());
        if (ext.getBalance() == null) {
            ext.setBalance(BigDecimal.ZERO);
        }
        if (ext.getPoints() == null) {
            ext.setPoints(0);
        }
        if (ext.getRefundCredit() == null) {
            ext.setRefundCredit(BigDecimal.ZERO);
        }
        if (ext.getRechargeCredit() == null) {
            ext.setRechargeCredit(BigDecimal.ZERO);
        }
        if (ext.getRechargeCreditFrozen() == null) {
            ext.setRechargeCreditFrozen(BigDecimal.ZERO);
        }
        ext.setIdentityTagName(MemberIdentityTagEnum.getLabel(ext.getIdentityTag()));
        String beneficiaryCode = StrUtil.blankToDefault(ext.getSpecialIdentity(),
                BeneficiaryMemberRoleMapper.inferBeneficiaryFromIdentity(ext.getIdentityTag()));
        ext.setBeneficiaryCode(beneficiaryCode);
        if (StrUtil.isNotBlank(beneficiaryCode)) {
            ext.setBeneficiaryName(beneficiaryNameMap.get(beneficiaryCode));
        }
        ext.setRoleCodesJson(enrichRoleCodesJson(ext.getRoleCodesJson(), beneficiaryCode, beneficiaryNameMap));

        String source = sourceMap.get(cu.getId());
        ext.setRegisterSource(source);
        ext.setRegisterSourceName(MemberRegisterSourceEnum.getLabel(source));

        if (ext.getBoundServiceProviderId() != null) {
            ext.setServiceProviderName(serviceProviderNameMap.get(ext.getBoundServiceProviderId()));
        }

        OrderStat orderStat = orderStatMap.getOrDefault(cu.getId(), OrderStat.empty());
        ext.setOrderCount(orderStat.count);
        ext.setOrderAmount(orderStat.amount);

        CommissionStat commissionStat = commissionStatMap.getOrDefault(cu.getId(), CommissionStat.empty());
        ext.setCommissionAmount(commissionStat.settled);

        MemberReferrer agent = agentMap.get(cu.getId());
        if (agent != null && agent.getParentUserId() != null) {
            ext.setReferrerUserId(agent.getParentUserId());
            MemberClientUser referrer = referrerMap.get(agent.getParentUserId());
            if (referrer != null) {
                ext.setReferrerName(StrUtil.blankToDefault(referrer.getNickname(), referrer.getName()));
                ext.setReferrerCid(referrer.getCid());
            }
        }
        return ext;
    }

    /** 返回明文手机号；密文不透出；空时尝试账号 */
    private String resolvePlainPhone(MemberClientUser cu) {
        if (cu == null) {
            return null;
        }
        String phone = StrUtil.trim(cu.getPhone());
        if (StrUtil.isNotBlank(phone) && !isPlainMobile(phone)) {
            phone = StrUtil.trim(CommonCryptogramUtil.doSm4CbcDecrypt(phone));
        }
        if (isPlainMobile(phone)) {
            return phone;
        }
        String account = StrUtil.trim(cu.getAccount());
        if (isPlainMobile(account)) {
            return account;
        }
        // 仍像密文则不返回，避免列表展示加密串
        if (StrUtil.isNotBlank(phone) && phone.matches("(?i)^[0-9a-f]{32,}$")) {
            return null;
        }
        return StrUtil.blankToDefault(phone, null);
    }

    private boolean isPlainMobile(String value) {
        return StrUtil.isNotBlank(value) && value.matches("^1\\d{10}$");
    }

    private Set<String> collectBeneficiaryCodes(Iterable<MemberUserExt> exts) {
        Set<String> codes = new HashSet<>();
        if (exts == null) {
            return codes;
        }
        for (MemberUserExt ext : exts) {
            if (ext == null) {
                continue;
            }
            if (StrUtil.isNotBlank(ext.getSpecialIdentity())) {
                codes.add(ext.getSpecialIdentity());
            }
            String inferred = BeneficiaryMemberRoleMapper.inferBeneficiaryFromIdentity(ext.getIdentityTag());
            if (StrUtil.isNotBlank(inferred)) {
                codes.add(inferred);
            }
            collectCodesFromRoleJson(ext.getRoleCodesJson(), codes);
        }
        return codes;
    }

    private void collectCodesFromRoleJson(String roleCodesJson, Set<String> codes) {
        if (StrUtil.isBlank(roleCodesJson) || codes == null) {
            return;
        }
        try {
            if (JSONUtil.isTypeJSONArray(roleCodesJson)) {
                JSONArray arr = JSONUtil.parseArray(roleCodesJson);
                for (Object item : arr) {
                    if (item instanceof CharSequence) {
                        codes.add(String.valueOf(item));
                        continue;
                    }
                    JSONObject obj = JSONUtil.parseObj(item);
                    String code = StrUtil.blankToDefault(obj.getStr("beneficiaryCode"),
                            StrUtil.blankToDefault(obj.getStr("roleCode"), obj.getStr("code")));
                    if (StrUtil.isNotBlank(code)) {
                        codes.add(code);
                    }
                }
            }
        } catch (Exception ignored) {
            // ignore malformed json
        }
    }

    /** 含停用角色，避免自定义角色只返回编码 */
    private Map<String, String> loadBeneficiaryNameMap(Set<String> codes) {
        if (CollUtil.isEmpty(codes)) {
            return Collections.emptyMap();
        }
        return bizAllocationBeneficiaryMapper.selectList(new LambdaQueryWrapper<BizAllocationBeneficiary>()
                        .in(BizAllocationBeneficiary::getBeneficiaryCode, codes))
                .stream()
                .filter(b -> StrUtil.isNotBlank(b.getBeneficiaryCode()))
                .collect(Collectors.toMap(BizAllocationBeneficiary::getBeneficiaryCode,
                        BizAllocationBeneficiary::getBeneficiaryName, (a, b) -> a));
    }

    /** 补齐 roleCodesJson 内中文名，并确保主角色在列表中 */
    private String enrichRoleCodesJson(String roleCodesJson, String primaryCode, Map<String, String> nameMap) {
        // 列表页不查开通时间/区域，传空 Map，避免 7 参重载对 null 直接 .get NPE
        return enrichRoleCodesJson(roleCodesJson, primaryCode, nameMap,
                Collections.emptyMap(), Collections.emptyMap(), Collections.emptyMap(), Collections.emptyMap());
    }

    /** detail 专用：在补齐中文名基础上，附带角色开通时间与管辖区域（biz_role） */
    private String enrichRoleCodesJson(String roleCodesJson, String primaryCode, Map<String, String> nameMap,
                                       Map<String, String> openTimeByRoleId, Map<String, String> openTimeByCode,
                                       Map<String, String> regionByRoleId, Map<String, String> regionByCode) {
        Map<String, String> names = ObjectUtil.defaultIfNull(nameMap, Collections.emptyMap());
        Map<String, String> openByRoleId = ObjectUtil.defaultIfNull(openTimeByRoleId, Collections.emptyMap());
        Map<String, String> openByCode = ObjectUtil.defaultIfNull(openTimeByCode, Collections.emptyMap());
        Map<String, String> regionById = ObjectUtil.defaultIfNull(regionByRoleId, Collections.emptyMap());
        Map<String, String> regionByBeneficiary = ObjectUtil.defaultIfNull(regionByCode, Collections.emptyMap());
        JSONArray arr = new JSONArray();
        Set<String> seen = new HashSet<>();
        if (StrUtil.isNotBlank(roleCodesJson) && JSONUtil.isTypeJSONArray(roleCodesJson)) {
            try {
                for (Object item : JSONUtil.parseArray(roleCodesJson)) {
                    String code;
                    String name = null;
                    String roleId = null;
                    if (item instanceof CharSequence) {
                        code = String.valueOf(item);
                    } else {
                        JSONObject obj = JSONUtil.parseObj(item);
                        code = StrUtil.blankToDefault(obj.getStr("beneficiaryCode"),
                                StrUtil.blankToDefault(obj.getStr("roleCode"), obj.getStr("code")));
                        name = StrUtil.blankToDefault(obj.getStr("roleName"), obj.getStr("beneficiaryName"));
                        roleId = obj.getStr("roleId");
                    }
                    if (StrUtil.isBlank(code) || !seen.add(code)) {
                        continue;
                    }
                    JSONObject row = new JSONObject();
                    row.set("beneficiaryCode", code);
                    String resolvedName = StrUtil.blankToDefault(name, names.get(code));
                    if (StrUtil.isBlank(resolvedName) || resolvedName.equals(code)
                            || resolvedName.matches("^[A-Za-z][A-Za-z0-9_]*$")) {
                        resolvedName = names.get(code);
                    }
                    row.set("roleName", resolvedName);
                    String openTime = StrUtil.blankToDefault(openByRoleId.get(roleId), openByCode.get(code));
                    if (StrUtil.isNotBlank(openTime)) {
                        row.set("createTime", openTime);
                    }
                    String region = StrUtil.blankToDefault(regionById.get(roleId), regionByBeneficiary.get(code));
                    if (StrUtil.isNotBlank(region)) {
                        row.set("regionText", region);
                    }
                    arr.add(row);
                }
            } catch (Exception ignored) {
                arr = new JSONArray();
                seen.clear();
            }
        }
        if (StrUtil.isNotBlank(primaryCode) && seen.add(primaryCode)) {
            JSONObject row = new JSONObject();
            row.set("beneficiaryCode", primaryCode);
            row.set("roleName", names.get(primaryCode));
            String openTime = openByCode.get(primaryCode);
            if (StrUtil.isNotBlank(openTime)) {
                row.set("createTime", openTime);
            }
            String region = regionByBeneficiary.get(primaryCode);
            if (StrUtil.isNotBlank(region)) {
                row.set("regionText", region);
            }
            arr.add(row);
        } else if (StrUtil.isNotBlank(primaryCode)) {
            for (int i = 0; i < arr.size(); i++) {
                JSONObject row = arr.getJSONObject(i);
                if (primaryCode.equals(row.getStr("beneficiaryCode")) && StrUtil.isBlank(row.getStr("roleName"))) {
                    row.set("roleName", names.get(primaryCode));
                }
            }
        }
        return arr.isEmpty() ? roleCodesJson : arr.toString();
    }

    private static List<String> toStrIds(List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return Collections.emptyList();
        }
        return ids.stream().filter(java.util.Objects::nonNull).map(String::valueOf).toList();
    }

    private Map<Long, String> loadSourceMap(List<Long> userIds) {
        if (CollUtil.isEmpty(userIds)) {
            return Collections.emptyMap();
        }
        return memberClientUserExtMapper.selectList(new LambdaQueryWrapper<MemberClientUserExt>()
                        .in(MemberClientUserExt::getUserId, userIds))
                .stream()
                .filter(item -> item.getUserId() != null)
                .collect(Collectors.toMap(MemberClientUserExt::getUserId, MemberClientUserExt::getSourceFromType,
                        (a, b) -> a));
    }

    private Map<Long, String> loadServiceProviderNameMap(Set<Long> providerIds) {
        if (CollUtil.isEmpty(providerIds)) {
            return Collections.emptyMap();
        }
        return memberClientUserMapper.selectBatchIds(providerIds).stream()
                .collect(Collectors.toMap(MemberClientUser::getId,
                        u -> StrUtil.blankToDefault(u.getNickname(), u.getName()), (a, b) -> a));
    }

    private Map<Long, OrderStat> loadOrderStatMap(List<Long> userIds) {
        if (CollUtil.isEmpty(userIds)) {
            return Collections.emptyMap();
        }
        List<Map<String, Object>> rows = orderApi.listOrderStatsByUserIds(userIds);
        Map<Long, OrderStat> result = new HashMap<>();
        for (Map<String, Object> row : rows) {
            String rawUserId = row.get("userId") == null ? null : String.valueOf(row.get("userId"));
            Long userId = rawUserId == null || rawUserId.isBlank() ? null : Long.valueOf(rawUserId);
            if (userId == null) {
                continue;
            }
            OrderStat stat = new OrderStat();
            stat.count = row.get("orderCount") == null ? 0L : Long.parseLong(String.valueOf(row.get("orderCount")));
            stat.amount = row.get("orderAmount") == null ? BigDecimal.ZERO : new BigDecimal(String.valueOf(row.get("orderAmount")));
            result.put(userId, stat);
        }
        return result;
    }

    private Map<Long, CommissionStat> loadCommissionStatMap(List<Long> userIds) {
        if (CollUtil.isEmpty(userIds)) {
            return Collections.emptyMap();
        }
        List<Map<String, Object>> rows = orderApi.listCommissionStatsByUserIds(userIds);
        Map<Long, CommissionStat> result = new HashMap<>();
        for (Map<String, Object> row : rows) {
            String rawUserId = row.get("userId") == null ? null : String.valueOf(row.get("userId"));
            Long userId = rawUserId == null || rawUserId.isBlank() ? null : Long.valueOf(rawUserId);
            if (userId == null) {
                continue;
            }
            CommissionStat stat = new CommissionStat();
            Object settled = row.get("settledAmount");
            Object pending = row.get("pendingAmount");
            stat.settled = settled == null ? BigDecimal.ZERO : new BigDecimal(String.valueOf(settled));
            stat.pending = pending == null ? BigDecimal.ZERO : new BigDecimal(String.valueOf(pending));
            result.put(userId, stat);
        }
        // 合并招商身份分佣（biz_earning_record，仅 biz_order），口径与佣金明细列表保持一致
        List<BizEarningRecord> bizRecords = bizEarningRecordMapper.selectList(new LambdaQueryWrapper<BizEarningRecord>()
                .in(BizEarningRecord::getUserId, userIds)
                .eq(BizEarningRecord::getEarnType, EARN_TYPE_BIZ_ORDER)
                .in(BizEarningRecord::getStatus, List.of("pending", "settled")));
        for (BizEarningRecord record : bizRecords) {
            if (record.getUserId() == null || record.getEarnAmount() == null) {
                continue;
            }
            CommissionStat stat = result.computeIfAbsent(record.getUserId(), k -> {
                CommissionStat s = new CommissionStat();
                s.settled = BigDecimal.ZERO;
                s.pending = BigDecimal.ZERO;
                return s;
            });
            if ("settled".equals(record.getStatus())) {
                stat.settled = stat.settled.add(record.getEarnAmount());
            } else {
                stat.pending = stat.pending.add(record.getEarnAmount());
            }
        }
        return result;
    }

    @Override
    public List<MemberUserLotteryStatResult> lotteryStats(List<Long> userIds) {
        if (CollUtil.isEmpty(userIds)) {
            return Collections.emptyList();
        }
        List<Long> ids = userIds.stream().filter(java.util.Objects::nonNull).distinct().limit(50).toList();
        if (ids.isEmpty()) {
            return Collections.emptyList();
        }
        Map<Long, LotteryStat> statMap = loadLotteryStatMap(ids);
        List<MemberUserLotteryStatResult> result = new ArrayList<>(ids.size());
        for (Long userId : ids) {
            LotteryStat stat = statMap.getOrDefault(userId, LotteryStat.empty());
            MemberUserLotteryStatResult row = new MemberUserLotteryStatResult();
            row.setUserId(userId);
            row.setLotteryAmount(stat.amount);
            row.setLotteryCount(stat.count);
            result.add(row);
        }
        return result;
    }

    @Override
    public List<MemberUserAssetStatResult> assetStats(List<Long> userIds) {
        if (CollUtil.isEmpty(userIds)) {
            return Collections.emptyList();
        }
        List<Long> ids = userIds.stream().filter(java.util.Objects::nonNull).distinct().limit(50).toList();
        if (ids.isEmpty()) {
            return Collections.emptyList();
        }
        Map<Long, MemberAdvertiseAssetQuery.MemberAdvertiseAsset> assets = memberAdvertiseAssetQuery.load(ids);
        List<MemberUserAssetStatResult> result = new ArrayList<>(ids.size());
        for (Long userId : ids) {
            MemberAdvertiseAssetQuery.MemberAdvertiseAsset asset =
                    assets.getOrDefault(userId, new MemberAdvertiseAssetQuery.MemberAdvertiseAsset());
            MemberUserAssetStatResult row = new MemberUserAssetStatResult();
            row.setUserId(userId);
            row.setYuanbao(asset.yuanbao());
            row.setCashIncome(asset.cashIncome());
            result.add(row);
        }
        return result;
    }

    private Map<Long, LotteryStat> loadLotteryStatMap(List<Long> userIds) {
        if (CollUtil.isEmpty(userIds)) {
            return Collections.emptyMap();
        }
        Map<Long, LotteryStat> result = new HashMap<>();
        for (SignInUserLotteryStatResult row : CollUtil.emptyIfNull(signInApi.lotteryStatsByUserIds(userIds))) {
            Long rowUserId = row == null ? null : row.getUserId();
            if (rowUserId == null) {
                continue;
            }
            LotteryStat stat = result.computeIfAbsent(rowUserId, key -> new LotteryStat());
            stat.amount = ObjectUtil.defaultIfNull(row.getGrantedAmount(), BigDecimal.ZERO);
            stat.count = ObjectUtil.defaultIfNull(row.getSignedCount(), 0);
        }
        return result;
    }

    private Map<String, String> loadLevelNameMap() {
        return memberLevelMapper.selectList(null).stream()
                .filter(level -> StrUtil.isNotBlank(level.getLevelCode()))
                .collect(Collectors.toMap(MemberLevel::getLevelCode, MemberLevel::getLevelName, (a, b) -> a));
    }

    /** 角色列：解析 roleCodesJson，取 roleName 以“ | ”拼接，与列表页展示口径一致 */
    private String resolveRoleNames(String roleCodesJson) {
        if (StrUtil.isBlank(roleCodesJson)) {
            return null;
        }
        List<String> names = new ArrayList<>();
        for (Object item : JSONUtil.parseArray(roleCodesJson)) {
            if (item instanceof JSONObject) {
                String name = ((JSONObject) item).getStr("roleName");
                if (StrUtil.isNotBlank(name)) {
                    names.add(name);
                }
            }
        }
        return names.isEmpty() ? null : String.join(" | ", names);
    }

    private static class OrderStat {
        private long count;
        private BigDecimal amount = BigDecimal.ZERO;

        static OrderStat empty() {
            return new OrderStat();
        }
    }

    private static class CommissionStat {
        private BigDecimal pending = BigDecimal.ZERO;
        private BigDecimal settled = BigDecimal.ZERO;

        BigDecimal total() {
            // 佣金口径 = 已入账；待入账请用 pending 字段
            return settled;
        }

        static CommissionStat empty() {
            return new CommissionStat();
        }
    }

    private static class LotteryStat {
        private BigDecimal amount = BigDecimal.ZERO;
        private int count;

        static LotteryStat empty() {
            return new LotteryStat();
        }
    }
}
