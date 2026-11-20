/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.biz.core.listener;

import cn.hutool.json.JSONArray;
import cn.hutool.json.JSONObject;
import jakarta.annotation.Resource;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Component;
import vip.ql.biz.core.enums.BizDataTypeEnum;
import vip.ql.biz.modular.org.service.BizOrgService;
import vip.ql.common.listener.CommonDataChangeListener;

import java.util.List;

/**
 * 业务模块数据变化侦听器
 * 监听其他模块（如sys）对共享表的变更，同步清除biz模块缓存
 *
 * @author yubaoshan
 **/
@Component
public class BizDataChangeListener implements CommonDataChangeListener {

    @Lazy
    @Resource
    private BizOrgService bizOrgService;

    @Override
    public void doAddWithDataId(String dataType, String dataId) {
        if(dataType.equals(BizDataTypeEnum.ORG.getValue())) {
            bizOrgService.clearOrgCache();
        }
    }

    @Override
    public void doAddWithDataIdList(String dataType, List<String> dataIdList) {
        if(dataType.equals(BizDataTypeEnum.ORG.getValue())) {
            bizOrgService.clearOrgCache();
        }
    }

    @Override
    public void doAddWithData(String dataType, JSONObject jsonObject) {
    }

    @Override
    public void doAddWithDataList(String dataType, JSONArray jsonArray) {
    }

    @Override
    public void doUpdateWithDataId(String dataType, String dataId) {
        if(dataType.equals(BizDataTypeEnum.ORG.getValue())) {
            bizOrgService.clearOrgCache();
        }
    }

    @Override
    public void doUpdateWithDataIdList(String dataType, List<String> dataIdList) {
        if(dataType.equals(BizDataTypeEnum.ORG.getValue())) {
            bizOrgService.clearOrgCache();
        }
    }

    @Override
    public void doUpdateWithData(String dataType, JSONObject jsonObject) {
    }

    @Override
    public void doUpdateWithDataList(String dataType, JSONArray jsonArray) {
    }

    @Override
    public void doDeleteWithDataId(String dataType, String dataId) {
    }

    @Override
    public void doDeleteWithDataIdList(String dataType, List<String> dataIdList) {
        if(dataType.equals(BizDataTypeEnum.ORG.getValue())) {
            bizOrgService.clearOrgCache();
        }
    }
}
