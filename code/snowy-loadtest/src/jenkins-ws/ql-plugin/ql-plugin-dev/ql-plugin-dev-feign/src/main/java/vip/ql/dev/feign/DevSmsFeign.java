/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.dev.feign;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import vip.ql.common.consts.FeignConstant;

/**
 * 短信API Feign
 *
 * @author dongxiayu
 */
@FeignClient(name= FeignConstant.WEB_APP, contextId = "DevSmsFeign")
public interface DevSmsFeign {

    /**
     * 动态发送短信（使用系统配置的默认短信引擎）
     *
     * @param phoneNumbers 手机号
     * @param templateCodeOrId 模板id或编码
     * @param paramMap 发送参数
     * @author xuyuxiang
     * @date 2026/7/23 12:36
     */
    /**
     * paramMap 必须是 JSON 字符串。Hutool 的 JSONObject 实现了 Map，Feign 会把它拆成独立查询参数，
     * 服务端按 paramMap 这个名字取不到 smsContent，阿里微云就会报内容为空。
     */
    @PostMapping("/feign/dev/sms/sendDynamicSms")
    void sendDynamicSms(@RequestParam(value = "phoneNumbers",required = false) String phoneNumbers,
                        @RequestParam(value = "templateCodeOrId",required = false) String templateCodeOrId,
                        @RequestParam(value = "paramMap",required = false) String paramMap);

    /* =========阿里云短信========= */

    /**
     * 发送短信
     *
     * @param phoneNumbers 手机号码，支持对多个手机号码发送短信，手机号码之间以半角逗号（,）分隔。
     *                     上限为1000个手机号码。批量调用相对于单条调用及时性稍有延迟。
     * @param signName 短信服务控制台配置且审核通过的短信签名
     * @param templateCode 短信服务控制台配置且审核通过的模板编码
     * @param templateParam 短信模板变量对应的实际值，JSON格式。支持传入多个参数，示例：{"name":"张三","number":"15038****76"}
     * @author xuyuxiang
     * @date 2026/6/27 18:06
     **/
    @PostMapping("/feign/dev/sms/sendSmsAliyun")
    void sendSmsAliyun(@RequestParam(value = "phoneNumbers",required = false) String phoneNumbers,
                       @RequestParam(value = "signName",required = false) String signName,
                       @RequestParam(value = "templateCode",required = false) String templateCode,
                       @RequestParam(value = "templateParam",required = false) String templateParam);

    /* =========腾讯云短信========= */

    /**
     * 发送短信
     *
     * @param phoneNumbers 手机号码，支持对多个手机号码发送短信，手机号码之间以半角逗号（,）分隔。
     *                     上限为1000个手机号码。批量调用相对于单条调用及时性稍有延迟。
     * @param signName 短信服务控制台配置且审核通过的短信签名
     * @param templateCode 短信服务控制台配置且审核通过的模板编码
     * @param templateParam 短信模板变量对应的顺序。支持传入多个参数，逗号拼接，示例："张三,15038****76,进行中"}
     * @author xuyuxiang
     * @date 2026/8/2 11:48
     **/
    @PostMapping("/feign/dev/sms/sendSmsTencent")
    void sendSmsTencent(@RequestParam(value = "phoneNumbers",required = false) String phoneNumbers,
                        @RequestParam(value = "signName",required = false) String signName,
                        @RequestParam(value = "templateCode",required = false) String templateCode,
                        @RequestParam(value = "templateParam",required = false) String templateParam);
}
