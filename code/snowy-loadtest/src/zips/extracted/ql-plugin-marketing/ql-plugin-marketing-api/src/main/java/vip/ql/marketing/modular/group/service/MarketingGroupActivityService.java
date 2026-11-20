/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.marketing.modular.group.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import vip.ql.marketing.modular.group.entity.MarketingGroupActivity;
import vip.ql.marketing.modular.group.entity.MarketingGroupParticipant;
import vip.ql.marketing.modular.group.entity.MarketingGroupRecord;
import vip.ql.marketing.modular.group.param.*;
import vip.ql.marketing.modular.group.result.MarketingGroupStatisticsResult;

import java.util.List;

/**
 * 营销拼团活动服务
 *
 * @author lyq
 */
public interface MarketingGroupActivityService extends IService<MarketingGroupActivity> {

    Page<MarketingGroupActivity> page(MarketingGroupActivityPageParam param);

    void add(MarketingGroupActivityAddParam param);

    void edit(MarketingGroupActivityEditParam param);

    void delete(List<MarketingGroupActivityIdParam> paramList);

    MarketingGroupActivity detail(MarketingGroupActivityIdParam param);

    void copy(MarketingGroupActivityIdParam param);

    void changeListingStatus(MarketingGroupChangeListingParam param);

    MarketingGroupStatisticsResult statistics(MarketingGroupActivityIdParam param);

    Page<MarketingGroupRecord> recordPage(MarketingGroupRecordPageParam param);

    Page<MarketingGroupParticipant> participantPage(MarketingGroupParticipantPageParam param);

    MarketingGroupActivity queryEntity(Long id);
}
