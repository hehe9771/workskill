/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.biz.modular.mallmessage.support;

import lombok.Getter;
import lombok.Setter;

import java.util.Set;

@Getter
@Setter
public class MallMessageViewer {
    private String benefitLevel;
    private String identityTag;
    private Long userId;
    private Set<String> roleCodes;
}

