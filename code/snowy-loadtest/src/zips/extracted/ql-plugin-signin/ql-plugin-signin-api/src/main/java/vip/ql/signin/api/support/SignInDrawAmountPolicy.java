package vip.ql.signin.api.support;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * 单次签到金额。只读总次数、已签次数、剩余金额和随机基点。
 */
public final class SignInDrawAmountPolicy {

    public static final int MIN_BASIS_POINT = 8500;
    public static final int MAX_BASIS_POINT = 11500;

    private static final BigDecimal MIN = new BigDecimal("0.01");
    private static final BigDecimal TREND_START = new BigDecimal("0.70");
    private static final BigDecimal TREND_SPAN = new BigDecimal("0.60");
    private static final BigDecimal[] WAVES = {
            new BigDecimal("0.95"),
            new BigDecimal("1.05"),
            new BigDecimal("0.90"),
            new BigDecimal("1.10")
    };

    private SignInDrawAmountPolicy() {}

    /** 整包最低奖池：每次签到至少 0.01。 */
    public static BigDecimal minimumPool(int signTimes) {
        return MIN.multiply(BigDecimal.valueOf(signTimes));
    }

    /**
     * 奖池为正但不够每次 0.01 时，补足到「次数 × 0.01」。
     * 例如 39.80 × 3% = 1.19、分 240 次，单次约 0.005，补足后奖池 2.40，每次 0.01。
     */
    public static BigDecimal ensureMinimumPool(BigDecimal pool, int signTimes) {
        if (signTimes < 1) {
            throw new IllegalArgumentException("签到次数无效");
        }
        if (pool == null || pool.compareTo(BigDecimal.ZERO) <= 0) {
            return pool;
        }
        BigDecimal minimum = minimumPool(signTimes);
        return pool.compareTo(minimum) < 0 ? minimum : pool;
    }

    public static BigDecimal draw(int totalNum, int signedTimes, BigDecimal unlotteryPrice, int randomBasisPoint) {
        if (totalNum < 1 || signedTimes < 0 || signedTimes >= totalNum) {
            throw new IllegalArgumentException("签到次数无效");
        }
        if (unlotteryPrice == null) {
            throw new IllegalArgumentException("剩余金额为空");
        }
        if (randomBasisPoint < MIN_BASIS_POINT || randomBasisPoint > MAX_BASIS_POINT) {
            throw new IllegalArgumentException("随机基点超出范围");
        }
        int remainingNum = totalNum - signedTimes;
        if (remainingNum == 1) {
            return floorToCent(unlotteryPrice);
        }
        BigDecimal remain = unlotteryPrice.setScale(2, RoundingMode.HALF_UP);
        BigDecimal minimumPool = MIN.multiply(BigDecimal.valueOf(remainingNum));
        BigDecimal distributable = remain.subtract(minimumPool);
        BigDecimal candidate;
        if (distributable.compareTo(BigDecimal.ZERO) <= 0) {
            candidate = MIN;
        } else {
            int position = signedTimes + 1;
            BigDecimal positionWeight = positionWeight(totalNum, position);
            BigDecimal remainingWeight = BigDecimal.ZERO;
            for (int cursor = position; cursor <= totalNum; cursor++) {
                remainingWeight = remainingWeight.add(positionWeight(totalNum, cursor));
            }
            BigDecimal baseShare = distributable.multiply(positionWeight)
                    .divide(remainingWeight, 12, RoundingMode.HALF_UP);
            BigDecimal randomFactor = BigDecimal.valueOf(randomBasisPoint)
                    .divide(BigDecimal.valueOf(10000), 12, RoundingMode.HALF_UP);
            candidate = MIN.add(baseShare.multiply(randomFactor)).setScale(2, RoundingMode.HALF_UP);
        }
        BigDecimal reserve = MIN.multiply(BigDecimal.valueOf(remainingNum - 1L));
        BigDecimal maximum = remain.subtract(reserve).setScale(2, RoundingMode.HALF_UP);
        if (maximum.compareTo(MIN) < 0) {
            return floorToCent(remain.min(MIN));
        }
        return floorToCent(candidate.max(MIN).min(maximum).setScale(2, RoundingMode.HALF_UP));
    }

    /** 算出的金额大于 0 且不足 0.01 时，补足为 0.01。 */
    private static BigDecimal floorToCent(BigDecimal amount) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            return amount;
        }
        if (amount.compareTo(MIN) < 0) {
            return MIN;
        }
        return amount;
    }

    private static BigDecimal positionWeight(int totalNum, int position) {
        BigDecimal progress = BigDecimal.valueOf(position - 1L)
                .divide(BigDecimal.valueOf(totalNum - 1L), 12, RoundingMode.HALF_UP);
        BigDecimal trend = TREND_START.add(TREND_SPAN.multiply(progress)).setScale(12, RoundingMode.HALF_UP);
        BigDecimal wave = WAVES[(position - 1) % WAVES.length];
        return trend.multiply(wave).setScale(12, RoundingMode.HALF_UP);
    }
}
