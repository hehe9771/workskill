/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.web.core.handler;

import cn.hutool.core.util.ObjectUtil;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import vip.ql.common.exception.CommonException;
import vip.ql.common.pojo.CommonResult;

import jakarta.servlet.http.HttpServletRequest;

/**
 * 错误页 JSON 出口。浏览器访问未知路径时，GlobalErrorViewHandler 转发到这里，
 * 避免再出现 Spring 默认的 Whitelabel 页面。
 *
 * @author xuyuxiang
 **/
@Slf4j
@RestController
public class GlobalErrorViewController {

    /**
     * Error 页面视图，直接响应 JSON
     *
     * @author xuyuxiang
     * @date 2026/7/31 9:54
     **/
    @RequestMapping("/errorView")
    public CommonResult<String> globalError(HttpServletRequest request) {
        // 默认按 404 处理，有异常模型再覆盖
        CommonResult<String> commonResult = new CommonResult<>(404, "路径不存在", null);
        Object model = request.getAttribute("model");
        if(ObjectUtil.isNotEmpty(model)) {
            if(model instanceof Exception){
                // 业务异常按 CommonException 的 code/msg 返回
                if(model instanceof CommonException) {
                    JSONObject errorObj = JSONUtil.parseObj(model);
                    Integer code = errorObj.getInt("code");
                    String msg = errorObj.getStr("msg");
                    if(ObjectUtil.isAllNotEmpty(code, msg)) {
                        commonResult.setCode(code).setMsg(msg);
                    } else if(ObjectUtil.isNotEmpty(msg)) {
                        commonResult = CommonResult.error(msg);
                    } else {
                        commonResult = CommonResult.error();
                    }
                } else {
                    // 未知异常只给通用错误，详情打日志
                    commonResult = CommonResult.error();
                    log.error(">>> 服务器未知异常，具体信息：", (Exception) model);
                }
            }
        }
        return commonResult;
    }
}
