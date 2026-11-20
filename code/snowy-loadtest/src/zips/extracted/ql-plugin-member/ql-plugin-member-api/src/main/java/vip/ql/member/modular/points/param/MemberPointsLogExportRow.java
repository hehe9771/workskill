/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.member.modular.points.param;

import com.alibaba.excel.annotation.ExcelProperty;
import lombok.Getter;
import lombok.Setter;

import java.util.Date;

/**
 * 会员积分流水ExportRow
 */
@Getter
@Setter
public class MemberPointsLogExportRow {

    @ExcelProperty("编号")
    private Long id;

    @ExcelProperty("时间")
    private Date createTime;

    @ExcelProperty("用户编号")
    private Integer cid;

    @ExcelProperty("用户ID")
    private Long userId;

    @ExcelProperty("账号")
    private String account;

    @ExcelProperty("用户名称")
    private String userName;

    @ExcelProperty("场景")
    private String sceneLabel;

    @ExcelProperty("类型描述")
    private String description;

    @ExcelProperty("积分变动")
    private Integer pointsChange;

    @ExcelProperty("变动后积分")
    private Integer afterPoints;

    @ExcelProperty("订单ID")
    private Long orderId;

    @ExcelProperty("订单号")
    private String orderNo;

    @ExcelProperty("业务ID")
    private String bizId;

    @ExcelProperty("支付方式")
    private String payMethod;

    @ExcelProperty("备注")
    private String remark;
}
