/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.marketing.modular.seckill.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vip.ql.common.exception.CommonException;
import vip.ql.common.page.CommonPageRequest;
import vip.ql.marketing.modular.seckill.entity.MarketingSeckillActivity;
import vip.ql.marketing.modular.seckill.entity.MarketingSeckillProduct;
import vip.ql.marketing.modular.seckill.entity.MarketingSeckillSku;
import vip.ql.marketing.modular.seckill.entity.MarketingSeckillTimeSlot;
import vip.ql.marketing.modular.seckill.param.MarketingSeckillClientCreateOrderParam;
import vip.ql.marketing.modular.seckill.param.MarketingSeckillClientProductPageParam;
import vip.ql.marketing.modular.seckill.param.MarketingSeckillHomeZoneParam;
import vip.ql.marketing.modular.seckill.param.MarketingSeckillIdParam;
import vip.ql.marketing.modular.seckill.enums.MarketingSeckillHomeZoneStatusEnum;
import vip.ql.marketing.modular.seckill.result.MarketingSeckillHomeZoneResult;
import vip.ql.marketing.modular.seckill.result.MarketingSeckillProductClientResult;
import vip.ql.marketing.modular.seckill.result.MarketingSeckillTimeSlotClientResult;
import vip.ql.marketing.modular.seckill.service.MarketingSeckillActivityService;
import vip.ql.marketing.modular.seckill.service.MarketingSeckillClientService;
import vip.ql.marketing.modular.seckill.service.MarketingSeckillOrderService;
import vip.ql.marketing.modular.seckill.service.MarketingSeckillProductService;
import vip.ql.marketing.modular.seckill.service.MarketingSeckillSkuService;
import vip.ql.marketing.modular.seckill.service.MarketingSeckillTimeSlotService;
import vip.ql.order.modular.client.command.ShopOrderCreateCommand;
import vip.ql.order.modular.client.command.ShopOrderItemCommand;
import vip.ql.order.modular.client.command.ShopOrderPreviewCommand;
import vip.ql.order.modular.client.result.ShopOrderClientCreateResult;
import vip.ql.order.modular.client.result.ShopOrderClientPreviewResult;
import vip.ql.order.api.OrderApi;

import java.util.Collections;
import java.time.Clock;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * C端秒杀Service实现
 *
 * @author lyq
 **/
@Service
public class MarketingSeckillClientServiceImpl implements MarketingSeckillClientService {

    private static final String LISTING_ON = "ON";
    private static final String YES = "YES";
    private static final String ORDER_SOURCE_SECKILL = "50";
    private static final ZoneId HOME_ZONE = ZoneId.of("Asia/Shanghai");
    private static final DateTimeFormatter HOME_TIME_FORMAT = DateTimeFormatter.ISO_OFFSET_DATE_TIME;

    private Clock clock = Clock.system(HOME_ZONE);

    @Resource
    private MarketingSeckillTimeSlotService marketingSeckillTimeSlotService;

    @Resource
    private MarketingSeckillActivityService marketingSeckillActivityService;

    @Resource
    private MarketingSeckillProductService marketingSeckillProductService;

    @Resource
    private MarketingSeckillSkuService marketingSeckillSkuService;

    @Resource
    private MarketingSeckillOrderService marketingSeckillOrderService;

    @Resource
    private OrderApi orderApi;

    @Override
    public List<MarketingSeckillTimeSlotClientResult> timeSlotList() {
        List<MarketingSeckillTimeSlot> slots = marketingSeckillTimeSlotService.listEnabled();
        String nowTime = ZonedDateTime.now(clock).withZoneSameInstant(HOME_ZONE)
                .toLocalTime().format(DateTimeFormatter.ofPattern("HH:mm:ss"));
        slots.forEach(slot -> slot.setSlotStatus(resolveSlotStatus(nowTime, slot.getStartTime(), slot.getEndTime())));
        return slots.stream().map(MarketingSeckillTimeSlotClientResult::from).toList();
    }

    /**
     * 首页秒杀专区：fixed 按指定活动；auto 优先进行中，没有再取最近即将开始。
     */
    @Override
    public MarketingSeckillHomeZoneResult homeZone(MarketingSeckillHomeZoneParam param) {
        ZonedDateTime now = ZonedDateTime.now(clock).withZoneSameInstant(HOME_ZONE);
        String serverTime = HOME_TIME_FORMAT.format(now);
        if (!"fixed".equals(param.getMode())) {
            return resolveAutoHomeZone(param, now, serverTime);
        }
        MarketingSeckillActivity activity = selectActivity(param, now);
        if (activity == null) {
            return MarketingSeckillHomeZoneResult.empty(serverTime);
        }
        HomeWindow window = resolveHomeWindow(activity, param, now);
        if (window == null) {
            return MarketingSeckillHomeZoneResult.empty(serverTime);
        }
        List<MarketingSeckillProductClientResult> products = queryHomeProducts(activity, window, param);
        if (CollUtil.isEmpty(products)) {
            return MarketingSeckillHomeZoneResult.empty(serverTime);
        }
        return buildHomeZoneResult(activity, window, products, serverTime);
    }

    private MarketingSeckillHomeZoneResult resolveAutoHomeZone(MarketingSeckillHomeZoneParam param,
                                                               ZonedDateTime now, String serverTime) {
        List<HomeZoneCandidate> candidates = listAutoCandidates(now).stream()
                .map(activity -> {
                    HomeWindow window = resolveHomeWindow(activity, param, now);
                    if (window == null) {
                        return null;
                    }
                    List<MarketingSeckillProductClientResult> products = queryHomeProducts(activity, window, param);
                    return CollUtil.isEmpty(products) ? null : new HomeZoneCandidate(activity, window, products);
                })
                .filter(Objects::nonNull)
                .toList();
        HomeZoneCandidate selected = candidates.stream()
                .filter(candidate -> candidate.window().status() == MarketingSeckillHomeZoneStatusEnum.RUNNING)
                .min(Comparator.comparing((HomeZoneCandidate candidate) -> candidate.activity().getSortCode(),
                                Comparator.nullsLast(Integer::compareTo))
                        .thenComparing(candidate -> candidate.activity().getActivityStartDate()))
                .orElseGet(() -> candidates.stream()
                        .filter(candidate -> candidate.window().status() == MarketingSeckillHomeZoneStatusEnum.UPCOMING)
                        .min(Comparator.comparing((HomeZoneCandidate candidate) -> candidate.window().startAt())
                                .thenComparing(candidate -> candidate.activity().getSortCode(),
                                        Comparator.nullsLast(Integer::compareTo)))
                        .orElse(null));
        if (selected == null) {
            return MarketingSeckillHomeZoneResult.empty(serverTime);
        }
        return buildHomeZoneResult(selected.activity(), selected.window(), selected.products(), serverTime);
    }

    private MarketingSeckillHomeZoneResult buildHomeZoneResult(MarketingSeckillActivity activity, HomeWindow window,
                                                               List<MarketingSeckillProductClientResult> products,
                                                               String serverTime) {
        MarketingSeckillHomeZoneResult result = new MarketingSeckillHomeZoneResult();
        result.setServerTime(serverTime);
        result.setStatus(window.status());
        result.setActivityId(activity.getId());
        result.setActivityName(activity.getActivityName());
        if (window.slot() != null) {
            result.setTimeSlotId(window.slot().getId());
            result.setTimeSlotName(window.slot().getSlotName());
        }
        result.setStartAt(HOME_TIME_FORMAT.format(window.startAt()));
        result.setEndAt(HOME_TIME_FORMAT.format(window.endAt()));
        result.setProducts(products);
        return result;
    }

    private MarketingSeckillActivity selectActivity(MarketingSeckillHomeZoneParam param, ZonedDateTime now) {
        MarketingSeckillActivity activity = marketingSeckillActivityService.getById(param.getActivityId());
        return isPublicCandidate(activity, now) ? activity : null;
    }

    private List<MarketingSeckillActivity> listAutoCandidates(ZonedDateTime now) {
        return marketingSeckillActivityService.list(
                        new LambdaQueryWrapper<MarketingSeckillActivity>()
                                .eq(MarketingSeckillActivity::getListingStatus, LISTING_ON)
                                .eq(MarketingSeckillActivity::getIsRecommend, YES)
                                .ge(MarketingSeckillActivity::getActivityEndDate, Date.from(now.toInstant())))
                .stream()
                .filter(activity -> isPublicCandidate(activity, now))
                .toList();
    }

    private boolean isPublicCandidate(MarketingSeckillActivity activity, ZonedDateTime now) {
        return activity != null
                && LISTING_ON.equals(activity.getListingStatus())
                && activity.getActivityStartDate() != null
                && activity.getActivityEndDate() != null
                && !activity.getActivityEndDate().toInstant().isBefore(now.toInstant());
    }

    private HomeWindow resolveHomeWindow(MarketingSeckillActivity activity,
                                         MarketingSeckillHomeZoneParam param, ZonedDateTime now) {
        ZonedDateTime activityStart = activity.getActivityStartDate().toInstant().atZone(HOME_ZONE);
        ZonedDateTime activityEnd = activity.getActivityEndDate().toInstant().atZone(HOME_ZONE);
        if (StrUtil.isBlank(activity.getTimeSlotIds())) {
            if (param.getTimeSlotId() != null || now.isAfter(activityEnd)) {
                return null;
            }
            MarketingSeckillHomeZoneStatusEnum status = now.isBefore(activityStart)
                    ? MarketingSeckillHomeZoneStatusEnum.UPCOMING : MarketingSeckillHomeZoneStatusEnum.RUNNING;
            return new HomeWindow(null, activityStart, activityEnd, status);
        }
        List<HomeWindow> windows = new ArrayList<>();
        for (MarketingSeckillTimeSlot slot : marketingSeckillTimeSlotService.listEnabled()) {
            if (!isActivitySlot(activity, slot) || (param.getTimeSlotId() != null
                    && !param.getTimeSlotId().equals(slot.getId()))) {
                continue;
            }
            ZonedDateTime slotStart = now.toLocalDate().atTime(LocalTime.parse(slot.getStartTime())).atZone(HOME_ZONE);
            ZonedDateTime slotEnd = now.toLocalDate().atTime(LocalTime.parse(slot.getEndTime())).atZone(HOME_ZONE);
            ZonedDateTime startAt = slotStart.isAfter(activityStart) ? slotStart : activityStart;
            ZonedDateTime endAt = slotEnd.isBefore(activityEnd) ? slotEnd : activityEnd;
            if (endAt.isBefore(startAt)) {
                continue;
            }
            if (!now.isBefore(startAt) && !now.isAfter(endAt)) {
                windows.add(new HomeWindow(slot, startAt, endAt, MarketingSeckillHomeZoneStatusEnum.RUNNING));
            } else if (now.isBefore(startAt)) {
                windows.add(new HomeWindow(slot, startAt, endAt, MarketingSeckillHomeZoneStatusEnum.UPCOMING));
            }
        }
        return windows.stream()
                .sorted(Comparator
                        .comparingInt((HomeWindow window) ->
                                window.status() == MarketingSeckillHomeZoneStatusEnum.RUNNING ? 0 : 1)
                        .thenComparing(HomeWindow::startAt))
                .findFirst()
                .orElse(null);
    }

    private boolean isActivitySlot(MarketingSeckillActivity activity, MarketingSeckillTimeSlot slot) {
        if (slot == null || StrUtil.isBlank(slot.getStartTime()) || StrUtil.isBlank(slot.getEndTime())) {
            return false;
        }
        return StrUtil.splitTrim(activity.getTimeSlotIds(), ',').contains(String.valueOf(slot.getId()));
    }

    private List<MarketingSeckillProductClientResult> queryHomeProducts(MarketingSeckillActivity activity,
                                                                         HomeWindow window,
                                                                         MarketingSeckillHomeZoneParam param) {
        List<Long> orderedIds = StrUtil.splitTrim(param.getProductIds(), ',')
                .stream().filter(StrUtil::isNotBlank).map(Long::valueOf).distinct().limit(10).toList();
        LambdaQueryWrapper<MarketingSeckillProduct> wrapper = new LambdaQueryWrapper<MarketingSeckillProduct>()
                .eq(MarketingSeckillProduct::getActivityId, activity.getId())
                .eq(MarketingSeckillProduct::getListingStatus, LISTING_ON);
        if (window.slot() != null) {
            appendTimeSlotPredicate(wrapper, window.slot().getId());
        }
        if (CollUtil.isNotEmpty(orderedIds)) {
            wrapper.in(MarketingSeckillProduct::getId, orderedIds);
        } else {
            wrapper.orderByAsc(MarketingSeckillProduct::getSortCode)
                    .orderByDesc(MarketingSeckillProduct::getCreateTime)
                    .orderByAsc(MarketingSeckillProduct::getId);
        }
        List<MarketingSeckillProduct> rows = marketingSeckillProductService.list(wrapper);
        if (CollUtil.isNotEmpty(orderedIds)) {
            Map<Long, MarketingSeckillProduct> byId = rows.stream()
                    .collect(Collectors.toMap(MarketingSeckillProduct::getId, item -> item));
            rows = orderedIds.stream().map(byId::get).filter(Objects::nonNull).toList();
        }
        return rows.stream().limit(ObjectUtil.defaultIfNull(param.getLimit(), 4))
                .map(MarketingSeckillProductClientResult::from).toList();
    }

    private void appendTimeSlotPredicate(LambdaQueryWrapper<MarketingSeckillProduct> wrapper, Long timeSlotId) {
        wrapper.and(value -> value
                .eq(MarketingSeckillProduct::getTimeSlotIds, timeSlotId)
                .or().likeRight(MarketingSeckillProduct::getTimeSlotIds, timeSlotId + ",")
                .or().likeLeft(MarketingSeckillProduct::getTimeSlotIds, "," + timeSlotId)
                .or().like(MarketingSeckillProduct::getTimeSlotIds, "," + timeSlotId + ","));
    }

    @Override
    public Page<MarketingSeckillProductClientResult> productPage(MarketingSeckillClientProductPageParam param) {
        Date now = new Date();
        LambdaQueryWrapper<MarketingSeckillActivity> activityWrapper = new LambdaQueryWrapper<MarketingSeckillActivity>()
                .eq(MarketingSeckillActivity::getListingStatus, LISTING_ON)
                .le(MarketingSeckillActivity::getActivityStartDate, now)
                .ge(MarketingSeckillActivity::getActivityEndDate, now);
        if (param.getActivityId() != null) {
            activityWrapper.eq(MarketingSeckillActivity::getId, param.getActivityId());
        }
        List<Long> activityIds = marketingSeckillActivityService.list(activityWrapper).stream()
                .map(MarketingSeckillActivity::getId)
                .collect(Collectors.toList());
        if (ObjectUtil.isEmpty(activityIds)) {
            Page<MarketingSeckillProductClientResult> emptyPage = CommonPageRequest.defaultPage();
            emptyPage.setRecords(Collections.emptyList());
            emptyPage.setTotal(0);
            return emptyPage;
        }

        QueryWrapper<MarketingSeckillProduct> queryWrapper = new QueryWrapper<MarketingSeckillProduct>().checkSqlInjection();
        queryWrapper.lambda()
                .eq(MarketingSeckillProduct::getListingStatus, LISTING_ON)
                .in(MarketingSeckillProduct::getActivityId, activityIds);
        if (param.getTimeSlotId() != null) {
            queryWrapper.lambda().and(w -> w.eq(MarketingSeckillProduct::getTimeSlotIds, param.getTimeSlotId())
                    .or().like(MarketingSeckillProduct::getTimeSlotIds, param.getTimeSlotId() + ",")
                    .or().like(MarketingSeckillProduct::getTimeSlotIds, "," + param.getTimeSlotId())
                    .or().like(MarketingSeckillProduct::getTimeSlotIds, "," + param.getTimeSlotId() + ","));
        }
        queryWrapper.lambda().orderByAsc(MarketingSeckillProduct::getSortCode)
                .orderByDesc(MarketingSeckillProduct::getCreateTime);
        Page<MarketingSeckillProduct> source = marketingSeckillProductService.page(
                CommonPageRequest.defaultPage(), queryWrapper);
        Page<MarketingSeckillProductClientResult> result = new Page<>(
                source.getCurrent(), source.getSize(), source.getTotal());
        result.setRecords(source.getRecords().stream()
                .map(MarketingSeckillProductClientResult::from)
                .toList());
        return result;
    }

    @Override
    public MarketingSeckillProductClientResult productDetail(Long id) {
        MarketingSeckillIdParam idParam = new MarketingSeckillIdParam();
        idParam.setId(id);
        MarketingSeckillProduct product = marketingSeckillProductService.detail(idParam);
        if (ObjectUtil.isEmpty(product) || !LISTING_ON.equals(product.getListingStatus())) {
            throw new CommonException("秒杀商品未上架或不存在");
        }
        MarketingSeckillActivity activity = marketingSeckillActivityService.getById(product.getActivityId());
        validatePublicActivity(activity, new Date());
        return MarketingSeckillProductClientResult.from(product);
    }

    private void validatePublicActivity(MarketingSeckillActivity activity, Date now) {
        if (ObjectUtil.isEmpty(activity) || !LISTING_ON.equals(activity.getListingStatus())
                || activity.getActivityStartDate() == null || activity.getActivityEndDate() == null
                || now.before(activity.getActivityStartDate()) || now.after(activity.getActivityEndDate())) {
            throw new CommonException("秒杀活动未开始或已结束");
        }
    }

    @Override
    public ShopOrderClientPreviewResult previewOrder(Long userId, MarketingSeckillClientCreateOrderParam param) {
        SeckillOrderContext context = resolveOrderContext(userId, param);
        ShopOrderPreviewCommand previewParam = buildPreviewParam(context, param);
        return orderApi.clientPreview(userId, previewParam);
    }

    /**
     * 秒杀下单：先扣秒杀库存再走商城下单，成功后绑秒杀单；失败由事务回滚库存。
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public ShopOrderClientCreateResult createOrder(Long userId, String userName,
                                                   MarketingSeckillClientCreateOrderParam param) {
        SeckillOrderContext context = resolveOrderContext(userId, param);
        marketingSeckillSkuService.deductStock(param.getSeckillSkuId(), param.getQuantity());
        ShopOrderCreateCommand createParam = buildCreateParam(context, param);
        ShopOrderClientCreateResult result = orderApi.clientCreate(userId, userName, createParam);
        marketingSeckillOrderService.bindOrder(userId, result.getOrderId(), context.activity.getId(),
                param.getSeckillProductId(), param.getSeckillSkuId(), context.sku.getShopSkuId(), param.getQuantity());
        return result;
    }

    /**
     * 组装秒杀下单上下文：商品/规格上架、活动时段、限购都在这里卡。
     */
    private SeckillOrderContext resolveOrderContext(Long userId, MarketingSeckillClientCreateOrderParam param) {
        MarketingSeckillProduct product = marketingSeckillProductService.getById(param.getSeckillProductId());
        if (ObjectUtil.isEmpty(product) || !LISTING_ON.equals(product.getListingStatus())) {
            throw new CommonException("秒杀商品未上架或不存在");
        }
        MarketingSeckillSku sku = marketingSeckillSkuService.getById(param.getSeckillSkuId());
        if (ObjectUtil.isEmpty(sku) || !YES.equals(sku.getEnabled())) {
            throw new CommonException("秒杀规格不可用");
        }
        if (!param.getSeckillProductId().equals(sku.getSeckillProductId())) {
            throw new CommonException("秒杀规格与商品不匹配");
        }
        if (ObjectUtil.isEmpty(sku.getSeckillPrice())) {
            throw new CommonException("秒杀价格未配置");
        }

        MarketingSeckillActivity activity = marketingSeckillActivityService.getById(product.getActivityId());
        if (ObjectUtil.isEmpty(activity) || !LISTING_ON.equals(activity.getListingStatus())) {
            throw new CommonException("秒杀活动未开始或已结束");
        }
        ZonedDateTime now = ZonedDateTime.now(clock).withZoneSameInstant(HOME_ZONE);
        Date nowDate = Date.from(now.toInstant());
        if (activity.getActivityStartDate() != null && nowDate.before(activity.getActivityStartDate())) {
            throw new CommonException("秒杀活动未开始");
        }
        if (activity.getActivityEndDate() != null && nowDate.after(activity.getActivityEndDate())) {
            throw new CommonException("秒杀活动已结束");
        }

        String nowTime = now.toLocalTime().format(DateTimeFormatter.ofPattern("HH:mm:ss"));
        if (StrUtil.isNotBlank(activity.getDailyStartTime()) && StrUtil.isNotBlank(activity.getDailyEndTime())) {
            if (nowTime.compareTo(activity.getDailyStartTime()) < 0
                    || nowTime.compareTo(activity.getDailyEndTime()) > 0) {
                throw new CommonException("不在秒杀活动时段内");
            }
        }

        if (StrUtil.isNotBlank(product.getTimeSlotIds())) {
            List<Long> activeSlotIds = marketingSeckillTimeSlotService.listEnabled().stream()
                    .filter(slot -> containsTimeSlot(product.getTimeSlotIds(), slot.getId()))
                    .filter(slot -> "进行中".equals(resolveSlotStatus(nowTime, slot.getStartTime(), slot.getEndTime())))
                    .map(MarketingSeckillTimeSlot::getId)
                    .toList();
            if (CollUtil.isEmpty(activeSlotIds)) {
                throw new CommonException("当前不在秒杀场次内");
            }
            if (param.getTimeSlotId() != null && !activeSlotIds.contains(param.getTimeSlotId())) {
                throw new CommonException("商品未参与当前秒杀场次");
            }
            if (param.getTimeSlotId() == null) {
                param.setTimeSlotId(activeSlotIds.get(0));
            }
        }

        int quantity = param.getQuantity();
        int singleLimit = ObjectUtil.defaultIfNull(product.getSingleBuyLimit(), 0);
        if (singleLimit > 0 && quantity > singleLimit) {
            throw new CommonException("超出单次购买限制");
        }
        int stock = ObjectUtil.defaultIfNull(sku.getStock(), 0);
        if (stock < quantity) {
            throw new CommonException("秒杀库存不足");
        }

        marketingSeckillOrderService.validateBuyLimits(userId, activity, product, quantity);

        return new SeckillOrderContext(product, sku, activity);
    }

    private boolean containsTimeSlot(String timeSlotIds, Long timeSlotId) {
        if (StrUtil.isBlank(timeSlotIds)) {
            return true;
        }
        for (String id : timeSlotIds.split(",")) {
            if (timeSlotId != null && timeSlotId.equals(Long.valueOf(StrUtil.trim(id)))) {
                return true;
            }
        }
        return false;
    }

    private ShopOrderCreateCommand buildCreateParam(SeckillOrderContext context,
                                                     MarketingSeckillClientCreateOrderParam param) {
        ShopOrderCreateCommand createParam = new ShopOrderCreateCommand();
        createParam.setAddressId(param.getAddressId());
        createParam.setBuyerRemark(param.getBuyerRemark());
        createParam.setPayPlatform(param.getPayPlatform());
        createParam.setDeliveryType(param.getDeliveryType());
        createParam.setStationId(param.getStationId());
        createParam.setOrderSource(ORDER_SOURCE_SECKILL);
        createParam.setSkipBusinessValidate(true);
        createParam.setItems(buildOrderItems(context, param.getQuantity()));
        return createParam;
    }

    private ShopOrderPreviewCommand buildPreviewParam(SeckillOrderContext context,
                                                       MarketingSeckillClientCreateOrderParam param) {
        ShopOrderPreviewCommand previewParam = new ShopOrderPreviewCommand();
        previewParam.setAddressId(param.getAddressId());
        previewParam.setDeliveryType(param.getDeliveryType());
        previewParam.setStationId(param.getStationId());
        previewParam.setSkipBusinessValidate(true);
        previewParam.setItems(buildOrderItems(context, param.getQuantity()));
        return previewParam;
    }

    private List<ShopOrderItemCommand> buildOrderItems(SeckillOrderContext context, int quantity) {
        ShopOrderItemCommand item = new ShopOrderItemCommand();
        item.setSkuId(context.sku.getShopSkuId());
        item.setQuantity(quantity);
        item.setUnitPrice(context.sku.getSeckillPrice());
        item.setSkipShopStockCheck(true);
        return List.of(item);
    }

    private String resolveSlotStatus(String nowTime, String startTime, String endTime) {
        if (StrUtil.isBlank(startTime) || StrUtil.isBlank(endTime)) {
            return "未开始";
        }
        if (nowTime.compareTo(startTime) < 0) {
            return "未开始";
        }
        if (nowTime.compareTo(endTime) > 0) {
            return "已结束";
        }
        return "进行中";
    }

    private record HomeWindow(MarketingSeckillTimeSlot slot, ZonedDateTime startAt, ZonedDateTime endAt,
                              MarketingSeckillHomeZoneStatusEnum status) {
    }

    private record HomeZoneCandidate(MarketingSeckillActivity activity, HomeWindow window,
                                     List<MarketingSeckillProductClientResult> products) {
    }

    private static final class SeckillOrderContext {
        private final MarketingSeckillProduct product;
        private final MarketingSeckillSku sku;
        private final MarketingSeckillActivity activity;

        private SeckillOrderContext(MarketingSeckillProduct product,
                                    MarketingSeckillSku sku,
                                    MarketingSeckillActivity activity) {
            this.product = product;
            this.sku = sku;
            this.activity = activity;
        }
    }
}
