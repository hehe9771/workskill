/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.biz.modular.group.service;

import cn.hutool.json.JSONObject;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import vip.ql.biz.modular.group.entity.BizGroup;
import vip.ql.biz.modular.group.param.*;
import vip.ql.biz.modular.org.param.BizOrgSelectorTreeParam;
import vip.ql.biz.modular.user.entity.BizUser;

import java.util.List;

/**
 * 用户组Service接口
 *
 * @author yubaoshan
 **/
public interface BizGroupService extends IService<BizGroup> {

    /**
     * 获取用户组分页
     *
     * @author yubaoshan
     * @date 2026/6/16 16:12
     */
    Page<BizGroup> page(BizGroupPageParam bizGroupPageParam);

    /**
     * 添加用户组
     *
     * @author yubaoshan
     * @date 2026/8/6 15:27
     */
    void add(BizGroupAddParam bizGroupAddParam);

    /**
     * 编辑用户组
     *
     * @author yubaoshan
     * @date 2026/8/10 17:45
     */
    void edit(BizGroupEditParam bizGroupEditParam);

    /**
     * 删除用户组
     *
     * @author yubaoshan
     * @date 2026/6/7 14:24
     */
    void delete(List<BizGroupIdParam> bizGroupIdParamList);

    /**
     * 获取用户组详情
     *
     * @author yubaoshan
     * @date 2026/7/2 10:54
     */
    BizGroup detail(BizGroupIdParam bizGroupIdParam);

    /**
     * 获取用户组详情
     *
     * @author yubaoshan
     * @date 2026/7/1 12:42
     **/
    BizGroup queryEntity(String id);

    /**
     * 获取用户组下的用户
     *
     * @author yubaoshan
     * @date 2026/6/22 13:51
     */
    List<String> ownUser(BizGroupIdParam sysGroupIdParam);

    /**
     * 获取机构树选择器（懒加载）
     *
     * @author xuyuxiang
     * @date 2026/7/26 12:27
     */
    List<JSONObject> orgTreeSelector(BizOrgSelectorTreeParam bizOrgSelectorTreeParam);

    /**
     * 获取用户选择器
     *
     * @author yubaoshan
     * @date 2026/7/13 18:24
     */
    Page<BizUser> userSelector(BizGroupSelectorUserParam bizGroupSelectorUserParam);

    /**
     * 给用户组授权用户
     *
     * @author yubaoshan
     * @date 2026/6/3 18:48
     */
    void grantUser(BizGroupGrantUserParam bizGroupGrantUserParam);

    /**
     * 获取用户组选择器
     *
     * @author yubaoshan
     * @date 2026/8/28 18:24
     */
    Page<BizGroup> groupSelector(BizGroupSelectorParam bizGroupSelectorParam);
}
