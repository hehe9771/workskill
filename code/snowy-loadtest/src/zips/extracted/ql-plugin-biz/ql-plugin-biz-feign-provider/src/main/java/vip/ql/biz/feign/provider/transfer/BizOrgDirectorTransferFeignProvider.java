/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.biz.feign.provider.transfer;

import cn.hutool.json.JSONUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.RestController;
import vip.ql.biz.api.BizOrgDirectorTransferApi;
import vip.ql.biz.feign.BizOrgDirectorTransferFeign;

import java.util.List;

/**
 * 机构主管权限转移Feign提供者
 *
 * @author yubaoshan
 **/
@Slf4j
@RequiredArgsConstructor
@RestController
public class BizOrgDirectorTransferFeignProvider implements BizOrgDirectorTransferFeign {

    private final BizOrgDirectorTransferApi bizOrgDirectorTransferApi;

    /**
     * 获取指定用户作为机构主管的机构数量
     **/
    @Override
    public long getOrgDirectorCount(String userId) {
        return bizOrgDirectorTransferApi.getOrgDirectorCount(userId);
    }

    /**
     * 获取指定用户作为机构主管的机构明细列表（JSON 字符串）
     **/
    @Override
    public String getOrgDirectorDetailList(String userId) {
        return JSONUtil.toJsonStr(bizOrgDirectorTransferApi.getOrgDirectorDetailList(userId));
    }

    /**
     * 执行机构主管权限转移
     **/
    @Override
    public void executeOrgDirectorTransfer(String sourceUserId, String targetUserId, String transferMode,
                                           boolean transferAll, List<String> selectedIds) {
        bizOrgDirectorTransferApi.executeOrgDirectorTransfer(sourceUserId, targetUserId, transferMode,
                transferAll, selectedIds);
    }
}
