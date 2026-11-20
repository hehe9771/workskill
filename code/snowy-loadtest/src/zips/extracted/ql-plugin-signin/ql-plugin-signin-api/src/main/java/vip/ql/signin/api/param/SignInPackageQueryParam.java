/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.signin.api.param;

import lombok.Getter;
import lombok.Setter;

import java.util.Date;
import java.util.List;

/**
 * 签到包查询参数（管理端 / 财务看板 / 会员详情）。
 */
@Getter
@Setter
public class SignInPackageQueryParam {

    private Long userId;
    private List<Long> userIds;
    private Long orderId;
    private List<Long> orderIds;
    private String status;
    private Date createTimeFrom;
    private Date createTimeTo;
    /** 已收货订单的收货时间，仅汇总接口使用 */
    private Date receiptTimeFrom;
    private Date receiptTimeTo;
    /** BALANCE / SUBSIDY / COMMISSION，仅按用户汇总时使用 */
    private String account;
    private Long current;
    private Long size;
}
