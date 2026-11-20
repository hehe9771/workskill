/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.common.util;

import cn.hutool.core.util.StrUtil;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.safety.Safelist;

/**
 * 对外富文本消毒：去掉脚本与事件，保留排版标签。
 *
 * @author lyq
 */
public final class HtmlSanitizeSupport {

    private static final Safelist SAFELIST = Safelist.none()
            .addTags("p", "br", "div", "span", "img", "a",
                    "table", "thead", "tbody", "tr", "th", "td",
                    "ul", "ol", "li",
                    "h1", "h2", "h3", "h4", "h5", "h6",
                    "strong", "em", "b", "i", "u",
                    "video", "source")
            .addAttributes("img", "src", "alt")
            .addAttributes("a", "href", "target")
            .addAttributes("video", "src", "poster", "controls", "width", "height",
                    "preload", "playsinline", "muted")
            .addAttributes("source", "src", "type")
            .addProtocols("img", "src", "http", "https")
            .addProtocols("a", "href", "http", "https")
            .addProtocols("video", "src", "http", "https")
            .addProtocols("video", "poster", "http", "https")
            .addProtocols("source", "src", "http", "https");

    private static final Document.OutputSettings OUTPUT =
            new Document.OutputSettings().prettyPrint(false);

    private HtmlSanitizeSupport() {}

    /**
     * 对外富文本消毒：空白原样返回，其余走 Jsoup Safelist，脚本和事件属性会被剥掉。
     */
    public static String sanitize(String html) {
        if (html == null || StrUtil.isBlank(html)) {
            return html;
        }
        return Jsoup.clean(html, "", SAFELIST, OUTPUT);
    }
}
