/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.biz.modular.user.service.impl;

import cn.hutool.core.date.DateTime;
import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;
import vip.ql.biz.modular.user.entity.BizUserExt;
import vip.ql.biz.modular.user.mapper.BizUserExtMapper;
import vip.ql.biz.modular.user.service.BizUserExtService;

/**
 * 用户扩展Service接口实现类
 *
 * @author yubaoshan
 **/
@Service
public class BizUserExtServiceImpl extends ServiceImpl<BizUserExtMapper, BizUserExt> implements BizUserExtService {

    /**
     * 记密码更新时间：没有扩展行就新建一条。
     */
    @Override
    public void updatePasswordLastTime(String userId) {
        BizUserExt bizUserExt = this.getOne(new LambdaQueryWrapper<BizUserExt>().eq(BizUserExt::getUserId, userId));
        if(ObjectUtil.isEmpty(bizUserExt)){
            bizUserExt = new BizUserExt();
            bizUserExt.setUserId(userId);
            bizUserExt.setPasswordUpdateTime(DateTime.now());
            this.save(bizUserExt);
        } else {
            bizUserExt.setPasswordUpdateTime(DateTime.now());
            this.updateById(bizUserExt);
        }
    }

    /** 新建人员时补扩展行，来源记在 sourceFromType。 */
    @Override
    public void createExtInfo(String userId, String sourceFromType) {
        BizUserExt bizUserExt = new BizUserExt();
        bizUserExt.setUserId(userId);
        bizUserExt.setSourceFromType(sourceFromType);
        bizUserExt.setPasswordUpdateTime(DateTime.now());
        this.save(bizUserExt);
    }
}
