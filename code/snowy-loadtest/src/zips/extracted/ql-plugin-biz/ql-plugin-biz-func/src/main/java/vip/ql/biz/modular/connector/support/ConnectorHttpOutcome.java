/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.biz.modular.connector.support;

import lombok.Getter;
import lombok.Setter;

import java.util.Map;

@Getter
@Setter
public class ConnectorHttpOutcome {

    private String url;

    private String method;

    private int status;

    private String body;

    private Map<String, String> headers;

    private String requestId;
}
