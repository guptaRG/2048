package service.merge;

import entity.TileEntity;
import repository.inmemory.TileRepository;
import service.merge.strategy.MergeStrategyFactory;

import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

public class MergeServiceImplV1 implements MergeService {
    private final TileRepository tileRepository;

    public MergeServiceImplV1(TileRepository tileRepository) {
        this.tileRepository = tileRepository;
    }

    @Override
    public List<TileEntity> mergeTiles(List<TileEntity> tiles) {
        if (Objects.isNull(tiles) || tiles.isEmpty()) {
            throw new IllegalArgumentException("Please pass non empty tiles");
        }
        List<Long> filledTiles = tiles.stream()
                .map(TileEntity::getNum)
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
        if (filledTiles.isEmpty()) {
            return tiles;
        }
        filledTiles = MergeStrategyFactory.getMergeStrategy(tiles.get(0).getGame().getMergeStrategy())
                .merge(filledTiles);
        int filledTilesSize = filledTiles.size();
        int tilesSize = tiles.size();
        for (int i = 0, filledTilesPtr = 0; i < tilesSize; i++) {
            if (filledTilesPtr == filledTilesSize) {
                tiles.get(i).setNum(null);
            } else {
                tiles.get(i).setNum(filledTiles.get(filledTilesPtr++));
            }
            tileRepository.update(tiles.get(i));
        }
        return tiles;
    }
}
