/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.biz.modular.connector.spi;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ConnectorCallbackContext {

    private Long recordId;

    private Integer appId;

    private String systemCode;

    private String callbackCode;

    private String connectorRequestId;

    private String payload;
}
