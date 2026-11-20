package vip.ql.signin.core.client;

import cn.hutool.json.JSONObject;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import vip.ql.client.ClientUserApi;
import vip.ql.client.feign.ClientUserFeign;

import java.util.List;

/**
 * 签到服务通过 Feign 读会员手机号。
 */
@Component
@RequiredArgsConstructor
public class SignInClientUserApi implements ClientUserApi {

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
