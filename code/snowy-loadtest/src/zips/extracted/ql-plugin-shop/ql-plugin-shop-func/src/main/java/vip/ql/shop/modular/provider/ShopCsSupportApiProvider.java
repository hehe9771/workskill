/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.shop.modular.provider;

import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import vip.ql.shop.api.ShopCsSupportApi;
import vip.ql.shop.api.result.ShopCsProductSnapshotResult;
import vip.ql.shop.modular.product.entity.ShopProduct;
import vip.ql.shop.modular.product.result.ShopProductClientResult;
import vip.ql.shop.modular.product.service.ShopProductService;
import vip.ql.shopconfig.core.enums.ShopConfigSettingKeyEnum;
import vip.ql.shopconfig.modular.setting.service.ShopConfigSettingService;

/**
 * 客服商品支撑（部署于 ql-biz-app，供 ql-cs-app Feign）。
 *
 * @author lyq
 */
@Service
@RestController
public class ShopCsSupportApiProvider implements ShopCsSupportApi {

    private static final String STATUS_ON = "ON";

    @Resource
    private ShopProductService shopProductService;
    @Resource
    private ShopConfigSettingService shopConfigSettingService;

    @Override
    @PostMapping("/feign/shop/csSupport/productSnapshot")
    public ShopCsProductSnapshotResult productSnapshot(@RequestParam(value = "id", required = false) Long id) {
        if (id == null) {
            return null;
        }
        ShopProduct product = shopProductService.getById(id);
        if (product == null) {
            return null;
        }
        return toSnapshot(product);
    }

    @Override
    @PostMapping("/feign/shop/csSupport/productPageForAgent")
    public Page<ShopCsProductSnapshotResult> productPageForAgent(
            @RequestParam(value = "keyword", required = false) String keyword,
            @RequestParam(value = "current", required = false) long current,
            @RequestParam(value = "size", required = false) long size) {
        long pageCurrent = current < 1 ? 1 : current;
        long pageSize = size < 1 ? 20 : size;
        QueryWrapper<ShopProduct> queryWrapper = new QueryWrapper<ShopProduct>().checkSqlInjection();
        queryWrapper.eq("status", STATUS_ON);
        if (StrUtil.isNotBlank(keyword)) {
            queryWrapper.like("product_name", keyword);
        }
        queryWrapper.orderByDesc("create_time");
        Page<ShopProduct> source = shopProductService.page(new Page<>(pageCurrent, pageSize), queryWrapper);
        Page<ShopCsProductSnapshotResult> result = new Page<>(source.getCurrent(), source.getSize(), source.getTotal());
        result.setRecords(source.getRecords().stream().map(this::toSnapshot).toList());
        return result;
    }

    @Override
    @PostMapping("/feign/shop/csSupport/routineContactType")
    public Integer routineContactType() {
        JSONObject json = shopConfigSettingService.getJson(ShopConfigSettingKeyEnum.ROUTINE.getValue());
        return json.getInt("routineContactType", 1);
    }

    @Override
    @PostMapping("/feign/shop/csSupport/storeServicePhone")
    public String storeServicePhone() {
        JSONObject json = shopConfigSettingService.getJson(ShopConfigSettingKeyEnum.STORE.getValue());
        return StrUtil.nullToEmpty(json.getStr("servicePhone"));
    }

    private ShopCsProductSnapshotResult toSnapshot(ShopProduct product) {
        ShopCsProductSnapshotResult result = new ShopCsProductSnapshotResult();
        result.setId(product.getId());
        result.setProductName(product.getProductName());
        result.setMainImage(product.getMainImage());
        result.setPrice(ShopProductClientResult.from(product).getFirstPrice());
        result.setStock(product.getStock());
        result.setSales(product.getSales());
        result.setStatus(product.getStatus());
        return result;
    }
}
