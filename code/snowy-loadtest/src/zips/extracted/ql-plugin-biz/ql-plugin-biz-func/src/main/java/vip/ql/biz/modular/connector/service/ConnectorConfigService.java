/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.biz.modular.connector.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import vip.ql.biz.modular.connector.entity.BizConnectorCredential;
import vip.ql.biz.modular.connector.entity.BizConnectorEndpoint;
import vip.ql.biz.modular.connector.entity.BizConnectorSystem;
import vip.ql.biz.modular.connector.param.ConnectorConfigParam;
import vip.ql.biz.modular.connector.param.ConnectorPageParam;

public interface ConnectorConfigService {

    void saveSystem(ConnectorConfigParam param);

    void editSystem(ConnectorConfigParam param);

    BizConnectorSystem systemDetail(Long id);

    Page<BizConnectorSystem> systemPage(ConnectorPageParam param);

    void saveEndpoint(ConnectorConfigParam param);

    void editEndpoint(ConnectorConfigParam param);

    BizConnectorEndpoint endpointDetail(Long id);

    Page<BizConnectorEndpoint> endpointPage(ConnectorPageParam param);

    void saveCredential(ConnectorConfigParam param);

    void editCredential(ConnectorConfigParam param);

    BizConnectorCredential credentialDetail(Long id);

    String credentialPlain(Long id);

    Page<BizConnectorCredential> credentialPage(ConnectorPageParam param);

    BizConnectorSystem requireSystem(Integer appId, String systemCode);

    BizConnectorEndpoint requireEndpoint(Integer appId, String systemCode, String apiCode);

    BizConnectorCredential findCredential(Integer appId, String systemCode);
}
