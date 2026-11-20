/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.pay.core.channel.client;

import cn.hutool.core.util.StrUtil;
import cn.hutool.http.HttpRequest;
import cn.hutool.http.HttpResponse;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import org.springframework.stereotype.Component;
import vip.ql.common.exception.CommonException;
import vip.ql.pay.core.util.PayMd5SignUtils;

import java.util.HashMap;
import java.util.Map;

/**
 * 乐刷 HTTP 客户端（不依赖源项目 external 组件，配置来自 pay_plugin_config）
 *
 * @author lyq
 */
@Component
public class LeshuaPayClient {

    public JSONObject query(String apiUrl, String merchantId, String key, String preOrder) {
        Map<String, String> params = new HashMap<>();
        params.put("merchant_id", merchantId);
        params.put("pre_order", preOrder);
        params.put("service", "query_status");
        params.put("sign", PayMd5SignUtils.generateSign(params, key));
        return postForm(apiUrl, params);
    }

    public JSONObject pay(String apiUrl, String merchantId, String key, Map<String, String> bizParams) {
        Map<String, String> params = new HashMap<>(bizParams);
        params.put("merchant_id", merchantId);
        params.put("sign", PayMd5SignUtils.generateSign(params, key));
        return postForm(apiUrl, params);
    }

    public JSONObject refund(String apiUrl, String merchantId, String key, Map<String, String> bizParams) {
        return pay(apiUrl, merchantId, key, bizParams);
    }

    public JSONObject close(String apiUrl, String merchantId, String key, String preOrder) {
        Map<String, String> params = new HashMap<>();
        params.put("merchant_id", merchantId);
        params.put("pre_order", preOrder);
        params.put("sign", PayMd5SignUtils.generateSign(params, key));
        return postForm(apiUrl, params);
    }

    private JSONObject postForm(String apiUrl, Map<String, String> params) {
        if (StrUtil.isBlank(apiUrl)) {
            throw new CommonException("乐刷接口地址未配置（plugin_config.pay_url / refund_url / close_url）");
        }
        Map<String, Object> form = new HashMap<>(params);
        try (HttpResponse response = HttpRequest.post(apiUrl)
                .form(form)
                .timeout(20000)
                .execute()) {
            String body = response.body();
            if (StrUtil.isBlank(body)) {
                throw new CommonException("乐刷接口无响应");
            }
            if (JSONUtil.isTypeJSON(body)) {
                return JSONUtil.parseObj(body);
            }
            // 兼容 form / xml 简单包装
            return JSONUtil.createObj().set("raw", body).set("success", response.isOk());
        } catch (CommonException e) {
            throw e;
        } catch (Exception e) {
            throw new CommonException("乐刷接口调用失败：{}", e.getMessage());
        }
    }
}
