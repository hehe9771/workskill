/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.client.api.context;

import cn.hutool.json.JSONObject;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Component;
import vip.ql.client.ClientUserApi;
import vip.ql.client.feign.ClientUserFeign;

import java.util.List;

@Component
@Primary
@RequiredArgsConstructor
@ConditionalOnMissingBean(name = "clientUserApiProvider")
public class ClientUserApiContextBean implements ClientUserApi {

    private final ClientUserFeign clientUserFeign;

    @Override
    public JSONObject getUserByIdWithoutException(String userId) {
        return clientUserFeign.getUserByIdWithoutException(userId);
    }

    @Override
    public List<JSONObject> getUserListByIdListWithoutException(List<String> userIdList) {
        return clientUserFeign.getUserListByIdListWithoutException(userIdList);
    }

    @Override
    public JSONObject getUserByIdWithException(String userId) {
        return clientUserFeign.getUserByIdWithException(userId);
    }

    @Override
    public List<JSONObject> getUserListByIdWithException(List<String> userIdList) {
        return clientUserFeign.getUserListByIdWithException(userIdList);
    }

    @Override
    public List<JSONObject> listUserWithoutCurrent() {
        return clientUserFeign.listUserWithoutCurrent();
    }

    @Override
    public JSONObject getOrCreateClientUserExt(String userId) {
        return clientUserFeign.getOrCreateClientUserExt(userId);
    }

    @Override
    public List<JSONObject> userSelector(String searchKey) {
        return clientUserFeign.userSelector(searchKey);
    }
}
