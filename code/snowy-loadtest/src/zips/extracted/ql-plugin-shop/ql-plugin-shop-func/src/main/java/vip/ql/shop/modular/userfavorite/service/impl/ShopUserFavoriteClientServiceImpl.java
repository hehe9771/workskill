/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.shop.modular.userfavorite.service.impl;

import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vip.ql.common.exception.CommonException;
import vip.ql.common.page.CommonPageRequest;
import vip.ql.shop.modular.product.entity.ShopProduct;
import vip.ql.shop.modular.product.mapper.ShopProductMapper;
import vip.ql.shop.modular.userfavorite.entity.ShopUserFavorite;
import vip.ql.shop.modular.userfavorite.mapper.ShopUserFavoriteMapper;
import vip.ql.shop.modular.userfavorite.param.ShopUserFavoriteClientAddParam;
import vip.ql.shop.modular.userfavorite.param.ShopUserFavoriteClientPageParam;
import vip.ql.shop.modular.userfavorite.result.ShopUserFavoriteClientResult;
import vip.ql.shop.modular.userfavorite.service.ShopUserFavoriteClientService;

import java.util.List;
import java.util.Objects;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 商城用户收藏C 端服务实现
 *
 * @author lyq
 */
@Service
public class ShopUserFavoriteClientServiceImpl implements ShopUserFavoriteClientService {

    private static final String PRODUCT_STATUS_ON = "ON";

    @Resource
    private ShopUserFavoriteMapper shopUserFavoriteMapper;

    @Resource
    private ShopProductMapper shopProductMapper;

    @Override
    public Page<ShopUserFavoriteClientResult> page(Long userId, ShopUserFavoriteClientPageParam param) {
        LambdaQueryWrapper<ShopUserFavorite> wrapper = new LambdaQueryWrapper<ShopUserFavorite>()
                .eq(ShopUserFavorite::getUserId, userId)
                .eq(param.getProductId() != null, ShopUserFavorite::getProductId, param.getProductId())
                .orderByDesc(ShopUserFavorite::getCreateTime);
        Page<ShopUserFavorite> source = shopUserFavoriteMapper.selectPage(CommonPageRequest.defaultPage(), wrapper);
        Page<ShopUserFavoriteClientResult> result = new Page<>(source.getCurrent(), source.getSize(), source.getTotal());
        result.setRecords(source.getRecords().stream().map(this::toResult).toList());
        return result;
    }

    /**
     * 收藏：未上架拒绝；同一用户同一商品已藏过直接回原 id，不重复加计数。
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public Long add(Long userId, ShopUserFavoriteClientAddParam param) {
        ShopProduct product = shopProductMapper.selectById(param.getProductId());
        if (ObjectUtil.isEmpty(product) || !PRODUCT_STATUS_ON.equals(product.getStatus())) {
            throw new CommonException("商品未上架或不存在");
        }
        ShopUserFavorite existing = shopUserFavoriteMapper.selectOne(new LambdaQueryWrapper<ShopUserFavorite>()
                .eq(ShopUserFavorite::getUserId, userId)
                .eq(ShopUserFavorite::getProductId, param.getProductId())
                .last("LIMIT 1"));
        if (ObjectUtil.isNotEmpty(existing)) {
            return existing.getId();
        }
        ShopUserFavorite favorite = new ShopUserFavorite();
        favorite.setUserId(userId);
        favorite.setProductId(param.getProductId());
        shopUserFavoriteMapper.insert(favorite);
        shopProductMapper.incrementFavoriteCount(param.getProductId());
        return favorite.getId();
    }

    /** 只删自己的收藏，并按商品扣减 favoriteCount。 */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public void delete(Long userId, List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return;
        }
        List<ShopUserFavorite> ownedFavorites = shopUserFavoriteMapper.selectList(
                new LambdaQueryWrapper<ShopUserFavorite>()
                        .eq(ShopUserFavorite::getUserId, userId)
                        .in(ShopUserFavorite::getId, ids));
        if (ownedFavorites.isEmpty()) {
            return;
        }
        for (ShopUserFavorite favorite : ownedFavorites) {
            shopUserFavoriteMapper.deleteById(favorite.getId());
        }
        Map<Long, Long> removedByProduct = ownedFavorites.stream()
                .map(ShopUserFavorite::getProductId)
                .filter(Objects::nonNull)
                .collect(Collectors.groupingBy(Function.identity(), Collectors.counting()));
        removedByProduct.forEach((productId, quantity) ->
                shopProductMapper.decrementFavoriteCount(productId, quantity.intValue()));
    }

    private ShopUserFavoriteClientResult toResult(ShopUserFavorite favorite) {
        ShopUserFavoriteClientResult result = new ShopUserFavoriteClientResult();
        result.setId(favorite.getId());
        result.setProductId(favorite.getProductId());
        result.setCreateTime(favorite.getCreateTime());
        return result;
    }
}
