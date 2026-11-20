/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.common.consts;

/**
 * @author : dongxiayu
 * @classname : AppConstant
 * @description : 应用静态常量
 */
public class AppConstant {

    /**
     * 团队名称
     */
    public static final String TEAM_NAME = "xiaonuo tech team";

    /**
     * 团队邮箱
     */
    public static final String TEAM_EMAIL = "administrator@xiaonuo.vip";

    /** 应用启动信息常量 **/
    public static final String APP_START_INFO =
            "\n"+
            "==============================================================\n"+
            "\tApp:\t{}\n"+
            "\tState:\tapp is running\n"+
            "\tPID:\t{}\n"+
            "\tDate:\tstarted at {}\n"+
            "\tAuth:\t"+TEAM_NAME+"\n"+
            "\tEmail:\t"+TEAM_EMAIL+"\n"+
            "\tURLs:\thttp://{}:{}{}\n"+
            "==============================================================";

    /**
     * TraceId Key
     */
    public static final String TRACE_ID_STRING = "traceId";

    /**
     * 服务间 Feign 内部令牌请求头
     */
    public static final String INNER_FEIGN_TOKEN_HEADER = "X-QL-Inner-Token";

}
