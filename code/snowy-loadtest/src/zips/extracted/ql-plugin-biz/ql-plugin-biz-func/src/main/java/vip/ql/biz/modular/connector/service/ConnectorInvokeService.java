/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.biz.modular.connector.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import vip.ql.biz.modular.connector.entity.BizConnectorInvoke;
import vip.ql.biz.modular.connector.model.ConnectorInvokeCmd;
import vip.ql.biz.modular.connector.model.ConnectorInvokeResult;
import vip.ql.biz.modular.connector.model.ConnectorRetryResult;
import vip.ql.biz.modular.connector.param.ConnectorPageParam;

public interface ConnectorInvokeService {

    ConnectorInvokeResult invoke(ConnectorInvokeCmd cmd);

    ConnectorRetryResult retryDue(Integer limit);

    Page<BizConnectorInvoke> page(ConnectorPageParam param);

    BizConnectorInvoke detail(Long id);
}
