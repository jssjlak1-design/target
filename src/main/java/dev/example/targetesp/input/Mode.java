package dev.example.targetesp.input;

public enum Mode {
    OFF, PRISM, LENS, SHARDS, SILK, ECLIPSE;
    public Mode next() { return values()[(ordinal() + 1) % values().length]; }
    public static Mode parse(String s) {
        for (Mode m : values()) if (m.name().equalsIgnoreCase(s)) return m;
        return null;
    }
}
