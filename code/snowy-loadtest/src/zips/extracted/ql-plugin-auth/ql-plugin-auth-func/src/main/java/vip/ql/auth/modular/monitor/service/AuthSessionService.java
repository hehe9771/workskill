/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.auth.modular.monitor.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import vip.ql.auth.modular.monitor.param.AuthExitSessionParam;
import vip.ql.auth.modular.monitor.param.AuthExitTokenParam;
import vip.ql.auth.modular.monitor.param.AuthSessionPageParam;
import vip.ql.auth.modular.monitor.result.AuthSessionAnalysisResult;
import vip.ql.auth.modular.monitor.result.AuthSessionPageResult;

import java.util.List;

/**
 * 会话治理Service接口
 *
 * @author xuyuxiang
 **/
public interface AuthSessionService {

    /**
     * 会话统计
     *
     * @author xuyuxiang
     * @date 2026/6/5 12:00
     **/
    AuthSessionAnalysisResult analysis();

    /**
     * 查询B端会话
     *
     * @author xuyuxiang
     * @date 2026/7/10 18:36
     */
    Page<AuthSessionPageResult> pageForB(AuthSessionPageParam authSessionPageParam);

    /**
     * 查询C端会话
     *
     * @author xuyuxiang
     * @date 2026/6/26 14:36
     */
    Page<AuthSessionPageResult> pageForC(AuthSessionPageParam authSessionPageParam);

    /**
     * 强退B端会话
     *
     * @author xuyuxiang
     * @date 2026/6/28 11:48
     */
    void exitSessionForB(List<AuthExitSessionParam> authExitSessionParamList);

    /**
     * 强退C端会话
     *
     * @author xuyuxiang
     * @date 2026/7/30 17:42
     */
    void exitSessionForC(List<AuthExitSessionParam> authExitSessionParamList);

    /**
     * 强退B端token
     *
     * @author xuyuxiang
     * @date 2026/7/3 11:45
     */
    void exitTokenForB(List<AuthExitTokenParam> authExitTokenParamList);

    /**
     * 强退C端token
     *
     * @author xuyuxiang
     * @date 2026/6/17 14:36
     */
    void exitTokenForC(List<AuthExitTokenParam> authExitTokenParamList);
}
