package io.github.armenpolymath.armortoggle;

import java.util.Collections;
import java.util.EnumSet;
import java.util.Objects;
import java.util.Set;

public record Visibility(Mode mode, Set<Piece> slots, boolean hideElytra) {
    public enum Piece { HELMET, CHESTPLATE, LEGGINGS, BOOTS }

    public static final Visibility DEFAULT = new Visibility(Mode.SHOW_ALL, EnumSet.allOf(Piece.class), false);

    public Visibility {
        Objects.requireNonNull(mode, "Missing mode");
        var copy = EnumSet.noneOf(Piece.class);
        copy.addAll(slots);
        slots = Collections.unmodifiableSet(copy);
    }

    public Set<Piece> hiddenSlots(boolean local) {
        return mode.hides(local) ? slots : Set.of();
    }

    public Visibility withMode(Mode mode) {
        return new Visibility(mode, slots, hideElytra);
    }

    public Visibility withSlot(Piece piece, boolean selected) {
        var changed = EnumSet.noneOf(Piece.class);
        changed.addAll(slots);
        if (selected) changed.add(piece);
        else changed.remove(piece);
        return new Visibility(mode, changed, hideElytra);
    }

    public Visibility withElytraHidden(boolean hidden) {
        return new Visibility(mode, slots, hidden);
    }
}
