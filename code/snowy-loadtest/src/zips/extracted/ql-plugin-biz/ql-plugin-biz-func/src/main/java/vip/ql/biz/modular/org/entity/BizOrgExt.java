/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.biz.modular.org.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import vip.ql.common.pojo.CommonEntity;

/**
 * 机构扩展实体
 *
 * @author xuyuxiang
 **/
@Getter
@Setter
@TableName("SYS_ORG_EXT")
public class BizOrgExt extends CommonEntity {

    /** id */
    @TableId
    @Schema(description = "id")
    private String id;

    /** 租户id */
    @Schema(description = "租户id")
    private String tenantId;

    /** 机构id */
    @Schema(description = "机构id")
    private String orgId;

    /** 来源类别 */
    @Schema(description = "来源类别")
    private String sourceFromType;

}
