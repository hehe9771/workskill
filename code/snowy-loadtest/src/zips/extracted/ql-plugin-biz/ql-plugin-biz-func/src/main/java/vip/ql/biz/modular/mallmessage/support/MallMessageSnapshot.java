/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.biz.modular.mallmessage.support;

import lombok.Getter;
import lombok.Setter;

import java.util.Date;
import java.util.List;

@Getter
@Setter
public class MallMessageSnapshot {
    private int status;
    private Date sendTime;
    private Date expireTime;
    private int targetType;
    private List<String> targetIds;
}
