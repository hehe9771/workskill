/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.shop.modular.productsku.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.collection.CollStreamUtil;
import cn.hutool.core.date.DatePattern;
import cn.hutool.core.date.DateTime;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.io.FileUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONArray;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.alibaba.excel.EasyExcel;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import cn.dev33.satoken.stp.StpUtil;
import vip.ql.auth.core.util.StpLoginUserUtil;
import vip.ql.common.util.CommonServletUtil;
import vip.ql.common.util.CommonSqlUtil;
import vip.ql.common.enums.CommonSortOrderEnum;
import vip.ql.common.exception.CommonException;
import vip.ql.common.page.CommonPageRequest;
import java.math.BigDecimal;
import java.util.Date;
import vip.ql.shop.modular.productsku.entity.ShopProductSku;
import vip.ql.shop.modular.productsku.mapper.ShopProductSkuMapper;
import vip.ql.shop.modular.productsku.param.ShopProductSkuAddParam;
import vip.ql.shop.modular.productsku.param.ShopProductSkuEditParam;
import vip.ql.shop.modular.productsku.param.ShopProductSkuIdParam;
import vip.ql.shop.modular.productsku.param.ShopProductSkuPageParam;
import vip.ql.shop.modular.productsku.service.ShopProductSkuService;

import vip.ql.common.util.CommonDownloadUtil;
import vip.ql.common.util.CommonResponseUtil;

import java.io.File;
import java.io.Serializable;
import java.io.IOException;
import java.util.List;

/**
 * 商品SKU表Service接口实现类
 *
 * @author 百花缭乱
 **/
@Service
public class ShopProductSkuServiceImpl extends ServiceImpl<ShopProductSkuMapper, ShopProductSku> implements ShopProductSkuService {

    @Override
    public Page<ShopProductSku> page(ShopProductSkuPageParam shopProductSkuPageParam) {
        QueryWrapper<ShopProductSku> queryWrapper = new QueryWrapper<ShopProductSku>().checkSqlInjection();
        if(ObjectUtil.isNotEmpty(shopProductSkuPageParam.getProductId())) {
            queryWrapper.lambda().eq(ShopProductSku::getProductId, shopProductSkuPageParam.getProductId());
        }
        if(ObjectUtil.isNotEmpty(shopProductSkuPageParam.getSkuCode())) {
            queryWrapper.lambda().like(ShopProductSku::getSkuCode, shopProductSkuPageParam.getSkuCode());
        }
        if(ObjectUtil.isNotEmpty(shopProductSkuPageParam.getStatus())) {
            queryWrapper.lambda().eq(ShopProductSku::getStatus, shopProductSkuPageParam.getStatus());
        }
        if(ObjectUtil.isAllNotEmpty(shopProductSkuPageParam.getSortField(), shopProductSkuPageParam.getSortOrder())) {
            CommonSortOrderEnum.validate(shopProductSkuPageParam.getSortOrder());
            queryWrapper.orderBy(true, shopProductSkuPageParam.getSortOrder().equals(CommonSortOrderEnum.ASC.getValue()),
                    StrUtil.toUnderlineCase(shopProductSkuPageParam.getSortField()));
        } else {
            queryWrapper.lambda().orderByAsc(ShopProductSku::getSortCode);
        }
        // 校验数据范围
        List<String> loginUserDataScope = StpLoginUserUtil.getLoginUserDataScope();
        if(loginUserDataScope != null && loginUserDataScope.isEmpty()) {
            return new Page<>();
        }
        if(ObjectUtil.isNotEmpty(loginUserDataScope)) {
            // 根据业务需要，取消下面注释并修改为实际的数据范围字段，例如：orgId
            // CommonSqlUtil.scopeIn(queryWrapper.lambda(), ShopProductSku::getOrgId, StpUtil.getLoginIdAsString(), CommonServletUtil.getRequest().getServletPath());
        }
        return this.page(CommonPageRequest.defaultPage(), queryWrapper);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void add(ShopProductSkuAddParam shopProductSkuAddParam) {
        ShopProductSku shopProductSku = BeanUtil.toBean(shopProductSkuAddParam, ShopProductSku.class);
        // 校验数据范围
        List<String> loginUserDataScope = StpLoginUserUtil.getLoginUserDataScope();
        if(loginUserDataScope != null && loginUserDataScope.isEmpty()) {
            throw new CommonException("您没有权限增加商品SKU表");
        }
        if(ObjectUtil.isNotEmpty(loginUserDataScope)) {
            // 根据业务需要，取消下面注释并修改为实际的数据范围字段，例如：orgId
            // if(!loginUserDataScope.contains(shopProductSku.getOrgId())) {
            //     throw new CommonException("您没有权限在该机构下增加商品SKU表");
            // }
        }

        this.save(shopProductSku);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void edit(ShopProductSkuEditParam shopProductSkuEditParam) {
        ShopProductSku shopProductSku = this.queryEntity(shopProductSkuEditParam.getId());
        BeanUtil.copyProperties(shopProductSkuEditParam, shopProductSku);
        // 校验数据范围
        List<String> loginUserDataScope = StpLoginUserUtil.getLoginUserDataScope();
        if(loginUserDataScope != null && loginUserDataScope.isEmpty()) {
            throw new CommonException("您没有权限编辑商品SKU表");
        }
        if(ObjectUtil.isNotEmpty(loginUserDataScope)) {
            // 根据业务需要，取消下面注释并修改为实际的数据范围字段，例如：orgId
            // if(!loginUserDataScope.contains(shopProductSku.getOrgId())) {
            //     throw new CommonException("您没有权限编辑该机构下的商品SKU表");
            // }
        }

        this.updateById(shopProductSku);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void delete(List<ShopProductSkuIdParam> shopProductSkuIdParamList) {
        // 校验数据范围
        List<String> loginUserDataScope = StpLoginUserUtil.getLoginUserDataScope();
        if(loginUserDataScope != null && loginUserDataScope.isEmpty()) {
            throw new CommonException("您没有权限删除商品SKU表");
        }
        if(ObjectUtil.isNotEmpty(loginUserDataScope)) {
            // 根据业务需要，取消下面注释并修改为实际的数据范围字段，例如对删除的记录进行数据范围校验
            // Set<String> orgIdSet = this.listByIds(CollStreamUtil.toList(shopProductSkuIdParamList, ShopProductSkuIdParam::getId))
            //         .stream().map(ShopProductSku::getOrgId).collect(Collectors.toSet());
            // if(!new HashSet<>(loginUserDataScope).containsAll(orgIdSet)) {
            //     throw new CommonException("您没有权限删除这些机构下的商品SKU表");
            // }
        }
        // 执行删除
        this.removeByIds(CollStreamUtil.toList(shopProductSkuIdParamList, ShopProductSkuIdParam::getId));
    }

    @Override
    public ShopProductSku detail(ShopProductSkuIdParam shopProductSkuIdParam) {
        return this.queryEntity(shopProductSkuIdParam.getId());
    }

    /**
     * 先按 SKU 主键取；软删或历史购物车把商品 id 当 sku_id 时，回落到该商品当前有效规格。
     */
    @Override
    public ShopProductSku queryEntity(Serializable id) {
        ShopProductSku shopProductSku = this.getById(id);
        if (ObjectUtil.isNotEmpty(shopProductSku)) {
            return shopProductSku;
        }
        // 含软删：replace 规格后旧 sku_id 仍能找回所属商品
        Long idLong = (Long) id;
        Long productId = this.baseMapper.selectProductIdByIdIgnoreDelete(idLong);
        if (productId == null) {
            // 历史数据：购物车曾用 product_id 充当 sku_id
            productId = idLong;
        }
        shopProductSku = this.resolveActiveSkuByProductId(productId);
        if (ObjectUtil.isEmpty(shopProductSku)) {
            throw new CommonException("商品SKU不存在或已删除，id值为：{}", id);
        }
        return shopProductSku;
    }

    /** 取商品下当前有效默认规格，无默认时取排序最前的一条 */
    private ShopProductSku resolveActiveSkuByProductId(Long productId) {
        ShopProductSku defaultSku = this.lambdaQuery()
                .eq(ShopProductSku::getProductId, productId)
                .eq(ShopProductSku::getIsDefault, "Y")
                .last("LIMIT 1")
                .one();
        if (ObjectUtil.isNotEmpty(defaultSku)) {
            return defaultSku;
        }
        return this.lambdaQuery()
                .eq(ShopProductSku::getProductId, productId)
                .orderByAsc(ShopProductSku::getSortCode)
                .last("LIMIT 1")
                .one();
    }

    @Override
    public void downloadImportTemplate(HttpServletResponse response) throws IOException {
       File tempFile = null;
       try {
         List<ShopProductSkuEditParam> dataList = CollectionUtil.newArrayList();
         String fileName = "商品SKU表导入模板_" + DateUtil.format(DateTime.now(), DatePattern.PURE_DATETIME_PATTERN) + ".xlsx";
         tempFile = FileUtil.file(FileUtil.getTmpDir() + FileUtil.FILE_SEPARATOR + fileName);
         EasyExcel.write(tempFile.getPath(), ShopProductSkuEditParam.class).sheet("商品SKU表").doWrite(dataList);
         CommonDownloadUtil.download(tempFile, response);
       } catch (Exception e) {
         log.error(">>> 商品SKU表导入模板下载失败：", e);
         CommonResponseUtil.renderError(response, "商品SKU表导入模板下载失败");
       } finally {
         FileUtil.del(tempFile);
       }
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public JSONObject importData(MultipartFile file) {
        try {
            int successCount = 0;
            int errorCount = 0;
            JSONArray errorDetail = JSONUtil.createArray();
            // 创建临时文件
            File tempFile = FileUtil.writeBytes(file.getBytes(), FileUtil.file(FileUtil.getTmpDir() +
                    FileUtil.FILE_SEPARATOR + "shopProductSkuImportTemplate.xlsx"));
            // 读取excel
            List<ShopProductSkuEditParam> shopProductSkuEditParamList =  EasyExcel.read(tempFile).head(ShopProductSkuEditParam.class).sheet()
                    .headRowNumber(1).doReadSync();
            List<ShopProductSku> allDataList = this.list();
            for (int i = 0; i < shopProductSkuEditParamList.size(); i++) {
                JSONObject jsonObject = this.doImport(allDataList, shopProductSkuEditParamList.get(i), i);
                if(jsonObject.getBool("success")) {
                    successCount += 1;
                } else {
                    errorCount += 1;
                    errorDetail.add(jsonObject);
                }
            }
            return JSONUtil.createObj()
                    .set("totalCount", shopProductSkuEditParamList.size())
                    .set("successCount", successCount)
                    .set("errorCount", errorCount)
                    .set("errorDetail", errorDetail);
        } catch (Exception e) {
            log.error(">>> 商品SKU表导入失败：", e);
            throw new CommonException("商品SKU表导入失败");
        }
    }

    /** 按 id 存在与否决定新增或覆盖；内存 allDataList 同步，避免同文件重复行互相覆盖错。 */
    public JSONObject doImport(List<ShopProductSku> allDataList, ShopProductSkuEditParam shopProductSkuEditParam, int i) {
        Long id = shopProductSkuEditParam.getId();
        if(ObjectUtil.hasEmpty(id)) {
            return JSONUtil.createObj().set("index", i + 1).set("success", false).set("msg", "必填字段存在空值");
        } else {
            try {
                int index = CollStreamUtil.toList(allDataList, ShopProductSku::getId).indexOf(shopProductSkuEditParam.getId());
                ShopProductSku shopProductSku;
                boolean isAdd = false;
                if(index == -1) {
                    isAdd = true;
                    shopProductSku = new ShopProductSku();
                } else {
                    shopProductSku = allDataList.get(index);
                }
                BeanUtil.copyProperties(shopProductSkuEditParam, shopProductSku);
                if(isAdd) {
                    allDataList.add(shopProductSku);
                } else {
                    allDataList.remove(index);
                    allDataList.add(index, shopProductSku);
                }
                this.saveOrUpdate(shopProductSku);
                return JSONUtil.createObj().set("success", true);
            } catch (Exception e) {
              log.error(">>> 数据导入异常：", e);
              return JSONUtil.createObj().set("success", false).set("index", i + 1).set("msg", "数据导入异常");
            }
        }
    }

    @Override
    public void exportData(List<ShopProductSkuIdParam> shopProductSkuIdParamList, HttpServletResponse response) throws IOException {
       File tempFile = null;
       try {
         List<ShopProductSkuEditParam> dataList;
         if(ObjectUtil.isNotEmpty(shopProductSkuIdParamList)) {
            List<Serializable> idList = CollStreamUtil.toList(shopProductSkuIdParamList, ShopProductSkuIdParam::getId);
            dataList = BeanUtil.copyToList(this.listByIds(idList), ShopProductSkuEditParam.class);
         } else {
            dataList = BeanUtil.copyToList(this.list(), ShopProductSkuEditParam.class);
         }
         String fileName = "商品SKU表_" + DateUtil.format(DateTime.now(), DatePattern.PURE_DATETIME_PATTERN) + ".xlsx";
         tempFile = FileUtil.file(FileUtil.getTmpDir() + FileUtil.FILE_SEPARATOR + fileName);
         EasyExcel.write(tempFile.getPath(), ShopProductSkuEditParam.class).sheet("商品SKU表").doWrite(dataList);
         CommonDownloadUtil.download(tempFile, response);
       } catch (Exception e) {
         log.error(">>> 商品SKU表导出失败：", e);
         CommonResponseUtil.renderError(response, "商品SKU表导出失败");
       } finally {
         FileUtil.del(tempFile);
       }
    }
}
