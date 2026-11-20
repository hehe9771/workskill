/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.member.modular.deposit.result;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import vip.ql.member.modular.deposit.entity.MemberDepositBucket;

/**
 * 会员押金桶C端出参
 */
@Getter
@Setter
@Schema(description = "C端押金桶公开信息")
public class MemberDepositBucketClientResult {

    private Long productId;
    private String productName;
    private Integer bucketCount;
    private String status;

    public static MemberDepositBucketClientResult from(MemberDepositBucket source) {
        MemberDepositBucketClientResult result = new MemberDepositBucketClientResult();
        result.setProductId(source.getProductId());
        result.setProductName(source.getProductName());
        result.setBucketCount(source.getBucketCount());
        result.setStatus(source.getStatus());
        return result;
    }
}
