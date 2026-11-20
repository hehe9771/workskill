package vip.ql.pay.modular.channel.support;

import org.junit.jupiter.api.Test;
import vip.ql.common.exception.CommonException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class PaySceneCallKeysTest {

    @Test
    void blankSceneUsesEmptyBucket() {
        assertEquals("", PaySceneCallKeys.normalize(null));
        assertEquals("", PaySceneCallKeys.normalize("   "));
    }

    @Test
    void trimsScene() {
        assertEquals("H5", PaySceneCallKeys.normalize("  H5  "));
    }

    @Test
    void sceneLongerThan64IsUnavailable() {
        CommonException ex = assertThrows(CommonException.class,
                () -> PaySceneCallKeys.normalize("a".repeat(65)));
        assertEquals("当前支付通道暂不可用", ex.getMessage());
    }
}
