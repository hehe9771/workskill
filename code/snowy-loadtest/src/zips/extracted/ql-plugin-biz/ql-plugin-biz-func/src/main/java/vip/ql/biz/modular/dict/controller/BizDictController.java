/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.biz.modular.dict.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import cn.hutool.core.lang.tree.Tree;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import vip.ql.biz.modular.dict.entity.BizDict;
import vip.ql.biz.modular.dict.param.BizDictEditParam;
import vip.ql.biz.modular.dict.param.BizDictPageParam;
import vip.ql.biz.modular.dict.result.BizDictDetailResult;
import vip.ql.biz.modular.dict.service.BizDictService;
import vip.ql.common.annotation.CommonLog;
import vip.ql.common.pojo.CommonResult;

import jakarta.validation.Valid;
import java.util.List;

/**
 * 业务字典控制器
 *
 * @author xuyuxiang
 **/
@Tag(name = "业务字典控制器")
@RestController
@Validated
public class BizDictController {

    @Resource
    private BizDictService bizDictService;

    /**
     * 获取业务字典分页
     *
     * @author xuyuxiang
     * @date 2026/6/14 15:18
     */
    @Operation(summary = "获取业务字典分页")
    @SaCheckPermission("/biz/dict/page")
    @GetMapping("/biz/dict/page")
    public CommonResult<Page<BizDict>> page(BizDictPageParam bizDictPageParam) {
        return CommonResult.data(bizDictService.page(bizDictPageParam));
    }

    /**
     * 获取业务字典树
     *
     * @author xuyuxiang
     * @date 2026/6/9 11:30
     */
    @Operation(summary = "获取业务字典树")
    @SaCheckPermission("/biz/dict/tree")
    @GetMapping("/biz/dict/tree")
    public CommonResult<List<Tree<String>>> tree() {
        return CommonResult.data(bizDictService.tree());
    }

    /**
     * 获取所有字典树
     *
     * @author xuyuxiang
     * @date 2026/7/12 13:18
     */
    @Operation(summary = "获取所有字典树")
    @GetMapping("/biz/dict/treeAll")
    public CommonResult<List<Tree<String>>> treeAll() {
        return CommonResult.data(bizDictService.treeAll());
    }

    /**
     * 获取业务字典详情
     */
    @Operation(summary = "获取业务字典详情")
    @SaCheckPermission("/biz/dict/page")
    @GetMapping("/biz/dict/detail")
    public CommonResult<BizDictDetailResult> detail(@RequestParam String id) {
        return CommonResult.data(bizDictService.detail(id));
    }

    /**
     * 编辑业务字典
     *
     * @author xuyuxiang
     * @date 2026/6/3 12:06
     */
    @Operation(summary = "编辑业务字典")
    @CommonLog("编辑业务字典")
    @SaCheckPermission("/biz/dict/edit")
    @PostMapping("/biz/dict/edit")
    public CommonResult<String> edit(@RequestBody @Valid BizDictEditParam bizDictEditParam) {
        bizDictService.edit(bizDictEditParam);
        return CommonResult.ok();
    }
}
