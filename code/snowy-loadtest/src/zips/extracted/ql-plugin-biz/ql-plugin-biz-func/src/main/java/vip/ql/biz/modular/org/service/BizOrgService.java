/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.biz.modular.org.service;

import cn.hutool.json.JSONObject;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import vip.ql.biz.modular.org.entity.BizOrg;
import vip.ql.biz.modular.org.param.*;
import vip.ql.biz.modular.user.entity.BizUser;

import java.util.List;

/**
 * 机构Service接口
 *
 * @author xuyuxiang
 **/
public interface BizOrgService extends IService<BizOrg> {

    /**
     * 获取机构分页
     *
     * @author xuyuxiang
     * @date 2026/8/26 11:24
     */
    Page<BizOrg> page(BizOrgPageParam bizOrgPageParam);

    /**
     * 添加机构
     *
     * @author xuyuxiang
     * @date 2026/7/29 14:21
     */
    void add(BizOrgAddParam bizOrgAddParam, String sourceFromType);

    /**
     * 编辑机构
     *
     * @author xuyuxiang
     * @date 2026/6/13 13:45
     */
    void edit(BizOrgEditParam bizOrgEditParam);

    /**
     * 删除机构
     *
     * @author xuyuxiang
     * @date 2026/7/26 15:42
     */
    void delete(List<BizOrgIdParam> bizOrgIdParamList);

    /**
     * 获取机构详情
     *
     * @author xuyuxiang
     * @date 2026/8/14 11:42
     */
    BizOrg detail(BizOrgIdParam bizOrgIdParam);

    /**
     * 获取机构详情
     *
     * @author xuyuxiang
     * @date 2026/6/11 16:42
     **/
    BizOrg queryEntity(String id);

    /**
     * 获取所有机构
     *
     * @author xuyuxiang
     * @date 2026/8/4 14:45
     **/
    List<BizOrg> getAllOrgList();

    /**
     * 根据组织全名称获取组织id，有则返回，无则创建
     *
     * @author xuyuxiang
     * @date 2026/7/29 17:30
     **/
    String getOrgIdByOrgFullNameWithCreate(String orgFullName);

    /**
     * 根据id获取父子数据列表
     *
     * @author xuyuxiang
     * @date 2026/8/4 17:12
     **/
    List<BizOrg> getParentAndChildListById(List<BizOrg> originDataList, String id, boolean includeSelf);

    /**
     * 根据id获取所有的子数据列表
     *
     * @author xuyuxiang
     * @date 2026/7/2 9:54
     **/
    List<BizOrg> getChildListById(List<BizOrg> originDataList, String id, boolean includeSelf);

    /**
     * 根据id获取所有的父数据列表
     *
     * @author xuyuxiang
     * @date 2026/7/15 18:42
     **/
    List<BizOrg> getParentListById(List<BizOrg> originDataList, String id, boolean includeSelf);

    /**
     * 根据id获取数据
     *
     * @author xuyuxiang
     * @date 2026/8/18 10:36
     **/
    BizOrg getById(List<BizOrg> originDataList, String id);

    /**
     * 根据id获取父数据
     *
     * @author xuyuxiang
     * @date 2026/7/6 13:48
     **/
    BizOrg getParentById(List<BizOrg> originDataList, String id);

    /**
     * 根据id获取子数据
     *
     * @author xuyuxiang
     * @date 2026/7/5 14:45
     **/
    BizOrg getChildById(List<BizOrg> originDataList, String id);

    /**
     * 获取机构树（懒加载）
     *
     * @author xuyuxiang
     * @date 2026/7/19 17:27
     */
    List<JSONObject> orgTreeSelector(BizOrgSelectorTreeParam bizOrgSelectorTreeParam);

    /**
     * 获取机构列表选择器
     *
     * @author xuyuxiang
     * @date 2026/8/14 18:30
     **/
    Page<BizOrg> orgListSelector(BizOrgSelectorOrgListParam bizOrgSelectorOrgListParam);

    /**
     * 获取人员选择器
     *
     * @author xuyuxiang
     * @date 2026/7/6 10:00
     */
    Page<BizUser> userSelector(BizOrgSelectorUserParam bizOrgSelectorUserParam);

    /**
     * 复制机构
     *
     * @author yubaoshan
     * @date 2026/6/12 16:12
     */
    void copy(BizOrgCopyParam bizOrgCopyParam);


    /**
     * 清除机构缓存（Redis缓存 + 版本号递增）
     * 当其他模块修改了SYS_ORG表数据时，需要调用此方法同步清除缓存
     *
     * @author yubaoshan
     * @date 2026/7/19 14:24
     */
    void clearOrgCache();

    /**
     * 根据orgId列表获取其祖先路径节点（扁平列表，含节点自身及所有祖先）
     * 用于懒加载树的回显场景
     *
     * @author yubaoshan
     * @date 2026/7/14 14:00
     */
    List<JSONObject> getAncestorNodes(List<String> orgIdList);
}
