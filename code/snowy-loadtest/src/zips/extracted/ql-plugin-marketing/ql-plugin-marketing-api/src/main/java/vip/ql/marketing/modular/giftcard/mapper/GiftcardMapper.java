/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.marketing.modular.giftcard.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;
import vip.ql.marketing.modular.giftcard.entity.MarketingGiftcard;

/**
 * 礼品卡Mapper
 **/
public interface GiftcardMapper extends BaseMapper<MarketingGiftcard> {

    @Update("UPDATE marketing_giftcard "
            + "SET used_count = COALESCE(used_count, 0) + 1, update_time = NOW() "
            + "WHERE id = #{giftcardId} AND delete_flag = 'NOT_DELETE'")
    int incrementUsedCount(@Param("giftcardId") Long giftcardId);
}
