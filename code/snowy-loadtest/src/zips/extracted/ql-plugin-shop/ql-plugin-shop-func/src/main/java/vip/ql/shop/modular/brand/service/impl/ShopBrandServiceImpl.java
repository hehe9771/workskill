/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.shop.modular.brand.service.impl;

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
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import vip.ql.auth.core.util.StpLoginUserUtil;
import vip.ql.common.enums.CommonSortOrderEnum;
import vip.ql.common.exception.CommonException;
import vip.ql.common.page.CommonPageRequest;
import vip.ql.shop.modular.brand.entity.ShopBrand;
import vip.ql.shop.modular.brand.mapper.ShopBrandMapper;
import vip.ql.shop.modular.brand.param.ShopBrandAddParam;
import vip.ql.shop.modular.brand.param.ShopBrandEditParam;
import vip.ql.shop.modular.brand.param.ShopBrandExportRow;
import vip.ql.shop.modular.brand.param.ShopBrandIdParam;
import vip.ql.shop.modular.brand.param.ShopBrandPageParam;
import vip.ql.shop.modular.brand.service.ShopBrandService;

import vip.ql.common.util.CommonDownloadUtil;
import vip.ql.common.util.CommonResponseUtil;

import java.io.File;
import java.io.Serializable;
import java.io.IOException;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 品牌维护Service接口实现类
 *
 * @author 百花缭乱
 **/
@Service
public class ShopBrandServiceImpl extends ServiceImpl<ShopBrandMapper, ShopBrand> implements ShopBrandService {

    @Override
    public Page<ShopBrand> page(ShopBrandPageParam shopBrandPageParam) {
        QueryWrapper<ShopBrand> queryWrapper = new QueryWrapper<ShopBrand>().checkSqlInjection();
        if(ObjectUtil.isNotEmpty(shopBrandPageParam.getBrandName())) {
            queryWrapper.lambda().like(ShopBrand::getBrandName, shopBrandPageParam.getBrandName());
        }
        if(ObjectUtil.isNotEmpty(shopBrandPageParam.getStatus())) {
            queryWrapper.lambda().eq(ShopBrand::getStatus, shopBrandPageParam.getStatus());
        }
        if(ObjectUtil.isAllNotEmpty(shopBrandPageParam.getSortField(), shopBrandPageParam.getSortOrder())) {
            CommonSortOrderEnum.validate(shopBrandPageParam.getSortOrder());
            queryWrapper.orderBy(true, shopBrandPageParam.getSortOrder().equals(CommonSortOrderEnum.ASC.getValue()),
                    StrUtil.toUnderlineCase(shopBrandPageParam.getSortField()));
        } else {
            queryWrapper.lambda().orderByAsc(ShopBrand::getSortCode);
        }
        // 校验数据范围
        List<String> loginUserDataScope = StpLoginUserUtil.getLoginUserDataScope();
        if(loginUserDataScope != null && loginUserDataScope.isEmpty()) {
            return new Page<>();
        }
        if(ObjectUtil.isNotEmpty(loginUserDataScope)) {
            // 根据业务需要，取消下面注释并修改为实际的数据范围字段，例如：orgId
            // CommonSqlUtil.scopeIn(queryWrapper.lambda(), ShopBrand::getOrgId, StpUtil.getLoginIdAsString(), CommonServletUtil.getRequest().getServletPath());
        }
        return this.page(CommonPageRequest.defaultPage(), queryWrapper);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void add(ShopBrandAddParam shopBrandAddParam) {
        ShopBrand shopBrand = BeanUtil.toBean(shopBrandAddParam, ShopBrand.class);
        // 校验数据范围
        List<String> loginUserDataScope = StpLoginUserUtil.getLoginUserDataScope();
        if(loginUserDataScope != null && loginUserDataScope.isEmpty()) {
            throw new CommonException("您没有权限增加品牌维护");
        }
        if(ObjectUtil.isNotEmpty(loginUserDataScope)) {
            // 根据业务需要，取消下面注释并修改为实际的数据范围字段，例如：orgId
            // if(!loginUserDataScope.contains(shopBrand.getOrgId())) {
            //     throw new CommonException("您没有权限在该机构下增加品牌维护");
            // }
        }

        this.save(shopBrand);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void edit(ShopBrandEditParam shopBrandEditParam) {
        ShopBrand shopBrand = this.queryEntity(shopBrandEditParam.getId());
        BeanUtil.copyProperties(shopBrandEditParam, shopBrand);
        // 校验数据范围
        List<String> loginUserDataScope = StpLoginUserUtil.getLoginUserDataScope();
        if(loginUserDataScope != null && loginUserDataScope.isEmpty()) {
            throw new CommonException("您没有权限编辑品牌维护");
        }
        if(ObjectUtil.isNotEmpty(loginUserDataScope)) {
            // 根据业务需要，取消下面注释并修改为实际的数据范围字段，例如：orgId
            // if(!loginUserDataScope.contains(shopBrand.getOrgId())) {
            //     throw new CommonException("您没有权限编辑该机构下的品牌维护");
            // }
        }

        this.updateById(shopBrand);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void delete(List<ShopBrandIdParam> shopBrandIdParamList) {
        // 校验数据范围
        List<String> loginUserDataScope = StpLoginUserUtil.getLoginUserDataScope();
        if(loginUserDataScope != null && loginUserDataScope.isEmpty()) {
            throw new CommonException("您没有权限删除品牌维护");
        }
        if(ObjectUtil.isNotEmpty(loginUserDataScope)) {
            // 根据业务需要，取消下面注释并修改为实际的数据范围字段，例如对删除的记录进行数据范围校验
            // Set<String> orgIdSet = this.listByIds(CollStreamUtil.toList(shopBrandIdParamList, ShopBrandIdParam::getId))
            //         .stream().map(ShopBrand::getOrgId).collect(Collectors.toSet());
            // if(!new HashSet<>(loginUserDataScope).containsAll(orgIdSet)) {
            //     throw new CommonException("您没有权限删除这些机构下的品牌维护");
            // }
        }
        // 执行删除
        this.removeByIds(CollStreamUtil.toList(shopBrandIdParamList, ShopBrandIdParam::getId));
    }

    @Override
    public ShopBrand detail(ShopBrandIdParam shopBrandIdParam) {
        return this.queryEntity(shopBrandIdParam.getId());
    }

    @Override
    public ShopBrand queryEntity(Serializable id) {
        ShopBrand shopBrand = this.getById(id);
        if(ObjectUtil.isEmpty(shopBrand)) {
            throw new CommonException("品牌维护不存在，id值为：{}", id);
        }
        return shopBrand;
    }

    @Override
    public void downloadImportTemplate(HttpServletResponse response) throws IOException {
       File tempFile = null;
       try {
         List<ShopBrandEditParam> dataList = CollectionUtil.newArrayList();
         String fileName = "品牌维护导入模板_" + DateUtil.format(DateTime.now(), DatePattern.PURE_DATETIME_PATTERN) + ".xlsx";
         tempFile = FileUtil.file(FileUtil.getTmpDir() + FileUtil.FILE_SEPARATOR + fileName);
         EasyExcel.write(tempFile.getPath(), ShopBrandEditParam.class).sheet("品牌维护").doWrite(dataList);
         CommonDownloadUtil.download(tempFile, response);
       } catch (Exception e) {
         log.error(">>> 品牌维护导入模板下载失败：", e);
         CommonResponseUtil.renderError(response, "品牌维护导入模板下载失败");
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
                    FileUtil.FILE_SEPARATOR + "shopBrandImportTemplate.xlsx"));
            // 读取excel
            List<ShopBrandEditParam> shopBrandEditParamList =  EasyExcel.read(tempFile).head(ShopBrandEditParam.class).sheet()
                    .headRowNumber(1).doReadSync();
            List<ShopBrand> allDataList = this.list();
            for (int i = 0; i < shopBrandEditParamList.size(); i++) {
                JSONObject jsonObject = this.doImport(allDataList, shopBrandEditParamList.get(i), i);
                if(jsonObject.getBool("success")) {
                    successCount += 1;
                } else {
                    errorCount += 1;
                    errorDetail.add(jsonObject);
                }
            }
            return JSONUtil.createObj()
                    .set("totalCount", shopBrandEditParamList.size())
                    .set("successCount", successCount)
                    .set("errorCount", errorCount)
                    .set("errorDetail", errorDetail);
        } catch (Exception e) {
            log.error(">>> 品牌维护导入失败：", e);
            throw new CommonException("品牌维护导入失败");
        }
    }

    public JSONObject doImport(List<ShopBrand> allDataList, ShopBrandEditParam shopBrandEditParam, int i) {
        Long id = shopBrandEditParam.getId();
        if(ObjectUtil.hasEmpty(id)) {
            return JSONUtil.createObj().set("index", i + 1).set("success", false).set("msg", "必填字段存在空值");
        } else {
            try {
                int index = CollStreamUtil.toList(allDataList, ShopBrand::getId).indexOf(shopBrandEditParam.getId());
                ShopBrand shopBrand;
                boolean isAdd = false;
                if(index == -1) {
                    isAdd = true;
                    shopBrand = new ShopBrand();
                } else {
                    shopBrand = allDataList.get(index);
                }
                BeanUtil.copyProperties(shopBrandEditParam, shopBrand);
                if(isAdd) {
                    allDataList.add(shopBrand);
                } else {
                    allDataList.remove(index);
                    allDataList.add(index, shopBrand);
                }
                this.saveOrUpdate(shopBrand);
                return JSONUtil.createObj().set("success", true);
            } catch (Exception e) {
              log.error(">>> 数据导入异常：", e);
              return JSONUtil.createObj().set("success", false).set("index", i + 1).set("msg", "数据导入异常");
            }
        }
    }

    @Override
    public void exportData(List<ShopBrandIdParam> shopBrandIdParamList, HttpServletResponse response) throws IOException {
       File tempFile = null;
       try {
         List<ShopBrand> entityList;
         if(ObjectUtil.isNotEmpty(shopBrandIdParamList)) {
            List<Serializable> idList = CollStreamUtil.toList(shopBrandIdParamList, ShopBrandIdParam::getId);
            entityList = this.listByIds(idList);
         } else {
            entityList = this.list();
         }
         List<ShopBrandExportRow> dataList = entityList.stream().map(entity -> {
             ShopBrandExportRow row = new ShopBrandExportRow();
             row.setId(entity.getId());
             row.setBrandName(entity.getBrandName());
             row.setBrandLogo(entity.getBrandLogo());
             row.setSortCode(entity.getSortCode());
             row.setStatusLabel("ENABLE".equals(entity.getStatus()) ? "启用" : "禁用");
             row.setCreateTime(entity.getCreateTime());
             return row;
         }).collect(Collectors.toList());
         String fileName = "品牌维护_" + DateUtil.format(DateTime.now(), DatePattern.PURE_DATETIME_PATTERN) + ".xlsx";
         tempFile = FileUtil.file(FileUtil.getTmpDir() + FileUtil.FILE_SEPARATOR + fileName);
         EasyExcel.write(tempFile.getPath(), ShopBrandExportRow.class).sheet("品牌维护").doWrite(dataList);
         CommonDownloadUtil.download(tempFile, response);
       } catch (Exception e) {
         log.error(">>> 品牌维护导出失败：", e);
         CommonResponseUtil.renderError(response, "品牌维护导出失败");
       } finally {
         FileUtil.del(tempFile);
       }
    }
}
