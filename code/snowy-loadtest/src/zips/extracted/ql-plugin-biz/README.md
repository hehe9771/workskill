# 业务功能插件（ql-plugin-biz）

业务侧核心插件，包含组织人事基础能力，以及挂载在 biz-app 下的招商、商城、订单、会员等业务模块。

## 子模块

| 模块 | 说明 |
|------|------|
| `ql-plugin-biz-api` | 跨服务 API 契约（机构/用户/职位/用户组/主管转移/会员扩展等） |
| `ql-plugin-biz-api-context` | API 上下文 Bean（Feign 远程实现装配，供其他服务注入） |
| `ql-plugin-biz-feign` | `@FeignClient` 远程调用接口 |
| `ql-plugin-biz-feign-provider` | Feign 提供者，部署于 `ql-biz-app`，委托本地 API 实现 |
| `ql-plugin-biz-func` | 业务实现（Controller / Service / Entity / Mapper） |

## func 主要业务包（`vip.ql`）

- `biz`：机构、用户、职位、字典、用户组、经营驾驶舱、招商投资（investment）等
- `shop` / `shopconfig`：商品与店铺配置
- `member`：会员、购物车、订金等
- `order`：订单、退款、业务流
- `marketing`：营销活动
- `delivery` / `logistics` / `supplier`：配送、仓储物流、供应商
- `finance`：财务相关
- `role` / `operations`：角色门户、运营分析

## 调用链路

1. 调用方依赖 `*-api` / `*-feign`
2. 通过 Feign 访问 `ql-biz-app`
3. `*-feign-provider` 接收请求并委托 `*-api` 实现（位于 `*-func`）
