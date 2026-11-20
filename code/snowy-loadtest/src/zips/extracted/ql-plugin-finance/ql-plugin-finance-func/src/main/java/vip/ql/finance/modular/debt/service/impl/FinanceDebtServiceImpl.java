/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.debt.service.impl;

import cn.hutool.core.date.DatePattern;
import cn.hutool.core.date.DateTime;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.io.FileUtil;
import cn.hutool.core.util.ObjectUtil;
import com.alibaba.excel.EasyExcel;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vip.ql.common.exception.CommonException;
import vip.ql.common.page.CommonPageRequest;
import vip.ql.common.util.CommonDownloadUtil;
import vip.ql.common.util.CommonResponseUtil;
import vip.ql.finance.modular.debt.entity.FinanceDebt;
import vip.ql.finance.modular.debt.enums.FinanceDebtStatusEnum;
import vip.ql.finance.modular.debt.mapper.FinanceDebtMapper;
import vip.ql.finance.modular.debt.param.FinanceDebtExportRow;
import vip.ql.finance.modular.debt.param.FinanceDebtPageParam;
import vip.ql.finance.modular.debt.param.FinanceDebtWriteOffParam;
import vip.ql.finance.modular.debt.service.FinanceDebtService;
import vip.ql.member.modular.user.entity.MemberClientUser;
import vip.ql.member.modular.user.mapper.MemberClientUserMapper;
import vip.ql.member.api.MemberProfileApi;

import java.io.File;
import java.io.IOException;
import java.math.BigDecimal;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 财务Debt服务实现
 *
 * @author lyq
 */
@Slf4j
@Service
public class FinanceDebtServiceImpl extends ServiceImpl<FinanceDebtMapper, FinanceDebt>
        implements FinanceDebtService {

    @Resource
    private MemberClientUserMapper memberClientUserMapper;

    @Resource
    private MemberProfileApi memberProfileApi;

    @Override
    public Page<FinanceDebt> page(FinanceDebtPageParam pageParam) {
        QueryWrapper<FinanceDebt> queryWrapper = buildWrapper(pageParam);
        Page<FinanceDebt> page = this.page(CommonPageRequest.defaultPage(), queryWrapper);
        fillUserInfo(page.getRecords());
        return page;
    }

    @Override
    public void export(FinanceDebtPageParam pageParam, HttpServletResponse response) throws IOException {
        QueryWrapper<FinanceDebt> queryWrapper = buildWrapper(pageParam);
        queryWrapper.last("LIMIT 5000");
        List<FinanceDebt> list = this.list(queryWrapper);
        if (ObjectUtil.isEmpty(list)) {
            throw new CommonException("没有可导出的数据");
        }
        fillUserInfo(list);
        List<FinanceDebtExportRow> rows = list.stream().map(debt -> {
            FinanceDebtExportRow row = new FinanceDebtExportRow();
            row.setId(debt.getId());
            row.setAccount(debt.getAccount());
            row.setUserName(debt.getUserName());
            row.setDebtAmount(debt.getDebtAmount());
            row.setSourceType(debt.getSourceType());
            row.setSourceId(debt.getSourceId());
            row.setStatusLabel(FinanceDebtStatusEnum.PAID.getValue().equals(debt.getStatus()) ? "已还清" : "未还清");
            row.setCreateTime(debt.getCreateTime());
            return row;
        }).collect(Collectors.toList());

        File tempFile = null;
        try {
            String fileName = "欠款记录_" + DateUtil.format(DateTime.now(), DatePattern.PURE_DATETIME_PATTERN) + ".xlsx";
            tempFile = FileUtil.file(FileUtil.getTmpDir() + FileUtil.FILE_SEPARATOR + fileName);
            EasyExcel.write(tempFile.getPath(), FinanceDebtExportRow.class).sheet("欠款记录").doWrite(rows);
            CommonDownloadUtil.download(tempFile, response);
        } catch (Exception e) {
            log.error(">>> 欠款记录导出失败：", e);
            CommonResponseUtil.renderError(response, "欠款记录导出失败");
        } finally {
            FileUtil.del(tempFile);
        }
    }

    private QueryWrapper<FinanceDebt> buildWrapper(FinanceDebtPageParam pageParam) {
        QueryWrapper<FinanceDebt> queryWrapper = new QueryWrapper<FinanceDebt>().checkSqlInjection();
        if (pageParam.getUserId() != null) {
            queryWrapper.lambda().eq(FinanceDebt::getUserId,
                    memberProfileApi.resolveForFilterLong(pageParam.getUserId()));
        }
        if (ObjectUtil.isNotEmpty(pageParam.getStatus())) {
            queryWrapper.lambda().eq(FinanceDebt::getStatus, pageParam.getStatus());
        }
        if (ObjectUtil.isNotEmpty(pageParam.getSourceType())) {
            queryWrapper.lambda().eq(FinanceDebt::getSourceType, pageParam.getSourceType());
        }
        queryWrapper.lambda().orderByDesc(FinanceDebt::getCreateTime);
        return queryWrapper;
    }

    /**
     * 欠款核销：仅未还清可改成已还。
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public void writeOff(FinanceDebtWriteOffParam param) {
        FinanceDebt debt = this.getById(param.getId());
        if (ObjectUtil.isEmpty(debt)) {
            throw new CommonException("欠款不存在，id值为：{}", param.getId());
        }
        if (!FinanceDebtStatusEnum.UNPAID.getValue().equals(debt.getStatus())) {
            throw new CommonException("该欠款不是未还清状态");
        }
        // remark 仅 API 必填；表无 remark 列，审计依赖 CommonEntity 的 update_user/update_time
        debt.setStatus(FinanceDebtStatusEnum.PAID.getValue());
        this.updateById(debt);
    }

    @Override
    public BigDecimal sumUnpaid() {
        Map<String, Object> map = this.getMap(new QueryWrapper<FinanceDebt>()
                .select("IFNULL(SUM(debt_amount), 0) AS total")
                .eq("status", FinanceDebtStatusEnum.UNPAID.getValue()));
        return toBigDecimal(map != null ? map.get("total") : 0);
    }

    @Override
    public Map<Long, BigDecimal> sumUnpaidByUser(List<Long> userIds) {
        if (ObjectUtil.isEmpty(userIds)) {
            return Collections.emptyMap();
        }
        List<FinanceDebt> list = this.list(new LambdaQueryWrapper<FinanceDebt>()
                .in(FinanceDebt::getUserId, userIds)
                .eq(FinanceDebt::getStatus, FinanceDebtStatusEnum.UNPAID.getValue()));
        return list.stream().collect(Collectors.groupingBy(FinanceDebt::getUserId,
                Collectors.reducing(BigDecimal.ZERO, d -> ObjectUtil.defaultIfNull(d.getDebtAmount(), BigDecimal.ZERO), BigDecimal::add)));
    }

    @Override
    public long countUnpaidUsers() {
        List<FinanceDebt> list = this.list(new LambdaQueryWrapper<FinanceDebt>()
                .eq(FinanceDebt::getStatus, FinanceDebtStatusEnum.UNPAID.getValue())
                .select(FinanceDebt::getUserId));
        return list.stream().map(FinanceDebt::getUserId).distinct().count();
    }

    @Override
    public long countUnpaidUsersIn(Collection<Long> userIds) {
        if (ObjectUtil.isEmpty(userIds)) {
            return 0;
        }
        List<FinanceDebt> list = this.list(new LambdaQueryWrapper<FinanceDebt>()
                .in(FinanceDebt::getUserId, userIds)
                .eq(FinanceDebt::getStatus, FinanceDebtStatusEnum.UNPAID.getValue())
                .select(FinanceDebt::getUserId));
        return list.stream().map(FinanceDebt::getUserId).distinct().count();
    }

    private void fillUserInfo(List<FinanceDebt> records) {
        if (ObjectUtil.isEmpty(records)) {
            return;
        }
        List<Long> userIds = records.stream().map(FinanceDebt::getUserId).distinct().collect(Collectors.toList());
        Map<Long, MemberClientUser> userMap = memberClientUserMapper.selectBatchIds(userIds).stream()
                .collect(Collectors.toMap(MemberClientUser::getId, u -> u, (a, b) -> a));
        records.forEach(record -> {
            MemberClientUser user = userMap.get(record.getUserId());
            if (ObjectUtil.isNotEmpty(user)) {
                record.setAccount(user.getAccount());
                record.setUserName(user.getName());
            }
        });
    }

    private BigDecimal toBigDecimal(Object value) {
        if (value == null) {
            return BigDecimal.ZERO;
        }
        if (value instanceof BigDecimal) {
            return (BigDecimal) value;
        }
        return new BigDecimal(String.valueOf(value));
    }
}
