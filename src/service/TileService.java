package service;

import entity.GameEntity;
import entity.TileEntity;

import java.util.List;

public interface TileService {
    List<TileEntity> createTilesByGame(GameEntity gameEntity);
}
