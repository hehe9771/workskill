package vip.ql.member.modular.balance.service.impl;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;
import vip.ql.common.exception.CommonException;
import vip.ql.member.modular.balance.result.MemberBalanceLookupResult;
import vip.ql.member.modular.balance.service.MemberTransferRelationService;
import vip.ql.member.modular.user.entity.MemberClientUser;
import vip.ql.member.modular.user.mapper.MemberClientUserMapper;
import vip.ql.member.modular.user.support.MemberUserIdResolveSupport;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class MemberBalanceAsyncTransferLookupTest {

    @Mock
    private MemberUserIdResolveSupport memberUserIdResolveSupport;
    @Mock
    private MemberClientUserMapper memberClientUserMapper;
    @Mock
    private MemberTransferRelationService memberTransferRelationService;

    private MemberBalanceAsyncTransferServiceImpl service;

    @BeforeEach
    void setUp() {
        service = new MemberBalanceAsyncTransferServiceImpl();
        ReflectionTestUtils.setField(service, "memberUserIdResolveSupport", memberUserIdResolveSupport);
        ReflectionTestUtils.setField(service, "memberClientUserMapper", memberClientUserMapper);
        ReflectionTestUtils.setField(service, "memberTransferRelationService", memberTransferRelationService);
    }

    @Test
    void lookupResolvesCidToInternalUserId() {
        when(memberUserIdResolveSupport.resolveToInternalIdLong("10086")).thenReturn(6001L);
        MemberClientUser user = new MemberClientUser();
        user.setId(6001L);
        user.setCid(10086);
        user.setName("张三");
        when(memberClientUserMapper.selectById(6001L)).thenReturn(user);
        when(memberTransferRelationService.resolveAllowedRelation(11L, 6001L))
                .thenReturn("DOWNLINE");

        MemberBalanceLookupResult result = service.lookup(11L, 10086L);

        assertEquals(6001L, result.getUserId());
        assertEquals(10086, result.getCid());
        assertEquals("张三", result.getName());
        assertEquals("DOWNLINE", result.getRelationType());
    }

    @Test
    void lookupRejectsUnknownCid() {
        when(memberUserIdResolveSupport.resolveToInternalIdLong("999")).thenReturn(null);

        CommonException ex = assertThrows(CommonException.class, () -> service.lookup(11L, 999L));
        assertEquals("用户不存在", ex.getMessage());
    }
}
