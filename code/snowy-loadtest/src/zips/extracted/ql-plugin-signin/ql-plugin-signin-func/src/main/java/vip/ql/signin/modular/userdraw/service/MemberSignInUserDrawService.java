/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.signin.modular.userdraw.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import vip.ql.signin.api.param.SignInUserDrawPageParam;
import vip.ql.signin.api.param.SignInUserDrawSaveParam;
import vip.ql.signin.api.result.SignInUserDrawResult;
import vip.ql.signin.modular.userdraw.entity.MemberSignInUserDraw;

/**
 * 签到用户抽奖名单服务
 */
public interface MemberSignInUserDrawService extends IService<MemberSignInUserDraw> {

    Page<SignInUserDrawResult> page(SignInUserDrawPageParam param);

    void save(SignInUserDrawSaveParam param);

    void delete(SignInUserDrawSaveParam param);

    String findOneClickOverride(Long userId);
}
