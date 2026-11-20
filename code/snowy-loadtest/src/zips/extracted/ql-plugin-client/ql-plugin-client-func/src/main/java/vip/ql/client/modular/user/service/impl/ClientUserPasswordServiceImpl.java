/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.client.modular.user.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;
import vip.ql.client.modular.user.entity.ClientUserPassword;
import vip.ql.client.modular.user.mapper.ClientUserPasswordMapper;
import vip.ql.client.modular.user.service.ClientUserPasswordService;
import vip.ql.common.util.CommonCryptogramUtil;

import java.util.List;
import java.util.stream.Collectors;

/**
 * C端用户密码Service接口实现类
 *
 * @author yubaoshan
 **/
@Service
public class ClientUserPasswordServiceImpl extends ServiceImpl<ClientUserPasswordMapper, ClientUserPassword> implements ClientUserPasswordService {

    /** 追加一条哈希后的历史密码，供禁止复用旧密码校验。 */
    @Override
    public void insertUserPasswordHistory(Long userId, String newPassword) {
        ClientUserPassword clientUserPassword = new ClientUserPassword();
        clientUserPassword.setUserId(userId);
        clientUserPassword.setPassword(CommonCryptogramUtil.doHashValue(newPassword));
        this.save(clientUserPassword);
    }

    /** 取最近 N 条历史密码哈希，按创建时间倒序。 */
    @Override
    public List<String> getUserPasswordHistoryLimit(Long userId, int limitValue) {
        return this.page(new Page<>(1, limitValue), new LambdaQueryWrapper<ClientUserPassword>()
                        .eq(ClientUserPassword::getUserId, userId).orderByDesc(ClientUserPassword::getCreateTime))
                .getRecords().stream().map(ClientUserPassword::getPassword).collect(Collectors.toList());
    }
}
