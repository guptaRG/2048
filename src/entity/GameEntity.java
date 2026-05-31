package entity;

import model.enums.GameStatus;
import model.enums.MergeStrategy;

public class GameEntity extends BaseEntity {
    private final long winningNumber;
    private final int base;
    private final int rows;
    private final int columns;
    private final MergeStrategy mergeStrategy;
    private GameStatus status;

    public GameEntity(long winningNumber, int base, int rows, int columns, MergeStrategy mergeStrategy) {
        this.winningNumber = winningNumber;
        this.base = base;
        this.rows = rows;
        this.columns = columns;
        this.mergeStrategy = mergeStrategy;
        this.status = GameStatus.CREATED;
    }

    public long getWinningNumber() {
        return winningNumber;
    }

    public int getBase() {
        return base;
    }

    public int getRows() {
        return rows;
    }

    public int getColumns() {
        return columns;
    }

    public GameStatus getStatus() {
        return status;
    }

    public void setStatus(GameStatus status) {
        this.status = status;
    }

    public MergeStrategy getMergeStrategy() {
        return mergeStrategy;
    }

    public int getMaxWinningPower() {
        return (int) (Math.log(winningNumber) / Math.log(base));
    }
}
