/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.biz.modular.position.service;

import cn.hutool.json.JSONObject;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import vip.ql.biz.modular.org.param.BizOrgSelectorTreeParam;
import vip.ql.biz.modular.position.entity.BizPosition;
import vip.ql.biz.modular.position.param.*;

import java.util.List;

/**
 * 岗位Service接口
 *
 * @author xuyuxiang
 **/
public interface BizPositionService extends IService<BizPosition> {

    /**
     * 获取岗位分页
     *
     * @author xuyuxiang
     * @date 2026/7/24 9:30
     */
    Page<BizPosition> page(BizPositionPageParam bizPositionPageParam);

    /**
     * 添加岗位
     *
     * @author xuyuxiang
     * @date 2026/8/14 16:06
     */
    void add(BizPositionAddParam bizPositionAddParam);

    /**
     * 编辑岗位
     *
     * @author xuyuxiang
     * @date 2026/8/8 18:00
     */
    void edit(BizPositionEditParam bizPositionEditParam);

    /**
     * 删除岗位
     *
     * @author xuyuxiang
     * @date 2026/7/16 12:18
     */
    void delete(List<BizPositionIdParam> bizPositionIdParamList);

    /**
     * 获取岗位详情
     *
     * @author xuyuxiang
     * @date 2026/8/28 10:42
     */
    BizPosition detail(BizPositionIdParam bizPositionIdParam);

    /**
     * 获取岗位详情
     *
     * @author xuyuxiang
     * @date 2026/7/11 14:00
     **/
    BizPosition queryEntity(String id);

    /**
     * 根据机构id和岗位名称获取岗位id，有则返回，无则创建
     *
     * @author xuyuxiang
     * @date 2026/6/6 9:15
     **/
    String getPositionIdByPositionNameWithCreate(String orgId, String positionName);

    /* ====岗位部分所需要用到的选择器==== */

    /**
     * 获取机构树选择器（懒加载）
     *
     * @author xuyuxiang
     * @date 2026/7/16 14:24
     */
    List<JSONObject> orgTreeSelector(BizOrgSelectorTreeParam bizOrgSelectorTreeParam);

    /**
     * 获取岗位选择器
     *
     * @author xuyuxiang
     * @date 2026/8/13 13:54
     */
    Page<BizPosition> positionSelector(BizPositionSelectorPositionParam bizPositionSelectorPositionParam);
}
