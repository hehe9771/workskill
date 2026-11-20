/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.shop.modular.product.service;

import com.baomidou.mybatisplus.extension.service.IService;
import vip.ql.shop.modular.product.entity.ShopProductAuditLog;

import java.util.List;

/**
 * 商品操作/审核日志 Service
 * @author lyq
 */
public interface ShopProductAuditLogService extends IService<ShopProductAuditLog> {

    void appendLog(Long productId, String actionType, String actionDesc,
                   String beforeStatus, String afterStatus, String remark);

    List<ShopProductAuditLog> listByProductId(Long productId);
}
