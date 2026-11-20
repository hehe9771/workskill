/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.signin.api.support;

/**
 * 签到包发放：序号去重与是否发包。
 *
 * @author lyq
 */
public final class GrantSignPackageSupport {

    private GrantSignPackageSupport() {}

    /** 空或非法序号视为第 1 次体验，兼容旧调用。 */
    public static int normalizeExperienceSeq(Integer experienceSeq) {
        return experienceSeq == null || experienceSeq < 1 ? 1 : experienceSeq;
    }

    /** 同一 orderId+productId 下，null seq 与 1 视为同一包。 */
    public static boolean isSameGrantKey(Integer existingSeq, Integer incomingSeq) {
        return normalizeExperienceSeq(existingSeq) == normalizeExperienceSeq(incomingSeq);
    }

    /**
     * 商品开关 firstOrderRedPacket=Y 且次数>0 才发包。
     */
    public static boolean shouldGrant(String firstOrderRedPacket, Integer signTimes) {
        return "Y".equalsIgnoreCase(firstOrderRedPacket)
                && signTimes != null
                && signTimes > 0;
    }

    /**
     * 体验槽位为空不发包，不能拿商品级次数/比例顶替。
     */
    public static boolean shouldGrant(String firstOrderRedPacket, Object slot, Integer slotSignTimes) {
        return slot != null && shouldGrant(firstOrderRedPacket, slotSignTimes);
    }
}
