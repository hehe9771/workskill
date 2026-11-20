/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.marketing.modular.coupon.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollStreamUtil;
import cn.hutool.core.date.DateUtil;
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
import vip.ql.marketing.modular.coupon.entity.MarketingCoupon;
import vip.ql.marketing.modular.coupon.entity.MarketingCouponUser;
import vip.ql.marketing.modular.coupon.mapper.MarketingCouponMapper;
import vip.ql.marketing.modular.coupon.mapper.MarketingCouponUserMapper;
import vip.ql.marketing.modular.coupon.param.*;
import vip.ql.marketing.modular.coupon.result.MarketingClientUserResult;
import vip.ql.marketing.modular.coupon.result.MarketingCouponCalcResult;
import vip.ql.marketing.modular.coupon.service.MarketingCouponService;
import vip.ql.marketing.modular.coupon.service.MarketingCouponUserService;
import vip.ql.member.api.MemberProfileApi;
import vip.ql.member.api.result.MemberProfileSnapshot;
import vip.ql.shop.modular.brand.entity.ShopBrand;
import vip.ql.shop.modular.brand.service.ShopBrandService;
import vip.ql.shop.modular.product.entity.ShopProduct;
import vip.ql.shop.modular.product.service.ShopProductService;
import vip.ql.shop.modular.productcategory.entity.ShopProductCategory;
import vip.ql.shop.modular.productcategory.service.ShopProductCategoryService;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * 优惠券Service实现
 *
 * @author lyq
 **/
@Service
public class MarketingCouponServiceImpl extends ServiceImpl<MarketingCouponMapper, MarketingCoupon>
        implements MarketingCouponService {

    private static final String TYPE_FULL_REDUCTION = "FULL_REDUCTION";
    private static final String TYPE_DISCOUNT = "DISCOUNT";
    private static final String APPLY_ALL = "ALL";
    private static final String APPLY_CATEGORY = "CATEGORY";
    private static final String APPLY_PRODUCT = "PRODUCT";
    private static final String APPLY_BRAND = "BRAND";
    private static final String THRESHOLD_AMOUNT = "AMOUNT";
    private static final String VALID_AFTER_RECEIVE = "AFTER_RECEIVE";
    private static final String VALID_TIME_RANGE = "TIME_RANGE";
    private static final String RECEIVE_LIMITED = "LIMITED";
    private static final String LIMITED_YES = "YES";
    private static final String STATUS_ENABLED = "ENABLED";
    private static final String USE_STATUS_UNUSED = "UNUSED";
    private static final String USE_STATUS_USED = "USED";
    private static final String USE_STATUS_EXPIRED = "EXPIRED";
    private static final String USE_STATUS_INVALID = "INVALID";

    @Resource
    private MarketingCouponUserService marketingCouponUserService;

    @Resource
    private MarketingCouponUserMapper marketingCouponUserMapper;

    @Resource
    private ShopProductCategoryService shopProductCategoryService;

    @Resource
    private ShopProductService shopProductService;

    @Resource
    private ShopBrandService shopBrandService;

    @Resource
    private MemberProfileApi memberProfileApi;

    @Override
    public Page<MarketingCoupon> page(MarketingCouponPageParam param) {
        QueryWrapper<MarketingCoupon> queryWrapper = new QueryWrapper<MarketingCoupon>().checkSqlInjection();
        if (ObjectUtil.isNotEmpty(param.getCouponType())) {
            queryWrapper.lambda().eq(MarketingCoupon::getCouponType, param.getCouponType());
        }
        if (ObjectUtil.isNotEmpty(param.getCouponCategory())) {
            queryWrapper.lambda().eq(MarketingCoupon::getCouponCategory, param.getCouponCategory());
        }
        if (ObjectUtil.isNotEmpty(param.getReceiveType())) {
            queryWrapper.lambda().eq(MarketingCoupon::getReceiveType, param.getReceiveType());
        }
        if (ObjectUtil.isNotEmpty(param.getStatus())) {
            queryWrapper.lambda().eq(MarketingCoupon::getStatus, param.getStatus());
        }
        if (ObjectUtil.isNotEmpty(param.getSearchKey())) {
            String searchKey = param.getSearchKey();
            queryWrapper.lambda().and(w -> {
                w.like(MarketingCoupon::getCouponName, searchKey);
                if (searchKey.matches("^[0-9]+$")) {
                    w.or().eq(MarketingCoupon::getId, searchKey);
                }
            });
        }
        if (ObjectUtil.isAllNotEmpty(param.getSortField(), param.getSortOrder())) {
            CommonSortOrderEnum.validate(param.getSortOrder());
            queryWrapper.orderBy(true, param.getSortOrder().equals(CommonSortOrderEnum.ASC.getValue()),
                    StrUtil.toUnderlineCase(param.getSortField()));
        } else {
            queryWrapper.lambda().orderByDesc(MarketingCoupon::getCreateTime);
        }
        Page<MarketingCoupon> page = this.page(CommonPageRequest.defaultPage(), queryWrapper);
        fillApplyScopeNames(page.getRecords());
        return page;
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void add(MarketingCouponAddParam param) {
        MarketingCoupon entity = buildEntity(param);
        entity.setReceiveCount(0);
        entity.setUsedCount(0);
        initRemainCount(entity);
        this.save(entity);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void edit(MarketingCouponEditParam param) {
        MarketingCoupon entity = this.queryEntity(param.getId());
        MarketingCoupon updated = buildEntity(param);
        updated.setId(entity.getId());
        updated.setReceiveCount(entity.getReceiveCount());
        updated.setUsedCount(entity.getUsedCount());
        if (LIMITED_YES.equals(updated.getIsLimited()) && updated.getTotalCount() != null) {
            int received = ObjectUtil.defaultIfNull(entity.getReceiveCount(), 0);
            updated.setRemainCount(Math.max(updated.getTotalCount() - received, 0));
        } else {
            updated.setRemainCount(null);
        }
        this.updateById(updated);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void delete(List<MarketingCouponIdParam> paramList) {
        this.removeByIds(CollStreamUtil.toList(paramList, MarketingCouponIdParam::getId));
    }

    @Override
    public MarketingCoupon detail(MarketingCouponIdParam param) {
        MarketingCoupon entity = this.queryEntity(param.getId());
        fillApplyScopeNames(List.of(entity));
        return entity;
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void copy(MarketingCouponIdParam param) {
        MarketingCoupon source = this.queryEntity(param.getId());
        MarketingCoupon entity = BeanUtil.copyProperties(source, MarketingCoupon.class);
        entity.setCouponName(source.getCouponName() + " 复制");
        entity.setReceiveCount(0);
        entity.setUsedCount(0);
        initRemainCount(entity);
        entity.setCreateTime(null);
        entity.setCreateUser(null);
        entity.setUpdateTime(null);
        entity.setUpdateUser(null);
        this.save(entity);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void changeStatus(MarketingCouponChangeStatusParam param) {
        MarketingCoupon entity = this.queryEntity(param.getId());
        entity.setStatus(param.getStatus());
        this.updateById(entity);
    }

    @Override
    public Page<MarketingCouponUser> receiveRecordPage(MarketingCouponReceiveRecordPageParam param) {
        QueryWrapper<MarketingCouponUser> queryWrapper = new QueryWrapper<MarketingCouponUser>().checkSqlInjection();
        queryWrapper.lambda().eq(MarketingCouponUser::getCouponId, param.getCouponId());
        if (ObjectUtil.isNotEmpty(param.getUseStatus())) {
            queryWrapper.lambda().eq(MarketingCouponUser::getUseStatus, param.getUseStatus());
        }
        if (ObjectUtil.isNotEmpty(param.getSearchKey())) {
            String keyword = param.getSearchKey().trim();
            Long resolvedId = memberProfileApi.resolveToInternalIdLong(keyword);
            queryWrapper.lambda().and(w -> {
                w.like(MarketingCouponUser::getUserName, keyword);
                if (resolvedId != null) {
                    w.or().eq(MarketingCouponUser::getUserId, resolvedId);
                }
            });
        }
        if (param.getUserId() != null) {
            queryWrapper.lambda().eq(MarketingCouponUser::getUserId,
                    memberProfileApi.resolveForFilterLong(param.getUserId()));
        }
        queryWrapper.lambda().orderByDesc(MarketingCouponUser::getReceiveTime);
        Page<MarketingCouponUser> page = marketingCouponUserService.page(CommonPageRequest.defaultPage(), queryWrapper);
        Map<Long, Integer> cidMap = memberProfileApi.mapCidByLongIds(page.getRecords().stream()
                .map(MarketingCouponUser::getUserId)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet()));
        page.getRecords().forEach(row -> row.setCid(cidMap.get(row.getUserId())));
        return page;
    }

    /**
     * 后台赠券：未开启的券不能发，用户编号先解析成内部 ID。
     * 每人走 {@link #issueCouponToUser}，库存和领取上限在那里统一卡。
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public void grant(MarketingCouponGrantParam param) {
        MarketingCoupon coupon = this.queryEntity(param.getCouponId());
        // 停用券后台也不能送，避免发出去结算时才发现不可用
        if (!STATUS_ENABLED.equals(coupon.getStatus())) {
            throw new CommonException("优惠券未开启，无法赠送");
        }
        for (String input : param.getUserIdList()) {
            // 前端可能传 cid / 手机号 / 内部 id，统一落到 CLIENT_USER.id
            Long internalId = memberProfileApi.resolveToInternalIdLong(input);
            if (internalId == null) {
                throw new CommonException("用户不存在，编号值为：{}", input);
            }
            issueCouponToUser(coupon, internalId, "BACKEND_GIFT");
        }
    }

    /**
     * 结算试算优惠：券归属、有效期、门槛、适用商品都过了才给折扣金额。
     * 失败只填 message，不抛异常，方便下单页展示「为什么不能用」。
     */
    @Override
    public MarketingCouponCalcResult calcOrderDiscount(MarketingCouponCalcOrderParam param) {
        MarketingCouponCalcResult result = new MarketingCouponCalcResult();
        result.setAvailable(false);

        // 必须是本人未使用的券，别人的券或已核销直接不可用
        MarketingCouponUser couponUser = marketingCouponUserService.getById(param.getCouponUserId());
        if (ObjectUtil.isEmpty(couponUser) || !param.getUserId().equals(couponUser.getUserId())) {
            result.setMessage("优惠券不存在");
            return result;
        }
        if (!USE_STATUS_UNUSED.equals(couponUser.getUseStatus())) {
            result.setMessage("优惠券已使用或已过期");
            return result;
        }
        Date now = new Date();
        if (couponUser.getValidStartTime() != null && now.before(couponUser.getValidStartTime())) {
            result.setMessage("优惠券未到使用时间");
            return result;
        }
        if (couponUser.getValidEndTime() != null && now.after(couponUser.getValidEndTime())) {
            result.setMessage("优惠券已过期");
            return result;
        }

        // 模板停用后已领出的券也不能再抵扣
        MarketingCoupon coupon = this.queryEntity(couponUser.getCouponId());
        if (!STATUS_ENABLED.equals(coupon.getStatus())) {
            result.setMessage("优惠券已停用");
            return result;
        }

        // 商品 / 分类 / 品牌任一不在适用范围内就整单不可用
        String scopeError = validateApplyScope(coupon, param.getProductIdList(), param.getCategoryIdList(), param.getBrandIdList());
        if (scopeError != null) {
            result.setMessage(scopeError);
            return result;
        }

        if (THRESHOLD_AMOUNT.equals(coupon.getThresholdType())) {
            BigDecimal minAmount = ObjectUtil.defaultIfNull(coupon.getMinAmount(), BigDecimal.ZERO);
            if (param.getOrderAmount().compareTo(minAmount) < 0) {
                result.setMessage("未达到使用门槛，需满" + minAmount + "元");
                return result;
            }
        }

        BigDecimal discount = calculateDiscount(coupon, param.getOrderAmount());
        if (discount.compareTo(BigDecimal.ZERO) <= 0) {
            result.setMessage("当前订单不可使用该优惠券");
            return result;
        }

        result.setAvailable(true);
        result.setCouponUserId(couponUser.getId());
        result.setCouponId(coupon.getId());
        result.setCouponName(coupon.getCouponName());
        result.setDiscountAmount(discount);
        // 实付不能被减成负数，满减面额大于订单金额时按订单金额封顶
        result.setPayAmount(param.getOrderAmount().subtract(discount).max(BigDecimal.ZERO));
        return result;
    }

    /**
     * 下单核销：先按试算结果判定可用，再用条件更新占券，防止并发双花。
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public MarketingCouponCalcResult useCoupon(MarketingCouponUseParam param) {
        MarketingCouponCalcOrderParam calcParam = new MarketingCouponCalcOrderParam();
        calcParam.setCouponUserId(param.getCouponUserId());
        calcParam.setUserId(param.getUserId());
        calcParam.setOrderAmount(param.getOrderAmount());
        MarketingCouponCalcResult calcResult = this.calcOrderDiscount(calcParam);
        if (!Boolean.TRUE.equals(calcResult.getAvailable())) {
            throw new CommonException(calcResult.getMessage());
        }

        MarketingCouponUser couponUser = marketingCouponUserService.getById(param.getCouponUserId());
        // markUsed 带用户和未使用条件，更新行数不是 1 说明已被别人核销
        int marked = marketingCouponUserMapper.markUsed(couponUser.getId(), param.getUserId(),
                param.getOrderId(), calcResult.getDiscountAmount());
        if (marked != 1) {
            throw new CommonException("优惠券已被使用");
        }
        marketingCouponUserMapper.incrUsedCount(couponUser.getCouponId());

        return calcResult;
    }

    @Override
    public MarketingCoupon queryEntity(Long id) {
        MarketingCoupon entity = this.getById(id);
        if (ObjectUtil.isEmpty(entity)) {
            throw new CommonException("优惠券不存在，id值为：{}", id);
        }
        return entity;
    }

    /**
     * C 端可领列表：只出开启且手动领取的券，再按领取窗口、余量和每人上限过滤。
     */
    @Override
    public Page<MarketingCoupon> clientClaimPage(Long userId, MarketingCouponClientClaimPageParam param) {
        Date now = new Date();
        LambdaQueryWrapper<MarketingCoupon> wrapper = new LambdaQueryWrapper<MarketingCoupon>()
                .eq(MarketingCoupon::getStatus, STATUS_ENABLED)
                .eq(MarketingCoupon::getReceiveType, "MANUAL")
                .orderByAsc(MarketingCoupon::getSortCode)
                .orderByDesc(MarketingCoupon::getCreateTime);
        List<MarketingCoupon> coupons = this.list(wrapper);
        // 内存过滤：领取时段、剩余库存、本人是否已达上限
        List<MarketingCoupon> available = coupons.stream()
                .filter(c -> isInReceiveWindow(c, now))
                .filter(c -> !LIMITED_YES.equals(c.getIsLimited()) || (c.getRemainCount() != null && c.getRemainCount() > 0))
                .peek(c -> fillClientClaimInfo(c, userId))
                .filter(c -> Boolean.TRUE.equals(c.getCanReceive()))
                .collect(Collectors.toList());
        int current = ObjectUtil.defaultIfNull(param.getCurrent(), 1);
        int size = ObjectUtil.defaultIfNull(param.getSize(), 20);
        int from = (int) Math.min((long) (current - 1) * size, available.size());
        int to = Math.min(from + size, available.size());
        List<MarketingCoupon> records = available.subList(from, to);
        fillApplyScopeNames(records);
        Page<MarketingCoupon> page = new Page<>(current, size, available.size());
        page.setRecords(records);
        return page;
    }

    /**
     * C 端手动领券：状态、领取方式和时间窗都过了才发一张。
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public Long clientReceive(Long userId, MarketingCouponClientReceiveParam param) {
        MarketingCoupon coupon = this.queryEntity(param.getCouponId());
        if (!STATUS_ENABLED.equals(coupon.getStatus())) {
            throw new CommonException("优惠券未开启");
        }
        if (!"MANUAL".equals(coupon.getReceiveType())) {
            throw new CommonException("该优惠券不支持手动领取");
        }
        if (!isInReceiveWindow(coupon, new Date())) {
            throw new CommonException("不在领取时间内");
        }
        issueCouponToUser(coupon, userId, "MANUAL");
        MarketingCouponUser latest = marketingCouponUserService.getOne(new LambdaQueryWrapper<MarketingCouponUser>()
                .eq(MarketingCouponUser::getCouponId, coupon.getId())
                .eq(MarketingCouponUser::getUserId, userId)
                .orderByDesc(MarketingCouponUser::getReceiveTime)
                .last("LIMIT 1"));
        return latest != null ? latest.getId() : null;
    }

    @Override
    public Page<MarketingCouponUser> clientMyPage(Long userId, MarketingCouponClientMyPageParam param) {
        QueryWrapper<MarketingCouponUser> queryWrapper = new QueryWrapper<MarketingCouponUser>().checkSqlInjection();
        queryWrapper.lambda().eq(MarketingCouponUser::getUserId, userId);
        if (ObjectUtil.isNotEmpty(param.getUseStatus())) {
            queryWrapper.lambda().eq(MarketingCouponUser::getUseStatus, param.getUseStatus());
        }
        queryWrapper.lambda().orderByDesc(MarketingCouponUser::getReceiveTime);
        Page<MarketingCouponUser> page = marketingCouponUserService.page(CommonPageRequest.defaultPage(), queryWrapper);
        fillCouponUserInfo(page.getRecords());
        return page;
    }

    /**
     * 订单取消还券：只还本人已核销记录，条件更新失败就当已被别的路径处理过。
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public void restoreCoupon(Long userId, Long couponUserId) {
        MarketingCouponUser couponUser = marketingCouponUserService.getById(couponUserId);
        if (ObjectUtil.isEmpty(couponUser) || !userId.equals(couponUser.getUserId())) {
            return;
        }
        if (!USE_STATUS_USED.equals(couponUser.getUseStatus())) {
            return;
        }
        Long orderId = couponUser.getOrderId();
        int restored = marketingCouponUserMapper.markUnused(couponUser.getId(), userId, orderId);
        if (restored != 1) {
            return;
        }
        marketingCouponUserMapper.decrUsedCount(couponUser.getCouponId());
    }

    @Override
    public int countUnused(Long userId, Long couponId) {
        if (userId == null || couponId == null) {
            return 0;
        }
        return (int) marketingCouponUserService.count(new LambdaQueryWrapper<MarketingCouponUser>()
                .eq(MarketingCouponUser::getUserId, userId)
                .eq(MarketingCouponUser::getCouponId, couponId)
                .eq(MarketingCouponUser::getUseStatus, USE_STATUS_UNUSED));
    }

    /**
     * 调账扣未用券：按领取时间从早到晚作废，已核销的不动。
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public void revokeUnused(Long userId, Long couponId, int qty) {
        if (qty <= 0 || userId == null || couponId == null) {
            return;
        }
        int unused = countUnused(userId, couponId);
        if (qty > unused) {
            throw new CommonException("最多可减少 " + unused);
        }
        List<MarketingCouponUser> rows = marketingCouponUserService.list(new LambdaQueryWrapper<MarketingCouponUser>()
                .eq(MarketingCouponUser::getUserId, userId)
                .eq(MarketingCouponUser::getCouponId, couponId)
                .eq(MarketingCouponUser::getUseStatus, USE_STATUS_UNUSED)
                .orderByAsc(MarketingCouponUser::getReceiveTime)
                .last("LIMIT " + qty));
        for (MarketingCouponUser row : rows) {
            row.setUseStatus(USE_STATUS_INVALID);
            marketingCouponUserService.updateById(row);
        }
    }

    /**
     * 调账补发：不走领取上限和库存校验，直接按张数落未使用记录。
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public void grantForAdjust(Long userId, Long couponId, int qty) {
        if (qty <= 0 || userId == null || couponId == null) {
            return;
        }
        MarketingCoupon coupon = this.queryEntity(couponId);
        MarketingClientUserResult clientUser = requireClientUser(userId);
        for (int i = 0; i < qty; i++) {
            saveUnusedCouponUser(coupon, userId, clientUser, "BACKEND_GIFT");
        }
        this.updateById(coupon);
    }

    private void fillClientClaimInfo(MarketingCoupon coupon, Long userId) {
        int limitPerUser = ObjectUtil.defaultIfNull(coupon.getLimitPerUser(), 1);
        long userCount = marketingCouponUserService.count(new LambdaQueryWrapper<MarketingCouponUser>()
                .eq(MarketingCouponUser::getCouponId, coupon.getId())
                .eq(MarketingCouponUser::getUserId, userId));
        coupon.setUserReceivedCount((int) userCount);
        coupon.setCanReceive(userCount < limitPerUser);
    }

    private void fillCouponUserInfo(List<MarketingCouponUser> records) {
        if (ObjectUtil.isEmpty(records)) {
            return;
        }
        List<Long> couponIds = records.stream().map(MarketingCouponUser::getCouponId).distinct().collect(Collectors.toList());
        Map<Long, MarketingCoupon> couponMap = this.listByIds(couponIds).stream()
                .collect(Collectors.toMap(MarketingCoupon::getId, c -> c, (a, b) -> a));
        records.forEach(record -> {
            MarketingCoupon coupon = couponMap.get(record.getCouponId());
            if (ObjectUtil.isNotEmpty(coupon)) {
                record.setCouponName(coupon.getCouponName());
                record.setCouponType(coupon.getCouponType());
                record.setFaceValue(coupon.getFaceValue());
            }
        });
    }

    private boolean isInReceiveWindow(MarketingCoupon coupon, Date now) {
        if (!RECEIVE_LIMITED.equals(coupon.getReceiveTimeType())) {
            return true;
        }
        if (coupon.getReceiveStartTime() != null && now.before(coupon.getReceiveStartTime())) {
            return false;
        }
        return coupon.getReceiveEndTime() == null || !now.after(coupon.getReceiveEndTime());
    }

    private MarketingCoupon buildEntity(MarketingCouponAddParam param) {
        validateCouponParam(param);
        MarketingCoupon entity = BeanUtil.toBean(param, MarketingCoupon.class);
        entity.setApplyScopeIds(joinScopeIds(param.getApplyScopeIdList()));
        if (ObjectUtil.isEmpty(entity.getCouponCategory())) {
            entity.setCouponCategory("NORMAL");
        }
        if (ObjectUtil.isEmpty(entity.getThresholdType())) {
            entity.setThresholdType("NONE");
        }
        if (ObjectUtil.isEmpty(entity.getValidType())) {
            entity.setValidType(VALID_AFTER_RECEIVE);
        }
        if (ObjectUtil.isEmpty(entity.getReceiveTimeType())) {
            entity.setReceiveTimeType("UNLIMITED");
        }
        if (ObjectUtil.isEmpty(entity.getIsLimited())) {
            entity.setIsLimited("NO");
        }
        if (ObjectUtil.isEmpty(entity.getStatus())) {
            entity.setStatus(STATUS_ENABLED);
        }
        if (entity.getLimitPerUser() == null) {
            entity.setLimitPerUser(1);
        }
        if (entity.getSortCode() == null) {
            entity.setSortCode(0);
        }
        if (ObjectUtil.isEmpty(entity.getMinAmount())) {
            entity.setMinAmount(BigDecimal.ZERO);
        }
        return entity;
    }

    private void validateCouponParam(MarketingCouponAddParam param) {
        if (TYPE_DISCOUNT.equals(param.getCouponType())) {
            if (param.getFaceValue() == null || param.getFaceValue().compareTo(BigDecimal.ONE) < 0
                    || param.getFaceValue().compareTo(new BigDecimal("99")) > 0) {
                throw new CommonException("折扣券折扣需在1-99之间（8折填80）");
            }
        } else if (param.getFaceValue() == null || param.getFaceValue().compareTo(BigDecimal.ZERO) <= 0) {
            throw new CommonException("优惠券面值必须大于0");
        }
        if (!APPLY_ALL.equals(param.getApplyType()) && ObjectUtil.isEmpty(param.getApplyScopeIdList())) {
            throw new CommonException("请选择适用范围");
        }
        if (VALID_AFTER_RECEIVE.equals(param.getValidType()) && (param.getValidDays() == null || param.getValidDays() <= 0)) {
            throw new CommonException("请填写领取后有效天数");
        }
        if (VALID_TIME_RANGE.equals(param.getValidType())
                && (param.getValidStartTime() == null || param.getValidEndTime() == null)) {
            throw new CommonException("请填写使用时间段");
        }
        if (RECEIVE_LIMITED.equals(param.getReceiveTimeType())
                && (param.getReceiveStartTime() == null || param.getReceiveEndTime() == null)) {
            throw new CommonException("请填写领取时间段");
        }
        if (LIMITED_YES.equals(param.getIsLimited()) && (param.getTotalCount() == null || param.getTotalCount() <= 0)) {
            throw new CommonException("请填写发放数量");
        }
    }

    private void initRemainCount(MarketingCoupon entity) {
        if (LIMITED_YES.equals(entity.getIsLimited()) && entity.getTotalCount() != null) {
            entity.setRemainCount(entity.getTotalCount());
        } else {
            entity.setRemainCount(null);
            entity.setTotalCount(null);
        }
    }

    private String joinScopeIds(List<Long> scopeIds) {
        if (ObjectUtil.isEmpty(scopeIds)) {
            return null;
        }
        return scopeIds.stream().filter(Objects::nonNull).map(String::valueOf).distinct().collect(Collectors.joining(","));
    }

    private List<Long> splitScopeIds(String scopeIds) {
        if (StrUtil.isBlank(scopeIds)) {
            return Collections.emptyList();
        }
        return Arrays.stream(scopeIds.split(",")).map(String::trim).filter(StrUtil::isNotBlank).map(Long::valueOf).collect(Collectors.toList());
    }

    private void fillApplyScopeNames(List<MarketingCoupon> records) {
        if (ObjectUtil.isEmpty(records)) {
            return;
        }
        for (MarketingCoupon record : records) {
            List<Long> ids = splitScopeIds(record.getApplyScopeIds());
            if (ObjectUtil.isEmpty(ids)) {
                continue;
            }
            if (APPLY_CATEGORY.equals(record.getApplyType())) {
                record.setApplyScopeNames(shopProductCategoryService.listByIds(ids).stream()
                        .map(ShopProductCategory::getCategoryName).collect(Collectors.joining("、")));
            } else if (APPLY_PRODUCT.equals(record.getApplyType())) {
                record.setApplyScopeNames(shopProductService.listByIds(ids).stream()
                        .map(ShopProduct::getProductName).collect(Collectors.joining("、")));
            } else if (APPLY_BRAND.equals(record.getApplyType())) {
                record.setApplyScopeNames(shopBrandService.listByIds(ids).stream()
                        .map(ShopBrand::getBrandName).collect(Collectors.joining("、")));
            }
        }
    }

    /**
     * 发一张未使用券：先卡总库存和每人上限，再写用户券并扣 remainCount。
     */
    private void issueCouponToUser(MarketingCoupon coupon, Long userId, String receiveType) {
        if (LIMITED_YES.equals(coupon.getIsLimited())) {
            if (coupon.getRemainCount() == null || coupon.getRemainCount() <= 0) {
                throw new CommonException("优惠券「{}」已领完", coupon.getCouponName());
            }
        }
        int limitPerUser = ObjectUtil.defaultIfNull(coupon.getLimitPerUser(), 1);
        long userCount = marketingCouponUserService.count(new LambdaQueryWrapper<MarketingCouponUser>()
                .eq(MarketingCouponUser::getCouponId, coupon.getId())
                .eq(MarketingCouponUser::getUserId, userId));
        if (userCount >= limitPerUser) {
            throw new CommonException("用户已达到领取上限");
        }

        saveUnusedCouponUser(coupon, userId, requireClientUser(userId), receiveType);
        if (LIMITED_YES.equals(coupon.getIsLimited()) && coupon.getRemainCount() != null) {
            coupon.setRemainCount(coupon.getRemainCount() - 1);
        }
        this.updateById(coupon);
    }

    private MarketingClientUserResult requireClientUser(Long userId) {
        MemberProfileSnapshot snapshot = memberProfileApi.getSnapshot(userId);
        if (snapshot == null || snapshot.getUserId() == null) {
            throw new CommonException("用户不存在，id值为：{}", userId);
        }
        MarketingClientUserResult clientUser = new MarketingClientUserResult();
        clientUser.setId(snapshot.getUserId());
        clientUser.setUserName(StrUtil.blankToDefault(snapshot.getName(), String.valueOf(snapshot.getUserId())));
        return clientUser;
    }

    private void saveUnusedCouponUser(MarketingCoupon coupon, Long userId,
                                      MarketingClientUserResult clientUser, String receiveType) {
        Date now = new Date();
        MarketingCouponUser couponUser = new MarketingCouponUser();
        couponUser.setCouponId(coupon.getId());
        couponUser.setUserId(userId);
        couponUser.setUserName(ObjectUtil.defaultIfBlank(clientUser.getUserName(), clientUser.getPhone()));
        couponUser.setUserAvatar(clientUser.getUserAvatar());
        couponUser.setReceiveType(receiveType);
        couponUser.setReceiveTime(now);
        couponUser.setUseStatus(USE_STATUS_UNUSED);
        fillUserValidTime(coupon, couponUser, now);
        marketingCouponUserService.save(couponUser);
        coupon.setReceiveCount(ObjectUtil.defaultIfNull(coupon.getReceiveCount(), 0) + 1);
    }

    /** 固定时段用模板上的起止；领取后生效则从领取时刻起算 validDays。 */
    private void fillUserValidTime(MarketingCoupon coupon, MarketingCouponUser couponUser, Date receiveTime) {
        if (VALID_TIME_RANGE.equals(coupon.getValidType())) {
            couponUser.setValidStartTime(coupon.getValidStartTime());
            couponUser.setValidEndTime(coupon.getValidEndTime());
        } else {
            couponUser.setValidStartTime(receiveTime);
            int days = ObjectUtil.defaultIfNull(coupon.getValidDays(), 1);
            couponUser.setValidEndTime(DateUtil.offsetDay(receiveTime, days));
        }
    }

    /**
     * 适用范围：ALL 直接过；商品/分类/品牌只要订单里有一件命中即可，不要求整单都在范围内。
     */
    private String validateApplyScope(MarketingCoupon coupon, List<Long> productIds,
                                      List<Long> categoryIds, List<Long> brandIds) {
        if (APPLY_ALL.equals(coupon.getApplyType())) {
            return null;
        }
        List<Long> scopeIds = splitScopeIds(coupon.getApplyScopeIds());
        if (ObjectUtil.isEmpty(scopeIds)) {
            return "优惠券适用范围未配置";
        }
        if (APPLY_PRODUCT.equals(coupon.getApplyType())) {
            if (ObjectUtil.isEmpty(productIds) || productIds.stream().noneMatch(scopeIds::contains)) {
                return "订单商品不在优惠券适用范围内";
            }
        } else if (APPLY_CATEGORY.equals(coupon.getApplyType())) {
            if (ObjectUtil.isEmpty(categoryIds) || categoryIds.stream().noneMatch(scopeIds::contains)) {
                return "订单商品分类不在优惠券适用范围内";
            }
        } else if (APPLY_BRAND.equals(coupon.getApplyType())) {
            if (ObjectUtil.isEmpty(brandIds) || brandIds.stream().noneMatch(scopeIds::contains)) {
                return "订单商品品牌不在优惠券适用范围内";
            }
        }
        return null;
    }

    /**
     * 满减按面额封顶到订单金额；折扣券 faceValue 是百分比如 80 表示八折。
     */
    private BigDecimal calculateDiscount(MarketingCoupon coupon, BigDecimal orderAmount) {
        if (TYPE_FULL_REDUCTION.equals(coupon.getCouponType())) {
            return coupon.getFaceValue().min(orderAmount);
        }
        if (TYPE_DISCOUNT.equals(coupon.getCouponType())) {
            BigDecimal payRate = coupon.getFaceValue().divide(new BigDecimal("100"), 4, RoundingMode.HALF_UP);
            BigDecimal payAmount = orderAmount.multiply(payRate).setScale(2, RoundingMode.HALF_UP);
            return orderAmount.subtract(payAmount).max(BigDecimal.ZERO);
        }
        return BigDecimal.ZERO;
    }
}
