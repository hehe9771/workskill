/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.biz.modular.mallmessage.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Param;
import vip.ql.biz.modular.mallmessage.entity.BizMallMessageTarget;

/**
 * 商城消息投放对象Mapper
 */
public interface BizMallMessageTargetMapper extends BaseMapper<BizMallMessageTarget> {

    @Delete("DELETE FROM biz_mall_message_target WHERE message_id = #{messageId}")
    int physicalDeleteByMessageId(@Param("messageId") Long messageId);
}
