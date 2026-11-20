/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.shop.modular.meeting;

import cn.hutool.core.util.StrUtil;
import vip.ql.common.exception.CommonException;

import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * 培训会议报名校验。纯规则，不访问数据库。
 */
public final class MeetingSignupRules {

    private MeetingSignupRules() {
    }

    public static int parseCid(String raw) {
        if (raw == null || !raw.matches("\\d{1,9}")) {
            throw new CommonException("用户编码不存在");
        }
        return Integer.valueOf(raw);
    }

    /** 只按 CID 查。keyword 与 cid 的十进制相同，调用方不要再加密电话或按账号查。 */
    public static MeetingMemberQuery memberQuery(String raw) {
        int cid = parseCid(raw);
        return new MeetingMemberQuery(cid, String.valueOf(cid));
    }

    /** 共享查询还会命中账号和手机号。只接受 CID 与输入编码相同的行。 */
    public static void assertFoundCid(Integer foundCid, int requestedCode) {
        if (foundCid == null || foundCid != requestedCode) {
            throw new CommonException("用户编码不存在");
        }
    }

    public static String memberName(String name, String nickname) {
        if (StrUtil.isNotBlank(name)) {
            return name;
        }
        if (StrUtil.isNotBlank(nickname)) {
            return nickname;
        }
        throw new CommonException("该会员没有姓名，不能报名");
    }

    public static void assertEnabled(String userStatus) {
        if (!"ENABLE".equals(userStatus)) {
            throw new CommonException("该会员已停用");
        }
    }

    public static void assertPhone(String phone) {
        if (phone == null || !phone.matches("^1\\d{10}$")) {
            throw new CommonException("请填写正确的手机号");
        }
    }

    public static void assertGender(String gender) {
        if (!"MALE".equals(gender) && !"FEMALE".equals(gender)) {
            throw new CommonException("请选择性别");
        }
    }

    public static void assertRegion(String provinceId, String cityId, String districtId) {
        if (StrUtil.hasBlank(provinceId, cityId, districtId)) {
            throw new CommonException("请选择省市区");
        }
    }

    /** 空表示不限人数。0 和负数不能保存。 */
    public static Integer capacity(Integer capacity) {
        if (capacity == null) {
            return null;
        }
        if (capacity <= 0) {
            throw new CommonException("人数上限必须大于 0");
        }
        return capacity;
    }

    public static void assertSku(String productRequired, Long skuId) {
        if ("Y".equals(productRequired) && skuId == null) {
            throw new CommonException("请选择套餐");
        }
    }

    /** 同一次提交里的会员不能重复。没有参会人不能提交。 */
    public static void assertDistinct(List<Long> memberIds) {
        if (memberIds == null || memberIds.isEmpty()) {
            throw new CommonException("请添加参会人");
        }
        Set<Long> seen = new HashSet<>();
        for (Long memberId : memberIds) {
            if (memberId == null || !seen.add(memberId)) {
                throw new CommonException("参会人重复");
            }
        }
    }

    public static Date effectiveSignupEnd(Date signupEnd, Date meetingStart) {
        return signupEnd;
    }

    public static void assertWindow(Date now, Date signupStart, Date signupEnd, Date meetingStart) {
        if (signupStart != null && now.before(signupStart)) {
            throw new CommonException("报名未开始");
        }
        if (signupEnd != null) {
            if (now.after(signupEnd)) {
                throw new CommonException("报名已截止");
            }
            return;
        }
        if (meetingStart == null || !now.before(meetingStart)) {
            throw new CommonException("报名已截止");
        }
    }

    public static void assertSchedule(Date start, Date end, Date signupStart, Date signupEnd) {
        if (start == null || end == null || !end.after(start)) {
            throw new CommonException("会议结束时间必须晚于开始时间");
        }
        if (signupStart != null && !signupStart.before(start)) {
            throw new CommonException("报名开始必须早于会议开始");
        }
        if (signupEnd != null && !signupEnd.before(start)) {
            throw new CommonException("报名结束必须早于会议开始");
        }
        if (signupStart != null && signupEnd != null && !signupEnd.after(signupStart)) {
            throw new CommonException("报名结束必须晚于报名开始");
        }
    }
}
