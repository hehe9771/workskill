/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.biz.feign;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import vip.ql.common.consts.FeignConstant;

import java.util.List;

/**
 * 机构主管权限转移Feign
 *
 * @author yubaoshan
 **/
@FeignClient(name = FeignConstant.BIZ_APP, contextId = "BizOrgDirectorTransferFeign")
public interface BizOrgDirectorTransferFeign {

    /**
     * 获取指定用户作为机构主管的机构数量
     *
     * @author yubaoshan
     * @date 2026/6/3 16:15
     **/
    @RequestMapping("/feign/biz/transfer/orgDirector/getCount")
    long getOrgDirectorCount(@RequestParam(value = "userId", required = false) String userId);

    /**
     * 获取指定用户作为机构主管的机构明细列表
     *
     * @author yubaoshan
     * @date 2026/7/19 12:06
     **/
    @RequestMapping("/feign/biz/transfer/orgDirector/getDetailList")
    String getOrgDirectorDetailList(@RequestParam(value = "userId", required = false) String userId);

    /**
     * 执行机构主管权限转移
     *
     * @author yubaoshan
     * @date 2026/6/22 15:06
     **/
    @PostMapping("/feign/biz/transfer/orgDirector/executeTransfer")
    void executeOrgDirectorTransfer(@RequestParam(value = "sourceUserId", required = false) String sourceUserId,
                                    @RequestParam(value = "targetUserId", required = false) String targetUserId,
                                    @RequestParam(value = "transferMode", required = false) String transferMode,
                                    @RequestParam(value = "transferAll", required = false) boolean transferAll,
                                    @RequestBody List<String> selectedIds);
}
