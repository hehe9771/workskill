/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.biz.modular.user.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import cn.hutool.json.JSONObject;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.constraints.NotBlank;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import vip.ql.common.annotation.CommonLog;
import vip.ql.common.pojo.CommonResult;
import vip.ql.sys.api.SysTransferApi;

import java.util.List;

/**
 * 人员权限调整控制器
 *
 * @author yubaoshan
 */
@Tag(name = "人员权限调整控制器")
@RestController
@Validated
public class BizTransferController {

    @Resource
    private SysTransferApi sysTransferApi;

    @Operation(summary = "获取用户可转移资源列表")
    @SaCheckPermission("/biz/user/transfer/resourceList")
    @GetMapping("/biz/user/transfer/resourceList")
    public CommonResult<List<JSONObject>> resourceList(@NotBlank(message = "sourceUserId不能为空") String sourceUserId) {
        return CommonResult.data(sysTransferApi.getTransferResourceList(sourceUserId));
    }

    @Operation(summary = "获取资源明细列表")
    @SaCheckPermission("/biz/user/transfer/resourceDetail")
    @GetMapping("/biz/user/transfer/resourceDetail")
    public CommonResult<List<JSONObject>> resourceDetail(@NotBlank(message = "sourceUserId不能为空") String sourceUserId,
                                                         @NotBlank(message = "resourceType不能为空") String resourceType) {
        return CommonResult.data(sysTransferApi.getTransferResourceDetail(sourceUserId, resourceType));
    }

    @Operation(summary = "执行权限转移")
    @CommonLog("执行权限转移")
    @SaCheckPermission("/biz/user/transfer/execute")
    @PostMapping("/biz/user/transfer/execute")
    public CommonResult<String> execute(@RequestBody JSONObject executeParam) {
        sysTransferApi.executeTransfer(executeParam);
        return CommonResult.ok();
    }

    @Operation(summary = "获取机构树选择器")
    @SaCheckPermission("/biz/user/transfer/orgTreeSelector")
    @GetMapping("/biz/user/transfer/orgTreeSelector")
    public CommonResult<List<JSONObject>> orgTreeSelector(JSONObject param) {
        return CommonResult.data(sysTransferApi.getTransferOrgTreeSelector(param));
    }

    @Operation(summary = "获取用户选择器")
    @SaCheckPermission("/biz/user/transfer/userSelector")
    @GetMapping("/biz/user/transfer/userSelector")
    public CommonResult<Page<JSONObject>> userSelector(JSONObject param) {
        return CommonResult.data(sysTransferApi.getTransferUserSelector(param));
    }
}
