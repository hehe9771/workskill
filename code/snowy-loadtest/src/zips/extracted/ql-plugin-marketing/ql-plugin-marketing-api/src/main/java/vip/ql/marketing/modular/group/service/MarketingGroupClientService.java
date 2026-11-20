/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.marketing.modular.group.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import vip.ql.marketing.modular.group.result.MarketingGroupActivityClientResult;
import vip.ql.marketing.modular.group.result.MarketingGroupRecordClientResult;

/**
 * C端拼团Service
 *
 * @author lyq
 */
public interface MarketingGroupClientService {

    Page<MarketingGroupActivityClientResult> activityPage();

    MarketingGroupActivityClientResult activityDetail(Long activityId);

    Page<MarketingGroupRecordClientResult> openRecordPage(Long activityId);

    MarketingGroupRecordClientResult recordDetail(Long recordId);

}
