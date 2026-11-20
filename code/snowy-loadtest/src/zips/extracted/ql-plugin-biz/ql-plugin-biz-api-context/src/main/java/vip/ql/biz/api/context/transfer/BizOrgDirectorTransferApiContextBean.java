/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.biz.api.context.transfer;

import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.stereotype.Component;
import vip.ql.biz.api.BizOrgDirectorTransferApi;
import vip.ql.biz.feign.BizOrgDirectorTransferFeign;

import java.util.List;

/**
 * 机构主管权限转移Api上下文Bean
 *
 * @author yubaoshan
 **/
@Slf4j
@RequiredArgsConstructor
@Component
@ConditionalOnMissingBean(name = "bizOrgDirectorTransferApiProvider")
public class BizOrgDirectorTransferApiContextBean implements BizOrgDirectorTransferApi {

    private final BizOrgDirectorTransferFeign bizOrgDirectorTransferFeign;

    @Override
    public long getOrgDirectorCount(String userId) {
        return this.bizOrgDirectorTransferFeign.getOrgDirectorCount(userId);
    }

    @Override
    public List<JSONObject> getOrgDirectorDetailList(String userId) {
        String feignResp = this.bizOrgDirectorTransferFeign.getOrgDirectorDetailList(userId);
        return JSONUtil.toList(feignResp, JSONObject.class);
    }

    @Override
    public void executeOrgDirectorTransfer(String sourceUserId, String targetUserId, String transferMode,
                                           boolean transferAll, List<String> selectedIds) {
        this.bizOrgDirectorTransferFeign.executeOrgDirectorTransfer(sourceUserId, targetUserId, transferMode,
                transferAll, selectedIds);
    }
}
