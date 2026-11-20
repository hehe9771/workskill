/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.shop.modular.productspec.service.impl;

import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vip.ql.shop.core.ShopSerialIdUtil;
import vip.ql.shop.modular.product.param.ShopProductSpecGroupParam;
import vip.ql.shop.modular.productspec.entity.ShopProductSpec;
import vip.ql.shop.modular.productspec.entity.ShopProductSpecRel;
import vip.ql.shop.modular.productspec.entity.ShopProductSpecValue;
import vip.ql.shop.modular.productspec.mapper.ShopProductSpecMapper;
import vip.ql.shop.modular.productspec.service.ShopProductSpecRelService;
import vip.ql.shop.modular.productspec.service.ShopProductSpecService;
import vip.ql.shop.modular.productspec.service.ShopProductSpecValueService;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 商城商品规格服务实现
 *
 * @author lyq
 */
@Service
public class ShopProductSpecServiceImpl extends ServiceImpl<ShopProductSpecMapper, ShopProductSpec>
        implements ShopProductSpecService {

    @Resource
    private ShopProductSpecValueService shopProductSpecValueService;

    @Resource
    private ShopProductSpecRelService shopProductSpecRelService;

    /** 规格整表替换：组/值/关联一起重插，ID 走顺序号避开软删撞主键。 */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public void replaceByProductId(Long productId, List<ShopProductSpecGroupParam> specGroupList) {
        removeByProductId(productId);
        if (ObjectUtil.isEmpty(specGroupList)) {
            return;
        }
        int groupSort = 0;
        for (ShopProductSpecGroupParam groupParam : specGroupList) {
            if (StrUtil.isBlank(groupParam.getSpecName()) || ObjectUtil.isEmpty(groupParam.getSpecValueList())) {
                continue;
            }
            ShopProductSpec spec = new ShopProductSpec();
            spec.setId(ShopSerialIdUtil.nextSerialId(this));
            spec.setProductId(productId);
            spec.setSpecName(groupParam.getSpecName());
            spec.setSortCode(groupParam.getSortCode() != null ? groupParam.getSortCode() : groupSort++);
            this.save(spec);

            int valueSort = 0;
            for (String valueText : groupParam.getSpecValueList()) {
                if (StrUtil.isBlank(valueText)) {
                    continue;
                }
                ShopProductSpecValue specValue = new ShopProductSpecValue();
                specValue.setId(ShopSerialIdUtil.nextSerialId(shopProductSpecValueService));
                specValue.setSpecId(spec.getId());
                specValue.setSpecValue(valueText.trim());
                specValue.setSortCode(valueSort++);
                shopProductSpecValueService.save(specValue);

                ShopProductSpecRel rel = new ShopProductSpecRel();
                rel.setId(ShopSerialIdUtil.nextSerialId(shopProductSpecRelService));
                rel.setProductId(productId);
                rel.setSpecId(spec.getId());
                rel.setSpecValueId(specValue.getId());
                shopProductSpecRelService.save(rel);
            }
        }
    }

    /** 带规格值一起返回，给商品表单回显。 */
    @Override
    public List<ShopProductSpec> listGroupByProductId(Long productId) {
        List<ShopProductSpec> specList = this.list(new LambdaQueryWrapper<ShopProductSpec>()
                .eq(ShopProductSpec::getProductId, productId)
                .orderByAsc(ShopProductSpec::getSortCode)
                .orderByAsc(ShopProductSpec::getId));
        if (ObjectUtil.isEmpty(specList)) {
            return new ArrayList<>();
        }
        for (ShopProductSpec spec : specList) {
            List<ShopProductSpecValue> values = shopProductSpecValueService.list(
                    new LambdaQueryWrapper<ShopProductSpecValue>()
                            .eq(ShopProductSpecValue::getSpecId, spec.getId())
                            .orderByAsc(ShopProductSpecValue::getSortCode)
                            .orderByAsc(ShopProductSpecValue::getId));
            spec.setSpecValueList(values);
        }
        return specList;
    }

    /** 先删规格值，再删关联和规格组，避免孤儿行。 */
    @Override
    public void removeByProductId(Long productId) {
        List<ShopProductSpec> specList = this.list(new LambdaQueryWrapper<ShopProductSpec>()
                .eq(ShopProductSpec::getProductId, productId));
        if (ObjectUtil.isNotEmpty(specList)) {
            List<Long> specIds = specList.stream().map(ShopProductSpec::getId).collect(Collectors.toList());
            shopProductSpecValueService.remove(new LambdaQueryWrapper<ShopProductSpecValue>()
                    .in(ShopProductSpecValue::getSpecId, specIds));
        }
        shopProductSpecRelService.remove(new LambdaQueryWrapper<ShopProductSpecRel>()
                .eq(ShopProductSpecRel::getProductId, productId));
        this.remove(new LambdaQueryWrapper<ShopProductSpec>().eq(ShopProductSpec::getProductId, productId));
    }
}
