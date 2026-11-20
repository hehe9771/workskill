/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.todo.service.impl;

import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vip.ql.common.exception.CommonException;
import vip.ql.common.page.CommonPageRequest;
import vip.ql.finance.core.FinanceSerialIdUtil;
import vip.ql.finance.modular.todo.entity.FinanceTodo;
import vip.ql.finance.modular.todo.enums.FinanceTodoStatusEnum;
import vip.ql.finance.modular.todo.mapper.FinanceTodoMapper;
import vip.ql.finance.modular.todo.param.FinanceTodoBatchDoneParam;
import vip.ql.finance.modular.todo.param.FinanceTodoPageParam;
import vip.ql.finance.modular.todo.service.FinanceTodoService;

/**
 * 财务待办Service实现
 * @author lyq
 */
@Service
public class FinanceTodoServiceImpl extends ServiceImpl<FinanceTodoMapper, FinanceTodo> implements FinanceTodoService {

    @Override
    public Page<FinanceTodo> page(FinanceTodoPageParam pageParam) {
        QueryWrapper<FinanceTodo> queryWrapper = new QueryWrapper<FinanceTodo>().checkSqlInjection();
        if (ObjectUtil.isNotEmpty(pageParam.getSourceType())) {
            queryWrapper.lambda().eq(FinanceTodo::getSourceType, pageParam.getSourceType());
        }
        if (ObjectUtil.isNotEmpty(pageParam.getStatus())) {
            queryWrapper.lambda().eq(FinanceTodo::getStatus, pageParam.getStatus());
        }
        if (ObjectUtil.isNotEmpty(pageParam.getTitle())) {
            queryWrapper.lambda().like(FinanceTodo::getTitle, pageParam.getTitle());
        }
        queryWrapper.lambda().orderByDesc(FinanceTodo::getCreateTime);
        return this.page(CommonPageRequest.defaultPage(), queryWrapper);
    }

    /**
     * 完成待办：已完成不能再点。
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public void done(Long id) {
        FinanceTodo todo = this.getById(id);
        if (ObjectUtil.isEmpty(todo)) {
            throw new CommonException("待办不存在，id值为：{}", id);
        }
        if (FinanceTodoStatusEnum.DONE.getValue().equals(todo.getStatus())) {
            throw new CommonException("该待办已完成，无法重复操作");
        }
        todo.setStatus(FinanceTodoStatusEnum.DONE.getValue());
        this.updateById(todo);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void batchDone(FinanceTodoBatchDoneParam batchParam) {
        for (Long id : batchParam.getIds()) {
            done(id);
        }
    }

    /**
     * 推待办：同一来源已有未完成单就不重复建。
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public void pushTodo(String sourceType, Long sourceId, String title) {
        if (StrUtil.isBlank(sourceType) || sourceId == null || StrUtil.isBlank(title)) {
            return;
        }
        long pendingCount = this.count(new LambdaQueryWrapper<FinanceTodo>()
                .eq(FinanceTodo::getSourceType, sourceType)
                .eq(FinanceTodo::getSourceId, sourceId)
                .eq(FinanceTodo::getStatus, FinanceTodoStatusEnum.PENDING.getValue()));
        if (pendingCount > 0) {
            return;
        }
        FinanceTodo todo = new FinanceTodo();
        todo.setId(FinanceSerialIdUtil.nextSerialId(this));
        todo.setTenantId("-1");
        todo.setSourceType(sourceType);
        todo.setSourceId(sourceId);
        todo.setTitle(StrUtil.maxLength(title, 128));
        todo.setStatus(FinanceTodoStatusEnum.PENDING.getValue());
        this.save(todo);
    }

    /**
     * 按来源把未完成待办一次性标完成。
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public void resolveBySource(String sourceType, Long sourceId) {
        if (StrUtil.isBlank(sourceType) || sourceId == null) {
            return;
        }
        this.update(new LambdaUpdateWrapper<FinanceTodo>()
                .eq(FinanceTodo::getSourceType, sourceType)
                .eq(FinanceTodo::getSourceId, sourceId)
                .eq(FinanceTodo::getStatus, FinanceTodoStatusEnum.PENDING.getValue())
                .set(FinanceTodo::getStatus, FinanceTodoStatusEnum.DONE.getValue()));
    }
}
