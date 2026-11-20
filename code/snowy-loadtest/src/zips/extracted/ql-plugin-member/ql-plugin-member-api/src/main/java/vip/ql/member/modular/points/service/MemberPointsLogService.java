/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.member.modular.points.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import jakarta.servlet.http.HttpServletResponse;
import vip.ql.member.modular.points.entity.MemberPointsLog;
import vip.ql.member.modular.points.param.MemberPointsLogPageParam;
import vip.ql.member.modular.log.param.MemberLogCursorParam;
import vip.ql.member.modular.log.result.MemberLogCursorResult;

import java.io.IOException;

/**
 * 会员积分流水Service
 *
 * @author lyq
 */
public interface MemberPointsLogService extends IService<MemberPointsLog> {

    Page<MemberPointsLog> page(MemberPointsLogPageParam pageParam);

    void export(MemberPointsLogPageParam pageParam, HttpServletResponse response) throws IOException;

    Page<MemberPointsLog> clientPage(Long userId, MemberPointsLogPageParam pageParam);

    MemberLogCursorResult<MemberPointsLog> clientCursor(Long userId, MemberLogCursorParam cursorParam);

    void appendLog(Long userId, String tenantId, String scene, Integer pointsChange, Integer afterPoints,
                   String description, String remark, Long orderId, String orderNo);

    void appendLog(Long userId, String tenantId, String scene, Integer pointsChange, Integer afterPoints,
                   String description, String remark, Long orderId, String orderNo, String bizId);

    void appendLog(Long userId, String tenantId, String scene, Integer pointsChange, Integer afterPoints,
                   String description, String remark, Long orderId, String orderNo, String bizId, String payMethod);

    /** scene+bizId 已存在有效流水时返回 true；bizId 为空则始终 false */
    boolean existsBySceneAndBizId(String scene, String bizId);
}
