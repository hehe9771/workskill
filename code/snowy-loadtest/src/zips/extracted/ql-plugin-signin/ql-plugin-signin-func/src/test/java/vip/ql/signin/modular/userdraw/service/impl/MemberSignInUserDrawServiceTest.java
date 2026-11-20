/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.signin.modular.userdraw.service.impl;

import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import org.apache.ibatis.builder.MapperBuilderAssistant;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.test.util.ReflectionTestUtils;
import vip.ql.common.enums.CommonDeleteFlagEnum;
import vip.ql.common.exception.CommonException;
import vip.ql.signin.api.param.SignInUserDrawSaveParam;
import vip.ql.signin.modular.packagesign.support.SignInSupportImpl;
import vip.ql.signin.modular.userdraw.entity.MemberSignInUserDraw;
import vip.ql.signin.modular.userdraw.mapper.MemberSignInUserDrawMapper;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class MemberSignInUserDrawServiceTest {

    private static final Long USER_ID = 4547896799571L;

    private MemberSignInUserDrawServiceImpl service;
    private MemberSignInUserDrawMapper mapper;

    @BeforeEach
    void setUp() {
        TableInfoHelper.initTableInfo(new MapperBuilderAssistant(new MybatisConfiguration(), ""),
                MemberSignInUserDraw.class);
        service = new MemberSignInUserDrawServiceImpl();
        mapper = mock(MemberSignInUserDrawMapper.class);
        ReflectionTestUtils.setField(service, "baseMapper", mapper);
    }

    @Test
    void saveRejectsBadTime() {
        SignInUserDrawSaveParam param = new SignInUserDrawSaveParam();
        param.setUserId(USER_ID);
        param.setAutoDrawTime("25:61");

        CommonException ex = assertThrows(CommonException.class, () -> service.save(param));
        assertEquals("自动抽时间格式须为HH:mm", ex.getMessage());
    }

    @Test
    void saveRejectsBadOverride() {
        SignInUserDrawSaveParam param = new SignInUserDrawSaveParam();
        param.setUserId(USER_ID);
        param.setOneClickOverride("YES");

        CommonException ex = assertThrows(CommonException.class, () -> service.save(param));
        assertEquals("一键覆盖只能是ALLOW或DENY", ex.getMessage());
    }

    @Test
    void saveNormalizesBlankOverrideToNull() {
        SignInUserDrawSaveParam param = new SignInUserDrawSaveParam();
        param.setUserId(USER_ID);
        param.setUserName("张三");
        param.setOneClickOverride("  ");
        param.setAutoDrawTime("");
        stubNoRow();
        when(mapper.insert(any())).thenReturn(1);

        service.save(param);

        ArgumentCaptor<MemberSignInUserDraw> captor = ArgumentCaptor.forClass(MemberSignInUserDraw.class);
        verify(mapper).insert(captor.capture());
        assertNull(captor.getValue().getOneClickOverride());
        assertNull(captor.getValue().getAutoDrawTime());
        assertEquals(USER_ID, captor.getValue().getUserId());
        assertEquals("张三", captor.getValue().getUserName());
    }

    @Test
    void findOneClickOverride() {
        MemberSignInUserDraw deny = new MemberSignInUserDraw();
        deny.setUserId(USER_ID);
        deny.setOneClickOverride("DENY");
        stubRow(deny);

        assertEquals("DENY", service.findOneClickOverride(USER_ID));

        SignInSupportImpl support = new SignInSupportImpl();
        ReflectionTestUtils.setField(support, "memberSignInUserDrawService", service);
        assertEquals("DENY", support.findOneClickOverride(USER_ID));

        stubNoRow();
        assertNull(service.findOneClickOverride(USER_ID));
        assertNull(support.findOneClickOverride(USER_ID));

        MemberSignInUserDraw blank = new MemberSignInUserDraw();
        blank.setUserId(USER_ID);
        blank.setOneClickOverride("  ");
        stubRow(blank);
        assertNull(service.findOneClickOverride(USER_ID));
    }

    @Test
    void saveUpdatesExistingWithoutClearingLastAutoDrawDate() {
        MemberSignInUserDraw existing = new MemberSignInUserDraw();
        existing.setId(99L);
        existing.setUserId(USER_ID);
        existing.setUserName("旧名");
        existing.setOneClickOverride("DENY");
        existing.setAutoDrawTime("08:00");
        existing.setLastAutoDrawDate(LocalDate.of(2026, 9, 1));
        stubRow(existing);
        when(mapper.updateById(any())).thenReturn(1);

        SignInUserDrawSaveParam param = new SignInUserDrawSaveParam();
        param.setUserId(USER_ID);
        param.setUserName("新名");
        param.setOneClickOverride("allow");
        param.setAutoDrawTime("09:30");
        service.save(param);

        ArgumentCaptor<MemberSignInUserDraw> captor = ArgumentCaptor.forClass(MemberSignInUserDraw.class);
        verify(mapper).updateById(captor.capture());
        verify(mapper, never()).insert(any());
        MemberSignInUserDraw updated = captor.getValue();
        assertEquals(99L, updated.getId());
        assertEquals("新名", updated.getUserName());
        assertEquals("ALLOW", updated.getOneClickOverride());
        assertEquals("09:30", updated.getAutoDrawTime());
        assertEquals(LocalDate.of(2026, 9, 1), updated.getLastAutoDrawDate());
    }

    @Test
    void saveRevivesDeletedRowWithoutInsert() {
        MemberSignInUserDraw deleted = new MemberSignInUserDraw();
        deleted.setId(88L);
        deleted.setUserId(USER_ID);
        deleted.setUserName("旧名");
        deleted.setOneClickOverride("DENY");
        deleted.setAutoDrawTime("08:00");
        deleted.setLastAutoDrawDate(LocalDate.of(2026, 9, 1));
        deleted.setDeleteFlag(CommonDeleteFlagEnum.DELETED.name());
        when(mapper.selectByUserIdIncludeDeleted(USER_ID)).thenReturn(deleted);
        when(mapper.restoreDeletedById(any(), any(), any(), any())).thenReturn(1);

        SignInUserDrawSaveParam param = new SignInUserDrawSaveParam();
        param.setUserId(USER_ID);
        param.setUserName("  ");
        param.setOneClickOverride("allow");
        param.setAutoDrawTime("09:30");
        service.save(param);

        verify(mapper).restoreDeletedById(88L, "ALLOW", "09:30", "旧名");
        verify(mapper, never()).updateById(any());
        verify(mapper, never()).insert(any());
        assertEquals(LocalDate.of(2026, 9, 1), deleted.getLastAutoDrawDate());
    }

    @SuppressWarnings("unchecked")
    private void stubNoRow() {
        when(mapper.selectByUserIdIncludeDeleted(any())).thenReturn(null);
        when(mapper.selectList(any(Wrapper.class))).thenReturn(List.of());
        when(mapper.selectOne(any(Wrapper.class), anyBoolean())).thenReturn(null);
    }

    @SuppressWarnings("unchecked")
    private void stubRow(MemberSignInUserDraw row) {
        when(mapper.selectByUserIdIncludeDeleted(any())).thenReturn(row);
        when(mapper.selectList(any(Wrapper.class))).thenReturn(List.of(row));
        when(mapper.selectOne(any(Wrapper.class), anyBoolean())).thenReturn(row);
    }
}
