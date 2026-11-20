/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.shop.modular.meeting.service.impl;

import cn.hutool.core.collection.CollStreamUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vip.ql.auth.core.util.StpLoginUserUtil;
import vip.ql.common.enums.CommonSortOrderEnum;
import vip.ql.common.exception.CommonException;
import vip.ql.common.page.CommonPageRequest;
import vip.ql.shop.modular.meeting.MeetingSignupRules;
import vip.ql.shop.modular.meeting.entity.ShopMeeting;
import vip.ql.shop.modular.meeting.entity.ShopMeetingProduct;
import vip.ql.shop.modular.meeting.mapper.ShopMeetingMapper;
import vip.ql.shop.modular.meeting.mapper.ShopMeetingProductMapper;
import vip.ql.shop.modular.meeting.param.ShopMeetingAddParam;
import vip.ql.shop.modular.meeting.param.ShopMeetingEditParam;
import vip.ql.shop.modular.meeting.param.ShopMeetingIdParam;
import vip.ql.shop.modular.meeting.param.ShopMeetingPageParam;
import vip.ql.shop.modular.meeting.param.ShopMeetingProductItemParam;
import vip.ql.shop.modular.meeting.service.ShopMeetingService;
import vip.ql.shop.modular.product.entity.ShopProduct;
import vip.ql.shop.modular.product.mapper.ShopProductMapper;
import vip.ql.shop.modular.product.util.ShopProductFormHelper;
import vip.ql.shop.modular.productsku.entity.ShopProductSku;
import vip.ql.shop.modular.productsku.mapper.ShopProductSkuMapper;

import java.io.Serializable;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * 培训会议后台服务实现
 **/
@Service
public class ShopMeetingServiceImpl extends ServiceImpl<ShopMeetingMapper, ShopMeeting> implements ShopMeetingService {

    @Resource
    private ShopMeetingProductMapper shopMeetingProductMapper;

    @Resource
    private ShopProductMapper shopProductMapper;

    @Resource
    private ShopProductSkuMapper shopProductSkuMapper;

    @Override
    public Page<ShopMeeting> page(ShopMeetingPageParam pageParam) {
        QueryWrapper<ShopMeeting> queryWrapper = new QueryWrapper<ShopMeeting>().checkSqlInjection();
        if (ObjectUtil.isNotEmpty(pageParam.getTitle())) {
            queryWrapper.lambda().like(ShopMeeting::getTitle, pageParam.getTitle());
        }
        if (ObjectUtil.isNotEmpty(pageParam.getSearchKey())) {
            queryWrapper.lambda().like(ShopMeeting::getTitle, pageParam.getSearchKey());
        }
        if (ObjectUtil.isNotEmpty(pageParam.getStatus())) {
            queryWrapper.lambda().eq(ShopMeeting::getStatus, pageParam.getStatus());
        }
        if (ObjectUtil.isAllNotEmpty(pageParam.getSortField(), pageParam.getSortOrder())) {
            CommonSortOrderEnum.validate(pageParam.getSortOrder());
            queryWrapper.orderBy(true, pageParam.getSortOrder().equals(CommonSortOrderEnum.ASC.getValue()),
                    StrUtil.toUnderlineCase(pageParam.getSortField()));
        } else {
            queryWrapper.lambda().orderByDesc(ShopMeeting::getCreateTime);
        }
        List<String> loginUserDataScope = StpLoginUserUtil.getLoginUserDataScope();
        if (loginUserDataScope != null && loginUserDataScope.isEmpty()) {
            return new Page<>();
        }
        return this.page(CommonPageRequest.defaultPage(), queryWrapper);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void add(ShopMeetingAddParam addParam) {
        assertWritable("增加");
        String productRequired = requireYesNo(addParam.getProductRequired());
        Integer capacity = MeetingSignupRules.capacity(addParam.getCapacity());
        MeetingSignupRules.assertSchedule(addParam.getStartTime(), addParam.getEndTime(),
                addParam.getSignupStart(), addParam.getSignupEnd());
        ShopMeeting meeting = new ShopMeeting();
        meeting.setTitle(addParam.getTitle());
        meeting.setCoverUrl(addParam.getCoverUrl());
        meeting.setStartTime(addParam.getStartTime());
        meeting.setEndTime(addParam.getEndTime());
        meeting.setLocation(addParam.getLocation());
        meeting.setContent(addParam.getContent());
        meeting.setProductRequired(productRequired);
        meeting.setCapacity(capacity);
        meeting.setOccupiedCount(0);
        meeting.setSignupStart(addParam.getSignupStart());
        meeting.setSignupEnd(addParam.getSignupEnd());
        meeting.setStatus("OFF");
        this.save(meeting);
        replaceProducts(meeting.getId(), meeting.getTenantId(), addParam.getProductList());
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void edit(ShopMeetingEditParam editParam) {
        assertWritable("编辑");
        ShopMeeting meeting = this.queryEntity(editParam.getId());
        if (isStatusOnly(editParam)) {
            meeting.setStatus(requireStatus(editParam.getStatus()));
            this.updateById(meeting);
            return;
        }
        if (StrUtil.hasBlank(editParam.getTitle(), editParam.getCoverUrl(), editParam.getLocation(),
                editParam.getProductRequired())) {
            throw new CommonException("标题、介绍图、地点和是否必须选套餐不能为空");
        }
        String productRequired = requireYesNo(editParam.getProductRequired());
        String status = requireStatus(editParam.getStatus());
        Integer capacity = MeetingSignupRules.capacity(editParam.getCapacity());
        int occupied = currentOccupiedCount(meeting.getId());
        if (capacity != null && capacity < occupied) {
            throw new CommonException("人数上限不能小于已占用人数");
        }
        MeetingSignupRules.assertSchedule(editParam.getStartTime(), editParam.getEndTime(),
                editParam.getSignupStart(), editParam.getSignupEnd());
        meeting.setTitle(editParam.getTitle());
        meeting.setCoverUrl(editParam.getCoverUrl());
        meeting.setStartTime(editParam.getStartTime());
        meeting.setEndTime(editParam.getEndTime());
        meeting.setLocation(editParam.getLocation());
        meeting.setContent(editParam.getContent());
        meeting.setProductRequired(productRequired);
        meeting.setCapacity(capacity);
        meeting.setSignupStart(editParam.getSignupStart());
        meeting.setSignupEnd(editParam.getSignupEnd());
        meeting.setStatus(status);
        this.updateById(meeting);
        if (editParam.getProductList() != null) {
            replaceProducts(meeting.getId(), meeting.getTenantId(), editParam.getProductList());
        }
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void delete(List<ShopMeetingIdParam> idParamList) {
        assertWritable("删除");
        List<Long> ids = CollStreamUtil.toList(idParamList, ShopMeetingIdParam::getId);
        for (Long id : ids) {
            if (id != null && this.baseMapper.countBlockingSignup(id) > 0) {
                throw new CommonException("已有报名，不能删除");
            }
        }
        if (CollUtil.isNotEmpty(ids)) {
            shopMeetingProductMapper.delete(new LambdaQueryWrapper<ShopMeetingProduct>()
                    .in(ShopMeetingProduct::getMeetingId, ids));
            this.removeByIds(ids);
        }
    }

    @Override
    public ShopMeeting detail(ShopMeetingIdParam idParam) {
        ShopMeeting meeting = this.queryEntity(idParam.getId());
        meeting.setProductList(listProducts(meeting.getId()));
        return meeting;
    }

    @Override
    public ShopMeeting queryEntity(Serializable id) {
        ShopMeeting meeting = this.getById(id);
        if (ObjectUtil.isEmpty(meeting)) {
            throw new CommonException("会议不存在，id值为：{}", id);
        }
        return meeting;
    }

    private List<ShopMeetingProduct> listProducts(Long meetingId) {
        return shopMeetingProductMapper.selectList(new LambdaQueryWrapper<ShopMeetingProduct>()
                .eq(ShopMeetingProduct::getMeetingId, meetingId)
                .orderByAsc(ShopMeetingProduct::getSortCode)
                .orderByAsc(ShopMeetingProduct::getId));
    }

    private void replaceProducts(Long meetingId, String tenantId, List<ShopMeetingProductItemParam> items) {
        shopMeetingProductMapper.delete(new LambdaQueryWrapper<ShopMeetingProduct>()
                .eq(ShopMeetingProduct::getMeetingId, meetingId));
        if (CollUtil.isEmpty(items)) {
            return;
        }
        Set<Long> skuIds = new HashSet<>();
        for (ShopMeetingProductItemParam item : items) {
            if (item == null || item.getProductId() == null || item.getSkuId() == null) {
                throw new CommonException("绑定规格不能为空");
            }
            if (!skuIds.add(item.getSkuId())) {
                throw new CommonException("同一会议不能重复绑定同一规格");
            }
            ShopProductSku sku = shopProductSkuMapper.selectById(item.getSkuId());
            if (sku == null) {
                throw new CommonException("规格不存在");
            }
            if (!item.getProductId().equals(sku.getProductId())) {
                throw new CommonException("规格不属于该商品");
            }
            ShopProduct product = shopProductMapper.selectById(item.getProductId());
            if (product == null || !ShopProductFormHelper.isVirtual(product)) {
                throw new CommonException("只能绑定虚拟商品");
            }
            if (!"ON".equals(product.getStatus())) {
                throw new CommonException("商品未上架");
            }
            if (!StrUtil.equalsAnyIgnoreCase(sku.getStatus(), "ENABLE", "ON")) {
                throw new CommonException("规格未启用");
            }
            ShopMeetingProduct row = new ShopMeetingProduct();
            row.setTenantId(tenantId);
            row.setMeetingId(meetingId);
            row.setProductId(product.getId());
            row.setSkuId(sku.getId());
            row.setSortCode(item.getSortCode() == null ? 0 : item.getSortCode());
            shopMeetingProductMapper.insert(row);
        }
    }

    /** 编辑校验人数上限时重读占用人数，不用方法开头加载的那一行。 */
    private int currentOccupiedCount(Long meetingId) {
        ShopMeeting current = this.getOne(new LambdaQueryWrapper<ShopMeeting>()
                .select(ShopMeeting::getOccupiedCount)
                .eq(ShopMeeting::getId, meetingId)
                .last("FOR UPDATE"), false);
        if (current == null || current.getOccupiedCount() == null) {
            return 0;
        }
        return current.getOccupiedCount();
    }

    /** 列表上架、下架只提交 id 和 status，不能把其它字段写成空，也不能动已占用人数。 */
    private static boolean isStatusOnly(ShopMeetingEditParam param) {
        return StrUtil.isNotBlank(param.getStatus())
                && StrUtil.isAllBlank(param.getTitle(), param.getCoverUrl(), param.getLocation(),
                        param.getContent(), param.getProductRequired())
                && param.getStartTime() == null
                && param.getEndTime() == null
                && param.getCapacity() == null
                && param.getSignupStart() == null
                && param.getSignupEnd() == null
                && param.getProductList() == null;
    }

    private static String requireYesNo(String value) {
        if (!"Y".equals(value) && !"N".equals(value)) {
            throw new CommonException("是否必须选套餐只能是Y或N");
        }
        return value;
    }

    private static String requireStatus(String status) {
        if (!"ON".equals(status) && !"OFF".equals(status)) {
            throw new CommonException("上架状态只能是ON或OFF");
        }
        return status;
    }

    private static void assertWritable(String action) {
        List<String> loginUserDataScope = StpLoginUserUtil.getLoginUserDataScope();
        if (loginUserDataScope != null && loginUserDataScope.isEmpty()) {
            throw new CommonException("您没有权限{}会议", action);
        }
    }
}
