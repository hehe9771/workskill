package vip.ql.shop.modular.meeting;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class MeetingAttendeeExportTest {

    @Test
    void exportHeadersMatchOperationsSheet() {
        assertEquals(List.of("会议标题", "报名编号", "报名时间", "报名人用户编码", "报名人姓名",
                "参会人用户编码", "参会人姓名", "电话", "性别", "省", "市", "区",
                "套餐名称", "规格", "单价", "订单号"), MeetingAttendeeExport.headers());
    }

    @Test
    void genderLabel() {
        assertEquals("男", MeetingAttendeeExport.genderLabel("MALE"));
        assertEquals("女", MeetingAttendeeExport.genderLabel("FEMALE"));
    }
}
