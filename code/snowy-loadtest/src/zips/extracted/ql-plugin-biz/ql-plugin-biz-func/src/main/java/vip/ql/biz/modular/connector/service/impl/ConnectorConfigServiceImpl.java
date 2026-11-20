/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.biz.modular.connector.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vip.ql.biz.modular.connector.entity.BizConnectorCredential;
import vip.ql.biz.modular.connector.entity.BizConnectorEndpoint;
import vip.ql.biz.modular.connector.entity.BizConnectorSystem;
import vip.ql.biz.modular.connector.mapper.BizConnectorCredentialMapper;
import vip.ql.biz.modular.connector.mapper.BizConnectorEndpointMapper;
import vip.ql.biz.modular.connector.mapper.BizConnectorSystemMapper;
import vip.ql.biz.modular.connector.param.ConnectorConfigParam;
import vip.ql.biz.modular.connector.param.ConnectorPageParam;
import vip.ql.biz.modular.connector.service.ConnectorConfigService;
import vip.ql.biz.modular.connector.support.ConnectorCrypto;
import vip.ql.biz.modular.connector.support.ConnectorTexts;
import vip.ql.common.exception.CommonException;
import vip.ql.common.page.CommonPageRequest;

import java.util.Set;

@Service
public class ConnectorConfigServiceImpl implements ConnectorConfigService {

    private static final Set<String> SECRET_KEYS = Set.of(
            "headerValue", "password", "token", "accessToken", "secret");

    @Resource
    private BizConnectorSystemMapper systemMapper;

    @Resource
    private BizConnectorEndpointMapper endpointMapper;

    @Resource
    private BizConnectorCredentialMapper credentialMapper;

    @Resource
    private ConnectorCrypto connectorCrypto;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void saveSystem(ConnectorConfigParam param) {
        requireText(param.getSystemName(), "系统名称不能为空");
        requireText(param.getBaseUrl(), "基础地址不能为空");
        int appId = appId(param.getAppId());
        if (findSystem(appId, param.getSystemCode()) != null) {
            throw new CommonException("系统编码已存在：{}", param.getSystemCode());
        }
        BizConnectorSystem entity = new BizConnectorSystem();
        fillSystem(entity, param, appId);
        systemMapper.insert(entity);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void editSystem(ConnectorConfigParam param) {
        BizConnectorSystem entity = requireSystemById(param.getId());
        requireText(param.getSystemName(), "系统名称不能为空");
        requireText(param.getBaseUrl(), "基础地址不能为空");
        int appId = appId(param.getAppId());
        BizConnectorSystem duplicated = findSystem(appId, param.getSystemCode());
        if (duplicated != null && !duplicated.getId().equals(entity.getId())) {
            throw new CommonException("系统编码已存在：{}", param.getSystemCode());
        }
        fillSystem(entity, param, appId);
        systemMapper.updateById(entity);
    }

    @Override
    public BizConnectorSystem systemDetail(Long id) {
        return requireSystemById(id);
    }

    @Override
    public Page<BizConnectorSystem> systemPage(ConnectorPageParam param) {
        QueryWrapper<BizConnectorSystem> wrapper = new QueryWrapper<BizConnectorSystem>().checkSqlInjection();
        if (param.getAppId() != null) {
            wrapper.lambda().eq(BizConnectorSystem::getAppId, param.getAppId());
        }
        if (param.getStatus() != null) {
            wrapper.lambda().eq(BizConnectorSystem::getStatus, param.getStatus());
        }
        if (StrUtil.isNotBlank(param.getKeyword())) {
            wrapper.lambda().and(q -> q.like(BizConnectorSystem::getSystemCode, param.getKeyword())
                    .or().like(BizConnectorSystem::getSystemName, param.getKeyword()));
        }
        wrapper.lambda().orderByDesc(BizConnectorSystem::getCreateTime);
        return systemMapper.selectPage(CommonPageRequest.defaultPage(), wrapper);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void saveEndpoint(ConnectorConfigParam param) {
        requireEndpointFields(param);
        int appId = appId(param.getAppId());
        if (findEndpoint(appId, param.getSystemCode(), param.getApiCode()) != null) {
            throw new CommonException("接口编码已存在：{}", param.getApiCode());
        }
        BizConnectorEndpoint entity = new BizConnectorEndpoint();
        fillEndpoint(entity, param, appId);
        endpointMapper.insert(entity);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void editEndpoint(ConnectorConfigParam param) {
        BizConnectorEndpoint entity = requireEndpointById(param.getId());
        requireEndpointFields(param);
        int appId = appId(param.getAppId());
        BizConnectorEndpoint duplicated = findEndpoint(appId, param.getSystemCode(), param.getApiCode());
        if (duplicated != null && !duplicated.getId().equals(entity.getId())) {
            throw new CommonException("接口编码已存在：{}", param.getApiCode());
        }
        fillEndpoint(entity, param, appId);
        endpointMapper.updateById(entity);
    }

    @Override
    public BizConnectorEndpoint endpointDetail(Long id) {
        return requireEndpointById(id);
    }

    @Override
    public Page<BizConnectorEndpoint> endpointPage(ConnectorPageParam param) {
        QueryWrapper<BizConnectorEndpoint> wrapper = new QueryWrapper<BizConnectorEndpoint>().checkSqlInjection();
        if (param.getAppId() != null) {
            wrapper.lambda().eq(BizConnectorEndpoint::getAppId, param.getAppId());
        }
        if (StrUtil.isNotBlank(param.getSystemCode())) {
            wrapper.lambda().eq(BizConnectorEndpoint::getSystemCode, param.getSystemCode());
        }
        if (param.getStatus() != null) {
            wrapper.lambda().eq(BizConnectorEndpoint::getStatus, param.getStatus());
        }
        if (StrUtil.isNotBlank(param.getKeyword())) {
            wrapper.lambda().and(q -> q.like(BizConnectorEndpoint::getApiCode, param.getKeyword())
                    .or().like(BizConnectorEndpoint::getApiName, param.getKeyword()));
        }
        wrapper.lambda().orderByDesc(BizConnectorEndpoint::getCreateTime);
        return endpointMapper.selectPage(CommonPageRequest.defaultPage(), wrapper);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void saveCredential(ConnectorConfigParam param) {
        requireText(param.getAuthType(), "认证类型不能为空");
        int appId = appId(param.getAppId());
        if (findCredentialRow(appId, param.getSystemCode()) != null) {
            throw new CommonException("该系统凭据已存在：{}", param.getSystemCode());
        }
        BizConnectorCredential entity = new BizConnectorCredential();
        fillCredential(entity, param, appId, null);
        credentialMapper.insert(entity);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void editCredential(ConnectorConfigParam param) {
        BizConnectorCredential entity = requireCredentialById(param.getId());
        requireText(param.getAuthType(), "认证类型不能为空");
        int appId = appId(param.getAppId());
        BizConnectorCredential duplicated = findCredentialRow(appId, param.getSystemCode());
        if (duplicated != null && !duplicated.getId().equals(entity.getId())) {
            throw new CommonException("该系统凭据已存在：{}", param.getSystemCode());
        }
        String previous = connectorCrypto.decrypt(entity.getCredentialJson());
        fillCredential(entity, param, appId, previous);
        credentialMapper.updateById(entity);
    }

    @Override
    public BizConnectorCredential credentialDetail(Long id) {
        BizConnectorCredential entity = requireCredentialById(id);
        BizConnectorCredential view = new BizConnectorCredential();
        BeanUtil.copyProperties(entity, view);
        view.setCredentialJson(maskCredential(connectorCrypto.decrypt(entity.getCredentialJson())));
        return view;
    }

    @Override
    public String credentialPlain(Long id) {
        return connectorCrypto.decrypt(requireCredentialById(id).getCredentialJson());
    }

    @Override
    public Page<BizConnectorCredential> credentialPage(ConnectorPageParam param) {
        QueryWrapper<BizConnectorCredential> wrapper = new QueryWrapper<BizConnectorCredential>().checkSqlInjection();
        if (param.getAppId() != null) {
            wrapper.lambda().eq(BizConnectorCredential::getAppId, param.getAppId());
        }
        if (StrUtil.isNotBlank(param.getSystemCode())) {
            wrapper.lambda().eq(BizConnectorCredential::getSystemCode, param.getSystemCode());
        }
        if (StrUtil.isNotBlank(param.getAuthType())) {
            wrapper.lambda().eq(BizConnectorCredential::getAuthType, param.getAuthType());
        }
        if (param.getStatus() != null) {
            wrapper.lambda().eq(BizConnectorCredential::getStatus, param.getStatus());
        }
        wrapper.select(BizConnectorCredential.class, info -> !"credential_json".equals(info.getColumn()));
        wrapper.lambda().orderByDesc(BizConnectorCredential::getCreateTime);
        return credentialMapper.selectPage(CommonPageRequest.defaultPage(), wrapper);
    }

    @Override
    public BizConnectorSystem requireSystem(Integer appId, String systemCode) {
        BizConnectorSystem exact = findSystem(appId(appId), systemCode);
        if (exact == null && appId(appId) != 0) {
            exact = findSystem(0, systemCode);
        }
        if (exact == null || !Integer.valueOf(1).equals(exact.getStatus())) {
            throw new CommonException("外部系统未配置或已停用：{}", systemCode);
        }
        return exact;
    }

    @Override
    public BizConnectorEndpoint requireEndpoint(Integer appId, String systemCode, String apiCode) {
        BizConnectorEndpoint exact = findEndpoint(appId(appId), systemCode, apiCode);
        if (exact == null && appId(appId) != 0) {
            exact = findEndpoint(0, systemCode, apiCode);
        }
        if (exact == null || !Integer.valueOf(1).equals(exact.getStatus())) {
            throw new CommonException("外部接口未配置或已停用：{}", apiCode);
        }
        return exact;
    }

    @Override
    public BizConnectorCredential findCredential(Integer appId, String systemCode) {
        BizConnectorCredential exact = findEnabledCredential(appId(appId), systemCode);
        if (exact == null && appId(appId) != 0) {
            exact = findEnabledCredential(0, systemCode);
        }
        return exact;
    }

    private void fillSystem(BizConnectorSystem entity, ConnectorConfigParam param, int appId) {
        BeanUtil.copyProperties(param, entity, "id");
        entity.setAppId(appId);
        entity.setProtocol(StrUtil.blankToDefault(param.getProtocol(), "HTTP"));
        entity.setAuthType(StrUtil.blankToDefault(param.getAuthType(), "NONE"));
        entity.setStatus(param.getStatus() == null ? 1 : param.getStatus());
        entity.setConnectTimeoutMs(param.getConnectTimeoutMs() == null ? 3000 : param.getConnectTimeoutMs());
        entity.setReadTimeoutMs(param.getReadTimeoutMs() == null ? 10000 : param.getReadTimeoutMs());
        entity.setRetryEnabled(param.getRetryEnabled() == null ? 1 : param.getRetryEnabled());
        entity.setMaxRetryTimes(param.getMaxRetryTimes() == null ? 3 : param.getMaxRetryTimes());
        entity.setEnableAuditLog(param.getEnableAuditLog() == null ? 1 : param.getEnableAuditLog());
    }

    private void fillEndpoint(BizConnectorEndpoint entity, ConnectorConfigParam param, int appId) {
        BeanUtil.copyProperties(param, entity, "id");
        entity.setAppId(appId);
        entity.setHttpMethod(StrUtil.blankToDefault(param.getHttpMethod(), "POST"));
        entity.setRequestFormat(StrUtil.blankToDefault(param.getRequestFormat(), "JSON"));
        entity.setResponseFormat(StrUtil.blankToDefault(param.getResponseFormat(), "JSON"));
        entity.setStatus(param.getStatus() == null ? 1 : param.getStatus());
        entity.setRetryEnabled(normalizeRetry(param.getRetryEnabled()));
    }

    private void fillCredential(BizConnectorCredential entity, ConnectorConfigParam param, int appId, String previousPlain) {
        entity.setAppId(appId);
        entity.setSystemCode(param.getSystemCode());
        entity.setAuthType(param.getAuthType());
        entity.setTokenCacheKey(param.getTokenCacheKey());
        entity.setExpireTime(param.getExpireTime());
        entity.setStatus(param.getStatus() == null ? 1 : param.getStatus());
        String plain = mergeSecret(previousPlain, param.getCredentialJson());
        entity.setCredentialJson(connectorCrypto.encrypt(plain));
    }

    private String mergeSecret(String previousPlain, String incoming) {
        if (StrUtil.isBlank(previousPlain)) {
            return StrUtil.blankToDefault(incoming, "{}");
        }
        JSONObject oldJson = JSONUtil.parseObj(previousPlain);
        JSONObject next = StrUtil.isBlank(incoming) ? new JSONObject() : JSONUtil.parseObj(incoming);
        for (String key : SECRET_KEYS) {
            if (StrUtil.isBlank(next.getStr(key)) || "***".equals(next.getStr(key))) {
                if (oldJson.containsKey(key)) {
                    next.set(key, oldJson.get(key));
                }
            }
        }
        return next.toString();
    }

    private String maskCredential(String plain) {
        if (StrUtil.isBlank(plain)) {
            return "{}";
        }
        JSONObject json = JSONUtil.parseObj(plain);
        for (String key : json.keySet()) {
            if (SECRET_KEYS.contains(key) || ConnectorTexts.sensitiveKey(key)) {
                if (StrUtil.isNotBlank(json.getStr(key))) {
                    json.set(key, "");
                }
            }
        }
        return json.toString();
    }

    private Integer normalizeRetry(Integer retryEnabled) {
        if (retryEnabled == null || retryEnabled < 0) {
            return null;
        }
        return retryEnabled;
    }

    private BizConnectorSystem findSystem(int appId, String systemCode) {
        return systemMapper.selectOne(new QueryWrapper<BizConnectorSystem>().checkSqlInjection()
                .lambda().eq(BizConnectorSystem::getAppId, appId).eq(BizConnectorSystem::getSystemCode, systemCode));
    }

    private BizConnectorEndpoint findEndpoint(int appId, String systemCode, String apiCode) {
        return endpointMapper.selectOne(new QueryWrapper<BizConnectorEndpoint>().checkSqlInjection()
                .lambda().eq(BizConnectorEndpoint::getAppId, appId)
                .eq(BizConnectorEndpoint::getSystemCode, systemCode)
                .eq(BizConnectorEndpoint::getApiCode, apiCode));
    }

    private BizConnectorCredential findCredentialRow(int appId, String systemCode) {
        return credentialMapper.selectOne(new QueryWrapper<BizConnectorCredential>().checkSqlInjection()
                .lambda().eq(BizConnectorCredential::getAppId, appId)
                .eq(BizConnectorCredential::getSystemCode, systemCode));
    }

    private BizConnectorCredential findEnabledCredential(int appId, String systemCode) {
        BizConnectorCredential row = findCredentialRow(appId, systemCode);
        if (row == null || !Integer.valueOf(1).equals(row.getStatus())) {
            return null;
        }
        return row;
    }

    private BizConnectorSystem requireSystemById(Long id) {
        if (ObjectUtil.isEmpty(id)) {
            throw new CommonException("id不能为空");
        }
        BizConnectorSystem entity = systemMapper.selectById(id);
        if (entity == null) {
            throw new CommonException("外部系统不存在，id值为：{}", id);
        }
        return entity;
    }

    private BizConnectorEndpoint requireEndpointById(Long id) {
        if (ObjectUtil.isEmpty(id)) {
            throw new CommonException("id不能为空");
        }
        BizConnectorEndpoint entity = endpointMapper.selectById(id);
        if (entity == null) {
            throw new CommonException("外部接口不存在，id值为：{}", id);
        }
        return entity;
    }

    private BizConnectorCredential requireCredentialById(Long id) {
        if (ObjectUtil.isEmpty(id)) {
            throw new CommonException("id不能为空");
        }
        BizConnectorCredential entity = credentialMapper.selectById(id);
        if (entity == null) {
            throw new CommonException("认证凭据不存在，id值为：{}", id);
        }
        return entity;
    }

    private void requireEndpointFields(ConnectorConfigParam param) {
        requireText(param.getApiCode(), "接口编码不能为空");
        requireText(param.getApiName(), "接口名称不能为空");
        requireText(param.getPath(), "接口路径不能为空");
    }

    private void requireText(String value, String message) {
        if (StrUtil.isBlank(value)) {
            throw new CommonException(message);
        }
    }

    private int appId(Integer appId) {
        return appId == null ? 0 : appId;
    }
}
