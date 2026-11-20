/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.pay.modular.clientmethod.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import vip.ql.common.pojo.CommonEntity;

/**
 * C端支付方式场景开关。
 */
@Getter
@Setter
@TableName("PAY_CLIENT_METHOD_SWITCH")
public class PayClientMethodSwitch extends CommonEntity {

    @TableId
    @Schema(description = "主键")
    private Long id;

    @Schema(description = "PAY_METHOD 编码")
    private String payMethod;

    @Schema(description = "PAY_SCENE 编码")
    private String payScene;

    @Schema(description = "是否启用")
    private Boolean enabled;
}
