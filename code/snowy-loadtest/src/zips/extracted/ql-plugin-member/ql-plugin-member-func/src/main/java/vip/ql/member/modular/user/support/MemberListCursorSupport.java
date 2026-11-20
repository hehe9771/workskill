/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.member.modular.user.support;

import cn.hutool.core.util.StrUtil;
import vip.ql.common.exception.CommonException;

import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.Date;

/**
 * 会员列表 create_time + id 游标编解码。
 *
 * @author lyq
 */
public final class MemberListCursorSupport {

    private MemberListCursorSupport() {
    }

    public static String encode(Date createTime, Long id) {
        return encode(createTime, id == null ? null : String.valueOf(id));
    }

    public static String encode(Date createTime, String id) {
        if (createTime == null || StrUtil.isBlank(id)) {
            return null;
        }
        // URL 安全 Base64，前端当不透明游标回传即可
        String raw = createTime.getTime() + ":" + id;
        return Base64.getUrlEncoder().withoutPadding()
                .encodeToString(raw.getBytes(StandardCharsets.UTF_8));
    }

    public static Cursor decode(String encoded) {
        if (StrUtil.isBlank(encoded)) {
            return new Cursor(null, null);
        }
        try {
            String raw = new String(Base64.getUrlDecoder().decode(encoded), StandardCharsets.UTF_8);
            int separator = raw.indexOf(':');
            if (separator <= 0 || separator == raw.length() - 1) {
                throw new IllegalArgumentException();
            }
            return new Cursor(new Date(Long.parseLong(raw.substring(0, separator))),
                    raw.substring(separator + 1));
        } catch (Exception e) {
            throw new CommonException("会员列表游标无效");
        }
    }

    public record Cursor(Date createTime, String id) {
    }
}
