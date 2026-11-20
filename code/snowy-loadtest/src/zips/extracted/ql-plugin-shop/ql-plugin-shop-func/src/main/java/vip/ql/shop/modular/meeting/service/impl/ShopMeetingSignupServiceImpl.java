/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.shop.modular.meeting.service.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.toolkit.IdWorker;
import jakarta.annotation.Resource;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vip.ql.common.exception.CommonException;
import vip.ql.member.modular.user.entity.MemberClientUser;
import vip.ql.member.modular.user.mapper.MemberClientUserMapper;
import vip.ql.order.api.OrderApi;
import vip.ql.order.core.OrderNoGenerator;
import vip.ql.shop.modular.meeting.MeetingMemberQuery;
import vip.ql.shop.modular.meeting.MeetingRefundReleaseRules;
import vip.ql.shop.modular.meeting.MeetingSignupRules;
import vip.ql.shop.modular.meeting.MeetingSignupStateRules;
import vip.ql.shop.modular.meeting.entity.ShopMeeting;
import vip.ql.shop.modular.meeting.entity.ShopMeetingAttendee;
import vip.ql.shop.modular.meeting.entity.ShopMeetingHold;
import vip.ql.shop.modular.meeting.entity.ShopMeetingProduct;
import vip.ql.shop.modular.meeting.entity.ShopMeetingSignup;
import vip.ql.shop.modular.meeting.mapper.ShopMeetingAttendeeMapper;
import vip.ql.shop.modular.meeting.mapper.ShopMeetingHoldMapper;
import vip.ql.shop.modular.meeting.mapper.ShopMeetingMapper;
import vip.ql.shop.modular.meeting.mapper.ShopMeetingProductMapper;
import vip.ql.shop.modular.meeting.mapper.ShopMeetingSignupMapper;
import vip.ql.shop.modular.meeting.param.ShopMeetingReserveCommand;
import vip.ql.shop.modular.meeting.result.ShopMeetingReserveResult;
import vip.ql.shop.modular.meeting.result.ShopMeetingSignupDetailResult;
import vip.ql.shop.modular.meeting.result.ShopMeetingSignupMineResult;
import vip.ql.shop.modular.meeting.service.ShopMeetingSignupService;
import vip.ql.shop.modular.product.entity.ShopProduct;
import vip.ql.shop.modular.product.mapper.ShopProductMapper;
import vip.ql.shop.modular.product.util.ShopProductFormHelper;
import vip.ql.shop.modular.productsku.entity.ShopProductSku;
import vip.ql.shop.modular.productsku.mapper.ShopProductSkuMapper;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * 同一事务里占座、写报名单和参会人。应付为 0 时状态为已报名，不建订单。
 **/
@Service
public class ShopMeetingSignupServiceImpl implements ShopMeetingSignupService {

    @Resource
    private ShopMeetingMapper shopMeetingMapper;

    @Resource
    private ShopMeetingProductMapper shopMeetingProductMapper;

    @Resource
    private ShopMeetingSignupMapper shopMeetingSignupMapper;

    @Resource
    private ShopMeetingAttendeeMapper shopMeetingAttendeeMapper;

    @Resource
    private ShopMeetingHoldMapper shopMeetingHoldMapper;

    @Resource
    private ShopProductMapper shopProductMapper;

    @Resource
    private ShopProductSkuMapper shopProductSkuMapper;

    @Resource
    private MemberClientUserMapper memberClientUserMapper;

    @Resource
    private OrderApi orderApi;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ShopMeetingReserveResult reserve(ShopMeetingReserveCommand command) {
        if (command == null || command.getMeetingId() == null) {
            throw new CommonException("会议不存在");
        }
        ShopMeeting meeting = shopMeetingMapper.selectById(command.getMeetingId());
        if (meeting == null) {
            throw new CommonException("会议不存在");
        }
        if (!"ON".equals(meeting.getStatus())) {
            throw new CommonException("会议已下架");
        }
        MeetingSignupRules.assertWindow(new Date(), meeting.getSignupStart(), meeting.getSignupEnd(),
                meeting.getStartTime());
        MemberClientUser buyer = loadBuyer(command.getBuyerUserId());
        List<ShopMeetingReserveCommand.Attendee> inputs = command.getAttendees() == null
                ? List.of() : command.getAttendees();
        Map<Long, ShopMeetingProduct> bindings = bindings(meeting.getId());
        List<PreparedAttendee> prepared = new ArrayList<>();
        for (ShopMeetingReserveCommand.Attendee input : inputs) {
            prepared.add(prepare(meeting, buyer.getId(), bindings, input));
        }
        MeetingSignupRules.assertDistinct(prepared.stream().map(PreparedAttendee::memberId).toList());

        int affected = shopMeetingMapper.occupy(meeting.getId(), prepared.size());
        if (affected == 0) {
            throw new CommonException("报名人数已满");
        }

        BigDecimal payAmount = BigDecimal.ZERO;
        for (PreparedAttendee attendee : prepared) {
            if (attendee.price() != null) {
                payAmount = payAmount.add(attendee.price());
            }
        }
        payAmount = payAmount.setScale(2, RoundingMode.HALF_UP);
        boolean needPay = payAmount.signum() > 0;

        ShopMeetingSignup signup = new ShopMeetingSignup();
        signup.setSignupNo(signupNo());
        signup.setMeetingId(meeting.getId());
        signup.setBuyerUserId(buyer.getId());
        signup.setBuyerCid(buyer.getCid());
        signup.setBuyerName(MeetingSignupRules.memberName(buyer.getName(), buyer.getNickname()));
        signup.setStatus(needPay ? "PENDING_PAY" : "CONFIRMED");
        signup.setPayAmount(payAmount);
        signup.setAttendeeCount(prepared.size());
        // ql-order-app 不填 TENANT_ID；详情和我的报名按 tenant_id 过滤，会议未带租户时与订单一样用 '-1'
        signup.setTenantId(StrUtil.blankToDefault(meeting.getTenantId(), "-1"));
        shopMeetingSignupMapper.insert(signup);

        List<ShopMeetingReserveResult.Line> lines = new ArrayList<>();
        for (PreparedAttendee item : prepared) {
            ShopMeetingAttendee attendee = item.toEntity(signup.getId(), meeting.getId());
            attendee.setTenantId(signup.getTenantId());
            shopMeetingAttendeeMapper.insert(attendee);
            insertHold(meeting.getId(), item.memberId(), signup.getId(), attendee.getId());
            if (item.skuId() != null) {
                lines.add(item.toLine(attendee.getId()));
            }
        }

        ShopMeetingReserveResult result = new ShopMeetingReserveResult();
        result.setSignupId(signup.getId());
        result.setNeedPay(needPay);
        result.setPayAmount(payAmount);
        result.setLines(lines);
        return result;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void attachOrder(Long signupId, Long orderId, String orderNo, Map<Long, Long> attendeeIdToOrderProductId) {
        if (signupId == null) {
            throw new CommonException("报名不存在");
        }
        int updated = shopMeetingSignupMapper.update(null, new LambdaUpdateWrapper<ShopMeetingSignup>()
                .eq(ShopMeetingSignup::getId, signupId)
                .set(ShopMeetingSignup::getOrderId, orderId)
                .set(ShopMeetingSignup::getOrderNo, orderNo));
        if (updated == 0) {
            throw new CommonException("报名不存在");
        }
        if (attendeeIdToOrderProductId == null || attendeeIdToOrderProductId.isEmpty()) {
            return;
        }
        for (Map.Entry<Long, Long> entry : attendeeIdToOrderProductId.entrySet()) {
            if (entry.getKey() == null || entry.getValue() == null) {
                throw new CommonException("订单商品行不匹配");
            }
            int rows = shopMeetingAttendeeMapper.update(null, new LambdaUpdateWrapper<ShopMeetingAttendee>()
                    .eq(ShopMeetingAttendee::getId, entry.getKey())
                    .eq(ShopMeetingAttendee::getSignupId, signupId)
                    .set(ShopMeetingAttendee::getOrderProductId, entry.getValue()));
            if (rows == 0) {
                throw new CommonException("参会人不存在");
            }
        }
    }

    /**
     * 不加独立事务。支付成功入口会接住异常；若这里再开事务并抛出，外层事务会被标成只回滚，购史跟着回滚。
     */
    @Override
    public void confirmByOrderId(Long orderId) {
        if (orderId == null) {
            return;
        }
        List<ShopMeetingSignup> signups = shopMeetingSignupMapper.selectList(new LambdaQueryWrapper<ShopMeetingSignup>()
                .eq(ShopMeetingSignup::getOrderId, orderId));
        if (signups == null || signups.isEmpty()) {
            return;
        }
        for (ShopMeetingSignup signup : signups) {
            confirmSignup(signup);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void releaseByOrderId(Long orderId) {
        if (orderId == null) {
            return;
        }
        List<ShopMeetingSignup> signups = shopMeetingSignupMapper.selectList(new LambdaQueryWrapper<ShopMeetingSignup>()
                .eq(ShopMeetingSignup::getOrderId, orderId));
        if (signups == null || signups.isEmpty()) {
            return;
        }
        for (ShopMeetingSignup signup : signups) {
            releaseSignup(signup);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void releaseBySignupId(Long signupId) {
        if (signupId == null) {
            return;
        }
        ShopMeetingSignup signup = shopMeetingSignupMapper.selectById(signupId);
        if (signup == null) {
            return;
        }
        releaseSignup(signup);
    }

    @Override
    public boolean isMeetingOrder(Long orderId) {
        if (orderId == null) {
            return false;
        }
        Long count = shopMeetingSignupMapper.selectCount(new LambdaQueryWrapper<ShopMeetingSignup>()
                .eq(ShopMeetingSignup::getOrderId, orderId));
        return count != null && count > 0;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void releaseByRefund(Long orderId, List<Long> orderProductIds, boolean fullyRefunded) {
        if (orderId == null) {
            return;
        }
        List<ShopMeetingSignup> signups = shopMeetingSignupMapper.selectList(new LambdaQueryWrapper<ShopMeetingSignup>()
                .eq(ShopMeetingSignup::getOrderId, orderId));
        if (signups == null || signups.isEmpty()) {
            return;
        }
        for (ShopMeetingSignup signup : signups) {
            releaseRefundedAttendees(signup, orderProductIds, fullyRefunded);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void cancel(Long signupId) {
        if (signupId == null) {
            throw new CommonException("报名不存在");
        }
        ShopMeetingSignup signup = shopMeetingSignupMapper.selectById(signupId);
        if (signup == null) {
            throw new CommonException("报名不存在");
        }
        if ("PENDING_PAY".equals(signup.getStatus())) {
            if (signup.getOrderId() == null) {
                throw new CommonException("订单不存在");
            }
            orderApi.cancelOrder(signup.getOrderId());
            return;
        }
        if ("CONFIRMED".equals(signup.getStatus())) {
            if (signup.getOrderId() != null) {
                throw new CommonException("请先完成订单退款");
            }
            releaseBySignupId(signupId);
            return;
        }
        if ("CLOSED".equals(signup.getStatus())) {
            throw new CommonException("报名已关闭");
        }
        throw new CommonException("报名状态不可取消");
    }

    private void confirmSignup(ShopMeetingSignup signup) {
        String next = MeetingSignupStateRules.confirm(signup.getStatus());
        if (next.equals(signup.getStatus())) {
            return;
        }
        int updated = shopMeetingSignupMapper.update(null, new LambdaUpdateWrapper<ShopMeetingSignup>()
                .eq(ShopMeetingSignup::getId, signup.getId())
                .eq(ShopMeetingSignup::getStatus, "PENDING_PAY")
                .set(ShopMeetingSignup::getStatus, "CONFIRMED"));
        if (updated > 0) {
            return;
        }
        ShopMeetingSignup current = shopMeetingSignupMapper.selectById(signup.getId());
        if (current == null || "CONFIRMED".equals(current.getStatus())) {
            return;
        }
        MeetingSignupStateRules.confirm(current.getStatus());
        throw new CommonException("报名确认失败");
    }

    private void releaseSignup(ShopMeetingSignup signup) {
        if (signup.getId() == null) {
            return;
        }
        int deleted = shopMeetingHoldMapper.deleteBySignupId(signup.getId());
        int delta = MeetingSignupStateRules.releaseCount(signup.getStatus(), deleted);
        shopMeetingSignupMapper.update(null, new LambdaUpdateWrapper<ShopMeetingSignup>()
                .eq(ShopMeetingSignup::getId, signup.getId())
                .set(ShopMeetingSignup::getStatus, "CLOSED"));
        shopMeetingAttendeeMapper.update(null, new LambdaUpdateWrapper<ShopMeetingAttendee>()
                .eq(ShopMeetingAttendee::getSignupId, signup.getId())
                .set(ShopMeetingAttendee::getStatus, "RELEASED"));
        if (delta > 0 && signup.getMeetingId() != null) {
            shopMeetingMapper.releaseOccupied(signup.getMeetingId(), delta);
        }
    }

    private void releaseRefundedAttendees(ShopMeetingSignup signup, List<Long> orderProductIds, boolean fullyRefunded) {
        if (signup == null || signup.getId() == null) {
            return;
        }
        List<ShopMeetingAttendee> attendees = shopMeetingAttendeeMapper.selectList(new LambdaQueryWrapper<ShopMeetingAttendee>()
                .eq(ShopMeetingAttendee::getSignupId, signup.getId())
                .orderByAsc(ShopMeetingAttendee::getId));
        if (attendees == null || attendees.isEmpty()) {
            return;
        }
        List<MeetingRefundReleaseRules.Attendee> seats = new ArrayList<>();
        Map<Long, ShopMeetingAttendee> byId = new LinkedHashMap<>();
        for (ShopMeetingAttendee attendee : attendees) {
            if (attendee == null || attendee.getId() == null) {
                continue;
            }
            seats.add(new MeetingRefundReleaseRules.Attendee(attendee.getId(), attendee.getOrderProductId()));
            byId.put(attendee.getId(), attendee);
        }
        int delta = 0;
        for (Long attendeeId : MeetingRefundReleaseRules.attendeeIds(seats, orderProductIds, fullyRefunded)) {
            ShopMeetingAttendee attendee = byId.get(attendeeId);
            if (attendee == null || !"ACTIVE".equals(attendee.getStatus())) {
                continue;
            }
            int updated = shopMeetingAttendeeMapper.update(null, new LambdaUpdateWrapper<ShopMeetingAttendee>()
                    .eq(ShopMeetingAttendee::getId, attendeeId)
                    .eq(ShopMeetingAttendee::getStatus, "ACTIVE")
                    .set(ShopMeetingAttendee::getStatus, "RELEASED"));
            if (updated == 0) {
                continue;
            }
            attendee.setStatus("RELEASED");
            delta += shopMeetingHoldMapper.deleteByAttendeeId(attendeeId);
        }
        if (delta > 0 && signup.getMeetingId() != null) {
            shopMeetingMapper.releaseOccupied(signup.getMeetingId(), delta);
        }
        boolean allReleased = !byId.isEmpty()
                && byId.values().stream().allMatch(attendee -> "RELEASED".equals(attendee.getStatus()));
        if (allReleased) {
            shopMeetingSignupMapper.update(null, new LambdaUpdateWrapper<ShopMeetingSignup>()
                    .eq(ShopMeetingSignup::getId, signup.getId())
                    .set(ShopMeetingSignup::getStatus, "CLOSED"));
        }
    }

    @Override
    public ShopMeetingSignupDetailResult signupDetail(Long id, Long buyerUserId) {
        ShopMeetingSignup signup = ownedSignup(id, buyerUserId);
        ShopMeeting meeting = signup.getMeetingId() == null ? null : shopMeetingMapper.selectById(signup.getMeetingId());
        List<ShopMeetingAttendee> attendees = shopMeetingAttendeeMapper.selectList(new LambdaQueryWrapper<ShopMeetingAttendee>()
                .eq(ShopMeetingAttendee::getSignupId, signup.getId())
                .orderByAsc(ShopMeetingAttendee::getId));
        ShopMeetingSignupDetailResult result = new ShopMeetingSignupDetailResult();
        result.setId(signup.getId());
        result.setSignupNo(signup.getSignupNo());
        result.setStatus(signup.getStatus());
        result.setStatusText(statusText(signup.getStatus()));
        result.setPayAmount(signup.getPayAmount());
        result.setAttendeeCount(signup.getAttendeeCount());
        result.setCreateTime(signup.getCreateTime());
        result.setMeetingId(signup.getMeetingId());
        if (meeting != null) {
            result.setTitle(meeting.getTitle());
            result.setCoverUrl(meeting.getCoverUrl());
            result.setStartTime(meeting.getStartTime());
            result.setEndTime(meeting.getEndTime());
            result.setLocation(meeting.getLocation());
        }
        List<ShopMeetingSignupDetailResult.AttendeeItem> items = new ArrayList<>();
        if (attendees != null) {
            for (ShopMeetingAttendee attendee : attendees) {
                if (attendee != null) {
                    items.add(toAttendeeItem(attendee));
                }
            }
        }
        result.setAttendees(items);
        return result;
    }

    @Override
    public List<ShopMeetingSignupMineResult> mine(Long buyerUserId) {
        if (buyerUserId == null) {
            return List.of();
        }
        List<ShopMeetingSignup> signups = shopMeetingSignupMapper.selectList(new LambdaQueryWrapper<ShopMeetingSignup>()
                .eq(ShopMeetingSignup::getBuyerUserId, buyerUserId)
                .orderByDesc(ShopMeetingSignup::getCreateTime)
                .orderByDesc(ShopMeetingSignup::getId));
        Map<Long, ShopMeeting> meetings = new LinkedHashMap<>();
        List<Long> meetingIds = signups.stream().map(ShopMeetingSignup::getMeetingId).filter(Objects::nonNull).distinct().toList();
        if (!meetingIds.isEmpty()) {
            for (ShopMeeting meeting : shopMeetingMapper.selectBatchIds(meetingIds)) {
                meetings.put(meeting.getId(), meeting);
            }
        }
        List<Long> signupIds = signups.stream().map(ShopMeetingSignup::getId).filter(Objects::nonNull).distinct().toList();
        Map<Long, List<ShopMeetingAttendee>> attendeesBySignup = new LinkedHashMap<>();
        if (!signupIds.isEmpty()) {
            List<ShopMeetingAttendee> attendees = shopMeetingAttendeeMapper.selectList(new LambdaQueryWrapper<ShopMeetingAttendee>()
                    .in(ShopMeetingAttendee::getSignupId, signupIds)
                    .orderByAsc(ShopMeetingAttendee::getId));
            if (attendees != null) {
                for (ShopMeetingAttendee attendee : attendees) {
                    if (attendee == null || attendee.getSignupId() == null) {
                        continue;
                    }
                    attendeesBySignup.computeIfAbsent(attendee.getSignupId(), key -> new ArrayList<>()).add(attendee);
                }
            }
        }
        List<ShopMeetingSignupMineResult> results = new ArrayList<>();
        for (ShopMeetingSignup signup : signups) {
            ShopMeeting meeting = meetings.get(signup.getMeetingId());
            ShopMeetingSignupMineResult item = new ShopMeetingSignupMineResult();
            item.setId(signup.getId());
            item.setSignupNo(signup.getSignupNo());
            item.setMeetingId(signup.getMeetingId());
            item.setMeetingTitle(meeting == null ? "" : StrUtil.blankToDefault(meeting.getTitle(), ""));
            item.setStatus(signup.getStatus());
            item.setStatusText(statusText(signup.getStatus()));
            item.setPayAmount(signup.getPayAmount());
            item.setAttendeeCount(signup.getAttendeeCount());
            item.setCreateTime(signup.getCreateTime());
            List<ShopMeetingSignupDetailResult.AttendeeItem> people = new ArrayList<>();
            for (ShopMeetingAttendee attendee : attendeesBySignup.getOrDefault(signup.getId(), List.of())) {
                people.add(toAttendeeItem(attendee));
            }
            item.setAttendees(people);
            results.add(item);
        }
        return results;
    }

    private ShopMeetingSignupDetailResult.AttendeeItem toAttendeeItem(ShopMeetingAttendee attendee) {
        ShopMeetingSignupDetailResult.AttendeeItem item = new ShopMeetingSignupDetailResult.AttendeeItem();
        item.setMemberName(attendee.getMemberName());
        item.setUserCode(attendee.getUserCode());
        item.setPhone(attendee.getPhone());
        item.setGender(attendee.getGender());
        item.setProvinceName(attendee.getProvinceName());
        item.setCityName(attendee.getCityName());
        item.setDistrictName(attendee.getDistrictName());
        item.setProductName(attendee.getProductName());
        item.setSkuName(attendee.getSkuName());
        item.setPrice(attendee.getPrice());
        return item;
    }

    private PreparedAttendee prepare(ShopMeeting meeting, Long buyerUserId, Map<Long, ShopMeetingProduct> bindings,
                                     ShopMeetingReserveCommand.Attendee input) {
        String userCode = input == null ? null : input.getUserCode();
        MeetingMemberQuery query = MeetingSignupRules.memberQuery(userCode);
        int cid = query.cid();
        MemberClientUser user = memberClientUserMapper.selectByKeywordIgnoreTenant(String.valueOf(cid), cid, null);
        MeetingSignupRules.assertFoundCid(user == null ? null : user.getCid(), cid);
        MeetingSignupRules.assertEnabled(user.getUserStatus());
        String memberName = MeetingSignupRules.memberName(user.getName(), user.getNickname());
        String phone = StrUtil.trim(input.getPhone());
        MeetingSignupRules.assertPhone(phone);
        MeetingSignupRules.assertGender(input.getGender());
        MeetingSignupRules.assertRegion(input.getProvinceId(), input.getCityId(), input.getDistrictId());
        PackageSnapshot pack = resolvePackage(meeting, buyerUserId, input.getSkuId(), bindings);
        return new PreparedAttendee(
                user.getId(),
                user.getCid(),
                memberName,
                phone,
                input.getGender(),
                regionId(input.getProvinceId()),
                regionId(input.getCityId()),
                regionId(input.getDistrictId()),
                StrUtil.blankToDefault(input.getProvinceName(), ""),
                StrUtil.blankToDefault(input.getCityName(), ""),
                StrUtil.blankToDefault(input.getDistrictName(), ""),
                pack);
    }

    private PackageSnapshot resolvePackage(ShopMeeting meeting, Long buyerUserId, Long skuId,
                                           Map<Long, ShopMeetingProduct> bindings) {
        MeetingSignupRules.assertSku(meeting.getProductRequired(), skuId);
        if (skuId == null) {
            return null;
        }
        ShopMeetingProduct binding = bindings.get(skuId);
        if (binding == null || binding.getProductId() == null) {
            throw new CommonException("套餐已下架");
        }
        ShopProduct product = shopProductMapper.selectById(binding.getProductId());
        ShopProductSku sku = shopProductSkuMapper.selectById(skuId);
        if (!sellable(product, sku, binding.getProductId())) {
            throw new CommonException("套餐已下架");
        }
        BigDecimal price = orderApi.resolveUnitPrice(buyerUserId, product.getId(), sku.getId());
        return new PackageSnapshot(
                product.getId(),
                sku.getId(),
                StrUtil.blankToDefault(product.getProductName(), ""),
                StrUtil.blankToDefault(sku.getSpecDesc(), StrUtil.blankToDefault(sku.getSkuCode(), "")),
                price == null ? BigDecimal.ZERO : price);
    }

    private Map<Long, ShopMeetingProduct> bindings(Long meetingId) {
        List<ShopMeetingProduct> rows = shopMeetingProductMapper.selectList(new LambdaQueryWrapper<ShopMeetingProduct>()
                .eq(ShopMeetingProduct::getMeetingId, meetingId)
                .orderByAsc(ShopMeetingProduct::getSortCode)
                .orderByAsc(ShopMeetingProduct::getId));
        Map<Long, ShopMeetingProduct> bindings = new LinkedHashMap<>();
        for (ShopMeetingProduct row : rows) {
            if (row.getSkuId() != null) {
                bindings.putIfAbsent(row.getSkuId(), row);
            }
        }
        return bindings;
    }

    private MemberClientUser loadBuyer(Long buyerUserId) {
        if (buyerUserId == null) {
            throw new CommonException("报名人不存在");
        }
        List<MemberClientUser> users = memberClientUserMapper.selectBriefByIds(List.of(buyerUserId));
        MemberClientUser buyer = users == null || users.isEmpty() ? null : users.get(0);
        if (buyer == null || buyer.getId() == null || buyer.getCid() == null) {
            throw new CommonException("报名人不存在");
        }
        return buyer;
    }

    private void insertHold(Long meetingId, Long memberId, Long signupId, Long attendeeId) {
        ShopMeetingHold hold = new ShopMeetingHold();
        hold.setId(IdWorker.getId());
        hold.setMeetingId(meetingId);
        hold.setMemberId(memberId);
        hold.setSignupId(signupId);
        hold.setAttendeeId(attendeeId);
        hold.setCreateTime(new Date());
        try {
            shopMeetingHoldMapper.insertHold(hold);
        } catch (RuntimeException ex) {
            if (duplicateHold(ex)) {
                throw new CommonException("该会员已报名这场会议");
            }
            throw ex;
        }
    }

    private ShopMeetingSignup ownedSignup(Long id, Long buyerUserId) {
        if (id == null || buyerUserId == null) {
            throw new CommonException("报名不存在");
        }
        ShopMeetingSignup signup = shopMeetingSignupMapper.selectById(id);
        if (signup == null || !buyerUserId.equals(signup.getBuyerUserId())) {
            throw new CommonException("报名不存在");
        }
        return signup;
    }

    private static boolean duplicateHold(Throwable ex) {
        for (Throwable current = ex; current != null; current = current.getCause()) {
            if (current instanceof DuplicateKeyException) {
                return true;
            }
            String message = current.getMessage();
            if (message != null && (message.contains("Duplicate entry") || message.contains("uk_meeting_member"))) {
                return true;
            }
        }
        return false;
    }

    private static boolean sellable(ShopProduct product, ShopProductSku sku, Long productId) {
        if (product == null || sku == null || !productId.equals(sku.getProductId())) {
            return false;
        }
        if (!ShopProductFormHelper.isVirtual(product) || !"ON".equals(product.getStatus())) {
            return false;
        }
        return StrUtil.equalsAnyIgnoreCase(sku.getStatus(), "ENABLE", "ON");
    }

    private static Long regionId(String raw) {
        try {
            return Long.valueOf(raw.trim());
        } catch (RuntimeException ex) {
            throw new CommonException("请选择省市区");
        }
    }

    private static String signupNo() {
        String suffix = OrderNoGenerator.generate();
        if (StrUtil.isBlank(suffix)) {
            throw new CommonException("报名编号生成失败");
        }
        return "BM" + suffix;
    }

    static String statusText(String status) {
        if ("CONFIRMED".equals(status)) {
            return "已报名";
        }
        if ("PENDING_PAY".equals(status)) {
            return "待支付";
        }
        if ("CLOSED".equals(status)) {
            return "已关闭";
        }
        return StrUtil.blankToDefault(status, "");
    }

    private record PackageSnapshot(Long productId, Long skuId, String productName, String skuName, BigDecimal price) {
    }

    private record PreparedAttendee(
            Long memberId,
            Integer userCode,
            String memberName,
            String phone,
            String gender,
            Long provinceId,
            Long cityId,
            Long districtId,
            String provinceName,
            String cityName,
            String districtName,
            PackageSnapshot pack) {

        private Long skuId() {
            return pack == null ? null : pack.skuId();
        }

        private BigDecimal price() {
            return pack == null ? null : pack.price();
        }

        private ShopMeetingAttendee toEntity(Long signupId, Long meetingId) {
            ShopMeetingAttendee attendee = new ShopMeetingAttendee();
            attendee.setSignupId(signupId);
            attendee.setMeetingId(meetingId);
            attendee.setMemberId(memberId);
            attendee.setUserCode(userCode);
            attendee.setMemberName(memberName);
            attendee.setPhone(phone);
            attendee.setGender(gender);
            attendee.setProvinceId(provinceId);
            attendee.setCityId(cityId);
            attendee.setDistrictId(districtId);
            attendee.setProvinceName(provinceName);
            attendee.setCityName(cityName);
            attendee.setDistrictName(districtName);
            if (pack != null) {
                attendee.setProductId(pack.productId());
                attendee.setSkuId(pack.skuId());
                attendee.setProductName(pack.productName());
                attendee.setSkuName(pack.skuName());
                attendee.setPrice(pack.price());
            }
            attendee.setStatus("ACTIVE");
            return attendee;
        }

        private ShopMeetingReserveResult.Line toLine(Long attendeeId) {
            ShopMeetingReserveResult.Line line = new ShopMeetingReserveResult.Line();
            line.setAttendeeId(attendeeId);
            line.setMemberId(memberId);
            line.setProductId(pack.productId());
            line.setSkuId(pack.skuId());
            line.setProductName(pack.productName());
            line.setSkuName(pack.skuName());
            line.setPrice(pack.price());
            return line;
        }
    }
}
