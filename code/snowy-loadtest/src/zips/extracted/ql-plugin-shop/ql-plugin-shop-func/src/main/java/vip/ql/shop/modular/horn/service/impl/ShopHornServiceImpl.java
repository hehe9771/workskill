/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.shop.modular.horn.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollStreamUtil;
import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import vip.ql.common.exception.CommonException;
import vip.ql.common.page.CommonPageRequest;
import vip.ql.shop.modular.horn.entity.ShopHorn;
import vip.ql.shop.modular.horn.entity.ShopHornAccount;
import vip.ql.shop.modular.horn.enums.ShopHornModelEnum;
import vip.ql.shop.modular.horn.mapper.ShopHornAccountMapper;
import vip.ql.shop.modular.horn.mapper.ShopHornMapper;
import vip.ql.shop.modular.horn.param.ShopHornAccountSaveParam;
import vip.ql.shop.modular.horn.param.ShopHornAddParam;
import vip.ql.shop.modular.horn.param.ShopHornEditParam;
import vip.ql.shop.modular.horn.param.ShopHornIdParam;
import vip.ql.shop.modular.horn.param.ShopHornPageParam;
import vip.ql.shop.modular.horn.result.ShopHornAccountResult;
import vip.ql.shop.modular.horn.result.ShopHornDeviceStatusResult;
import vip.ql.shop.modular.horn.service.ShopHornService;
import vip.ql.shop.modular.horn.support.ShopHornClient;
import vip.ql.shop.modular.horn.support.ShopHornSign;

import java.util.List;

/**
 * 云喇叭
 */
@Slf4j
@Service
public class ShopHornServiceImpl extends ServiceImpl<ShopHornMapper, ShopHorn> implements ShopHornService {

    private static final String ENABLE = "ENABLE";
    private static final String DISABLE = "DISABLE";

    @Resource
    private ShopHornAccountMapper shopHornAccountMapper;

    @Resource
    private ShopHornClient shopHornClient;

    @Override
    public Page<ShopHorn> page(ShopHornPageParam pageParam) {
        QueryWrapper<ShopHorn> queryWrapper = new QueryWrapper<ShopHorn>().checkSqlInjection();
        if (ObjectUtil.isNotEmpty(pageParam.getSubject())) {
            queryWrapper.lambda().like(ShopHorn::getSubject, pageParam.getSubject());
        }
        if (ObjectUtil.isNotEmpty(pageParam.getDevId())) {
            queryWrapper.lambda().like(ShopHorn::getDevId, pageParam.getDevId());
        }
        if (ObjectUtil.isNotEmpty(pageParam.getModelName())) {
            queryWrapper.lambda().eq(ShopHorn::getModelName, pageParam.getModelName());
        }
        if (ObjectUtil.isNotEmpty(pageParam.getModelId())) {
            queryWrapper.lambda().eq(ShopHorn::getModelId, pageParam.getModelId());
        }
        if (ObjectUtil.isNotEmpty(pageParam.getStatus())) {
            queryWrapper.lambda().eq(ShopHorn::getStatus, pageParam.getStatus());
        }
        queryWrapper.lambda().orderByDesc(ShopHorn::getCreateTime);
        return this.page(CommonPageRequest.defaultPage(), queryWrapper);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void add(ShopHornAddParam addParam) {
        requireModel(addParam.getModelName());
        ShopHorn horn = BeanUtil.toBean(addParam, ShopHorn.class);
        horn.setStatus(normalizeStatus(addParam.getStatus()));
        horn.setDevId(StrUtil.trim(addParam.getDevId()));
        horn.setModelId(StrUtil.trim(addParam.getModelId()));
        this.save(horn);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void edit(ShopHornEditParam editParam) {
        requireModel(editParam.getModelName());
        ShopHorn horn = this.queryEntity(editParam.getId());
        BeanUtil.copyProperties(editParam, horn);
        horn.setStatus(normalizeStatus(editParam.getStatus()));
        horn.setDevId(StrUtil.trim(editParam.getDevId()));
        horn.setModelId(StrUtil.trim(editParam.getModelId()));
        this.updateById(horn);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void delete(List<ShopHornIdParam> idParamList) {
        this.removeByIds(CollStreamUtil.toList(idParamList, ShopHornIdParam::getId));
    }

    @Override
    public ShopHorn detail(ShopHornIdParam idParam) {
        return this.queryEntity(idParam.getId());
    }

    @Override
    public ShopHornAccountResult account() {
        ShopHornAccount account = currentAccount();
        ShopHornAccountResult result = new ShopHornAccountResult();
        if (account == null) {
            result.setBaseUrl(ShopHornClient.DEFAULT_BASE_URL);
            result.setStatus(ENABLE);
            result.setSecretConfigured(false);
            return result;
        }
        result.setUsername(account.getUsername());
        result.setBaseUrl(StrUtil.blankToDefault(account.getBaseUrl(), ShopHornClient.DEFAULT_BASE_URL));
        result.setStatus(StrUtil.blankToDefault(account.getStatus(), ENABLE));
        result.setSecretConfigured(StrUtil.isNotBlank(account.getSecret()));
        return result;
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void saveAccount(ShopHornAccountSaveParam saveParam) {
        ShopHornAccount account = currentAccount();
        if (account == null) {
            if (StrUtil.isBlank(saveParam.getSecret())) {
                throw new CommonException("请填写厂商签名密钥");
            }
            account = new ShopHornAccount();
            account.setUsername(StrUtil.trim(saveParam.getUsername()));
            account.setSecret(StrUtil.trim(saveParam.getSecret()));
            account.setBaseUrl(normalizeBaseUrl(saveParam.getBaseUrl()));
            account.setStatus(normalizeStatus(saveParam.getStatus()));
            shopHornAccountMapper.insert(account);
            return;
        }
        account.setUsername(StrUtil.trim(saveParam.getUsername()));
        if (StrUtil.isNotBlank(saveParam.getSecret())) {
            account.setSecret(StrUtil.trim(saveParam.getSecret()));
        }
        account.setBaseUrl(normalizeBaseUrl(saveParam.getBaseUrl()));
        account.setStatus(normalizeStatus(saveParam.getStatus()));
        shopHornAccountMapper.updateById(account);
    }

    @Override
    public void test(ShopHornIdParam idParam) {
        ShopHorn horn = this.queryEntity(idParam.getId());
        push(requireReadyAccount(), horn, "TEST", IdUtil.fastSimpleUUID());
    }

    @Override
    public ShopHornDeviceStatusResult deviceStatus(ShopHornIdParam idParam) {
        ShopHorn horn = this.queryEntity(idParam.getId());
        if (StrUtil.isBlank(horn.getDevId())) {
            throw new CommonException("这只云喇叭还没有设备号");
        }
        return shopHornClient.deviceStatus(requireReadyAccount(), horn.getDevId());
    }

    @Override
    public void broadcastAfterCommit(String modelName, String modelId, String orderNo) {
        if (StrUtil.hasBlank(modelName, modelId)) {
            return;
        }
        Runnable task = () -> broadcast(modelName, modelId, orderNo);
        if (TransactionSynchronizationManager.isSynchronizationActive()) {
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override
                public void afterCommit() {
                    task.run();
                }
            });
            return;
        }
        task.run();
    }

    @Override
    public List<ShopHorn> listBindings(String modelName, String modelId) {
        if (StrUtil.hasBlank(modelName, modelId)) {
            return List.of();
        }
        return this.list(new LambdaQueryWrapper<ShopHorn>()
                .eq(ShopHorn::getModelName, modelName)
                .eq(ShopHorn::getModelId, modelId)
                .orderByAsc(ShopHorn::getCreateTime)
                .orderByAsc(ShopHorn::getId));
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public ShopHorn ensureBinding(String modelName, String modelId, String subject) {
        requireModel(modelName);
        if (StrUtil.isBlank(modelId)) {
            throw new CommonException("绑定业务ID不能为空");
        }
        List<ShopHorn> existing = listBindings(modelName, modelId);
        if (!existing.isEmpty()) {
            return existing.get(0);
        }
        ShopHorn horn = new ShopHorn();
        horn.setSubject(StrUtil.blankToDefault(StrUtil.trim(subject), "云喇叭"));
        horn.setModelName(modelName);
        horn.setModelId(StrUtil.trim(modelId));
        horn.setMessage("来新订单啦");
        horn.setStatus(ENABLE);
        horn.setDevId("");
        this.save(horn);
        return horn;
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void updateBinding(Long id, String devId, String message, String status) {
        ShopHorn horn = this.queryEntity(id);
        if (StrUtil.isBlank(message)) {
            throw new CommonException("请填写播报内容");
        }
        horn.setDevId(StrUtil.blankToDefault(StrUtil.trim(devId), ""));
        horn.setMessage(StrUtil.trim(message));
        horn.setStatus(normalizeStatus(status));
        this.updateById(horn);
    }

    private void broadcast(String modelName, String modelId, String orderNo) {
        try {
            ShopHornAccount account = currentAccount();
            if (!ready(account)) {
                return;
            }
            List<ShopHorn> horns = this.list(new LambdaQueryWrapper<ShopHorn>()
                    .eq(ShopHorn::getModelName, modelName)
                    .eq(ShopHorn::getModelId, modelId)
                    .eq(ShopHorn::getStatus, ENABLE));
            for (ShopHorn horn : horns) {
                if (StrUtil.hasBlank(horn.getDevId(), horn.getMessage())) {
                    continue;
                }
                try {
                    push(account, horn, orderNo, ShopHornSign.reqId(modelName, modelId + "|" + horn.getDevId(), orderNo));
                } catch (Exception e) {
                    log.warn("云喇叭播报失败 model={} id={} order={} dev={} : {}",
                            modelName, modelId, orderNo, horn.getDevId(), e.getMessage());
                }
            }
        } catch (Exception e) {
            log.warn("云喇叭播报查询失败 model={} id={} order={} : {}", modelName, modelId, orderNo, e.getMessage());
        }
    }

    private void push(ShopHornAccount account, ShopHorn horn, String orderNo, String reqId) {
        shopHornClient.send(account, horn.getDevId(), horn.getMessage(), orderNo, reqId);
    }

    private ShopHornAccount requireReadyAccount() {
        ShopHornAccount account = currentAccount();
        if (!ready(account)) {
            throw new CommonException("请先启用云喇叭并填写厂商账号和密钥");
        }
        return account;
    }

    private boolean ready(ShopHornAccount account) {
        return account != null
                && ENABLE.equals(account.getStatus())
                && StrUtil.isAllNotBlank(account.getUsername(), account.getSecret());
    }

    private ShopHornAccount currentAccount() {
        return shopHornAccountMapper.selectOne(new LambdaQueryWrapper<ShopHornAccount>()
                .orderByDesc(ShopHornAccount::getCreateTime)
                .last("LIMIT 1"));
    }

    private ShopHorn queryEntity(Long id) {
        ShopHorn horn = this.getById(id);
        if (ObjectUtil.isEmpty(horn)) {
            throw new CommonException("云喇叭不存在，id值为：{}", id);
        }
        return horn;
    }

    private static void requireModel(String modelName) {
        if (ShopHornModelEnum.of(modelName) == null) {
            throw new CommonException("不支持的绑定类型：{}", modelName);
        }
    }

    private static String normalizeStatus(String status) {
        return DISABLE.equals(status) ? DISABLE : ENABLE;
    }

    private static String normalizeBaseUrl(String baseUrl) {
        String url = StrUtil.trim(baseUrl);
        if (StrUtil.isBlank(url)) {
            return ShopHornClient.DEFAULT_BASE_URL;
        }
        return StrUtil.removeSuffix(url, "/");
    }
}
