/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.mq.listener;

import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.rabbitmq.client.Channel;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.amqp.support.AmqpHeaders;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.stereotype.Component;
import vip.ql.member.modular.balance.service.MemberBalanceAsyncTransferService;
import vip.ql.mq.constant.QlMqConstant;

import java.io.IOException;

/**
 * 余额异步转账 MQ 消费者
 *
 * @author lyq
 */
@Slf4j
@Component
@ConditionalOnProperty(name = "ql.mq.enabled", havingValue = "true")
public class BalanceTransferListener {

    @Resource
    private MemberBalanceAsyncTransferService memberBalanceAsyncTransferService;

    @RabbitListener(queues = QlMqConstant.QUEUE_BALANCE_TRANSFER)
    public void onMessage(String body, Channel channel, @Header(AmqpHeaders.DELIVERY_TAG) long tag) throws IOException {
        try {
            JSONObject json = JSONUtil.parseObj(body);
            String transferId = json.getStr("transferId");
            if (StrUtil.isBlank(transferId)) {
                log.warn("余额转账消息缺少 transferId body={}", body);
                channel.basicNack(tag, false, false);
                return;
            }
            memberBalanceAsyncTransferService.processOne(transferId);
            channel.basicAck(tag, false);
        } catch (Exception e) {
            log.warn("余额转账消息处理失败 body={} err={}", body, e.getMessage());
            // 进入 DLQ；业务兜底 Scheduled 仍会扫 PENDING
            channel.basicNack(tag, false, false);
        }
    }
}
