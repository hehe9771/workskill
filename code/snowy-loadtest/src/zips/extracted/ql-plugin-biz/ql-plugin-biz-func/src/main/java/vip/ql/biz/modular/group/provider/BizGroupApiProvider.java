/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.biz.modular.group.provider;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.json.JSONObject;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import vip.ql.biz.api.BizGroupApi;
import vip.ql.biz.modular.group.param.BizGroupSelectorParam;
import vip.ql.biz.modular.group.service.BizGroupService;

/**
 * 用户组API接口提供者
 *
 * @author yubaoshan
 **/
@Service
public class BizGroupApiProvider implements BizGroupApi {

    @Resource
    private BizGroupService bizGroupService;

    @SuppressWarnings("ALL")
    @Override
    public Page<JSONObject> groupSelector(String searchKey) {
        BizGroupSelectorParam bizGroupSelectorParam = new BizGroupSelectorParam();
        bizGroupSelectorParam.setSearchKey(searchKey);
        return BeanUtil.toBean(bizGroupService.groupSelector(bizGroupSelectorParam), Page.class);
    }
}
