/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.marketing.modular.group.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import vip.ql.common.pojo.CommonEntity;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/**
 * 拼团活动实体
 **/
@Getter
@Setter
@TableName("marketing_group_activity")
public class MarketingGroupActivity extends CommonEntity {

    @TableId
    @Schema(description = "主键")
    private Long id;

    @Schema(description = "租户ID")
    private String tenantId;

    @Schema(description = "商品来源 SHOP/INDEPENDENT")
    private String productSource;

    @Schema(description = "商城商品ID")
    private Long shopProductId;

    @Schema(description = "拼团名称")
    private String groupName;

    @Schema(description = "拼团简介")
    private String groupIntro;

    @Schema(description = "单位")
    private String unit;

    @Schema(description = "主图")
    private String mainImage;

    @Schema(description = "轮播图")
    private String sliderImages;

    @Schema(description = "商品详情")
    private String description;

    @Schema(description = "活动开始")
    private Date activityStartTime;

    @Schema(description = "活动结束")
    private Date activityEndTime;

    @Schema(description = "拼团时效小时")
    private Integer groupTimeLimit;

    @Schema(description = "拼团人数")
    private Integer groupPeopleNum;

    @Schema(description = "总购买数量限制")
    private Integer totalBuyLimit;

    @Schema(description = "单次购买数量限制")
    private Integer singleBuyLimit;

    @Schema(description = "虚拟补齐人数")
    private Integer virtualFillNum;

    @Schema(description = "虚拟成团比例")
    private Integer virtualFillRate;

    @Schema(description = "配送方式")
    private String deliveryMode;

    @Schema(description = "日常售价")
    private BigDecimal regularPrice;

    @Schema(description = "拼团价")
    private BigDecimal groupPrice;

    @Schema(description = "限量")
    private Integer totalLimit;

    @Schema(description = "限量剩余")
    private Integer remainLimit;

    @Schema(description = "参与人数")
    private Integer participantCount;

    @Schema(description = "成团数量")
    private Integer successGroupCount;

    @Schema(description = "上架状态")
    private String listingStatus;

    @Schema(description = "排序")
    private Integer sortCode;

    @TableField(exist = false)
    @Schema(description = "活动状态")
    private String activityStatus;

    @TableField(exist = false)
    @Schema(description = "轮播图列表")
    private List<String> sliderImageList;

    @TableField(exist = false)
    @Schema(description = "配送方式列表")
    private List<String> deliveryModeList;

    @TableField(exist = false)
    @Schema(description = "规格列表")
    private List<MarketingGroupSku> skuList;
}
