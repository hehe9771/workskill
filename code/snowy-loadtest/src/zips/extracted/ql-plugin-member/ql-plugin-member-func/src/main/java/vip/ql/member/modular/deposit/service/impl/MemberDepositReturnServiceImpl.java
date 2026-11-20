/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.member.modular.deposit.service.impl;

import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vip.ql.common.exception.CommonException;
import vip.ql.common.page.CommonPageRequest;
import vip.ql.member.modular.deposit.entity.MemberDepositBucket;
import vip.ql.member.modular.deposit.entity.MemberDepositReturn;
import vip.ql.member.modular.deposit.mapper.MemberDepositReturnMapper;
import vip.ql.member.modular.deposit.param.*;
import vip.ql.member.modular.deposit.service.MemberDepositBucketService;
import vip.ql.member.modular.deposit.service.MemberDepositReturnService;
import vip.ql.member.modular.user.entity.MemberClientUser;
import vip.ql.member.modular.user.mapper.MemberClientUserMapper;
import vip.ql.member.modular.user.support.MemberUserIdResolveSupport;
import vip.ql.shop.modular.product.entity.ShopProduct;
import vip.ql.shop.modular.product.mapper.ShopProductMapper;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 会员押金退还服务实现
 *
 * @author lyq
 */
@Service
public class MemberDepositReturnServiceImpl extends ServiceImpl<MemberDepositReturnMapper, MemberDepositReturn>
        implements MemberDepositReturnService {

    private static final String AUDIT_PENDING = "10";
    private static final String AUDIT_PASS = "20";
    private static final String AUDIT_REJECT = "30";

    @Resource
    private ShopProductMapper shopProductMapper;

    @Resource
    private MemberDepositBucketService memberDepositBucketService;

    @Resource
    private MemberUserIdResolveSupport memberUserIdResolveSupport;

    @Resource
    private MemberClientUserMapper memberClientUserMapper;

    @Override
    public Page<MemberDepositReturn> page(MemberDepositReturnPageParam pageParam) {
        QueryWrapper<MemberDepositReturn> queryWrapper = new QueryWrapper<MemberDepositReturn>().checkSqlInjection();
        if (ObjectUtil.isNotEmpty(pageParam.getUserId())) {
            queryWrapper.lambda().eq(MemberDepositReturn::getUserId,
                    memberUserIdResolveSupport.resolveForFilter(pageParam.getUserId()));
        }
        if (ObjectUtil.isNotEmpty(pageParam.getAuditStatus())) {
            queryWrapper.lambda().eq(MemberDepositReturn::getAuditStatus, pageParam.getAuditStatus());
        }
        queryWrapper.lambda().orderByDesc(MemberDepositReturn::getCreateTime);
        Page<MemberDepositReturn> page = this.page(CommonPageRequest.defaultPage(), queryWrapper);
        fillCid(page.getRecords());
        return page;
    }

    private void fillCid(List<MemberDepositReturn> records) {
        if (ObjectUtil.isEmpty(records)) {
            return;
        }
        List<Long> userIds = records.stream()
                .map(MemberDepositReturn::getUserId)
                .filter(ObjectUtil::isNotEmpty)
                .distinct()
                .collect(Collectors.toList());
        if (userIds.isEmpty()) {
            return;
        }
        Map<Long, Integer> cidMap = memberClientUserMapper.selectList(new LambdaQueryWrapper<MemberClientUser>()
                        .select(MemberClientUser::getId, MemberClientUser::getCid)
                        .in(MemberClientUser::getId, userIds))
                .stream()
                .filter(u -> u.getCid() != null)
                .collect(Collectors.toMap(MemberClientUser::getId, MemberClientUser::getCid, (a, b) -> a));
        records.forEach(row -> row.setCid(cidMap.get(row.getUserId())));
    }

    @Override
    public MemberDepositReturn detail(MemberDepositReturnIdParam idParam) {
        return this.queryEntity(idParam.getId());
    }

    /**
     * 申请退桶：商品必须带押金，退的数量不能超过持有桶数。
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public void apply(Long userId, MemberDepositReturnApplyParam applyParam) {
        ShopProduct product = shopProductMapper.selectById(applyParam.getProductId());
        if (ObjectUtil.isEmpty(product) || !"Y".equalsIgnoreCase(product.getDepositFlag())) {
            throw new CommonException("商品不是押金商品，productId值为：{}", applyParam.getProductId());
        }
        MemberDepositBucket bucket = memberDepositBucketService.getOne(new LambdaQueryWrapper<MemberDepositBucket>()
                .eq(MemberDepositBucket::getUserId, userId)
                .eq(MemberDepositBucket::getProductId, applyParam.getProductId()), false);
        int holdCount = ObjectUtil.isEmpty(bucket) ? 0 : ObjectUtil.defaultIfNull(bucket.getBucketCount(), 0);
        if (holdCount < applyParam.getReturnCount()) {
            throw new CommonException("退桶数量超过持有数量，当前持有：{}", holdCount);
        }
        BigDecimal unitAmount = ObjectUtil.defaultIfNull(product.getDepositAmount(), BigDecimal.ZERO);
        MemberDepositReturn entity = new MemberDepositReturn();
        entity.setUserId(userId);
        entity.setProductId(product.getId());
        entity.setProductName(product.getProductName());
        entity.setReturnCount(applyParam.getReturnCount());
        entity.setReturnAmount(unitAmount.multiply(BigDecimal.valueOf(applyParam.getReturnCount())));
        entity.setAuditStatus(AUDIT_PENDING);
        this.save(entity);
    }

    /**
     * 审核退桶：通过才从持有桶里减数量，驳回只改状态。
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public void audit(MemberDepositReturnAuditParam auditParam) {
        MemberDepositReturn entity = this.queryEntity(auditParam.getId());
        if (!AUDIT_PENDING.equals(entity.getAuditStatus())) {
            throw new CommonException("当前申请已审核，id值为：{}", entity.getId());
        }
        if (!AUDIT_PASS.equals(auditParam.getAuditStatus()) && !AUDIT_REJECT.equals(auditParam.getAuditStatus())) {
            throw new CommonException("审核状态无效：{}", auditParam.getAuditStatus());
        }
        entity.setAuditStatus(auditParam.getAuditStatus());
        entity.setAuditRemark(auditParam.getAuditRemark());
        entity.setAuditTime(new Date());
        this.updateById(entity);
        if (AUDIT_PASS.equals(auditParam.getAuditStatus())) {
            memberDepositBucketService.releaseOnAudit(entity.getUserId(), entity.getProductId(), entity.getReturnCount());
        }
    }

    @Override
    public MemberDepositReturn queryEntity(Serializable id) {
        MemberDepositReturn entity = this.getById(id);
        if (ObjectUtil.isEmpty(entity)) {
            throw new CommonException("退桶申请不存在，id值为：{}", id);
        }
        return entity;
    }
}
