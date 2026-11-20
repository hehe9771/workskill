/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.shop.modular.diy.service;

import cn.hutool.json.JSONObject;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import vip.ql.shop.modular.diy.entity.ShopDiyPage;
import vip.ql.shop.modular.diy.param.ShopDiyFixedSaveParam;
import vip.ql.shop.modular.diy.param.ShopDiyPageIdParam;
import vip.ql.shop.modular.diy.param.ShopDiyPagePageParam;
import vip.ql.shop.modular.diy.param.ShopDiyPageSaveParam;
import vip.ql.shop.modular.diy.result.ShopDiyClientDetailResult;
import vip.ql.shop.modular.diy.result.ShopDiyFixedClientResult;

import java.util.List;

/**
 * 商城装修页面Service
 * @author lyq
 */
public interface ShopDiyPageService extends IService<ShopDiyPage> {

    Page<ShopDiyPage> page(ShopDiyPagePageParam param);

    ShopDiyPage detail(ShopDiyPageIdParam param);

    Long savePage(ShopDiyPageSaveParam param);

    void delete(List<ShopDiyPageIdParam> paramList);

    void setHome(ShopDiyPageIdParam param);

    ShopDiyClientDetailResult clientDetail(Long id);

    JSONObject clientVersion(Long id);

    ShopDiyPage fixedDetail(String templateCode);

    Long fixedSave(ShopDiyFixedSaveParam param);

    ShopDiyFixedClientResult clientFixed(String templateCode);
}
