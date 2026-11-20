/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.shop.modular.horn.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import vip.ql.shop.modular.horn.entity.ShopHorn;
import vip.ql.shop.modular.horn.param.ShopHornAccountSaveParam;
import vip.ql.shop.modular.horn.param.ShopHornAddParam;
import vip.ql.shop.modular.horn.param.ShopHornEditParam;
import vip.ql.shop.modular.horn.param.ShopHornIdParam;
import vip.ql.shop.modular.horn.param.ShopHornPageParam;
import vip.ql.shop.modular.horn.result.ShopHornAccountResult;
import vip.ql.shop.modular.horn.result.ShopHornDeviceStatusResult;

import java.util.List;

/**
 * 云喇叭：设备绑定、厂商账号，以及按业务对象推送播报。
 */
public interface ShopHornService extends IService<ShopHorn> {

    Page<ShopHorn> page(ShopHornPageParam pageParam);

    void add(ShopHornAddParam addParam);

    void edit(ShopHornEditParam editParam);

    void delete(List<ShopHornIdParam> idParamList);

    ShopHorn detail(ShopHornIdParam idParam);

    ShopHornAccountResult account();

    void saveAccount(ShopHornAccountSaveParam saveParam);

    void test(ShopHornIdParam idParam);

    ShopHornDeviceStatusResult deviceStatus(ShopHornIdParam idParam);

    /**
     * 当前事务提交后播报。没有事务则立即播。失败只记日志。
     *
     * @param modelName 绑定类型，见 {@code ShopHornModelEnum}
     * @param modelId   业务主键
     * @param orderNo   业务单号，写入厂商 orderid，并参与请求去重
     */
    void broadcastAfterCommit(String modelName, String modelId, String orderNo);

    /** 某个业务对象已绑定的喇叭，含停用。 */
    List<ShopHorn> listBindings(String modelName, String modelId);

    /** 没有绑定时补一条默认记录。已有则原样返回，不覆盖设备号和文案。 */
    ShopHorn ensureBinding(String modelName, String modelId, String subject);

    /** 只改设备号、文案和启停，不改绑定对象。设备号允许留空。 */
    void updateBinding(Long id, String devId, String message, String status);
}
