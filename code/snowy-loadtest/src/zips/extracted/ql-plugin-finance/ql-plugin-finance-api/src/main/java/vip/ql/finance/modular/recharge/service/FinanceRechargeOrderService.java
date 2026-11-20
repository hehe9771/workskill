/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.recharge.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import jakarta.servlet.http.HttpServletResponse;
import vip.ql.finance.modular.recharge.entity.FinanceRechargeOrder;
import vip.ql.finance.modular.recharge.param.FinanceRechargeAdminCreateParam;
import vip.ql.finance.modular.recharge.param.FinanceRechargeClientCreateParam;
import vip.ql.finance.modular.recharge.param.FinanceRechargeOrderIdParam;
import vip.ql.finance.modular.recharge.param.FinanceRechargeOrderPageParam;
import vip.ql.finance.modular.recharge.result.FinanceRechargeClientResult;

import java.io.IOException;
import java.io.Serializable;

/**
 * 余额充值单Service
 * @author lyq
 */
public interface FinanceRechargeOrderService extends IService<FinanceRechargeOrder> {

    Page<FinanceRechargeOrder> page(FinanceRechargeOrderPageParam pageParam);

    void export(FinanceRechargeOrderPageParam pageParam, HttpServletResponse response) throws IOException;

    Page<FinanceRechargeClientResult> clientPage(Long userId, FinanceRechargeOrderPageParam pageParam);

    FinanceRechargeOrder detail(FinanceRechargeOrderIdParam idParam);

    FinanceRechargeClientResult clientCreate(Long userId, FinanceRechargeClientCreateParam createParam);

    FinanceRechargeOrder adminCreate(FinanceRechargeAdminCreateParam createParam);

    void markPaid(FinanceRechargeOrderIdParam idParam);

    FinanceRechargeOrder queryEntity(Serializable id);
}
