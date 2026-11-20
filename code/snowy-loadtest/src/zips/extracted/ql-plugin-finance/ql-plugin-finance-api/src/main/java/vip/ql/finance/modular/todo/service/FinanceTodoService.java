/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.todo.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import vip.ql.finance.modular.todo.entity.FinanceTodo;
import vip.ql.finance.modular.todo.param.FinanceTodoBatchDoneParam;
import vip.ql.finance.modular.todo.param.FinanceTodoPageParam;

/**
 * 财务待办Service
 * @author lyq
 */
public interface FinanceTodoService extends IService<FinanceTodo> {

    Page<FinanceTodo> page(FinanceTodoPageParam pageParam);

    void done(Long id);

    void batchDone(FinanceTodoBatchDoneParam batchParam);

    void pushTodo(String sourceType, Long sourceId, String title);

    void resolveBySource(String sourceType, Long sourceId);
}
