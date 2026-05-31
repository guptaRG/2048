package service.merge.strategy;

import java.util.List;
import java.util.Objects;

public class FirstFirstMergeStrategyService implements MergeStrategyService {

    @Override
    public List<Long> merge(List<Long> filledTiles) {
        final int tileSize = filledTiles.size();
        for (int i = 1; i < tileSize; i++) {
            if (Objects.nonNull(filledTiles.get(i - 1)) &&
                    Objects.equals(filledTiles.get(i - 1), filledTiles.get(i))) {
                filledTiles.set(i - 1, filledTiles.get(i) + filledTiles.get(i));
                filledTiles.set(i, null);
            }
        }
        return filledTiles.stream().filter(Objects::nonNull).toList();
    }
}
