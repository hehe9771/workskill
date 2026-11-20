/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.todo.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import vip.ql.common.annotation.CommonLog;
import vip.ql.common.pojo.CommonResult;
import vip.ql.finance.modular.todo.entity.FinanceTodo;
import vip.ql.finance.modular.todo.param.FinanceTodoBatchDoneParam;
import vip.ql.finance.modular.todo.param.FinanceTodoDoneParam;
import vip.ql.finance.modular.todo.param.FinanceTodoPageParam;
import vip.ql.finance.modular.todo.service.FinanceTodoService;

/**
 * 财务待办B端控制器
 * @author lyq
 */
@Tag(name = "财务待办B端控制器")
@RestController
@Validated
public class FinanceTodoController {

    @Resource
    private FinanceTodoService financeTodoService;

    @Operation(summary = "待办分页")
    @SaCheckPermission("/finance/todo/page")
    @GetMapping("/finance/todo/page")
    public CommonResult<Page<FinanceTodo>> page(FinanceTodoPageParam pageParam) {
        return CommonResult.data(financeTodoService.page(pageParam));
    }

    @Operation(summary = "标记待办完成")
    @CommonLog("标记待办完成")
    @SaCheckPermission("/finance/todo/done")
    @PostMapping("/finance/todo/done")
    public CommonResult<String> done(@RequestBody @Valid FinanceTodoDoneParam doneParam) {
        financeTodoService.done(doneParam.getId());
        return CommonResult.ok();
    }

    @Operation(summary = "批量标记待办完成")
    @CommonLog("批量标记待办完成")
    @SaCheckPermission("/finance/todo/batchDone")
    @PostMapping("/finance/todo/batchDone")
    public CommonResult<String> batchDone(@RequestBody @Valid FinanceTodoBatchDoneParam batchParam) {
        financeTodoService.batchDone(batchParam);
        return CommonResult.ok();
    }
}
