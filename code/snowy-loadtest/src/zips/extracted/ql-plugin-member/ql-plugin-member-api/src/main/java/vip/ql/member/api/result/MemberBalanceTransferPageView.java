/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.member.api.result;

import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class MemberBalanceTransferPageView {
    private long current = 1;
    private long size = 10;
    private long total;
    private List<MemberBalanceTransferView> records;
}
