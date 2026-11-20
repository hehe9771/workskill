/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.marketing.modular.seckill.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollStreamUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vip.ql.common.enums.CommonSortOrderEnum;
import vip.ql.common.exception.CommonException;
import vip.ql.common.page.CommonPageRequest;
import vip.ql.marketing.core.util.MarketingSerialIdUtil;
import vip.ql.marketing.modular.seckill.entity.MarketingSeckillActivity;
import vip.ql.marketing.modular.seckill.entity.MarketingSeckillProduct;
import vip.ql.marketing.modular.seckill.entity.MarketingSeckillSku;
import vip.ql.marketing.modular.seckill.mapper.MarketingSeckillProductMapper;
import vip.ql.marketing.modular.seckill.param.*;
import vip.ql.marketing.modular.seckill.service.MarketingSeckillActivityService;
import vip.ql.marketing.modular.seckill.service.MarketingSeckillProductService;
import vip.ql.marketing.modular.seckill.service.MarketingSeckillSkuService;
import vip.ql.shop.modular.product.entity.ShopProduct;
import vip.ql.shop.modular.product.service.ShopProductService;

import java.math.BigDecimal;
import java.util.*;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * 秒杀商品Service实现
 *
 * @author lyq
 **/
@Service
public class MarketingSeckillProductServiceImpl extends ServiceImpl<MarketingSeckillProductMapper, MarketingSeckillProduct>
        implements MarketingSeckillProductService {

    private static final String LISTING_ON = "ON";
    private static final String YES = "YES";
    private static final String NO = "NO";

    @Resource
    private MarketingSeckillSkuService marketingSeckillSkuService;

    @Resource
    private MarketingSeckillActivityService marketingSeckillActivityService;

    @Resource
    private ShopProductService shopProductService;

    @Override
    public Page<MarketingSeckillProduct> page(MarketingSeckillProductPageParam param) {
        QueryWrapper<MarketingSeckillProduct> queryWrapper = new QueryWrapper<MarketingSeckillProduct>().checkSqlInjection();
        if (ObjectUtil.isNotEmpty(param.getActivityId())) {
            queryWrapper.lambda().eq(MarketingSeckillProduct::getActivityId, param.getActivityId());
        }
        if (ObjectUtil.isNotEmpty(param.getListingStatus())) {
            queryWrapper.lambda().eq(MarketingSeckillProduct::getListingStatus, param.getListingStatus());
        }
        if (ObjectUtil.isNotEmpty(param.getSearchKey())) {
            String searchKey = param.getSearchKey();
            queryWrapper.lambda().and(w -> {
                w.like(MarketingSeckillProduct::getSeckillTitle, searchKey);
                if (searchKey.matches("^[0-9]+$")) {
                    w.or().eq(MarketingSeckillProduct::getId, searchKey);
                }
            });
        }
        if (ObjectUtil.isAllNotEmpty(param.getSortField(), param.getSortOrder())) {
            CommonSortOrderEnum.validate(param.getSortOrder());
            queryWrapper.orderBy(true, param.getSortOrder().equals(CommonSortOrderEnum.ASC.getValue()),
                    StrUtil.toUnderlineCase(param.getSortField()));
        } else {
            queryWrapper.lambda().orderByAsc(MarketingSeckillProduct::getSortCode)
                    .orderByDesc(MarketingSeckillProduct::getCreateTime);
        }
        Page<MarketingSeckillProduct> page = this.page(CommonPageRequest.defaultPage(), queryWrapper);
        page.getRecords().forEach(this::fillDisplayFields);
        return page;
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void add(MarketingSeckillProductAddParam param) {
        MarketingSeckillProduct entity = buildEntity(param);
        entity.setSalesCount(0);
        this.save(entity);
        marketingSeckillSkuService.saveSkuList(entity.getActivityId(), entity.getId(), param.getSkuList());
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void edit(MarketingSeckillProductEditParam param) {
        MarketingSeckillProduct entity = this.queryEntity(param.getId());
        MarketingSeckillProduct updated = buildEntity(param);
        updated.setId(entity.getId());
        updated.setSalesCount(entity.getSalesCount());
        this.updateById(updated);
        marketingSeckillSkuService.remove(new LambdaQueryWrapper<MarketingSeckillSku>()
                .eq(MarketingSeckillSku::getSeckillProductId, entity.getId()));
        marketingSeckillSkuService.saveSkuList(updated.getActivityId(), entity.getId(), param.getSkuList());
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void delete(List<MarketingSeckillIdParam> paramList) {
        List<Long> ids = CollStreamUtil.toList(paramList, MarketingSeckillIdParam::getId);
        this.removeByIds(ids);
        marketingSeckillSkuService.remove(new LambdaQueryWrapper<MarketingSeckillSku>()
                .in(MarketingSeckillSku::getSeckillProductId, ids));
    }

    @Override
    public MarketingSeckillProduct detail(MarketingSeckillIdParam param) {
        MarketingSeckillProduct entity = this.queryEntity(param.getId());
        fillDetail(entity);
        return entity;
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void changeListingStatus(MarketingSeckillChangeListingParam param) {
        MarketingSeckillProduct entity = this.queryEntity(param.getId());
        entity.setListingStatus(param.getListingStatus());
        this.updateById(entity);
    }

    @Override
    public MarketingSeckillProduct queryEntity(Long id) {
        MarketingSeckillProduct entity = this.getById(id);
        if (ObjectUtil.isEmpty(entity)) {
            throw new CommonException("秒杀商品不存在，id值为：{}", id);
        }
        return entity;
    }

    private MarketingSeckillProduct buildEntity(MarketingSeckillProductAddParam param) {
        validateParam(param);
        MarketingSeckillProduct entity = BeanUtil.toBean(param, MarketingSeckillProduct.class);
        entity.setTimeSlotIds(joinIds(param.getTimeSlotIdList()));
        if (ObjectUtil.isEmpty(entity.getListingStatus())) {
            entity.setListingStatus(LISTING_ON);
        }
        if (ObjectUtil.isEmpty(entity.getIsHot())) {
            entity.setIsHot(NO);
        }
        if (entity.getTotalLimit() == null) {
            entity.setTotalLimit(0);
        }
        if (entity.getSingleBuyLimit() == null) {
            entity.setSingleBuyLimit(0);
        }
        if (entity.getSortCode() == null) {
            entity.setSortCode(0);
        }
        if (param.getShopProductId() != null && StrUtil.isBlank(entity.getSeckillTitle())) {
            ShopProduct shopProduct = shopProductService.getById(param.getShopProductId());
            if (shopProduct != null && StrUtil.isNotBlank(shopProduct.getProductName())) {
                entity.setSeckillTitle(shopProduct.getProductName());
            }
        }
        computeDisplayPrice(entity, param.getSkuList());
        computeStock(entity, param.getSkuList());
        return entity;
    }

    private void validateParam(MarketingSeckillProductAddParam param) {
        if (ObjectUtil.isEmpty(marketingSeckillActivityService.getById(param.getActivityId()))) {
            throw new CommonException("秒杀活动不存在，id值为：{}", param.getActivityId());
        }
        if (ObjectUtil.isNotEmpty(param.getSkuList())) {
            List<MarketingSeckillSkuParam> enabledSkus = param.getSkuList().stream()
                    .filter(s -> YES.equals(s.getEnabled())).collect(Collectors.toList());
            if (ObjectUtil.isNotEmpty(enabledSkus)) {
                for (MarketingSeckillSkuParam sku : enabledSkus) {
                    if (sku.getSeckillPrice() == null || sku.getSeckillPrice().compareTo(BigDecimal.ZERO) <= 0) {
                        throw new CommonException("秒杀价必须大于0");
                    }
                }
            }
        }
    }

    private void computeDisplayPrice(MarketingSeckillProduct entity, List<MarketingSeckillSkuParam> skuList) {
        if (ObjectUtil.isEmpty(skuList)) {
            return;
        }
        List<MarketingSeckillSkuParam> enabled = skuList.stream()
                .filter(s -> YES.equals(s.getEnabled())).collect(Collectors.toList());
        if (ObjectUtil.isEmpty(enabled)) {
            return;
        }
        entity.setSeckillPrice(enabled.stream().map(MarketingSeckillSkuParam::getSeckillPrice)
                .filter(Objects::nonNull).min(BigDecimal::compareTo).orElse(entity.getSeckillPrice()));
        entity.setOriginalPrice(enabled.stream().map(MarketingSeckillSkuParam::getOriginalPrice)
                .filter(Objects::nonNull).min(BigDecimal::compareTo).orElse(entity.getOriginalPrice()));
        if (StrUtil.isBlank(entity.getMainImage())) {
            entity.setMainImage(enabled.stream().map(MarketingSeckillSkuParam::getSkuImage)
                    .filter(Objects::nonNull).findFirst().orElse(null));
        }
    }

    private void computeStock(MarketingSeckillProduct entity, List<MarketingSeckillSkuParam> skuList) {
        if (ObjectUtil.isEmpty(skuList)) {
            return;
        }
        int total = skuList.stream()
                .filter(s -> YES.equals(s.getEnabled()) && s.getStock() != null)
                .mapToInt(MarketingSeckillSkuParam::getStock)
                .sum();
        entity.setStock(total);
    }

    private void fillDetail(MarketingSeckillProduct entity) {
        entity.setTimeSlotIdList(splitIds(entity.getTimeSlotIds()));
        List<MarketingSeckillSku> skuList = marketingSeckillSkuService.lambdaQuery()
                .eq(MarketingSeckillSku::getSeckillProductId, entity.getId())
                .orderByAsc(MarketingSeckillSku::getSortCode)
                .list();
        entity.setSkuList(skuList);
        fillDisplayFields(entity);
    }

    private void fillDisplayFields(MarketingSeckillProduct record) {
        record.setTimeSlotIdList(splitIds(record.getTimeSlotIds()));
        if (record.getActivityId() != null) {
            MarketingSeckillActivity activity = marketingSeckillActivityService.getById(record.getActivityId());
            if (activity != null) {
                record.setActivityName(activity.getActivityName());
            }
        }
        if (record.getShopProductId() != null) {
            ShopProduct shopProduct = shopProductService.getById(record.getShopProductId());
            if (shopProduct != null) {
                record.setShopProductName(shopProduct.getProductName());
            }
        }
    }

    private String joinIds(List<Long> ids) {
        if (ObjectUtil.isEmpty(ids)) {
            return null;
        }
        return ids.stream().filter(Objects::nonNull).map(String::valueOf).distinct().collect(Collectors.joining(","));
    }

    private List<Long> splitIds(String ids) {
        if (StrUtil.isBlank(ids)) {
            return Collections.emptyList();
        }
        return Arrays.stream(ids.split(",")).map(String::trim).filter(StrUtil::isNotBlank).map(Long::valueOf).collect(Collectors.toList());
    }
}
