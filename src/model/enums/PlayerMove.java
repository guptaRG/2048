package model.enums;

public enum PlayerMove {
    LEFT('L'),
    RIGHT('R'),
    UP('U'),
    DOWN('D');

    private final char symbol;

    PlayerMove(char symbol) {
        this.symbol = symbol;
    }

    public char getSymbol() {
        return symbol;
    }
}
