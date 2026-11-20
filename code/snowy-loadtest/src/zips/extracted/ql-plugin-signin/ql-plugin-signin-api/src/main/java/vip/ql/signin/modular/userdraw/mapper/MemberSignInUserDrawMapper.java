/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.signin.modular.userdraw.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;
import vip.ql.signin.modular.userdraw.entity.MemberSignInUserDraw;

/**
 * 签到用户抽奖名单数据访问
 */
public interface MemberSignInUserDrawMapper extends BaseMapper<MemberSignInUserDraw> {

    /** 含软删，uk_user(user_id) 不区分 delete_flag，删除后再保存须复用原行 */
    @Select("SELECT * FROM member_sign_in_user_draw WHERE user_id = #{userId} LIMIT 1")
    MemberSignInUserDraw selectByUserIdIncludeDeleted(@Param("userId") Long userId);

    /** 软删行原地恢复；不带 DELETE_FLAG='NOT_DELETE' 条件，避免 MP updateById 无法翻回逻辑删除 */
    @Update("UPDATE member_sign_in_user_draw SET DELETE_FLAG = 'NOT_DELETE', "
            + "one_click_override = #{override}, auto_draw_time = #{autoDrawTime}, "
            + "user_name = #{userName}, update_time = NOW() WHERE id = #{id}")
    int restoreDeletedById(@Param("id") Long id, @Param("override") String override,
                           @Param("autoDrawTime") String autoDrawTime, @Param("userName") String userName);

    @Update("UPDATE member_sign_in_user_draw SET last_auto_draw_date = #{today} "
            + "WHERE id = #{id} AND DELETE_FLAG = 'NOT_DELETE' "
            + "AND (last_auto_draw_date IS NULL OR last_auto_draw_date < #{today})")
    int claimAutoDraw(@Param("id") Long id, @Param("today") java.time.LocalDate today);
}
