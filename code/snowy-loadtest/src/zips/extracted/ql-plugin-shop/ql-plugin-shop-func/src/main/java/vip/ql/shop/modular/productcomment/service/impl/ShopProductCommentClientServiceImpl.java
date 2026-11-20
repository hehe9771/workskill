/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.shop.modular.productcomment.service.impl;

import cn.hutool.core.io.FileTypeUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import jakarta.annotation.Resource;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import vip.ql.common.exception.CommonException;
import vip.ql.common.page.CommonPageRequest;
import vip.ql.order.modular.manage.entity.ShopOrder;
import vip.ql.order.modular.manage.entity.ShopOrderProduct;
import vip.ql.order.api.OrderApi;
import vip.ql.shop.modular.product.mapper.ShopProductMapper;
import vip.ql.shop.modular.productcomment.entity.ShopProductComment;
import vip.ql.shop.modular.productcomment.mapper.ShopProductCommentMapper;
import vip.ql.shop.modular.productcomment.param.ShopProductCommentClientAddParam;
import vip.ql.shop.modular.productcomment.param.ShopProductCommentClientPageParam;
import vip.ql.shop.modular.productcomment.result.ShopProductCommentClientResult;
import vip.ql.shop.modular.productcomment.service.ShopProductCommentClientService;
import vip.ql.shop.modular.productcomment.support.ShopProductCommentImageUploadSupport;

import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Set;

/**
 * 商城商品评价C 端服务实现
 *
 * @author lyq
 */
@Service
public class ShopProductCommentClientServiceImpl implements ShopProductCommentClientService {

    private static final long MAX_IMAGE_SIZE = 5L * 1024 * 1024;
    private static final String COMMENT_STATUS_SHOW = "SHOW";
    private static final String ORDER_STATUS_COMPLETED = "40";
    private static final Set<String> ALLOWED_IMAGE_TYPES = Set.of("jpg", "png", "gif", "webp");

    @Resource
    private ShopProductCommentMapper shopProductCommentMapper;

    @Resource
    private OrderApi orderApi;

    @Resource
    private ShopProductMapper shopProductMapper;

    @Resource
    private ShopProductCommentImageUploadSupport imageUploadSupport;

    /** C 端只出已展示评价。 */
    @Override
    public Page<ShopProductCommentClientResult> page(ShopProductCommentClientPageParam param) {
        Page<ShopProductComment> source = shopProductCommentMapper.selectPage(
                CommonPageRequest.defaultPage(),
                new LambdaQueryWrapper<ShopProductComment>()
                        .eq(ShopProductComment::getProductId, param.getProductId())
                        .eq(ShopProductComment::getStatus, COMMENT_STATUS_SHOW)
                        .orderByDesc(ShopProductComment::getCreateTime));
        Page<ShopProductCommentClientResult> result = new Page<>(source.getCurrent(), source.getSize(), source.getTotal());
        result.setRecords(source.getRecords().stream().map(this::toResult).toList());
        return result;
    }

    /** 评价图先按 Content-Type 再按文件头校验，防止改后缀绕过。 */
    @Override
    public String uploadImage(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new CommonException("图片文件不能为空");
        }
        if (file.getSize() > MAX_IMAGE_SIZE) {
            throw new CommonException("单张图片不能超过5MB");
        }
        String contentType = file.getContentType();
        if (StrUtil.isBlank(contentType) || !contentType.toLowerCase().startsWith("image/")) {
            throw new CommonException("仅支持图片文件");
        }
        try (InputStream inputStream = file.getInputStream()) {
            String detectedType = FileTypeUtil.getType(inputStream);
            if (!ALLOWED_IMAGE_TYPES.contains(StrUtil.blankToDefault(detectedType, "").toLowerCase())) {
                throw new CommonException("仅支持JPG、PNG、GIF或WEBP图片");
            }
        } catch (IOException e) {
            throw new CommonException("图片文件读取失败");
        }
        return imageUploadSupport.uploadReturnUrl(file);
    }

    /**
     * 确认收货后才能评；同订单同 SKU 唯一，插库撞 UK 当已评。
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public void add(Long userId, ShopProductCommentClientAddParam param) {
        ShopOrder order = orderApi.requireById(param.getOrderId());
        if (!userId.equals(order.getUserId())) {
            throw new CommonException("无权评价该订单");
        }
        if (!ORDER_STATUS_COMPLETED.equals(order.getOrderStatus()) || order.getReceiptTime() == null) {
            throw new CommonException("订单确认收货后才能评价");
        }
        boolean orderHasProduct = orderApi.listProductsByOrderId(order.getId()).stream()
                .anyMatch(p -> param.getProductId().equals(p.getProductId())
                        && Objects.equals(param.getSkuId(), p.getSkuId()));
        if (!orderHasProduct) {
            throw new CommonException("评价商品不属于该订单");
        }
        Long existingCount = shopProductCommentMapper.selectCount(new LambdaQueryWrapper<ShopProductComment>()
                .eq(ShopProductComment::getOrderId, order.getId())
                .eq(ShopProductComment::getUserId, userId)
                .eq(ShopProductComment::getProductId, param.getProductId())
                .eq(ShopProductComment::getSkuId, param.getSkuId()));
        if (existingCount != null && existingCount > 0) {
            throw new CommonException("该商品已经评价");
        }

        ShopProductComment comment = new ShopProductComment();
        comment.setOrderId(order.getId());
        comment.setUserId(userId);
        comment.setProductId(param.getProductId());
        comment.setSkuId(param.getSkuId());
        comment.setProductScore(param.getProductScore());
        comment.setLogisticsScore(param.getLogisticsScore());
        comment.setServiceScore(param.getServiceScore());
        comment.setContent(param.getContent().trim());
        comment.setImages(JSONUtil.toJsonStr(param.getImages() == null ? List.of() : param.getImages()));
        comment.setAnonymousFlag(Boolean.TRUE.equals(param.getAnonymous()) ? "Y" : "N");
        comment.setIsVirtual("N");
        comment.setLikeCount(0);
        comment.setStatus(COMMENT_STATUS_SHOW);
        try {
            shopProductCommentMapper.insert(comment);
        } catch (DuplicateKeyException e) {
            // 并发双提交：UK 兜底
            throw new CommonException("该商品已经评价");
        }
        shopProductMapper.refreshCommentStats(param.getProductId());
    }

    private ShopProductCommentClientResult toResult(ShopProductComment comment) {
        ShopProductCommentClientResult result = new ShopProductCommentClientResult();
        result.setId(comment.getId());
        result.setProductId(comment.getProductId());
        result.setSkuId(comment.getSkuId());
        result.setProductScore(comment.getProductScore());
        result.setLogisticsScore(comment.getLogisticsScore());
        result.setServiceScore(comment.getServiceScore());
        result.setContent(comment.getContent());
        result.setImages(parseImages(comment.getImages()));
        result.setLikeCount(comment.getLikeCount());
        result.setReplyContent(comment.getReplyContent());
        result.setReplyTime(comment.getReplyTime());
        result.setStatus(comment.getStatus());
        result.setCreateTime(comment.getCreateTime());
        return result;
    }

    /** 新数据是 JSON 数组（字符串或带 url 的对象）；旧数据可能是逗号分隔。 */
    private List<String> parseImages(String images) {
        if (StrUtil.isBlank(images)) {
            return List.of();
        }
        String trimmed = images.trim();
        if (JSONUtil.isTypeJSONArray(trimmed)) {
            List<String> result = new ArrayList<>();
            for (Object item : JSONUtil.parseArray(trimmed)) {
                collectImage(result, item);
            }
            return result;
        }
        List<String> result = new ArrayList<>();
        for (String image : trimmed.split(",")) {
            if (StrUtil.isNotBlank(image)) {
                result.add(image.trim());
            }
        }
        return result;
    }

    private void collectImage(List<String> result, Object item) {
        if (item instanceof CharSequence text) {
            if (StrUtil.isNotBlank(text)) {
                result.add(text.toString().trim());
            }
            return;
        }
        if (item instanceof JSONObject obj) {
            String url = StrUtil.blankToDefault(obj.getStr("url"), obj.getStr("src"));
            if (StrUtil.isNotBlank(url)) {
                result.add(url.trim());
            }
        }
    }
}
