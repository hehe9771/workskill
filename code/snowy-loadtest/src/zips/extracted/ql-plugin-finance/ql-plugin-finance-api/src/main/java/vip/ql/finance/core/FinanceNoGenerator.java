/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.core;

import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.RandomUtil;

import java.util.Date;

/**
 * 财务单号生成器：RC + yyyyMMddHHmmss + 4位随机数
 *
 * @author lyq
 */
public final class FinanceNoGenerator {

    private FinanceNoGenerator() {
    }

    public static String rechargeNo() {
        return "RC" + DateUtil.format(new Date(), "yyyyMMddHHmmss") + RandomUtil.randomNumbers(4);
    }
}
