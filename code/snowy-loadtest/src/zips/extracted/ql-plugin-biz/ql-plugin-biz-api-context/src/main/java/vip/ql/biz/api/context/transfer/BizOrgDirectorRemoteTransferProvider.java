/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.biz.api.context.transfer;

import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.stereotype.Component;
import vip.ql.biz.api.BizOrgDirectorTransferApi;
import vip.ql.sys.provider.SysTransferResourceProvider;

import java.util.Arrays;
import java.util.List;

/**
 * 机构主管权限转移远程提供者，用于 sys 服务以 Feign 方式调用 biz 服务完成机构主管资源的转移
 *
 * @author yubaoshan
 **/
@Component
@RequiredArgsConstructor
@ConditionalOnMissingBean(name = "bizOrgDirectorTransferApiProvider")
public class BizOrgDirectorRemoteTransferProvider implements SysTransferResourceProvider {

    private final BizOrgDirectorTransferApi bizOrgDirectorTransferApi;

    @Override
    public String getResourceType() {
        return "ORG_DIRECTOR";
    }

    @Override
    public String getResourceTypeName() {
        return "机构主管";
    }

    @Override
    public int getOrder() {
        return 25;
    }

    @Override
    public List<JSONObject> getDetailColumns() {
        return Arrays.asList(
                JSONUtil.createObj().set("title", "机构名称").set("dataIndex", "name"),
                JSONUtil.createObj().set("title", "机构编码").set("dataIndex", "code")
        );
    }

    @Override
    public long getCount(String userId) {
        return bizOrgDirectorTransferApi.getOrgDirectorCount(userId);
    }

    @Override
    public List<JSONObject> getDetailList(String userId) {
        return bizOrgDirectorTransferApi.getOrgDirectorDetailList(userId);
    }

    @Override
    public void executeTransfer(String sourceUserId, String targetUserId, String transferMode,
                                boolean transferAll, List<String> selectedIds) {
        bizOrgDirectorTransferApi.executeOrgDirectorTransfer(sourceUserId, targetUserId, transferMode,
                transferAll, selectedIds);
    }
}
