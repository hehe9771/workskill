/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.biz.modular.org.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import cn.hutool.json.JSONObject;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.constraints.NotEmpty;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import vip.ql.biz.modular.org.entity.BizOrg;
import vip.ql.biz.modular.org.enums.BizOrgSourceFromTypeEnum;
import vip.ql.biz.modular.org.param.*;
import vip.ql.biz.modular.org.service.BizOrgService;
import vip.ql.biz.modular.user.entity.BizUser;
import vip.ql.common.annotation.CommonLog;
import vip.ql.common.pojo.CommonResult;

import jakarta.validation.Valid;
import java.util.List;

/**
 * 机构控制器
 *
 * @author xuyuxiang
 */
@Tag(name = "机构控制器")
@RestController
@Validated
public class BizOrgController {

    @Resource
    private BizOrgService bizOrgService;

    /**
     * 获取机构分页
     *
     * @author xuyuxiang
     * @date 2026/7/19 13:27
     */
    @Operation(summary = "获取机构分页")
    @SaCheckPermission("/biz/org/page")
    @GetMapping("/biz/org/page")
    public CommonResult<Page<BizOrg>> page(BizOrgPageParam bizOrgPageParam) {
        return CommonResult.data(bizOrgService.page(bizOrgPageParam));
    }

    /**
     * 获取机构树（懒加载）
     *
     * @author xuyuxiang
     * @date 2026/8/2 13:30
     */
    @Operation(summary = "获取机构树（懒加载）")
    @SaCheckPermission("/biz/org/tree")
    @GetMapping("/biz/org/tree")
    public CommonResult<List<JSONObject>> tree(BizOrgSelectorTreeParam bizOrgSelectorTreeParam) {
        return CommonResult.data(bizOrgService.orgTreeSelector(bizOrgSelectorTreeParam));
    }

    /**
     * 添加机构
     *
     * @author xuyuxiang
     * @date 2026/8/14 9:54
     */
    @Operation(summary = "添加机构")
    @CommonLog("添加机构")
    @SaCheckPermission("/biz/org/add")
    @PostMapping("/biz/org/add")
    public CommonResult<String> add(@RequestBody @Valid BizOrgAddParam bizOrgAddParam) {
        bizOrgService.add(bizOrgAddParam, BizOrgSourceFromTypeEnum.SYSTEM_ADD.getValue());
        return CommonResult.ok();
    }

    /**
     * 编辑机构
     *
     * @author xuyuxiang
     * @date 2026/7/5 13:06
     */
    @Operation(summary = "编辑机构")
    @CommonLog("编辑机构")
    @SaCheckPermission("/biz/org/edit")
    @PostMapping("/biz/org/edit")
    public CommonResult<String> edit(@RequestBody @Valid BizOrgEditParam bizOrgEditParam) {
        bizOrgService.edit(bizOrgEditParam);
        return CommonResult.ok();
    }

    /**
     * 删除机构
     *
     * @author xuyuxiang
     * @date 2026/6/1 18:42
     */
    @Operation(summary = "删除机构")
    @CommonLog("删除机构")
    @SaCheckPermission("/biz/org/delete")
    @PostMapping("/biz/org/delete")
    public CommonResult<String> delete(@RequestBody @Valid @NotEmpty(message = "集合不能为空")
                                                   List<BizOrgIdParam> bizOrgIdParamList) {
        bizOrgService.delete(bizOrgIdParamList);
        return CommonResult.ok();
    }

    /**
     * 获取机构详情
     *
     * @author xuyuxiang
     * @date 2026/7/8 14:00
     */
    @Operation(summary = "获取机构详情")
    @SaCheckPermission("/biz/org/detail")
    @GetMapping("/biz/org/detail")
    public CommonResult<BizOrg> detail(@Valid BizOrgIdParam bizOrgIdParam) {
        return CommonResult.data(bizOrgService.detail(bizOrgIdParam));
    }

    /**
     * 复制机构
     *
     * @author yubaoshan
     * @date 2026/7/30 13:12
     */
    @Operation(summary = "复制机构")
    @CommonLog("复制机构")
    @SaCheckPermission("/biz/org/copy")
    @PostMapping("/biz/org/copy")
    public CommonResult<String> copy(@RequestBody @Valid BizOrgCopyParam bizOrgCopyParam) {
        bizOrgService.copy(bizOrgCopyParam);
        return CommonResult.ok();
    }

    /* ====机构部分所需要用到的选择器==== */

    /**
     * 获取机构树选择器（懒加载）
     *
     * @author xuyuxiang
     * @date 2026/7/1 16:42
     */
    @Operation(summary = "获取机构树选择器（懒加载）")
    @SaCheckPermission("/biz/org/orgTreeSelector")
    @GetMapping("/biz/org/orgTreeSelector")
    public CommonResult<List<JSONObject>> orgTreeSelector(BizOrgSelectorTreeParam bizOrgSelectorTreeParam) {
        return CommonResult.data(bizOrgService.orgTreeSelector(bizOrgSelectorTreeParam));
    }

    /**
     * 获取人员选择器
     *
     * @author xuyuxiang
     * @date 2026/6/20 15:54
     */
    @Operation(summary = "获取人员选择器")
    @SaCheckPermission("/biz/org/userSelector")
    @GetMapping("/biz/org/userSelector")
    public CommonResult<Page<BizUser>> userSelector(BizOrgSelectorUserParam bizOrgSelectorUserParam) {
        return CommonResult.data(bizOrgService.userSelector(bizOrgSelectorUserParam));
    }

    /**
     * 根据orgId列表获取祖先路径节点（用于懒加载树回显）
     *
     * @author yubaoshan
     * @date 2026/7/26 9:15
     */
    @Operation(summary = "根据orgId列表获取祖先路径节点")
    @PostMapping("/biz/org/getAncestorNodes")
    public CommonResult<List<JSONObject>> getAncestorNodes(@RequestBody List<String> orgIdList) {
        return CommonResult.data(bizOrgService.getAncestorNodes(orgIdList));
    }
}
