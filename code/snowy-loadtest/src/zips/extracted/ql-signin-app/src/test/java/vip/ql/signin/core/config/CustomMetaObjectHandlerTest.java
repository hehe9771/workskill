package vip.ql.signin.core.config;

import org.apache.ibatis.reflection.MetaObject;
import org.apache.ibatis.reflection.SystemMetaObject;
import org.junit.jupiter.api.Test;
import vip.ql.common.enums.CommonDeleteFlagEnum;
import vip.ql.signin.modular.packagesign.entity.MemberFirstOrderSign;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class CustomMetaObjectHandlerTest {

    @Test
    void insertFillWritesDeleteFlagAndCreateTime() {
        MemberFirstOrderSign sign = new MemberFirstOrderSign();
        MetaObject metaObject = SystemMetaObject.forObject(sign);

        new CustomMetaObjectHandler().insertFill(metaObject);

        assertEquals(CommonDeleteFlagEnum.NOT_DELETE.name(), sign.getDeleteFlag());
        assertNotNull(sign.getCreateTime());
        assertEquals("-1", sign.getCreateUser());
    }

    @Test
    void insertFillKeepsExistingDeleteFlag() {
        MemberFirstOrderSign sign = new MemberFirstOrderSign();
        sign.setDeleteFlag(CommonDeleteFlagEnum.DELETED.name());
        MetaObject metaObject = SystemMetaObject.forObject(sign);

        new CustomMetaObjectHandler().insertFill(metaObject);

        assertEquals(CommonDeleteFlagEnum.DELETED.name(), sign.getDeleteFlag());
        assertNotNull(sign.getCreateTime());
    }
}
