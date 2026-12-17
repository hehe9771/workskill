#!/usr/bin/env python3
"""生成 JMeter 5.6 测试计划 snowy_5000.jmx（结构由代码保证正确）。

用法: python gen_jmx.py <out.jmx>
"""
import os
import sys
import xml.etree.ElementTree as ET


def E(tag, **attrs):
    return ET.Element(tag, {k.replace("__", "-"): str(v) for k, v in attrs.items()})


def sp(parent, name, value):
    e = E("stringProp", name=name)
    e.text = str(value)
    parent.append(e)
    return e


def bp(parent, name, value):
    e = E("boolProp", name=name)
    e.text = "true" if value else "false"
    parent.append(e)
    return e


def ht(kids):
    """hashTree wrapping alternating (element, hashTree) pairs."""
    h = E("hashTree")
    for node, sub in kids:
        h.append(node)
        if sub is None:
            h.append(E("hashTree"))
        else:
            h.append(ht(sub))
    return h


def ep(parent, name, element_type, **kw):
    e = E("elementProp", name=name, elementType=element_type, **kw)
    parent.append(e)
    return e


def arg(parent, name, value):
    e = ep(parent, name, "Argument")
    sp(e, "Argument.name", name)
    sp(e, "Argument.value", value)
    sp(e, "Argument.metadata", "=")


def http_arg(collection, name, value, metadata="="):
    e = ep(collection, name, "HTTPArgument")
    bp(e, "HTTPArgument.always_encode", True)
    sp(e, "Argument.value", value)
    sp(e, "Argument.metadata", metadata)


def jheader(collection, name, value):
    e = ep(collection, "", "Header")
    sp(e, "Header.name", name)
    sp(e, "Header.value", value)


def jmeter_test_plan():
    root = E("jmeterTestPlan", version="1.2", properties="5.0", jmeter="5.6.3")
    plan = E("TestPlan", guiclass="TestPlanGui", testclass="TestPlan", testname="snowy_5000", enabled="true")
    bp(plan, "TestPlan.functional_mode", False)
    bp(plan, "TestPlan.serialize_threadgroups", False)
    e = ep(plan, "TestPlan.user_defined_variables", "Arguments", guiclass="ArgumentsPanel", testclass="Arguments",
           testname="User Defined Variables", enabled="true")
    coll = E("collectionProp", name="Arguments.arguments")
    e.append(coll)
    for k, v in [
        ("host", "${__P(host,127.0.0.1)}"),
        ("port", "${__P(port,80)}"),
        ("scheme", "${__P(scheme,http)}"),
        ("withdraw_money", "${__P(withdraw_money,30.00)}"),
        ("detail_id", "${__P(detail_id,1)}"),
        ("signin_account", "${__P(signin_account,BALANCE)}"),
        ("browse_prefix", "${__P(browse_prefix,/api/bizapp)}"),
        ("payee_id", "${__P(payee_id,)}"),
        ("token", ""),
        ("needRelogin", "true"),
        ("loginBlockedUntil", "0"),
    ]:
        arg(coll, k, v)
    sp(plan, "TestPlan.user_define_classpath", "")

    # HTTP defaults
    d = E("ConfigTestElement", guiclass="HttpDefaultsGui", testclass="ConfigTestElement", testname="HTTP Request Defaults", enabled="true")
    e = ep(d, "HTTPsampler.Arguments", "Arguments", guiclass="HTTPArgumentsPanel", testclass="Arguments",
           testname="User Defined Variables", enabled="true")
    e.append(E("collectionProp", name="Arguments.arguments"))
    sp(d, "HTTPSampler.domain", "${host}")
    sp(d, "HTTPSampler.port", "${port}")
    sp(d, "HTTPSampler.protocol", "${scheme}")
    sp(d, "HTTPSampler.contentEncoding", "UTF-8")
    sp(d, "HTTPSampler.implementation", "HttpClient4")
    sp(d, "HTTPSampler.connect_timeout", "5000")
    sp(d, "HTTPSampler.response_timeout", "30000")

    hm = E("HeaderManager", guiclass="HeaderPanel", testclass="HeaderManager", testname="HTTP Header Manager", enabled="true")
    hcoll = E("collectionProp", name="HeaderManager.headers")
    jheader(hcoll, "Content-Type", "application/json")
    jheader(hcoll, "token", "${token}")
    jheader(hcoll, "X-Forwarded-For", "${__P(client_ip,198.51.100.10)}")
    jheader(hcoll, "X-Real-IP", "${__P(client_ip,198.51.100.10)}")
    hm.append(hcoll)

    tg = E("ThreadGroup", guiclass="ThreadGroupGui", testclass="ThreadGroup", testname="TG", enabled="true")
    sp(tg, "ThreadGroup.on_sample_error", "continue")
    lc = E("elementProp", name="ThreadGroup.main_controller", elementType="LoopController",
           guiclass="LoopControlPanel", testclass="LoopController", testname="Loop Controller", enabled="true")
    bp(lc, "LoopController.continue_forever", True)
    sp(lc, "LoopController.loops", "-1")
    tg.append(lc)
    sp(tg, "ThreadGroup.num_threads", "${__P(threads,1)}")
    sp(tg, "ThreadGroup.ramp_time", "${__P(rampup,60)}")
    bp(tg, "ThreadGroup.scheduler", True)
    sp(tg, "ThreadGroup.duration", "${__P(duration,600)}")
    sp(tg, "ThreadGroup.delay", "")
    bp(tg, "ThreadGroup.same_user_on_next_iteration", False)

    timer = E("UniformRandomTimer", guiclass="UniformRandomTimerGui", testclass="UniformRandomTimer",
              testname="ThinkTime 3-8s", enabled="true")
    sp(timer, "ConstantTimer.delay", "3000")
    sp(timer, "RandomTimer.range", "5000")

    once = E("OnceOnlyController", guiclass="OnceOnlyControllerGui", testclass="OnceOnlyController",
             testname="bindAccountOnce", enabled="true")
    bind = E("JSR223Sampler", guiclass="TestBeanGUI", testclass="JSR223Sampler", testname="bindAccount", enabled="true")
    sp(bind, "scriptLanguage", "groovy")
    sp(bind, "script", """def dir = props.get('data_dir') ?: '.'
def f = new File(dir, 'accounts.csv')
if (!f.exists()) { throw new IllegalStateException('accounts.csv not found: ' + f.getAbsolutePath()) }
def lines = f.readLines().findAll { it.trim() && !it.trim().startsWith('#') }
if (lines.isEmpty()) { throw new IllegalStateException('accounts.csv empty') }
def engine = (System.getProperty('engine_id') ?: '1') as int
def perEngine = ctx.getThreadGroup().getNumThreads()
def idx = ((engine - 1) * perEngine) + ctx.getThreadNum()
if (idx < 0) { throw new IllegalStateException('negative account index: ' + idx) }
idx = idx % lines.size()
def parts = lines[idx].split(',', 3)
if (parts.length < 3 || parts[2].trim().length() == 0) {
    throw new IllegalStateException('payeeId missing for account: ' + parts[0])
}
vars.put('account', parts[0].trim())
vars.put('password', parts[1].trim())
vars.put('payee_id', parts[2].trim())
vars.put('acctIndex', String.valueOf(idx))""")
    sp(bind, "parameters", "")
    sp(bind, "filename", "")
    sp(bind, "cacheKey", "")
    bp(bind, "cacheKey_1", True)

    pick = E("JSR223Sampler", guiclass="TestBeanGUI", testclass="JSR223Sampler", testname="pickAction", enabled="true")
    sp(pick, "scriptLanguage", "groovy")
    sp(pick, "script", """def r = Math.random() * 100
def now = System.currentTimeMillis()
def blockedUntil = 0L
try { blockedUntil = Long.parseLong(vars.get('loginBlockedUntil') ?: '0') } catch (Exception e) { blockedUntil = 0L }
def canLogin = now >= blockedUntil
def token = vars.get('token')
def need = vars.get('needRelogin')
def wLogin = ((props.get('w_login') ?: '10') as int)
def wBrowse = ((props.get('w_browse') ?: '35') as int)
def wSignin = ((props.get('w_signin') ?: '35') as int)
if (token == null || token.length() == 0 || 'true'.equals(need)) {
    if (canLogin) {
        vars.put('action', 'login')
    } else if (r < wBrowse) {
        vars.put('action', 'browse')
    } else if (r < wBrowse + wSignin) {
        vars.put('action', 'signin')
    } else {
        vars.put('action', 'withdraw')
    }
} else if (r < wLogin && canLogin) {
    vars.put('action', 'login')
} else if (r < wLogin + wBrowse) {
    vars.put('action', 'browse')
} else if (r < wLogin + wBrowse + wSignin) {
    vars.put('action', 'signin')
} else {
    vars.put('action', 'withdraw')
}
def b = Math.random() * 100
vars.put('browseKind', b < 20 ? 'browse_home' : (b < 70 ? 'browse_list' : 'browse_detail'))
def pid = vars.get('productId')
def validPid = (pid != null && pid.length() > 0 && pid != 'EMPTY' && pid != 'null')
def did = validPid ? pid : (props.get('detail_id') ?: '1')
vars.put('detailId', did)""")
    sp(pick, "parameters", "")
    sp(pick, "filename", "")
    sp(pick, "cacheKey", "")
    bp(pick, "cacheKey_1", True)

    switch = E("SwitchController", guiclass="SwitchControllerGui", testclass="SwitchController",
               testname="ActionSwitch", enabled="true")
    sp(switch, "SwitchController.value", "${action}")

    # ---- login case ----
    login_c = E("GenericController", guiclass="LogicControllerGui", testclass="GenericController", testname="login", enabled="true")
    login_s = E("HTTPSamplerProxy", guiclass="HttpTestSampleGui", testclass="HTTPSamplerProxy", testname="login", enabled="true")
    le = ep(login_s, "HTTPsampler.Arguments", "Arguments", guiclass="HTTPArgumentsPanel", testclass="Arguments",
            testname="User Defined Variables", enabled="true")
    lc2 = E("collectionProp", name="Arguments.arguments")
    le.append(lc2)
    j = ep(lc2, "", "HTTPArgument")
    bp(j, "HTTPArgument.always_encode", False)
    sp(j, "Argument.value", '{"account":"${account}","password":"${password}","device":"PC","validCode":null,"validCodeReqNo":null}')
    sp(j, "Argument.metadata", "=")
    sp(login_s, "HTTPSampler.path", "/api/webapp/auth/c/doLogin")
    sp(login_s, "HTTPSampler.method", "POST")
    bp(login_s, "HTTPSampler.follow_redirects", True)
    bp(login_s, "HTTPSampler.use_keepalive", True)
    bp(login_s, "HTTPSampler.postBodyRaw", True)
    jp = E("JSONPostProcessor", guiclass="JSONPostProcessorGui", testclass="JSONPostProcessor",
           testname="extractToken", enabled="true")
    sp(jp, "JSONPostProcessor.referenceNames", "token")
    sp(jp, "JSONPostProcessor.jsonPathExprs", "$.data")
    sp(jp, "JSONPostProcessor.match_numbers", "1")
    sp(jp, "JSONPostProcessor.defaultValues", "TOKEN_MISSING")

    # ---- browse case ----
    browse_c = E("GenericController", guiclass="LogicControllerGui", testclass="GenericController", testname="browse", enabled="true")
    bswitch = E("SwitchController", guiclass="SwitchControllerGui", testclass="SwitchController",
                testname="BrowseSwitch", enabled="true")
    sp(bswitch, "SwitchController.value", "${browseKind}")

    def simple_get(name, path, params=None, extractor=None):
        s = E("HTTPSamplerProxy", guiclass="HttpTestSampleGui", testclass="HTTPSamplerProxy", testname=name, enabled="true")
        e2 = ep(s, "HTTPsampler.Arguments", "Arguments", guiclass="HTTPArgumentsPanel", testclass="Arguments",
                testname="User Defined Variables", enabled="true")
        c2 = E("collectionProp", name="Arguments.arguments")
        e2.append(c2)
        for pn, pv in (params or []):
            http_arg(c2, pn, pv)
        sp(s, "HTTPSampler.path", path)
        sp(s, "HTTPSampler.method", "GET")
        bp(s, "HTTPSampler.follow_redirects", True)
        bp(s, "HTTPSampler.use_keepalive", True)
        return s, extractor

    def extractor(name, ref, expr, default):
        j2 = E("JSONPostProcessor", guiclass="JSONPostProcessorGui", testclass="JSONPostProcessor",
               testname=name, enabled="true")
        sp(j2, "JSONPostProcessor.referenceNames", ref)
        sp(j2, "JSONPostProcessor.jsonPathExprs", expr)
        sp(j2, "JSONPostProcessor.match_numbers", "1")
        sp(j2, "JSONPostProcessor.defaultValues", default)
        return j2

    def throughput_timer(name, tpm, calc_mode):
        """按“每分钟样本数”限速；tpm 必须是字面数字（JMeter 该字段不做函数求值）。"""
        t = E("ConstantThroughputTimer", guiclass="TestBeanGUI", testclass="ConstantThroughputTimer",
              testname=name, enabled="true")
        d = E("doubleProp", name="throughput")
        d.text = str(tpm)
        t.append(d)
        i = E("intProp", name="calcMode")
        i.text = str(calc_mode)
        t.append(i)
        return t

    withdraw_tpm = int(os.environ.get('WITHDRAW_TPM', '0'))

    home_s, _ = simple_get("browse_home", "${browse_prefix}/shop/homeConfig/client")
    list_s, _ = simple_get("browse_list", "${browse_prefix}/shop/product/clientPage",
                           [("current", "1"), ("size", "10")])
    detail_s, _ = simple_get("browse_detail", "${browse_prefix}/shop/product/clientDetail",
                             [("id", "${detailId}")])

    # ---- signin case ----
    signin_c = E("GenericController", guiclass="LogicControllerGui", testclass="GenericController", testname="signin", enabled="true")
    sign_s = E("HTTPSamplerProxy", guiclass="HttpTestSampleGui", testclass="HTTPSamplerProxy", testname="signin", enabled="true")
    se = ep(sign_s, "HTTPsampler.Arguments", "Arguments", guiclass="HTTPArgumentsPanel", testclass="Arguments",
            testname="User Defined Variables", enabled="true")
    sc = E("collectionProp", name="Arguments.arguments")
    se.append(sc)
    sj = ep(sc, "", "HTTPArgument")
    bp(sj, "HTTPArgument.always_encode", False)
    sp(sj, "Argument.value", '{"account":"${signin_account}"}')
    sp(sj, "Argument.metadata", "=")
    sp(sign_s, "HTTPSampler.path", "/api/webapp/order/client/signIn")
    sp(sign_s, "HTTPSampler.method", "POST")
    bp(sign_s, "HTTPSampler.follow_redirects", True)
    bp(sign_s, "HTTPSampler.use_keepalive", True)
    bp(sign_s, "HTTPSampler.postBodyRaw", True)

    # ---- withdraw case ----
    wd_c = E("GenericController", guiclass="LogicControllerGui", testclass="GenericController", testname="withdraw", enabled="true")
    trial_s = E("HTTPSamplerProxy", guiclass="HttpTestSampleGui", testclass="HTTPSamplerProxy",
                testname="withdraw_trial", enabled="true")
    te = ep(trial_s, "HTTPsampler.Arguments", "Arguments", guiclass="HTTPArgumentsPanel", testclass="Arguments",
            testname="User Defined Variables", enabled="true")
    tc = E("collectionProp", name="Arguments.arguments")
    te.append(tc)
    tj = ep(tc, "", "HTTPArgument")
    bp(tj, "HTTPArgument.always_encode", False)
    sp(tj, "Argument.value", '{"money":${withdraw_money},"assetType":"BALANCE","payeeId":"${payee_id}"}')
    sp(tj, "Argument.metadata", "=")
    sp(trial_s, "HTTPSampler.path", "/api/webapp/finance/cash/client/trial")
    sp(trial_s, "HTTPSampler.method", "POST")
    bp(trial_s, "HTTPSampler.follow_redirects", True)
    bp(trial_s, "HTTPSampler.use_keepalive", True)
    bp(trial_s, "HTTPSampler.postBodyRaw", True)

    apply_if = E("IfController", guiclass="IfControllerPanel", testclass="IfController", testname="ifTrialOk", enabled="true")
    sp(apply_if, "IfController.condition",
       '${__jexl3("${requestNo}" != "EMPTY" && "${requestNo}" != "")}')
    bp(apply_if, "IfController.evaluateAll", False)

    apply_s = E("HTTPSamplerProxy", guiclass="HttpTestSampleGui", testclass="HTTPSamplerProxy",
                testname="withdraw_apply", enabled="true")
    ae = ep(apply_s, "HTTPsampler.Arguments", "Arguments", guiclass="HTTPArgumentsPanel", testclass="Arguments",
            testname="User Defined Variables", enabled="true")
    ac = E("collectionProp", name="Arguments.arguments")
    ae.append(ac)
    aj = ep(ac, "", "HTTPArgument")
    bp(aj, "HTTPArgument.always_encode", False)
    sp(aj, "Argument.value", '{"money":${withdraw_money},"assetType":"BALANCE","payeeId":"${payee_id}","clientRequestId":"${requestNo}"}')
    sp(aj, "Argument.metadata", "=")
    sp(apply_s, "HTTPSampler.path", "/api/webapp/finance/cash/client/apply")
    sp(apply_s, "HTTPSampler.method", "POST")
    bp(apply_s, "HTTPSampler.follow_redirects", True)
    bp(apply_s, "HTTPSampler.use_keepalive", True)
    bp(apply_s, "HTTPSampler.postBodyRaw", True)

    # ---- trial result gate: only apply when trial returned a requestNo ----
    trial_ok = E("JSR223PostProcessor", guiclass="TestBeanGUI", testclass="JSR223PostProcessor",
                 testname="setTrialOk", enabled="true")
    sp(trial_ok, "scriptLanguage", "groovy")
    sp(trial_ok, "script", """def rn = 'EMPTY'
try {
    def json = new groovy.json.JsonSlurper().parseText(prev.getResponseDataAsString())
    if (json?.data?.requestNo != null) {
        rn = json.data.requestNo.toString()
    }
} catch (Exception e) {
    rn = 'EMPTY'
}
vars.put('requestNo', rn)
vars.put('trialOk', (rn != 'EMPTY' && rn.length() > 0) ? 'true' : 'false')""")
    sp(trial_ok, "parameters", "")
    sp(trial_ok, "filename", "")
    sp(trial_ok, "cacheKey", "")
    bp(trial_ok, "cacheKey_1", True)

    # ---- afterRequest post-processor ----
    after = E("JSR223PostProcessor", guiclass="TestBeanGUI", testclass="JSR223PostProcessor",
              testname="afterRequest", enabled="true")
    sp(after, "scriptLanguage", "groovy")
    sp(after, "script", """def resp = prev.getResponseDataAsString()
def code = ''
def m = resp =~ /"code"\s*:\s*(\d+)/
if (m.find()) { code = m.group(1) }
if (code == '401') { vars.put('needRelogin', 'true') }
if (prev.getSampleLabel() == 'login') {
    def tok = vars.get('token')
    if (code == '200' && tok != null && tok != 'TOKEN_MISSING') {
        vars.put('needRelogin', 'false')
        vars.put('loginBlockedUntil', '0')
    } else {
        vars.put('needRelogin', 'false')
        vars.put('loginBlockedUntil', String.valueOf(System.currentTimeMillis() + 95000))
    }
}
def bizKeys = ['今日签到次数已用完','暂无可用签到机会','签到次数已用完','奖池已抽完','请选择抽奖账户','请先绑定手机号','余额提现未开启','余额不足','提现金额不能低于最低限额','提现频次限制','请选择提现账户','提现账户不存在','请求过于频繁','业务繁忙','请90秒后再试','签到未开启','今日额度已用完','同一收款账户已有未完结的提现申请','同一IP','超过单笔支付宝最高提现金额','当前账号无法提现','当前身份暂不可提现','不在提现时间','超过每日提现金额上限','当前访问人数较多','该银行卡已绑定其他用户']
def isBiz = bizKeys.any { resp.contains(it) }
if (isBiz) {
    prev.setSuccessful(true)
    prev.setSampleLabel(prev.getSampleLabel() + '#biz')
    vars.put('lastResultClass', 'business')
} else if (code == '401') {
    vars.put('lastResultClass', 'auth')
} else if (code == '200') {
    vars.put('lastResultClass', 'ok')
} else {
    vars.put('lastResultClass', 'technical')
}
vars.put('lastRespCode', code)
vars.put('lastRespMsg', resp.length() > 200 ? resp.substring(0, 200) : resp)""")
    sp(after, "parameters", "")
    sp(after, "filename", "")
    sp(after, "cacheKey", "")
    bp(after, "cacheKey_1", True)

    # ---- backend listener ----
    bl = E("BackendListener", guiclass="BackendListenerGui", testclass="BackendListener", testname="InfluxDB", enabled="true")
    be = ep(bl, "arguments", "Arguments", guiclass="ArgumentsPanel", testclass="Arguments", enabled="true")
    bc = E("collectionProp", name="Arguments.arguments")
    be.append(bc)
    for k, v in [
        ("influxdbMetricsSender", "org.apache.jmeter.visualizers.backend.influxdb.HttpMetricsSender"),
        ("influxdbUrl", "${__P(influxdb_url,http://127.0.0.1:8086/write?db=jmeter)}"),
        ("application", "snowy-loadtest"),
        ("measurement", "jmeter"),
        ("summaryOnly", "false"),
        ("percentiles", "90;95;99"),
        ("samplersRegex", "^(login|browse_home|browse_list|browse_detail|signin|withdraw_trial|withdraw_apply)(#biz)?$"),
    ]:
        arg(bc, k, v)
    sp(bl, "classname", "org.apache.jmeter.visualizers.backend.influxdb.InfluxdbBackendListenerClient")

    think_c = E("GenericController", guiclass="LogicControllerGui", testclass="GenericController",
                testname="thinkLoop", enabled="true")

    # ---- active threads monitor: 1 thread per engine, writes to InfluxDB ----
    mon_tg = E("ThreadGroup", guiclass="ThreadGroupGui", testclass="ThreadGroup",
               testname="TG_Monitor", enabled="true")
    sp(mon_tg, "ThreadGroup.on_sample_error", "continue")
    mon_lc = E("elementProp", name="ThreadGroup.main_controller", elementType="LoopController",
               guiclass="LoopControlPanel", testclass="LoopController", testname="Loop Controller",
               enabled="true")
    bp(mon_lc, "LoopController.continue_forever", True)
    sp(mon_lc, "LoopController.loops", "-1")
    mon_tg.append(mon_lc)
    sp(mon_tg, "ThreadGroup.num_threads", "1")
    sp(mon_tg, "ThreadGroup.ramp_time", "0")
    bp(mon_tg, "ThreadGroup.scheduler", True)
    sp(mon_tg, "ThreadGroup.duration", "${__P(duration,600)}")
    sp(mon_tg, "ThreadGroup.delay", "")
    bp(mon_tg, "ThreadGroup.same_user_on_next_iteration", False)

    mon_timer = E("ConstantTimer", guiclass="ConstantTimerGui", testclass="ConstantTimer",
                  testname="MonitorEvery5s", enabled="true")
    sp(mon_timer, "ConstantTimer.delay", "5000")

    mon_s = E("JSR223Sampler", guiclass="TestBeanGUI", testclass="JSR223Sampler",
              testname="monitor_activeThreads", enabled="true")
    sp(mon_s, "scriptLanguage", "groovy")
    sp(mon_s, "script", """try {
    def raw = org.apache.jmeter.threads.JMeterContextService.getNumberOfThreads()
    def n = raw > 0 ? raw - 1 : 0
    def engine = System.getProperty('engine_id') ?: '1'
    def url = props.get('influxdb_url') ?: 'http://127.0.0.1:8086/write?db=jmeter'
    def conn = new URL(url).openConnection()
    conn.requestMethod = 'POST'
    conn.doOutput = true
    conn.setConnectTimeout(2000)
    conn.setReadTimeout(2000)
    conn.setRequestProperty('Content-Type', 'text/plain')
    conn.outputStream.withWriter('UTF-8') { w ->
        w.write("active_threads,application=snowy-loadtest,engine=${engine} value=${n}i\\n")
    }
    conn.responseCode
} catch (Exception e) {
    log.warn('activeThreads write failed: ' + e.message)
}""")
    sp(mon_s, "parameters", "")
    sp(mon_s, "filename", "")
    sp(mon_s, "cacheKey", "")
    bp(mon_s, "cacheKey_1", True)

    tg_children = [
        (once, [(bind, None)]),
        (think_c, [(timer, None), (pick, None)]),
        (switch, [
            (login_c, [(login_s, [(jp, None)])]),
            (browse_c, [(bswitch, [
                (home_s, None),
                (list_s, [(extractor("extractProductId", "productId", "$.data.records[0].id", "EMPTY"), None)]),
                (detail_s, None),
            ])]),
            (signin_c, [(sign_s, None)]),
            (wd_c, [(trial_s, ([(throughput_timer("withdrawPacing", withdraw_tpm, 1), None)]
                               if withdraw_tpm > 0 else [])
                              + [(extractor("extractRequestNo", "requestNo", "$.data.requestNo", "EMPTY"), None)]),
                    (apply_if, [(apply_s, None)])]),
        ]),
        (after, None),
    ]

    root.append(ht([
        (plan, [
            (d, None),
            (hm, None),
            (tg, tg_children),
            (mon_tg, [(mon_timer, None), (mon_s, None)]),
            (bl, None),
        ])
    ]))
    return root


def _indent(elem, level=0):
    pad = "\n" + "  " * level
    if len(elem):
        if not elem.text or not elem.text.strip():
            elem.text = pad + "  "
        for child in list(elem):
            _indent(child, level + 1)
            if not child.tail or not child.tail.strip():
                child.tail = pad + "  "
        last = list(elem)[-1]
        last.tail = pad
    if level and (not elem.tail or not elem.tail.strip()):
        elem.tail = pad


def main():
    out = sys.argv[1]
    root = jmeter_test_plan()
    _indent(root)
    tree = ET.ElementTree(root)
    tree.write(out, encoding="UTF-8", xml_declaration=True)
    ET.parse(out)
    print("generated and parsed OK:", out)


if __name__ == "__main__":
    main()