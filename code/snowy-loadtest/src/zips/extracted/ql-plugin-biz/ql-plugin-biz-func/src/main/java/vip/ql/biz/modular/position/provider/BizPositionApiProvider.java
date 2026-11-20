/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.biz.modular.position.provider;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.json.JSONObject;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import vip.ql.biz.api.BizPositionApi;
import vip.ql.biz.modular.position.param.BizPositionSelectorPositionParam;
import vip.ql.biz.modular.position.service.BizPositionService;

/**
 * 职位API接口提供者
 *
 * @author xuyuxiang
 **/
@Service
public class BizPositionApiProvider implements BizPositionApi {

    @Resource
    private BizPositionService bizPositionService;

    @SuppressWarnings("ALL")
    @Override
    public Page<JSONObject> positionSelector(String orgId, String searchKey) {
        BizPositionSelectorPositionParam bizPositionSelectorPositionParam = new BizPositionSelectorPositionParam();
        bizPositionSelectorPositionParam.setOrgId(orgId);
        bizPositionSelectorPositionParam.setSearchKey(searchKey);
        return BeanUtil.toBean(bizPositionService.positionSelector(bizPositionSelectorPositionParam), Page.class);
    }
}
