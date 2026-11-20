/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.shop.modular.userfavorite.service.impl;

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
import jakarta.annotation.Resource;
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
import java.util.Map;
import java.util.stream.Collectors;
import vip.ql.member.api.MemberProfileApi;
import vip.ql.shop.modular.userfavorite.entity.ShopUserFavorite;
import vip.ql.shop.modular.userfavorite.mapper.ShopUserFavoriteMapper;
import vip.ql.shop.modular.userfavorite.param.ShopUserFavoriteAddParam;
import vip.ql.shop.modular.userfavorite.param.ShopUserFavoriteEditParam;
import vip.ql.shop.modular.userfavorite.param.ShopUserFavoriteExportRow;
import vip.ql.shop.modular.userfavorite.param.ShopUserFavoriteIdParam;
import vip.ql.shop.modular.userfavorite.param.ShopUserFavoritePageParam;
import vip.ql.shop.modular.userfavorite.service.ShopUserFavoriteService;

import vip.ql.common.util.CommonDownloadUtil;
import vip.ql.common.util.CommonResponseUtil;

import java.io.File;
import java.io.Serializable;
import java.io.IOException;
import java.util.List;
import java.util.Objects;

/**
 * 用户收藏Service接口实现类
 *
 * @author 百花缭乱
 **/
@Service
public class ShopUserFavoriteServiceImpl extends ServiceImpl<ShopUserFavoriteMapper, ShopUserFavorite> implements ShopUserFavoriteService {

    @Resource
    private MemberProfileApi memberProfileApi;

    @Override
    public Page<ShopUserFavorite> page(ShopUserFavoritePageParam shopUserFavoritePageParam) {
        QueryWrapper<ShopUserFavorite> queryWrapper = new QueryWrapper<ShopUserFavorite>().checkSqlInjection();
        if(ObjectUtil.isNotEmpty(shopUserFavoritePageParam.getUserId())) {
            // cid/手机号转内部 userId，对不上则筛空
            queryWrapper.lambda().eq(ShopUserFavorite::getUserId,
                    memberProfileApi.resolveForFilterLong(shopUserFavoritePageParam.getUserId()));
        }
        if(ObjectUtil.isNotEmpty(shopUserFavoritePageParam.getProductId())) {
            queryWrapper.lambda().eq(ShopUserFavorite::getProductId, shopUserFavoritePageParam.getProductId());
        }
        if(ObjectUtil.isAllNotEmpty(shopUserFavoritePageParam.getSortField(), shopUserFavoritePageParam.getSortOrder())) {
            CommonSortOrderEnum.validate(shopUserFavoritePageParam.getSortOrder());
            queryWrapper.orderBy(true, shopUserFavoritePageParam.getSortOrder().equals(CommonSortOrderEnum.ASC.getValue()),
                    StrUtil.toUnderlineCase(shopUserFavoritePageParam.getSortField()));
        } else {
            queryWrapper.lambda().orderByAsc(ShopUserFavorite::getId);
        }
        // 校验数据范围
        List<String> loginUserDataScope = StpLoginUserUtil.getLoginUserDataScope();
        if(loginUserDataScope != null && loginUserDataScope.isEmpty()) {
            return new Page<>();
        }
        if(ObjectUtil.isNotEmpty(loginUserDataScope)) {
            // 根据业务需要，取消下面注释并修改为实际的数据范围字段，例如：orgId
            // CommonSqlUtil.scopeIn(queryWrapper.lambda(), ShopUserFavorite::getOrgId, StpUtil.getLoginIdAsString(), CommonServletUtil.getRequest().getServletPath());
        }
        Page<ShopUserFavorite> page = this.page(CommonPageRequest.defaultPage(), queryWrapper);
        fillCid(page.getRecords());
        return page;
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void add(ShopUserFavoriteAddParam shopUserFavoriteAddParam) {
        resolveUserIdOrThrow(shopUserFavoriteAddParam.getUserId(), shopUserFavoriteAddParam::setUserId);
        ShopUserFavorite shopUserFavorite = BeanUtil.toBean(shopUserFavoriteAddParam, ShopUserFavorite.class);
        // 校验数据范围
        List<String> loginUserDataScope = StpLoginUserUtil.getLoginUserDataScope();
        if(loginUserDataScope != null && loginUserDataScope.isEmpty()) {
            throw new CommonException("您没有权限增加用户收藏");
        }
        if(ObjectUtil.isNotEmpty(loginUserDataScope)) {
            // 根据业务需要，取消下面注释并修改为实际的数据范围字段，例如：orgId
            // if(!loginUserDataScope.contains(shopUserFavorite.getOrgId())) {
            //     throw new CommonException("您没有权限在该机构下增加用户收藏");
            // }
        }

        this.save(shopUserFavorite);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void edit(ShopUserFavoriteEditParam shopUserFavoriteEditParam) {
        resolveUserIdOrThrow(shopUserFavoriteEditParam.getUserId(), shopUserFavoriteEditParam::setUserId);
        ShopUserFavorite shopUserFavorite = this.queryEntity(shopUserFavoriteEditParam.getId());
        BeanUtil.copyProperties(shopUserFavoriteEditParam, shopUserFavorite);
        // 校验数据范围
        List<String> loginUserDataScope = StpLoginUserUtil.getLoginUserDataScope();
        if(loginUserDataScope != null && loginUserDataScope.isEmpty()) {
            throw new CommonException("您没有权限编辑用户收藏");
        }
        if(ObjectUtil.isNotEmpty(loginUserDataScope)) {
            // 根据业务需要，取消下面注释并修改为实际的数据范围字段，例如：orgId
            // if(!loginUserDataScope.contains(shopUserFavorite.getOrgId())) {
            //     throw new CommonException("您没有权限编辑该机构下的用户收藏");
            // }
        }

        this.updateById(shopUserFavorite);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void delete(List<ShopUserFavoriteIdParam> shopUserFavoriteIdParamList) {
        // 校验数据范围
        List<String> loginUserDataScope = StpLoginUserUtil.getLoginUserDataScope();
        if(loginUserDataScope != null && loginUserDataScope.isEmpty()) {
            throw new CommonException("您没有权限删除用户收藏");
        }
        if(ObjectUtil.isNotEmpty(loginUserDataScope)) {
            // 根据业务需要，取消下面注释并修改为实际的数据范围字段，例如对删除的记录进行数据范围校验
            // Set<String> orgIdSet = this.listByIds(CollStreamUtil.toList(shopUserFavoriteIdParamList, ShopUserFavoriteIdParam::getId))
            //         .stream().map(ShopUserFavorite::getOrgId).collect(Collectors.toSet());
            // if(!new HashSet<>(loginUserDataScope).containsAll(orgIdSet)) {
            //     throw new CommonException("您没有权限删除这些机构下的用户收藏");
            // }
        }
        // 执行删除
        this.removeByIds(CollStreamUtil.toList(shopUserFavoriteIdParamList, ShopUserFavoriteIdParam::getId));
    }

    @Override
    public ShopUserFavorite detail(ShopUserFavoriteIdParam shopUserFavoriteIdParam) {
        ShopUserFavorite shopUserFavorite = this.queryEntity(shopUserFavoriteIdParam.getId());
        fillCid(List.of(shopUserFavorite));
        return shopUserFavorite;
    }

    @Override
    public ShopUserFavorite queryEntity(Serializable id) {
        ShopUserFavorite shopUserFavorite = this.getById(id);
        if(ObjectUtil.isEmpty(shopUserFavorite)) {
            throw new CommonException("用户收藏不存在，id值为：{}", id);
        }
        return shopUserFavorite;
    }

    /** 后台列表补 cid，方便按客户号核对。 */
    private void fillCid(List<ShopUserFavorite> records) {
        if (ObjectUtil.isEmpty(records)) {
            return;
        }
        Map<Long, Integer> cidMap = memberProfileApi.mapCidByLongIds(records.stream()
                .map(ShopUserFavorite::getUserId)
                .filter(Objects::nonNull).collect(Collectors.toList()));
        records.forEach(r -> r.setCid(cidMap.get(r.getUserId())));
    }

    /** 支持 cid/手机号入参，落库一律转内部 userId。 */
    private void resolveUserIdOrThrow(Long input, java.util.function.Consumer<Long> setter) {
        if (input == null) {
            return;
        }
        Long internalId = memberProfileApi.resolveToInternalIdLong(String.valueOf(input));
        if (internalId == null) {
            throw new CommonException("用户不存在：{}", input);
        }
        setter.accept(internalId);
    }

    @Override
    public void downloadImportTemplate(HttpServletResponse response) throws IOException {
       File tempFile = null;
       try {
         List<ShopUserFavoriteEditParam> dataList = CollectionUtil.newArrayList();
         String fileName = "用户收藏导入模板_" + DateUtil.format(DateTime.now(), DatePattern.PURE_DATETIME_PATTERN) + ".xlsx";
         tempFile = FileUtil.file(FileUtil.getTmpDir() + FileUtil.FILE_SEPARATOR + fileName);
         EasyExcel.write(tempFile.getPath(), ShopUserFavoriteEditParam.class).sheet("用户收藏").doWrite(dataList);
         CommonDownloadUtil.download(tempFile, response);
       } catch (Exception e) {
         log.error(">>> 用户收藏导入模板下载失败：", e);
         CommonResponseUtil.renderError(response, "用户收藏导入模板下载失败");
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
                    FileUtil.FILE_SEPARATOR + "shopUserFavoriteImportTemplate.xlsx"));
            // 读取excel
            List<ShopUserFavoriteEditParam> shopUserFavoriteEditParamList =  EasyExcel.read(tempFile).head(ShopUserFavoriteEditParam.class).sheet()
                    .headRowNumber(1).doReadSync();
            List<ShopUserFavorite> allDataList = this.list();
            for (int i = 0; i < shopUserFavoriteEditParamList.size(); i++) {
                JSONObject jsonObject = this.doImport(allDataList, shopUserFavoriteEditParamList.get(i), i);
                if(jsonObject.getBool("success")) {
                    successCount += 1;
                } else {
                    errorCount += 1;
                    errorDetail.add(jsonObject);
                }
            }
            return JSONUtil.createObj()
                    .set("totalCount", shopUserFavoriteEditParamList.size())
                    .set("successCount", successCount)
                    .set("errorCount", errorCount)
                    .set("errorDetail", errorDetail);
        } catch (Exception e) {
            log.error(">>> 用户收藏导入失败：", e);
            throw new CommonException("用户收藏导入失败");
        }
    }

    public JSONObject doImport(List<ShopUserFavorite> allDataList, ShopUserFavoriteEditParam shopUserFavoriteEditParam, int i) {
        Long id = shopUserFavoriteEditParam.getId();
        if(ObjectUtil.hasEmpty(id)) {
            return JSONUtil.createObj().set("index", i + 1).set("success", false).set("msg", "必填字段存在空值");
        } else {
            try {
                int index = CollStreamUtil.toList(allDataList, ShopUserFavorite::getId).indexOf(shopUserFavoriteEditParam.getId());
                ShopUserFavorite shopUserFavorite;
                boolean isAdd = false;
                if(index == -1) {
                    isAdd = true;
                    shopUserFavorite = new ShopUserFavorite();
                } else {
                    shopUserFavorite = allDataList.get(index);
                }
                BeanUtil.copyProperties(shopUserFavoriteEditParam, shopUserFavorite);
                resolveUserIdOrThrow(shopUserFavorite.getUserId(), shopUserFavorite::setUserId);
                if(isAdd) {
                    allDataList.add(shopUserFavorite);
                } else {
                    allDataList.remove(index);
                    allDataList.add(index, shopUserFavorite);
                }
                this.saveOrUpdate(shopUserFavorite);
                return JSONUtil.createObj().set("success", true);
            } catch (Exception e) {
              log.error(">>> 数据导入异常：", e);
              return JSONUtil.createObj().set("success", false).set("index", i + 1).set("msg", "数据导入异常");
            }
        }
    }

    @Override
    public void exportData(List<ShopUserFavoriteIdParam> shopUserFavoriteIdParamList, HttpServletResponse response) throws IOException {
       File tempFile = null;
       try {
         List<ShopUserFavorite> entityList;
         if(ObjectUtil.isNotEmpty(shopUserFavoriteIdParamList)) {
            List<Serializable> idList = CollStreamUtil.toList(shopUserFavoriteIdParamList, ShopUserFavoriteIdParam::getId);
            entityList = this.listByIds(idList);
         } else {
            entityList = this.list();
         }
         fillCid(entityList);
         List<ShopUserFavoriteExportRow> dataList = entityList.stream().map(entity -> {
             ShopUserFavoriteExportRow row = new ShopUserFavoriteExportRow();
             row.setId(entity.getId());
             row.setCid(entity.getCid());
             row.setUserId(entity.getUserId());
             row.setProductId(entity.getProductId());
             row.setCreateTime(entity.getCreateTime());
             return row;
         }).collect(Collectors.toList());
         String fileName = "用户收藏_" + DateUtil.format(DateTime.now(), DatePattern.PURE_DATETIME_PATTERN) + ".xlsx";
         tempFile = FileUtil.file(FileUtil.getTmpDir() + FileUtil.FILE_SEPARATOR + fileName);
         EasyExcel.write(tempFile.getPath(), ShopUserFavoriteExportRow.class).sheet("用户收藏").doWrite(dataList);
         CommonDownloadUtil.download(tempFile, response);
       } catch (Exception e) {
         log.error(">>> 用户收藏导出失败：", e);
         CommonResponseUtil.renderError(response, "用户收藏导出失败");
       } finally {
         FileUtil.del(tempFile);
       }
    }
}
