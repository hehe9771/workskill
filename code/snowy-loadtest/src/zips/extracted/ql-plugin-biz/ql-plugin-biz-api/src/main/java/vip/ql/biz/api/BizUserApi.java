/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.biz.api;

import cn.hutool.json.JSONObject;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;

/**
 * 用户Api
 *
 * @author yubaoshan
 **/
public interface BizUserApi {

    /**
     * 获取用户选择器
     *
     * @author yubaoshan
     * @date 2026/6/19 13:42
     */
    Page<JSONObject> userSelector(String orgId, String searchKey);
}
