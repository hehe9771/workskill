/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.client.modular.user.service;

import com.baomidou.mybatisplus.extension.service.IService;
import vip.ql.client.modular.user.entity.ClientUserPassword;

import java.util.List;

/**
 * C端用户密码Service接口
 *
 * @author yubaoshan
 **/
public interface ClientUserPasswordService extends IService<ClientUserPassword> {

    /**
     * 追加用户历史密码信息
     *
     * @author xuyuxiang
     * @date 2026/8/1 10:15
     */
    void insertUserPasswordHistory(Long userId, String newPassword);

    /**
     * 获取用户前N个历史密码
     *
     * @author xuyuxiang
     * @date 2026/7/1 13:15
     */
    List<String> getUserPasswordHistoryLimit(Long userId, int limitValue);
}
