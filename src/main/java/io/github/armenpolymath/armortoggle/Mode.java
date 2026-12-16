package io.github.armenpolymath.armortoggle;

public enum Mode {
    SHOW_ALL(false, false),
    HIDE_SELF(true, false),
    HIDE_OTHERS(false, true),
    HIDE_ALL(true, true);

    private final boolean self;
    private final boolean others;

    Mode(boolean self, boolean others) {
        this.self = self;
        this.others = others;
    }

    public boolean hides(boolean local) {
        return local ? self : others;
    }

    public Mode toggleSelf() {
        return of(!self, others);
    }

    public Mode toggleOthers() {
        return of(self, !others);
    }

    public Mode next() {
        return switch (this) {
            case SHOW_ALL -> HIDE_SELF;
            case HIDE_SELF -> HIDE_OTHERS;
            case HIDE_OTHERS -> HIDE_ALL;
            case HIDE_ALL -> SHOW_ALL;
        };
    }

    private static Mode of(boolean self, boolean others) {
        if (self) return others ? HIDE_ALL : HIDE_SELF;
        return others ? HIDE_OTHERS : SHOW_ALL;
    }
}
