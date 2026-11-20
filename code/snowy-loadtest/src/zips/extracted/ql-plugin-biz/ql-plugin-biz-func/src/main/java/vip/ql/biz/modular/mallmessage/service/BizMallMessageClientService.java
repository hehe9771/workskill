/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.biz.modular.mallmessage.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import vip.ql.biz.modular.mallmessage.entity.BizMallMessage;
import vip.ql.biz.modular.mallmessage.param.BizMallMessageClientPageParam;
import vip.ql.biz.modular.mallmessage.param.BizMallMessageIdParam;

import java.util.List;

/**
 * C端商城消息
 */
public interface BizMallMessageClientService {

    Page<BizMallMessage> page(Long userId, BizMallMessageClientPageParam param);

    BizMallMessage detail(Long userId, BizMallMessageIdParam param);

    void readAll(Long userId, BizMallMessageClientPageParam param);

    List<BizMallMessage> homePush(Long userId);
}
