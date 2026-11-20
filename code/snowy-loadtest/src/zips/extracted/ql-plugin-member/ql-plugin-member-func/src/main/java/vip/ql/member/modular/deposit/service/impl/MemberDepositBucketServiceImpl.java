/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.member.modular.deposit.service.impl;

import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vip.ql.common.page.CommonPageRequest;
import vip.ql.member.api.param.MemberDepositHoldItem;
import vip.ql.member.modular.deposit.entity.MemberDepositBucket;
import vip.ql.member.modular.deposit.mapper.MemberDepositBucketMapper;
import vip.ql.member.modular.deposit.param.MemberDepositBucketPageParam;
import vip.ql.member.modular.deposit.service.MemberDepositBucketService;
import vip.ql.member.modular.user.support.MemberUserIdResolveSupport;

import java.util.List;

/**
 * 会员押金桶服务实现
 *
 * @author lyq
 */
@Service
public class MemberDepositBucketServiceImpl extends ServiceImpl<MemberDepositBucketMapper, MemberDepositBucket>
        implements MemberDepositBucketService {

    @Resource
    private MemberUserIdResolveSupport memberUserIdResolveSupport;

    @Override
    public Page<MemberDepositBucket> page(MemberDepositBucketPageParam pageParam) {
        QueryWrapper<MemberDepositBucket> queryWrapper = new QueryWrapper<MemberDepositBucket>().checkSqlInjection();
        if (ObjectUtil.isNotEmpty(pageParam.getUserId())) {
            queryWrapper.lambda().eq(MemberDepositBucket::getUserId,
                    memberUserIdResolveSupport.resolveForFilter(pageParam.getUserId()));
        }
        if (ObjectUtil.isNotEmpty(pageParam.getProductId())) {
            queryWrapper.lambda().eq(MemberDepositBucket::getProductId, pageParam.getProductId());
        }
        queryWrapper.lambda().orderByDesc(MemberDepositBucket::getUpdateTime);
        return this.page(CommonPageRequest.defaultPage(), queryWrapper);
    }

    @Override
    public List<MemberDepositBucket> listByUser(Long userId) {
        return this.list(new LambdaQueryWrapper<MemberDepositBucket>()
                .eq(MemberDepositBucket::getUserId, userId)
                .gt(MemberDepositBucket::getBucketCount, 0));
    }

    /**
     * 下单占用押金桶：非押金商品跳过，已有行就累加数量。押金标记与品名由调用方填入，本方法不查商品表。
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public void holdOnOrder(Long userId, List<MemberDepositHoldItem> items) {
        if (items == null) {
            return;
        }
        for (MemberDepositHoldItem item : items) {
            if (item == null || !"Y".equalsIgnoreCase(item.getDepositFlag())) {
                continue;
            }
            MemberDepositBucket bucket = this.getOne(new LambdaQueryWrapper<MemberDepositBucket>()
                    .eq(MemberDepositBucket::getUserId, userId)
                    .eq(MemberDepositBucket::getProductId, item.getProductId()), false);
            if (ObjectUtil.isEmpty(bucket)) {
                bucket = new MemberDepositBucket();
                bucket.setUserId(userId);
                bucket.setProductId(item.getProductId());
                bucket.setProductName(item.getProductName());
                bucket.setBucketCount(item.getQuantity());
                bucket.setStatus("NORMAL");
                this.save(bucket);
            } else {
                bucket.setBucketCount(ObjectUtil.defaultIfNull(bucket.getBucketCount(), 0)
                        + ObjectUtil.defaultIfNull(item.getQuantity(), 0));
                bucket.setProductName(item.getProductName());
                this.updateById(bucket);
            }
        }
    }

    /** 审核通过后退桶：数量减到 0 为止，不出现负数。 */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public void releaseOnAudit(Long userId, Long productId, int returnCount) {
        MemberDepositBucket bucket = this.getOne(new LambdaQueryWrapper<MemberDepositBucket>()
                .eq(MemberDepositBucket::getUserId, userId)
                .eq(MemberDepositBucket::getProductId, productId), false);
        if (ObjectUtil.isEmpty(bucket)) {
            return;
        }
        int after = ObjectUtil.defaultIfNull(bucket.getBucketCount(), 0) - returnCount;
        bucket.setBucketCount(Math.max(after, 0));
        this.updateById(bucket);
    }
}
