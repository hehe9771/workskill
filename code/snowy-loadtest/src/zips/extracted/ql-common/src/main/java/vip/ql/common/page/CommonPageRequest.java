/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.common.page;

import cn.hutool.core.convert.Convert;
import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.core.metadata.OrderItem;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.extern.slf4j.Slf4j;
import vip.ql.common.util.CommonServletUtil;

import java.util.List;

/**
 * 通用分页请求
 *
 * @author xuyuxiang
 */
@Slf4j
public class CommonPageRequest {

    private static final String PAGE_SIZE_PARAM_NAME = "size";

    private static final String PAGE_PARAM_NAME = "current";

    private static final Integer PAGE_SIZE_MAX_VALUE = 50;

    public static <T> Page<T> defaultPage() {
        return defaultPage(null);
    }

    /**
     * 从请求读 current/size 组装分页；size<=0 或超 50 一律封顶，防止 MyBatis-Plus 关分页查全表。
     */
    public static <T> Page<T> defaultPage(List<OrderItem> orderItemList) {

        int size = 20;

        int page = 1;

        //每页条数
        String pageSizeString = CommonServletUtil.getParamFromRequest(PAGE_SIZE_PARAM_NAME);
        if (ObjectUtil.isNotEmpty(pageSizeString)) {
            try {
                size = Convert.toInt(pageSizeString, size);
                // MyBatis-Plus 在 size<=0 时会关闭分页（查全表），易 OOM
                if (size <= 0 || size > PAGE_SIZE_MAX_VALUE) {
                    size = PAGE_SIZE_MAX_VALUE;
                }
            } catch (Exception e) {
                log.error(">>> 分页条数转换异常：", e);
                size = 20;
            }
        }

        //第几页
        String pageString = CommonServletUtil.getParamFromRequest(PAGE_PARAM_NAME);
        if (ObjectUtil.isNotEmpty(pageString)) {
            try {
                page = Convert.toInt(pageString, page);
                if (page <= 0) {
                    page = 1;
                }
            } catch (Exception e) {
                log.error(">>> 分页页数转换异常：", e);
            }
        }
        Page<T> objectPage = new Page<>(page, size);
        if (ObjectUtil.isNotEmpty(orderItemList)) {
            objectPage.setOrders(orderItemList);
        }
        return objectPage;
    }
}
