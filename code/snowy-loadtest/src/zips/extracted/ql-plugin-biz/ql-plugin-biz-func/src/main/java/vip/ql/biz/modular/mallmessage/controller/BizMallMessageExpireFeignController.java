/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.biz.modular.mallmessage.controller;

import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;
import vip.ql.biz.modular.mallmessage.service.BizMallMessageService;

import java.util.Date;

/**
 * 供 web 定时任务调用的到期处理入口。
 */
@RestController
public class BizMallMessageExpireFeignController {

    @Resource
    private BizMallMessageService bizMallMessageService;

    @PostMapping("/feign/biz/mallMessage/expireDue")
    public Integer expireDue() {
        return bizMallMessageService.expireDue(new Date());
    }
}
