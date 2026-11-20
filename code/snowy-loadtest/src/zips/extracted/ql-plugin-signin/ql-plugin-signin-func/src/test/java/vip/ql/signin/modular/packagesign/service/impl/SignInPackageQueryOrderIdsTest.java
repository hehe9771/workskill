/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.signin.modular.packagesign.service.impl;

import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import org.apache.ibatis.builder.MapperBuilderAssistant;
import org.junit.jupiter.api.Test;
import vip.ql.signin.api.param.SignInPackageQueryParam;
import vip.ql.signin.modular.packagesign.entity.MemberFirstOrderSign;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SignInPackageQueryOrderIdsTest {

    @Test
    void orderIdsAddsInClause() {
        TableInfoHelper.initTableInfo(new MapperBuilderAssistant(new MybatisConfiguration(), ""), MemberFirstOrderSign.class);
        SignInPackageServiceImpl service = new SignInPackageServiceImpl();
        SignInPackageQueryParam param = new SignInPackageQueryParam();
        param.setOrderIds(List.of(11L, 22L));
        String sql = service.buildPackageQuery(param).getCustomSqlSegment();
        assertTrue(sql.contains("order_id"));
    }

    @Test
    void emptyOrderIdsDoesNotAddInClause() {
        TableInfoHelper.initTableInfo(new MapperBuilderAssistant(new MybatisConfiguration(), ""), MemberFirstOrderSign.class);
        SignInPackageServiceImpl service = new SignInPackageServiceImpl();
        SignInPackageQueryParam param = new SignInPackageQueryParam();
        param.setOrderIds(List.of());
        String sql = service.buildPackageQuery(param).getSqlSegment();
        assertFalse(sql.contains("IN"));
    }
}
