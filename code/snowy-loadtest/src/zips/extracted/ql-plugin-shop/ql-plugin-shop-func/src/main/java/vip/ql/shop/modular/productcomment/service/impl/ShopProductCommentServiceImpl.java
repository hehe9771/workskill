/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.shop.modular.productcomment.service.impl;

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
import vip.ql.shop.modular.productcomment.entity.ShopProductComment;
import vip.ql.shop.modular.productcomment.mapper.ShopProductCommentMapper;
import vip.ql.shop.modular.productcomment.param.ShopProductCommentAddParam;
import vip.ql.shop.modular.productcomment.param.ShopProductCommentEditParam;
import vip.ql.shop.modular.productcomment.param.ShopProductCommentExportRow;
import vip.ql.shop.modular.productcomment.param.ShopProductCommentIdParam;
import vip.ql.shop.modular.productcomment.param.ShopProductCommentPageParam;
import vip.ql.shop.modular.productcomment.service.ShopProductCommentService;

import vip.ql.common.util.CommonDownloadUtil;
import vip.ql.common.util.CommonResponseUtil;

import java.io.File;
import java.io.Serializable;
import java.io.IOException;
import java.util.List;
import java.util.Objects;

/**
 * 商品评论表Service接口实现类
 *
 * @author 百花缭乱
 **/
@Service
public class ShopProductCommentServiceImpl extends ServiceImpl<ShopProductCommentMapper, ShopProductComment> implements ShopProductCommentService {

    @Resource
    private MemberProfileApi memberProfileApi;

    @Override
    public Page<ShopProductComment> page(ShopProductCommentPageParam shopProductCommentPageParam) {
        QueryWrapper<ShopProductComment> queryWrapper = new QueryWrapper<ShopProductComment>().checkSqlInjection();
        if(ObjectUtil.isNotEmpty(shopProductCommentPageParam.getProductId())) {
            queryWrapper.lambda().eq(ShopProductComment::getProductId, shopProductCommentPageParam.getProductId());
        }
        if(ObjectUtil.isNotEmpty(shopProductCommentPageParam.getOrderId())) {
            queryWrapper.lambda().eq(ShopProductComment::getOrderId, shopProductCommentPageParam.getOrderId());
        }
        if(ObjectUtil.isNotEmpty(shopProductCommentPageParam.getUserId())) {
            // cid/手机号转内部 userId，对不上则筛空
            queryWrapper.lambda().eq(ShopProductComment::getUserId,
                    memberProfileApi.resolveForFilterLong(shopProductCommentPageParam.getUserId()));
        }
        if(ObjectUtil.isNotEmpty(shopProductCommentPageParam.getSkuId())) {
            queryWrapper.lambda().eq(ShopProductComment::getSkuId, shopProductCommentPageParam.getSkuId());
        }
        if(ObjectUtil.isNotEmpty(shopProductCommentPageParam.getIsVirtual())) {
            queryWrapper.lambda().eq(ShopProductComment::getIsVirtual, shopProductCommentPageParam.getIsVirtual());
        }
        if(ObjectUtil.isNotEmpty(shopProductCommentPageParam.getStatus())) {
            queryWrapper.lambda().eq(ShopProductComment::getStatus, shopProductCommentPageParam.getStatus());
        }
        if(ObjectUtil.isAllNotEmpty(shopProductCommentPageParam.getSortField(), shopProductCommentPageParam.getSortOrder())) {
            CommonSortOrderEnum.validate(shopProductCommentPageParam.getSortOrder());
            queryWrapper.orderBy(true, shopProductCommentPageParam.getSortOrder().equals(CommonSortOrderEnum.ASC.getValue()),
                    StrUtil.toUnderlineCase(shopProductCommentPageParam.getSortField()));
        } else {
            queryWrapper.lambda().orderByAsc(ShopProductComment::getId);
        }
        // 校验数据范围
        List<String> loginUserDataScope = StpLoginUserUtil.getLoginUserDataScope();
        if(loginUserDataScope != null && loginUserDataScope.isEmpty()) {
            return new Page<>();
        }
        if(ObjectUtil.isNotEmpty(loginUserDataScope)) {
            // 根据业务需要，取消下面注释并修改为实际的数据范围字段，例如：orgId
            // CommonSqlUtil.scopeIn(queryWrapper.lambda(), ShopProductComment::getOrgId, StpUtil.getLoginIdAsString(), CommonServletUtil.getRequest().getServletPath());
        }
        Page<ShopProductComment> page = this.page(CommonPageRequest.defaultPage(), queryWrapper);
        fillCid(page.getRecords());
        return page;
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void add(ShopProductCommentAddParam shopProductCommentAddParam) {
        resolveUserIdOrThrow(shopProductCommentAddParam.getUserId(), shopProductCommentAddParam::setUserId);
        ShopProductComment shopProductComment = BeanUtil.toBean(shopProductCommentAddParam, ShopProductComment.class);
        // 校验数据范围
        List<String> loginUserDataScope = StpLoginUserUtil.getLoginUserDataScope();
        if(loginUserDataScope != null && loginUserDataScope.isEmpty()) {
            throw new CommonException("您没有权限增加商品评论表");
        }
        if(ObjectUtil.isNotEmpty(loginUserDataScope)) {
            // 根据业务需要，取消下面注释并修改为实际的数据范围字段，例如：orgId
            // if(!loginUserDataScope.contains(shopProductComment.getOrgId())) {
            //     throw new CommonException("您没有权限在该机构下增加商品评论表");
            // }
        }

        this.save(shopProductComment);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void edit(ShopProductCommentEditParam shopProductCommentEditParam) {
        resolveUserIdOrThrow(shopProductCommentEditParam.getUserId(), shopProductCommentEditParam::setUserId);
        ShopProductComment shopProductComment = this.queryEntity(shopProductCommentEditParam.getId());
        BeanUtil.copyProperties(shopProductCommentEditParam, shopProductComment);
        // 校验数据范围
        List<String> loginUserDataScope = StpLoginUserUtil.getLoginUserDataScope();
        if(loginUserDataScope != null && loginUserDataScope.isEmpty()) {
            throw new CommonException("您没有权限编辑商品评论表");
        }
        if(ObjectUtil.isNotEmpty(loginUserDataScope)) {
            // 根据业务需要，取消下面注释并修改为实际的数据范围字段，例如：orgId
            // if(!loginUserDataScope.contains(shopProductComment.getOrgId())) {
            //     throw new CommonException("您没有权限编辑该机构下的商品评论表");
            // }
        }

        this.updateById(shopProductComment);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void delete(List<ShopProductCommentIdParam> shopProductCommentIdParamList) {
        // 校验数据范围
        List<String> loginUserDataScope = StpLoginUserUtil.getLoginUserDataScope();
        if(loginUserDataScope != null && loginUserDataScope.isEmpty()) {
            throw new CommonException("您没有权限删除商品评论表");
        }
        if(ObjectUtil.isNotEmpty(loginUserDataScope)) {
            // 根据业务需要，取消下面注释并修改为实际的数据范围字段，例如对删除的记录进行数据范围校验
            // Set<String> orgIdSet = this.listByIds(CollStreamUtil.toList(shopProductCommentIdParamList, ShopProductCommentIdParam::getId))
            //         .stream().map(ShopProductComment::getOrgId).collect(Collectors.toSet());
            // if(!new HashSet<>(loginUserDataScope).containsAll(orgIdSet)) {
            //     throw new CommonException("您没有权限删除这些机构下的商品评论表");
            // }
        }
        // 执行删除
        this.removeByIds(CollStreamUtil.toList(shopProductCommentIdParamList, ShopProductCommentIdParam::getId));
    }

    @Override
    public ShopProductComment detail(ShopProductCommentIdParam shopProductCommentIdParam) {
        ShopProductComment shopProductComment = this.queryEntity(shopProductCommentIdParam.getId());
        fillCid(List.of(shopProductComment));
        return shopProductComment;
    }

    @Override
    public ShopProductComment queryEntity(Serializable id) {
        ShopProductComment shopProductComment = this.getById(id);
        if(ObjectUtil.isEmpty(shopProductComment)) {
            throw new CommonException("商品评论表不存在，id值为：{}", id);
        }
        return shopProductComment;
    }

    /** 后台列表补 cid，方便按客户号核对。 */
    private void fillCid(List<ShopProductComment> records) {
        if (ObjectUtil.isEmpty(records)) {
            return;
        }
        Map<Long, Integer> cidMap = memberProfileApi.mapCidByLongIds(records.stream()
                .map(ShopProductComment::getUserId)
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
         List<ShopProductCommentEditParam> dataList = CollectionUtil.newArrayList();
         String fileName = "商品评论表导入模板_" + DateUtil.format(DateTime.now(), DatePattern.PURE_DATETIME_PATTERN) + ".xlsx";
         tempFile = FileUtil.file(FileUtil.getTmpDir() + FileUtil.FILE_SEPARATOR + fileName);
         EasyExcel.write(tempFile.getPath(), ShopProductCommentEditParam.class).sheet("商品评论表").doWrite(dataList);
         CommonDownloadUtil.download(tempFile, response);
       } catch (Exception e) {
         log.error(">>> 商品评论表导入模板下载失败：", e);
         CommonResponseUtil.renderError(response, "商品评论表导入模板下载失败");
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
                    FileUtil.FILE_SEPARATOR + "shopProductCommentImportTemplate.xlsx"));
            // 读取excel
            List<ShopProductCommentEditParam> shopProductCommentEditParamList =  EasyExcel.read(tempFile).head(ShopProductCommentEditParam.class).sheet()
                    .headRowNumber(1).doReadSync();
            List<ShopProductComment> allDataList = this.list();
            for (int i = 0; i < shopProductCommentEditParamList.size(); i++) {
                JSONObject jsonObject = this.doImport(allDataList, shopProductCommentEditParamList.get(i), i);
                if(jsonObject.getBool("success")) {
                    successCount += 1;
                } else {
                    errorCount += 1;
                    errorDetail.add(jsonObject);
                }
            }
            return JSONUtil.createObj()
                    .set("totalCount", shopProductCommentEditParamList.size())
                    .set("successCount", successCount)
                    .set("errorCount", errorCount)
                    .set("errorDetail", errorDetail);
        } catch (Exception e) {
            log.error(">>> 商品评论表导入失败：", e);
            throw new CommonException("商品评论表导入失败");
        }
    }

    public JSONObject doImport(List<ShopProductComment> allDataList, ShopProductCommentEditParam shopProductCommentEditParam, int i) {
        Long id = shopProductCommentEditParam.getId();
        Integer productScore = shopProductCommentEditParam.getProductScore();
        Integer logisticsScore = shopProductCommentEditParam.getLogisticsScore();
        Integer serviceScore = shopProductCommentEditParam.getServiceScore();
        if(ObjectUtil.hasEmpty(id, productScore, logisticsScore, serviceScore)) {
            return JSONUtil.createObj().set("index", i + 1).set("success", false).set("msg", "必填字段存在空值");
        } else {
            try {
                int index = CollStreamUtil.toList(allDataList, ShopProductComment::getId).indexOf(shopProductCommentEditParam.getId());
                ShopProductComment shopProductComment;
                boolean isAdd = false;
                if(index == -1) {
                    isAdd = true;
                    shopProductComment = new ShopProductComment();
                } else {
                    shopProductComment = allDataList.get(index);
                }
                BeanUtil.copyProperties(shopProductCommentEditParam, shopProductComment);
                resolveUserIdOrThrow(shopProductComment.getUserId(), shopProductComment::setUserId);
                if(isAdd) {
                    allDataList.add(shopProductComment);
                } else {
                    allDataList.remove(index);
                    allDataList.add(index, shopProductComment);
                }
                this.saveOrUpdate(shopProductComment);
                return JSONUtil.createObj().set("success", true);
            } catch (Exception e) {
              log.error(">>> 数据导入异常：", e);
              return JSONUtil.createObj().set("success", false).set("index", i + 1).set("msg", "数据导入异常");
            }
        }
    }

    @Override
    public void exportData(List<ShopProductCommentIdParam> shopProductCommentIdParamList, HttpServletResponse response) throws IOException {
       File tempFile = null;
       try {
         List<ShopProductComment> entityList;
         if(ObjectUtil.isNotEmpty(shopProductCommentIdParamList)) {
            List<Serializable> idList = CollStreamUtil.toList(shopProductCommentIdParamList, ShopProductCommentIdParam::getId);
            entityList = this.listByIds(idList);
         } else {
            entityList = this.list();
         }
         fillCid(entityList);
         List<ShopProductCommentExportRow> dataList = entityList.stream().map(entity -> {
             ShopProductCommentExportRow row = new ShopProductCommentExportRow();
             row.setId(entity.getId());
             row.setCreateTime(entity.getCreateTime());
             row.setProductId(entity.getProductId());
             row.setOrderId(entity.getOrderId());
             row.setCid(entity.getCid());
             row.setUserId(entity.getUserId());
             row.setSkuId(entity.getSkuId());
             row.setProductScore(entity.getProductScore());
             row.setLogisticsScore(entity.getLogisticsScore());
             row.setServiceScore(entity.getServiceScore());
             row.setContent(entity.getContent());
             row.setImages(entity.getImages());
             row.setIsVirtualLabel("Y".equals(entity.getIsVirtual()) ? "是" : "否");
             row.setAnonymousLabel("Y".equals(entity.getAnonymousFlag()) ? "是" : "否");
             row.setLikeCount(entity.getLikeCount());
             row.setReplyContent(entity.getReplyContent());
             row.setReplyTime(entity.getReplyTime());
             row.setStatusLabel("SHOW".equals(entity.getStatus()) ? "显示" : "隐藏");
             return row;
         }).collect(Collectors.toList());
         String fileName = "商品评论表_" + DateUtil.format(DateTime.now(), DatePattern.PURE_DATETIME_PATTERN) + ".xlsx";
         tempFile = FileUtil.file(FileUtil.getTmpDir() + FileUtil.FILE_SEPARATOR + fileName);
         EasyExcel.write(tempFile.getPath(), ShopProductCommentExportRow.class).sheet("商品评论表").doWrite(dataList);
         CommonDownloadUtil.download(tempFile, response);
       } catch (Exception e) {
         log.error(">>> 商品评论表导出失败：", e);
         CommonResponseUtil.renderError(response, "商品评论表导出失败");
       } finally {
         FileUtil.del(tempFile);
       }
    }
}
