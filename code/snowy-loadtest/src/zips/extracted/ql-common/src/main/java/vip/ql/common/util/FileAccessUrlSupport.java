package vip.ql.common.util;

import cn.hutool.core.util.StrUtil;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 把文件下载地址改写成当前环境的 file-url。
 * 商品图里常留下旧域名、localhost 或少了域名前缀的相对路径，浏览器按页面来源打不开。
 */
public final class FileAccessUrlSupport {

    private static final Pattern FILE_API = Pattern.compile("(/dev/file/(?:download|authDownload)\\?\\S*)");

    private FileAccessUrlSupport() {
    }

    /**
     * @param raw     已存的图片地址，可以是完整 URL、相对路径或文件 id
     * @param fileUrl ql.config.common.file-url，例如 https://host/api/webapp
     */
    public static String toFileUrl(String raw, String fileUrl) {
        String value = StrUtil.trim(raw);
        if (StrUtil.isBlank(value)) {
            return value;
        }
        String base = StrUtil.removeSuffix(StrUtil.blankToDefault(fileUrl, "").trim(), "/");
        if (StrUtil.isBlank(base)) {
            return value;
        }
        Matcher matcher = FILE_API.matcher(value);
        if (matcher.find()) {
            return base + matcher.group(1);
        }
        if (value.startsWith("/dev/file/")) {
            return base + value;
        }
        if (value.startsWith("dev/file/")) {
            return base + "/" + value;
        }
        if (value.matches("\\d{10,}")) {
            return base + "/dev/file/download?id=" + value;
        }
        return value;
    }
}
