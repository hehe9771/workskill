/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.member.modular.refundfund.service.impl;

import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import vip.ql.member.modular.log.support.MemberLogArchiveSupport;
import vip.ql.member.modular.log.support.MemberMonthLogStore;
import vip.ql.member.modular.log.td.TdengineAssetMirror;
import vip.ql.common.page.CommonPageRequest;
import vip.ql.member.modular.refundfund.entity.MemberRefundFundLog;
import vip.ql.member.modular.refundfund.mapper.MemberRefundFundLogMapper;
import vip.ql.member.modular.refundfund.param.MemberRefundFundLogPageParam;
import vip.ql.member.modular.refundfund.service.MemberRefundFundLogService;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Objects;

/**
 * 会员退款金流水Service实现
 *
 * @author lyq
 */
@Service
public class MemberRefundFundLogServiceImpl extends ServiceImpl<MemberRefundFundLogMapper, MemberRefundFundLog>
        implements MemberRefundFundLogService {

    @Resource
    private MemberMonthLogStore memberMonthLogStore;

    @Resource
    private TdengineAssetMirror tdengineAssetMirror;

    @Resource
    private MemberLogArchiveSupport memberLogArchiveSupport;

    @Override
    public void appendLog(Long userId, String tenantId, Integer cid, String scene, BigDecimal amount,
                          BigDecimal afterRefundCredit, String description, String remark, Long orderId,
                          String orderNo, String bizId) {
        appendLog(userId, tenantId, cid, scene, amount, afterRefundCredit, description, remark,
                orderId, orderNo, bizId, null);
    }

    @Override
    public void appendLog(Long userId, String tenantId, Integer cid, String scene, BigDecimal amount,
                          BigDecimal afterRefundCredit, String description, String remark, Long orderId,
                          String orderNo, String bizId, String payMethod) {
        MemberRefundFundLog log = buildLog(userId, tenantId, cid, scene, amount, afterRefundCredit,
                description, remark, orderId, orderNo, bizId, payMethod);
        memberMonthLogStore.insertRefundFund(log);
        tdengineAssetMirror.mirrorRefundFund(log);
    }

    /** scene+bizId 已存在则退款金不再加减。 */
    @Override
    public boolean exists(String scene, String bizId) {
        if (StrUtil.hasBlank(scene, bizId)) {
            return false;
        }
        return memberMonthLogStore.exists("member_refund_fund_log", new java.util.Date(),
                "scene = ? AND biz_id = ? AND delete_flag = 'NOT_DELETE'", scene, bizId);
    }

    @Override
    public Page<MemberRefundFundLog> clientPage(Long userId, MemberRefundFundLogPageParam pageParam) {
        return queryStoredPage(userId, pageParam);
    }

    @Override
    public Page<MemberRefundFundLog> page(MemberRefundFundLogPageParam pageParam) {
        return queryStoredPage(pageParam.getUserId(), pageParam);
    }

    /** 新流水写在月表，总表为空时仍要能翻到当月明细。 */
    private Page<MemberRefundFundLog> queryStoredPage(Long userId, MemberRefundFundLogPageParam pageParam) {
        Date startTime = StrUtil.isBlank(pageParam.getStartTime()) ? null : DateUtil.parse(pageParam.getStartTime());
        Date endTime = StrUtil.isBlank(pageParam.getEndTime()) ? null : DateUtil.parse(pageParam.getEndTime());
        List<String> tables = memberLogArchiveSupport.writeTables("member_refund_fund_log", startTime, endTime);
        Page<MemberRefundFundLog> requestPage = CommonPageRequest.defaultPage();
        String scene = pageParam.getScene();
        String flowType = flowType(pageParam.getFlowType());
        long total = 0;
        List<Long> tableCounts = new ArrayList<>(tables.size());
        for (String table : tables) {
            memberLogArchiveSupport.validateTable(table);
            long count = getBaseMapper().countFromTable(table, userId, scene, flowType, startTime, endTime);
            tableCounts.add(count);
            total += count;
        }
        long offset = (requestPage.getCurrent() - 1) * requestPage.getSize();
        long remaining = requestPage.getSize();
        List<MemberRefundFundLog> records = new ArrayList<>();
        for (int index = 0; index < tables.size() && remaining > 0; index++) {
            long count = tableCounts.get(index);
            if (offset >= count) {
                offset -= count;
                continue;
            }
            List<MemberRefundFundLog> rows = getBaseMapper().selectPageFromTable(
                    tables.get(index), userId, scene, flowType, startTime, endTime, offset, remaining);
            records.addAll(rows);
            remaining -= rows.size();
            offset = 0;
        }
        Page<MemberRefundFundLog> page = new Page<>(requestPage.getCurrent(), requestPage.getSize(), total);
        page.setRecords(records);
        return page;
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
    public List<MemberRefundFundLog> listLatestForRecharge(List<Long> userIds, String orderNo, int limit) {
        if (limit <= 0 || (userIds != null && userIds.isEmpty())) {
            return List.of();
        }
        String orderKey = blankOrderNo(orderNo);
        List<MemberRefundFundLog> rows = new ArrayList<>();
        for (String table : rechargeTables()) {
            if (rows.size() >= limit) {
                break;
            }
            try {
                List<MemberRefundFundLog> part = getBaseMapper().selectLatestForRecharge(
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
        List<String> tables = memberLogArchiveSupport.writeTables("member_refund_fund_log", null, null);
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

    private static String flowType(String raw) {
        if ("income".equalsIgnoreCase(raw)) {
            return "income";
        }
        if ("expense".equalsIgnoreCase(raw)) {
            return "expense";
        }
        return null;
    }

    MemberRefundFundLog buildLog(Long userId, String tenantId, Integer cid, String scene, BigDecimal amount,
                                 BigDecimal afterRefundCredit, String description, String remark, Long orderId,
                                 String orderNo, String bizId, String payMethod) {
        MemberRefundFundLog log = new MemberRefundFundLog();
        log.setUserId(userId);
        log.setTenantId(tenantId);
        log.setCid(cid == null ? 0 : cid);
        log.setScene(scene);
        log.setAmount(amount);
        log.setAfterRefundCredit(afterRefundCredit);
        log.setDescription(description);
        log.setRemark(remark);
        log.setOrderId(orderId);
        log.setOrderNo(orderNo);
        log.setBizId(bizId);
        log.setPayMethod(payMethod);
        return log;
    }
}
