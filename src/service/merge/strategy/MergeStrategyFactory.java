package service.merge.strategy;

import model.enums.MergeStrategy;

import java.util.EnumMap;
import java.util.Map;

public class MergeStrategyFactory {
    private static final Map<MergeStrategy, MergeStrategyService> mergeStrategyFactory =
            new EnumMap<>(MergeStrategy.class);

    static {
        mergeStrategyFactory.put(MergeStrategy.LAST_FIRST, new LastFirstMergeStrategyService());
        mergeStrategyFactory.put(MergeStrategy.FIRST_FIRST, new FirstFirstMergeStrategyService());
    }

    public static MergeStrategyService getMergeStrategy(MergeStrategy strategy) {
        if (mergeStrategyFactory.containsKey(strategy)) {
            return mergeStrategyFactory.get(strategy);
        }
        throw new IllegalArgumentException("Invalid MergeStrategy: " + strategy);
    }
}
