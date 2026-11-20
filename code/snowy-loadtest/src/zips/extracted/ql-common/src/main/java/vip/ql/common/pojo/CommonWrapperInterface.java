/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.common.pojo;

import cn.hutool.json.JSONObject;

/**
 * 通用包装接口
 *
 * @author xuyuxiang
 */
public interface CommonWrapperInterface<T> {

    /**
     * 执行包装
     *
     * @author xuyuxiang
     * @date 2026/8/6 17:18
     */
    JSONObject doWrap(T wrapperObject);
}
