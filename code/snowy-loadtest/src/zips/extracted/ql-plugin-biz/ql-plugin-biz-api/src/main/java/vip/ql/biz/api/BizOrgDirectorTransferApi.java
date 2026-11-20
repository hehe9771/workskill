/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.biz.api;

import cn.hutool.json.JSONObject;

import java.util.List;

/**
 * 机构主管权限转移Api
 *
 * @author yubaoshan
 **/
public interface BizOrgDirectorTransferApi {

    /**
     * 获取指定用户作为机构主管的机构数量
     *
     * @author yubaoshan
     * @date 2026/7/3 10:06
     */
    long getOrgDirectorCount(String userId);

    /**
     * 获取指定用户作为机构主管的机构明细列表
     *
     * @author yubaoshan
     * @date 2026/6/22 18:42
     */
    List<JSONObject> getOrgDirectorDetailList(String userId);

    /**
     * 执行机构主管权限转移
     *
     * @param sourceUserId 源用户ID
     * @param targetUserId 目标用户ID（删除模式下可为null）
     * @param transferMode 转移模式：TRANSFER、COPY、DELETE
     * @param transferAll  是否全部转移
     * @param selectedIds  选中的资源ID列表（transferAll为true时可为空）
     * @author yubaoshan
     * @date 2026/6/26 9:24
     */
    void executeOrgDirectorTransfer(String sourceUserId, String targetUserId, String transferMode,
                                    boolean transferAll, List<String> selectedIds);
}
