/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.client.feign.provider;

import cn.hutool.json.JSONObject;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.RestController;
import vip.ql.client.ClientUserApi;
import vip.ql.client.feign.ClientUserFeign;

import java.util.List;

@RestController
public class ClientUserFeignProvider implements ClientUserFeign {

    @Resource(name = "clientUserApiProvider")
    private ClientUserApi clientUserApi;

    @Override
    public JSONObject getUserByIdWithoutException(String userId) {
        return clientUserApi.getUserByIdWithoutException(userId);
    }

    @Override
    public List<JSONObject> getUserListByIdListWithoutException(List<String> userIdList) {
        return clientUserApi.getUserListByIdListWithoutException(userIdList);
    }

    @Override
    public JSONObject getUserByIdWithException(String userId) {
        return clientUserApi.getUserByIdWithException(userId);
    }

    @Override
    public List<JSONObject> getUserListByIdWithException(List<String> userIdList) {
        return clientUserApi.getUserListByIdWithException(userIdList);
    }

    @Override
    public List<JSONObject> listUserWithoutCurrent() {
        return clientUserApi.listUserWithoutCurrent();
    }

    @Override
    public JSONObject getOrCreateClientUserExt(String userId) {
        return clientUserApi.getOrCreateClientUserExt(userId);
    }

    @Override
    public List<JSONObject> userSelector(String searchKey) {
        return clientUserApi.userSelector(searchKey);
    }
}
