/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.member.modular.provider;

import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;
import vip.ql.member.modular.blacklist.service.MemberUserBlacklistService;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

class MemberProfileApiAssertCanTransferTest {

    @Test
    void assertCanTransferDelegates() {
        MemberUserBlacklistService blacklist = mock(MemberUserBlacklistService.class);
        MemberProfileApiProvider provider = new MemberProfileApiProvider();
        ReflectionTestUtils.setField(provider, "memberUserBlacklistService", blacklist);
        provider.assertCanTransfer(8L);
        verify(blacklist).assertCanTransfer(8L);
    }
}
