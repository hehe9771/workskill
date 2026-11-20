/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.common.util;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.support.SFunction;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

/**
 * SQL工具类，处理数据库兼容性问题
 *
 * @author yubaoshan
 **/
public class CommonSqlUtil {

    /** Oracle IN子句最大元素数量限制 */
    private static final int IN_CLAUSE_LIMIT = 999;

    /**
     * 安全的IN查询，自动处理Oracle IN子句1000限制。
     * 超过 999 个拆成多个 IN，用 OR 拼成一组，避免 ORA-01795。
     *
     * @param wrapper MyBatis-Plus LambdaQueryWrapper
     * @param column  查询列
     * @param values  IN子句的值集合
     * @param <T>     实体类型
     */
    public static <T> void safeIn(LambdaQueryWrapper<T> wrapper, SFunction<T, ?> column, Collection<?> values) {
        if (ObjectUtil.isEmpty(values)) {
            return;
        }
        if (values.size() <= IN_CLAUSE_LIMIT) {
            wrapper.in(column, values);
            return;
        }
        // 超限按 999 切块，第一块 in，后续 or in
        List<?> valueList = values instanceof List ? (List<?>) values : new ArrayList<>(values);
        List<? extends List<?>> partitions = CollectionUtil.split(valueList, IN_CLAUSE_LIMIT);
        wrapper.and(w -> {
            for (int i = 0; i < partitions.size(); i++) {
                if (i == 0) {
                    w.in(column, partitions.get(i));
                } else {
                    w.or().in(column, partitions.get(i));
                }
            }
        });
    }

    /**
     * 使用预计算表的子查询替代IN查询，适用于大数据量场景
     * 通过MAP表查找SCOPE_KEY，再从SCOPE表获取orgId列表：
     * column IN (SELECT ORG_ID FROM SYS_USER_DATA_SCOPE WHERE USER_ID = '{userId}'
     *   AND SCOPE_KEY = (SELECT SCOPE_KEY FROM SYS_USER_DATA_SCOPE_MAP WHERE USER_ID = '{userId}' AND API_URL = '{apiUrl}'))
     * <p>
     * 按API维度精确过滤，相同orgId集合的API共享SCOPE_KEY，大幅减少预计算表数据量。
     * SQL固定长度，不受数据量影响，数据库可缓存执行计划，走索引高效查询。
     * </p>
     *
     * @param wrapper MyBatis-Plus LambdaQueryWrapper
     * @param column  查询列
     * @param userId  当前登录用户ID
     * @param apiUrl  当前请求的API地址
     * @param <T>     实体类型
     */
    public static <T> void scopeIn(LambdaQueryWrapper<T> wrapper, SFunction<T, ?> column, String userId, String apiUrl) {
        // 防御性处理：移除单引号防止SQL注入
        String safeUserId = userId.replace("'", "");
        String safeApiUrl = apiUrl.replace("'", "");
        wrapper.inSql(column, "SELECT ORG_ID FROM SYS_USER_DATA_SCOPE WHERE USER_ID = '" + safeUserId
                + "' AND SCOPE_KEY = (SELECT SCOPE_KEY FROM SYS_USER_DATA_SCOPE_MAP WHERE USER_ID = '"
                + safeUserId + "' AND API_URL = '" + safeApiUrl + "')");
    }
}
