package model.request;

import constants.Config;
import entity.GameEntity;
import model.enums.MergeStrategy;

public record CreateGameRequest(long winningNumber, int base, int rows, int columns, MergeStrategy mergeStrategy) {

    public GameEntity toGameEntity() {
        return new GameEntity(winningNumber, base, rows, columns, mergeStrategy);
    }

    public boolean isValid() {
        if (base < Config.MIN_BASE || base > Config.MAX_BASE || winningNumber <= base || rows < 1 || columns < 1) {
            return false;
        }
        double power = Math.log(winningNumber) / Math.log(base);
        return Math.abs(power - Math.round(power)) < 1e-10;
    }
}
