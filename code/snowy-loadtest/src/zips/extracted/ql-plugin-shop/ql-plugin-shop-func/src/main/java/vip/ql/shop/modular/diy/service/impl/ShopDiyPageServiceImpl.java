/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.shop.modular.diy.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONArray;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.IdWorker;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import jakarta.annotation.Resource;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vip.ql.common.exception.CommonException;
import vip.ql.common.page.CommonPageRequest;
import vip.ql.marketing.modular.coupon.entity.MarketingCoupon;
import vip.ql.marketing.modular.coupon.service.MarketingCouponService;
import vip.ql.shop.modular.diy.entity.ShopDiyPage;
import vip.ql.shop.modular.diy.enums.ShopDiyFixedCodeEnum;
import vip.ql.shop.modular.diy.enums.ShopDiyGoodsPickTypeEnum;
import vip.ql.shop.modular.diy.mapper.ShopDiyPageMapper;
import vip.ql.shop.modular.diy.param.ShopDiyFixedSaveParam;
import vip.ql.shop.modular.diy.param.ShopDiyPageIdParam;
import vip.ql.shop.modular.diy.param.ShopDiyPagePageParam;
import vip.ql.shop.modular.diy.param.ShopDiyPageSaveParam;
import vip.ql.shop.modular.diy.result.ShopDiyClientDetailResult;
import vip.ql.shop.modular.diy.result.ShopDiyFixedClientResult;
import vip.ql.shop.modular.diy.service.ShopDiyPageService;
import vip.ql.shop.modular.product.entity.ShopProduct;
import vip.ql.shop.modular.product.service.ShopProductService;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 商城装修页面Service实现
 * @author lyq
 */
@Service
public class ShopDiyPageServiceImpl extends ServiceImpl<ShopDiyPageMapper, ShopDiyPage> implements ShopDiyPageService {

    private static final int DIY_PAGE_TYPE = 1;
    private static final int FIXED_PAGE_TYPE = 3;
    private static final int MAX_GOODS_LIMIT = 50;
    private static final int MAX_COUPON_LIMIT = 20;
    private static final String COUPON_STATUS_ENABLED = "ENABLED";
    private static final String COUPON_RECEIVE_MANUAL = "MANUAL";
    private static final String COUPON_RECEIVE_TIME_LIMITED = "LIMITED";
    private static final String COUPON_STOCK_LIMITED = "YES";

    @Resource
    private ShopProductService shopProductService;

    @Resource
    private ObjectProvider<MarketingCouponService> marketingCouponServiceProvider;

    @Override
    public Page<ShopDiyPage> page(ShopDiyPagePageParam param) {
        QueryWrapper<ShopDiyPage> queryWrapper = new QueryWrapper<ShopDiyPage>().checkSqlInjection();
        if (ObjectUtil.isNotEmpty(param.getType())) {
            queryWrapper.lambda().eq(ShopDiyPage::getType, param.getType());
        }
        if (ObjectUtil.isNotEmpty(param.getName())) {
            queryWrapper.lambda().like(ShopDiyPage::getName, param.getName());
        }
        if (ObjectUtil.isNotEmpty(param.getStatus())) {
            queryWrapper.lambda().eq(ShopDiyPage::getStatus, param.getStatus());
        }
        queryWrapper.lambda().orderByDesc(ShopDiyPage::getUpdateTime);
        return this.page(CommonPageRequest.defaultPage(), queryWrapper);
    }

    /** 后台详情：补组件实时商品/券，方便预览。 */
    @Override
    public ShopDiyPage detail(ShopDiyPageIdParam param) {
        ShopDiyPage page = this.queryEntity(param.getId());
        JSONObject root = parsePageValue(page.getValue());
        hydrateWidgets(root.getJSONArray("widgets"), true, false);
        page.setValue(root.toString());
        return page;
    }

    /**
     * 保存装修页：启用时先把同 type 其它页关掉，保证同时只有一个首页。
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public Long savePage(ShopDiyPageSaveParam param) {
        JSONObject root = parsePageValue(param.getValue());
        slimWidgets(root.getJSONArray("widgets"));

        ShopDiyPage page;
        if (param.getId() != null) {
            page = this.queryEntity(param.getId());
        } else {
            page = new ShopDiyPage();
            page.setId(IdWorker.getId());
            page.setType(ObjectUtil.defaultIfNull(param.getType(), DIY_PAGE_TYPE));
            page.setTemplateCode(StrUtil.blankToDefault(param.getTemplateCode(), ""));
            page.setIsDiy("Y");
        }

        page.setName(param.getName());
        page.setTitle(StrUtil.blankToDefault(param.getTitle(), param.getName()));
        page.setValue(root.toString());
        page.setCoverImage(StrUtil.blankToDefault(param.getCoverImage(), ""));
        page.setVersion(IdUtil.fastSimpleUUID());
        page.setIsShow(StrUtil.blankToDefault(param.getIsShow(), "Y"));
        page.setIsBgColor(StrUtil.blankToDefault(param.getIsBgColor(), "N"));
        page.setColorPicker(StrUtil.blankToDefault(param.getColorPicker(), ""));
        page.setIsBgPic(StrUtil.blankToDefault(param.getIsBgPic(), "N"));
        page.setBgPic(StrUtil.blankToDefault(param.getBgPic(), ""));
        page.setBgTabVal(ObjectUtil.defaultIfNull(param.getBgTabVal(), 0));

        if ("Y".equals(param.getStatus())) {
            this.lambdaUpdate()
                    .eq(ShopDiyPage::getType, ObjectUtil.defaultIfNull(page.getType(), DIY_PAGE_TYPE))
                    .set(ShopDiyPage::getStatus, "N")
                    .update();
            page.setStatus("Y");
        } else if (param.getId() == null) {
            page.setStatus("N");
        }

        this.saveOrUpdate(page);
        return page.getId();
    }

    /** 启用中的首页不能删，避免 C 端突然没页面。 */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public void delete(List<ShopDiyPageIdParam> paramList) {
        for (ShopDiyPageIdParam param : paramList) {
            ShopDiyPage page = this.queryEntity(param.getId());
            if ("Y".equals(page.getStatus())) {
                throw new CommonException("启用中的首页模板不能删除，id值为：{}", param.getId());
            }
            this.removeById(page.getId());
        }
    }

    /** 设为首页：同 type 互斥启用，并换 version 让 C 端刷新缓存。 */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public void setHome(ShopDiyPageIdParam param) {
        ShopDiyPage page = this.queryEntity(param.getId());
        if (!"Y".equals(page.getIsShow())) {
            throw new CommonException("请先开启页面显示状态，id值为：{}", param.getId());
        }
        this.lambdaUpdate()
                .eq(ShopDiyPage::getType, page.getType())
                .set(ShopDiyPage::getStatus, "N")
                .update();
        page.setStatus("Y");
        page.setVersion(IdUtil.fastSimpleUUID());
        this.updateById(page);
    }

    /** C 端装修：补商品/优惠券实时数据，再滤掉隐藏组件。 */
    @Override
    public ShopDiyClientDetailResult clientDetail(Long id) {
        ShopDiyPage page = resolveClientPage(id);
        JSONObject root = parsePageValue(page.getValue());
        JSONArray widgets = root.getJSONArray("widgets");
        hydrateWidgets(widgets, true, true);

        ShopDiyClientDetailResult result = new ShopDiyClientDetailResult();
        result.setId(page.getId());
        result.setName(page.getName());
        result.setTitle(page.getTitle());
        result.setVersion(page.getVersion());
        result.setPageMeta(root.getJSONObject("pageMeta"));
        result.setWidgets(filterVisibleWidgets(widgets));
        return result;
    }

    @Override
    public JSONObject clientVersion(Long id) {
        ShopDiyPage page = resolveClientPage(id);
        JSONObject result = new JSONObject();
        result.set("id", page.getId());
        result.set("version", page.getVersion());
        return result;
    }

    /** 固定页没存过则返回内置默认 JSON，方便后台直接改。 */
    @Override
    public ShopDiyPage fixedDetail(String templateCode) {
        ShopDiyFixedCodeEnum code = ShopDiyFixedCodeEnum.require(templateCode);
        ShopDiyPage page = this.lambdaQuery()
                .eq(ShopDiyPage::getType, FIXED_PAGE_TYPE)
                .eq(ShopDiyPage::getTemplateCode, code.getCode())
                .one();
        if (page == null) {
            page = new ShopDiyPage();
            page.setType(FIXED_PAGE_TYPE);
            page.setTemplateCode(code.getCode());
            page.setName(code.getLabel());
            page.setTitle(code.getLabel());
            page.setValue(defaultFixedJson(code).toString());
            page.setStatus("Y");
            page.setIsShow("Y");
        } else {
            page.setValue(normalizeFixed(code.getCode(), page.getValue()).toString());
        }
        return page;
    }

    /** 固定页按模板码 upsert，value 先和默认结构合并，避免缺字段。 */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public Long fixedSave(ShopDiyFixedSaveParam param) {
        ShopDiyFixedCodeEnum code = ShopDiyFixedCodeEnum.require(param.getTemplateCode());
        JSONObject value = normalizeFixed(code.getCode(), param.getValue());
        ShopDiyPage page = this.lambdaQuery()
                .eq(ShopDiyPage::getType, FIXED_PAGE_TYPE)
                .eq(ShopDiyPage::getTemplateCode, code.getCode())
                .one();
        if (page == null) {
            page = new ShopDiyPage();
            page.setId(IdWorker.getId());
            page.setType(FIXED_PAGE_TYPE);
            page.setTemplateCode(code.getCode());
            page.setIsDiy("Y");
            page.setStatus("Y");
            page.setIsShow("Y");
        }
        page.setName(StrUtil.blankToDefault(param.getName(), code.getLabel()));
        page.setTitle(StrUtil.blankToDefault(param.getTitle(), page.getName()));
        page.setValue(value.toString());
        page.setVersion(IdUtil.fastSimpleUUID());
        this.saveOrUpdate(page);
        return page.getId();
    }

    /** C 端固定页：未发布或未显示回落到内置默认。 */
    @Override
    public ShopDiyFixedClientResult clientFixed(String templateCode) {
        ShopDiyFixedCodeEnum code = ShopDiyFixedCodeEnum.resolveClientCode(templateCode);
        ShopDiyPage page = this.lambdaQuery()
                .eq(ShopDiyPage::getType, FIXED_PAGE_TYPE)
                .eq(ShopDiyPage::getTemplateCode, code.getCode())
                .eq(ShopDiyPage::getStatus, "Y")
                .eq(ShopDiyPage::getIsShow, "Y")
                .one();
        ShopDiyFixedClientResult result = new ShopDiyFixedClientResult();
        result.setTemplateCode(code.getCode());
        if (page == null) {
            result.setValue(defaultFixedJson(code));
            return result;
        }
        result.setId(page.getId());
        result.setVersion(page.getVersion());
        result.setValue(normalizeFixed(code.getCode(), page.getValue()));
        return result;
    }

    /** 默认结构打底，已保存字段覆盖上去。 */
    JSONObject normalizeFixed(String code, String rawJson) {
        ShopDiyFixedCodeEnum fixedCode = ShopDiyFixedCodeEnum.require(code);
        JSONObject defaults = defaultFixedJson(fixedCode);
        JSONObject raw = parseFixedRaw(rawJson);
        return mergeFixedJson(defaults, raw);
    }

    private JSONObject defaultFixedJson(ShopDiyFixedCodeEnum code) {
        return switch (code) {
            case MEMBER -> JSONUtil.parseObj(DEFAULT_MEMBER_JSON);
            case CATEGORY -> JSONUtil.parseObj(DEFAULT_CATEGORY_JSON);
            case PRODUCT_DETAIL -> JSONUtil.parseObj(DEFAULT_PRODUCT_DETAIL_JSON);
        };
    }

    private JSONObject parseFixedRaw(String rawJson) {
        if (StrUtil.isBlank(rawJson) || !JSONUtil.isTypeJSON(rawJson)) {
            return new JSONObject();
        }
        return JSONUtil.parseObj(rawJson);
    }

    private JSONObject mergeFixedJson(JSONObject defaults, JSONObject raw) {
        JSONObject result = JSONUtil.parseObj(defaults.toString());
        overlayFixedJson(result, raw);
        return result;
    }

    /** 递归覆盖：对象往下合，数组/标量直接替换。 */
    private void overlayFixedJson(JSONObject target, JSONObject source) {
        for (String key : source.keySet()) {
            Object sourceValue = source.get(key);
            Object targetValue = target.get(key);
            if (sourceValue instanceof JSONObject sourceObj && targetValue instanceof JSONObject targetObj) {
                overlayFixedJson(targetObj, sourceObj);
            } else {
                target.set(key, sourceValue);
            }
        }
    }

    private static final String DEFAULT_CATEGORY_JSON =
            "{\"level\":2,\"layout\":1,\"showSearch\":true,\"showBanner\":true}";

    private static final String DEFAULT_PRODUCT_DETAIL_JSON =
            "{\"openShare\":true,\"swiperDot\":true,\"showService\":true,\"showReply\":true,"
                    + "\"replyNum\":3,\"showRecommend\":false,\"showCart\":true}";

    private static final String DEFAULT_MEMBER_JSON = """
            {"header":{"style":1},"metrics":{"items":[{"id":"balance","label":"余额(元)","show":true,"sort":0},\
            {"id":"voucher","label":"复购券","show":true,"sort":1},{"id":"coupon","label":"优惠券","show":true,"sort":2},\
            {"id":"points","label":"积分","show":true,"sort":3}]},"order":{"show":true,"title":"我的订单","style":1},\
            "menus":[{"id":"service","title":"我的服务","show":true,"items":[{"id":"address","label":"地址管理",\
            "icon":"","link":"","show":true,"showMp":true,"showApp":true,"sort":0},{"id":"couponCenter",\
            "label":"领券中心","icon":"","link":"","show":true,"showMp":true,"showApp":true,"sort":1},\
            {"id":"coupon","label":"我的优惠券","icon":"","link":"","show":true,"showMp":true,"showApp":true,"sort":2},\
            {"id":"physicalCoupon","label":"我的实物券","icon":"","link":"","show":true,"showMp":true,"showApp":true,\
            "sort":3},{"id":"favorite","label":"我的收藏","icon":"","link":"","show":true,"showMp":true,\
            "showApp":true,"sort":4},{"id":"points","label":"积分商城","icon":"","link":"","show":true,\
            "showMp":true,"showApp":true,"sort":5},{"id":"message","label":"我的消息","icon":"","link":"",\
            "show":true,"showMp":true,"showApp":true,"sort":6},{"id":"welfare","label":"福利区","icon":"",\
            "link":"","show":true,"showMp":true,"showApp":true,"sort":7},{"id":"team","label":"我的团队",\
            "icon":"","link":"","show":true,"showMp":true,"showApp":true,"sort":8},{"id":"invoice",\
            "label":"发票管理","icon":"","link":"","show":true,"showMp":true,"showApp":true,"sort":9},\
            {"id":"service","label":"客服帮助","icon":"","link":"","show":true,"showMp":true,"showApp":true,\
            "sort":10}]},{"id":"more","title":"更多功能","show":true,"items":[{"id":"supplier",\
            "label":"供应商申请","icon":"","link":"","show":true,"showMp":true,"showApp":true,"sort":0},\
            {"id":"agent","label":"区域代理申请","icon":"","link":"","show":true,"showMp":true,"showApp":true,\
            "sort":1},{"id":"application","label":"申请记录","icon":"","link":"","show":true,"showMp":true,\
            "showApp":true,"sort":2},{"id":"regionQuery","label":"区域查询","icon":"","link":"","show":true,\
            "showMp":true,"showApp":true,"sort":3},{"id":"lottery","label":"我的抽奖","icon":"","link":"",\
            "show":true,"showMp":true,"showApp":true,"sort":4},{"id":"setting","label":"设置","icon":"",\
            "link":"","show":true,"showMp":true,"showApp":true,"sort":5}]}]}\
            """;

    /** 没传 id 取当前启用的 DIY 首页。 */
    private ShopDiyPage resolveClientPage(Long id) {
        ShopDiyPage page = this.lambdaQuery()
                .eq(id == null, ShopDiyPage::getType, DIY_PAGE_TYPE)
                .eq(id != null, ShopDiyPage::getId, id)
                .eq(ShopDiyPage::getStatus, "Y")
                .eq(ShopDiyPage::getIsShow, "Y")
                .one();
        if (page == null) {
            throw new CommonException("装修页面不存在或未发布");
        }
        return page;
    }

    private JSONObject parsePageValue(String value) {
        if (StrUtil.isBlank(value) || !JSONUtil.isTypeJSON(value)) {
            throw new CommonException("装修页面配置格式错误");
        }
        JSONObject root = JSONUtil.parseObj(value);
        if (!root.containsKey("widgets")) {
            root.set("widgets", new JSONArray());
        }
        if (!root.containsKey("pageMeta")) {
            root.set("pageMeta", new JSONObject());
        }
        return root;
    }

    private JSONArray filterVisibleWidgets(JSONArray widgets) {
        if (widgets == null) {
            return new JSONArray();
        }
        JSONArray visible = new JSONArray();
        for (Object item : widgets) {
            JSONObject widget = JSONUtil.parseObj(item);
            if (!widget.getBool("isHide", false)) {
                visible.add(widget);
            }
        }
        return visible;
    }

    /** 落库前去掉商品/优惠券 list，避免把实时数据写进装修 JSON。 */
    private void slimWidgets(JSONArray widgets) {
        if (widgets == null) {
            return;
        }
        for (int i = 0; i < widgets.size(); i++) {
            JSONObject widget = widgets.getJSONObject(i);
            if (widget == null) {
                continue;
            }
            if ("goodList".equals(widget.getStr("name"))) {
                JSONObject goodsList = widget.getJSONObject("goodsList");
                if (goodsList != null) {
                    goodsList.remove("list");
                }
                widget.remove("productList");
            } else if ("coupon".equals(widget.getStr("name"))) {
                JSONObject couponList = widget.getJSONObject("couponList");
                if (couponList != null) {
                    couponList.remove("list");
                }
            }
        }
    }

    private void hydrateWidgets(JSONArray widgets, boolean fillGoods) {
        hydrateWidgets(widgets, fillGoods, true);
    }

    private void hydrateWidgets(JSONArray widgets, boolean fillGoods, boolean filterAudience) {
        if (widgets == null || !fillGoods) {
            return;
        }
        for (int i = 0; i < widgets.size(); i++) {
            JSONObject widget = widgets.getJSONObject(i);
            if (widget == null) {
                continue;
            }
            if ("goodList".equals(widget.getStr("name"))) {
                hydrateGoodsWidget(widget, filterAudience);
            } else if ("coupon".equals(widget.getStr("name"))) {
                hydrateCouponWidget(widget);
            }
        }
    }

    /** 按组件配置查出上架商品，写入 goodsList.list。后台预览不过滤访客可见性。 */
    private void hydrateGoodsWidget(JSONObject widget, boolean filterAudience) {
        JSONObject goodsList = widget.getJSONObject("goodsList");
        if (goodsList == null) {
            goodsList = new JSONObject();
            widget.set("goodsList", goodsList);
        }
        int limit = Math.min(readInt(widget, "numberConfig.val", 10), MAX_GOODS_LIMIT);
        int pickType = readInt(widget, "typeConfig.activeValue", ShopDiyGoodsPickTypeEnum.BY_ALL.getValue());
        List<ShopProduct> products = queryGoodsForWidget(widget, ShopDiyGoodsPickTypeEnum.of(pickType), limit);
        if (filterAudience) {
            products = shopProductService.filterClientVisibleProducts(products);
        }
        goodsList.set("list", toSimpleGoodsList(products));
    }

    /** 营销服务未接入或查询失败时给空列表，不挡整个装修页。 */
    private void hydrateCouponWidget(JSONObject widget) {
        JSONObject couponList = widget.getJSONObject("couponList");
        if (couponList == null) {
            couponList = new JSONObject();
            widget.set("couponList", couponList);
        }
        couponList.set("list", new JSONArray());
        try {
            int limit = readCouponLimit(widget);
            MarketingCouponService couponService = marketingCouponServiceProvider == null
                    ? null : marketingCouponServiceProvider.getIfAvailable();
            if (limit == 0 || couponService == null) {
                return;
            }
            couponList.set("list", toSimpleCouponList(queryCouponsForWidget(widget, couponService, limit)));
        } catch (Exception ignored) {
            couponList.set("list", new JSONArray());
        }
    }

    /** 指定 id 保勾选顺序；否则只出可手动领取且未过期、有库存的券。 */
    private List<MarketingCoupon> queryCouponsForWidget(
            JSONObject widget, MarketingCouponService couponService, int limit) {
        LambdaQueryWrapper<MarketingCoupon> wrapper = new LambdaQueryWrapper<>();
        List<String> selectedIds = toStringList(widget.getByPath("couponList.ids", JSONArray.class));
        if ("ids".equals(widget.getStr("pickType"))) {
            if (CollUtil.isEmpty(selectedIds)) {
                return List.of();
            }
            List<Long> limitedIds = selectedIds.stream()
                    .limit(limit)
                    .map(id -> {
                        try {
                            return Long.valueOf(id);
                        } catch (NumberFormatException e) {
                            return null;
                        }
                    })
                    .filter(ObjectUtil::isNotNull)
                    .toList();
            if (CollUtil.isEmpty(limitedIds)) {
                return List.of();
            }
            wrapper.in(MarketingCoupon::getId, limitedIds);
            Map<Long, MarketingCoupon> couponMap = couponService.list(wrapper).stream()
                    .collect(Collectors.toMap(MarketingCoupon::getId, coupon -> coupon, (left, right) -> left,
                            LinkedHashMap::new));
            return limitedIds.stream()
                    .map(couponMap::get)
                    .filter(ObjectUtil::isNotNull)
                    .toList();
        }
        Date now = new Date();
        wrapper.eq(MarketingCoupon::getStatus, COUPON_STATUS_ENABLED)
                .eq(MarketingCoupon::getReceiveType, COUPON_RECEIVE_MANUAL)
                .and(receiveTime -> receiveTime
                        .isNull(MarketingCoupon::getReceiveTimeType)
                        .or().ne(MarketingCoupon::getReceiveTimeType, COUPON_RECEIVE_TIME_LIMITED)
                        .or(limited -> limited
                                .eq(MarketingCoupon::getReceiveTimeType, COUPON_RECEIVE_TIME_LIMITED)
                                .and(start -> start.isNull(MarketingCoupon::getReceiveStartTime)
                                        .or().le(MarketingCoupon::getReceiveStartTime, now))
                                .and(end -> end.isNull(MarketingCoupon::getReceiveEndTime)
                                        .or().ge(MarketingCoupon::getReceiveEndTime, now))))
                .and(stock -> stock
                        .isNull(MarketingCoupon::getIsLimited)
                        .or().ne(MarketingCoupon::getIsLimited, COUPON_STOCK_LIMITED)
                        .or(limited -> limited
                                .eq(MarketingCoupon::getIsLimited, COUPON_STOCK_LIMITED)
                                .gt(MarketingCoupon::getRemainCount, 0)))
                .orderByAsc(MarketingCoupon::getSortCode)
                .orderByDesc(MarketingCoupon::getCreateTime)
                .last("limit " + limit);
        return couponService.list(wrapper).stream().limit(limit).toList();
    }

    private List<JSONObject> toSimpleCouponList(List<MarketingCoupon> coupons) {
        if (CollUtil.isEmpty(coupons)) {
            return List.of();
        }
        return coupons.stream().map(coupon -> {
            JSONObject item = new JSONObject();
            item.set("id", coupon.getId());
            item.set("name", coupon.getCouponName());
            item.set("couponName", coupon.getCouponName());
            item.set("faceValue", coupon.getFaceValue());
            item.set("couponType", coupon.getCouponType());
            item.set("minAmount", coupon.getMinAmount());
            item.set("thresholdType", coupon.getThresholdType());
            item.set("validType", coupon.getValidType());
            item.set("validDays", coupon.getValidDays());
            item.set("validStartTime", coupon.getValidStartTime());
            item.set("validEndTime", coupon.getValidEndTime());
            return item;
        }).collect(Collectors.toCollection(ArrayList::new));
    }

    private int readCouponLimit(JSONObject widget) {
        try {
            return Math.min(Math.max(readInt(widget, "numberConfig.val", 5), 0), MAX_COUPON_LIMIT);
        } catch (RuntimeException ignored) {
            return 0;
        }
    }

    /** 组件选品：只出上架。sort=1 销量，sort=2 首单价，其它按 sortCode。 */
    private List<ShopProduct> queryGoodsForWidget(JSONObject widget, ShopDiyGoodsPickTypeEnum pickType, int limit) {
        LambdaQueryWrapper<ShopProduct> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ShopProduct::getStatus, "ON");
        switch (pickType) {
            case BY_IDS -> {
                JSONArray ids = widget.getByPath("goodsList.ids", JSONArray.class);
                List<Long> idList = toLongList(ids);
                if (CollUtil.isEmpty(idList)) {
                    return List.of();
                }
                List<Long> limitedIds = idList.stream().limit(limit).toList();
                wrapper.in(ShopProduct::getId, limitedIds);
                Map<Long, ShopProduct> productMap = shopProductService.list(wrapper).stream()
                        .collect(Collectors.toMap(ShopProduct::getId, product -> product, (left, right) -> left,
                                LinkedHashMap::new));
                return limitedIds.stream()
                        .map(productMap::get)
                        .filter(ObjectUtil::isNotNull)
                        .toList();
            }
            case BY_BRAND -> {
                Object brandVal = widget.getByPath("brandList.brandVal");
                Long brandId = brandVal != null ? Long.parseLong(String.valueOf(brandVal)) : null;
                if (brandId == null) {
                    return List.of();
                }
                wrapper.eq(ShopProduct::getBrandId, brandId);
            }
            case BY_CATEGORY -> {
                JSONArray categoryIds = widget.getByPath("classList.classVal", JSONArray.class);
                List<Long> categoryIdList = toLongList(categoryIds);
                if (CollUtil.isEmpty(categoryIdList)) {
                    return List.of();
                }
                wrapper.in(ShopProduct::getCategoryId, categoryIdList);
            }
            case BY_HOT -> wrapper.eq(ShopProduct::getIsHot, "Y");
            case BY_ALL -> {
                // no extra filter
            }
        }
        int sort = readInt(widget, "goodsSort.tabVal", 0);
        if (sort == 1) {
            wrapper.orderByDesc(ShopProduct::getSales);
        } else if (sort == 2) {
            wrapper.orderByAsc(ShopProduct::getFirstPrice);
        } else {
            wrapper.orderByAsc(ShopProduct::getSortCode);
        }
        wrapper.last("limit " + limit);
        return shopProductService.list(wrapper);
    }

    private List<JSONObject> toSimpleGoodsList(List<ShopProduct> products) {
        if (CollUtil.isEmpty(products)) {
            return List.of();
        }
        return products.stream().map(product -> {
            JSONObject item = new JSONObject();
            item.set("id", product.getId());
            item.set("productName", product.getProductName());
            item.set("mainImage", product.getMainImage());
            item.set("firstPrice", product.getFirstPrice());
            item.set("repurchasePrice", product.getRepurchasePrice());
            item.set("standardPrice", product.getStandardPrice());
            item.set("sales", product.getSales());
            item.set("stock", product.getStock());
            item.set("summary", product.getSummary());
            if (ObjectUtil.isNotEmpty(product.getTagNames())) {
                item.set("tagNames", product.getTagNames());
            }
            return item;
        }).collect(Collectors.toCollection(ArrayList::new));
    }

    private int readInt(JSONObject json, String path, int defaultValue) {
        Object value = json.getByPath(path);
        if (value == null) {
            return defaultValue;
        }
        if (value instanceof Number number) {
            return number.intValue();
        }
        return Integer.parseInt(String.valueOf(value));
    }

    private List<String> toStringList(JSONArray array) {
        if (array == null || array.isEmpty()) {
            return List.of();
        }
        List<String> result = new ArrayList<>();
        for (Object item : array) {
            if (item != null) {
                result.add(String.valueOf(item));
            }
        }
        return result;
    }

    private List<Long> toLongList(JSONArray array) {
        if (array == null || array.isEmpty()) {
            return List.of();
        }
        List<Long> result = new ArrayList<>();
        for (Object item : array) {
            if (item != null) {
                result.add(Long.parseLong(String.valueOf(item)));
            }
        }
        return result;
    }

    private ShopDiyPage queryEntity(Serializable id) {
        ShopDiyPage page = this.getById(id);
        if (page == null) {
            throw new CommonException("装修页面不存在，id值为：{}", id);
        }
        return page;
    }
}
