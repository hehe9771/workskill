/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.member.modular.level.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vip.ql.biz.modular.investment.entity.BizDepositBet;
import vip.ql.biz.modular.investment.mapper.BizDepositBetMapper;
import vip.ql.common.exception.CommonException;
import vip.ql.common.page.CommonPageRequest;
import vip.ql.member.modular.level.entity.MemberLevel;
import vip.ql.member.modular.level.mapper.MemberLevelMapper;
import vip.ql.member.modular.level.param.MemberLevelAddParam;
import vip.ql.member.modular.level.param.MemberLevelEditParam;
import vip.ql.member.modular.level.param.MemberLevelIdParam;
import vip.ql.member.modular.level.param.MemberLevelPageParam;
import vip.ql.member.modular.level.service.MemberLevelService;
import vip.ql.member.modular.user.entity.MemberUserExt;
import vip.ql.member.modular.user.mapper.MemberUserExtMapper;
import vip.ql.order.api.OrderApi;
import vip.ql.order.modular.manage.entity.ShopOrder;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.List;

/**
 * 会员等级服务实现
 *
 * @author lyq
 */
@Service
public class MemberLevelServiceImpl extends ServiceImpl<MemberLevelMapper, MemberLevel>
        implements MemberLevelService {

    @Resource
    private MemberUserExtMapper memberUserExtMapper;

    @Resource
    private OrderApi orderApi;

    @Resource
    private BizDepositBetMapper bizDepositBetMapper;

    @Override
    public Page<MemberLevel> page(MemberLevelPageParam param) {
        QueryWrapper<MemberLevel> wrapper = new QueryWrapper<MemberLevel>().checkSqlInjection();
        if (StrUtil.isNotBlank(param.getSearchKey())) {
            String key = param.getSearchKey().trim();
            wrapper.lambda().and(q -> q.like(MemberLevel::getLevelCode, key)
                    .or().like(MemberLevel::getLevelName, key));
        }
        if (StrUtil.isNotBlank(param.getStatus())) {
            wrapper.lambda().eq(MemberLevel::getStatus, param.getStatus());
        }
        wrapper.lambda().orderByAsc(MemberLevel::getLevelWeight).orderByAsc(MemberLevel::getSortCode);
        return this.page(CommonPageRequest.defaultPage(), wrapper);
    }

    @Override
    public List<MemberLevel> selector() {
        return this.list(new LambdaQueryWrapper<MemberLevel>()
                .eq(MemberLevel::getStatus, "ENABLE")
                .orderByAsc(MemberLevel::getLevelWeight)
                .orderByAsc(MemberLevel::getSortCode));
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void add(MemberLevelAddParam param) {
        MemberLevel entity = new MemberLevel();
        BeanUtil.copyProperties(param, entity);
        normalizeAndValidate(entity, null);
        this.save(entity);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void edit(MemberLevelEditParam param) {
        MemberLevel entity = queryEntity(param.getId());
        BeanUtil.copyProperties(param, entity);
        normalizeAndValidate(entity, entity.getId());
        this.updateById(entity);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void delete(List<MemberLevelIdParam> params) {
        for (MemberLevelIdParam param : params) {
            MemberLevel entity = queryEntity(param.getId());
            entity.setStatus("DISABLE");
            this.updateById(entity);
        }
    }

    @Override
    public MemberLevel detail(MemberLevelIdParam param) {
        return queryEntity(param.getId());
    }

    @Override
    public MemberLevel queryEntity(Serializable id) {
        MemberLevel entity = this.getById(id);
        if (ObjectUtil.isEmpty(entity)) {
            throw new CommonException("会员等级不存在，id值为：{}", id);
        }
        return entity;
    }

    @Override
    public MemberLevel getEnabledByCode(String levelCode) {
        if (StrUtil.isBlank(levelCode)) {
            return null;
        }
        return this.getOne(new LambdaQueryWrapper<MemberLevel>()
                .eq(MemberLevel::getLevelCode, levelCode.trim().toUpperCase())
                .eq(MemberLevel::getStatus, "ENABLE"), false);
    }

    @Override
    public BigDecimal getDiscountRate(String levelCode) {
        MemberLevel level = getEnabledByCode(levelCode);
        return level == null || level.getDiscountRate() == null ? new BigDecimal("100") : level.getDiscountRate();
    }

    /**
     * 按业绩重算等级：只升不降，匹配到的最高权重覆盖当前等级。
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public MemberLevel evaluateUserLevel(Long userId) {
        if (userId == null) {
            return null;
        }
        MemberUserExt ext = memberUserExtMapper.selectById(userId);
        if (ext == null) {
            return null;
        }
        List<ShopOrder> paidOrders = orderApi.listPaidOrdersByUserIds(List.of(userId));
        BigDecimal mallPerformance = paidOrders.stream()
                .map(ShopOrder::getPayAmount)
                .map(this::nvl)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal repurchaseAmount = paidOrders.stream()
                .filter(o -> !"Y".equals(o.getIsExperience()))
                .map(ShopOrder::getPayAmount)
                .map(this::nvl)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal investmentPerformance = bizDepositBetMapper.selectList(new LambdaQueryWrapper<BizDepositBet>()
                        .eq(BizDepositBet::getUserId, userId))
                .stream()
                .map(BizDepositBet::getBizProgress)
                .map(this::nvl)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        List<MemberLevel> matched = selector().stream()
                .filter(level -> investmentPerformance.compareTo(nvl(level.getInvestmentPerformance())) >= 0)
                .filter(level -> mallPerformance.compareTo(nvl(level.getMallPerformance())) >= 0)
                .filter(level -> repurchaseAmount.compareTo(nvl(level.getRepurchaseAmount())) >= 0)
                .toList();
        if (matched.isEmpty()) {
            return null;
        }
        MemberLevel target = matched.get(matched.size() - 1);
        MemberLevel current = getEnabledByCode(ext.getBenefitLevel());
        if (current == null || target.getLevelWeight() > current.getLevelWeight()) {
            // 只更新等级目标列，避免整行回写覆盖 C 端并发的钱包变动
            memberUserExtMapper.update(new MemberUserExt(), new LambdaUpdateWrapper<MemberUserExt>()
                    .eq(MemberUserExt::getId, userId)
                    .set(MemberUserExt::getBenefitLevel, target.getLevelCode()));
            return target;
        }
        return current;
    }

    /** 编码必须是 V+序号，且编码、序号都全局唯一。 */
    private void normalizeAndValidate(MemberLevel entity, Long excludeId) {
        entity.setLevelCode(entity.getLevelCode().trim().toUpperCase());
        if (!entity.getLevelCode().matches("V[1-9]\\d*")) {
            throw new CommonException("等级编码格式应为V加正整数，例如V1、V2");
        }
        int codeWeight = Integer.parseInt(entity.getLevelCode().substring(1));
        if (entity.getLevelWeight() == null || entity.getLevelWeight() != codeWeight) {
            throw new CommonException("等级序号须与等级编码一致，例如V3的等级序号应为3");
        }
        entity.setLevelName(entity.getLevelName().trim());
        entity.setStatus("DISABLE".equalsIgnoreCase(entity.getStatus()) ? "DISABLE" : "ENABLE");
        entity.setInvestmentPerformance(nvl(entity.getInvestmentPerformance()));
        entity.setMallPerformance(nvl(entity.getMallPerformance()));
        entity.setRepurchaseAmount(nvl(entity.getRepurchaseAmount()));
        entity.setSortCode(entity.getSortCode() == null ? entity.getLevelWeight() : entity.getSortCode());
        LambdaQueryWrapper<MemberLevel> codeQuery = new LambdaQueryWrapper<MemberLevel>()
                .eq(MemberLevel::getLevelCode, entity.getLevelCode());
        LambdaQueryWrapper<MemberLevel> weightQuery = new LambdaQueryWrapper<MemberLevel>()
                .eq(MemberLevel::getLevelWeight, entity.getLevelWeight());
        if (excludeId != null) {
            codeQuery.ne(MemberLevel::getId, excludeId);
            weightQuery.ne(MemberLevel::getId, excludeId);
        }
        if (this.count(codeQuery) > 0) {
            throw new CommonException("等级编码已存在：{}", entity.getLevelCode());
        }
        if (this.count(weightQuery) > 0) {
            throw new CommonException("等级序号已存在：{}", entity.getLevelWeight());
        }
    }

    private BigDecimal nvl(BigDecimal value) {
        return value == null ? BigDecimal.ZERO : value;
    }
}
