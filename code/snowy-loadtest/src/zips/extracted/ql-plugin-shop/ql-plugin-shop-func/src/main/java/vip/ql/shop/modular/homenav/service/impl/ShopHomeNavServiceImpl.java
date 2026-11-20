/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.shop.modular.homenav.service.impl;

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
import vip.ql.shop.modular.homeconfig.support.HomeConfigRules;
import vip.ql.shop.modular.homenav.entity.ShopHomeNav;
import vip.ql.shop.modular.homenav.mapper.ShopHomeNavMapper;
import vip.ql.shop.modular.homenav.param.ShopHomeNavAddParam;
import vip.ql.shop.modular.homenav.param.ShopHomeNavEditParam;
import vip.ql.shop.modular.homenav.param.ShopHomeNavIdParam;
import vip.ql.shop.modular.homenav.param.ShopHomeNavPageParam;
import vip.ql.shop.modular.homenav.service.ShopHomeNavService;

import java.util.List;

/**
 * 商城首页导航
 */
@Service
public class ShopHomeNavServiceImpl extends ServiceImpl<ShopHomeNavMapper, ShopHomeNav> implements ShopHomeNavService {

    @Override
    public Page<ShopHomeNav> page(ShopHomeNavPageParam pageParam) {
        QueryWrapper<ShopHomeNav> queryWrapper = new QueryWrapper<ShopHomeNav>().checkSqlInjection();
        if (ObjectUtil.isNotEmpty(pageParam.getTitle())) {
            queryWrapper.lambda().like(ShopHomeNav::getTitle, pageParam.getTitle());
        }
        if (ObjectUtil.isNotEmpty(pageParam.getStatus())) {
            queryWrapper.lambda().eq(ShopHomeNav::getStatus, pageParam.getStatus());
        }
        queryWrapper.lambda().orderByDesc(ShopHomeNav::getWeight).orderByAsc(ShopHomeNav::getId);
        return this.page(CommonPageRequest.defaultPage(), queryWrapper);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void add(ShopHomeNavAddParam param) {
        validateLinkFromParam(param);
        ShopHomeNav row = BeanUtil.toBean(param, ShopHomeNav.class);
        applyRowFields(row, param);
        this.save(row);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void edit(ShopHomeNavEditParam param) {
        validateLinkFromParam(param);
        ShopHomeNav row = this.queryEntity(param.getId());
        BeanUtil.copyProperties(param, row);
        applyRowFields(row, param);
        this.updateById(row);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void delete(List<ShopHomeNavIdParam> idParamList) {
        this.removeByIds(CollStreamUtil.toList(idParamList, ShopHomeNavIdParam::getId));
    }

    @Override
    public ShopHomeNav detail(ShopHomeNavIdParam idParam) {
        return this.queryEntity(idParam.getId());
    }

    private static void validateLinkFromParam(ShopHomeNavAddParam param) {
        HomeConfigRules.validateLink(
                StrUtil.trim(param.getLinkType()),
                StrUtil.trim(param.getPagePath()),
                StrUtil.trim(param.getMiniAppId()),
                StrUtil.trim(param.getMiniPath()),
                StrUtil.trim(param.getH5Url()));
    }

    private static void applyRowFields(ShopHomeNav row, ShopHomeNavAddParam param) {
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

    private ShopHomeNav queryEntity(Long id) {
        ShopHomeNav row = this.getById(id);
        if (ObjectUtil.isEmpty(row)) {
            throw new CommonException("导航不存在，id值为：{}", id);
        }
        return row;
    }
}
