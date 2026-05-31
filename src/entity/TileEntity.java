package entity;

import constants.StringConstants;

import java.util.Objects;

public class TileEntity extends BaseEntity {
    private final GameEntity game;
    private final int row;
    private final int col;
    private Long num;

    public TileEntity(GameEntity game, int row, int col) {
        this.game = game;
        this.row = row;
        this.col = col;
        this.num = null;
    }

    public GameEntity getGame() {
        return game;
    }

    public int getRow() {
        return row;
    }

    public int getCol() {
        return col;
    }

    public Long getNum() {
        return num;
    }

    public void setNum(Long num) {
        this.num = num;
    }

    @Override
    public String toString() {
        if (Objects.isNull(num)) {
            return StringConstants.EMPTY_TILE_REPRESENTATION;
        }
        return "TileEntity{num=" + num +"}";
    }
}
