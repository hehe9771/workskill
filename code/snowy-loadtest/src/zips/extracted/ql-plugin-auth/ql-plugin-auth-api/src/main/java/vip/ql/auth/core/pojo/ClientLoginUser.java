/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.auth.core.pojo;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import vip.ql.auth.core.enums.ClientUserStatusEnum;

/**
 * C端登录用户对象
 *
 * @author xuyuxiang
 **/
@JsonIgnoreProperties(ignoreUnknown = true)
public class ClientLoginUser extends SaBaseClientLoginUser {

    /**
     * 实现是否可以登录
     *
     * @author xuyuxiang
     * @date 2026/7/8 13:21
     **/
    @Override
    public Boolean getEnabled() {
        // 仅判断状态是否正常，可自行扩展
        return this.getUserStatus().equals(ClientUserStatusEnum.ENABLE.getValue());
    }
}
