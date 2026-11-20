/**
 * 青蓝集团3.0系统开发 **/

package vip.ql.finance.modular.agentdeposit.service.impl;

import cn.hutool.core.date.DatePattern;
import cn.hutool.core.date.DateTime;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.io.FileUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.excel.EasyExcel;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import vip.ql.biz.modular.investment.api.BizAgentDepositApi;
import vip.ql.biz.modular.investment.entity.BizRole;
import vip.ql.biz.modular.investment.mapper.BizRoleMapper;
import vip.ql.common.exception.CommonException;
import vip.ql.common.page.CommonPageRequest;
import vip.ql.common.util.CommonDownloadUtil;
import vip.ql.common.util.CommonResponseUtil;
import vip.ql.finance.modular.agentdeposit.param.FinanceAgentDepositExportRow;
import vip.ql.finance.modular.agentdeposit.param.FinanceAgentDepositIdParam;
import vip.ql.finance.modular.agentdeposit.param.FinanceAgentDepositPageParam;
import vip.ql.finance.modular.agentdeposit.service.FinanceAgentDepositService;
import vip.ql.member.api.MemberProfileApi;

import java.io.File;
import java.io.IOException;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 财务订金管理：列表/详情走 BizRoleMapper；确认/退款委托 investment BizAgentDepositApi。
 *
 * @author lyq
 */
@Slf4j
@Service
public class FinanceAgentDepositServiceImpl implements FinanceAgentDepositService {

    private static final List<String> AGENT_CODES = Arrays.asList("agentProvince", "agentCity", "agentDistrict");
    private static final List<String> DEFAULT_STATUSES = Arrays.asList(
            "wait_finance", "rejected", "auditing", "approved");

    @Resource
    private BizRoleMapper bizRoleMapper;

    @Resource
    private BizAgentDepositApi bizAgentDepositApi;

    @Resource
    private MemberProfileApi memberProfileApi;

    @Override
    public Page<BizRole> page(FinanceAgentDepositPageParam pageParam) {
        LambdaQueryWrapper<BizRole> qw = new LambdaQueryWrapper<>();
        qw.in(BizRole::getBeneficiaryCode, AGENT_CODES);
        applyFilters(qw, pageParam);
        qw.orderByDesc(BizRole::getCreateTime);
        Page<BizRole> page = bizRoleMapper.selectPage(CommonPageRequest.defaultPage(), qw);
        fillCid(page.getRecords());
        return page;
    }

    @Override
    public void export(FinanceAgentDepositPageParam pageParam, HttpServletResponse response) throws IOException {
        LambdaQueryWrapper<BizRole> qw = new LambdaQueryWrapper<>();
        qw.in(BizRole::getBeneficiaryCode, AGENT_CODES);
        applyFilters(qw, pageParam);
        qw.orderByDesc(BizRole::getCreateTime);
        qw.last("LIMIT 5000");
        List<BizRole> list = bizRoleMapper.selectList(qw);
        if (ObjectUtil.isEmpty(list)) {
            throw new CommonException("没有可导出的数据");
        }
        fillCid(list);
        List<FinanceAgentDepositExportRow> rows = list.stream().map(role -> {
            FinanceAgentDepositExportRow row = new FinanceAgentDepositExportRow();
            row.setId(role.getId());
            row.setOrderNo(role.getOrderNo());
            row.setUserId(role.getUserId());
            row.setCid(role.getCid());
            row.setUserName(role.getUserName());
            row.setBeneficiaryCode(levelLabel(role.getBeneficiaryCode()));
            row.setRegion(StrUtil.join(" / ", StrUtil.blankToDefault(role.getProvince(), null),
                    StrUtil.blankToDefault(role.getCity(), null), StrUtil.blankToDefault(role.getDistrict(), null)));
            row.setDepositAmount(role.getDepositAmount());
            row.setReceivableAmount(role.getReceivableAmount());
            row.setReceivedAmount(role.getReceivedAmount());
            row.setPaymentMethod(paymentMethodLabel(role.getPaymentMethod()));
            row.setStatus(statusLabel(role.getStatus()));
            row.setFinanceConfirmStatus(financeConfirmLabel(role.getFinanceConfirmStatus()));
            row.setRefundStatus(refundStatusLabel(role.getRefundStatus()));
            row.setFinanceConfirmTime(role.getFinanceConfirmTime());
            row.setRefundTime(role.getRefundTime());
            row.setCreateTime(role.getCreateTime());
            return row;
        }).collect(Collectors.toList());

        File tempFile = null;
        try {
            String fileName = "代理订金_" + DateUtil.format(DateTime.now(), DatePattern.PURE_DATETIME_PATTERN) + ".xlsx";
            tempFile = FileUtil.file(FileUtil.getTmpDir() + FileUtil.FILE_SEPARATOR + fileName);
            EasyExcel.write(tempFile.getPath(), FinanceAgentDepositExportRow.class).sheet("代理订金").doWrite(rows);
            CommonDownloadUtil.download(tempFile, response);
        } catch (Exception e) {
            log.error(">>> 代理订金导出失败：", e);
            CommonResponseUtil.renderError(response, "代理订金导出失败");
        } finally {
            FileUtil.del(tempFile);
        }
    }

    @Override
    public BizRole detail(FinanceAgentDepositIdParam idParam) {
        BizRole role = bizRoleMapper.selectById(idParam.getId());
        if (role == null) {
            throw new CommonException("订金申请不存在，id值为：{}", idParam.getId());
        }
        String code = role.getBeneficiaryCode();
        if (StrUtil.isBlank(code) || !AGENT_CODES.contains(code)) {
            throw new CommonException("非区域代理订金申请");
        }
        fillCid(List.of(role));
        return role;
    }

    @Override
    public void confirm(String operatorId, FinanceAgentDepositIdParam idParam) {
        bizAgentDepositApi.confirm(idParam.getId(), operatorId);
    }

    @Override
    public void refund(String operatorId, FinanceAgentDepositIdParam idParam) {
        bizAgentDepositApi.refund(idParam.getId(), operatorId);
    }

    private void applyFilters(LambdaQueryWrapper<BizRole> qw, FinanceAgentDepositPageParam pageParam) {
        if (ObjectUtil.isEmpty(pageParam)) {
            applyDefaultScope(qw);
            return;
        }
        if (pageParam.getUserId() != null) {
            qw.eq(BizRole::getUserId, memberProfileApi.resolveForFilterLong(pageParam.getUserId()));
        }
        if (StrUtil.isNotBlank(pageParam.getUserName())) {
            qw.like(BizRole::getUserName, pageParam.getUserName());
        }
        if (StrUtil.isNotBlank(pageParam.getOrderNo())) {
            qw.like(BizRole::getOrderNo, pageParam.getOrderNo());
        }
        if (StrUtil.isNotBlank(pageParam.getBeneficiaryCode())) {
            qw.eq(BizRole::getBeneficiaryCode, pageParam.getBeneficiaryCode());
        }
        if (StrUtil.isNotBlank(pageParam.getProvince())) {
            qw.eq(BizRole::getProvince, pageParam.getProvince());
        }
        if (StrUtil.isNotBlank(pageParam.getCity())) {
            qw.eq(BizRole::getCity, pageParam.getCity());
        }
        if (StrUtil.isNotBlank(pageParam.getDistrict())) {
            qw.eq(BizRole::getDistrict, pageParam.getDistrict());
        }
        if (StrUtil.isNotBlank(pageParam.getFinanceConfirmStatus())) {
            qw.eq(BizRole::getFinanceConfirmStatus, pageParam.getFinanceConfirmStatus());
        }
        if (StrUtil.isNotBlank(pageParam.getRefundStatus())) {
            qw.eq(BizRole::getRefundStatus, pageParam.getRefundStatus());
        }
        if (StrUtil.isNotBlank(pageParam.getStatus())) {
            qw.eq(BizRole::getStatus, pageParam.getStatus());
        } else {
            applyDefaultScope(qw);
        }
    }

    /**
     * 默认：待财务确认 / 已驳回待退 / 审核中 / 已通过（在线支付自动确认后不再停留 wait_finance）
     * 以及退款标记 pending（含区域冲突待对账）。
     */
    private void applyDefaultScope(LambdaQueryWrapper<BizRole> qw) {
        qw.and(w -> w.in(BizRole::getStatus, DEFAULT_STATUSES)
                .or()
                .eq(BizRole::getRefundStatus, "pending"));
    }

    private void fillCid(List<BizRole> records) {
        if (ObjectUtil.isEmpty(records)) {
            return;
        }
        Map<Long, Integer> cidMap = memberProfileApi.mapCidByLongIds(records.stream()
                .map(BizRole::getUserId)
                .filter(java.util.Objects::nonNull)
                .collect(Collectors.toList()));
        records.forEach(r -> r.setCid(cidMap.get(r.getUserId())));
    }

    /** 与前端 agentDeposit 页面口径一致的状态转换 */
    private static String levelLabel(String beneficiaryCode) {
        return switch (StrUtil.blankToDefault(beneficiaryCode, "")) {
            case "agentProvince" -> "省代";
            case "agentCity" -> "市代";
            case "agentDistrict" -> "区代";
            default -> beneficiaryCode;
        };
    }

    private static String paymentMethodLabel(String paymentMethod) {
        return switch (StrUtil.blankToDefault(paymentMethod, "")) {
            case "wechat" -> "微信";
            case "alipay" -> "支付宝";
            case "cash" -> "现金";
            case "balance" -> "余额";
            case "bank" -> "银行转账";
            default -> paymentMethod;
        };
    }

    private static String statusLabel(String status) {
        return switch (StrUtil.blankToDefault(status, "")) {
            case "active" -> "启用";
            case "pending" -> "待确认";
            case "wait_finance" -> "待财务确认";
            case "auditing" -> "审核中";
            case "approved" -> "已通过待开通";
            case "pending_payment" -> "待缴尾款";
            case "rejected" -> "已拒绝";
            case "closed" -> "已关闭";
            case "disabled", "inactive" -> "已停用";
            default -> status;
        };
    }

    private static String financeConfirmLabel(String financeConfirmStatus) {
        return switch (StrUtil.blankToDefault(financeConfirmStatus, "")) {
            case "none" -> "未确认";
            case "confirmed" -> "已确认";
            case "refunded" -> "已退款";
            default -> financeConfirmStatus;
        };
    }

    private static String refundStatusLabel(String refundStatus) {
        return switch (StrUtil.blankToDefault(refundStatus, "")) {
            case "none" -> "无";
            case "pending" -> "待退款";
            case "done" -> "已退款";
            default -> refundStatus;
        };
    }
}
