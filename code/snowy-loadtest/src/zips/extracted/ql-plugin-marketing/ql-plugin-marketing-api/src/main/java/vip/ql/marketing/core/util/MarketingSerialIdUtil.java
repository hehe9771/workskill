/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.marketing.core.util;

import com.baomidou.mybatisplus.core.toolkit.IdWorker;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * 营销模块主键生成。过渡期仍返回 String，实际发号统一走 IdWorker 雪花。
 *
 * @author lyq
 */
public final class MarketingSerialIdUtil {

    private MarketingSerialIdUtil() {
    }

    public static <T> String nextSerialId(IService<T> service) {
        return String.valueOf(IdWorker.getId());
    }
}
