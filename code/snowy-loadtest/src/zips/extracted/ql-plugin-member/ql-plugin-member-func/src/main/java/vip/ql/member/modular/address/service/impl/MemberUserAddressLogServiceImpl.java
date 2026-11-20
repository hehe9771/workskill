/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.member.modular.address.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;
import vip.ql.member.modular.address.entity.MemberUserAddressLog;
import vip.ql.member.modular.address.mapper.MemberUserAddressLogMapper;
import vip.ql.member.modular.address.service.MemberUserAddressLogService;

import java.util.List;

/**
 * 会员收货地址操作记录
 */
@Service
public class MemberUserAddressLogServiceImpl extends ServiceImpl<MemberUserAddressLogMapper, MemberUserAddressLog>
        implements MemberUserAddressLogService {

    @Override
    public void saveLog(MemberUserAddressLog log) {
        this.save(log);
    }

    @Override
    public List<MemberUserAddressLog> listByUserId(Long userId) {
        return this.lambdaQuery()
                .eq(MemberUserAddressLog::getUserId, userId)
                .orderByDesc(MemberUserAddressLog::getCreateTime)
                .last("LIMIT 200")
                .list();
    }
}
