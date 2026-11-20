/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.settled.service.impl;

import cn.hutool.core.date.DatePattern;
import cn.hutool.core.date.DateTime;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.io.FileUtil;
import cn.hutool.core.util.ObjectUtil;
import com.alibaba.excel.EasyExcel;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import vip.ql.common.exception.CommonException;
import vip.ql.common.page.CommonPageRequest;
import vip.ql.common.util.CommonDownloadUtil;
import vip.ql.common.util.CommonResponseUtil;
import vip.ql.finance.modular.settled.entity.FinanceSettleBatch;
import vip.ql.finance.modular.settled.mapper.FinanceSettleBatchMapper;
import vip.ql.finance.modular.settled.param.FinanceSettleBatchExportRow;
import vip.ql.finance.modular.settled.param.FinanceSettleBatchPageParam;
import vip.ql.finance.modular.settled.service.FinanceSettleBatchService;

import java.io.File;
import java.io.IOException;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 供应商结算批次Service实现
 */
@Slf4j
@Service
public class FinanceSettleBatchServiceImpl extends ServiceImpl<FinanceSettleBatchMapper, FinanceSettleBatch>
        implements FinanceSettleBatchService {

    @Override
    public Page<FinanceSettleBatch> page(FinanceSettleBatchPageParam pageParam) {
        QueryWrapper<FinanceSettleBatch> queryWrapper = buildWrapper(pageParam);
        return this.page(CommonPageRequest.defaultPage(), queryWrapper);
    }

    @Override
    public void export(FinanceSettleBatchPageParam pageParam, HttpServletResponse response) throws IOException {
        QueryWrapper<FinanceSettleBatch> queryWrapper = buildWrapper(pageParam);
        queryWrapper.last("LIMIT 5000");
        List<FinanceSettleBatch> list = this.list(queryWrapper);
        if (ObjectUtil.isEmpty(list)) {
            throw new CommonException("没有可导出的数据");
        }
        List<FinanceSettleBatchExportRow> rows = list.stream().map(batch -> {
            FinanceSettleBatchExportRow row = new FinanceSettleBatchExportRow();
            row.setId(batch.getId());
            row.setBatchNo(batch.getBatchNo());
            row.setSettleDate(batch.getSettleDate());
            row.setOrderCount(batch.getOrderCount());
            row.setSupplierCount(batch.getSupplierCount());
            row.setSupplierMoney(batch.getSupplierMoney());
            row.setSysMoney(batch.getSysMoney());
            row.setRemark(batch.getRemark());
            row.setCreateTime(batch.getCreateTime());
            return row;
        }).collect(Collectors.toList());

        File tempFile = null;
        try {
            String fileName = "结算批次_" + DateUtil.format(DateTime.now(), DatePattern.PURE_DATETIME_PATTERN) + ".xlsx";
            tempFile = FileUtil.file(FileUtil.getTmpDir() + FileUtil.FILE_SEPARATOR + fileName);
            EasyExcel.write(tempFile.getPath(), FinanceSettleBatchExportRow.class).sheet("结算批次").doWrite(rows);
            CommonDownloadUtil.download(tempFile, response);
        } catch (Exception e) {
            log.error(">>> 结算批次导出失败：", e);
            CommonResponseUtil.renderError(response, "结算批次导出失败");
        } finally {
            FileUtil.del(tempFile);
        }
    }

    private QueryWrapper<FinanceSettleBatch> buildWrapper(FinanceSettleBatchPageParam pageParam) {
        QueryWrapper<FinanceSettleBatch> queryWrapper = new QueryWrapper<FinanceSettleBatch>().checkSqlInjection();
        if (ObjectUtil.isNotEmpty(pageParam.getSettleDateStart())) {
            queryWrapper.lambda().ge(FinanceSettleBatch::getSettleDate, pageParam.getSettleDateStart());
        }
        if (ObjectUtil.isNotEmpty(pageParam.getSettleDateEnd())) {
            queryWrapper.lambda().le(FinanceSettleBatch::getSettleDate, pageParam.getSettleDateEnd());
        }
        queryWrapper.lambda().orderByDesc(FinanceSettleBatch::getSettleDate);
        return queryWrapper;
    }
}
