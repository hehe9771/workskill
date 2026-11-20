/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.shop.modular.homebanner.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollStreamUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vip.ql.common.exception.CommonException;
import vip.ql.common.page.CommonPageRequest;
import vip.ql.shop.modular.homebanner.entity.ShopHomeBanner;
import vip.ql.shop.modular.homebanner.mapper.ShopHomeBannerMapper;
import vip.ql.shop.modular.homebanner.param.ShopHomeBannerAddParam;
import vip.ql.shop.modular.homebanner.param.ShopHomeBannerEditParam;
import vip.ql.shop.modular.homebanner.param.ShopHomeBannerIdParam;
import vip.ql.shop.modular.homebanner.param.ShopHomeBannerPageParam;
import vip.ql.shop.modular.homebanner.service.ShopHomeBannerService;
import vip.ql.shop.modular.homeconfig.support.HomeConfigRules;

import java.util.List;

/**
 * 商城首页轮播
 */
@Service
public class ShopHomeBannerServiceImpl extends ServiceImpl<ShopHomeBannerMapper, ShopHomeBanner> implements ShopHomeBannerService {

    @Override
    public Page<ShopHomeBanner> page(ShopHomeBannerPageParam pageParam) {
        QueryWrapper<ShopHomeBanner> queryWrapper = new QueryWrapper<ShopHomeBanner>().checkSqlInjection();
        if (ObjectUtil.isNotEmpty(pageParam.getTitle())) {
            queryWrapper.lambda().like(ShopHomeBanner::getTitle, pageParam.getTitle());
        }
        if (ObjectUtil.isNotEmpty(pageParam.getStatus())) {
            queryWrapper.lambda().eq(ShopHomeBanner::getStatus, pageParam.getStatus());
        }
        queryWrapper.lambda().orderByDesc(ShopHomeBanner::getWeight).orderByAsc(ShopHomeBanner::getId);
        return this.page(CommonPageRequest.defaultPage(), queryWrapper);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void add(ShopHomeBannerAddParam param) {
        HomeConfigRules.validateLink(param.getLinkType(), param.getPagePath(), param.getMiniAppId(), param.getMiniPath(), param.getH5Url());
        ShopHomeBanner row = BeanUtil.toBean(param, ShopHomeBanner.class);
        applyRowFields(row, param);
        this.save(row);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void edit(ShopHomeBannerEditParam param) {
        HomeConfigRules.validateLink(param.getLinkType(), param.getPagePath(), param.getMiniAppId(), param.getMiniPath(), param.getH5Url());
        ShopHomeBanner row = this.queryEntity(param.getId());
        BeanUtil.copyProperties(param, row);
        applyRowFields(row, param);
        this.updateById(row);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void delete(List<ShopHomeBannerIdParam> idParamList) {
        this.removeByIds(CollStreamUtil.toList(idParamList, ShopHomeBannerIdParam::getId));
    }

    @Override
    public ShopHomeBanner detail(ShopHomeBannerIdParam idParam) {
        return this.queryEntity(idParam.getId());
    }

    private static void applyRowFields(ShopHomeBanner row, ShopHomeBannerAddParam param) {
        row.setImageUrl(StrUtil.trim(param.getImageUrl()));
        row.setTitle(StrUtil.trim(param.getTitle()));
        row.setWeight(HomeConfigRules.weight(param.getWeight()));
        row.setStatus(HomeConfigRules.status(param.getStatus()));
        row.setLinkType(StrUtil.trim(param.getLinkType()));
        row.setPagePath(StrUtil.trim(param.getPagePath()));
        row.setMiniAppId(StrUtil.trim(param.getMiniAppId()));
        row.setMiniPath(StrUtil.trim(param.getMiniPath()));
        row.setH5Url(StrUtil.trim(param.getH5Url()));
    }

    private ShopHomeBanner queryEntity(Long id) {
        ShopHomeBanner row = this.getById(id);
        if (ObjectUtil.isEmpty(row)) {
            throw new CommonException("轮播不存在，id值为：{}", id);
        }
        return row;
    }
}
