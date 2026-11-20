/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.member.modular.deposit.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import vip.ql.member.api.param.MemberDepositHoldItem;
import vip.ql.member.modular.deposit.entity.MemberDepositBucket;
import vip.ql.member.modular.deposit.param.MemberDepositBucketPageParam;

import java.util.List;

/**
 * 会员押金桶服务
 *
 * @author lyq
 */
public interface MemberDepositBucketService extends IService<MemberDepositBucket> {

    Page<MemberDepositBucket> page(MemberDepositBucketPageParam pageParam);

    List<MemberDepositBucket> listByUser(Long userId);

    void holdOnOrder(Long userId, List<MemberDepositHoldItem> items);

    void releaseOnAudit(Long userId, Long productId, int returnCount);
}
