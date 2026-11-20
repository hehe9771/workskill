/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.shop.modular.meeting.service.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import vip.ql.common.exception.CommonException;
import vip.ql.member.modular.user.entity.MemberClientUser;
import vip.ql.member.modular.user.mapper.MemberClientUserMapper;
import vip.ql.order.api.OrderApi;
import vip.ql.shop.modular.meeting.MeetingMemberQuery;
import vip.ql.shop.modular.meeting.MeetingSignupRules;
import vip.ql.shop.modular.meeting.entity.ShopMeeting;
import vip.ql.shop.modular.meeting.entity.ShopMeetingProduct;
import vip.ql.shop.modular.meeting.mapper.ShopMeetingMapper;
import vip.ql.shop.modular.meeting.mapper.ShopMeetingProductMapper;
import vip.ql.shop.modular.meeting.result.ShopMeetingClientDetailResult;
import vip.ql.shop.modular.meeting.result.ShopMeetingClientListItem;
import vip.ql.shop.modular.meeting.result.ShopMeetingClientMemberResult;
import vip.ql.shop.modular.meeting.service.ShopMeetingClientService;
import vip.ql.shop.modular.product.entity.ShopProduct;
import vip.ql.shop.modular.product.mapper.ShopProductMapper;
import vip.ql.shop.modular.product.util.ShopProductFormHelper;
import vip.ql.shop.modular.productsku.entity.ShopProductSku;
import vip.ql.shop.modular.productsku.mapper.ShopProductSkuMapper;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * C 端会议详情和用户编码校验。
 */
@Service
public class ShopMeetingClientServiceImpl implements ShopMeetingClientService {

    @Resource
    private ShopMeetingMapper shopMeetingMapper;

    @Resource
    private ShopMeetingProductMapper shopMeetingProductMapper;

    @Resource
    private ShopProductMapper shopProductMapper;

    @Resource
    private ShopProductSkuMapper shopProductSkuMapper;

    @Resource
    private MemberClientUserMapper memberClientUserMapper;

    @Resource
    private OrderApi orderApi;

    @Override
    public List<ShopMeetingClientListItem> listOpen() {
        List<ShopMeeting> meetings = shopMeetingMapper.selectList(new LambdaQueryWrapper<ShopMeeting>()
                .eq(ShopMeeting::getStatus, "ON")
                .orderByDesc(ShopMeeting::getStartTime));
        List<ShopMeetingClientListItem> items = new ArrayList<>();
        for (ShopMeeting meeting : meetings) {
            ShopMeetingClientListItem item = new ShopMeetingClientListItem();
            item.setId(meeting.getId());
            item.setTitle(meeting.getTitle());
            item.setCoverUrl(meeting.getCoverUrl());
            item.setLocation(meeting.getLocation());
            item.setStartTime(meeting.getStartTime());
            item.setEndTime(meeting.getEndTime());
            items.add(item);
        }
        return items;
    }

    @Override
    public ShopMeetingClientDetailResult detail(Long id, Long buyerUserId) {
        if (id == null) {
            throw new CommonException("会议不存在");
        }
        ShopMeeting meeting = shopMeetingMapper.selectById(id);
        if (meeting == null) {
            throw new CommonException("会议不存在");
        }
        Integer remaining = remainingSeats(meeting.getCapacity(), meeting.getOccupiedCount());
        ShopMeetingClientDetailResult result = new ShopMeetingClientDetailResult();
        result.setId(meeting.getId());
        result.setTitle(meeting.getTitle());
        result.setCoverUrl(meeting.getCoverUrl());
        result.setContent(meeting.getContent());
        result.setStartTime(meeting.getStartTime());
        result.setEndTime(meeting.getEndTime());
        result.setLocation(meeting.getLocation());
        result.setRemaining(remaining);
        result.setProductRequired(meeting.getProductRequired());
        result.setPackages(listSellablePackages(meeting.getId(), buyerUserId));
        result.setRejectReason(rejectReason(meeting, remaining));
        return result;
    }

    @Override
    public ShopMeetingClientMemberResult member(String userCode) {
        MeetingMemberQuery query = MeetingSignupRules.memberQuery(userCode);
        int cid = query.cid();
        MemberClientUser user = memberClientUserMapper.selectByKeywordIgnoreTenant(String.valueOf(cid), cid, null);
        MeetingSignupRules.assertFoundCid(user == null ? null : user.getCid(), cid);
        MeetingSignupRules.assertEnabled(user.getUserStatus());
        ShopMeetingClientMemberResult result = new ShopMeetingClientMemberResult();
        result.setUserCode(user.getCid() != null ? user.getCid() : cid);
        result.setName(MeetingSignupRules.memberName(user.getName(), user.getNickname()));
        return result;
    }

    /** 空上限不返回名额。有上限时用上限减占用，占用为空按 0，结果小于 0 按 0。 */
    static Integer remainingSeats(Integer capacity, Integer occupiedCount) {
        if (capacity == null) {
            return null;
        }
        int occupied = occupiedCount == null ? 0 : occupiedCount;
        return Math.max(capacity - occupied, 0);
    }

    /** 未上架优先。上架后再看报名窗口，窗口打开且名额为 0 时才是已满。 */
    static String rejectReason(ShopMeeting meeting, Integer remaining) {
        if (meeting == null || !"ON".equals(meeting.getStatus())) {
            return "会议已下架";
        }
        try {
            MeetingSignupRules.assertWindow(new Date(), meeting.getSignupStart(), meeting.getSignupEnd(),
                    meeting.getStartTime());
        } catch (CommonException ex) {
            return ex.getMessage();
        }
        if (remaining != null && remaining == 0) {
            return "报名人数已满";
        }
        return null;
    }

    private List<ShopMeetingClientDetailResult.PackageItem> listSellablePackages(Long meetingId, Long buyerUserId) {
        List<ShopMeetingProduct> bindings = shopMeetingProductMapper.selectList(new LambdaQueryWrapper<ShopMeetingProduct>()
                .eq(ShopMeetingProduct::getMeetingId, meetingId)
                .orderByAsc(ShopMeetingProduct::getSortCode)
                .orderByAsc(ShopMeetingProduct::getId));
        List<ShopMeetingClientDetailResult.PackageItem> packages = new ArrayList<>();
        Set<Long> seenSkuIds = new HashSet<>();
        for (ShopMeetingProduct binding : bindings) {
            if (binding.getProductId() == null || binding.getSkuId() == null || !seenSkuIds.add(binding.getSkuId())) {
                continue;
            }
            ShopProduct product = shopProductMapper.selectById(binding.getProductId());
            ShopProductSku sku = shopProductSkuMapper.selectById(binding.getSkuId());
            if (!sellable(product, sku, binding.getProductId())) {
                continue;
            }
            ShopMeetingClientDetailResult.PackageItem item = new ShopMeetingClientDetailResult.PackageItem();
            item.setProductId(product.getId());
            item.setSkuId(sku.getId());
            item.setProductName(StrUtil.blankToDefault(product.getProductName(), ""));
            item.setSkuName(StrUtil.blankToDefault(sku.getSpecDesc(), StrUtil.blankToDefault(sku.getSkuCode(), "")));
            BigDecimal price = orderApi.resolveUnitPrice(buyerUserId, product.getId(), sku.getId());
            item.setPrice(price == null ? BigDecimal.ZERO : price);
            packages.add(item);
        }
        return packages;
    }

    /** 仍上架的虚拟商品，且规格仍启用。 */
    private static boolean sellable(ShopProduct product, ShopProductSku sku, Long productId) {
        if (product == null || sku == null || !productId.equals(sku.getProductId())) {
            return false;
        }
        if (!ShopProductFormHelper.isVirtual(product) || !"ON".equals(product.getStatus())) {
            return false;
        }
        return StrUtil.equalsAnyIgnoreCase(sku.getStatus(), "ENABLE", "ON");
    }
}
