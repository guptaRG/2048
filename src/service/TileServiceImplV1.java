package service;

import entity.GameEntity;
import entity.TileEntity;
import repository.inmemory.TileRepository;

import java.util.ArrayList;
import java.util.List;

public final class TileServiceImplV1 implements TileService {
    private final TileRepository tileRepository;

    public TileServiceImplV1(TileRepository tileRepository) {
        this.tileRepository = tileRepository;
    }

    @Override
    public List<TileEntity> createTilesByGame(GameEntity game) {
        List<TileEntity> tiles = new ArrayList<>();
        for (int i = 0; i < game.getRows(); i++) {
            for (int j = 0; j < game.getColumns(); j++) {
                tiles.add(new TileEntity(game, i, j));
            }
        }
        return tileRepository.saveAll(tiles);
    }
}
