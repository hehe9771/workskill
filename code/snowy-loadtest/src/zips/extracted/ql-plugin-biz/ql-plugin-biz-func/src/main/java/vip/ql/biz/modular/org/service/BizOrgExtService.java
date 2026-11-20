/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.biz.modular.org.service;

import com.baomidou.mybatisplus.extension.service.IService;
import vip.ql.biz.modular.org.entity.BizOrgExt;

/**
 * 机构扩展Service接口
 *
 * @author yubaoshan
 **/
public interface BizOrgExtService extends IService<BizOrgExt> {

    /**
     * 插入扩展信息
     *
     * @author xuyuxiang
     * @date 2026/8/14 10:15
     */
    void createExtInfo(String orgId, String sourceFromType);
}
