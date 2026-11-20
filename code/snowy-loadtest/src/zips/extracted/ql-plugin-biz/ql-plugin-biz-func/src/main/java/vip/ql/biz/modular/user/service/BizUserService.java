/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.biz.modular.user.service;

import cn.hutool.json.JSONObject;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import jakarta.servlet.http.HttpServletResponse;
import vip.ql.biz.modular.org.entity.BizOrg;
import vip.ql.biz.modular.org.param.BizOrgSelectorTreeParam;
import vip.ql.biz.modular.position.entity.BizPosition;
import vip.ql.biz.modular.user.entity.BizUser;
import vip.ql.biz.modular.user.param.*;
import vip.ql.biz.modular.user.result.BizUserRoleResult;

import java.io.IOException;
import java.util.List;

/**
 * 人员Service接口
 *
 * @author xuyuxiang
 **/
public interface BizUserService extends IService<BizUser> {

    /**
     * 获取人员分页
     *
     * @author xuyuxiang
     * @date 2026/6/27 10:24
     */
    Page<BizUser> page(BizUserPageParam bizUserPageParam);

    /**
     * 添加人员
     *
     * @author xuyuxiang
     * @date 2026/8/12 17:00
     */
    void add(BizUserAddParam bizUserAddParam, String sourceFromType);

    /**
     * 编辑人员
     *
     * @author xuyuxiang
     * @date 2026/7/18 11:24
     */
    void edit(BizUserEditParam bizUserEditParam);

    /**
     * 删除人员
     *
     * @author xuyuxiang
     * @date 2026/6/21 10:54
     */
    void delete(List<BizUserIdParam> bizUserIdParamList);

    /**
     * 获取人员详情
     *
     * @author xuyuxiang
     * @date 2026/7/17 12:15
     */
    BizUser detail(BizUserIdParam bizUserIdPara);

    /**
     * 获取人员详情
     *
     * @author xuyuxiang
     * @date 2026/8/24 14:06
     **/
    BizUser queryEntity(String id);

    /**
     * 禁用人员
     *
     * @author xuyuxiang
     * @date 2026/8/7 12:36
     **/
    void disableUser(BizUserIdParam bizUserIdParam);

    /**
     * 启用人员
     *
     * @author xuyuxiang
     * @date 2026/7/29 16:18
     **/
    void enableUser(BizUserIdParam bizUserIdParam);

    /**
     * 重置人员密码
     *
     * @author xuyuxiang
     * @date 2026/8/8 12:18
     **/
    void resetPassword(BizUserIdParam bizUserIdParam);

    /**
     * 获取人员拥有角色
     *
     * @author xuyuxiang
     * @date 2026/8/11 13:54
     */
    List<String> ownRole(BizUserIdParam bizUserIdParam);

    /**
     * 给人员授权角色
     *
     * @author xuyuxiang
     * @date 2026/8/6 13:12
     **/
    void grantRole(BizUserGrantRoleParam bizUserGrantRoleParam);

    /**
     * 用户导出
     *
     * @author xuyuxiang
     * @date 2026/8/30 15:36
     **/
    void exportUser(BizUserExportParam bizUserExportParam, HttpServletResponse response) throws IOException;

    /**
     * 导出用户个人信息
     *
     * @author xuyuxiang
     * @date 2026/6/26 11:12
     **/
    void exportUserInfo(BizUserIdParam bizUserIdParam, HttpServletResponse response) throws IOException;

    /* ====人员部分所需要用到的选择器==== */

    /**
     * 获取机构树选择器（懒加载）
     *
     * @author xuyuxiang
     * @date 2026/6/2 9:00
     */
    List<JSONObject> orgTreeSelector(BizOrgSelectorTreeParam bizOrgSelectorTreeParam);

    /**
     * 获取机构列表选择器
     *
     * @author xuyuxiang
     * @date 2026/8/20 9:51
     **/
    Page<BizOrg> orgListSelector(BizUserSelectorOrgListParam bizUserSelectorOrgListParam);

    /**
     * 获取岗位选择器
     *
     * @author xuyuxiang
     * @date 2026/7/14 15:12
     */
    Page<BizPosition> positionSelector(BizUserSelectorPositionParam bizUserSelectorPositionParam);

    /**
     * 获取角色选择器
     *
     * @author xuyuxiang
     * @date 2026/8/25 15:18
     */
    Page<BizUserRoleResult> roleSelector(BizUserSelectorRoleParam bizUserSelectorRoleParam);

    /**
     * 获取人员选择器
     *
     * @author xuyuxiang
     * @date 2026/7/15 12:54
     */
    Page<BizUser> userSelector(BizUserSelectorUserParam bizUserSelectorUserParam);
}
