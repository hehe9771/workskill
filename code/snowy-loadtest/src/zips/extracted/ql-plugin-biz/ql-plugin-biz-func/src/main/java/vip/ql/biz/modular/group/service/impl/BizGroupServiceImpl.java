/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.biz.modular.group.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollStreamUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vip.ql.auth.core.util.StpLoginUserUtil;
import vip.ql.biz.core.enums.BizDataTypeEnum;
import vip.ql.biz.modular.group.entity.BizGroup;
import vip.ql.biz.modular.group.mapper.BizGroupMapper;
import vip.ql.biz.modular.group.param.*;
import vip.ql.biz.modular.group.service.BizGroupService;
import vip.ql.biz.modular.org.entity.BizOrg;
import vip.ql.biz.modular.org.param.BizOrgSelectorTreeParam;
import vip.ql.biz.modular.org.service.BizOrgService;
import vip.ql.biz.modular.user.entity.BizUser;
import vip.ql.biz.modular.user.enums.BizUserStatusEnum;
import vip.ql.biz.modular.user.service.BizUserService;
import vip.ql.common.enums.CommonSortOrderEnum;
import vip.ql.common.exception.CommonException;
import vip.ql.common.listener.CommonDataChangeEventCenter;
import vip.ql.common.page.CommonPageRequest;
import vip.ql.common.util.CommonSqlUtil;
import vip.ql.sys.api.SysGroupApi;

import java.util.List;

/**
 * 用户组Service接口实现类
 *
 * @author yubaoshan
 **/
@Service
public class BizGroupServiceImpl extends ServiceImpl<BizGroupMapper, BizGroup> implements BizGroupService {

    @Resource
    private SysGroupApi sysGroupApi;

    @Resource
    private BizUserService bizUserService;

    @Resource
    private BizOrgService bizOrgService;

    @Override
    public Page<BizGroup> page(BizGroupPageParam bizGroupPageParam) {
        QueryWrapper<BizGroup> queryWrapper = new QueryWrapper<BizGroup>().checkSqlInjection();
        if(ObjectUtil.isNotEmpty(bizGroupPageParam.getName())) {
            queryWrapper.lambda().like(BizGroup::getName, bizGroupPageParam.getName());
        }
        if(ObjectUtil.isAllNotEmpty(bizGroupPageParam.getSortField(), bizGroupPageParam.getSortOrder())) {
            CommonSortOrderEnum.validate(bizGroupPageParam.getSortOrder());
            queryWrapper.orderBy(true, bizGroupPageParam.getSortOrder().equals(CommonSortOrderEnum.ASC.getValue()),
                    StrUtil.toUnderlineCase(bizGroupPageParam.getSortField()));
        } else {
            queryWrapper.lambda().orderByAsc(BizGroup::getSortCode);
        }
        return this.page(CommonPageRequest.defaultPage(), queryWrapper);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void add(BizGroupAddParam bizGroupAddParam) {
        BizGroup bizGroup = BeanUtil.toBean(bizGroupAddParam, BizGroup.class);
        this.save(bizGroup);
        // 发布增加事件
        CommonDataChangeEventCenter.doAddWithData(BizDataTypeEnum.GROUP.getValue(), JSONUtil.createArray().put(bizGroup));
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void edit(BizGroupEditParam bizGroupEditParam) {
        BizGroup bizGroup = this.queryEntity(bizGroupEditParam.getId());
        BeanUtil.copyProperties(bizGroupEditParam, bizGroup);
        this.updateById(bizGroup);
        // 发布更新事件
        CommonDataChangeEventCenter.doUpdateWithData(BizDataTypeEnum.GROUP.getValue(), JSONUtil.createArray().put(bizGroup));
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void delete(List<BizGroupIdParam> bizGroupIdParamList) {
        List<String> groupIdList = CollStreamUtil.toList(bizGroupIdParamList, BizGroupIdParam::getId);
        // 执行删除
        this.removeByIds(groupIdList);
        // 发布删除事件
        CommonDataChangeEventCenter.doDeleteWithDataIdList(BizDataTypeEnum.GROUP.getValue(), groupIdList);
    }

    @Override
    public BizGroup detail(BizGroupIdParam bizGroupIdParam) {
        return this.queryEntity(bizGroupIdParam.getId());
    }

    @Override
    public BizGroup queryEntity(String id) {
        BizGroup bizGroup = this.getById(id);
        if(ObjectUtil.isEmpty(bizGroup)) {
            throw new CommonException("用户组不存在，id值为：{}", id);
        }
        return bizGroup;
    }

    /** 用户组已授权人员，实际落在 sys 关系表。 */
    @Override
    public List<String> ownUser(BizGroupIdParam sysGroupIdParam) {
        return sysGroupApi.ownUser(sysGroupIdParam.getId());
    }

    @Override
    public List<JSONObject> orgTreeSelector(BizOrgSelectorTreeParam bizOrgSelectorTreeParam) {
        return bizOrgService.orgTreeSelector(bizOrgSelectorTreeParam);
    }

    /**
     * 用户组人员选择器：只出启用人员，指定机构时连带下级。
     */
    @Override
    public Page<BizUser> userSelector(BizGroupSelectorUserParam bizGroupSelectorUserParam) {
        QueryWrapper<BizUser> queryWrapper = new QueryWrapper<BizUser>().checkSqlInjection();
        // 只查询状态为正常的
        queryWrapper.lambda().eq(BizUser::getUserStatus, BizUserStatusEnum.ENABLE.getValue());
        // 校验数据范围
        List<String> loginUserDataScope = StpLoginUserUtil.getLoginUserDataScope();
        if(loginUserDataScope != null && loginUserDataScope.isEmpty()) {
            return new Page<>();
        }
        if(ObjectUtil.isNotEmpty(loginUserDataScope)) {
            CommonSqlUtil.safeIn(queryWrapper.lambda(), BizUser::getOrgId, loginUserDataScope);
        }
        // 只查询部分字段
        queryWrapper.lambda().select(BizUser::getId, BizUser::getAvatar, BizUser::getOrgId, BizUser::getPositionId, BizUser::getAccount,
                BizUser::getName, BizUser::getSortCode, BizUser::getGender, BizUser::getEntryDate);
        if (ObjectUtil.isNotEmpty(bizGroupSelectorUserParam.getOrgId())) {
            // 如果机构id不为空，则查询该机构及其子机构下的所有人
            List<String> childOrgIdList = CollStreamUtil.toList(bizOrgService.getChildListById(bizOrgService
                    .getAllOrgList(), bizGroupSelectorUserParam.getOrgId(), true), BizOrg::getId);
            if (ObjectUtil.isNotEmpty(childOrgIdList)) {
                queryWrapper.lambda().in(BizUser::getOrgId, childOrgIdList);
            } else {
                return new Page<>();
            }
        }
        if(ObjectUtil.isNotEmpty(bizGroupSelectorUserParam.getSearchKey())) {
            queryWrapper.lambda().like(BizUser::getName, bizGroupSelectorUserParam.getSearchKey());
        }
        queryWrapper.lambda().orderByAsc(BizUser::getSortCode);
        return bizUserService.page(CommonPageRequest.defaultPage(), queryWrapper);
    }

    /** 给用户组授权人员，写关系交给 sysGroupApi。 */
    @Override
    public void grantUser(BizGroupGrantUserParam bizGroupGrantUserParam) {
        sysGroupApi.grantUser(bizGroupGrantUserParam.getId(), bizGroupGrantUserParam.getGrantInfoList());
    }

    /** 用户组选择器，只出基础字段。 */
    @Override
    public Page<BizGroup> groupSelector(BizGroupSelectorParam bizGroupSelectorParam) {
        QueryWrapper<BizGroup> queryWrapper = new QueryWrapper<BizGroup>().checkSqlInjection();
        // 只查询部分字段，排掉extJson
        queryWrapper.lambda().select(BizGroup::getId, BizGroup::getName, BizGroup::getSortCode, BizGroup::getRemark);
        queryWrapper.lambda().orderByAsc(BizGroup::getSortCode);
        // 如果查询条件为空，则直接查询
        if (!ObjectUtil.isAllEmpty(bizGroupSelectorParam.getSearchKey())) {
            if (ObjectUtil.isNotEmpty(bizGroupSelectorParam.getSearchKey())) {
                queryWrapper.lambda().like(BizGroup::getName, bizGroupSelectorParam.getSearchKey());
            }
        }
        return this.page(CommonPageRequest.defaultPage(), queryWrapper.lambda());
    }
}
