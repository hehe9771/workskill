package vip.ql.signin.core.config;

import cn.dev33.satoken.stp.StpUtil;
import cn.hutool.core.date.DateTime;
import cn.hutool.core.util.EnumUtil;
import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.core.handlers.MetaObjectHandler;
import org.apache.ibatis.reflection.MetaObject;
import org.apache.ibatis.reflection.ReflectionException;
import org.springframework.stereotype.Component;
import vip.ql.auth.core.util.StpClientUtil;
import vip.ql.common.enums.CommonDeleteFlagEnum;

/**
 * 签到服务插入、更新时写入公共字段。本进程不扫描订单服务的填充器，不注册则 delete_flag、create_time 落库为空。
 */
@Component
public class CustomMetaObjectHandler implements MetaObjectHandler {

    private static final String DELETE_FLAG = "deleteFlag";
    private static final String CREATE_USER = "createUser";
    private static final String CREATE_TIME = "createTime";
    private static final String UPDATE_USER = "updateUser";
    private static final String UPDATE_TIME = "updateTime";

    @Override
    public void insertFill(MetaObject metaObject) {
        try {
            Object deleteFlag = metaObject.getValue(DELETE_FLAG);
            if (ObjectUtil.isNull(deleteFlag)) {
                setFieldValByName(DELETE_FLAG, EnumUtil.toString(CommonDeleteFlagEnum.NOT_DELETE), metaObject);
            }
        } catch (ReflectionException ignored) {
        }
        try {
            Object createUser = metaObject.getValue(CREATE_USER);
            if (ObjectUtil.isNull(createUser)) {
                setFieldValByName(CREATE_USER, this.getUserId(), metaObject);
            }
        } catch (ReflectionException ignored) {
        }
        try {
            Object createTime = metaObject.getValue(CREATE_TIME);
            if (ObjectUtil.isNull(createTime)) {
                setFieldValByName(CREATE_TIME, DateTime.now(), metaObject);
            }
        } catch (ReflectionException ignored) {
        }
    }

    @Override
    public void updateFill(MetaObject metaObject) {
        try {
            setFieldValByName(UPDATE_USER, this.getUserId(), metaObject);
        } catch (ReflectionException ignored) {
        }
        try {
            setFieldValByName(UPDATE_TIME, DateTime.now(), metaObject);
        } catch (ReflectionException ignored) {
        }
    }

    private String getUserId() {
        try {
            try {
                String loginId = StpUtil.getLoginIdAsString();
                if (ObjectUtil.isNotEmpty(loginId)) {
                    return loginId;
                }
                return "-1";
            } catch (Exception e) {
                String clientLoginId = StpClientUtil.getLoginIdAsString();
                if (ObjectUtil.isNotEmpty(clientLoginId)) {
                    return clientLoginId;
                }
                return "-1";
            }
        } catch (Exception e) {
            return "-1";
        }
    }
}
