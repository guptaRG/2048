package service;

import entity.GameEntity;
import model.enums.PlayerMove;
import model.request.CreateGameRequest;

public interface GameService {
    GameEntity create(CreateGameRequest request);
    void print(GameEntity game);
    GameEntity swipe(GameEntity game, PlayerMove playerMove);
}
