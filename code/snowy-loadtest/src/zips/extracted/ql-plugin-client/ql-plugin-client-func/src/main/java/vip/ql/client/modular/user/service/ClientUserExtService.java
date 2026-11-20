/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.client.modular.user.service;

import com.baomidou.mybatisplus.extension.service.IService;
import vip.ql.client.modular.user.entity.ClientUserExt;

/**
 * C端用户扩展Service接口
 *
 * @author yubaoshan
 **/
public interface ClientUserExtService extends IService<ClientUserExt> {

    /**
     * 更新用户最新修改密码时间
     *
     * @author xuyuxiang
     * @date 2026/7/10 9:27
     */
    void updatePasswordLastTime(Long userId);

    /**
     * 插入扩展信息
     *
     * @author xuyuxiang
     * @date 2026/7/21 18:48
     */
    ClientUserExt createExtInfo(Long userId, String sourceFromType);
}
