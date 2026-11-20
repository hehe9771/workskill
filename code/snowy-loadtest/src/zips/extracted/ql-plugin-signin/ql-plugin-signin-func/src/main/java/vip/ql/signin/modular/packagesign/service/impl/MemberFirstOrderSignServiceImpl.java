/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.signin.modular.packagesign.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;
import vip.ql.signin.modular.packagesign.entity.MemberFirstOrderSign;
import vip.ql.signin.modular.packagesign.mapper.MemberFirstOrderSignMapper;
import vip.ql.signin.modular.packagesign.service.MemberFirstOrderSignService;

/**
 * 会员首单订单签到服务实现
 *
 * @author lyq
 */
@Service
public class MemberFirstOrderSignServiceImpl extends ServiceImpl<MemberFirstOrderSignMapper, MemberFirstOrderSign>
        implements MemberFirstOrderSignService {
}
