/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.signin.modular.userdraw.service.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import vip.ql.common.exception.CommonException;
import vip.ql.signin.api.support.SignInAccountSupport;
import vip.ql.signin.modular.packagesign.service.SignInPackageService;
import vip.ql.signin.modular.userdraw.entity.MemberSignInUserDraw;
import vip.ql.signin.modular.userdraw.mapper.MemberSignInUserDrawMapper;
import vip.ql.signin.modular.userdraw.service.SignInAutoDrawService;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.List;

/**
 * 到点后抢行再按 BALANCE → COMMISSION → SUBSIDY 抽完当日剩余。
 */
@Slf4j
@Service
public class SignInAutoDrawServiceImpl implements SignInAutoDrawService {

    @Resource
    private MemberSignInUserDrawMapper memberSignInUserDrawMapper;
    @Resource
    private SignInPackageService signInPackageService;

    @Override
    public void runDue(LocalDateTime now) {
        LocalDate today = now.toLocalDate();
        LocalTime nowTime = now.toLocalTime();
        List<MemberSignInUserDraw> rows = memberSignInUserDrawMapper.selectList(
                new LambdaQueryWrapper<MemberSignInUserDraw>()
                        .isNotNull(MemberSignInUserDraw::getAutoDrawTime)
                        .ne(MemberSignInUserDraw::getAutoDrawTime, "")
                        .and(w -> w.isNull(MemberSignInUserDraw::getLastAutoDrawDate)
                                .or()
                                .lt(MemberSignInUserDraw::getLastAutoDrawDate, today)));
        for (MemberSignInUserDraw row : rows) {
            if (!isDueClock(row.getAutoDrawTime(), nowTime)) {
                continue;
            }
            int claimed = memberSignInUserDrawMapper.claimAutoDraw(row.getId(), today);
            if (claimed == 0) {
                continue;
            }
            for (String account : SignInAccountSupport.ACCOUNTS) {
                drainZone(row.getUserId(), account);
            }
        }
    }

    private static boolean isDueClock(String autoDrawTime, LocalTime nowTime) {
        if (StrUtil.isBlank(autoDrawTime)) {
            return false;
        }
        try {
            return !LocalTime.parse(autoDrawTime).isAfter(nowTime);
        } catch (DateTimeParseException ex) {
            return false;
        }
    }

    private void drainZone(Long userId, String account) {
        while (true) {
            try {
                signInPackageService.signIn(userId, account);
            } catch (CommonException ex) {
                log.warn("auto-draw skip userId={} account={} msg={}", userId, account, ex.getMessage());
                break;
            }
        }
    }
}
