/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.biz.modular.user.service;

import com.baomidou.mybatisplus.extension.service.IService;
import vip.ql.biz.modular.user.entity.BizUserExt;

/**
 * 用户扩展Service接口
 *
 * @author yubaoshan
 **/
public interface BizUserExtService extends IService<BizUserExt> {

    /**
     * 更新用户最新修改密码时间
     *
     * @author xuyuxiang
     * @date 2026/7/11 10:54
     */
    void updatePasswordLastTime(String userId);

    /**
     * 插入扩展信息
     *
     * @author xuyuxiang
     * @date 2026/8/4 10:54
     */
    void createExtInfo(String userId, String sourceFromType);
}
