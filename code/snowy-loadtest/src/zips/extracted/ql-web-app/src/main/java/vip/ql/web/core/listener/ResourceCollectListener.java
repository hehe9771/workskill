/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.web.core.listener;

import cn.dev33.satoken.annotation.SaCheckPermission;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.convert.Convert;
import cn.hutool.core.map.MapUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.extra.spring.SpringUtil;
import cn.hutool.log.Log;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.annotation.Resource;
import org.springframework.boot.CommandLineRunner;
import org.springframework.http.HttpMethod;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.mvc.condition.PathPatternsRequestCondition;
import org.springframework.web.servlet.mvc.condition.PatternsRequestCondition;
import org.springframework.web.servlet.mvc.method.annotation.RequestMappingHandlerMapping;
import vip.ql.common.cache.CommonCacheOperator;
import vip.ql.common.consts.CacheConstant;

import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * 启动时扫描带 @SaCheckPermission 的接口，写入权限资源缓存。
 * 菜单权限树、按钮鉴权都读这份缓存，不配菜单也能先看到接口清单。
 *
 * @author dongxiayu
 **/
@Component
public class ResourceCollectListener implements CommandLineRunner {

    private static final Log log = Log.get();

    @Resource
    private CommonCacheOperator commonCacheOperator;

    @Override
    public void run(String... args) {
        // 1. 只收集带权限注解的接口，路径 + OpenAPI 名称拼成缓存 key
        List<String> permissionResult = CollectionUtil.newArrayList();
        Map<String, String> permissionMethodMap = MapUtil.newHashMap();
        SpringUtil.getApplicationContext().getBeansOfType(RequestMappingHandlerMapping.class).values()
                .forEach(requestMappingHandlerMapping -> requestMappingHandlerMapping.getHandlerMethods()
                        .forEach((key, value) -> {
                            SaCheckPermission saCheckPermission = value.getMethod().getAnnotation(SaCheckPermission.class);
                            if (ObjectUtil.isNotEmpty(saCheckPermission)) {
                                String path = null;
                                // Spring Boot 3.x 用 PathPattern
                                PathPatternsRequestCondition pathPatternsCondition = key.getPathPatternsCondition();
                                if (pathPatternsCondition != null) {
                                    path = pathPatternsCondition.getPatterns().iterator().next().getPatternString();
                                }
                                // Spring Boot 2.x 兼容
                                PatternsRequestCondition patternsCondition = key.getPatternsCondition();
                                if (patternsCondition != null) {
                                    path = patternsCondition.getPatterns().iterator().next();
                                }
                                if (path != null) {
                                    String apiName = "未定义接口名称";
                                    Operation apiOperation = value.getMethod().getAnnotation(Operation.class);
                                    if (ObjectUtil.isNotEmpty(apiOperation)) {
                                        String annotationValue = apiOperation.summary();
                                        if (ObjectUtil.isNotEmpty(annotationValue)) {
                                            apiName = annotationValue;
                                        }
                                    }

                                    String permissionKey = path + StrUtil.BRACKET_START + apiName + StrUtil.BRACKET_END;
                                    permissionResult.add(permissionKey);

                                    // 同时记下 GET/POST，给权限校验按方法匹配
                                    buildPermissionMethodMapData(value, permissionMethodMap, permissionKey);
                                }
                            }
                        }));

        // 2. 与缓存里已有权限合并，多应用启动时互相补全而不是覆盖
        Object permissionResourceObject = commonCacheOperator.get(CacheConstant.PERMISSION_RESOURCE_CACHE_KEY);
        List<String> permissionResource = null;
        if (Objects.isNull(permissionResourceObject)) {
            permissionResource = CollUtil.newArrayList();
        } else {
            permissionResource = Convert.toList(String.class, permissionResourceObject);
        }
        if (CollUtil.isNotEmpty(permissionResult)) {
            for (String permission : permissionResult) {
                if (!permissionResource.contains(permission)) {
                    permissionResource.add(permission);
                }
            }

            // 刷新缓存
            commonCacheOperator.put(CacheConstant.PERMISSION_RESOURCE_CACHE_KEY, permissionResource);
        }

        // 3. 同步接口 HTTP 方法到缓存
        refreshPermissionMethodMapDataToCache(permissionMethodMap);

        log.info(">>> 缓存资源URL集合完成!资源数量：{}", permissionResult.size());
    }

    /**
     * 把接口 HTTP 方法写入缓存，与已有数据合并，避免多应用互相覆盖
     */
    private void refreshPermissionMethodMapDataToCache(Map<String, String> permissionMethodMap) {
        Object permissionMethodMapObject = commonCacheOperator.get(CacheConstant.PERMISSION_RESOURCE_METHOD_CACHE_KEY);
        Map<String, String> permissionMethodMapFromCache = null;
        if (Objects.isNull(permissionMethodMapObject)) {
            permissionMethodMapFromCache = MapUtil.newHashMap();
        } else {
            permissionMethodMapFromCache = Convert.toMap(String.class, String.class, permissionMethodMapObject);
        }
        if (CollUtil.isNotEmpty(permissionMethodMap)) {
            for (Map.Entry<String, String> permissionMethodEntry : permissionMethodMap.entrySet()) {
                String permissionKey = permissionMethodEntry.getKey();
                String permissionMethod = permissionMethodEntry.getValue();
                permissionMethodMapFromCache.put(permissionKey, permissionMethod);
            }

            // 刷新缓存
            commonCacheOperator.put(CacheConstant.PERMISSION_RESOURCE_METHOD_CACHE_KEY, permissionMethodMapFromCache);
        }
    }

    /**
     * 从 Mapping 注解取出 GET 或 POST，写入 permissionKey -> 方法名
     */
    private static void buildPermissionMethodMapData(HandlerMethod value, Map<String, String> permissionMethodMap, String permissionKey) {
        GetMapping getMappingAnno = value.getMethod().getAnnotation(GetMapping.class);
        PostMapping postMappingAnno = value.getMethod().getAnnotation(PostMapping.class);

        String permissionMethod = null;
        if (Objects.nonNull(getMappingAnno)) {
            permissionMethod = HttpMethod.GET.name();
        }
        if (Objects.nonNull(postMappingAnno)) {
            permissionMethod = HttpMethod.POST.name();
        }
        permissionMethodMap.put(permissionKey, permissionMethod);
    }
}
