/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.biz.modular.org.provider;

import cn.hutool.core.util.ObjectUtil;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Component;
import vip.ql.biz.api.BizOrgDirectorTransferApi;
import vip.ql.biz.modular.org.entity.BizOrg;
import vip.ql.biz.modular.org.service.BizOrgService;
import vip.ql.sys.provider.SysTransferResourceProvider;
import vip.ql.common.enums.CommonTransferModeEnum;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 机构主管资源转移提供者
 *
 * @author yubaoshan
 */
@Component("bizOrgDirectorTransferApiProvider")
public class BizOrgDirectorTransferProvider implements SysTransferResourceProvider, BizOrgDirectorTransferApi {

    @Resource
    private BizOrgService bizOrgService;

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
        return bizOrgService.count(new LambdaQueryWrapper<BizOrg>()
                .eq(BizOrg::getDirectorId, userId));
    }

    @Override
    public List<JSONObject> getDetailList(String userId) {
        List<BizOrg> orgList = bizOrgService.list(new LambdaQueryWrapper<BizOrg>()
                .eq(BizOrg::getDirectorId, userId)
                .select(BizOrg::getId, BizOrg::getName, BizOrg::getCode));
        return orgList.stream().map(org -> {
            JSONObject obj = new JSONObject();
            obj.set("id", org.getId());
            obj.set("name", org.getName());
            obj.set("code", org.getCode());
            return obj;
        }).collect(Collectors.toList());
    }

    @Override
    public void executeTransfer(String sourceUserId, String targetUserId, String transferMode,
                                boolean transferAll, List<String> selectedIds) {
        LambdaQueryWrapper<BizOrg> queryWrapper = new LambdaQueryWrapper<BizOrg>()
                .eq(BizOrg::getDirectorId, sourceUserId);
        if (!transferAll && ObjectUtil.isNotEmpty(selectedIds)) {
            queryWrapper.in(BizOrg::getId, selectedIds);
        }
        List<BizOrg> orgList = bizOrgService.list(queryWrapper);
        if (ObjectUtil.isEmpty(orgList)) {
            return;
        }
        if (CommonTransferModeEnum.DELETE.getValue().equals(transferMode)) {
            orgList.forEach(org -> org.setDirectorId(null));
        } else {
            orgList.forEach(org -> org.setDirectorId(targetUserId));
        }
        bizOrgService.updateBatchById(orgList);
    }

    @Override
    public long getOrgDirectorCount(String userId) {
        return getCount(userId);
    }

    @Override
    public List<JSONObject> getOrgDirectorDetailList(String userId) {
        return getDetailList(userId);
    }

    @Override
    public void executeOrgDirectorTransfer(String sourceUserId, String targetUserId, String transferMode,
                                           boolean transferAll, List<String> selectedIds) {
        executeTransfer(sourceUserId, targetUserId, transferMode, transferAll, selectedIds);
    }
}
