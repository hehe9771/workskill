/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.client.modular.relation.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Getter;
import lombok.Setter;

/**
 * C端关系实体
 *
 * @author xuyuxiang
 **/
@Getter
@Setter
@TableName("CLIENT_RELATION")
public class ClientRelation {

    /** id */
    private Long id;

    /** 租户id */
    private String tenantId;

    /** 对象id */
    private String objectId;

    /** 目标id */
    private String targetId;

    /** 分类 */
    private String category;

    /** 扩展信息 */
    private String extJson;
}
