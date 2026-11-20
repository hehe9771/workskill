/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.signin.modular.userdraw.service.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vip.ql.common.enums.CommonDeleteFlagEnum;
import vip.ql.common.exception.CommonException;
import vip.ql.signin.api.param.SignInUserDrawPageParam;
import vip.ql.signin.api.param.SignInUserDrawSaveParam;
import vip.ql.signin.api.result.SignInUserDrawResult;
import vip.ql.signin.modular.userdraw.entity.MemberSignInUserDraw;
import vip.ql.signin.modular.userdraw.mapper.MemberSignInUserDrawMapper;
import vip.ql.signin.modular.userdraw.service.MemberSignInUserDrawService;

import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.Locale;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * 签到用户抽奖名单服务实现
 *
 * @author lyq
 */
@Service
public class MemberSignInUserDrawServiceImpl extends ServiceImpl<MemberSignInUserDrawMapper, MemberSignInUserDraw>
        implements MemberSignInUserDrawService {

    private static final Pattern TIME_PATTERN = Pattern.compile("\\d{2}:\\d{2}");

    @Override
    public Page<SignInUserDrawResult> page(SignInUserDrawPageParam param) {
        long current = param != null && param.getCurrent() != null && param.getCurrent() > 0
                ? param.getCurrent() : 1L;
        long size = param != null && param.getSize() != null && param.getSize() > 0
                ? param.getSize() : 10L;
        LambdaQueryWrapper<MemberSignInUserDraw> wrapper = new LambdaQueryWrapper<>();
        if (param != null) {
            wrapper.eq(param.getUserId() != null, MemberSignInUserDraw::getUserId, param.getUserId());
            wrapper.like(StrUtil.isNotBlank(param.getUserName()), MemberSignInUserDraw::getUserName, param.getUserName());
        }
        wrapper.orderByDesc(MemberSignInUserDraw::getCreateTime);
        Page<MemberSignInUserDraw> source = this.page(new Page<>(current, size), wrapper);
        Page<SignInUserDrawResult> result = new Page<>(source.getCurrent(), source.getSize(), source.getTotal());
        result.setRecords(source.getRecords().stream().map(this::toResult).collect(Collectors.toList()));
        return result;
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void save(SignInUserDrawSaveParam param) {
        if (param == null || param.getUserId() == null) {
            throw new CommonException("用户ID不能为空");
        }
        String override = normalizeOverride(param.getOneClickOverride());
        String time = normalizeTime(param.getAutoDrawTime());
        MemberSignInUserDraw existing = this.baseMapper.selectByUserIdIncludeDeleted(param.getUserId());
        if (existing != null) {
            if (CommonDeleteFlagEnum.DELETED.name().equals(existing.getDeleteFlag())) {
                String userName = StrUtil.isNotBlank(param.getUserName())
                        ? param.getUserName() : existing.getUserName();
                this.baseMapper.restoreDeletedById(existing.getId(), override, time, userName);
                return;
            }
            existing.setOneClickOverride(override);
            existing.setAutoDrawTime(time);
            if (StrUtil.isNotBlank(param.getUserName())) {
                existing.setUserName(param.getUserName());
            }
            this.updateById(existing);
            return;
        }
        MemberSignInUserDraw row = new MemberSignInUserDraw();
        row.setUserId(param.getUserId());
        row.setUserName(param.getUserName());
        row.setOneClickOverride(override);
        row.setAutoDrawTime(time);
        this.save(row);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void delete(SignInUserDrawSaveParam param) {
        if (param == null || param.getId() == null) {
            throw new CommonException("id不能为空");
        }
        this.removeById(param.getId());
    }

    @Override
    public String findOneClickOverride(Long userId) {
        if (userId == null) {
            return null;
        }
        MemberSignInUserDraw row = this.getOne(new LambdaQueryWrapper<MemberSignInUserDraw>()
                .eq(MemberSignInUserDraw::getUserId, userId), false);
        if (row == null || StrUtil.isBlank(row.getOneClickOverride())) {
            return null;
        }
        return row.getOneClickOverride();
    }

    private String normalizeOverride(String raw) {
        if (StrUtil.isBlank(raw)) {
            return null;
        }
        String value = raw.trim().toUpperCase(Locale.ROOT);
        if ("ALLOW".equals(value) || "DENY".equals(value)) {
            return value;
        }
        throw new CommonException("一键覆盖只能是ALLOW或DENY");
    }

    private String normalizeTime(String raw) {
        if (StrUtil.isBlank(raw)) {
            return null;
        }
        String value = raw.trim();
        if (!TIME_PATTERN.matcher(value).matches()) {
            throw new CommonException("自动抽时间格式须为HH:mm");
        }
        try {
            LocalTime.parse(value);
        } catch (DateTimeParseException e) {
            throw new CommonException("自动抽时间格式须为HH:mm");
        }
        return value;
    }

    private SignInUserDrawResult toResult(MemberSignInUserDraw row) {
        SignInUserDrawResult result = new SignInUserDrawResult();
        result.setId(row.getId());
        result.setUserId(row.getUserId());
        result.setUserName(row.getUserName());
        result.setOneClickOverride(row.getOneClickOverride());
        result.setAutoDrawTime(row.getAutoDrawTime());
        result.setLastAutoDrawDate(row.getLastAutoDrawDate());
        return result;
    }
}
