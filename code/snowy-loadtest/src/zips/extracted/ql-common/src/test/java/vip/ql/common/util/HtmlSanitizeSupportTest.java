/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.common.util;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class HtmlSanitizeSupportTest {

    @Test
    void keepsSimpleParagraph() {
        String out = HtmlSanitizeSupport.sanitize("<p>ok</p>");
        assertTrue(out.contains("ok"));
        assertTrue(out.contains("<p>") || out.contains("<p "));
    }

    @Test
    void stripsScriptKeepsText() {
        String out = HtmlSanitizeSupport.sanitize("<script>alert(1)</script><p>x</p>");
        assertFalse(out.toLowerCase().contains("script"));
        assertTrue(out.contains("x"));
    }

    @Test
    void stripsOnerrorAndBadImgSrc() {
        String out = HtmlSanitizeSupport.sanitize("<img src=x onerror=alert(1)>");
        assertFalse(out.toLowerCase().contains("onerror"));
        assertFalse(out.contains("src=x") || out.contains("src=\"x\""));
    }

    @Test
    void stripsJavascriptHref() {
        String out = HtmlSanitizeSupport.sanitize("<a href=\"javascript:alert(1)\">t</a>");
        assertFalse(out.toLowerCase().contains("javascript:"));
        assertTrue(out.contains("t"));
    }

    @Test
    void blankStaysBlank() {
        assertNull(HtmlSanitizeSupport.sanitize(null));
        assertEquals("", HtmlSanitizeSupport.sanitize(""));
        assertEquals("   ", HtmlSanitizeSupport.sanitize("   "));
    }

    @Test
    void keepsHttpsVideoControlsPlaysinlineMuted() {
        String out = HtmlSanitizeSupport.sanitize(
                "<video src=\"https://cdn.example/a.mp4\" controls playsinline muted></video>");
        assertTrue(out.contains("video"));
        assertTrue(out.contains("https://cdn.example/a.mp4"));
        assertTrue(out.contains("controls"));
        assertTrue(out.toLowerCase().contains("playsinline"));
        assertTrue(out.contains("muted"));
    }

    @Test
    void stripsJavascriptVideoSrc() {
        String out = HtmlSanitizeSupport.sanitize("<video src=\"javascript:alert(1)\"></video>");
        assertFalse(out.toLowerCase().contains("javascript:"));
    }

    @Test
    void stripsVideoOnerrorKeepsHttpsSrc() {
        String out = HtmlSanitizeSupport.sanitize(
                "<video src=\"https://cdn.example/a.mp4\" onerror=\"alert(1)\"></video>");
        assertFalse(out.toLowerCase().contains("onerror"));
        assertTrue(out.contains("https://cdn.example/a.mp4"));
    }
}
