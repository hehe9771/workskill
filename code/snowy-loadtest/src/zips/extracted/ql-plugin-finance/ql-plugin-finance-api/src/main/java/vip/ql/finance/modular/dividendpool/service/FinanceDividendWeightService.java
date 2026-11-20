/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.dividendpool.service;

import vip.ql.finance.modular.dividendpool.param.FinanceDividendWeightSaveParam;
import vip.ql.finance.modular.dividendpool.entity.FinanceDividendWeightConfig;

import java.util.List;

/**
 * 财务DividendWeight服务
 *
 * @author lyq
 */
public interface FinanceDividendWeightService {

    List<FinanceDividendWeightConfig> listAll();

    void save(FinanceDividendWeightSaveParam param);

    FinanceDividendWeightConfig requireEnabled(String poolType);
}
