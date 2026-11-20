/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.core;

import com.baomidou.mybatisplus.core.toolkit.IdWorker;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * 财务模块主键生成。返回 Long 雪花主键，统一走 IdWorker。
 *
 * @author lyq
 */
public final class FinanceSerialIdUtil {

    private FinanceSerialIdUtil() {
    }

    public static <T> Long nextSerialId(IService<T> service) {
        return IdWorker.getId();
    }
}
