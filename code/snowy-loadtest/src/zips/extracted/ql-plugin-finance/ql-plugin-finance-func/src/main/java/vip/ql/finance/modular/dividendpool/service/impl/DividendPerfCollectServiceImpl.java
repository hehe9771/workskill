/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.dividendpool.service.impl;

import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.IdWorker;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vip.ql.biz.modular.investment.entity.BizRole;
import vip.ql.biz.modular.investment.mapper.BizRoleMapper;
import vip.ql.finance.modular.dividendpool.entity.FinanceDividendPerfDetail;
import vip.ql.finance.modular.dividendpool.mapper.FinanceDividendPerfDetailMapper;
import vip.ql.finance.modular.dividendpool.service.DividendPerfCollectService;
import vip.ql.member.modular.referrer.entity.MemberReferrer;
import vip.ql.member.modular.referrer.mapper.MemberReferrerMapper;
import vip.ql.order.modular.manage.entity.ShopOrder;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * Dividend业绩Collect服务实现
 *
 * @author lyq
 */
@Slf4j
@Service
public class DividendPerfCollectServiceImpl implements DividendPerfCollectService {

    private static final Long SHAREHOLDER_TYPE_ID = 2067200100000000001L;
    private static final Long COFOUNDER_TYPE_ID = 2067200100000000002L;
    private static final int MAX_UPLINE_DEPTH = 10000;

    @Resource
    private FinanceDividendPerfDetailMapper perfDetailMapper;
    @Resource
    private BizRoleMapper bizRoleMapper;
    @Resource
    private MemberReferrerMapper memberReferrerMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void collectOrderReceipt(ShopOrder order) {
        collectOrderReceipt(order, null);
    }

    /**
     * 确认收货后把订单实付归集到股东/联创分红业绩。
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void collectOrderReceipt(ShopOrder order, Date statTime) {
        // 触发时机仍要求已收货；仅统计归属日可按 time_basis 覆盖为支付/创建日
        if (order == null || order.getUserId() == null || order.getReceiptTime() == null) {
            return;
        }
        BigDecimal amount = ObjectUtil.defaultIfNull(order.getPayAmount(), BigDecimal.ZERO);
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            return;
        }
        Date effectiveStatTime = ObjectUtil.defaultIfNull(statTime, order.getReceiptTime());
        String periodMonth = DateUtil.format(effectiveStatTime, "yyyy-MM");
        collectForBuyer(periodMonth, order.getUserId(), amount, effectiveStatTime,
                "shop_order", order.getId());
    }

    /**
     * 招商角色激活后按实收归集直推/团队分红业绩。
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void collectBizRole(BizRole role) {
        if (role == null || !"active".equalsIgnoreCase(role.getStatus())) {
            return;
        }
        if ("user_gift".equalsIgnoreCase(role.getBizNature())
                || "user_purchase".equalsIgnoreCase(role.getBizNature())) {
            // 赠送/自购不进分红业绩
            return;
        }
        BigDecimal amount = ObjectUtil.defaultIfNull(role.getReceivedAmount(), BigDecimal.ZERO);
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            return;
        }
        Date statTime = role.getCreateTime() != null ? role.getCreateTime() : new Date();
        String periodMonth = DateUtil.format(statTime, "yyyy-MM");
        collectBizForUser(periodMonth, role.getUserId() == null ? null : role.getUserId(), amount, statTime, role.getId() == null ? null : role.getId());
        collectBizDirectFromReferrerRole(periodMonth, role, amount, statTime);
    }

    private void collectBizForUser(String periodMonth, Long userId, BigDecimal amount, Date statTime, Long sourceId) {
        Long directParentUserId = resolveParentUserId(userId);
        if (directParentUserId != null) {
            for (BizRole role : findActiveRolesByUser(directParentUserId)) {
                String poolType = poolTypeByTypeId(role.getTypeId());
                if (poolType != null) {
                    insertDetail(periodMonth, poolType, role, "biz_direct", "biz_role", sourceId, amount, statTime, "直推招商");
                }
            }
        }
        for (Long ancestorUserId : listUplineUserIds(userId)) {
            for (BizRole role : findActiveRolesByUser(ancestorUserId)) {
                String poolType = poolTypeByTypeId(role.getTypeId());
                if (poolType != null) {
                    insertDetail(periodMonth, poolType, role, "biz_team", "biz_role", sourceId, amount, statTime, "团队招商");
                }
            }
        }
    }

    private void collectForBuyer(String periodMonth, Long buyerUserId, BigDecimal amount, Date statTime,
                                 String sourceType, Long sourceId) {
        Long directParentUserId = resolveParentUserId(buyerUserId);
        if (directParentUserId != null) {
            recordDirect(periodMonth, directParentUserId, amount, statTime, sourceType, sourceId);
        }
        for (Long ancestorUserId : listUplineUserIds(buyerUserId)) {
            recordTeam(periodMonth, ancestorUserId, amount, statTime, sourceType, sourceId);
        }
    }

    private void collectBizDirectFromReferrerRole(String periodMonth, BizRole newRole, BigDecimal amount, Date statTime) {
        if (newRole.getReferrerRoleId() == null) {
            return;
        }
        BizRole referrerRole = bizRoleMapper.selectById(newRole.getReferrerRoleId());
        if (referrerRole == null || !"active".equalsIgnoreCase(referrerRole.getStatus())) {
            return;
        }
        String poolType = poolTypeByTypeId(referrerRole.getTypeId());
        if (poolType == null) {
            return;
        }
        insertDetail(periodMonth, poolType, referrerRole, "biz_direct", "biz_role", newRole.getId() == null ? null : newRole.getId(), amount, statTime,
                "直推招商-" + newRole.getUserName());
    }

    private void recordDirect(String periodMonth, Long parentUserId, BigDecimal amount, Date statTime,
                              String sourceType, Long sourceId) {
        for (BizRole role : findActiveRolesByUser(parentUserId)) {
            String poolType = poolTypeByTypeId(role.getTypeId());
            if (poolType == null) {
                continue;
            }
            insertDetail(periodMonth, poolType, role, "order_direct", sourceType, sourceId, amount, statTime, "直推订单");
        }
    }

    private void recordTeam(String periodMonth, Long ancestorUserId, BigDecimal amount, Date statTime,
                          String sourceType, Long sourceId) {
        for (BizRole role : findActiveRolesByUser(ancestorUserId)) {
            String poolType = poolTypeByTypeId(role.getTypeId());
            if (poolType == null) {
                continue;
            }
            String perfType = "shop_order".equals(sourceType) ? "order_team" : "biz_team";
            insertDetail(periodMonth, poolType, role, perfType, sourceType, sourceId, amount, statTime, "团队业绩");
        }
    }

    private void insertDetail(String periodMonth, String poolType, BizRole role, String perfType, String sourceType,
                              Long sourceId, BigDecimal amount, Date statTime, String remark) {
        FinanceDividendPerfDetail detail = new FinanceDividendPerfDetail();
        detail.setId(IdWorker.getId());
        detail.setTenantId("-1");
        detail.setPeriodMonth(periodMonth);
        detail.setPoolType(poolType);
        detail.setRoleId(role.getId() == null ? null : role.getId());
        detail.setUserId(role.getUserId() == null ? null : role.getUserId());
        detail.setPerfType(perfType);
        detail.setSourceType(sourceType);
        detail.setSourceId(sourceId);
        detail.setAmount(amount);
        detail.setStatTime(statTime);
        detail.setRemark(remark);
        try {
            perfDetailMapper.insert(detail);
        } catch (DuplicateKeyException ex) {
            log.debug("分红业绩明细已存在 sourceType={} sourceId={} roleId={} perfType={}",
                    sourceType, sourceId, role.getId(), perfType);
        }
    }

    private List<BizRole> findActiveRolesByUser(Long userId) {
        if (userId == null) {
            return List.of();
        }
        return bizRoleMapper.selectList(new LambdaQueryWrapper<BizRole>()
                .eq(BizRole::getUserId, userId)
                .eq(BizRole::getStatus, "active")
                .in(BizRole::getTypeId, SHAREHOLDER_TYPE_ID, COFOUNDER_TYPE_ID));
    }

    private Long resolveParentUserId(Long userId) {
        MemberReferrer referrer = memberReferrerMapper.selectOne(new LambdaQueryWrapper<MemberReferrer>()
                .eq(MemberReferrer::getUserId, userId)
                .last("LIMIT 1"));
        return referrer == null ? null : referrer.getParentUserId();
    }

    private List<Long> listUplineUserIds(Long userId) {
        Set<Long> upline = new LinkedHashSet<>();
        Long current = userId;
        for (int depth = 0; depth < MAX_UPLINE_DEPTH; depth++) {
            Long parent = resolveParentUserId(current);
            if (parent == null) {
                break;
            }
            upline.add(parent);
            current = parent;
        }
        return new ArrayList<>(upline);
    }

    private String poolTypeByTypeId(Long typeId) {
        if (SHAREHOLDER_TYPE_ID.equals(typeId)) {
            return "shareholder";
        }
        if (COFOUNDER_TYPE_ID.equals(typeId)) {
            return "cofounder";
        }
        return null;
    }
}
