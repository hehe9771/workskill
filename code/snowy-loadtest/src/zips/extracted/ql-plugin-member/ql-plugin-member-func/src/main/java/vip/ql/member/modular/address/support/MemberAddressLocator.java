/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.member.modular.address.support;

import cn.hutool.core.util.StrUtil;
import cn.hutool.http.HttpRequest;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import vip.ql.dev.api.DevConfigApi;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 用腾讯地图把收货地址转成 GCJ-02 经纬度。失败时返回空，地址仍可保存。
 */
@Slf4j
@Component
public class MemberAddressLocator {

    static final String MAP_KEY = "QL_MAP_TENCENT_KEY";
    private static final String GEOCODE_URL = "https://apis.map.qq.com/ws/geocoder/v1/";
    private static final int CACHE_LIMIT = 200;

    private final Map<String, double[]> cache = new ConcurrentHashMap<>();

    @Resource
    private DevConfigApi devConfigApi;

    /** 成功时返回 [lat, lng]。 */
    public double[] locate(String address) {
        String trimmed = StrUtil.trim(address);
        if (StrUtil.isBlank(trimmed)) {
            return null;
        }
        double[] cached = cache.get(trimmed);
        if (cached != null) {
            return cached;
        }
        String key = StrUtil.trim(devConfigApi == null ? null : devConfigApi.getValueByKey(MAP_KEY));
        if (StrUtil.isBlank(key)) {
            log.warn("收货地址跳过地理编码，未配置 {}", MAP_KEY);
            return null;
        }
        try {
            String body = HttpRequest.get(GEOCODE_URL)
                    .form("address", trimmed)
                    .form("key", key)
                    .timeout(4000)
                    .execute()
                    .body();
            double[] point = parseLocation(body);
            if (point != null && cache.size() < CACHE_LIMIT) {
                cache.put(trimmed, point);
            }
            return point;
        } catch (RuntimeException ex) {
            log.warn("收货地址地理编码失败 address={}", trimmed, ex);
            return null;
        }
    }

    public static double[] parseLocation(String body) {
        if (!JSONUtil.isTypeJSONObject(body)) {
            return null;
        }
        JSONObject obj = JSONUtil.parseObj(body);
        if (obj.getInt("status", -1) != 0) {
            return null;
        }
        JSONObject location = obj.getByPath("result.location", JSONObject.class);
        if (location == null) {
            return null;
        }
        Double lat = location.getDouble("lat");
        Double lng = location.getDouble("lng");
        if (lat == null || lng == null) {
            return null;
        }
        return new double[] {lat, lng};
    }
}
