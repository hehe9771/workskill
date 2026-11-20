/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.biz.modular.org.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;
import vip.ql.biz.modular.org.entity.BizOrgExt;
import vip.ql.biz.modular.org.mapper.BizOrgExtMapper;
import vip.ql.biz.modular.org.service.BizOrgExtService;

/**
 * 机构扩展Service接口实现类
 *
 * @author yubaoshan
 **/
@Service
public class BizOrgExtServiceImpl extends ServiceImpl<BizOrgExtMapper, BizOrgExt> implements BizOrgExtService {

    /** 新建机构扩展行。 */
    @Override
    public void createExtInfo(String orgId, String sourceFromType) {
        BizOrgExt bizOrgExt = new BizOrgExt();
        bizOrgExt.setOrgId(orgId);
        bizOrgExt.setSourceFromType(sourceFromType);
        this.save(bizOrgExt);
    }
}
