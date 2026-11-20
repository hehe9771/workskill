/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.shop.modular.productcategory.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.collection.CollStreamUtil;
import cn.hutool.core.date.DatePattern;
import cn.hutool.core.date.DateTime;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.io.FileUtil;
import cn.hutool.core.lang.tree.Tree;
import cn.hutool.core.lang.tree.TreeNode;
import cn.hutool.core.lang.tree.TreeUtil;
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
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Date;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.Set;
import java.util.stream.Collectors;
import vip.ql.shop.modular.product.entity.ShopProduct;
import vip.ql.shop.modular.product.mapper.ShopProductMapper;
import vip.ql.shop.modular.productcategory.ShopProductCategoryVisibility;
import vip.ql.shop.modular.productcategory.entity.ShopProductCategory;
import vip.ql.shop.modular.productcategory.mapper.ShopProductCategoryMapper;
import vip.ql.shop.modular.productcategory.param.ShopProductCategoryAddParam;
import vip.ql.shop.modular.productcategory.param.ShopProductCategoryEditParam;
import vip.ql.shop.modular.productcategory.param.ShopProductCategoryExportRow;
import vip.ql.shop.modular.productcategory.param.ShopProductCategoryIdParam;
import vip.ql.shop.modular.productcategory.param.ShopProductCategoryPageParam;
import vip.ql.shop.modular.productcategory.service.ShopProductCategoryService;

import vip.ql.common.util.CommonDownloadUtil;
import vip.ql.common.util.CommonResponseUtil;

import jakarta.annotation.Resource;
import java.io.File;
import java.io.Serializable;
import java.io.IOException;
import java.util.List;

/**
 * 商品分类Service接口实现类
 *
 * @author 百花缭乱
 **/
@Service
public class ShopProductCategoryServiceImpl extends ServiceImpl<ShopProductCategoryMapper, ShopProductCategory> implements ShopProductCategoryService {

    @Resource
    private ShopProductMapper shopProductMapper;

    @Override
    public Page<ShopProductCategory> page(ShopProductCategoryPageParam shopProductCategoryPageParam) {
        QueryWrapper<ShopProductCategory> queryWrapper = new QueryWrapper<ShopProductCategory>().checkSqlInjection();
        if(ObjectUtil.isNotEmpty(shopProductCategoryPageParam.getCategoryName())) {
            queryWrapper.lambda().like(ShopProductCategory::getCategoryName, shopProductCategoryPageParam.getCategoryName());
        }
        if(ObjectUtil.isNotEmpty(shopProductCategoryPageParam.getLevel())) {
            queryWrapper.lambda().eq(ShopProductCategory::getLevel, shopProductCategoryPageParam.getLevel());
        }
        if(ObjectUtil.isNotEmpty(shopProductCategoryPageParam.getStatus())) {
            queryWrapper.lambda().eq(ShopProductCategory::getStatus, shopProductCategoryPageParam.getStatus());
        }
        // 父级字段过滤
        if(ObjectUtil.isNotEmpty(shopProductCategoryPageParam.getParentId())) {
            queryWrapper.lambda().eq(ShopProductCategory::getParentId, shopProductCategoryPageParam.getParentId());
        }
        if(ObjectUtil.isAllNotEmpty(shopProductCategoryPageParam.getSortField(), shopProductCategoryPageParam.getSortOrder())) {
            CommonSortOrderEnum.validate(shopProductCategoryPageParam.getSortOrder());
            queryWrapper.orderBy(true, shopProductCategoryPageParam.getSortOrder().equals(CommonSortOrderEnum.ASC.getValue()),
                    StrUtil.toUnderlineCase(shopProductCategoryPageParam.getSortField()));
        } else {
            queryWrapper.lambda().orderByAsc(ShopProductCategory::getSortCode)
                    .orderByDesc(ShopProductCategory::getCreateTime);
        }
        // 校验数据范围
        List<String> loginUserDataScope = StpLoginUserUtil.getLoginUserDataScope();
        if(loginUserDataScope != null && loginUserDataScope.isEmpty()) {
            return new Page<>();
        }
        if(ObjectUtil.isNotEmpty(loginUserDataScope)) {
            // 根据业务需要，取消下面注释并修改为实际的数据范围字段，例如：orgId
            // CommonSqlUtil.scopeIn(queryWrapper.lambda(), ShopProductCategory::getOrgId, StpUtil.getLoginIdAsString(), CommonServletUtil.getRequest().getServletPath());
        }
        return this.page(CommonPageRequest.defaultPage(), queryWrapper);
    }

    /**
     * 分类树：searchKey 非 null 走全量搜索；没 parentId 返回整树；有则懒加载一层。
     */
    @Override
    public List<JSONObject> tree(ShopProductCategoryPageParam shopProductCategoryPageParam) {
        // searchKey 非 null：搜索/全量嵌套树（空字符串=全量）
        if (shopProductCategoryPageParam.getSearchKey() != null) {
            return this.treeSearch(shopProductCategoryPageParam.getSearchKey());
        }
        // 未指定 parentId：默认返回完整嵌套树（管理端/客户端常用）
        if (ObjectUtil.isEmpty(shopProductCategoryPageParam.getParentId())) {
            return this.treeSearch("");
        }
        // 懒加载：按父级过滤当前层
        LambdaQueryWrapper<ShopProductCategory> lambdaQueryWrapper = new LambdaQueryWrapper<>();
        if(ObjectUtil.isNotEmpty(shopProductCategoryPageParam.getParentId())) {
            lambdaQueryWrapper.eq(ShopProductCategory::getParentId, shopProductCategoryPageParam.getParentId());
        } else {
            lambdaQueryWrapper.and(wrapper -> wrapper.isNull(ShopProductCategory::getParentId)
                    .or().eq(ShopProductCategory::getParentId, 0L));
        }
        lambdaQueryWrapper.orderByAsc(ShopProductCategory::getSortCode).orderByDesc(ShopProductCategory::getCreateTime);
        List<ShopProductCategory> list = this.list(lambdaQueryWrapper);
        if (ObjectUtil.isEmpty(list)) {
            return CollectionUtil.newArrayList();
        }
        // 批量判断哪些节点还有下级
        List<Long> ids = list.stream().map(ShopProductCategory::getId).collect(Collectors.toList());
        Set<Long> hasChildrenParentIds = this.list(new LambdaQueryWrapper<ShopProductCategory>()
                        .select(ShopProductCategory::getParentId)
                        .in(ShopProductCategory::getParentId, ids))
                .stream().map(ShopProductCategory::getParentId).collect(Collectors.toSet());
        return list.stream().map(item -> {
            JSONObject jsonObject = JSONUtil.parseObj(item);
            jsonObject.set("key", item.getId());
            jsonObject.set("title", item.getCategoryName());
            jsonObject.set("isLeaf", !hasChildrenParentIds.contains(item.getId()));
            return jsonObject;
        }).collect(Collectors.toList());
    }

    /** 只出启用分类，且上级也都启用。父级禁用时，下面仍启用的子分类也不给 C 端。 */
    @Override
    public List<ShopProductCategory> clientList() {
        List<ShopProductCategory> all = this.lambdaQuery()
                .orderByAsc(ShopProductCategory::getSortCode)
                .orderByAsc(ShopProductCategory::getId)
                .list();
        return ShopProductCategoryVisibility.enabledBranch(all);
    }

    /**
     * 全量搜索模式，返回嵌套树结构
     * searchKey为空字符串时返回全量树，非空时按关键字过滤（包含匹配节点及其所有祖先）
     */
    private List<JSONObject> treeSearch(String searchKey) {
        List<ShopProductCategory> allList = this.list();
        List<ShopProductCategory> filteredList;
        if (ObjectUtil.isNotEmpty(searchKey)) {
            // 找到所有匹配节点及其祖先
            Set<Long> neededIds = CollectionUtil.newLinkedHashSet();
            allList.stream()
                    .filter(item -> StrUtil.containsIgnoreCase(
                            ObjectUtil.isEmpty(item.getCategoryName()) ? "" : item.getCategoryName().toString(),
                            searchKey))
                    .forEach(item -> {
                        // 沿parentId向上收集所有祖先
                        Long currentId = item.getId();
                        while (currentId != null && currentId != 0L) {
                            if (!neededIds.add(currentId)) break;
                            Long finalCurrentId = currentId;
                            currentId = allList.stream()
                                    .filter(p -> finalCurrentId.equals(p.getId()))
                                    .map(ShopProductCategory::getParentId)
                                    .findFirst().orElse(null);
                        }
                    });
            filteredList = allList.stream()
                    .filter(item -> neededIds.contains(item.getId()))
                    .collect(Collectors.toList());
        } else {
            filteredList = allList;
        }
        filteredList.sort(Comparator.comparing(ShopProductCategory::getId));
        List<TreeNode<Long>> treeNodeList = filteredList.stream().map(item -> {
            JSONObject extra = JSONUtil.parseObj(item);
            extra.set("key", item.getId());
            extra.set("title", item.getCategoryName());
            return new TreeNode<>(item.getId(),
                    ObjectUtil.isEmpty(item.getParentId()) ? 0L : item.getParentId(),
                    ObjectUtil.isEmpty(item.getCategoryName()) ? "" : item.getCategoryName().toString(),
                    0).setExtra(extra);
        }).collect(Collectors.toList());
        List<Tree<Long>> treeList = TreeUtil.build(treeNodeList, 0L);
        List<JSONObject> result = JSONUtil.toList(JSONUtil.parseArray(treeList), JSONObject.class);
        markLeafNodes(result);
        return result;
    }

    /**
     * 递归标记叶子节点
     */
    private void markLeafNodes(List<JSONObject> nodes) {
        if (nodes == null) return;
        for (JSONObject node : nodes) {
            List<JSONObject> children = node.getBeanList("children", JSONObject.class);
            if (children == null || children.isEmpty()) {
                node.set("isLeaf", true);
                node.remove("children");
            } else {
                node.set("isLeaf", false);
                markLeafNodes(children);
            }
        }
    }

    /**
     * 回显祖先链时带上每层兄弟节点，方便级联选择器展开。
     */
    @Override
    public List<JSONObject> getAncestorNodes(List<Long> idList) {
        if (ObjectUtil.isEmpty(idList)) {
            return CollectionUtil.newArrayList();
        }
        List<ShopProductCategory> allList = this.list();
        // 收集所有需要的节点（已选节点 + 所有祖先），用LinkedHashSet去重保序
        Set<Long> ancestorIdSet = new LinkedHashSet<>();
        for (Long id : idList) {
            Long currentId = id;
            while (currentId != null && currentId != 0L) {
                if (!ancestorIdSet.add(currentId)) break;
                Long finalCurrentId = currentId;
                currentId = allList.stream()
                        .filter(item -> finalCurrentId.equals(item.getId()))
                        .map(ShopProductCategory::getParentId)
                        .findFirst().orElse(null);
            }
        }
        if (ObjectUtil.isEmpty(ancestorIdSet)) {
            return CollectionUtil.newArrayList();
        }
        // 收集祖先链上每个节点的parentId，用于补充同级兄弟节点
        Set<Long> ancestorParentIds = new HashSet<>();
        for (ShopProductCategory item : allList) {
            if (ancestorIdSet.contains(item.getId())) {
                Long pid = item.getParentId();
                if (pid != null) {
                    ancestorParentIds.add(pid);
                }
            }
        }
        // 最终需要的节点 = 祖先节点 + 每层祖先的兄弟节点（同parentId的节点）
        Set<Long> neededIdSet = new LinkedHashSet<>(ancestorIdSet);
        for (ShopProductCategory item : allList) {
            Long pid = item.getParentId();
            if (pid != null && ancestorParentIds.contains(pid)) {
                neededIdSet.add(item.getId());
            }
        }
        // 取出这些节点并判断是否有子节点
        List<ShopProductCategory> resultList = allList.stream()
                .filter(item -> neededIdSet.contains(item.getId()))
                .collect(Collectors.toList());
        List<Long> resultIds = resultList.stream().map(ShopProductCategory::getId).collect(Collectors.toList());
        Set<Long> hasChildrenParentIds = this.list(new LambdaQueryWrapper<ShopProductCategory>()
                        .select(ShopProductCategory::getParentId)
                        .in(ShopProductCategory::getParentId, resultIds))
                .stream().map(ShopProductCategory::getParentId).collect(Collectors.toSet());
        return resultList.stream().map(item -> {
            JSONObject jsonObject = JSONUtil.parseObj(item);
            jsonObject.set("key", item.getId());
            jsonObject.set("title", item.getCategoryName());
            jsonObject.set("isLeaf", !hasChildrenParentIds.contains(item.getId()));
            return jsonObject;
        }).collect(Collectors.toList());
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void add(ShopProductCategoryAddParam shopProductCategoryAddParam) {
        ShopProductCategory shopProductCategory = BeanUtil.toBean(shopProductCategoryAddParam, ShopProductCategory.class);
        // 自动计算分类层级
        shopProductCategory.setLevel(calcLevel(shopProductCategory.getParentId()));
        // 校验数据范围
        List<String> loginUserDataScope = StpLoginUserUtil.getLoginUserDataScope();
        if(loginUserDataScope != null && loginUserDataScope.isEmpty()) {
            throw new CommonException("您没有权限增加商品分类");
        }
        if(ObjectUtil.isNotEmpty(loginUserDataScope)) {
            // 根据业务需要，取消下面注释并修改为实际的数据范围字段，例如：orgId
            // if(!loginUserDataScope.contains(shopProductCategory.getOrgId())) {
            //     throw new CommonException("您没有权限在该机构下增加商品分类");
            // }
        }

        this.save(shopProductCategory);
    }

    /** 父级空或 0 当一级；父级找不到也当一级，避免脏数据把新增卡死。 */
    private Integer calcLevel(Long parentId) {
        if (parentId == null || parentId == 0L) {
            return 1;
        }
        ShopProductCategory parent = this.getById(parentId);
        if (parent == null || parent.getLevel() == null) {
            return 1;
        }
        return parent.getLevel() + 1;
    }

    /** 改父级才重算 level，避免每次编辑都动层级。 */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public void edit(ShopProductCategoryEditParam shopProductCategoryEditParam) {
        ShopProductCategory shopProductCategory = this.queryEntity(shopProductCategoryEditParam.getId());
        Long oldParentId = shopProductCategory.getParentId();
        BeanUtil.copyProperties(shopProductCategoryEditParam, shopProductCategory);
        // 如果父级发生了变化，自动重新计算分类层级
        if (!ObjectUtil.equals(oldParentId, shopProductCategory.getParentId())) {
            shopProductCategory.setLevel(calcLevel(shopProductCategory.getParentId()));
        }
        // 校验数据范围
        List<String> loginUserDataScope = StpLoginUserUtil.getLoginUserDataScope();
        if(loginUserDataScope != null && loginUserDataScope.isEmpty()) {
            throw new CommonException("您没有权限编辑商品分类");
        }
        if(ObjectUtil.isNotEmpty(loginUserDataScope)) {
            // 根据业务需要，取消下面注释并修改为实际的数据范围字段，例如：orgId
            // if(!loginUserDataScope.contains(shopProductCategory.getOrgId())) {
            //     throw new CommonException("您没有权限编辑该机构下的商品分类");
            // }
        }

        this.updateById(shopProductCategory);
    }

    /** 有子分类或仍挂商品时不能删。 */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public void delete(List<ShopProductCategoryIdParam> shopProductCategoryIdParamList) {
        // 校验数据范围
        List<String> loginUserDataScope = StpLoginUserUtil.getLoginUserDataScope();
        if(loginUserDataScope != null && loginUserDataScope.isEmpty()) {
            throw new CommonException("您没有权限删除商品分类");
        }
        if(ObjectUtil.isNotEmpty(loginUserDataScope)) {
            // 根据业务需要，取消下面注释并修改为实际的数据范围字段，例如对删除的记录进行数据范围校验
            // Set<String> orgIdSet = this.listByIds(CollStreamUtil.toList(shopProductCategoryIdParamList, ShopProductCategoryIdParam::getId))
            //         .stream().map(ShopProductCategory::getOrgId).collect(Collectors.toSet());
            // if(!new HashSet<>(loginUserDataScope).containsAll(orgIdSet)) {
            //     throw new CommonException("您没有权限删除这些机构下的商品分类");
            // }
        }
        for (ShopProductCategoryIdParam idParam : shopProductCategoryIdParamList) {
            ShopProductCategory category = this.queryEntity(idParam.getId());
            long childCount = this.count(new LambdaQueryWrapper<ShopProductCategory>()
                    .eq(ShopProductCategory::getParentId, idParam.getId()));
            if (childCount > 0) {
                throw new CommonException("请先删除「{}」下的子分类", category.getCategoryName());
            }
            long productCount = shopProductMapper.selectCount(new LambdaQueryWrapper<ShopProduct>()
                    .eq(ShopProduct::getCategoryId, idParam.getId()));
            if (productCount > 0) {
                throw new CommonException("分类「{}」下仍有商品，无法删除", category.getCategoryName());
            }
        }
        // 执行删除
        this.removeByIds(CollStreamUtil.toList(shopProductCategoryIdParamList, ShopProductCategoryIdParam::getId));
    }

    @Override
    public ShopProductCategory detail(ShopProductCategoryIdParam shopProductCategoryIdParam) {
        return this.queryEntity(shopProductCategoryIdParam.getId());
    }

    @Override
    public ShopProductCategory queryEntity(Serializable id) {
        ShopProductCategory shopProductCategory = this.getById(id);
        if(ObjectUtil.isEmpty(shopProductCategory)) {
            throw new CommonException("商品分类不存在，id值为：{}", id);
        }
        return shopProductCategory;
    }

    @Override
    public void downloadImportTemplate(HttpServletResponse response) throws IOException {
       File tempFile = null;
       try {
         List<ShopProductCategoryEditParam> dataList = CollectionUtil.newArrayList();
         String fileName = "商品分类导入模板_" + DateUtil.format(DateTime.now(), DatePattern.PURE_DATETIME_PATTERN) + ".xlsx";
         tempFile = FileUtil.file(FileUtil.getTmpDir() + FileUtil.FILE_SEPARATOR + fileName);
         EasyExcel.write(tempFile.getPath(), ShopProductCategoryEditParam.class).sheet("商品分类").doWrite(dataList);
         CommonDownloadUtil.download(tempFile, response);
       } catch (Exception e) {
         log.error(">>> 商品分类导入模板下载失败：", e);
         CommonResponseUtil.renderError(response, "商品分类导入模板下载失败");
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
                    FileUtil.FILE_SEPARATOR + "shopProductCategoryImportTemplate.xlsx"));
            // 读取excel
            List<ShopProductCategoryEditParam> shopProductCategoryEditParamList =  EasyExcel.read(tempFile).head(ShopProductCategoryEditParam.class).sheet()
                    .headRowNumber(1).doReadSync();
            List<ShopProductCategory> allDataList = this.list();
            for (int i = 0; i < shopProductCategoryEditParamList.size(); i++) {
                JSONObject jsonObject = this.doImport(allDataList, shopProductCategoryEditParamList.get(i), i);
                if(jsonObject.getBool("success")) {
                    successCount += 1;
                } else {
                    errorCount += 1;
                    errorDetail.add(jsonObject);
                }
            }
            return JSONUtil.createObj()
                    .set("totalCount", shopProductCategoryEditParamList.size())
                    .set("successCount", successCount)
                    .set("errorCount", errorCount)
                    .set("errorDetail", errorDetail);
        } catch (Exception e) {
            log.error(">>> 商品分类导入失败：", e);
            throw new CommonException("商品分类导入失败");
        }
    }

    public JSONObject doImport(List<ShopProductCategory> allDataList, ShopProductCategoryEditParam shopProductCategoryEditParam, int i) {
        Long id = shopProductCategoryEditParam.getId();
        Long parentId = shopProductCategoryEditParam.getParentId();
        if(ObjectUtil.hasEmpty(id, parentId)) {
            return JSONUtil.createObj().set("index", i + 1).set("success", false).set("msg", "必填字段存在空值");
        } else {
            try {
                int index = CollStreamUtil.toList(allDataList, ShopProductCategory::getId).indexOf(shopProductCategoryEditParam.getId());
                ShopProductCategory shopProductCategory;
                boolean isAdd = false;
                if(index == -1) {
                    isAdd = true;
                    shopProductCategory = new ShopProductCategory();
                } else {
                    shopProductCategory = allDataList.get(index);
                }
                BeanUtil.copyProperties(shopProductCategoryEditParam, shopProductCategory);
                if(isAdd) {
                    allDataList.add(shopProductCategory);
                } else {
                    allDataList.remove(index);
                    allDataList.add(index, shopProductCategory);
                }
                this.saveOrUpdate(shopProductCategory);
                return JSONUtil.createObj().set("success", true);
            } catch (Exception e) {
              log.error(">>> 数据导入异常：", e);
              return JSONUtil.createObj().set("success", false).set("index", i + 1).set("msg", "数据导入异常");
            }
        }
    }

    @Override
    public void exportData(List<ShopProductCategoryIdParam> shopProductCategoryIdParamList, HttpServletResponse response) throws IOException {
       File tempFile = null;
       try {
         List<ShopProductCategory> entityList;
         if(ObjectUtil.isNotEmpty(shopProductCategoryIdParamList)) {
            List<Serializable> idList = CollStreamUtil.toList(shopProductCategoryIdParamList, ShopProductCategoryIdParam::getId);
            entityList = this.listByIds(idList);
         } else {
            entityList = this.list();
         }
         List<ShopProductCategoryExportRow> dataList = entityList.stream().map(entity -> {
             ShopProductCategoryExportRow row = new ShopProductCategoryExportRow();
             row.setId(entity.getId());
             row.setParentId(entity.getParentId());
             row.setCategoryName(entity.getCategoryName());
             row.setLevel(entity.getLevel());
             row.setSortCode(entity.getSortCode());
             row.setIcon(entity.getIcon());
             row.setActiveIcon(entity.getActiveIcon());
             row.setStatusLabel("ENABLE".equals(entity.getStatus()) ? "启用" : "禁用");
             row.setCreateTime(entity.getCreateTime());
             return row;
         }).collect(Collectors.toList());
         String fileName = "商品分类_" + DateUtil.format(DateTime.now(), DatePattern.PURE_DATETIME_PATTERN) + ".xlsx";
         tempFile = FileUtil.file(FileUtil.getTmpDir() + FileUtil.FILE_SEPARATOR + fileName);
         EasyExcel.write(tempFile.getPath(), ShopProductCategoryExportRow.class).sheet("商品分类").doWrite(dataList);
         CommonDownloadUtil.download(tempFile, response);
       } catch (Exception e) {
         log.error(">>> 商品分类导出失败：", e);
         CommonResponseUtil.renderError(response, "商品分类导出失败");
       } finally {
         FileUtil.del(tempFile);
       }
    }
}
