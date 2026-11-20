/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.biz.api;

import cn.hutool.json.JSONObject;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;

import java.util.List;

/**
 * 机构API
 *
 * @author yubaoshan
 **/
public interface BizOrgApi {

    /**
     * 获取组织树选择器（懒加载）
     *
     * @author yubaoshan
     * @date 2026/6/14 13:30
     **/
    List<JSONObject> orgTreeSelector(String parentId, String searchKey);

    /**
     * 获取组织列表选择器
     *
     * @author yubaoshan
     * @date 2026/7/5 17:42
     **/
    Page<JSONObject> orgListSelector(String parentId, String searchKey);
}
