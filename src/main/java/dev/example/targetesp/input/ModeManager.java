package dev.example.targetesp.input;

public final class ModeManager {
    private Mode mode = Mode.PRISM;
    public Mode get() { return mode; }
    public void set(Mode m) { mode = m; }
    public Mode next() { return mode = mode.next(); }
}
