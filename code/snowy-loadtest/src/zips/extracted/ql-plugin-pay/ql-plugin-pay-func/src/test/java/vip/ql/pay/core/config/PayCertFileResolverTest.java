package vip.ql.pay.core.config;

import cn.hutool.core.io.FileUtil;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PayCertFileResolverTest {

    private static final String PEM = "-----BEGIN CERTIFICATE-----\r\nMIIBtest\r\n-----END CERTIFICATE-----";

    @Test
    void pemContentIsWrittenToStableLocalFile() {
        String path = PayCertFileResolver.toLocalPath(PEM, ".crt");
        assertTrue(path.endsWith(".crt"));
        assertEquals("-----BEGIN CERTIFICATE-----\nMIIBtest\n-----END CERTIFICATE-----\n", FileUtil.readUtf8String(path));
        assertEquals(path, PayCertFileResolver.toLocalPath("  " + PEM + "\n", ".crt"));
    }

    @Test
    void legacyPathIsKeptAndBlankIsNull() {
        assertEquals("/www/cert/apiclient_key.pem", PayCertFileResolver.toLocalPath(" /www/cert/apiclient_key.pem ", ".pem"));
        assertNull(PayCertFileResolver.toLocalPath("  ", ".pem"));
    }
}
