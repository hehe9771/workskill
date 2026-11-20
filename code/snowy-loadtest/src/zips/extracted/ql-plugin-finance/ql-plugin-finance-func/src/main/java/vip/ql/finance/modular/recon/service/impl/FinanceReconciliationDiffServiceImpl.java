/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.recon.service.impl;

import cn.hutool.core.date.DatePattern;
import cn.hutool.core.date.DateTime;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.io.FileUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.excel.EasyExcel;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vip.ql.common.exception.CommonException;
import vip.ql.common.page.CommonPageRequest;
import vip.ql.common.util.CommonDownloadUtil;
import vip.ql.common.util.CommonResponseUtil;
import vip.ql.finance.modular.recon.entity.FinanceReconciliationDiff;
import vip.ql.finance.modular.recon.enums.FinanceReconciliationDiffStatusEnum;
import vip.ql.finance.modular.recon.mapper.FinanceReconciliationDiffMapper;
import vip.ql.finance.modular.recon.param.FinanceReconciliationDiffExportRow;
import vip.ql.finance.modular.recon.param.FinanceReconciliationDiffHandleParam;
import vip.ql.finance.modular.recon.param.FinanceReconciliationDiffPageParam;
import vip.ql.finance.modular.recon.service.FinanceReconciliationDiffService;
import vip.ql.finance.modular.recon.entity.FinanceReconciliationDay;
import vip.ql.finance.modular.recon.service.FinanceReconciliationDayService;
import vip.ql.finance.modular.todo.enums.FinanceTodoSourceTypeEnum;
import vip.ql.finance.modular.todo.service.FinanceTodoService;

import java.io.File;
import java.io.IOException;
import java.io.Serializable;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 财务ReconciliationDiff服务实现
 *
 * @author lyq
 */
@Slf4j
@Service
public class FinanceReconciliationDiffServiceImpl extends ServiceImpl<FinanceReconciliationDiffMapper, FinanceReconciliationDiff>
        implements FinanceReconciliationDiffService {

    @Lazy
    @Resource
    private FinanceTodoService financeTodoService;

	@Lazy
	@Resource
	private FinanceReconciliationDayService financeReconciliationDayService;

    @Override
    public Page<FinanceReconciliationDiff> page(FinanceReconciliationDiffPageParam pageParam) {
        QueryWrapper<FinanceReconciliationDiff> queryWrapper = buildWrapper(pageParam);
		Page<FinanceReconciliationDiff> result = this.page(CommonPageRequest.defaultPage(), queryWrapper);
		fillReconDate(result.getRecords());
		return result;
    }

    @Override
    public void export(FinanceReconciliationDiffPageParam pageParam, HttpServletResponse response) throws IOException {
        QueryWrapper<FinanceReconciliationDiff> queryWrapper = buildWrapper(pageParam);
        queryWrapper.last("LIMIT 5000");
        List<FinanceReconciliationDiff> list = this.list(queryWrapper);
        if (ObjectUtil.isEmpty(list)) {
            throw new CommonException("没有可导出的数据");
        }
        fillReconDate(list);
        List<FinanceReconciliationDiffExportRow> rows = list.stream().map(diff -> {
            FinanceReconciliationDiffExportRow row = new FinanceReconciliationDiffExportRow();
            row.setId(diff.getId());
            row.setDayId(diff.getDayId());
            row.setReconDate(diff.getReconDate() == null ? null : diff.getReconDate().toString());
            row.setDiffType("BALANCE_MISMATCH".equals(diff.getDiffType()) ? "余额不一致" : diff.getDiffType());
            row.setAmount(diff.getAmount());
            row.setReason(diff.getReason());
            row.setStatus(diffStatusLabel(diff.getStatus()));
            row.setHandler(diff.getHandler());
            row.setRemark(diff.getRemark());
            row.setCreateTime(diff.getCreateTime());
            return row;
        }).collect(Collectors.toList());

        File tempFile = null;
        try {
            String fileName = "对账差异明细_" + DateUtil.format(DateTime.now(), DatePattern.PURE_DATETIME_PATTERN) + ".xlsx";
            tempFile = FileUtil.file(FileUtil.getTmpDir() + FileUtil.FILE_SEPARATOR + fileName);
            EasyExcel.write(tempFile.getPath(), FinanceReconciliationDiffExportRow.class).sheet("对账差异明细").doWrite(rows);
            CommonDownloadUtil.download(tempFile, response);
        } catch (Exception e) {
            log.error(">>> 对账差异明细导出失败：", e);
            CommonResponseUtil.renderError(response, "对账差异明细导出失败");
        } finally {
            FileUtil.del(tempFile);
        }
    }

    /**
     * 分页与导出共用的查询条件。
     */
    private QueryWrapper<FinanceReconciliationDiff> buildWrapper(FinanceReconciliationDiffPageParam pageParam) {
        QueryWrapper<FinanceReconciliationDiff> queryWrapper = new QueryWrapper<FinanceReconciliationDiff>().checkSqlInjection();
        if (ObjectUtil.isNotEmpty(pageParam.getDayId())) {
            queryWrapper.lambda().eq(FinanceReconciliationDiff::getDayId, pageParam.getDayId());
        }
        if (ObjectUtil.isNotEmpty(pageParam.getStatus())) {
            queryWrapper.lambda().eq(FinanceReconciliationDiff::getStatus, pageParam.getStatus());
        }
        if (ObjectUtil.isNotEmpty(pageParam.getDiffType())) {
            queryWrapper.lambda().eq(FinanceReconciliationDiff::getDiffType, pageParam.getDiffType());
        }
        queryWrapper.lambda().orderByDesc(FinanceReconciliationDiff::getCreateTime);
        return queryWrapper;
    }

    /**
     * 回填差异记录对应的对账日期。
     */
    private void fillReconDate(List<FinanceReconciliationDiff> records) {
        if (records == null || records.isEmpty()) {
            return;
        }
        Map<Long, FinanceReconciliationDay> dayMap = financeReconciliationDayService.listByIds(
                records.stream().map(FinanceReconciliationDiff::getDayId).distinct().toList())
                .stream().collect(Collectors.toMap(FinanceReconciliationDay::getId, item -> item, (a, b) -> a, java.util.HashMap::new));
        records.forEach(item -> {
            FinanceReconciliationDay day = dayMap.get(item.getDayId());
            if (day != null) item.setReconDate(day.getReconDate());
        });
    }

    private static String diffStatusLabel(String status) {
        for (FinanceReconciliationDiffStatusEnum statusEnum : FinanceReconciliationDiffStatusEnum.values()) {
            if (statusEnum.getValue().equals(status)) {
                return statusEnum.getLabel();
            }
        }
        return status;
    }

    /**
     * 处理对账差异：待处理才能关单，并消掉对应待办。
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public void handle(String handlerId, FinanceReconciliationDiffHandleParam handleParam) {
        FinanceReconciliationDiff diff = this.queryEntity(handleParam.getId());
        if (!FinanceReconciliationDiffStatusEnum.PENDING.getValue().equals(diff.getStatus())) {
            throw new CommonException("该差异已处理，无法重复操作");
        }
        diff.setStatus(FinanceReconciliationDiffStatusEnum.HANDLED.getValue());
        diff.setHandler(handlerId);
        diff.setRemark(StrUtil.blankToDefault(handleParam.getRemark(), null));
        this.updateById(diff);
        financeTodoService.resolveBySource(FinanceTodoSourceTypeEnum.RECON_DIFF.getValue(), diff.getId());
    }

    @Override
    public FinanceReconciliationDiff queryEntity(Serializable id) {
        FinanceReconciliationDiff entity = this.getById(id);
        if (ObjectUtil.isEmpty(entity)) {
            throw new CommonException("对账差异不存在，id值为：{}", id);
        }
        return entity;
    }
}
