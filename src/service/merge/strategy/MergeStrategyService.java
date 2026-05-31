package service.merge.strategy;

import java.util.List;

public interface MergeStrategyService {
    List<Long> merge(List<Long> filledTiles);
}
