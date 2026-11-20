/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.pay.core.config;

import cn.hutool.core.io.FileUtil;
import cn.hutool.core.util.CharsetUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.crypto.SecureUtil;
import vip.ql.common.exception.CommonException;

import java.io.File;
import java.io.InputStream;
import java.security.cert.CertificateFactory;
import java.security.cert.X509Certificate;

/**
 * 支付证书解析：配置值可以是后台上传的证书内容（PEM），也可以是历史的服务器文件路径。
 * SDK 只认文件路径，内容会按摘要落到本机临时目录，多实例各自落盘互不依赖。
 *
 * @author lyq
 **/
public final class PayCertFileResolver {

    private static final String PEM_PREFIX = "-----BEGIN";

    private static final String CERT_DIR = "ql-pay-cert";

    private PayCertFileResolver() {
    }

    public static boolean isPemContent(String value) {
        return StrUtil.isNotBlank(value) && StrUtil.trim(value).startsWith(PEM_PREFIX);
    }

    /**
     * 转为本机可读的证书文件路径，空值返回 null
     */
    public static String toLocalPath(String value, String suffix) {
        if (StrUtil.isBlank(value)) {
            return null;
        }
        if (!isPemContent(value)) {
            return StrUtil.trim(value);
        }
        String content = StrUtil.trim(value).replace("\r\n", "\n") + "\n";
        File file = FileUtil.file(FileUtil.getTmpDirPath(), CERT_DIR, SecureUtil.sha256(content) + suffix);
        if (!file.exists()) {
            FileUtil.writeString(content, file, CharsetUtil.CHARSET_UTF_8);
        }
        return file.getAbsolutePath();
    }

    /**
     * 从商户证书 apiclient_cert.pem 读取证书序列号
     */
    public static String readCertSerialNo(String certPath) {
        try (InputStream inputStream = FileUtil.getInputStream(certPath)) {
            X509Certificate certificate = (X509Certificate) CertificateFactory.getInstance("X.509")
                    .generateCertificate(inputStream);
            return certificate.getSerialNumber().toString(16).toUpperCase();
        } catch (Exception e) {
            throw new CommonException("微信支付商户证书解析失败，请重新上传 apiclient_cert.pem：{}", e.getMessage());
        }
    }
}
