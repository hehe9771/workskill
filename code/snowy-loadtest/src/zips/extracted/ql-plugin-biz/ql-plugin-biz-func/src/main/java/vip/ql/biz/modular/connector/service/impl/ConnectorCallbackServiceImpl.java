/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.biz.modular.connector.service.impl;

import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import jakarta.annotation.Resource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vip.ql.biz.modular.connector.entity.BizConnectorCallback;
import vip.ql.biz.modular.connector.entity.BizConnectorCredential;
import vip.ql.biz.modular.connector.entity.BizConnectorSystem;
import vip.ql.biz.modular.connector.mapper.BizConnectorCallbackMapper;
import vip.ql.biz.modular.connector.model.ConnectorRetryResult;
import vip.ql.biz.modular.connector.param.ConnectorPageParam;
import vip.ql.biz.modular.connector.service.ConnectorCallbackService;
import vip.ql.biz.modular.connector.service.ConnectorConfigService;
import vip.ql.biz.modular.connector.spi.ConnectorCallbackContext;
import vip.ql.biz.modular.connector.spi.ConnectorCallbackHandler;
import vip.ql.biz.modular.connector.support.ConnectorCrypto;
import vip.ql.biz.modular.connector.support.ConnectorHttpExecutor;
import vip.ql.biz.modular.connector.support.ConnectorTexts;
import vip.ql.common.exception.CommonException;
import vip.ql.common.page.CommonPageRequest;

import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class ConnectorCallbackServiceImpl implements ConnectorCallbackService {

    private static final String RECEIVED = "RECEIVED";
    private static final String SUCCESS = "SUCCESS";
    private static final String DUPLICATE = "DUPLICATE";
    private static final String FAILED = "FAILED";
    private static final String REJECTED = "REJECTED";

    @Resource
    private BizConnectorCallbackMapper callbackMapper;

    @Resource
    private ConnectorConfigService connectorConfigService;

    @Resource
    private ConnectorCrypto connectorCrypto;

    @Resource
    private ConnectorHttpExecutor connectorHttpExecutor;

    @Autowired(required = false)
    private List<ConnectorCallbackHandler> handlers = List.of();

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> accept(String systemCode, String callbackCode, Integer appId,
                                      String connectorRequestId, String payload, Map<String, String> headers) {
        int resolvedAppId = appId == null ? 0 : appId;
        BizConnectorSystem system = connectorConfigService.requireSystem(resolvedAppId, systemCode);
        if ("SIGNATURE".equals(system.getAuthType())) {
            BizConnectorCredential credential = connectorConfigService.findCredential(resolvedAppId, systemCode);
            String plain = credential == null ? "{}" : connectorCrypto.decrypt(credential.getCredentialJson());
            JSONObject json = JSONUtil.parseObj(StrUtil.blankToDefault(plain, "{}"));
            String signHeader = json.getStr("signatureHeader", "X-Connector-Signature");
            String tsHeader = json.getStr("timestampHeader", "X-Connector-Timestamp");
            String signature = ConnectorTexts.headerIgnoreCase(headers, signHeader);
            String timestamp = ConnectorTexts.headerIgnoreCase(headers, tsHeader);
            if (!connectorHttpExecutor.verifySignature(plain, timestamp, signature, payload)) {
                Map<String, Object> denied = new LinkedHashMap<>();
                denied.put("code", 401);
                denied.put("message", "验签失败");
                return denied;
            }
        }
        String digest = ConnectorTexts.sha256(payload);
        BizConnectorCallback existing = findExisting(resolvedAppId, systemCode, callbackCode, connectorRequestId, digest);
        if (existing != null) {
            Map<String, Object> body = new LinkedHashMap<>();
            body.put("code", SUCCESS.equals(existing.getCallbackStatus()) ? 0 : 1);
            body.put("message", "duplicate");
            body.put("recordId", String.valueOf(existing.getId()));
            return body;
        }
        BizConnectorCallback record = new BizConnectorCallback();
        record.setAppId(resolvedAppId);
        record.setSystemCode(systemCode);
        record.setCallbackCode(callbackCode);
        record.setConnectorRequestId(StrUtil.blankToDefault(connectorRequestId, null));
        record.setPayloadDigest(digest);
        record.setPayloadSnapshot(ConnectorTexts.maskPayload(payload));
        record.setCallbackStatus(RECEIVED);
        record.setTraceId(ConnectorTexts.traceId());
        callbackMapper.insert(record);
        dispatch(record, payload);
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("code", SUCCESS.equals(record.getCallbackStatus()) ? 0 : 1);
        body.put("message", StrUtil.blankToDefault(record.getErrorMessage(), record.getCallbackStatus()));
        body.put("recordId", String.valueOf(record.getId()));
        return body;
    }

    @Override
    public ConnectorRetryResult retryFailed(Long id, Integer limit) {
        List<BizConnectorCallback> rows;
        if (id != null) {
            BizConnectorCallback one = detail(id);
            if (REJECTED.equals(one.getCallbackStatus())) {
                throw new CommonException("该回调已拒绝，不能脱离原始请求重放");
            }
            rows = List.of(one);
        } else {
            int size = limit == null || limit <= 0 ? 20 : Math.min(limit, 100);
            rows = callbackMapper.selectList(new QueryWrapper<BizConnectorCallback>().checkSqlInjection()
                    .lambda()
                    .eq(BizConnectorCallback::getCallbackStatus, FAILED)
                    .orderByAsc(BizConnectorCallback::getCreateTime)
                    .last("limit " + size));
        }
        ConnectorRetryResult result = new ConnectorRetryResult();
        result.setScannedCount(rows.size());
        for (BizConnectorCallback row : rows) {
            dispatch(row, row.getPayloadSnapshot());
            if (SUCCESS.equals(row.getCallbackStatus())) {
                result.setSuccessCount(result.getSuccessCount() + 1);
            } else {
                result.setFailedCount(result.getFailedCount() + 1);
            }
        }
        return result;
    }

    @Override
    public Page<BizConnectorCallback> page(ConnectorPageParam param) {
        QueryWrapper<BizConnectorCallback> wrapper = new QueryWrapper<BizConnectorCallback>().checkSqlInjection();
        if (param.getAppId() != null) {
            wrapper.lambda().eq(BizConnectorCallback::getAppId, param.getAppId());
        }
        if (StrUtil.isNotBlank(param.getSystemCode())) {
            wrapper.lambda().eq(BizConnectorCallback::getSystemCode, param.getSystemCode());
        }
        if (StrUtil.isNotBlank(param.getCallbackCode())) {
            wrapper.lambda().eq(BizConnectorCallback::getCallbackCode, param.getCallbackCode());
        }
        if (StrUtil.isNotBlank(param.getCallbackStatus())) {
            wrapper.lambda().eq(BizConnectorCallback::getCallbackStatus, param.getCallbackStatus());
        }
        if (StrUtil.isNotBlank(param.getKeyword())) {
            wrapper.lambda().and(q -> q.like(BizConnectorCallback::getConnectorRequestId, param.getKeyword())
                    .or().like(BizConnectorCallback::getPayloadDigest, param.getKeyword()));
        }
        wrapper.lambda().orderByDesc(BizConnectorCallback::getCreateTime);
        return callbackMapper.selectPage(CommonPageRequest.defaultPage(), wrapper);
    }

    @Override
    public BizConnectorCallback detail(Long id) {
        BizConnectorCallback entity = callbackMapper.selectById(id);
        if (entity == null) {
            throw new CommonException("回调记录不存在，id值为：{}", id);
        }
        return entity;
    }

    private void dispatch(BizConnectorCallback record, String payload) {
        if (REJECTED.equals(record.getCallbackStatus()) || DUPLICATE.equals(record.getCallbackStatus())
                || SUCCESS.equals(record.getCallbackStatus())) {
            return;
        }
        List<ConnectorCallbackHandler> registered = handlers == null ? List.of() : handlers;
        ConnectorCallbackHandler handler = registered.stream()
                .filter(item -> item.supports(record.getSystemCode(), record.getCallbackCode()))
                .findFirst()
                .orElse(null);
        if (handler == null) {
            record.setCallbackStatus(FAILED);
            record.setErrorMessage("未注册回调处理器");
            record.setHandledTime(new Date());
            callbackMapper.updateById(record);
            return;
        }
        ConnectorCallbackContext context = new ConnectorCallbackContext();
        context.setRecordId(record.getId());
        context.setAppId(record.getAppId());
        context.setSystemCode(record.getSystemCode());
        context.setCallbackCode(record.getCallbackCode());
        context.setConnectorRequestId(record.getConnectorRequestId());
        context.setPayload(payload);
        try {
            handler.handle(context);
            record.setCallbackStatus(SUCCESS);
            record.setErrorMessage(null);
        } catch (Exception ex) {
            record.setCallbackStatus(FAILED);
            record.setErrorMessage(StrUtil.sub(ex.getMessage(), 0, 1000));
        }
        record.setHandledTime(new Date());
        callbackMapper.updateById(record);
    }

    private BizConnectorCallback findExisting(int appId, String systemCode, String callbackCode,
                                              String connectorRequestId, String digest) {
        if (StrUtil.isNotBlank(connectorRequestId)) {
            BizConnectorCallback byRequest = callbackMapper.selectOne(new QueryWrapper<BizConnectorCallback>().checkSqlInjection()
                    .lambda()
                    .eq(BizConnectorCallback::getAppId, appId)
                    .eq(BizConnectorCallback::getSystemCode, systemCode)
                    .eq(BizConnectorCallback::getCallbackCode, callbackCode)
                    .eq(BizConnectorCallback::getConnectorRequestId, connectorRequestId)
                    .last("limit 1"));
            if (byRequest != null) {
                return byRequest;
            }
        }
        return callbackMapper.selectOne(new QueryWrapper<BizConnectorCallback>().checkSqlInjection()
                .lambda()
                .eq(BizConnectorCallback::getAppId, appId)
                .eq(BizConnectorCallback::getSystemCode, systemCode)
                .eq(BizConnectorCallback::getCallbackCode, callbackCode)
                .eq(BizConnectorCallback::getPayloadDigest, digest)
                .last("limit 1"));
    }
}
