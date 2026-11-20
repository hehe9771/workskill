/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.client.modular.user.service.impl;

import cn.hutool.core.date.DateTime;
import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;
import vip.ql.client.core.enums.ClientYesOrNoEnum;
import vip.ql.client.modular.user.entity.ClientUserExt;
import vip.ql.client.modular.user.enums.ClientUserSourceFromTypeEnum;
import vip.ql.client.modular.user.mapper.ClientUserExtMapper;
import vip.ql.client.modular.user.service.ClientUserExtService;
import vip.ql.common.util.CommonCryptogramUtil;
import vip.ql.common.util.CommonOtpUtil;

/**
 * C端用户扩展Service接口实现类
 *
 * @author yubaoshan
 **/
@Service
public class ClientUserExtServiceImpl extends ServiceImpl<ClientUserExtMapper, ClientUserExt> implements ClientUserExtService {

    /**
     * 记密码更新时间：没有扩展行就按系统新增来源补一条。
     */
    @Override
    public void updatePasswordLastTime(Long userId) {
        ClientUserExt clientUserExt = this.getOne(new LambdaQueryWrapper<ClientUserExt>().eq(ClientUserExt::getUserId, userId));
        if(ObjectUtil.isEmpty(clientUserExt)){
            clientUserExt = new ClientUserExt();
            clientUserExt.setUserId(userId);
            clientUserExt.setSourceFromType(ClientUserSourceFromTypeEnum.SYSTEM_ADD.getValue());
            clientUserExt.setPasswordUpdateTime(DateTime.now());
            this.save(clientUserExt);
        } else {
            clientUserExt.setPasswordUpdateTime(DateTime.now());
            this.updateById(clientUserExt);
        }
    }

    /** 新建 C 端扩展：顺带生成加密 OTP 密钥，默认未绑定。 */
    @Override
    public ClientUserExt createExtInfo(Long userId, String sourceFromType) {
        ClientUserExt clientUserExt = new ClientUserExt();
        clientUserExt.setUserId(userId);
        clientUserExt.setSourceFromType(sourceFromType);
        clientUserExt.setPasswordUpdateTime(DateTime.now());
        clientUserExt.setHasBindOtp(ClientYesOrNoEnum.NO.getValue());
        String otpSecretKeyEncrypt = CommonCryptogramUtil.doSm4CbcEncrypt(CommonOtpUtil.generateSecretKey());
        clientUserExt.setOtpSecretKey(otpSecretKeyEncrypt);
        this.save(clientUserExt);
        return clientUserExt;
    }
}
