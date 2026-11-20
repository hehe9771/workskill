/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.biz.modular.mallmessage.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import vip.ql.biz.modular.mallmessage.entity.BizMallMessage;
import vip.ql.biz.modular.mallmessage.param.BizMallMessageIdParam;
import vip.ql.biz.modular.mallmessage.param.BizMallMessagePageParam;
import vip.ql.biz.modular.mallmessage.param.BizMallMessageSaveParam;
import vip.ql.biz.modular.mallmessage.result.BizMallMessageStatsResult;

import java.util.Date;

/**
 * 商城消息Service
 */
public interface BizMallMessageService extends IService<BizMallMessage> {

    Page<BizMallMessage> page(BizMallMessagePageParam param);

    BizMallMessageStatsResult stats();

    BizMallMessage detail(BizMallMessageIdParam param);

    void draft(BizMallMessageSaveParam param);

    void publish(BizMallMessageSaveParam param);

    void withdraw(BizMallMessageIdParam param);

    /**
     * 将已发布且失效时间已到的消息置为已失效。
     *
     * @return 更新条数
     */
    int expireDue(Date now);
}
