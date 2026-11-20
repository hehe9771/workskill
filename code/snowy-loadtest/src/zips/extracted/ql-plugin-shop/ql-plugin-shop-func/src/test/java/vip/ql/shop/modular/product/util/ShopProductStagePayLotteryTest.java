package vip.ql.shop.modular.product.util;

import org.junit.jupiter.api.Test;
import vip.ql.common.exception.CommonException;
import vip.ql.shop.modular.product.entity.ShopProduct;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ShopProductStagePayLotteryTest {

    @Test
    void stageOffClearsLottery() {
        ShopProduct product = new ShopProduct();
        product.setAllowStagePay("N");
        product.setStagePayLottery("Y");
        ShopProductStagePayRules.apply(product);
        assertEquals("N", product.getStagePayLottery());
    }

    @Test
    void stageOnKeepsLottery() {
        ShopProduct product = stageProduct();
        product.setStagePayLottery("Y");
        ShopProductStagePayRules.apply(product);
        assertEquals("Y", product.getStagePayLottery());
        assertEquals("Y", ShopProductStagePayRules.clientLottery(product));
    }

    @Test
    void clientLotteryHiddenWhenStageOff() {
        ShopProduct product = new ShopProduct();
        product.setAllowStagePay("N");
        product.setStagePayLottery("Y");
        assertEquals("N", ShopProductStagePayRules.clientLottery(product));
    }

    @Test
    void invalidRatioStillRejected() {
        ShopProduct product = new ShopProduct();
        product.setAllowStagePay("Y");
        product.setStagePayLottery("Y");
        assertThrows(CommonException.class, () -> ShopProductStagePayRules.apply(product));
    }

    private static ShopProduct stageProduct() {
        ShopProduct product = new ShopProduct();
        product.setAllowStagePay("Y");
        product.setStage1Ratio(50);
        product.setStage2Ratio(50);
        product.setStage1PayMethods("WECHAT,ALIPAY,BALANCE");
        product.setStage2PayMethods("WECHAT,ALIPAY");
        return product;
    }
}
