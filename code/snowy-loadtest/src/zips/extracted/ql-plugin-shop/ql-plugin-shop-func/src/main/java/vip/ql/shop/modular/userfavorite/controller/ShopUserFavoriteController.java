/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.shop.modular.userfavorite.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import cn.hutool.json.JSONObject;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.MediaType;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import vip.ql.common.annotation.CommonLog;
import vip.ql.common.pojo.CommonResult;
import vip.ql.shop.modular.userfavorite.entity.ShopUserFavorite;
import vip.ql.shop.modular.userfavorite.param.ShopUserFavoriteAddParam;
import vip.ql.shop.modular.userfavorite.param.ShopUserFavoriteEditParam;
import vip.ql.shop.modular.userfavorite.param.ShopUserFavoriteIdParam;
import vip.ql.shop.modular.userfavorite.param.ShopUserFavoritePageParam;
import vip.ql.shop.modular.userfavorite.service.ShopUserFavoriteService;

import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import java.io.IOException;
import java.util.List;

/**
 * 用户收藏控制器
 *
 * @author 百花缭乱
 */
@Tag(name = "用户收藏控制器")
@RestController
@Validated
public class ShopUserFavoriteController {

    @Resource
    private ShopUserFavoriteService shopUserFavoriteService;

    /**
     * 获取用户收藏分页
     *
     * @author 百花缭乱
     * @date  2026/06/15 21:58
     */
    @Operation(summary = "获取用户收藏分页")
    @SaCheckPermission("/shop/userfavorite/page")
    @GetMapping("/shop/userfavorite/page")
    public CommonResult<Page<ShopUserFavorite>> page(ShopUserFavoritePageParam shopUserFavoritePageParam) {
        return CommonResult.data(shopUserFavoriteService.page(shopUserFavoritePageParam));
    }

    /**
     * 添加用户收藏
     *
     * @author 百花缭乱
     * @date  2026/06/15 21:58
     */
    @Operation(summary = "添加用户收藏")
    @CommonLog("添加用户收藏")
    @SaCheckPermission("/shop/userfavorite/add")
    @PostMapping("/shop/userfavorite/add")
    public CommonResult<String> add(@RequestBody @Valid ShopUserFavoriteAddParam shopUserFavoriteAddParam) {
        shopUserFavoriteService.add(shopUserFavoriteAddParam);
        return CommonResult.ok();
    }

    /**
     * 编辑用户收藏
     *
     * @author 百花缭乱
     * @date  2026/06/15 21:58
     */
    @Operation(summary = "编辑用户收藏")
    @CommonLog("编辑用户收藏")
    @SaCheckPermission("/shop/userfavorite/edit")
    @PostMapping("/shop/userfavorite/edit")
    public CommonResult<String> edit(@RequestBody @Valid ShopUserFavoriteEditParam shopUserFavoriteEditParam) {
        shopUserFavoriteService.edit(shopUserFavoriteEditParam);
        return CommonResult.ok();
    }

    /**
     * 删除用户收藏
     *
     * @author 百花缭乱
     * @date  2026/06/15 21:58
     */
    @Operation(summary = "删除用户收藏")
    @CommonLog("删除用户收藏")
    @SaCheckPermission("/shop/userfavorite/delete")
    @PostMapping("/shop/userfavorite/delete")
    public CommonResult<String> delete(@RequestBody @Valid @NotEmpty(message = "集合不能为空")
                                                   List<ShopUserFavoriteIdParam> shopUserFavoriteIdParamList) {
        shopUserFavoriteService.delete(shopUserFavoriteIdParamList);
        return CommonResult.ok();
    }

    /**
     * 获取用户收藏详情
     *
     * @author 百花缭乱
     * @date  2026/06/15 21:58
     */
    @Operation(summary = "获取用户收藏详情")
    @SaCheckPermission("/shop/userfavorite/detail")
    @GetMapping("/shop/userfavorite/detail")
    public CommonResult<ShopUserFavorite> detail(@Valid ShopUserFavoriteIdParam shopUserFavoriteIdParam) {
        return CommonResult.data(shopUserFavoriteService.detail(shopUserFavoriteIdParam));
    }

    /**
     * 下载用户收藏导入模板
     *
     * @author 百花缭乱
     * @date  2026/06/15 21:58
     */
    @Operation(summary = "下载用户收藏导入模板")
    @GetMapping(value = "/shop/userfavorite/downloadImportTemplate", produces = MediaType.APPLICATION_OCTET_STREAM_VALUE)
    public void downloadImportTemplate(HttpServletResponse response) throws IOException {
        shopUserFavoriteService.downloadImportTemplate(response);
    }

    /**
     * 导入用户收藏
     *
     * @author 百花缭乱
     * @date  2026/06/15 21:58
     */
    @Operation(summary = "导入用户收藏")
    @CommonLog("导入用户收藏")
    @SaCheckPermission("/shop/userfavorite/importData")
    @PostMapping("/shop/userfavorite/importData")
    public CommonResult<JSONObject> importData(@RequestPart("file") MultipartFile file) {
        return CommonResult.data(shopUserFavoriteService.importData(file));
    }

    /**
     * 导出用户收藏
     *
     * @author 百花缭乱
     * @date  2026/06/15 21:58
     */
    @Operation(summary = "导出用户收藏")
    @SaCheckPermission("/shop/userfavorite/exportData")
    @PostMapping(value = "/shop/userfavorite/exportData", produces = MediaType.APPLICATION_OCTET_STREAM_VALUE)
    public void exportData(@RequestBody List<ShopUserFavoriteIdParam> shopUserFavoriteIdParamList, HttpServletResponse response) throws IOException {
        shopUserFavoriteService.exportData(shopUserFavoriteIdParamList, response);
    }
}
