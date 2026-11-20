/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.biz.modular.paymethod.provider;

import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import jakarta.annotation.Resource;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vip.ql.biz.api.PayMethodMetaApi;
import vip.ql.biz.modular.dict.entity.BizDict;
import vip.ql.biz.modular.dict.enums.BizDictCategoryEnum;
import vip.ql.biz.modular.dict.mapper.BizDictMapper;
import vip.ql.biz.modular.paymethod.service.PayMethodMetaService;
import vip.ql.common.exception.CommonException;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * 支付方式 / 支付场景元数据 API 提供者。
 * 标记 @Primary：biz-app 同时扫到 PayMethodMetaFeign（primary=false），按类型注入时以本地实现为准。
 *
 * @author lyq
 */
@Primary
@Service("payMethodMetaApiProvider")
public class PayMethodMetaApiProvider implements PayMethodMetaApi {

    private static final String ROOT_PARENT_ID = "0";
    private static final String PAY_SCENE_TYPE = "PAY_SCENE";

    @Resource
    private BizDictMapper bizDictMapper;

    @Resource
    private PayMethodMetaService payMethodMetaService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void syncClientSceneAllowedMethods(Map<String, List<String>> sceneToMethods) {
        if (sceneToMethods == null || sceneToMethods.isEmpty()) {
            payMethodMetaService.refreshCache();
            return;
        }

        List<BizDict> dictList = bizDictMapper.selectList(null);
        String sceneRootId = dictList.stream()
                .filter(this::isBizDict)
                .filter(dict -> ROOT_PARENT_ID.equals(dict.getParentId()))
                .filter(dict -> PAY_SCENE_TYPE.equals(dict.getDictValue()))
                .map(BizDict::getId)
                .findFirst()
                .orElseThrow(() -> new CommonException("未配置支付场景字典"));

        for (Map.Entry<String, List<String>> entry : sceneToMethods.entrySet()) {
            BizDict scene = dictList.stream()
                    .filter(dict -> isBizDict(dict)
                            && sceneRootId.equals(dict.getParentId())
                            && entry.getKey().equals(dict.getDictValue()))
                    .findFirst()
                    .orElseThrow(() -> new CommonException("未配置的支付场景：{}", entry.getKey()));
            JSONObject ext = StrUtil.isBlank(scene.getExtJson())
                    ? new JSONObject()
                    : JSONUtil.parseObj(scene.getExtJson());
            ext.set("allowedMethods", entry.getValue() == null ? Collections.emptyList() : entry.getValue());
            ext.set("mode", "combo");
            JSONObject comboRule = ext.getJSONObject("comboRule");
            if (comboRule == null) {
                comboRule = new JSONObject();
            }
            comboRule.set("balanceCombinable", true);
            comboRule.set("maxChannelCount", 1);
            ext.set("comboRule", comboRule);
            scene.setExtJson(ext.toString());
            bizDictMapper.updateById(scene);
        }
        payMethodMetaService.refreshCache();
    }

    @Override
    public void refreshCache() {
        payMethodMetaService.refreshCache();
    }

    private boolean isBizDict(BizDict dict) {
        return dict != null && Objects.equals(BizDictCategoryEnum.BIZ.getValue(), dict.getCategory());
    }
}
