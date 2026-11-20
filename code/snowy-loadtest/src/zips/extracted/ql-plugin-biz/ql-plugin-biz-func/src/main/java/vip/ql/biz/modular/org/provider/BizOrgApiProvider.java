/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.biz.modular.org.provider;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.json.JSONObject;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import vip.ql.biz.api.BizOrgApi;
import vip.ql.biz.modular.org.param.BizOrgSelectorOrgListParam;
import vip.ql.biz.modular.org.param.BizOrgSelectorTreeParam;
import vip.ql.biz.modular.org.service.BizOrgService;

import java.util.List;

/**
 * 组织API接口提供者
 *
 * @author yubaoshan
 **/
@Service
public class BizOrgApiProvider implements BizOrgApi {

    @Resource
    private BizOrgService bizOrgService;

    @Override
    public List<JSONObject> orgTreeSelector(String parentId, String searchKey) {
        BizOrgSelectorTreeParam bizOrgSelectorTreeParam = new BizOrgSelectorTreeParam();
        bizOrgSelectorTreeParam.setParentId(parentId);
        bizOrgSelectorTreeParam.setSearchKey(searchKey);
        return bizOrgService.orgTreeSelector(bizOrgSelectorTreeParam);
    }

    @SuppressWarnings("ALL")
    @Override
    public Page<JSONObject> orgListSelector(String parentId, String searchKey) {
        BizOrgSelectorOrgListParam bizOrgSelectorOrgListParam = new BizOrgSelectorOrgListParam();
        bizOrgSelectorOrgListParam.setParentId(parentId);
        bizOrgSelectorOrgListParam.setSearchKey(searchKey);
        return BeanUtil.toBean(bizOrgService.orgListSelector(bizOrgSelectorOrgListParam), Page.class);
    }
}
