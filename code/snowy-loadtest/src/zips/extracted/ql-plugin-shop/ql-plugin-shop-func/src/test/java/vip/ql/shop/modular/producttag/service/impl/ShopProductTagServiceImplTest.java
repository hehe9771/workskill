package vip.ql.shop.modular.producttag.service.impl;

import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import org.apache.ibatis.builder.MapperBuilderAssistant;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;
import vip.ql.common.exception.CommonException;
import vip.ql.shop.modular.product.util.ShopProductAudienceRules;
import vip.ql.shop.modular.producttag.entity.ShopProductTag;
import vip.ql.shop.modular.producttag.entity.ShopProductTagIdentity;
import vip.ql.shop.modular.producttag.entity.ShopProductTagMember;
import vip.ql.shop.modular.producttag.mapper.ShopProductTagIdentityMapper;
import vip.ql.shop.modular.producttag.mapper.ShopProductTagMapper;
import vip.ql.shop.modular.producttag.mapper.ShopProductTagMemberMapper;
import vip.ql.shop.modular.producttag.mapper.ShopProductTagRelMapper;
import vip.ql.shop.modular.producttag.param.ShopProductTagAddParam;
import vip.ql.shop.modular.producttag.param.ShopProductTagIdParam;
import vip.ql.shop.modular.producttag.param.ShopProductTagMemberParam;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.when;

class ShopProductTagServiceImplTest {

    private ShopProductTagServiceImpl service;
    private ShopProductTagMapper tagMapper;
    private ShopProductTagIdentityMapper identityMapper;
    private ShopProductTagMemberMapper memberMapper;

    @BeforeEach
    void setUp() {
        MapperBuilderAssistant assistant = new MapperBuilderAssistant(new MybatisConfiguration(), "");
        TableInfoHelper.initTableInfo(assistant, ShopProductTag.class);
        TableInfoHelper.initTableInfo(assistant, ShopProductTagIdentity.class);
        TableInfoHelper.initTableInfo(assistant, ShopProductTagMember.class);

        service = spy(new ShopProductTagServiceImpl());
        tagMapper = org.mockito.Mockito.mock(ShopProductTagMapper.class);
        identityMapper = org.mockito.Mockito.mock(ShopProductTagIdentityMapper.class);
        memberMapper = org.mockito.Mockito.mock(ShopProductTagMemberMapper.class);
        ShopProductTagRelMapper relMapper = org.mockito.Mockito.mock(ShopProductTagRelMapper.class);

        ReflectionTestUtils.setField(service, "baseMapper", tagMapper);
        ReflectionTestUtils.setField(service, "shopProductTagIdentityMapper", identityMapper);
        ReflectionTestUtils.setField(service, "shopProductTagMemberMapper", memberMapper);
        ReflectionTestUtils.setField(service, "shopProductTagRelMapper", relMapper);
    }

    @Test
    void add_duplicateTagName_throws() {
        when(tagMapper.selectCount(any())).thenReturn(1L);
        ShopProductTagAddParam param = new ShopProductTagAddParam();
        param.setTagName("重复标签");
        param.setTenantId("-1");

        CommonException ex = assertThrows(CommonException.class, () -> service.add(param));
        assertEquals("标签名称已存在", ex.getMessage());
    }

    @Test
    void add_memberWithoutScope_throws() {
        when(tagMapper.selectCount(any())).thenReturn(0L);
        ShopProductTagAddParam param = new ShopProductTagAddParam();
        param.setTagName("会员标签");
        param.setTenantId("-1");
        ShopProductTagMemberParam member = new ShopProductTagMemberParam();
        member.setUserId(100L);
        member.setSeeSelf("N");
        member.setSeeDirect("N");
        member.setSeeTeam("N");
        param.setMembers(List.of(member));

        CommonException ex = assertThrows(CommonException.class, () -> service.add(param));
        assertEquals(ShopProductAudienceRules.MSG_MEMBER_SCOPE, ex.getMessage());
    }

    @Test
    void detail_fillsIdentityCodesAndMembers() {
        ShopProductTag tag = new ShopProductTag();
        tag.setId(10L);
        tag.setTagName("服务商");
        doReturn(tag).when(service).getById(10L);

        ShopProductTagIdentity identity = new ShopProductTagIdentity();
        identity.setTagId(10L);
        identity.setUserId(200L);
        identity.setIdentityCode("providerB");
        when(identityMapper.selectList(any())).thenReturn(List.of(identity));

        ShopProductTagMember memberRow = new ShopProductTagMember();
        memberRow.setTagId(10L);
        memberRow.setUserId(200L);
        memberRow.setSeeSelf("Y");
        memberRow.setSeeDirect("N");
        memberRow.setSeeTeam("Y");
        when(memberMapper.selectList(any())).thenReturn(List.of(memberRow));

        ShopProductTagIdParam idParam = new ShopProductTagIdParam();
        idParam.setId(10L);
        ShopProductTag detail = service.detail(idParam);

        assertEquals(List.of(), detail.getIdentityCodes());
        assertEquals(1, detail.getMembers().size());
        assertEquals(200L, detail.getMembers().get(0).getUserId());
        assertEquals(List.of("providerB"), detail.getMembers().get(0).getIdentityCodes());
        assertEquals("Y", detail.getMembers().get(0).getSeeSelf());
        assertEquals("N", detail.getMembers().get(0).getSeeDirect());
        assertEquals("Y", detail.getMembers().get(0).getSeeTeam());
    }
}
