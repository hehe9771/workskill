/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.biz.modular.mallmessage.support;

import lombok.Getter;
import lombok.Setter;

import java.util.Date;
import java.util.List;

@Getter
@Setter
public class MallMessageDraft {
    private String title;
    private String summary;
    private String content;
    private String messageType;
    private Integer priority;
    private String jumpType;
    private String jumpUrl;
    private String sendMode;
    private Date sendTime;
    private Date expireTime;
    private Date popupExpireTime;
    private Integer targetType;
    private List<String> targetIds;
}

