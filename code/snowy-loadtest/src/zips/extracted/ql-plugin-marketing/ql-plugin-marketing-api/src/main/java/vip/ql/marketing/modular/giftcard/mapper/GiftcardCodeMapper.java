/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.marketing.modular.giftcard.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;
import vip.ql.marketing.modular.giftcard.entity.MarketingGiftcardCode;

import java.util.Date;

/**
 * 礼品卡卡密Mapper
 **/
public interface GiftcardCodeMapper extends BaseMapper<MarketingGiftcardCode> {

    /**
     * 仅未兑换的已分配卡密可被一个事务抢占。
     */
    @Update("UPDATE marketing_giftcard_code "
            + "SET code_status = 'USED', user_id = #{userId}, active_time = #{activeTime}, update_time = NOW() "
            + "WHERE id = #{codeId} AND code_status = 'ALLOCATED' AND delete_flag = 'NOT_DELETE'")
    int claimAllocatedCode(@Param("codeId") Long codeId,
                           @Param("userId") Long userId,
                           @Param("activeTime") Date activeTime);
}
