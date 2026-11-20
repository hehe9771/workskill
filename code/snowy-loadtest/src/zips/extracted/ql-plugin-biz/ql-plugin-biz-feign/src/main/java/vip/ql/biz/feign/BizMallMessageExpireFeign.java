/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.biz.feign;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import vip.ql.common.consts.FeignConstant;

/**
 * 商城消息到期处理。调度在 web，数据在 biz。
 */
@FeignClient(name = FeignConstant.BIZ_APP, contextId = "BizMallMessageExpireFeign", primary = false)
public interface BizMallMessageExpireFeign {

    @PostMapping("/feign/biz/mallMessage/expireDue")
    Integer expireDue();
}
