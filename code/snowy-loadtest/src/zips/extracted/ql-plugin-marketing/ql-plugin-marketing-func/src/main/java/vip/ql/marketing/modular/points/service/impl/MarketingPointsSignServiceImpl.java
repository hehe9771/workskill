/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.marketing.modular.points.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.IdWorker;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vip.ql.client.BoundPhoneGuard;
import vip.ql.client.ClientUserApi;
import vip.ql.common.exception.CommonException;
import vip.ql.common.page.CommonPageRequest;
import vip.ql.marketing.modular.points.entity.MarketingPointsSignConfig;
import vip.ql.marketing.modular.points.entity.MarketingPointsSignLog;
import vip.ql.marketing.modular.points.mapper.MarketingPointsSignConfigMapper;
import vip.ql.marketing.modular.points.mapper.MarketingPointsSignLogMapper;
import vip.ql.marketing.modular.points.param.MarketingPointsSignConfigSaveParam;
import vip.ql.marketing.modular.points.param.MarketingPointsSignLogPageParam;
import vip.ql.marketing.modular.points.param.MarketingPointsSignRuleParam;
import vip.ql.marketing.modular.points.result.MarketingPointsSignStatusResult;
import vip.ql.marketing.modular.points.service.MarketingPointsSignService;
import vip.ql.member.api.MemberPointsApi;
import vip.ql.member.modular.user.enums.MemberPointsSceneEnum;
import vip.ql.member.api.MemberProfileApi;

import java.util.Comparator;
import java.util.Objects;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 营销积分签到服务实现
 *
 * @author lyq
 */
@Service
public class MarketingPointsSignServiceImpl implements MarketingPointsSignService {

    @Resource
    private ClientUserApi clientUserApi;

    @Resource
    private MarketingPointsSignConfigMapper configMapper;
    @Resource
    private MarketingPointsSignLogMapper logMapper;
    @Resource
    private MemberPointsApi memberPointsApi;

    @Resource
    private MemberProfileApi memberProfileApi;

    @Override
    public MarketingPointsSignConfig detail() {
        MarketingPointsSignConfig config = loadConfig();
        if (config == null) {
            config = new MarketingPointsSignConfig();
            config.setEnabled("N");
            config.setCycleDays(7);
            config.setResetOnBreak("Y");
            config.setRulesJson("[{\"day\":1,\"points\":5}]");
        }
        return config;
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void save(MarketingPointsSignConfigSaveParam param) {
        validateRules(param);
        MarketingPointsSignConfig config = loadConfig();
        if (config == null) {
            config = new MarketingPointsSignConfig();
            config.setTenantId("-1");
        }
        config.setEnabled("Y".equalsIgnoreCase(param.getEnabled()) ? "Y" : "N");
        config.setCycleDays(param.getCycleDays());
        config.setResetOnBreak("Y".equalsIgnoreCase(param.getResetOnBreak()) ? "Y" : "N");
        List<MarketingPointsSignRuleParam> sorted = param.getRules().stream()
                .sorted(Comparator.comparing(MarketingPointsSignRuleParam::getDay))
                .collect(Collectors.toList());
        config.setRulesJson(JSONUtil.toJsonStr(sorted));
        if (configMapper.selectById(config.getId()) == null) {
            configMapper.insert(config);
        } else {
            configMapper.updateById(config);
        }
    }

    @Override
    public Page<MarketingPointsSignLog> logPage(MarketingPointsSignLogPageParam param) {
        QueryWrapper<MarketingPointsSignLog> qw = new QueryWrapper<MarketingPointsSignLog>().checkSqlInjection();
        if (param.getUserId() != null) {
            qw.lambda().eq(MarketingPointsSignLog::getUserId,
                    memberProfileApi.resolveForFilterLong(param.getUserId()));
        }
        if (StrUtil.isNotBlank(param.getSignDateBegin())) {
            qw.lambda().ge(MarketingPointsSignLog::getSignDate, DateUtil.parseDate(param.getSignDateBegin()));
        }
        if (StrUtil.isNotBlank(param.getSignDateEnd())) {
            qw.lambda().le(MarketingPointsSignLog::getSignDate, DateUtil.parseDate(param.getSignDateEnd()));
        }
        qw.lambda().orderByDesc(MarketingPointsSignLog::getSignDate).orderByDesc(MarketingPointsSignLog::getId);
        Page<MarketingPointsSignLog> page = logMapper.selectPage(CommonPageRequest.defaultPage(), qw);
        Map<Long, Integer> cidMap = memberProfileApi.mapCidByLongIds(page.getRecords().stream()
                .map(MarketingPointsSignLog::getUserId)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet()));
        page.getRecords().forEach(row -> row.setCid(cidMap.get(row.getUserId())));
        return page;
    }

    @Override
    public MarketingPointsSignStatusResult clientStatus(Long userId) {
        return buildStatus(userId, false);
    }

    /**
     * C 端签到：上海时区按天去重。断签是否重置看配置；并发重复插入唯一键时当已签。
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public MarketingPointsSignStatusResult clientSign(Long userId) {
        BoundPhoneGuard.require(clientUserApi, userId);
        MarketingPointsSignConfig config = requireEnabledConfig();
        Date today = todayShanghai();
        MarketingPointsSignLog todayLog = findLog(userId, today);
        if (todayLog != null) {
            throw new CommonException("今日已签到");
        }
        List<MarketingPointsSignRuleParam> rules = parseRules(config.getRulesJson());
        int cycle = ObjectUtil.defaultIfNull(config.getCycleDays(), 7);
        int consecutive = 1;
        Date yesterday = DateUtil.offsetDay(today, -1);
        MarketingPointsSignLog yesterdayLog = findLog(userId, yesterday);
        if (yesterdayLog != null) {
            consecutive = ObjectUtil.defaultIfNull(yesterdayLog.getConsecutiveDays(), 0) + 1;
        } else if ("Y".equalsIgnoreCase(config.getResetOnBreak())) {
            consecutive = 1;
        }
        // 超过周期从第 1 天重新计，奖励按 day<=consecutive 取最大那档
        if (consecutive > cycle) {
            consecutive = 1;
        }
        int points = matchPoints(rules, consecutive);
        if (points <= 0) {
            throw new CommonException("签到奖励未配置，请联系管理员");
        }
        String bizId = userId + "_" + DateUtil.formatDate(today);
        memberPointsApi.creditPoints(userId, points, MemberPointsSceneEnum.SIGN.getValue(),
                null, null, bizId, "每日签到奖励");
        MarketingPointsSignLog log = new MarketingPointsSignLog();
        log.setTenantId(ObjectUtil.defaultIfBlank(config.getTenantId(), "-1"));
        log.setUserId(userId);
        log.setSignDate(today);
        log.setConsecutiveDays(consecutive);
        log.setPoints(points);
        log.setConfigId(config.getId());
        try {
            logMapper.insert(log);
        } catch (RuntimeException ex) {
            if (!isDuplicateKey(ex)) {
                throw ex;
            }
            throw new CommonException("今日已签到");
        }
        return buildStatus(userId, true);
    }

    @Override
    public Page<MarketingPointsSignLog> clientLogs(Long userId, MarketingPointsSignLogPageParam param) {
        if (param == null) {
            param = new MarketingPointsSignLogPageParam();
        }
        param.setUserId(userId);
        return logPage(param);
    }

    private MarketingPointsSignStatusResult buildStatus(Long userId, boolean ignored) {
        MarketingPointsSignStatusResult result = new MarketingPointsSignStatusResult();
        MarketingPointsSignConfig config = loadConfig();
        boolean enabled = config != null && "Y".equalsIgnoreCase(config.getEnabled());
        result.setEnabled(enabled);
        List<MarketingPointsSignRuleParam> rules = config == null
                ? List.of()
                : parseRules(config.getRulesJson());
        result.setRules(rules);
        int cycle = config == null ? 7 : ObjectUtil.defaultIfNull(config.getCycleDays(), 7);
        result.setCycleDays(cycle);
        if (!enabled) {
            result.setSignedToday(false);
            result.setConsecutiveDays(0);
            result.setTodayPoints(0);
            result.setTomorrowPoints(0);
            return result;
        }
        Date today = todayShanghai();
        MarketingPointsSignLog todayLog = findLog(userId, today);
        result.setSignedToday(todayLog != null);
        if (todayLog != null) {
            int consecutive = ObjectUtil.defaultIfNull(todayLog.getConsecutiveDays(), 0);
            result.setConsecutiveDays(consecutive);
            result.setTodayPoints(ObjectUtil.defaultIfNull(todayLog.getPoints(), 0));
            result.setTomorrowPoints(matchPoints(rules, nextDay(consecutive, cycle)));
            return result;
        }
        MarketingPointsSignLog yesterdayLog = findLog(userId, DateUtil.offsetDay(today, -1));
        int yesterdayConsecutive = yesterdayLog == null ? 0
                : ObjectUtil.defaultIfNull(yesterdayLog.getConsecutiveDays(), 0);
        int ifSignToday = nextDay(yesterdayConsecutive, cycle);
        result.setConsecutiveDays(yesterdayConsecutive);
        result.setTodayPoints(matchPoints(rules, ifSignToday));
        result.setTomorrowPoints(matchPoints(rules, nextDay(ifSignToday, cycle)));
        return result;
    }

    private static int nextDay(int consecutive, int cycle) {
        int next = consecutive + 1;
        return next > cycle ? 1 : next;
    }

    static int matchPoints(List<MarketingPointsSignRuleParam> rules, int consecutive) {
        if (CollUtil.isEmpty(rules) || consecutive <= 0) {
            return 0;
        }
        return rules.stream()
                .filter(r -> r.getDay() != null && r.getPoints() != null && r.getDay() <= consecutive)
                .max(Comparator.comparing(MarketingPointsSignRuleParam::getDay))
                .map(MarketingPointsSignRuleParam::getPoints)
                .orElse(0);
    }

    private void validateRules(MarketingPointsSignConfigSaveParam param) {
        boolean hasDay1 = false;
        for (MarketingPointsSignRuleParam rule : param.getRules()) {
            if (rule.getDay() > param.getCycleDays()) {
                throw new CommonException("阶梯天数不能超过周期天数");
            }
            if (rule.getDay() == 1) {
                hasDay1 = true;
            }
        }
        long distinct = param.getRules().stream().map(MarketingPointsSignRuleParam::getDay).distinct().count();
        if (distinct != param.getRules().size()) {
            throw new CommonException("阶梯天数不能重复");
        }
        if (!hasDay1) {
            throw new CommonException("阶梯必须包含第1天");
        }
    }

    private MarketingPointsSignConfig requireEnabledConfig() {
        MarketingPointsSignConfig config = loadConfig();
        if (config == null || !"Y".equalsIgnoreCase(config.getEnabled())) {
            throw new CommonException("签到未开启");
        }
        return config;
    }

    private MarketingPointsSignConfig loadConfig() {
        return configMapper.selectOne(new LambdaQueryWrapper<MarketingPointsSignConfig>()
                .orderByDesc(MarketingPointsSignConfig::getUpdateTime)
                .last("LIMIT 1"));
    }

    private MarketingPointsSignLog findLog(Long userId, Date day) {
        return logMapper.selectOne(new LambdaQueryWrapper<MarketingPointsSignLog>()
                .eq(MarketingPointsSignLog::getUserId, userId)
                .eq(MarketingPointsSignLog::getSignDate, DateUtil.beginOfDay(day))
                .last("LIMIT 1"));
    }

    private List<MarketingPointsSignRuleParam> parseRules(String json) {
        if (StrUtil.isBlank(json)) {
            return List.of();
        }
        return JSONUtil.toList(json, MarketingPointsSignRuleParam.class);
    }

    /** 业务日：服务器本地自然日（部署时区应为 Asia/Shanghai） */
    private Date todayShanghai() {
        return DateUtil.beginOfDay(new Date());
    }

    private static boolean isDuplicateKey(Throwable ex) {
        Throwable current = ex;
        while (current != null) {
            String name = current.getClass().getName();
            if (name.contains("DuplicateKey")) {
                return true;
            }
            String message = current.getMessage();
            if (message != null && message.contains("Duplicate")) {
                return true;
            }
            current = current.getCause();
        }
        return false;
    }
}
