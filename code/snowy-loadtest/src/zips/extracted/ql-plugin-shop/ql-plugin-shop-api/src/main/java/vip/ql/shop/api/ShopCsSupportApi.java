/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.shop.api;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import vip.ql.shop.api.result.ShopCsProductSnapshotResult;

/**
 * 客服对商品域依赖（商品卡片快照 / 坐席选品 / 小程序客服类型），由 biz 侧实现，cs-app 经 Feign 调用。
 *
 * @author lyq
 */
public interface ShopCsSupportApi {

    ShopCsProductSnapshotResult productSnapshot(Long id);

    Page<ShopCsProductSnapshotResult> productPageForAgent(String keyword, long current, long size);

    Integer routineContactType();

    /** 商城设置的客服电话，未配置返回空串 */
    String storeServicePhone();
}
