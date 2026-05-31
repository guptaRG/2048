package service;

import entity.GameEntity;
import entity.TileEntity;
import exception.CreateGameException;
import exception.EntityNotFoundException;
import exception.InvalidRequestException;
import model.enums.GameStatus;
import model.enums.PlayerMove;
import model.request.CreateGameRequest;
import repository.inmemory.GameRepository;
import repository.inmemory.TileRepository;
import service.merge.MergeService;

import java.util.*;

public final class GameServiceImplV1 implements GameService {
    private final GameRepository gameRepository;
    private final TileRepository tileRepository;
    private final TileService tileService;
    private final MergeService mergeService;

    public GameServiceImplV1(GameRepository gameRepository, TileRepository tileRepository, TileService tileService,
                             MergeService mergeService) {
        this.gameRepository = gameRepository;
        this.tileRepository = tileRepository;
        this.tileService = tileService;
        this.mergeService = mergeService;
    }

    @Override
    public GameEntity create(CreateGameRequest request) {
        if (!request.isValid()) {
            throw new InvalidRequestException("Invalid create game request");
        }
        GameEntity game = gameRepository.save(request.toGameEntity());
        try {
            List<TileEntity> tiles = tileService.createTilesByGame(game);
            tileRepository.update(populateRandomNumber(tiles));
            tileRepository.update(populateRandomNumber(tiles));
            return game;
        } catch (Exception e) {
            gameRepository.delete(game);
            throw new CreateGameException(e.getMessage());
        }
    }

    @Override
    public void print(GameEntity game) {
        if (!game.isActive()) {
            throw new InvalidRequestException("Game is not active");
        }
        System.out.println();
        for (int i = 0; i < game.getRows(); i++) {
            for (int j = 0; j < game.getColumns(); j++) {
                tileRepository.getByGameRowCol(game, i, j).ifPresentOrElse(tile -> System.out.print(tile + "\t"),
                        () -> {
                    throw new EntityNotFoundException(TileEntity.class);
                });
            }
            System.out.println();
        }
    }

    @Override
    public GameEntity swipe(GameEntity game, PlayerMove playerMove) {
        if (Objects.isNull(game) || Objects.isNull(playerMove)) {
            throw new InvalidRequestException("Invalid swipe request");
        }
        if (game.getStatus() == GameStatus.CREATED) {
            game.setStatus(GameStatus.IN_PROGRESS);
            game = gameRepository.update(game);
        }
        switch (playerMove) {
            case DOWN:
                for (int i = 0; i < game.getColumns(); i++) {
                    List<TileEntity> orderedTiles = new ArrayList<>(tileRepository.getAllByGameColOrderByRow(game, i));
                    Collections.reverse(orderedTiles);
                    mergeService.mergeTiles(orderedTiles);
                }
                break;
            case UP:
                for (int i = 0; i < game.getColumns(); i++) {
                    mergeService.mergeTiles(tileRepository.getAllByGameColOrderByRow(game, i));
                }
                break;
            case RIGHT:
                for (int i = 0; i < game.getRows(); i++) {
                    List<TileEntity> orderedTiles = new ArrayList<>(tileRepository.getAllByGameRowOrderByCol(game, i));
                    Collections.reverse(orderedTiles);
                    mergeService.mergeTiles(orderedTiles);
                }
                break;
            case LEFT:
                for (int i = 0; i < game.getRows(); i++) {
                    mergeService.mergeTiles(tileRepository.getAllByGameRowOrderByCol(game, i));
                }
                break;
            default:
                throw new InvalidRequestException("Invalid swipe request");
        }
        if (hasWon(game)) {
            game.setStatus(GameStatus.WON);
            game = gameRepository.update(game);
        } else if (hasLost(game)) {
            game.setStatus(GameStatus.LOST);
            game = gameRepository.update(game);
        } else {
            tileRepository.update(populateRandomNumber(tileRepository
                    .getAllByGameOrderedByRowCol(game)
                    .stream()
                    .filter(tile -> Objects.isNull(tile.getNum()))
                    .toList()));
        }
        return game;
    }

    private boolean hasWon(GameEntity game) {
        if (Objects.isNull(game)) {
            throw new IllegalArgumentException("Game can't be null in hasWon request");
        }
        return tileRepository.getAllByGameOrderedByRowCol(game)
                .stream()
                .anyMatch(tile -> Objects.equals(tile.getNum(), game.getWinningNumber()));
    }

    private boolean hasLost(GameEntity game) {
        if (Objects.isNull(game)) {
            throw new IllegalArgumentException("Game can't be null in hasLost request");
        }
        List<TileEntity> tiles = tileRepository.getAllByGameOrderedByRowCol(game);
        if (tiles.stream().anyMatch(tile -> Objects.isNull(tile.getNum()))) {
            return false;
        }
        for (int i = 0; i < game.getRows(); i++) {
            for (int j = 0; j < game.getColumns(); j++) {
                boolean verticalTilesEqual = i < game.getRows() - 1 &&
                        tiles.get(i * game.getColumns() + j).equals(tiles.get((i + 1) * game.getColumns() + j));
                boolean horizontalTilesEqual = j < game.getColumns() - 1 &&
                        tiles.get(i * game.getColumns() + j).equals(tiles.get(i * game.getColumns() + j + 1));
                if (verticalTilesEqual || horizontalTilesEqual) {
                    return false;
                }
            }
        }
        return true;
    }

    private TileEntity populateRandomNumber(List<TileEntity> tileEntities) {
        final List<TileEntity> emptyTiles = tileEntities.stream()
                .filter(entity -> Objects.isNull(entity.getNum()))
                .toList();
        Random r = new Random();
        int idx = r.nextInt(emptyTiles.size());
        int power = 1 + r.nextInt(emptyTiles.get(idx).getGame().getMaxWinningPower() - 1);
        emptyTiles.get(idx).setNum((long) Math.pow(tileEntities.get(idx).getGame().getBase(), power));
        return emptyTiles.get(idx);
    }
}
