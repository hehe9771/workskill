package vip.ql.biz.modular.mallmessage.provider;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import vip.ql.biz.modular.mallmessage.param.BizMallMessageSaveParam;
import vip.ql.biz.modular.mallmessage.service.BizMallMessageService;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class MallMessageNotifyApiProviderTest {

    @Mock
    private BizMallMessageService bizMallMessageService;
    @InjectMocks
    private MallMessageNotifyApiProvider provider;

    @Test
    void sendToUser_publishesTargetedInternalMessage() {
        provider.sendToUser(33L, "请完善配送站资料", "请填写站点名称和地址",
                "/pages/role/gift-claim/index?roleId=902");

        ArgumentCaptor<BizMallMessageSaveParam> captor = ArgumentCaptor.forClass(BizMallMessageSaveParam.class);
        verify(bizMallMessageService).publish(captor.capture());
        BizMallMessageSaveParam message = captor.getValue();
        assertEquals("BUSINESS", message.getMessageType());
        assertEquals(60, message.getTargetType());
        assertEquals("33", message.getTargetIds().get(0));
        assertEquals("INTERNAL", message.getJumpType());
        assertEquals("/pages/role/gift-claim/index?roleId=902", message.getJumpUrl());
        assertEquals("请完善配送站资料", message.getTitle());
    }

    @Test
    void sendToUser_skipsWhenUserMissing() {
        provider.sendToUser(null, "标题", "摘要", "/pages/promoter/home/index");
        verify(bizMallMessageService, never()).publish(org.mockito.ArgumentMatchers.any());
    }
}
