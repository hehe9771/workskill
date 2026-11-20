/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.member.modular.subsidy.service.impl;

import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import vip.ql.common.page.CommonPageRequest;
import vip.ql.member.modular.log.support.MemberLogArchiveSupport;
import vip.ql.member.modular.log.support.MemberMonthLogStore;
import vip.ql.member.modular.log.td.TdengineAssetMirror;
import vip.ql.member.modular.subsidy.entity.MemberSubsidyLog;
import vip.ql.member.modular.subsidy.mapper.MemberSubsidyLogMapper;
import vip.ql.member.modular.subsidy.param.MemberSubsidyLogPageParam;
import vip.ql.member.modular.subsidy.service.MemberSubsidyLogService;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * 会员补贴券流水Service实现
 *
 * @author lyq
 */
@Service
public class MemberSubsidyLogServiceImpl extends ServiceImpl<MemberSubsidyLogMapper, MemberSubsidyLog>
        implements MemberSubsidyLogService {

    @Resource
    private MemberMonthLogStore memberMonthLogStore;

    @Resource
    private TdengineAssetMirror tdengineAssetMirror;

    @Resource
    private MemberLogArchiveSupport memberLogArchiveSupport;

    @Override
    public void appendLog(Long userId, String tenantId, Integer cid, String scene, BigDecimal amount,
                          BigDecimal afterBalance, String description, String remark, Long orderId,
                          String orderNo, Long productId, Long refundId, Long signPackageId) {
        appendLog(userId, tenantId, cid, scene, amount, afterBalance, description, remark,
                orderId, orderNo, productId, refundId, signPackageId, null);
    }

    @Override
    public void appendLog(Long userId, String tenantId, Integer cid, String scene, BigDecimal amount,
                          BigDecimal afterBalance, String description, String remark, Long orderId,
                          String orderNo, Long productId, Long refundId, Long signPackageId, String payMethod) {
        MemberSubsidyLog log = buildLog(userId, tenantId, cid, scene, amount, afterBalance, description,
                remark, orderId, orderNo, productId, refundId, signPackageId);
        log.setPayMethod(payMethod);
        memberMonthLogStore.insertSubsidy(log);
        tdengineAssetMirror.mirrorSubsidy(log);
    }

    @Override
    public void appendLogWithBiz(Long userId, String tenantId, Integer cid, String scene, BigDecimal amount,
                                 BigDecimal afterBalance, String description, String remark, Long orderId,
                                 String orderNo, Long productId, Long refundId, Long signPackageId, String bizId) {
        MemberSubsidyLog log = buildLog(userId, tenantId, cid, scene, amount, afterBalance, description,
                remark, orderId, orderNo, productId, refundId, signPackageId);
        log.setBizId(bizId);
        memberMonthLogStore.insertSubsidy(log);
        tdengineAssetMirror.mirrorSubsidy(log);
    }

    MemberSubsidyLog buildLog(Long userId, String tenantId, Integer cid, String scene, BigDecimal amount,
                              BigDecimal afterBalance, String description, String remark, Long orderId,
                              String orderNo, Long productId, Long refundId, Long signPackageId) {
        MemberSubsidyLog log = new MemberSubsidyLog();
        log.setUserId(userId);
        log.setTenantId(tenantId);
        log.setCid(cid == null ? 0 : cid);
        log.setScene(scene);
        log.setAmount(amount);
        log.setAfterSubsidyBalance(afterBalance);
        log.setDescription(description);
        log.setRemark(remark);
        log.setOrderId(orderId);
        log.setOrderNo(orderNo);
        log.setProductId(productId);
        log.setRefundId(refundId);
        log.setSignPackageId(signPackageId);
        return log;
    }

    @Override
    public boolean existsBiz(Long userId, String scene, String bizId) {
        if (userId == null || StrUtil.hasBlank(scene, bizId)) {
            return false;
        }
        return memberMonthLogStore.exists("member_subsidy_log", new java.util.Date(),
                "user_id = ? AND scene = ? AND biz_id = ? AND delete_flag = 'NOT_DELETE'",
                userId, scene, bizId);
    }

    /** 同一退款单已有补贴流水则视为已入账。 */
    @Override
    public boolean existsRefund(Long refundId) {
        if (refundId == null) {
            return false;
        }
        return memberMonthLogStore.exists("member_subsidy_log", new java.util.Date(),
                "refund_id = ? AND delete_flag = 'NOT_DELETE'", refundId);
    }

    @Override
    public boolean existsSceneForOrder(Long orderId, String scene) {
        if (orderId == null || StrUtil.isBlank(scene)) {
            return false;
        }
        return memberMonthLogStore.exists("member_subsidy_log", new java.util.Date(),
                "order_id = ? AND scene = ? AND delete_flag = 'NOT_DELETE'", orderId, scene);
    }

    @Override
    public int voidSceneForOrder(Long orderId, String scene) {
        if (orderId == null || StrUtil.isBlank(scene)) {
            return 0;
        }
        return memberMonthLogStore.markDeleted("member_subsidy_log", new java.util.Date(),
                "order_id = ? AND scene = ?", orderId, scene);
    }

    @Override
    public BigDecimal sumSceneAmount(Long orderId, String scene) {
        if (orderId == null || StrUtil.isBlank(scene)) {
            return BigDecimal.ZERO;
        }
        QueryWrapper<MemberSubsidyLog> wrapper = new QueryWrapper<>();
        wrapper.select("IFNULL(SUM(amount),0) AS totalAmount");
        wrapper.lambda()
                .eq(MemberSubsidyLog::getOrderId, orderId)
                .eq(MemberSubsidyLog::getScene, scene)
                .eq(MemberSubsidyLog::getDeleteFlag, "NOT_DELETE");
        Map<String, Object> amountMap = this.getMap(wrapper);
        if (amountMap == null || amountMap.get("totalAmount") == null) {
            return BigDecimal.ZERO;
        }
        Object value = amountMap.get("totalAmount");
        if (value instanceof BigDecimal) {
            return (BigDecimal) value;
        }
        return new BigDecimal(value.toString());
    }

    @Override
    public Page<MemberSubsidyLog> page(MemberSubsidyLogPageParam pageParam) {
        return queryStoredPage(pageParam.getUserId(), pageParam, false);
    }

    @Override
    public Page<MemberSubsidyLog> clientPage(Long userId, MemberSubsidyLogPageParam pageParam) {
        return queryStoredPage(userId, pageParam, true);
    }

    @Override
    public BigDecimal sumIncomeAmount(Long userId) {
        return sumAmountBySign(userId, true);
    }

    @Override
    public BigDecimal sumExpenseAmount(Long userId) {
        return sumAmountBySign(userId, false).abs();
    }

    @Override
    public long countForRecharge(List<Long> userIds, String orderNo) {
        if (userIds != null && userIds.isEmpty()) {
            return 0;
        }
        long total = 0;
        for (String table : rechargeTables()) {
            try {
                total += getBaseMapper().countForRecharge(table, userIds, blankOrderNo(orderNo));
            } catch (RuntimeException ex) {
                if (isMissingTable(ex)) {
                    continue;
                }
                throw ex;
            }
        }
        return total;
    }

    @Override
    public List<MemberSubsidyLog> listLatestForRecharge(List<Long> userIds, String orderNo, int limit) {
        if (limit <= 0 || (userIds != null && userIds.isEmpty())) {
            return List.of();
        }
        String orderKey = blankOrderNo(orderNo);
        List<MemberSubsidyLog> rows = new ArrayList<>();
        for (String table : rechargeTables()) {
            if (rows.size() >= limit) {
                break;
            }
            try {
                List<MemberSubsidyLog> part = getBaseMapper().selectLatestForRecharge(
                        table, userIds, orderKey, limit - rows.size());
                if (part != null) {
                    rows.addAll(part.stream().filter(Objects::nonNull).toList());
                }
            } catch (RuntimeException ex) {
                if (isMissingTable(ex)) {
                    continue;
                }
                throw ex;
            }
        }
        return rows;
    }

    private List<String> rechargeTables() {
        List<String> tables = memberLogArchiveSupport.writeTables("member_subsidy_log", null, null);
        for (String table : tables) {
            memberLogArchiveSupport.validateTable(table);
        }
        return tables;
    }

    private static String blankOrderNo(String orderNo) {
        if (orderNo == null || orderNo.isBlank()) {
            return null;
        }
        return orderNo.trim();
    }

    private static boolean isMissingTable(Throwable error) {
        Throwable current = error;
        while (current != null) {
            String message = current.getMessage();
            if (message != null && (message.contains("doesn't exist") || message.contains("不存在"))) {
                return true;
            }
            current = current.getCause();
        }
        return false;
    }

    /**
     * 新流水写在月表。总表和 TDengine 都可能是空的，明细和累计必须扫实际存在的月表。
     */
    private Page<MemberSubsidyLog> queryStoredPage(Long userId, MemberSubsidyLogPageParam pageParam, boolean client) {
        Date startTime = parseTime(pageParam.getStartTime());
        Date endTime = parseTime(pageParam.getEndTime());
        List<String> tables = memberLogArchiveSupport.writeTables("member_subsidy_log", startTime, endTime);
        Page<MemberSubsidyLog> requestPage = CommonPageRequest.defaultPage();
        String scene = pageParam.getScene();
        String flowType = flowType(pageParam.getFlowType());
        long total = 0;
        List<Long> tableCounts = new ArrayList<>(tables.size());
        for (String table : tables) {
            memberLogArchiveSupport.validateTable(table);
            long count = getBaseMapper().countFromTable(table, userId, scene, flowType, client, startTime, endTime);
            tableCounts.add(count);
            total += count;
        }
        long offset = (requestPage.getCurrent() - 1) * requestPage.getSize();
        long remaining = requestPage.getSize();
        List<MemberSubsidyLog> records = new ArrayList<>();
        for (int index = 0; index < tables.size() && remaining > 0; index++) {
            long count = tableCounts.get(index);
            if (offset >= count) {
                offset -= count;
                continue;
            }
            List<MemberSubsidyLog> rows = getBaseMapper().selectPageFromTable(
                    tables.get(index), userId, scene, flowType, client, startTime, endTime, offset, remaining);
            records.addAll(rows);
            remaining -= rows.size();
            offset = 0;
        }
        Page<MemberSubsidyLog> page = new Page<>(requestPage.getCurrent(), requestPage.getSize(), total);
        for (MemberSubsidyLog row : records) {
            if (row != null) {
                row.setBeforeSubsidyBalance(vip.ql.member.modular.log.support.AssetFlowSnapshot.before(
                        row.getAfterSubsidyBalance(), row.getAmount()));
            }
        }
        page.setRecords(records);
        return page;
    }

    private BigDecimal sumAmountBySign(Long userId, boolean income) {
        if (userId == null) {
            return BigDecimal.ZERO;
        }
        String flowType = income ? "income" : "expense";
        BigDecimal total = BigDecimal.ZERO;
        for (String table : memberLogArchiveSupport.writeTables("member_subsidy_log", null, null)) {
            memberLogArchiveSupport.validateTable(table);
            BigDecimal part = getBaseMapper().sumAmountFromTable(table, userId, flowType);
            if (part != null) {
                total = total.add(part);
            }
        }
        return income ? total : total.abs();
    }

    private static String flowType(String raw) {
        if ("income".equalsIgnoreCase(raw)) {
            return "income";
        }
        if ("expense".equalsIgnoreCase(raw)) {
            return "expense";
        }
        return null;
    }

    private static Date parseTime(String raw) {
        return StrUtil.isBlank(raw) ? null : DateUtil.parse(raw);
    }
}
