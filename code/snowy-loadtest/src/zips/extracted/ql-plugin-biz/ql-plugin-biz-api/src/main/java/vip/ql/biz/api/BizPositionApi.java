/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.biz.api;

import cn.hutool.json.JSONObject;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;

/**
 * 职位API
 *
 * @author xuyuxiang
 **/
public interface BizPositionApi {

    /**
     * 获取职位选择器
     *
     * @author xuyuxiang
     * @date 2026/7/12 9:36
     **/
    Page<JSONObject> positionSelector(String orgId, String searchKey);
}
