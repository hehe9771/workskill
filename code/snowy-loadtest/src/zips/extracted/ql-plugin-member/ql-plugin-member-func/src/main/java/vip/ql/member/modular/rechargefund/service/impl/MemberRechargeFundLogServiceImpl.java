/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.member.modular.rechargefund.service.impl;

import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;
import vip.ql.common.page.CommonPageRequest;
import vip.ql.member.modular.rechargefund.entity.MemberRechargeFundLog;
import vip.ql.member.modular.rechargefund.enums.MemberRechargeFundSceneEnum;
import vip.ql.member.modular.rechargefund.mapper.MemberRechargeFundLogMapper;
import vip.ql.member.modular.rechargefund.param.MemberRechargeFundLogPageParam;
import vip.ql.member.modular.rechargefund.service.MemberRechargeFundLogService;

import java.math.BigDecimal;
import java.util.Collection;
import java.util.List;

/**
 * 会员充值金流水Service实现
 *
 * @author lyq
 */
@Service
public class MemberRechargeFundLogServiceImpl extends ServiceImpl<MemberRechargeFundLogMapper, MemberRechargeFundLog>
        implements MemberRechargeFundLogService {

    private static final String NOT_DELETE = "NOT_DELETE";

    @Override
    public void appendLog(Long userId, String tenantId, Integer cid, String scene, BigDecimal amount,
                          BigDecimal afterRechargeCredit, String description, String remark, Long orderId,
                          String orderNo, String bizId) {
        appendLog(userId, tenantId, cid, scene, amount, afterRechargeCredit, description, remark,
                orderId, orderNo, bizId, null);
    }

    @Override
    public void appendLog(Long userId, String tenantId, Integer cid, String scene, BigDecimal amount,
                          BigDecimal afterRechargeCredit, String description, String remark, Long orderId,
                          String orderNo, String bizId, String payMethod) {
        appendLog(userId, tenantId, cid, scene, amount, afterRechargeCredit, description, remark,
                orderId, orderNo, bizId, payMethod, null);
    }

    @Override
    public void appendLog(Long userId, String tenantId, Integer cid, String scene, BigDecimal amount,
                          BigDecimal afterRechargeCredit, String description, String remark, Long orderId,
                          String orderNo, String bizId, String payMethod, Long id) {
        this.save(buildLog(userId, tenantId, cid, scene, amount, afterRechargeCredit, description, remark,
                orderId, orderNo, bizId, payMethod, id));
    }

    /** scene+bizId 已存在则充值金不再加减。bizId 为空不记幂等。 */
    @Override
    public boolean exists(String scene, String bizId) {
        if (StrUtil.hasBlank(scene, bizId)) {
            return false;
        }
        return this.count(new LambdaQueryWrapper<MemberRechargeFundLog>()
                .eq(MemberRechargeFundLog::getScene, scene)
                .eq(MemberRechargeFundLog::getBizId, bizId)
                .eq(MemberRechargeFundLog::getDeleteFlag, NOT_DELETE)) > 0;
    }

    @Override
    public int voidByBizId(String scene, String bizId) {
        if (StrUtil.hasBlank(scene, bizId)) {
            return 0;
        }
        return this.getBaseMapper().update(null, new LambdaUpdateWrapper<MemberRechargeFundLog>()
                .eq(MemberRechargeFundLog::getScene, scene)
                .eq(MemberRechargeFundLog::getBizId, bizId)
                .eq(MemberRechargeFundLog::getDeleteFlag, NOT_DELETE)
                .set(MemberRechargeFundLog::getDeleteFlag, "DELETED"));
    }

    @Override
    public boolean reviveVoided(Long userId, String tenantId, Integer cid, String scene, BigDecimal amount,
                               BigDecimal afterRechargeCredit, String description, String remark, Long orderId,
                               String orderNo, String bizId, String payMethod) {
        if (StrUtil.hasBlank(scene, bizId)) {
            return false;
        }
        return this.getBaseMapper().reviveVoided(userId, tenantId, cid, scene, amount, afterRechargeCredit,
                description, remark, orderId, orderNo, bizId, payMethod) > 0;
    }

    @Override
    public List<MemberRechargeFundLog> listBySceneAndBizIds(String scene, Collection<String> bizIds) {
        if (StrUtil.isBlank(scene) || ObjectUtil.isEmpty(bizIds)) {
            return List.of();
        }
        return this.list(new LambdaQueryWrapper<MemberRechargeFundLog>()
                .select(MemberRechargeFundLog::getBizId, MemberRechargeFundLog::getUserId)
                .eq(MemberRechargeFundLog::getScene, scene)
                .in(MemberRechargeFundLog::getBizId, bizIds)
                .eq(MemberRechargeFundLog::getDeleteFlag, NOT_DELETE));
    }

    @Override
    public MemberRechargeFundLog getBySceneAndBizId(String scene, String bizId) {
        if (StrUtil.hasBlank(scene, bizId)) {
            return null;
        }
        return this.getOne(new LambdaQueryWrapper<MemberRechargeFundLog>()
                .select(MemberRechargeFundLog::getId, MemberRechargeFundLog::getUserId,
                        MemberRechargeFundLog::getAmount, MemberRechargeFundLog::getScene,
                        MemberRechargeFundLog::getBizId)
                .eq(MemberRechargeFundLog::getScene, scene)
                .eq(MemberRechargeFundLog::getBizId, bizId)
                .eq(MemberRechargeFundLog::getDeleteFlag, NOT_DELETE)
                .last("LIMIT 1"), false);
    }

    @Override
    public Page<MemberRechargeFundLog> page(MemberRechargeFundLogPageParam pageParam) {
        MemberRechargeFundLogPageParam query = pageParam == null ? new MemberRechargeFundLogPageParam() : pageParam;
        return queryRechargePage(query.getUserId(), query, false);
    }

    @Override
    public Page<MemberRechargeFundLog> clientPage(Long userId, MemberRechargeFundLogPageParam pageParam) {
        return queryRechargePage(userId, pageParam, true);
    }

    private Page<MemberRechargeFundLog> queryRechargePage(Long userId, MemberRechargeFundLogPageParam pageParam, boolean client) {
        QueryWrapper<MemberRechargeFundLog> queryWrapper = new QueryWrapper<MemberRechargeFundLog>().checkSqlInjection();
        if (userId != null) {
            queryWrapper.lambda().eq(MemberRechargeFundLog::getUserId, userId);
        }
        if (client) {
            queryWrapper.lambda().notIn(MemberRechargeFundLog::getScene,
                    MemberRechargeFundSceneEnum.ORDER_RELEASE.getValue());
        }
        if (pageParam != null && ObjectUtil.isNotEmpty(pageParam.getFlowType())) {
            if ("income".equalsIgnoreCase(pageParam.getFlowType())) {
                queryWrapper.lambda().gt(MemberRechargeFundLog::getAmount, BigDecimal.ZERO);
            } else if ("expense".equalsIgnoreCase(pageParam.getFlowType())) {
                queryWrapper.lambda().lt(MemberRechargeFundLog::getAmount, BigDecimal.ZERO);
            }
        }
        queryWrapper.lambda().orderByDesc(MemberRechargeFundLog::getCreateTime)
                .orderByDesc(MemberRechargeFundLog::getId);
        Page<MemberRechargeFundLog> page = this.page(CommonPageRequest.defaultPage(), queryWrapper);
        if (page.getRecords() != null) {
            for (MemberRechargeFundLog row : page.getRecords()) {
                row.setBeforeRechargeCredit(vip.ql.member.modular.log.support.AssetFlowSnapshot.before(
                        row.getAfterRechargeCredit(), row.getAmount()));
            }
        }
        return page;
    }

    MemberRechargeFundLog buildLog(Long userId, String tenantId, Integer cid, String scene, BigDecimal amount,
                                   BigDecimal afterRechargeCredit, String description, String remark, Long orderId,
                                   String orderNo, String bizId, String payMethod, Long id) {
        MemberRechargeFundLog log = new MemberRechargeFundLog();
        log.setId(id);
        log.setUserId(userId);
        log.setTenantId(tenantId);
        log.setCid(cid == null ? 0 : cid);
        log.setScene(scene);
        log.setAmount(amount);
        log.setAfterRechargeCredit(afterRechargeCredit);
        log.setDescription(description);
        log.setRemark(remark);
        log.setOrderId(orderId);
        log.setOrderNo(orderNo);
        log.setBizId(bizId);
        log.setPayMethod(payMethod);
        return log;
    }
}
