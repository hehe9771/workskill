/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.currency.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import vip.ql.finance.modular.currency.entity.FinanceCurrencyConfig;
import vip.ql.finance.modular.currency.param.*;
import vip.ql.finance.modular.currency.result.FinanceCurrencyAssetOptionResult;

import java.io.Serializable;
import java.util.List;
import java.util.Set;

/**
 * 财务Currency配置服务
 *
 * @author lyq
 */
public interface FinanceCurrencyConfigService extends IService<FinanceCurrencyConfig> {

    Page<FinanceCurrencyConfig> page(FinanceCurrencyConfigPageParam pageParam);

    void add(FinanceCurrencyConfigAddParam addParam);

    void edit(FinanceCurrencyConfigEditParam editParam);

    void delete(List<FinanceCurrencyConfigIdParam> idParamList);

    FinanceCurrencyConfig detail(FinanceCurrencyConfigIdParam idParam);

    /**
     * Query by a normalized currency code. CNY is treated as the BALANCE alias;
     * implementations may fall back to the legacy CNY row before migration.
     */
    FinanceCurrencyConfig queryByCode(String currencyCode);

    List<FinanceCurrencyAssetOptionResult> listAssetOptions();

    /** 标记为现金的货币编码，大写。财务现金收入按这些编码计入。 */
    Set<String> listCashCodes();

    FinanceCurrencyConfig queryEntity(Serializable id);
}
