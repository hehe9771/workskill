/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.biz.modular.connector.service.impl;

import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import jakarta.annotation.Resource;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.support.TransactionTemplate;
import vip.ql.biz.modular.connector.entity.BizConnectorCredential;
import vip.ql.biz.modular.connector.entity.BizConnectorEndpoint;
import vip.ql.biz.modular.connector.entity.BizConnectorInvoke;
import vip.ql.biz.modular.connector.entity.BizConnectorSystem;
import vip.ql.biz.modular.connector.mapper.BizConnectorInvokeMapper;
import vip.ql.biz.modular.connector.model.ConnectorInvokeCmd;
import vip.ql.biz.modular.connector.model.ConnectorInvokeResult;
import vip.ql.biz.modular.connector.model.ConnectorRetryResult;
import vip.ql.biz.modular.connector.param.ConnectorPageParam;
import vip.ql.biz.modular.connector.service.ConnectorConfigService;
import vip.ql.biz.modular.connector.service.ConnectorInvokeService;
import vip.ql.biz.modular.connector.support.ConnectorCrypto;
import vip.ql.biz.modular.connector.support.ConnectorHttpExecutor;
import vip.ql.biz.modular.connector.support.ConnectorHttpOutcome;
import vip.ql.biz.modular.connector.support.ConnectorRateLimiter;
import vip.ql.biz.modular.connector.support.ConnectorTexts;
import vip.ql.common.exception.CommonException;
import vip.ql.common.page.CommonPageRequest;

import java.util.Date;
import java.util.List;

@Service
public class ConnectorInvokeServiceImpl implements ConnectorInvokeService {

    private static final String WAITING = "WAITING";
    private static final String CALLING = "CALLING";
    private static final String SUCCESS = "SUCCESS";
    private static final String RETRYING = "RETRYING";
    private static final String DEAD = "DEAD";

    @Resource
    private BizConnectorInvokeMapper invokeMapper;

    @Resource
    private ConnectorConfigService connectorConfigService;

    @Resource
    private ConnectorHttpExecutor connectorHttpExecutor;

    @Resource
    private ConnectorRateLimiter connectorRateLimiter;

    @Resource
    private ConnectorCrypto connectorCrypto;

    @Resource
    private PlatformTransactionManager transactionManager;

    @Override
    public ConnectorInvokeResult invoke(ConnectorInvokeCmd cmd) {
        if (cmd == null || StrUtil.hasBlank(cmd.getSystemCode(), cmd.getApiCode(), cmd.getIdempotentKey())) {
            throw new CommonException("systemCode、apiCode、idempotentKey不能为空");
        }
        int appId = cmd.getAppId() == null ? 0 : cmd.getAppId();
        cmd.setAppId(appId);
        BizConnectorInvoke existing = findIdempotent(appId, cmd.getSystemCode(), cmd.getApiCode(), cmd.getIdempotentKey());
        if (existing != null && !WAITING.equals(existing.getInvokeStatus())) {
            return toResult(existing);
        }
        BizConnectorSystem system = connectorConfigService.requireSystem(appId, cmd.getSystemCode());
        BizConnectorEndpoint endpoint = connectorConfigService.requireEndpoint(appId, cmd.getSystemCode(), cmd.getApiCode());
        connectorRateLimiter.acquire(system.getSystemCode(), system.getRateLimitQps());
        BizConnectorCredential credential = connectorConfigService.findCredential(appId, cmd.getSystemCode());
        BizConnectorInvoke record = existing != null ? existing : insertWaiting(cmd, endpoint);
        if (!WAITING.equals(record.getInvokeStatus())) {
            return toResult(record);
        }
        return send(record, system, endpoint, credential, cmd);
    }

    @Override
    public ConnectorRetryResult retryDue(Integer limit) {
        int size = limit == null || limit <= 0 ? 20 : Math.min(limit, 100);
        Date now = new Date();
        List<BizConnectorInvoke> due = invokeMapper.selectList(new QueryWrapper<BizConnectorInvoke>().checkSqlInjection()
                .lambda()
                .eq(BizConnectorInvoke::getInvokeStatus, RETRYING)
                .le(BizConnectorInvoke::getNextRetryTime, now)
                .orderByAsc(BizConnectorInvoke::getNextRetryTime)
                .last("limit " + size));
        Date staleBefore = new Date(now.getTime() - 60_000L);
        List<BizConnectorInvoke> waiting = invokeMapper.selectList(new QueryWrapper<BizConnectorInvoke>().checkSqlInjection()
                .lambda()
                .eq(BizConnectorInvoke::getInvokeStatus, WAITING)
                .le(BizConnectorInvoke::getCreateTime, staleBefore)
                .orderByAsc(BizConnectorInvoke::getCreateTime)
                .last("limit " + size));
        due = new java.util.ArrayList<>(due);
        due.addAll(waiting);
        ConnectorRetryResult result = new ConnectorRetryResult();
        result.setScannedCount(due.size());
        for (BizConnectorInvoke record : due) {
            ConnectorInvokeResult one = replay(record);
            if (one != null && SUCCESS.equals(one.getInvokeStatus())) {
                result.setSuccessCount(result.getSuccessCount() + 1);
            } else {
                result.setFailedCount(result.getFailedCount() + 1);
            }
        }
        return result;
    }

    @Override
    public Page<BizConnectorInvoke> page(ConnectorPageParam param) {
        QueryWrapper<BizConnectorInvoke> wrapper = new QueryWrapper<BizConnectorInvoke>().checkSqlInjection();
        if (param.getAppId() != null) {
            wrapper.lambda().eq(BizConnectorInvoke::getAppId, param.getAppId());
        }
        if (StrUtil.isNotBlank(param.getSystemCode())) {
            wrapper.lambda().eq(BizConnectorInvoke::getSystemCode, param.getSystemCode());
        }
        if (StrUtil.isNotBlank(param.getApiCode())) {
            wrapper.lambda().eq(BizConnectorInvoke::getApiCode, param.getApiCode());
        }
        if (StrUtil.isNotBlank(param.getBusinessKey())) {
            wrapper.lambda().eq(BizConnectorInvoke::getBusinessKey, param.getBusinessKey());
        }
        if (StrUtil.isNotBlank(param.getInvokeStatus())) {
            wrapper.lambda().eq(BizConnectorInvoke::getInvokeStatus, param.getInvokeStatus());
        }
        if (StrUtil.isNotBlank(param.getKeyword())) {
            wrapper.lambda().and(q -> q.like(BizConnectorInvoke::getBusinessKey, param.getKeyword())
                    .or().like(BizConnectorInvoke::getIdempotentKey, param.getKeyword()));
        }
        wrapper.lambda().orderByDesc(BizConnectorInvoke::getCreateTime);
        return invokeMapper.selectPage(CommonPageRequest.defaultPage(), wrapper);
    }

    @Override
    public BizConnectorInvoke detail(Long id) {
        BizConnectorInvoke entity = invokeMapper.selectById(id);
        if (entity == null) {
            throw new CommonException("调用记录不存在，id值为：{}", id);
        }
        return entity;
    }

    private ConnectorInvokeResult replay(BizConnectorInvoke record) {
        ConnectorInvokeCmd cmd;
        try {
            cmd = JSONUtil.toBean(StrUtil.blankToDefault(record.getRequestSnapshot(), "{}"), ConnectorInvokeCmd.class);
        } catch (Exception ex) {
            markDead(record, "重试快照无法解析");
            return toResult(invokeMapper.selectById(record.getId()));
        }
        cmd.setAppId(record.getAppId());
        cmd.setSystemCode(record.getSystemCode());
        cmd.setApiCode(record.getApiCode());
        cmd.setIdempotentKey(record.getIdempotentKey());
        cmd.setBusinessKey(record.getBusinessKey());
        try {
            BizConnectorSystem system = connectorConfigService.requireSystem(record.getAppId(), record.getSystemCode());
            BizConnectorEndpoint endpoint = connectorConfigService.requireEndpoint(record.getAppId(), record.getSystemCode(), record.getApiCode());
            connectorRateLimiter.acquire(system.getSystemCode(), system.getRateLimitQps());
            BizConnectorCredential credential = connectorConfigService.findCredential(record.getAppId(), record.getSystemCode());
            return send(record, system, endpoint, credential, cmd);
        } catch (Exception ex) {
            markDead(record, StrUtil.sub(ex.getMessage(), 0, 1000));
            return toResult(invokeMapper.selectById(record.getId()));
        }
    }

    private ConnectorInvokeResult send(BizConnectorInvoke record, BizConnectorSystem system,
                                       BizConnectorEndpoint endpoint, BizConnectorCredential credential,
                                       ConnectorInvokeCmd cmd) {
        inNewTx(() -> {
            record.setInvokeStatus(CALLING);
            invokeMapper.updateById(record);
            return null;
        });
        long start = System.currentTimeMillis();
        try {
            String plain = credential == null ? null : connectorCrypto.decrypt(credential.getCredentialJson());
            String authType = credential == null ? system.getAuthType() : credential.getAuthType();
            BizConnectorSystem transportSystem = new BizConnectorSystem();
            cn.hutool.core.bean.BeanUtil.copyProperties(system, transportSystem);
            transportSystem.setAuthType(StrUtil.blankToDefault(authType, system.getAuthType()));
            ConnectorHttpOutcome outcome = connectorHttpExecutor.execute(transportSystem, endpoint, credential, plain, cmd);
            long duration = System.currentTimeMillis() - start;
            boolean ok = ConnectorTexts.success(endpoint.getSuccessExpression(), outcome.getStatus(), outcome.getBody());
            inNewTx(() -> {
                record.setRequestMethod(outcome.getMethod());
                record.setRequestUrl(outcome.getUrl());
                record.setResponseStatusCode(outcome.getStatus());
                record.setDurationMs(duration);
                if (audit(system)) {
                    record.setResponseSnapshot(ConnectorTexts.maskPayload(outcome.getBody()));
                    record.setResponseHeaders(ConnectorTexts.truncate(JSONUtil.toJsonStr(ConnectorTexts.maskHeaders(outcome.getHeaders()))));
                }
                if (ok) {
                    record.setInvokeStatus(SUCCESS);
                    record.setNextRetryTime(null);
                    record.setErrorMessage(null);
                } else {
                    applyFailure(record, system, endpoint, "调用未成功，HTTP " + outcome.getStatus());
                }
                invokeMapper.updateById(record);
                return null;
            });
            ConnectorInvokeResult result = toResult(invokeMapper.selectById(record.getId()));
            result.setRequestId(outcome.getRequestId());
            return result;
        } catch (Exception ex) {
            fail(record, System.currentTimeMillis() - start, ex.getMessage(), system, endpoint);
            return toResult(invokeMapper.selectById(record.getId()));
        }
    }

    private void fail(BizConnectorInvoke record, Long duration, String message,
                      BizConnectorSystem system, BizConnectorEndpoint endpoint) {
        inNewTx(() -> {
            if (duration != null) {
                record.setDurationMs(duration);
            }
            applyFailure(record, system, endpoint, StrUtil.sub(message, 0, 1000));
            invokeMapper.updateById(record);
            return null;
        });
    }

    private void applyFailure(BizConnectorInvoke record, BizConnectorSystem system, BizConnectorEndpoint endpoint, String message) {
        record.setErrorMessage(message);
        int used = record.getRetryCount() == null ? 0 : record.getRetryCount();
        int max = system.getMaxRetryTimes() == null ? 0 : system.getMaxRetryTimes();
        if (retryEnabled(system, endpoint) && used < max) {
            int next = used + 1;
            record.setRetryCount(next);
            record.setInvokeStatus(RETRYING);
            long delay = Math.min(300_000L, 30_000L * (1L << Math.min(next - 1, 10)));
            record.setNextRetryTime(new Date(System.currentTimeMillis() + delay));
        } else {
            record.setInvokeStatus(DEAD);
            record.setNextRetryTime(null);
        }
    }

    private void markDead(BizConnectorInvoke record, String message) {
        inNewTx(() -> {
            record.setInvokeStatus(DEAD);
            record.setErrorMessage(message);
            record.setNextRetryTime(null);
            invokeMapper.updateById(record);
            return null;
        });
    }

    private boolean retryEnabled(BizConnectorSystem system, BizConnectorEndpoint endpoint) {
        if (endpoint.getRetryEnabled() != null) {
            return endpoint.getRetryEnabled() == 1;
        }
        return system.getRetryEnabled() != null && system.getRetryEnabled() == 1;
    }

    private boolean audit(BizConnectorSystem system) {
        return system.getEnableAuditLog() == null || system.getEnableAuditLog() == 1;
    }

    private BizConnectorInvoke insertWaiting(ConnectorInvokeCmd cmd, BizConnectorEndpoint endpoint) {
        BizConnectorInvoke record = new BizConnectorInvoke();
        record.setAppId(cmd.getAppId());
        record.setSystemCode(cmd.getSystemCode());
        record.setApiCode(cmd.getApiCode());
        record.setBusinessKey(cmd.getBusinessKey());
        record.setIdempotentKey(cmd.getIdempotentKey());
        record.setRequestMethod(endpoint.getHttpMethod());
        record.setInvokeStatus(WAITING);
        record.setRetryCount(0);
        record.setTraceId(ConnectorTexts.traceId());
        String snapshot = ConnectorTexts.maskCmdJson(JSONUtil.toJsonStr(cmd));
        record.setRequestSnapshot(snapshot);
        record.setRequestDigest(ConnectorTexts.sha256(snapshot));
        try {
            return inNewTx(() -> {
                invokeMapper.insert(record);
                return record;
            });
        } catch (DataIntegrityViolationException ex) {
            BizConnectorInvoke existing = findIdempotent(cmd.getAppId(), cmd.getSystemCode(), cmd.getApiCode(), cmd.getIdempotentKey());
            if (existing != null) {
                return existing;
            }
            throw ex;
        }
    }

    private BizConnectorInvoke findIdempotent(int appId, String systemCode, String apiCode, String idempotentKey) {
        return invokeMapper.selectOne(new QueryWrapper<BizConnectorInvoke>().checkSqlInjection()
                .lambda()
                .eq(BizConnectorInvoke::getAppId, appId)
                .eq(BizConnectorInvoke::getSystemCode, systemCode)
                .eq(BizConnectorInvoke::getApiCode, apiCode)
                .eq(BizConnectorInvoke::getIdempotentKey, idempotentKey));
    }

    private ConnectorInvokeResult toResult(BizConnectorInvoke record) {
        ConnectorInvokeResult result = new ConnectorInvokeResult();
        result.setRecordId(record.getId());
        result.setInvokeStatus(record.getInvokeStatus());
        result.setResponseStatusCode(record.getResponseStatusCode());
        result.setResponseBody(record.getResponseSnapshot());
        result.setResponseHeaders(record.getResponseHeaders());
        result.setErrorMessage(record.getErrorMessage());
        result.setDurationMs(record.getDurationMs());
        return result;
    }

    private <T> T inNewTx(java.util.function.Supplier<T> supplier) {
        TransactionTemplate template = new TransactionTemplate(transactionManager);
        template.setPropagationBehavior(TransactionDefinition.PROPAGATION_REQUIRES_NEW);
        return template.execute(status -> supplier.get());
    }
}
