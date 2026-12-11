public enum Side {
    RED, BLACK;

    public Side opposite() {
        return this == RED ? BLACK : RED;
    }
}
