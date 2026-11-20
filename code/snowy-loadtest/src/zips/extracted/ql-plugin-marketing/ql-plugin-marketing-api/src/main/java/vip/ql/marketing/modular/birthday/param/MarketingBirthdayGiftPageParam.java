/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.marketing.modular.birthday.param;

import lombok.Getter;
import lombok.Setter;

import java.util.Date;

/**
 * 生日有礼分页参数
 **/
@Getter
@Setter
public class MarketingBirthdayGiftPageParam {

    private Integer current;

    private Integer size;

    private String status;

    private String searchKey;

    private Date taskTimeStart;

    private Date taskTimeEnd;

    private String sortField;

    private String sortOrder;
}
