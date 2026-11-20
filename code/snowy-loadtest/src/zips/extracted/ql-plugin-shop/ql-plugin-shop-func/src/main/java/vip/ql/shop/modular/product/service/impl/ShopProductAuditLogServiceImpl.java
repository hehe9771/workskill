/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.shop.modular.product.service.impl;

import cn.dev33.satoken.stp.StpUtil;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;
import vip.ql.auth.core.pojo.SaBaseLoginUser;
import vip.ql.auth.core.util.StpLoginUserUtil;
import vip.ql.shop.modular.product.entity.ShopProductAuditLog;
import vip.ql.shop.modular.product.mapper.ShopProductAuditLogMapper;
import vip.ql.shop.modular.product.service.ShopProductAuditLogService;

import java.util.List;

/**
 * 商城商品审核日志服务实现
 *
 * @author lyq
 */
@Service
public class ShopProductAuditLogServiceImpl extends ServiceImpl<ShopProductAuditLogMapper, ShopProductAuditLog>
        implements ShopProductAuditLogService {

    /** 追加审核日志；取不到登录人只记空，不把主流程打挂。 */
    @Override
    public void appendLog(Long productId, String actionType, String actionDesc,
                          String beforeStatus, String afterStatus, String remark) {
        ShopProductAuditLog log = new ShopProductAuditLog();
        log.setProductId(productId);
        log.setActionType(actionType);
        log.setActionDesc(actionDesc);
        log.setBeforeStatus(beforeStatus);
        log.setAfterStatus(afterStatus);
        log.setRemark(remark);
        try {
            log.setOperatorId(StpUtil.getLoginIdAsString());
            SaBaseLoginUser loginUser = StpLoginUserUtil.getLoginUser();
            if (loginUser != null) {
                log.setOperatorName(loginUser.getName());
            }
        } catch (Exception ignored) {
        }
        this.save(log);
    }

    @Override
    public List<ShopProductAuditLog> listByProductId(Long productId) {
        return this.lambdaQuery()
                .eq(ShopProductAuditLog::getProductId, productId)
                .orderByDesc(ShopProductAuditLog::getCreateTime)
                .list();
    }
}
