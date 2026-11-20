# 支付功能插件（ql-plugin-pay）

> 支付宝、微信、会员余额及聚合通道的统一支付能力封装。业务插件**只需引入 `ql-plugin-pay-api`**，通过 `PayApi` 即可完成创建支付、查询状态、退款、订阅支付成功事件等操作。

---

## 一、架构定位

```
┌─────────────────────┐         调用                ┌────────────────────────┐
│  业务插件            │ ───────────────────────►   │  ql-plugin-pay-api  │
│  (ql-plugin-xxx) │  PayApi / PaySuccessEvent  │  （只含接口、DTO、事件） │
└─────────────────────┘                            └────────────────────────┘
                                                              ▲ implements
                                                              │
                                                   ┌────────────────────────┐
                                                   │  ql-plugin-pay-func │
                                                   │  PayChannelHandler SPI │
                                                   │  Wx/Ali/余额/聚合通道   │
                                                   └────────────────────────┘
```

**重要概念**：

- `pay_order` 表是本插件内部的 **支付流水表**，不是业务订单表。
- 业务方拥有自己的业务订单表（例如 `shop_order`）时，用 **`outTradeNo`（商户订单号）** 作为关联键。
- 业务方不需要直接读写 `pay_order` 表，所有操作都通过 `PayApi`。
- `outTradeNo` 业务方可传可不传：传了用业务方的，没传 pay 插件自动生成。
- **余额支付** `PayPlatformEnum.BALANCE`：`preparePay` 同步扣减会员余额并发布 `PaySuccessEvent`（无第三方回调）。创建时请传 `payUserId`、`bizOrderId`。

---

## 二、业务插件接入

### 2.1 pom 依赖

在业务插件的 `pom.xml` 里**只引 `ql-plugin-pay-api`**，绝对不要直接依赖 `ql-plugin-pay` 本体：

```
<dependency>
    <groupId>vip.ql</groupId>
    <artifactId>ql-plugin-pay-api</artifactId>
</dependency>
```

> 框架规范：插件之间互相调用仅允许通过 api 接口；直接引入对方插件本体属于违规。

### 2.2 注入 PayApi

```
@Service
public class ShopOrderServiceImpl {

    @Resource
    private PayApi payApi;

    // ...
}
```

---

## 三、PayApi 接口速查

| 方法 | 入参 | 返回 | 说明 |
|------|------|------|------|
| `createOrder(PayCreateParam)` | outTradeNo(可选) / subject / body / orderAmount / payPlatform | `PayCreateResult`（id, outTradeNo） | 创建支付订单 |
| `queryStatus(String outTradeNo)` | 商户订单号 | `PayStatusEnum` | 查询简化状态 |
| `getOrderInfo(String outTradeNo)` | 商户订单号 | `PayOrderInfo` | 获取订单只读视图 |
| `refund(PayRefundParam)` | outTradeNo / refundAmount | void | 发起退款 |
| `preparePay(outTradeNo, PayPrepareParam)` | 调起来源/code/openId | `PayPrepareResult` | 统一多通道调起 |
| `syncPayStatus(outTradeNo)` | 商户订单号 | `PayStatusEnum` | 主动同步通道状态 |
| `close(outTradeNo)` | 商户订单号 | void | 关闭未支付订单 |

支持平台见 `PayPlatformEnum`：`ALIPAY` / `WXPAY` / `LESHUA_WX` / `LESHUA_ALI` / `SAOMAFU` / `SAOMAFU_ALI` / `FAST_MONEY` / `FAST_ALIPAY` / `QUICK_PAY` / `ZJZF` / `CHINAUMS` / `JOINPAY`。

统一回调入口：`POST /pay/notify/{platform}`、`POST /pay/notify/{platform}/refund`。
聚合通道配置：`/pay/channel/**`（插件/商户/路由）。

### 简化状态枚举 `PayStatusEnum`

| 值 | 含义 |
|----|------|
| `UNPAID` | 未支付（含下单未付、用户支付中） |
| `PAID` | 已支付 |
| `CLOSED` | 已关闭/撤销/失败 |
| `REFUNDED` | 已发生退款 |

业务方只需理解这 4 个状态，pay 插件内部会把支付宝/微信原生状态映射过来。

---

## 四、快速接入示例

### 4.1 创建支付订单

```
@Resource
private PayApi payApi;

public String startPay(ShopOrder shopOrder) {
    PayCreateParam param = new PayCreateParam();
    param.setOutTradeNo(shopOrder.getOrderNo());     // 用业务方自己的单号关联
    param.setSubject("商品-" + shopOrder.getProductName());
    param.setBody("订单描述");
    param.setOrderAmount(shopOrder.getAmount());     // 字符串，单位元，如 "29.90"
    param.setPayPlatform(PayPlatformEnum.WXPAY.getValue()); // ALIPAY 或 WXPAY

    PayCreateResult result = payApi.createOrder(param);
    // result.getId()         pay_order 主键，给后续 controller 调起微信/支付宝下单接口用
    // result.getOutTradeNo() 最终生效的商户单号
    return result.getId();
}
```

> 注意：`createOrder` 只是创建支付流水。要真正拉起微信/支付宝支付页面，业务方应在前端调用本插件已有的 `/pay/wx/**` 或 `/pay/ali/**` 接口（见下方"内置接口"）。

### 4.2 查询订单状态

```
PayStatusEnum status = payApi.queryStatus(shopOrder.getOrderNo());
if (status == PayStatusEnum.PAID) {
    // 已支付
}
```

### 4.3 订阅支付成功事件（推荐方式，比轮询查询好）

支付宝/微信回调到达后，pay 插件会自动发布 `PaySuccessEvent`。业务方监听即可：

```
@Component
public class ShopPaymentListener {

    @Resource
    private ShopOrderService shopOrderService;

    @EventListener
    public void onPaySuccess(PaySuccessEvent event) {
        // event.getOutTradeNo()  关联到业务方自己的订单
        // event.getTradeNo()     支付平台流水号
        // event.getPayAmount()   实际支付金额（元）
        // event.getPayPlatform() ALIPAY / WXPAY
        // event.getPayTime()     支付完成时间
        shopOrderService.markAsPaid(event.getOutTradeNo(), event.getPayAmount());
    }
}
```

**线程模型**：默认同步执行，若业务方处理较重，可叠加 `@Async`（需开 `@EnableAsync`），避免阻塞回调线程。

---

## 五、退款

### 5.1 发起退款

```
PayRefundParam param = new PayRefundParam();
param.setOutTradeNo(shopOrder.getOrderNo());
param.setRefundAmount("9.90");
payApi.refund(param);
```

### 5.2 订阅退款成功事件

```
@EventListener
public void onRefundSuccess(PayRefundSuccessEvent event) {
    // event.getOutTradeNo() / event.getRefundNo() / event.getRefundAmount() / event.getRefundTime()
}
```

> 支付宝退款是同步返回成功的，事件在创建退款记录时立即发布；微信退款异步回调，事件在收到回调时发布。两种情况都会触发同一个事件类。

---

## 六、配置项清单

支付凭证通过参数配置中心管理（`dev_config` 表）。本插件启动时通过 `DevConfigApi` 读取，必须先在管理后台配置完成，否则相关支付通道无法使用。

### 支付宝配置（公钥证书模式）

| 配置 KEY | 含义 |
|----------|------|
| `QL_PAY_ALI_APP_ID` | 应用编号 |
| `QL_PAY_ALI_PRIVATE_KEY` | 应用私钥 |
| `QL_PAY_ALI_MCH_USER_ID` | 商家用户 ID |
| `QL_PAY_ALI_CERT_PATH` | 支付宝公钥证书路径 |
| `QL_PAY_ALI_ROOT_CERT_PATH` | 支付宝根证书路径 |
| `QL_PAY_ALI_APP_CERT_PATH` | 应用公钥证书路径 |
| `QL_PAY_ALI_SERVER_URL` | 支付宝支付网关 |
| `QL_PAY_ALI_NOTIFY_URL` | 支付回调地址 |

### 微信支付配置

| 配置 KEY | 含义 |
|----------|------|
| `QL_PAY_WX_APP_ID` | 应用编号 |
| `QL_PAY_WX_APP_SECRET` | AppSecret |
| `QL_PAY_WX_MCH_ID` | 商户号 |
| `QL_PAY_WX_MCH_KEY` | 商户 V2 密钥 |
| `QL_PAY_WX_KEY_PATH` | p12 证书路径 |
| `QL_PAY_WX_PUB_KEY_PATH` | pub_key.pem 证书路径 |
| `QL_PAY_WX_PUB_KEY_ID` | 公钥 ID |
| `QL_PAY_WX_PRIVATE_KEY_PATH` | apiclient_key.pem 路径 |
| `QL_PAY_WX_PRIVATE_CERT_PATH` | apiclient_cert.pem 路径 |
| `QL_PAY_WX_CERT_SERIAL_NO` | API V3 证书序列号 |
| `QL_PAY_WX_API_V3_KEY` | API V3 秘钥值 |
| `QL_PAY_WX_NOTIFY_URL` | 支付回调地址 |
| `QL_PAY_WX_REFUND_NOTIFY_URL` | 退款回调地址 |

---

## 七、内置 HTTP 接口（前端直接调）

业务方完成 `payApi.createOrder` 后，需要前端调用以下接口拉起对应支付平台。这些接口由本插件已实现，无需业务方再写：

| 路径 | 用途 |
|------|------|
| `POST /pay/ali/createPcPay` | 支付宝 PC 网页支付 |
| `POST /pay/ali/createWapPay` | 支付宝 H5/手机网页支付 |
| `POST /pay/ali/createQrPay` | 支付宝扫码支付（二维码） |
| `POST /pay/ali/createCodePay` | 支付宝付款码支付 |
| `POST /pay/wx/createQrPay` | 微信扫码支付 |
| `POST /pay/wx/createH5Pay` | 微信 H5 支付 |
| `POST /pay/wx/createJsPay` | 微信 JSAPI（公众号内）支付 |
| `POST /pay/wx/createCodePay` | 微信付款码支付 |
| `POST /pay/ali/notifyUrl` | 支付宝异步通知（无需业务方调用） |
| `POST /pay/wx/notifyUrl` | 微信异步通知（无需业务方调用） |

---

## 八、常见问题

**Q1: 业务方一定要建自己的订单表吗？**

不一定。简单场景下 `pay_order` 就够用了；但只要业务有自己的订单概念（商品、状态机、关联用户等），强烈建议另建业务表，用 `outTradeNo` 与 `pay_order` 关联。

**Q2: `outTradeNo` 我传还是不传？**

业务方有自己的订单号体系就传，更方便对账；没有就让 pay 自动生成（雪花算法 ID）。

**Q3: 金额单位是元还是分？**

**元**，字符串类型，例如 `"0.01"`、`"29.90"`。所有金额字段都统一这个规则。

**Q4: 支付成功后业务方怎么知道？**

两种方式择一：
- **推荐**：`@EventListener` 订阅 `PaySuccessEvent`（实时、自动）。
- **兜底**：业务方主动调 `payApi.queryStatus(outTradeNo)` 轮询。

**Q5: 我的业务插件能 import `vip.ql.pay.modular.xxx` 吗？**

**不能**。那是 `ql-plugin-pay` 实现层的包，跨插件 import 等同于直接依赖对方插件，违反框架规范。所有跨插件能用到的东西都已经放在 `vip.ql.pay.api.*` 包内。

**Q6: 回调地址（notifyUrl）怎么配？**

在管理后台的参数配置中填写完整的对外可访问 URL，例如 `https://your.domain.com/pay/wx/notifyUrl`。本地开发可以用内网穿透（如 cpolar、ngrok）暴露本机端口。

---

## 九、插件内部结构（开发者参考）

```
ql-plugin-pay-api/                     ← 对外接口（业务方依赖这个）
  vip/ql/pay/api/
    ├── PayApi.java                       支付能力接口
    ├── enums/
    │   ├── PayStatusEnum.java            对外简化状态
    │   └── PayPlatformEnum.java          支付平台
    ├── event/
    │   ├── PaySuccessEvent.java          支付成功事件
    │   └── PayRefundSuccessEvent.java    退款成功事件
    └── pojo/
        ├── PayCreateParam.java           创建参数
        ├── PayCreateResult.java          创建返回
        ├── PayOrderInfo.java             订单只读视图
        └── PayRefundParam.java           退款参数

ql-plugin-pay/                         ← 实现层（不对外暴露）
  vip/ql/pay/
    ├── core/
    │   ├── config/PayConfigure.java      微信/支付宝凭证初始化
    │   ├── consts/                       常量
    │   ├── enums/PayYesNoEnum.java
    │   └── wx/                           微信 SDK 二次封装
    └── modular/
        ├── order/                        订单流水模块
        │   ├── controller/               管理后台 controller（业务方不调）
        │   ├── entity/                   PayOrder / PayOrderDetails / PayOrderRefund
        │   ├── enums/                    内部状态枚举
        │   ├── mapper/
        │   ├── param/
        │   ├── provider/PayApiProvider   ★ 对外接口实现
        │   └── service/
        │       └── impl/                 ★ 事件发布点在 PayOrderRefundServiceImpl
        ├── wx/                           ★ 事件发布点在 PayWxServiceImpl.updateOrderInfo
        └── ali/                          ★ 事件发布点在 PayAliServiceImpl.updateOrderInfo
```

#### 支付功能插件api接口: ql-plugin-pay-api

#### 支付功能插件func实现: ql-plugin-pay-func
