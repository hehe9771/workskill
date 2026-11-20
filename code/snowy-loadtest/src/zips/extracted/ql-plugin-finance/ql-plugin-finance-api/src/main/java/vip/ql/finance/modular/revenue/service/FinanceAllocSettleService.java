/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.revenue.service;

/**
 * 订单分佣明细统一入账（佣金账户，禁止进余额）
 * @author lyq
 */
public interface FinanceAllocSettleService {

    String BIZ_TYPE_ORDER_ALLOC = "ORDER_ALLOC";

    String FAIL_REASON_NO_ROLE = "未匹配到角色账户";

    /**
     * 将一条分佣明细入角色佣金账户。
     *
     * @param detailId  shop_order_alloc_detail.id
     * @param remark    备注（可空）
     * @param fromRetry true 时仅允许 FAILED 重试
     */
    void settleDetail(Long detailId, String remark, boolean fromRetry);

    /** 退款后将已入账分佣按业务键幂等冲正。 */
    void reverseSettledDetail(Long detailId, String reason);

    /** 部分退款按比例冲正已入账分佣的一部分；同一 明细+bizKey 只冲一次。 */
    void reverseSettledPart(Long detailId, java.math.BigDecimal amount, String bizKey, String reason);

    /**
     * 预判一条已入账明细能否冲正（角色账户余额是否够扣），只读不改数据。
     * 供退款审核页提示用，避免操作员在追回必然失败时点同意。
     */
    boolean canReverseSettledDetail(Long detailId);

    /**
     * 这条已入账明细对应角色账户现在的余额。只读，用来算抽奖佣金还能扣回多少。
     */
    java.math.BigDecimal roleBalanceOfSettledDetail(Long detailId);
}
