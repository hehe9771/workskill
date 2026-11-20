/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.member.modular.voucher.service.impl;

import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;
import vip.ql.common.page.CommonPageRequest;
import vip.ql.member.modular.voucher.entity.MemberVoucherLog;
import vip.ql.member.modular.voucher.enums.MemberVoucherSceneEnum;
import vip.ql.member.modular.voucher.mapper.MemberVoucherLogMapper;
import vip.ql.member.modular.voucher.param.MemberVoucherLogPageParam;
import vip.ql.member.modular.voucher.service.MemberVoucherLogService;

import java.math.BigDecimal;
import java.util.Map;

/**
 * 会员抵扣券流水Service实现
 *
 * @author lyq
 */
@Service
public class MemberVoucherLogServiceImpl extends ServiceImpl<MemberVoucherLogMapper, MemberVoucherLog>
        implements MemberVoucherLogService {

    private static final String NOT_DELETE = "NOT_DELETE";

    @Override
    public void appendLog(Long userId, String tenantId, Integer cid, String scene, BigDecimal amount,
                          BigDecimal afterBalance, String description, String remark, Long orderId,
                          String orderNo, Long productId, Long refundId) {
        appendLog(userId, tenantId, cid, scene, amount, afterBalance, description, remark,
                orderId, orderNo, productId, refundId, null);
    }

    @Override
    public void appendLog(Long userId, String tenantId, Integer cid, String scene, BigDecimal amount,
                          BigDecimal afterBalance, String description, String remark, Long orderId,
                          String orderNo, Long productId, Long refundId, String payMethod) {
        this.save(buildLog(userId, tenantId, cid, scene, amount, afterBalance, description, remark,
                orderId, orderNo, productId, refundId, payMethod));
    }

    /** 同订单同商品已发过复购券则不再发。 */
    @Override
    public boolean existsGrant(Long orderId, Long productId) {
        if (orderId == null || productId == null) {
            return false;
        }
        return this.count(new LambdaQueryWrapper<MemberVoucherLog>()
                .eq(MemberVoucherLog::getOrderId, orderId)
                .eq(MemberVoucherLog::getProductId, productId)
                .eq(MemberVoucherLog::getScene, MemberVoucherSceneEnum.ORDER_GRANT.getValue())
                .eq(MemberVoucherLog::getDeleteFlag, NOT_DELETE)) > 0;
    }

    @Override
    public boolean existsOrderRefund(Long orderId) {
        if (orderId == null) {
            return false;
        }
        return this.count(new LambdaQueryWrapper<MemberVoucherLog>()
                .eq(MemberVoucherLog::getOrderId, orderId)
                .eq(MemberVoucherLog::getScene, MemberVoucherSceneEnum.ORDER_REFUND.getValue())
                .eq(MemberVoucherLog::getDeleteFlag, NOT_DELETE)) > 0;
    }

    @Override
    public boolean existsSceneForOrder(Long orderId, String scene) {
        if (orderId == null || cn.hutool.core.util.StrUtil.isBlank(scene)) {
            return false;
        }
        return this.count(new LambdaQueryWrapper<MemberVoucherLog>()
                .eq(MemberVoucherLog::getOrderId, orderId)
                .eq(MemberVoucherLog::getScene, scene)
                .eq(MemberVoucherLog::getDeleteFlag, NOT_DELETE)) > 0;
    }

    @Override
    public int voidSceneForOrder(Long orderId, String scene) {
        if (orderId == null || cn.hutool.core.util.StrUtil.isBlank(scene)) {
            return 0;
        }
        return this.getBaseMapper().update(null, new com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper<MemberVoucherLog>()
                .eq(MemberVoucherLog::getOrderId, orderId)
                .eq(MemberVoucherLog::getScene, scene)
                .eq(MemberVoucherLog::getDeleteFlag, NOT_DELETE)
                .set(MemberVoucherLog::getDeleteFlag, vip.ql.common.enums.CommonDeleteFlagEnum.DELETED.name()));
    }

    @Override
    public boolean existsRefundRestore(Long refundId) {
        if (refundId == null) {
            return false;
        }
        return this.count(new LambdaQueryWrapper<MemberVoucherLog>()
                .eq(MemberVoucherLog::getRefundId, refundId)
                .eq(MemberVoucherLog::getScene, MemberVoucherSceneEnum.ORDER_REFUND.getValue())
                .eq(MemberVoucherLog::getDeleteFlag, NOT_DELETE)) > 0;
    }

    /** 同退款单（可带商品）已扣回过则不再扣。 */
    @Override
    public boolean existsClawback(Long refundId, Long productId) {
        if (refundId == null) {
            return false;
        }
        LambdaQueryWrapper<MemberVoucherLog> wrapper = new LambdaQueryWrapper<MemberVoucherLog>()
                .eq(MemberVoucherLog::getRefundId, refundId)
                .eq(MemberVoucherLog::getScene, MemberVoucherSceneEnum.REFUND_CLAWBACK.getValue())
                .eq(MemberVoucherLog::getDeleteFlag, NOT_DELETE);
        if (productId != null) {
            wrapper.eq(MemberVoucherLog::getProductId, productId);
        }
        return this.count(wrapper) > 0;
    }

    @Override
    public Page<MemberVoucherLog> page(MemberVoucherLogPageParam pageParam) {
        MemberVoucherLogPageParam query = pageParam == null ? new MemberVoucherLogPageParam() : pageParam;
        return queryVoucherPage(query.getUserId(), query, false);
    }

    @Override
    public Page<MemberVoucherLog> clientPage(Long userId, MemberVoucherLogPageParam pageParam) {
        return queryVoucherPage(userId, pageParam, true);
    }

    private Page<MemberVoucherLog> queryVoucherPage(Long userId, MemberVoucherLogPageParam pageParam, boolean client) {
        MemberVoucherLogPageParam query = pageParam == null ? new MemberVoucherLogPageParam() : pageParam;
        QueryWrapper<MemberVoucherLog> queryWrapper = new QueryWrapper<MemberVoucherLog>().checkSqlInjection();
        if (userId != null) {
            queryWrapper.lambda().eq(MemberVoucherLog::getUserId, userId);
        }
        if (client) {
            queryWrapper.lambda().notIn(MemberVoucherLog::getScene,
                    MemberVoucherSceneEnum.ORDER_HOLD.getValue(),
                    MemberVoucherSceneEnum.ORDER_RELEASE.getValue());
        }
        if (ObjectUtil.isNotEmpty(query.getScene())) {
            queryWrapper.lambda().eq(MemberVoucherLog::getScene, query.getScene());
        }
        if ("income".equalsIgnoreCase(query.getFlowType())) {
            queryWrapper.lambda().gt(MemberVoucherLog::getAmount, BigDecimal.ZERO);
        } else if ("expense".equalsIgnoreCase(query.getFlowType())) {
            queryWrapper.lambda().lt(MemberVoucherLog::getAmount, BigDecimal.ZERO);
        }
        queryWrapper.lambda().orderByDesc(MemberVoucherLog::getCreateTime)
                .orderByDesc(MemberVoucherLog::getId);
        Page<MemberVoucherLog> page = this.page(CommonPageRequest.defaultPage(), queryWrapper);
        if (page.getRecords() != null) {
            for (MemberVoucherLog row : page.getRecords()) {
                row.setBeforeVoucherBalance(vip.ql.member.modular.log.support.AssetFlowSnapshot.before(
                        row.getAfterVoucherBalance(), row.getAmount()));
            }
        }
        return page;
    }

    @Override
    public BigDecimal sumGrantedAmount(Long orderId) {
        if (orderId == null) {
            return BigDecimal.ZERO;
        }
        QueryWrapper<MemberVoucherLog> wrapper = new QueryWrapper<>();
        wrapper.select("IFNULL(SUM(amount),0) AS totalAmount");
        wrapper.lambda()
                .eq(MemberVoucherLog::getOrderId, orderId)
                .eq(MemberVoucherLog::getScene, MemberVoucherSceneEnum.ORDER_GRANT.getValue())
                .eq(MemberVoucherLog::getDeleteFlag, NOT_DELETE);
        Map<String, Object> amountMap = this.getMap(wrapper);
        if (amountMap == null || amountMap.get("totalAmount") == null) {
            return BigDecimal.ZERO;
        }
        Object value = amountMap.get("totalAmount");
        if (value instanceof BigDecimal) {
            return (BigDecimal) value;
        }
        return new BigDecimal(value.toString());
    }

    MemberVoucherLog buildLog(Long userId, String tenantId, Integer cid, String scene, BigDecimal amount,
                              BigDecimal afterBalance, String description, String remark, Long orderId,
                              String orderNo, Long productId, Long refundId, String payMethod) {
        MemberVoucherLog log = new MemberVoucherLog();
        log.setUserId(userId);
        log.setTenantId(tenantId);
        log.setCid(cid == null ? 0 : cid);
        log.setScene(scene);
        log.setAmount(amount);
        log.setAfterVoucherBalance(afterBalance);
        log.setDescription(description);
        log.setRemark(remark);
        log.setOrderId(orderId);
        log.setOrderNo(orderNo);
        log.setProductId(productId);
        log.setRefundId(refundId);
        log.setPayMethod(payMethod);
        return log;
    }
}
