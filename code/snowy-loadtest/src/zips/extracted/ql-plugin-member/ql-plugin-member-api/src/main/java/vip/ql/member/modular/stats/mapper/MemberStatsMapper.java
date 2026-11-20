/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.member.modular.stats.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;
import vip.ql.member.modular.stats.entity.MemberStats;

/**
 * 会员统计 Mapper
 */
public interface MemberStatsMapper extends BaseMapper<MemberStats> {

    @Update("UPDATE member_stats SET stat_value = GREATEST(IFNULL(stat_value,0) + #{delta}, 0), update_time = NOW() "
            + "WHERE tenant_id = #{tenantId} AND stat_key = #{statKey} AND delete_flag = 'NOT_DELETE'")
    int adjustValue(@Param("tenantId") String tenantId,
                    @Param("statKey") String statKey,
                    @Param("delta") long delta);

    @Select("SELECT COALESCE(SUM(stat_value), 0) FROM member_stats "
            + "WHERE tenant_id = #{tenantId} AND stat_key BETWEEN #{startKey} AND #{endKey} "
            + "AND delete_flag = 'NOT_DELETE'")
    long sumValueBetweenKeys(@Param("tenantId") String tenantId,
                             @Param("startKey") String startKey,
                             @Param("endKey") String endKey);
}
