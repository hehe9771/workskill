/**
 * 青蓝集团3.0系统开发 **/
/*
 * Compatibility shim for closed-source flw-core-framework which still
 * references vip.xiaonuo.common.exception.CommonException after the
 * common module was relocated to vip.ql.common.
 */
package vip.xiaonuo.common.exception;

/**
 * 兼容旧包名的通用异常（委托至 {@link vip.ql.common.exception.CommonException}）。
 * <p>
 * 供 {@code ql-plugin-flw-core-framework} 等仍使用 {@code vip.xiaonuo.common}
 * 的二进制依赖加载；业务代码请使用 {@code vip.ql.common.exception.CommonException}。
 *
 * @author lyq
 */
public class CommonException extends vip.ql.common.exception.CommonException {

    public CommonException() {
        super();
    }

    public CommonException(String msg, Object... arguments) {
        super(msg, arguments);
    }

    public CommonException(Integer code, String msg, Object... arguments) {
        super(code, msg, arguments);
    }
}
