package vip.ql.marketing.modular.giftcard.service.impl;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;
import vip.ql.marketing.modular.giftcard.entity.MarketingGiftcard;
import vip.ql.marketing.modular.giftcard.entity.MarketingGiftcardBatch;
import vip.ql.marketing.modular.giftcard.entity.MarketingGiftcardCode;
import vip.ql.marketing.modular.giftcard.service.MarketingGiftcardBatchService;
import vip.ql.marketing.modular.giftcard.service.MarketingGiftcardService;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.ArgumentMatchers.anyCollection;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class MarketingGiftcardCodeServiceImplTest {

    private MarketingGiftcardBatchService marketingGiftcardBatchService;
    private MarketingGiftcardService marketingGiftcardService;
    private MarketingGiftcardCodeServiceImpl service;

    @BeforeEach
    void setUp() {
        marketingGiftcardBatchService = mock(MarketingGiftcardBatchService.class);
        marketingGiftcardService = mock(MarketingGiftcardService.class);
        service = new MarketingGiftcardCodeServiceImpl();
        ReflectionTestUtils.setField(service, "marketingGiftcardBatchService", marketingGiftcardBatchService);
        ReflectionTestUtils.setField(service, "marketingGiftcardService", marketingGiftcardService);
    }

    @Test
    void fillDisplayNames_nullNamesStayEmpty() {
        MarketingGiftcardBatch batch = new MarketingGiftcardBatch();
        batch.setId(11L);
        batch.setBatchName(null);
        when(marketingGiftcardBatchService.listByIds(anyCollection())).thenReturn(List.of(batch));

        MarketingGiftcard card = new MarketingGiftcard();
        card.setId(22L);
        card.setGiftcardName(null);
        when(marketingGiftcardService.listByIds(anyCollection())).thenReturn(List.of(card));

        MarketingGiftcardCode code = new MarketingGiftcardCode();
        code.setBatchId(11L);
        code.setGiftcardId(22L);

        ReflectionTestUtils.invokeMethod(service, "fillDisplayNames", List.of(code));

        assertNull(code.getBatchName());
        assertNull(code.getGiftcardName());
    }

    @Test
    void fillDisplayNames_unassignedCodeSkipsGiftcardLookup() {
        MarketingGiftcardBatch batch = new MarketingGiftcardBatch();
        batch.setId(11L);
        batch.setBatchName("批次A");
        when(marketingGiftcardBatchService.listByIds(anyCollection())).thenReturn(List.of(batch));

        MarketingGiftcardCode code = new MarketingGiftcardCode();
        code.setBatchId(11L);
        code.setGiftcardId(null);

        ReflectionTestUtils.invokeMethod(service, "fillDisplayNames", List.of(code));

        assertEquals("批次A", code.getBatchName());
        assertNull(code.getGiftcardName());
        verify(marketingGiftcardService, never()).listByIds(anyCollection());
    }
}
