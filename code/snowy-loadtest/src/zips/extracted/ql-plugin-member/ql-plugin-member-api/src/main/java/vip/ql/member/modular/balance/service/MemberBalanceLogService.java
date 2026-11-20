/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.member.modular.balance.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import jakarta.servlet.http.HttpServletResponse;
import vip.ql.member.modular.balance.entity.MemberBalanceLog;
import vip.ql.member.modular.balance.param.MemberBalanceLogPageParam;
import vip.ql.member.modular.log.param.MemberLogCursorParam;
import vip.ql.member.modular.log.result.MemberLogCursorResult;

import java.io.IOException;
import java.math.BigDecimal;

/**
 * 会员余额流水Service
 *
 * @author lyq
 */
public interface MemberBalanceLogService extends IService<MemberBalanceLog> {

    Page<MemberBalanceLog> page(MemberBalanceLogPageParam pageParam);

    void export(MemberBalanceLogPageParam pageParam, HttpServletResponse response) throws IOException;

    Page<MemberBalanceLog> clientPage(Long userId, MemberBalanceLogPageParam pageParam);

    MemberLogCursorResult<MemberBalanceLog> clientCursor(Long userId, MemberLogCursorParam cursorParam);

    void appendLog(Long userId, String tenantId, String scene, BigDecimal amount, BigDecimal afterBalance,
                   String description, String remark, Long orderId, String orderNo);

    void appendLog(Long userId, String tenantId, String scene, BigDecimal amount, BigDecimal afterBalance,
                   String description, String remark, Long orderId, String orderNo, Long signPackageId);

    void appendLog(Long userId, String tenantId, String scene, BigDecimal amount, BigDecimal afterBalance,
                   String description, String remark, Long orderId, String orderNo, Long signPackageId, String bizId);

    void appendLog(Long userId, String tenantId, String scene, BigDecimal amount, BigDecimal afterBalance,
                   String description, String remark, Long orderId, String orderNo, String bizId);

    boolean exists(String scene, String bizId);

    /** 未删除的 scene+bizId 流水，含持有人和金额。没有则返回 null。 */
    MemberBalanceLog findActive(String scene, String bizId);

    boolean exists(Long userId, String scene, String bizId);

    /** 软删除指定场景和业务号的流水，拉起失败后不再出现在明细里。 */
    int voidByBizId(String scene, String bizId);

    /**
     * 复活已作废的流水：作废后同一 user_id+scene+biz_id 再次冻结时改写这一行，不再插新行。
     *
     * @return 是否命中已作废的流水
     */
    boolean reviveVoidedLog(Long userId, String tenantId, String scene, BigDecimal amount, BigDecimal afterBalance,
                            String description, String remark, Long orderId, String orderNo, String bizId);

}
