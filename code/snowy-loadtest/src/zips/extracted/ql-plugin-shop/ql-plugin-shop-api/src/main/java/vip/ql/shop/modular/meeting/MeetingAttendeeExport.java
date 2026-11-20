/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.shop.modular.meeting;

import java.util.List;

/**
 * 参会人导出列。表头与运营表一致，性别只出中文。
 **/
public final class MeetingAttendeeExport {

    public static final String MEETING_TITLE = "会议标题";
    public static final String SIGNUP_NO = "报名编号";
    public static final String SIGNUP_TIME = "报名时间";
    public static final String BUYER_USER_CODE = "报名人用户编码";
    public static final String BUYER_NAME = "报名人姓名";
    public static final String USER_CODE = "参会人用户编码";
    public static final String MEMBER_NAME = "参会人姓名";
    public static final String PHONE = "电话";
    public static final String GENDER = "性别";
    public static final String PROVINCE = "省";
    public static final String CITY = "市";
    public static final String DISTRICT = "区";
    public static final String PRODUCT_NAME = "套餐名称";
    public static final String SKU_NAME = "规格";
    public static final String PRICE = "单价";
    public static final String ORDER_NO = "订单号";

    private MeetingAttendeeExport() {
    }

    public static List<String> headers() {
        return List.of(MEETING_TITLE, SIGNUP_NO, SIGNUP_TIME, BUYER_USER_CODE, BUYER_NAME,
                USER_CODE, MEMBER_NAME, PHONE, GENDER, PROVINCE, CITY, DISTRICT,
                PRODUCT_NAME, SKU_NAME, PRICE, ORDER_NO);
    }

    public static String genderLabel(String gender) {
        if ("MALE".equals(gender)) {
            return "男";
        }
        if ("FEMALE".equals(gender)) {
            return "女";
        }
        return "";
    }
}
