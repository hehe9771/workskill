/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.marketing.modular.seckill.controller;

import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import vip.ql.auth.core.annotation.SaClientCheckLogin;
import vip.ql.auth.core.util.StpClientUtil;
import vip.ql.common.pojo.CommonResult;
import vip.ql.marketing.modular.seckill.param.MarketingSeckillClientCreateOrderParam;
import vip.ql.marketing.modular.seckill.param.MarketingSeckillClientProductPageParam;
import vip.ql.marketing.modular.seckill.param.MarketingSeckillHomeZoneParam;
import vip.ql.marketing.modular.seckill.param.MarketingSeckillIdParam;
import vip.ql.marketing.modular.seckill.result.MarketingSeckillHomeZoneResult;
import vip.ql.marketing.modular.seckill.result.MarketingSeckillProductClientResult;
import vip.ql.marketing.modular.seckill.result.MarketingSeckillTimeSlotClientResult;
import vip.ql.marketing.modular.seckill.service.MarketingSeckillClientService;
import vip.ql.member.modular.user.entity.MemberClientUser;
import vip.ql.member.modular.user.mapper.MemberClientUserMapper;
import vip.ql.order.modular.client.result.ShopOrderClientCreateResult;
import vip.ql.order.modular.client.result.ShopOrderClientPreviewResult;

import java.util.List;

/**
 * C端秒杀控制器
 *
 * @author lyq
 **/
@Tag(name = "C端秒杀控制器")
@RestController
@Validated
public class MarketingSeckillClientController {

    @Resource
    private MarketingSeckillClientService marketingSeckillClientService;

    @Resource
    private MemberClientUserMapper memberClientUserMapper;

    @Operation(summary = "C端秒杀时段列表")
    @GetMapping("/marketing/seckill/client/timeSlotList")
    public CommonResult<List<MarketingSeckillTimeSlotClientResult>> timeSlotList() {
        return CommonResult.data(marketingSeckillClientService.timeSlotList());
    }

    @Operation(summary = "C端首页秒杀专区")
    @GetMapping("/marketing/seckill/client/homeZone")
    public CommonResult<MarketingSeckillHomeZoneResult> homeZone(
            @Valid MarketingSeckillHomeZoneParam param) {
        return CommonResult.data(marketingSeckillClientService.homeZone(param));
    }

    @Operation(summary = "C端秒杀商品分页")
    @GetMapping("/marketing/seckill/client/productPage")
    public CommonResult<Page<MarketingSeckillProductClientResult>> productPage(MarketingSeckillClientProductPageParam param) {
        return CommonResult.data(marketingSeckillClientService.productPage(param));
    }

    @Operation(summary = "C端秒杀商品详情")
    @GetMapping("/marketing/seckill/client/productDetail")
    public CommonResult<MarketingSeckillProductClientResult> productDetail(@Valid MarketingSeckillIdParam param) {
        return CommonResult.data(marketingSeckillClientService.productDetail(param.getId()));
    }

    @Operation(summary = "C端秒杀下单预览")
    @SaClientCheckLogin
    @PostMapping("/marketing/seckill/client/previewOrder")
    public CommonResult<ShopOrderClientPreviewResult> previewOrder(@RequestBody @Valid MarketingSeckillClientCreateOrderParam param) {
        Long userId = Long.valueOf(StpClientUtil.getLoginIdAsString());
        return CommonResult.data(marketingSeckillClientService.previewOrder(userId, param));
    }

    @Operation(summary = "C端秒杀下单")
    @SaClientCheckLogin
    @PostMapping("/marketing/seckill/client/createOrder")
    public CommonResult<ShopOrderClientCreateResult> createOrder(@RequestBody @Valid MarketingSeckillClientCreateOrderParam param) {
        Long userId = Long.valueOf(StpClientUtil.getLoginIdAsString());
        return CommonResult.data(marketingSeckillClientService.createOrder(userId, resolveUserName(userId), param));
    }

    private String resolveUserName(Long userId) {
        MemberClientUser user = memberClientUserMapper.selectById(userId);
        return user != null ? ObjectUtil.defaultIfBlank(user.getName(), user.getAccount()) : String.valueOf(userId);
    }
}
