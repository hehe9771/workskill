/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.member.modular.team.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;
import vip.ql.member.modular.team.entity.UserTeamStat;

import java.math.BigDecimal;

/**
 * 用户团队统计数据访问
 */
public interface UserTeamStatMapper extends BaseMapper<UserTeamStat> {

    @Update("UPDATE user_team_stat SET direct_count = GREATEST(0, direct_count + #{delta}), "
            + "stat_version = stat_version + 1, update_time = NOW() WHERE user_id = #{userId}")
    int bumpDirectCount(@Param("userId") Long userId, @Param("delta") int delta);

    @Update("UPDATE user_team_stat SET team_count = GREATEST(0, team_count + #{countDelta}), "
            + "team_amount = GREATEST(0, team_amount + #{amountDelta}), "
            + "stat_version = stat_version + 1, update_time = NOW() WHERE user_id = #{userId}")
    int applyTeamDelta(@Param("userId") Long userId,
                       @Param("countDelta") int countDelta,
                       @Param("amountDelta") BigDecimal amountDelta);
}
