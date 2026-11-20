/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.shop.modular.productcomment.support;

import cn.hutool.core.io.IoUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.http.HttpRequest;
import cn.hutool.http.HttpResponse;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;
import vip.ql.common.exception.CommonException;

import java.io.IOException;

/**
 * 评价图上传：HTTP 直连 web-app，规避 OpenFeign 把 MultipartFile 编进 query。
 *
 * @author lyq
 */
@Component
public class ShopProductCommentImageUploadSupport {

    private static final String UPLOAD_PATH = "/feign/dev/file/uploadDynamicReturnUrl";

    @Value("${ql.web-app.base-url:http://127.0.0.1:9101}")
    private String webAppBaseUrl;

    /** Feign 会把 MultipartFile 编进 query，这里改 HTTP 表单直传 web-app。 */
    public String uploadReturnUrl(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new CommonException("上传文件不能为空");
        }
        String filename = StrUtil.blankToDefault(file.getOriginalFilename(), "image.jpg");
        String baseUrl = StrUtil.removeSuffix(StrUtil.blankToDefault(webAppBaseUrl, "http://127.0.0.1:9101").trim(), "/");
        try {
            HttpResponse response = HttpRequest.post(baseUrl + UPLOAD_PATH)
                    .form("file", IoUtil.readBytes(file.getInputStream()), filename)
                    .timeout(30000)
                    .execute();
            if (!response.isOk()) {
                throw new CommonException("文件上传失败");
            }
            String url = extractUrl(StrUtil.trim(response.body()));
            if (StrUtil.isBlank(url)) {
                throw new CommonException("文件上传失败：返回地址为空");
            }
            return url;
        } catch (CommonException e) {
            throw e;
        } catch (IOException e) {
            throw new CommonException("读取上传文件失败");
        } catch (Exception e) {
            throw new CommonException("文件上传失败");
        }
    }

    private static String extractUrl(String body) {
        if (StrUtil.isBlank(body)) {
            return body;
        }
        if (JSONUtil.isTypeJSONObject(body)) {
            JSONObject obj = JSONUtil.parseObj(body);
            String data = obj.getStr("data");
            if (StrUtil.isNotBlank(data)) {
                return data;
            }
        }
        if (body.startsWith("\"") && body.endsWith("\"") && body.length() > 1) {
            return StrUtil.unWrap(body, '"');
        }
        return body;
    }
}
