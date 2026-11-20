/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.shop.modular.homeconfig.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import vip.ql.shop.modular.homebanner.entity.ShopHomeBanner;
import vip.ql.shop.modular.homebanner.service.ShopHomeBannerService;
import vip.ql.shop.modular.homeconfig.result.ShopHomeConfigClientResult;
import vip.ql.shop.modular.homeconfig.service.ShopHomeConfigClientService;
import vip.ql.shop.modular.homeconfig.support.HomeConfigClientAssembler;
import vip.ql.shop.modular.homeconfig.support.HomeConfigRules;
import vip.ql.shop.modular.homenav.entity.ShopHomeNav;
import vip.ql.shop.modular.homenav.service.ShopHomeNavService;

/**
 * C端首页配置
 */
@Service
public class ShopHomeConfigClientServiceImpl implements ShopHomeConfigClientService {

    @Resource
    private ShopHomeBannerService shopHomeBannerService;

    @Resource
    private ShopHomeNavService shopHomeNavService;

    @Override
    public ShopHomeConfigClientResult client() {
        QueryWrapper<ShopHomeBanner> bannerQuery = new QueryWrapper<ShopHomeBanner>().checkSqlInjection();
        bannerQuery.lambda()
                .eq(ShopHomeBanner::getStatus, HomeConfigRules.ENABLE)
                .orderByDesc(ShopHomeBanner::getWeight)
                .orderByAsc(ShopHomeBanner::getId);

        QueryWrapper<ShopHomeNav> navQuery = new QueryWrapper<ShopHomeNav>().checkSqlInjection();
        navQuery.lambda()
                .eq(ShopHomeNav::getStatus, HomeConfigRules.ENABLE)
                .orderByDesc(ShopHomeNav::getWeight)
                .orderByAsc(ShopHomeNav::getId);

        ShopHomeConfigClientResult result = new ShopHomeConfigClientResult();
        result.setBanners(HomeConfigClientAssembler.banners(shopHomeBannerService.list(bannerQuery)));
        result.setNavs(HomeConfigClientAssembler.navs(shopHomeNavService.list(navQuery)));
        return result;
    }
}
