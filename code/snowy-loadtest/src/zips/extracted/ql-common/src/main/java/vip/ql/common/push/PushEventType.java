package vip.ql.common.push;

public enum PushEventType {
    USER_ORDER_SHIPPED("订单已发货", "您的订单已发货，点击查看物流"),
    USER_DELIVERY_STARTED("订单开始配送", "您的订单正在配送，请留意收货"),
    STATION_DELIVERY_ASSIGNED("有新的配送订单", "您有一笔待配送订单，请及时处理"),
    STATION_REPLENISH_SHIPPED("补货已发货", "您的站点补货已发出，请查看补货单"),
    WAREHOUSE_REPLENISH_REQUESTED("收到站点补货申请", "配送站提交了补货申请，请及时处理"),
    WAREHOUSE_PURCHASE_SHIPPED("采购补货已发货", "您的采购货物已发出，请查看运输信息"),
    STATION_TRANSFER_REQUESTED("收到转单申请", "您收到一笔转单申请，请同意或拒绝"),
    STATION_TRANSFER_ACCEPTED("转单已同意", "对方已同意转单，请查看处理结果"),
    STATION_TRANSFER_REJECTED("转单被拒绝", "对方拒绝了转单，请查看原因"),
    STATION_DELIVERY_UNFINISHED_REMINDER("配送未完成提醒", "您有配送订单尚未送达，请及时处理");
    public final String title;
    public final String content;

    PushEventType(String title, String content) {
        this.title = title;
        this.content = content;
    }
}
