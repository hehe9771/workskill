package vip.ql.shop.modular.product.entity;

import com.baomidou.mybatisplus.annotation.FieldStrategy;
import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.metadata.TableFieldInfo;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import org.apache.ibatis.builder.MapperBuilderAssistant;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ShopProductMaxBuyQtyUpdateStrategyTest {

    @Test
    void maxBuyQty_nullIsIncludedInUpdate() {
        TableInfoHelper.initTableInfo(new MapperBuilderAssistant(new MybatisConfiguration(), ""), ShopProduct.class);
        TableFieldInfo field = TableInfoHelper.getTableInfo(ShopProduct.class).getFieldList().stream()
                .filter(item -> "maxBuyQty".equals(item.getProperty()))
                .findFirst()
                .orElseThrow();
        assertEquals(FieldStrategy.ALWAYS, field.getUpdateStrategy());
    }
}
