/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.member.mapper;

import com.baomidou.mybatisplus.annotation.InterceptorIgnore;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

/**
 * 查询数字型主键最大值（含逻辑删除行，避免序号与已删主键冲突）
 */
@Mapper
public interface MemberSerialMaxIdMapper {

    @Select("""
            SELECT MAX(id) FROM ${tableName}
            """)
    @InterceptorIgnore(tenantLine = "true")
    Long selectMaxNumericId(@Param("tableName") String tableName);
}
