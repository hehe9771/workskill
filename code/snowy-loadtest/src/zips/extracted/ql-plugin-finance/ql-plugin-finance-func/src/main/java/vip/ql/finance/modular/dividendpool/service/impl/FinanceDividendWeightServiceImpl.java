/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.dividendpool.service.impl;

import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vip.ql.common.exception.CommonException;
import vip.ql.finance.modular.dividendpool.entity.FinanceDividendWeightConfig;
import vip.ql.finance.modular.dividendpool.mapper.FinanceDividendWeightConfigMapper;
import vip.ql.finance.modular.dividendpool.param.FinanceDividendWeightSaveParam;
import vip.ql.finance.modular.dividendpool.service.FinanceDividendWeightService;

import java.math.BigDecimal;
import java.util.List;

/**
 * 财务DividendWeight服务实现
 *
 * @author lyq
 */
@Service
public class FinanceDividendWeightServiceImpl implements FinanceDividendWeightService {

    @Resource
    private FinanceDividendWeightConfigMapper weightConfigMapper;

    @Override
    public List<FinanceDividendWeightConfig> listAll() {
        return weightConfigMapper.selectList(new LambdaQueryWrapper<FinanceDividendWeightConfig>()
                .orderByAsc(FinanceDividendWeightConfig::getPoolType));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void save(FinanceDividendWeightSaveParam param) {
        BigDecimal team = ObjectUtil.defaultIfNull(param.getTeamRatio(), BigDecimal.ZERO);
        BigDecimal direct = ObjectUtil.defaultIfNull(param.getDirectRatio(), BigDecimal.ZERO);
        if (team.add(direct).compareTo(new BigDecimal("100")) != 0) {
            throw new CommonException("团队占比与直推占比之和须等于100%");
        }
        FinanceDividendWeightConfig config = weightConfigMapper.selectOne(new LambdaQueryWrapper<FinanceDividendWeightConfig>()
                .eq(FinanceDividendWeightConfig::getPoolType, param.getPoolType())
                .last("LIMIT 1"));
        if (config == null) {
            throw new CommonException("权重配置不存在：{}", param.getPoolType());
        }
        config.setTeamRatio(team);
        config.setDirectRatio(direct);
        config.setEnabled(StrUtil.blankToDefault(param.getEnabled(), "Y"));
        config.setRemark(param.getRemark());
        weightConfigMapper.updateById(config);
    }

    @Override
    public FinanceDividendWeightConfig requireEnabled(String poolType) {
        FinanceDividendWeightConfig config = weightConfigMapper.selectOne(new LambdaQueryWrapper<FinanceDividendWeightConfig>()
                .eq(FinanceDividendWeightConfig::getPoolType, poolType)
                .last("LIMIT 1"));
        if (config == null || !"Y".equalsIgnoreCase(config.getEnabled())) {
            throw new CommonException("分红权重未配置或已停用：{}", poolType);
        }
        return config;
    }
}
