/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.client.feign;

import cn.hutool.json.JSONObject;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import vip.ql.common.consts.FeignConstant;

import java.util.List;

@FeignClient(name = FeignConstant.MEMBER_APP, contextId = "ClientUserFeign", primary = false)
public interface ClientUserFeign {

    @PostMapping("/feign/client/user/getUserByIdWithoutException")
    JSONObject getUserByIdWithoutException(@RequestParam("userId") String userId);

    @PostMapping("/feign/client/user/getUserListByIdListWithoutException")
    List<JSONObject> getUserListByIdListWithoutException(@RequestBody List<String> userIdList);

    @PostMapping("/feign/client/user/getUserByIdWithException")
    JSONObject getUserByIdWithException(@RequestParam("userId") String userId);

    @PostMapping("/feign/client/user/getUserListByIdWithException")
    List<JSONObject> getUserListByIdWithException(@RequestBody List<String> userIdList);

    @PostMapping("/feign/client/user/listUserWithoutCurrent")
    List<JSONObject> listUserWithoutCurrent();

    @PostMapping("/feign/client/user/getOrCreateClientUserExt")
    JSONObject getOrCreateClientUserExt(@RequestParam("userId") String userId);

    @PostMapping("/feign/client/user/userSelector")
    List<JSONObject> userSelector(@RequestParam(value = "searchKey", required = false) String searchKey);
}
