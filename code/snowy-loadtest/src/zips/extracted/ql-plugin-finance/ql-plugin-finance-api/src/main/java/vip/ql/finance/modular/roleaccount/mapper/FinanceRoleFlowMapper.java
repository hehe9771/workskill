/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.roleaccount.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import vip.ql.finance.modular.roleaccount.entity.FinanceRoleFlow;

/**
 * 角色资金流水 Mapper
 */
public interface FinanceRoleFlowMapper extends BaseMapper<FinanceRoleFlow> {

    @Select("SELECT * FROM finance_role_flow WHERE biz_type = #{bizType} AND biz_id = #{bizId} " +
            "LIMIT 1 FOR UPDATE")
    FinanceRoleFlow selectByBusinessKeyForUpdate(@Param("bizType") String bizType,
                                                 @Param("bizId") String bizId);
}
