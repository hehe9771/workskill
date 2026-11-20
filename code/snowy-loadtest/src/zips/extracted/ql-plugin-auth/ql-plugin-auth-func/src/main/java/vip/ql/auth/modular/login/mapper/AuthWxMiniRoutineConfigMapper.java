/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.auth.modular.login.mapper;

import org.apache.ibatis.annotations.Select;

/**
 * 读取管理端「小程序配置」ROUTINE JSON（与 shopconfig 表单同源）。
 */
public interface AuthWxMiniRoutineConfigMapper {

    @Select("""
            SELECT set_value FROM shop_config_setting
            WHERE set_key = 'ROUTINE'
              AND (delete_flag = 'NOT_DELETE' OR delete_flag IS NULL)
            LIMIT 1
            """)
    String selectRoutineSetValue();
}
