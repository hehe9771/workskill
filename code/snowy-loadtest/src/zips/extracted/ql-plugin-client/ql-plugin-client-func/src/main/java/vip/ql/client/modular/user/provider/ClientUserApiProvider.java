/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.client.modular.user.provider;

import cn.dev33.satoken.stp.StpUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import vip.ql.client.ClientUserApi;
import vip.ql.client.modular.user.entity.ClientUser;
import vip.ql.client.modular.user.service.ClientUserService;
import vip.ql.common.exception.CommonException;

import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * 用户API接口提供者
 *
 * @author xuyuxiang
 **/
@Service("clientUserApiProvider")
public class ClientUserApiProvider implements ClientUserApi {

    @Resource
    private ClientUserService clientUserService;

    @Override
    public JSONObject getUserByIdWithoutException(String userId) {
        ClientUser clientUser = clientUserService.getById(parseId(userId));
        if(ObjectUtil.isNotEmpty(clientUser)) {
            return JSONUtil.parseObj(clientUser);
        }
        return null;
    }

    @Override
    public List<JSONObject> getUserListByIdListWithoutException(List<String> userIdList) {
        return clientUserService.listByIds(parseIds(userIdList)).stream().map(JSONUtil::parseObj).collect(Collectors.toList());
    }

    @Override
    public JSONObject getUserByIdWithException(String userId) {
        return JSONUtil.parseObj(clientUserService.queryEntity(parseId(userId)));
    }

    @Override
    public List<JSONObject> getUserListByIdWithException(List<String> userIdList) {
        List<Long> ids = parseIds(userIdList);
        HashSet<Long> userIdSet = CollectionUtil.newHashSet(ids);
        List<ClientUser> clientUserList = clientUserService.listByIds(userIdSet);
        if(clientUserList.size() != userIdSet.size()) {
            throw new CommonException("某用户不存在，id值集合为：{}", userIdSet);
        }
        return clientUserList.stream().map(JSONUtil::parseObj).collect(Collectors.toList());
    }

    @Override
    public List<JSONObject> listUserWithoutCurrent() {
        return clientUserService.list(new LambdaQueryWrapper<ClientUser>()
                .select(ClientUser::getId, ClientUser::getAccount, ClientUser::getName, ClientUser::getAvatar)
                .ne(ClientUser::getId, parseId(String.valueOf(StpUtil.getLoginId()))))
                .stream().map(JSONUtil::parseObj).collect(Collectors.toList());
    }

    @Override
    public JSONObject getOrCreateClientUserExt(String userId) {
        return JSONUtil.parseObj(clientUserService.getOrCreateClientUserExt(parseId(userId)));
    }

    @Override
    public List<JSONObject> userSelector(String searchKey) {
        LambdaQueryWrapper<ClientUser> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.select(ClientUser::getId, ClientUser::getName, ClientUser::getAccount, ClientUser::getAvatar);
        if (ObjectUtil.isNotEmpty(searchKey)) {
            queryWrapper.and(w -> w
                    .like(ClientUser::getName, searchKey)
                    .or().like(ClientUser::getAccount, searchKey));
        }
        queryWrapper.orderByAsc(ClientUser::getSortCode);
        return clientUserService.list(queryWrapper).stream().map(JSONUtil::parseObj).collect(Collectors.toList());
    }

    private static Long parseId(String userId) {
        if (userId == null) {
            return null;
        }
        return Long.valueOf(userId);
    }

    private static List<Long> parseIds(List<String> userIdList) {
        if (userIdList == null) {
            return List.of();
        }
        return userIdList.stream()
                .filter(StrUtil::isNotBlank)
                .map(Long::valueOf)
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
    }
}
