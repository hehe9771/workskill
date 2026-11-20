package vip.ql.pay.modular.order.service.impl;

import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import org.apache.ibatis.builder.MapperBuilderAssistant;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.springframework.dao.DuplicateKeyException;
import vip.ql.pay.modular.order.entity.PayOrder;
import vip.ql.pay.modular.order.entity.PayOrderSnapshot;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.verify;

class PayOrderSnapshotServiceImplTest {

    @BeforeAll
    static void initTableInfo() {
        TableInfoHelper.initTableInfo(new MapperBuilderAssistant(new MybatisConfiguration(), ""),
                PayOrderSnapshot.class);
    }

    @Test
    void saveOnPaidSkipsWhenAlreadyExists() {
        PayOrderSnapshotServiceImpl service = spy(new PayOrderSnapshotServiceImpl());
        doReturn(true).when(service).exists(any());

        PayOrder order = new PayOrder();
        order.setOutTradeNo("NO-1");
        service.saveOnPaid(order, "{\"paid\":true}");

        verify(service, never()).save(any(PayOrderSnapshot.class));
    }

    @Test
    void saveOnPaidStoresRequestResponseAndNotify() {
        PayOrderSnapshotServiceImpl service = spy(new PayOrderSnapshotServiceImpl());
        doReturn(false).when(service).exists(any());
        doReturn(true).when(service).save(any(PayOrderSnapshot.class));

        PayOrder order = new PayOrder();
        order.setId(9L);
        order.setOutTradeNo("NO-1");
        order.setPayPlatform("CHINAUMS");
        order.setChannelCode("CHINAUMS");
        order.setMerchantId("898430700001594");
        order.setRequestRaw("{\"req\":1}");
        order.setPayBody("{\"resp\":1}");
        service.saveOnPaid(order, "{\"notify\":1}");

        verify(service).save(org.mockito.ArgumentMatchers.argThat(snapshot ->
                "NO-1".equals(snapshot.getOutTradeNo())
                        && "CHINAUMS".equals(snapshot.getPayPlatform())
                        && "898430700001594".equals(snapshot.getMerchantId())
                        && "{\"req\":1}".equals(snapshot.getRequestRaw())
                        && "{\"resp\":1}".equals(snapshot.getResponseRaw())
                        && "{\"notify\":1}".equals(snapshot.getNotifyRaw())));
    }

    @Test
    void saveOnPaidIgnoresDuplicateKey() {
        PayOrderSnapshotServiceImpl service = spy(new PayOrderSnapshotServiceImpl());
        doReturn(false).when(service).exists(any());
        doThrow(new DuplicateKeyException("dup")).when(service).save(any(PayOrderSnapshot.class));

        PayOrder order = new PayOrder();
        order.setOutTradeNo("NO-1");
        service.saveOnPaid(order, null);

        verify(service).save(any(PayOrderSnapshot.class));
    }
}
