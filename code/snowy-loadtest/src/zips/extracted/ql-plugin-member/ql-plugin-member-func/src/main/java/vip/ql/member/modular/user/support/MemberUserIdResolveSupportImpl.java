/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.member.modular.user.support;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Component;
import vip.ql.member.modular.user.entity.MemberClientUser;
import vip.ql.member.modular.user.mapper.MemberClientUserMapper;

import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * 后台用户编号解析实现：CID 优先，未命中再按雪花 ID 回退。
 *
 * @author lyq
 */
@Component("memberUserIdResolveSupport")
public class MemberUserIdResolveSupportImpl implements MemberUserIdResolveSupport {

    @Resource
    private MemberClientUserMapper memberClientUserMapper;

    @Override
    public String resolveToInternalId(String input) {
        Long id = resolveToInternalIdLong(input);
        return id == null ? null : String.valueOf(id);
    }

    @Override
    public Long resolveToInternalIdLong(String input) {
        if (StrUtil.isBlank(input)) {
            return null;
        }
        String trimmed = input.trim();
        Integer cid = tryParseCid(trimmed);
        if (cid != null) {
            MemberClientUser byCid = memberClientUserMapper.selectOne(new LambdaQueryWrapper<MemberClientUser>()
                    .select(MemberClientUser::getId)
                    .eq(MemberClientUser::getCid, cid)
                    .last("LIMIT 1"));
            if (byCid != null && byCid.getId() != null) {
                return byCid.getId();
            }
        }
        Long snowflakeId = tryParseLong(trimmed);
        if (snowflakeId == null) {
            return null;
        }
        MemberClientUser byId = memberClientUserMapper.selectOne(new LambdaQueryWrapper<MemberClientUser>()
                .select(MemberClientUser::getId)
                .eq(MemberClientUser::getId, snowflakeId)
                .last("LIMIT 1"));
        return byId == null ? null : byId.getId();
    }

    @Override
    public String resolveForFilter(String input) {
        if (StrUtil.isBlank(input)) {
            return null;
        }
        String id = resolveToInternalId(input);
        return id == null ? "" : id;
    }

    @Override
    public Long resolveForFilter(Long input) {
        if (input == null) {
            return null;
        }
        String resolved = resolveForFilter(String.valueOf(input));
        if (StrUtil.isBlank(resolved)) {
            return 0L;
        }
        return Long.valueOf(resolved);
    }

    @Override
    public Map<Long, Integer> mapCidByLongIds(Collection<Long> userIds) {
        Map<Long, Integer> result = new HashMap<>();
        if (userIds == null || userIds.isEmpty()) {
            return result;
        }
        mapCidByUserIds(userIds.stream().filter(Objects::nonNull).map(String::valueOf).toList())
                .forEach((k, v) -> result.put(Long.valueOf(k), v));
        return result;
    }

    @Override
    public Map<String, Integer> mapCidByUserIds(Collection<String> userIds) {
        Map<String, Integer> result = new HashMap<>();
        if (userIds == null || userIds.isEmpty()) {
            return result;
        }
        List<Long> ids = userIds.stream()
                .filter(StrUtil::isNotBlank)
                .map(this::tryParseLong)
                .filter(Objects::nonNull)
                .distinct()
                .toList();
        if (ids.isEmpty()) {
            return result;
        }
        memberClientUserMapper.selectList(new LambdaQueryWrapper<MemberClientUser>()
                        .select(MemberClientUser::getId, MemberClientUser::getCid)
                        .in(MemberClientUser::getId, ids))
                .forEach(u -> {
                    if (u.getCid() != null && u.getId() != null) {
                        result.put(String.valueOf(u.getId()), u.getCid());
                    }
                });
        return result;
    }

    private Integer tryParseCid(String input) {
        if (!StrUtil.isNumeric(input)) {
            return null;
        }
        if (input.length() > 10) {
            return null;
        }
        try {
            long value = Long.parseLong(input);
            if (value < Integer.MIN_VALUE || value > Integer.MAX_VALUE) {
                return null;
            }
            return (int) value;
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private Long tryParseLong(String input) {
        if (!StrUtil.isNumeric(input)) {
            return null;
        }
        try {
            return Long.parseLong(input);
        } catch (NumberFormatException e) {
            return null;
        }
    }
}
