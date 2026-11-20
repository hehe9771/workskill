/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.client.modular.user.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Component;
import vip.ql.client.modular.user.entity.ClientUser;
import vip.ql.client.modular.user.mapper.ClientUserMapper;
import vip.ql.common.exception.CommonException;

/**
 * C端用户编号 CID 分配（MAX+1，冲突由调用方重试或唯一索引兜底）
 *
 * @author lyq
 */
@Component
public class ClientUserCidAllocator {

    @Resource
    private ClientUserMapper clientUserMapper;

    public int nextCid() {
        QueryWrapper<ClientUser> wrapper = new QueryWrapper<>();
        wrapper.select("MAX(CID) AS CID");
        ClientUser row = clientUserMapper.selectOne(wrapper);
        Integer max = row == null ? null : row.getCid();
        int next = (max == null ? 0 : max) + 1;
        if (next <= 0) {
            throw new CommonException("用户编号 CID 溢出");
        }
        return next;
    }
}
