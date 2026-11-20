/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.biz.modular.user.provider;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.json.JSONObject;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import vip.ql.biz.api.BizUserApi;
import vip.ql.biz.modular.user.param.BizUserSelectorUserParam;
import vip.ql.biz.modular.user.service.BizUserService;

/**
 * 用户API接口提供者
 *
 * @author xuyuxiang
 **/
@Service
public class BizUserApiProvider implements BizUserApi {

    @Resource
    private BizUserService bizUserService;

    @SuppressWarnings("ALL")
    @Override
    public Page<JSONObject> userSelector(String orgId, String searchKey) {
        BizUserSelectorUserParam bizUserSelectorUserParam = new BizUserSelectorUserParam();
        bizUserSelectorUserParam.setOrgId(orgId);
        bizUserSelectorUserParam.setSearchKey(searchKey);
        return BeanUtil.toBean(bizUserService.userSelector(bizUserSelectorUserParam), Page.class);
    }

}
