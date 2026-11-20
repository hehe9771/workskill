/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.shop.core;

import com.baomidou.mybatisplus.core.toolkit.IdWorker;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * 商品模块主键生成。直接返回 Long 雪花 ID。
 *
 * @author lyq
 */
public final class ShopSerialIdUtil {

    private ShopSerialIdUtil() {
    }

    public static <T> Long nextSerialId(IService<T> service) {
        return IdWorker.getId();
    }
}
