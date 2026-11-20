/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.pay.modular.channel.support;

import vip.ql.pay.modular.channel.entity.PayRouteMerchant;
import vip.ql.pay.modular.channel.enums.PayRouteStrategyEnum;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ThreadLocalRandom;
import java.util.function.DoubleSupplier;

/**
 * 子商户分发：轮询 / 权重 / 随机（纯选择，不更新 callCount）
 */
public final class PayMerchantPicker {

    private PayMerchantPicker() {
    }

    public static PayRouteMerchant pick(List<PayRouteMerchant> eligible, Integer strategy) {
        return pick(eligible, strategy, () -> ThreadLocalRandom.current().nextDouble());
    }

    public static PayRouteMerchant pick(List<PayRouteMerchant> eligible, Integer strategy, DoubleSupplier random) {
        if (eligible == null || eligible.isEmpty()) {
            return null;
        }
        PayRouteStrategyEnum routeStrategy = PayRouteStrategyEnum.of(strategy);
        if (routeStrategy == null) {
            routeStrategy = PayRouteStrategyEnum.ROUND_ROBIN;
        }
        return switch (routeStrategy) {
            case ROUND_ROBIN -> roundRobinPick(eligible);
            case WEIGHT -> weightPick(eligible, random);
            case RANDOM -> randomPick(eligible, random);
        };
    }

    private static PayRouteMerchant roundRobinPick(List<PayRouteMerchant> eligible) {
        return eligible.stream()
                .min(Comparator.comparingLong(m -> Optional.ofNullable(m.getCallCount()).orElse(0L)))
                .orElse(null);
    }

    private static PayRouteMerchant weightPick(List<PayRouteMerchant> eligible, DoubleSupplier random) {
        double total = 0.0;
        double[] weights = new double[eligible.size()];
        for (int i = 0; i < eligible.size(); i++) {
            PayRouteMerchant m = eligible.get(i);
            int w = Optional.ofNullable(m.getWeight()).orElse(1);
            if (w <= 0) {
                w = 1;
            }
            long calls = Optional.ofNullable(m.getCallCount()).orElse(0L);
            double effective = (double) w / (calls + 1.0);
            weights[i] = effective;
            total += effective;
        }
        if (total <= 0.0001) {
            return null;
        }
        double rand = random.getAsDouble() * total;
        double sum = 0.0;
        for (int i = 0; i < eligible.size(); i++) {
            sum += weights[i];
            if (rand < sum) {
                return eligible.get(i);
            }
        }
        return eligible.get(0);
    }

    private static PayRouteMerchant randomPick(List<PayRouteMerchant> eligible, DoubleSupplier random) {
        int index = (int) (random.getAsDouble() * eligible.size());
        if (index >= eligible.size()) {
            index = eligible.size() - 1;
        }
        return eligible.get(index);
    }
}
