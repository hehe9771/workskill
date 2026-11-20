/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.member.modular.balance.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import jakarta.servlet.http.HttpServletResponse;
import vip.ql.member.modular.balance.entity.MemberBalanceTransfer;
import vip.ql.member.modular.balance.param.MemberBalanceTransferPageParam;
import vip.ql.member.modular.balance.param.MemberBalanceTransferParam;
import vip.ql.member.modular.balance.result.MemberBalanceTransferSummaryResult;

import java.io.IOException;

/**
 * 会员余额转账 Service
 *
 * @author lyq
 */
public interface MemberBalanceTransferService extends IService<MemberBalanceTransfer> {

    Page<MemberBalanceTransfer> page(MemberBalanceTransferPageParam pageParam);

    void export(MemberBalanceTransferPageParam pageParam, HttpServletResponse response) throws IOException;

    Page<MemberBalanceTransfer> clientPage(Long userId, MemberBalanceTransferPageParam pageParam);

    MemberBalanceTransfer transfer(MemberBalanceTransferParam param, String operatorFromUserId);

    MemberBalanceTransferSummaryResult summary(MemberBalanceTransferPageParam pageParam);
}
