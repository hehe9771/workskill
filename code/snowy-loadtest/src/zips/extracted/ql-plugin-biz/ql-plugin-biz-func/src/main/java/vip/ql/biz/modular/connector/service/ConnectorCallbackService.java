/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.biz.modular.connector.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import vip.ql.biz.modular.connector.entity.BizConnectorCallback;
import vip.ql.biz.modular.connector.model.ConnectorRetryResult;
import vip.ql.biz.modular.connector.param.ConnectorPageParam;

import java.util.Map;

public interface ConnectorCallbackService {

    Map<String, Object> accept(String systemCode, String callbackCode, Integer appId,
                               String connectorRequestId, String payload, Map<String, String> headers);

    ConnectorRetryResult retryFailed(Long id, Integer limit);

    Page<BizConnectorCallback> page(ConnectorPageParam param);

    BizConnectorCallback detail(Long id);
}
