/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.signin.core.handler;

import cn.dev33.satoken.exception.NotLoginException;
import org.junit.jupiter.api.Test;
import vip.ql.common.exception.CommonException;
import vip.ql.common.pojo.CommonResult;

import static org.junit.jupiter.api.Assertions.assertEquals;

class GlobalExceptionUtilTest {

    @Test
    void mapsMissingSignInChanceToBusinessMessage() {
        CommonResult<String> result = GlobalExceptionUtil.getCommonResult(
                new CommonException("暂无可用签到机会"));
        assertEquals(400, result.getCode());
        assertEquals("暂无可用签到机会", result.getMsg());
    }

    @Test
    void mapsNotLoginToUnauthorizedMessage() {
        CommonResult<String> result = GlobalExceptionUtil.getCommonResult(
                NotLoginException.newInstance("C", NotLoginException.NOT_TOKEN, "", ""));
        assertEquals(401, result.getCode());
        assertEquals("没有登录", result.getMsg());
    }

    @Test
    void handlerPutsBusinessMessageInBody() {
        Object body = new GlobalExceptionHandler()
                .handleException(new CommonException("暂无可用签到机会"))
                .getBody();
        CommonResult<?> result = (CommonResult<?>) body;
        assertEquals("暂无可用签到机会", result.getMsg());
    }
}
