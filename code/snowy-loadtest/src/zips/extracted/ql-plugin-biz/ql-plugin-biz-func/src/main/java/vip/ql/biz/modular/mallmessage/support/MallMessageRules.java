/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.biz.modular.mallmessage.support;

import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONArray;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import vip.ql.common.exception.CommonException;
import vip.ql.member.modular.user.enums.BeneficiaryMemberRoleMapper;

import java.util.Collection;
import java.util.Date;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.regex.Pattern;

/**
 * 商城站内信发布与可见性规则。
 */
public final class MallMessageRules {

    private static final Pattern MEDIA = Pattern.compile("(?i)<(img|video|audio|iframe)\\b");
    private static final Pattern TAGS = Pattern.compile("<[^>]+>");
    private static final Set<String> AGENT_TAGS = Set.of("DISTRICT_AGENT", "CITY_AGENT", "PROVINCE_AGENT");

    private MallMessageRules() {
    }

    public static MallMessageDraft normalize(MallMessageDraft draft) {
        draft.setTargetType(normalizeTarget(draft.getMessageType(), draft.getTargetType()));
        if ("WAIT".equals(draft.getJumpType())) {
            draft.setJumpUrl("");
        }
        if (!"SCHEDULED".equals(draft.getSendMode())) {
            draft.setSendTime(null);
        }
        return draft;
    }

    public static int normalizeTarget(String messageType, Integer targetType) {
        int type = targetType == null ? 0 : targetType;
        if ("SYSTEM".equals(messageType)) {
            return 0;
        }
        if (("BUSINESS".equals(messageType) || "MEETING".equals(messageType)) && type == 0) {
            return 10;
        }
        return type;
    }

    public static void validate(MallMessageDraft draft) {
        String title = StrUtil.trim(draft.getTitle());
        if (title != null && title.length() > 60) {
            throw new CommonException("消息标题不能超过60字");
        }
        String summary = StrUtil.trim(draft.getSummary());
        if (summary != null && summary.length() > 120) {
            throw new CommonException("摘要不能超过120字");
        }
        if (!hasRichTextContent(draft.getContent())) {
            throw new CommonException("请输入通知正文");
        }
        if ("INTERNAL".equals(draft.getJumpType()) && StrUtil.isBlank(draft.getJumpUrl())) {
            throw new CommonException("请输入跳转地址");
        }
        if ("SCHEDULED".equals(draft.getSendMode()) && draft.getSendTime() == null) {
            throw new CommonException("请选择定时发送时间");
        }
        List<String> targetIds = draft.getTargetIds();
        boolean emptyTargets = targetIds == null || targetIds.isEmpty();
        Integer targetType = draft.getTargetType();
        if (targetType != null && targetType == 10 && emptyTargets) {
            throw new CommonException("请选择用户角色");
        }
        if (targetType != null && targetType == 60 && emptyTargets) {
            throw new CommonException("请选择指定人员");
        }
    }

    public static boolean visible(MallMessageSnapshot message, MallMessageViewer viewer, Date now) {
        if (message.getStatus() != 30) {
            return false;
        }
        Date sendTime = message.getSendTime();
        if (sendTime != null && sendTime.after(now)) {
            return false;
        }
        Date expireTime = message.getExpireTime();
        if (expireTime != null && !expireTime.after(now)) {
            return false;
        }
        int targetType = message.getTargetType();
        List<String> targetIds = message.getTargetIds();
        if (targetType == 0) {
            return true;
        }
        if (targetType == 10) {
            return matchesRole(targetIds, viewer.getRoleCodes());
        }
        if (targetType == 20) {
            return viewer.getIdentityTag() != null && AGENT_TAGS.contains(viewer.getIdentityTag());
        }
        if (targetType == 60) {
            return targetIds != null && targetIds.contains(String.valueOf(viewer.getUserId()));
        }
        return false;
    }

    public static boolean canEdit(int status) {
        return status == 10 || status == 50;
    }

    public static boolean canPublish(int status) {
        return status == 10 || status == 50;
    }

    public static boolean canWithdraw(int status) {
        return status == 30;
    }

    public static String homePushJson(int priority, int displayType, int popupCycle) {
        if (priority < 2) {
            return null;
        }
        return "{\"type\":" + displayType + ",\"popupCycle\":" + popupCycle + "}";
    }

    public static Set<String> collectRoleCodes(String roleCodesJson, String specialIdentity) {
        Set<String> codes = new LinkedHashSet<>();
        if (StrUtil.isNotBlank(specialIdentity)) {
            codes.add(specialIdentity.trim());
        }
        if (StrUtil.isBlank(roleCodesJson) || !JSONUtil.isTypeJSONArray(roleCodesJson)) {
            return codes;
        }
        try {
            JSONArray arr = JSONUtil.parseArray(roleCodesJson);
            for (Object item : arr) {
                if (item instanceof CharSequence) {
                    addRoleCode(codes, String.valueOf(item));
                    continue;
                }
                JSONObject obj = JSONUtil.parseObj(item);
                String status = obj.getStr("status");
                if (StrUtil.isNotBlank(status) && !"active".equalsIgnoreCase(status)) {
                    continue;
                }
                String code = StrUtil.blankToDefault(obj.getStr("beneficiaryCode"),
                        StrUtil.blankToDefault(obj.getStr("roleCode"), obj.getStr("code")));
                addRoleCode(codes, code);
            }
        } catch (Exception ignored) {
            return codes;
        }
        return codes;
    }

    public static boolean matchesRole(Collection<String> targetIds, Collection<String> userRoles) {
        if (targetIds == null || userRoles == null || userRoles.isEmpty()) {
            return false;
        }
        for (String target : targetIds) {
            if (StrUtil.isBlank(target)) {
                continue;
            }
            for (String alias : BeneficiaryMemberRoleMapper.expandFilterCodes(target.trim())) {
                if (userRoles.contains(alias)) {
                    return true;
                }
            }
        }
        return false;
    }

    private static void addRoleCode(Set<String> codes, String code) {
        if (StrUtil.isNotBlank(code)) {
            codes.add(code.trim());
        }
    }

    private static boolean hasRichTextContent(String content) {
        if (content == null) {
            return false;
        }
        if (MEDIA.matcher(content).find()) {
            return true;
        }
        String text = TAGS.matcher(content).replaceAll("").replace("&nbsp;", "");
        return StrUtil.isNotBlank(text);
    }
}
