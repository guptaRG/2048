package repository.inmemory;

import entity.GameEntity;
import entity.TileEntity;
import exception.EntityNotFoundException;

import java.util.*;

public final class TileRepository extends AbstractInMemoryRepository<TileEntity> {
    private final Map<GameEntity, Map<Integer, Map<Integer, TileEntity>>> rowWiseTiles;
    private final Map<GameEntity, Map<Integer, Map<Integer, TileEntity>>> colWiseTiles;

    public TileRepository() {
        super();
        this.rowWiseTiles = new HashMap<>();
        this.colWiseTiles = new HashMap<>();
    }

    @Override
    public TileEntity save(TileEntity tile) {
        tile = super.save(tile);
        rowWiseTiles.putIfAbsent(tile.getGame(), new HashMap<>());
        colWiseTiles.putIfAbsent(tile.getGame(), new HashMap<>());
        rowWiseTiles.get(tile.getGame()).putIfAbsent(tile.getRow(), new HashMap<>());
        colWiseTiles.get(tile.getGame()).putIfAbsent(tile.getCol(), new HashMap<>());
        rowWiseTiles.get(tile.getGame()).get(tile.getRow()).put(tile.getCol(), tile);
        colWiseTiles.get(tile.getGame()).get(tile.getCol()).put(tile.getRow(), tile);
        return tile;
    }

    public Optional<TileEntity> getByGameRowCol(GameEntity game, int r, int c) {
        TileEntity tile = rowWiseTiles.getOrDefault(game, new HashMap<>()).getOrDefault(r, new HashMap<>()).get(c);
        if (Objects.isNull(tile)) {
            return Optional.empty();
        }
        return Optional.of(tile);
    }

    public List<TileEntity> getAllByGameColOrderByRow(GameEntity game, int col) {
        if (!colWiseTiles.getOrDefault(game, new HashMap<>()).containsKey(col)) {
            throw new EntityNotFoundException(TileEntity.class);
        }
        return colWiseTiles.get(game)
                .get(col)
                .values()
                .stream()
                .sorted(Comparator.comparingInt(TileEntity::getRow))
                .toList();
    }

    public List<TileEntity> getAllByGameRowOrderByCol(GameEntity game, int row) {
        if (!rowWiseTiles.getOrDefault(game, new HashMap<>()).containsKey(row)) {
            throw new EntityNotFoundException(TileEntity.class);
        }
        return rowWiseTiles.get(game)
                .get(row)
                .values()
                .stream()
                .sorted(Comparator.comparingInt(TileEntity::getCol))
                .toList();
    }

    public List<TileEntity> getAllByGameOrderedByRowCol(GameEntity game) {
        if (!rowWiseTiles.containsKey(game)) {
            throw new EntityNotFoundException(GameEntity.class);
        }
        return rowWiseTiles.get(game)
                .values()
                .stream()
                .flatMap(colMap -> colMap.values().stream())
                .sorted(Comparator.comparingInt(tile -> tile.getRow() * game.getColumns() + tile.getCol()))
                .toList();
    }

}
