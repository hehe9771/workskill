/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.member.modular.rechargefund.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import vip.ql.member.modular.rechargefund.entity.MemberRechargeFundLog;
import vip.ql.member.modular.rechargefund.param.MemberRechargeFundLogPageParam;

import java.math.BigDecimal;
import java.util.Collection;
import java.util.List;

/**
 * 会员充值金流水Service
 *
 * @author lyq
 */
public interface MemberRechargeFundLogService extends IService<MemberRechargeFundLog> {

    void appendLog(Long userId, String tenantId, Integer cid, String scene, BigDecimal amount,
                   BigDecimal afterRechargeCredit, String description, String remark, Long orderId,
                   String orderNo, String bizId);

    void appendLog(Long userId, String tenantId, Integer cid, String scene, BigDecimal amount,
                   BigDecimal afterRechargeCredit, String description, String remark, Long orderId,
                   String orderNo, String bizId, String payMethod);

    void appendLog(Long userId, String tenantId, Integer cid, String scene, BigDecimal amount,
                   BigDecimal afterRechargeCredit, String description, String remark, Long orderId,
                   String orderNo, String bizId, String payMethod, Long id);

    boolean exists(String scene, String bizId);

    /** 软删除指定场景和业务号的流水，拉起失败后不再出现在明细里。 */
    int voidByBizId(String scene, String bizId);

    /**
     * 复活已作废的流水：作废后同一 scene+bizId 再次冻结时改写这一行，不再插新行。
     *
     * @return 是否命中已作废的流水
     */
    boolean reviveVoided(Long userId, String tenantId, Integer cid, String scene, BigDecimal amount,
                         BigDecimal afterRechargeCredit, String description, String remark, Long orderId,
                         String orderNo, String bizId, String payMethod);

    List<MemberRechargeFundLog> listBySceneAndBizIds(String scene, Collection<String> bizIds);

    /** 按 scene+bizId 查一条未删除流水；代付单的冻结/消费腿可能记在代付人头上，调用方以此反查真实归属。 */
    MemberRechargeFundLog getBySceneAndBizId(String scene, String bizId);

    Page<MemberRechargeFundLog> clientPage(Long userId, MemberRechargeFundLogPageParam pageParam);

    Page<MemberRechargeFundLog> page(MemberRechargeFundLogPageParam pageParam);
}
