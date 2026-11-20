/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.marketing.modular.points.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import vip.ql.marketing.modular.points.entity.MarketingPointsSignConfig;
import vip.ql.marketing.modular.points.entity.MarketingPointsSignLog;
import vip.ql.marketing.modular.points.param.MarketingPointsSignConfigSaveParam;
import vip.ql.marketing.modular.points.param.MarketingPointsSignLogPageParam;
import vip.ql.marketing.modular.points.result.MarketingPointsSignStatusResult;

/**
 * 营销积分签到服务
 *
 * @author lyq
 */
public interface MarketingPointsSignService {

    MarketingPointsSignConfig detail();

    void save(MarketingPointsSignConfigSaveParam param);

    Page<MarketingPointsSignLog> logPage(MarketingPointsSignLogPageParam param);

    MarketingPointsSignStatusResult clientStatus(Long userId);

    MarketingPointsSignStatusResult clientSign(Long userId);

    Page<MarketingPointsSignLog> clientLogs(Long userId, MarketingPointsSignLogPageParam param);
}
