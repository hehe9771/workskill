/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.agentdeposit.service.impl;

import cn.hutool.core.util.ObjectUtil;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vip.ql.common.exception.CommonException;
import vip.ql.finance.modular.agentdeposit.result.FinanceAgentDepositConfigResult;
import vip.ql.finance.modular.agentdeposit.service.FinanceAgentDepositConfigService;
import vip.ql.shopconfig.core.enums.ShopConfigSettingKeyEnum;
import vip.ql.shopconfig.modular.setting.service.ShopConfigSettingService;

import java.math.BigDecimal;

/**
 * 财务代理保证金配置服务实现
 *
 * @author lyq
 */
@Service
public class FinanceAgentDepositConfigServiceImpl implements FinanceAgentDepositConfigService {

    @Resource
    private ShopConfigSettingService shopConfigSettingService;

    @Override
    public FinanceAgentDepositConfigResult getConfig() {
        JSONObject json = shopConfigSettingService.getJson(ShopConfigSettingKeyEnum.AGENT_DEPOSIT.getValue());
        return mergeDefaults(json);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void saveConfig(FinanceAgentDepositConfigResult config) {
        if (config == null) {
            throw new CommonException("订金配置不能为空");
        }
        FinanceAgentDepositConfigResult merged = mergeDefaults(JSONUtil.parseObj(JSONUtil.toJsonStr(config)));
        validatePositive(merged.getProvince(), "省代订金");
        validatePositive(merged.getCity(), "市代订金");
        validatePositive(merged.getDistrict(), "区代订金");
        validateFreezeDays(merged.getFreezeDays());
        shopConfigSettingService.setJson(ShopConfigSettingKeyEnum.AGENT_DEPOSIT.getValue(),
                JSONUtil.parseObj(JSONUtil.toJsonStr(merged)));
    }

    private FinanceAgentDepositConfigResult mergeDefaults(JSONObject json) {
        FinanceAgentDepositConfigResult result = new FinanceAgentDepositConfigResult();
        result.setProvince(ObjectUtil.defaultIfNull(json.getBigDecimal("province"), new BigDecimal("50000")));
        result.setCity(ObjectUtil.defaultIfNull(json.getBigDecimal("city"), new BigDecimal("20000")));
        result.setDistrict(ObjectUtil.defaultIfNull(json.getBigDecimal("district"), new BigDecimal("5000")));
        result.setFreezeDays(json.getInt("freezeDays", 7));
        return result;
    }

    private void validateFreezeDays(Integer value) {
        if (value == null || value < 0 || value > 365) {
            throw new CommonException("冻结期须在0至365天之间");
        }
    }

    private void validatePositive(BigDecimal value, String label) {
        if (value == null || value.compareTo(BigDecimal.ZERO) <= 0) {
            throw new CommonException("{}须大于0", label);
        }
    }
}
