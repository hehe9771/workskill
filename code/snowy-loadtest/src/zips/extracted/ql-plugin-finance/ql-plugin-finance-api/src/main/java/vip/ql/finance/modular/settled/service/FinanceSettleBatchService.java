/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.settled.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import jakarta.servlet.http.HttpServletResponse;
import vip.ql.finance.modular.settled.entity.FinanceSettleBatch;
import vip.ql.finance.modular.settled.param.FinanceSettleBatchPageParam;

import java.io.IOException;

/**
 * 供应商结算批次Service
 * @author lyq
 */
public interface FinanceSettleBatchService extends IService<FinanceSettleBatch> {

    Page<FinanceSettleBatch> page(FinanceSettleBatchPageParam pageParam);

    void export(FinanceSettleBatchPageParam pageParam, HttpServletResponse response) throws IOException;
}
