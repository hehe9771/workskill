package vip.ql.shop.modular.productcomment.service.impl;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.util.ReflectionTestUtils;
import vip.ql.common.exception.CommonException;
import vip.ql.order.api.OrderApi;
import vip.ql.order.modular.manage.entity.ShopOrder;
import vip.ql.order.modular.manage.entity.ShopOrderProduct;
import vip.ql.shop.modular.product.mapper.ShopProductMapper;
import vip.ql.shop.modular.productcomment.entity.ShopProductComment;
import vip.ql.shop.modular.productcomment.mapper.ShopProductCommentMapper;
import vip.ql.shop.modular.productcomment.param.ShopProductCommentClientAddParam;
import vip.ql.shop.modular.productcomment.support.ShopProductCommentImageUploadSupport;

import java.util.Date;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class ShopProductCommentClientServiceImplTest {

    private ShopProductCommentMapper commentMapper;
    private OrderApi orderApi;
    private ShopProductMapper productMapper;
    private ShopProductCommentImageUploadSupport imageUploadSupport;
    private ShopProductCommentClientServiceImpl service;

    @BeforeEach
    void setUp() {
        commentMapper = mock(ShopProductCommentMapper.class);
        orderApi = mock(OrderApi.class);
        productMapper = mock(ShopProductMapper.class);
        imageUploadSupport = mock(ShopProductCommentImageUploadSupport.class);
        service = new ShopProductCommentClientServiceImpl();
        ReflectionTestUtils.setField(service, "shopProductCommentMapper", commentMapper);
        ReflectionTestUtils.setField(service, "orderApi", orderApi);
        ReflectionTestUtils.setField(service, "shopProductMapper", productMapper);
        ReflectionTestUtils.setField(service, "imageUploadSupport", imageUploadSupport);
    }

    @Test
    void addUsesServerOwnedIdentityAndReviewState() {
        ShopOrder order = new ShopOrder();
        order.setId(5001L);
        order.setUserId(1001L);
        order.setOrderStatus("40");
        order.setReceiptTime(new Date());
        ShopOrderProduct productLine = new ShopOrderProduct();
        productLine.setProductId(4001L);
        productLine.setSkuId(6001L);
        when(orderApi.requireById(5001L)).thenReturn(order);
        when(orderApi.listProductsByOrderId(5001L)).thenReturn(List.of(productLine));
        when(commentMapper.selectCount(any())).thenReturn(0L);

        service.add(1001L, addParam());

        ArgumentCaptor<ShopProductComment> captor = ArgumentCaptor.forClass(ShopProductComment.class);
        verify(commentMapper).insert(captor.capture());
        assertEquals(1001L, captor.getValue().getUserId());
        assertEquals("SHOW", captor.getValue().getStatus());
        assertEquals("Y", captor.getValue().getAnonymousFlag());
        verify(productMapper).refreshCommentStats(4001L);
    }

    @Test
    void addRejectsReviewForAnotherUsersOrder() {
        ShopOrder order = new ShopOrder();
        order.setId(5001L);
        order.setUserId(1002L);
        when(orderApi.requireById(5001L)).thenReturn(order);

        assertThrows(CommonException.class, () -> service.add(1001L, addParam()));

        verify(commentMapper, never()).insert(any());
    }

    @Test
    void uploadRejectsMimeSpoofedContent() {
        MockMultipartFile file = new MockMultipartFile(
                "file", "review.png", "image/png", "not-an-image".getBytes());

        CommonException error = assertThrows(CommonException.class, () -> service.uploadImage(file));

        assertEquals("仅支持JPG、PNG、GIF或WEBP图片", error.getMessage());
        verify(imageUploadSupport, never()).uploadReturnUrl(any());
    }

    @Test
    void parseImagesReadsUrlObjectsAndPlainUrls() {
        List<String> images = ReflectionTestUtils.invokeMethod(service, "parseImages",
                "[{\"url\":\"https://cdn.example/a.png\"},\"https://cdn.example/b.png\"]");
        assertEquals(List.of("https://cdn.example/a.png", "https://cdn.example/b.png"), images);
    }

    @Test
    void parseImagesSplitsCommaSeparatedUrls() {
        List<String> images = ReflectionTestUtils.invokeMethod(service, "parseImages",
                "https://cdn.example/a.png, https://cdn.example/b.png");
        assertEquals(List.of("https://cdn.example/a.png", "https://cdn.example/b.png"), images);
    }

    private static ShopProductCommentClientAddParam addParam() {
        ShopProductCommentClientAddParam param = new ShopProductCommentClientAddParam();
        param.setOrderId(5001L);
        param.setProductId(4001L);
        param.setSkuId(6001L);
        param.setProductScore(5);
        param.setLogisticsScore(4);
        param.setServiceScore(5);
        param.setContent("good");
        param.setImages(List.of("https://example.test/review.png"));
        param.setAnonymous(true);
        return param;
    }
}
