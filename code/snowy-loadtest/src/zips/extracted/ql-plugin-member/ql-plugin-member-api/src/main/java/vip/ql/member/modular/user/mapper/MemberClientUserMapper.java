/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.member.modular.user.mapper;

import com.baomidou.mybatisplus.annotation.InterceptorIgnore;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Result;
import org.apache.ibatis.annotations.Results;
import org.apache.ibatis.annotations.Select;
import vip.ql.common.handler.CommonSm4CbcTypeHandler;
import vip.ql.member.modular.user.entity.MemberClientUser;

import java.util.Collection;
import java.util.List;

/**
 * C端用户只读Mapper
 */
public interface MemberClientUserMapper extends BaseMapper<MemberClientUser> {

    /**
     * 按主键读姓名和证件号，不拼租户条件。
     * biz 开启租户后会给 CLIENT_USER 追加 TENANT_ID，C 端会员该列经常为空，selectById 会空。
     * 管理端会员详情在会员服务里能查到同一行，门户实名跟这一行对齐。
     */
    @InterceptorIgnore(tenantLine = "true")
    @Select("""
            SELECT ID, NAME, ID_CARD_NUMBER
            FROM CLIENT_USER
            WHERE ID = #{id}
              AND DELETE_FLAG = 'NOT_DELETE'
            """)
    @Results({
            @Result(column = "ID", property = "id"),
            @Result(column = "NAME", property = "name"),
            @Result(column = "ID_CARD_NUMBER", property = "idCardNumber",
                    typeHandler = CommonSm4CbcTypeHandler.class)
    })
    MemberClientUser selectRealnameById(@Param("id") Long id);

    /**
     * 按用户编码、账号或手机号精确查找，不拼租户条件。
     * CLIENT_USER.TENANT_ID 为空时，租户插件会把 selectById / 账号等值查询滤成 0 行。
     */
    @InterceptorIgnore(tenantLine = "true")
    @Select("""
            SELECT ID, CID, ACCOUNT, NAME, NICKNAME, PHONE, USER_STATUS
            FROM CLIENT_USER
            WHERE DELETE_FLAG = 'NOT_DELETE'
              AND (
                ACCOUNT = #{keyword}
                OR PHONE = #{phoneCipher}
                OR PHONE = #{keyword}
                OR (#{cid} IS NOT NULL AND CID = #{cid})
              )
            LIMIT 1
            """)
    @Results({
            @Result(column = "ID", property = "id"),
            @Result(column = "CID", property = "cid"),
            @Result(column = "ACCOUNT", property = "account"),
            @Result(column = "NAME", property = "name"),
            @Result(column = "NICKNAME", property = "nickname"),
            @Result(column = "PHONE", property = "phone", typeHandler = CommonSm4CbcTypeHandler.class),
            @Result(column = "USER_STATUS", property = "userStatus")
    })
    MemberClientUser selectByKeywordIgnoreTenant(@Param("keyword") String keyword,
                                                 @Param("cid") Integer cid,
                                                 @Param("phoneCipher") String phoneCipher);

    /**
     * 按用户编码精确查找，不回退雪花主键，不拼租户条件。
     */
    @InterceptorIgnore(tenantLine = "true")
    @Select("""
            SELECT ID, CID, ACCOUNT, NAME, NICKNAME, PHONE, AVATAR, USER_STATUS
            FROM CLIENT_USER
            WHERE DELETE_FLAG = 'NOT_DELETE'
              AND CID = #{cid}
            LIMIT 1
            """)
    @Results({
            @Result(column = "ID", property = "id"),
            @Result(column = "CID", property = "cid"),
            @Result(column = "ACCOUNT", property = "account"),
            @Result(column = "NAME", property = "name"),
            @Result(column = "NICKNAME", property = "nickname"),
            @Result(column = "PHONE", property = "phone", typeHandler = CommonSm4CbcTypeHandler.class),
            @Result(column = "AVATAR", property = "avatar"),
            @Result(column = "USER_STATUS", property = "userStatus")
    })
    MemberClientUser selectBriefByCid(@Param("cid") Integer cid);

    /**
     * 按主键批量读编码、账号、姓名、昵称和手机号，不拼租户条件。
     */
    @InterceptorIgnore(tenantLine = "true")
    @Select("""
            <script>
            SELECT ID, CID, ACCOUNT, NAME, NICKNAME, PHONE
            FROM CLIENT_USER
            WHERE DELETE_FLAG = 'NOT_DELETE'
              AND ID IN
              <foreach collection="ids" item="id" open="(" separator="," close=")">
                #{id}
              </foreach>
            </script>
            """)
    @Results({
            @Result(column = "ID", property = "id"),
            @Result(column = "CID", property = "cid"),
            @Result(column = "NAME", property = "name"),
            @Result(column = "NICKNAME", property = "nickname"),
            @Result(column = "PHONE", property = "phone", typeHandler = CommonSm4CbcTypeHandler.class)
    })
    List<MemberClientUser> selectBriefByIds(@Param("ids") Collection<Long> ids);

    /** C 端会员可能没有租户值；用于提现记录账号筛选，提现表仍保留其租户及用户权限限制。 */
    @InterceptorIgnore(tenantLine = "true")
    @Select("""
            SELECT ID FROM CLIENT_USER
            WHERE DELETE_FLAG = 'NOT_DELETE'
              AND ACCOUNT LIKE CONCAT('%', #{account}, '%')
            """)
    List<Long> selectIdsByAccount(@Param("account") String account);
}
