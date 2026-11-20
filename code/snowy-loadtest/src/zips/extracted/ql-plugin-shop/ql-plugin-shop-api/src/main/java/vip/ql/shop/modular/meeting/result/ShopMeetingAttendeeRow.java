/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.shop.modular.meeting.result;

import com.alibaba.excel.annotation.ExcelProperty;
import lombok.Getter;
import lombok.Setter;
import vip.ql.shop.modular.meeting.MeetingAttendeeExport;

import java.math.BigDecimal;

/**
 * 参会人列表和导出共用一行。没有套餐或订单号时对应字段为空。
 **/
@Getter
@Setter
public class ShopMeetingAttendeeRow {

    @ExcelProperty(value = MeetingAttendeeExport.MEETING_TITLE, index = 0)
    private String meetingTitle;

    @ExcelProperty(value = MeetingAttendeeExport.SIGNUP_NO, index = 1)
    private String signupNo;

    @ExcelProperty(value = MeetingAttendeeExport.SIGNUP_TIME, index = 2)
    private String signupTime;

    @ExcelProperty(value = MeetingAttendeeExport.BUYER_USER_CODE, index = 3)
    private Integer buyerUserCode;

    @ExcelProperty(value = MeetingAttendeeExport.BUYER_NAME, index = 4)
    private String buyerName;

    @ExcelProperty(value = MeetingAttendeeExport.USER_CODE, index = 5)
    private Integer userCode;

    @ExcelProperty(value = MeetingAttendeeExport.MEMBER_NAME, index = 6)
    private String memberName;

    @ExcelProperty(value = MeetingAttendeeExport.PHONE, index = 7)
    private String phone;

    @ExcelProperty(value = MeetingAttendeeExport.GENDER, index = 8)
    private String gender;

    @ExcelProperty(value = MeetingAttendeeExport.PROVINCE, index = 9)
    private String provinceName;

    @ExcelProperty(value = MeetingAttendeeExport.CITY, index = 10)
    private String cityName;

    @ExcelProperty(value = MeetingAttendeeExport.DISTRICT, index = 11)
    private String districtName;

    @ExcelProperty(value = MeetingAttendeeExport.PRODUCT_NAME, index = 12)
    private String productName;

    @ExcelProperty(value = MeetingAttendeeExport.SKU_NAME, index = 13)
    private String skuName;

    @ExcelProperty(value = MeetingAttendeeExport.PRICE, index = 14)
    private BigDecimal price;

    @ExcelProperty(value = MeetingAttendeeExport.ORDER_NO, index = 15)
    private String orderNo;
}
