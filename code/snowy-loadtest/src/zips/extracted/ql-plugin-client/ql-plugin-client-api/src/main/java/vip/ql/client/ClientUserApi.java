/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.client;

import cn.hutool.json.JSONObject;

import java.util.List;

/**
 * 用户Api
 *
 * @author xuyuxiang
 **/
public interface ClientUserApi {

    /**
     * 根据用户id获取用户对象，没有则返回null
     *
     * @author xuyuxiang
     * @date 2026/8/27 18:18
     **/
    JSONObject getUserByIdWithoutException(String userId);

    /**
     * 根据用户id获取用户对象列表，没有的则为空，都没有则返回空集合
     *
     * @author xuyuxiang
     * @date 2026/6/2 9:45
     **/
    List<JSONObject> getUserListByIdListWithoutException(List<String> userIdList);

    /**
     * 根据用户id获取用户对象，没有则抛出异常
     *
     * @author xuyuxiang
     * @date 2026/8/4 9:30
     **/
    JSONObject getUserByIdWithException(String userId);

    /**
     * 根据用户id获取用户对象列表，只要有一个没有则抛出异常
     *
     * @author xuyuxiang
     * @date 2026/7/8 13:42
     **/
    List<JSONObject> getUserListByIdWithException(List<String> userIdList);

    /**
     * 获取用户列表（排除当前用户）
     *
     * @author chengchuanyao
     * @date 2026/8/3 13:45
     */
    List<JSONObject> listUserWithoutCurrent();

    /**
     * 获取用户扩展信息，没有则创建
     *
     * @author xuyuxiang
     * @date 2026/6/27 12:51
     **/
    JSONObject getOrCreateClientUserExt(String userId);

    /**
     * C端用户选择器，返回id和name列表
     *
     * @author yubaoshan
     * @date 2026/8/15 16:27
     **/
    List<JSONObject> userSelector(String searchKey);
}
