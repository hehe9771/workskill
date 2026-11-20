/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.biz.api;

import cn.hutool.json.JSONObject;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;

/**
 * 用户组Api
 *
 * @author yubaoshan
 **/
public interface BizGroupApi {

    /**
     * 获取用户组选择器
     *
     * @author yubaoshan
     * @date 2026/7/23 13:24
     */
    Page<JSONObject> groupSelector(String searchKey);
}
