package vip.ql.shop.modular.product.support;

import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.apache.ibatis.builder.MapperBuilderAssistant;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import vip.ql.shop.modular.product.entity.ShopProduct;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ShopProductClientListQueryTest {

    @BeforeAll
    static void initTable() {
        TableInfoHelper.initTableInfo(new MapperBuilderAssistant(new MybatisConfiguration(), ""), ShopProduct.class);
    }

    @Test
    void clientListSelectsDisplayColumnsAndSkipsDescription() {
        QueryWrapper<ShopProduct> wrapper = new QueryWrapper<>();
        ShopProductClientListQuery.selectListColumns(wrapper);
        String sql = wrapper.getSqlSelect().toLowerCase();
        assertFalse(sql.contains("description"));
        assertFalse(sql.contains("video_url"));
        assertFalse(sql.contains("weight"));
        assertTrue(sql.contains("product_name"));
        assertTrue(sql.contains("main_image"));
        assertTrue(sql.contains("first_price"));
        assertTrue(sql.contains("sort_code"));
        assertTrue(sql.contains("status"));
        assertTrue(sql.contains("summary"));
        assertTrue(sql.contains("first_experience_enabled"));
        assertTrue(sql.contains("min_buy_qty"));
    }

    @Test
    void refillPageDoesNotCountAgain() {
        Page<ShopProduct> first = ShopProductClientListQuery.nextPage(1, 10, true);
        Page<ShopProduct> refill = ShopProductClientListQuery.nextPage(2, 10, false);
        assertTrue(first.searchCount());
        assertFalse(refill.searchCount());
    }
}
