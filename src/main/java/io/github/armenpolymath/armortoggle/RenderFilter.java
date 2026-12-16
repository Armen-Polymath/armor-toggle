package io.github.armenpolymath.armortoggle;

import net.fabricmc.fabric.api.client.rendering.v1.RenderStateDataKey;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.world.entity.EquipmentSlot;

import java.util.Set;

import static io.github.armenpolymath.armortoggle.Visibility.Piece;

/** Capture the choice at extraction so submission never needs a live player or world. */
public record RenderFilter(Set<Piece> slots, boolean hideElytra) {
    private static final RenderStateDataKey<RenderFilter> KEY = RenderStateDataKey.create();
    private static final RenderFilter VISIBLE = new RenderFilter(Set.of(), false);
    private static RenderFilter self = VISIBLE;
    private static RenderFilter others = VISIBLE;

    static void update(Visibility settings) {
        self = new RenderFilter(settings.hiddenSlots(true), settings.hideElytra());
        others = new RenderFilter(settings.hiddenSlots(false), settings.hideElytra());
    }

    public static void capture(AvatarRenderState state, boolean local) {
        RenderFilter filter = local ? self : others;
        // Fabric allocates extra state lazily. Leave the default path allocation-free.
        if (filter.hideElytra || !filter.slots.isEmpty() || state.getData(KEY) != null) {
            state.setData(KEY, filter);
        }
    }

    public static RenderFilter of(AvatarRenderState state) {
        return state.getDataOrDefault(KEY, VISIBLE);
    }

    public boolean hides(EquipmentSlot slot) {
        return switch (slot) {
            case HEAD -> slots.contains(Piece.HELMET);
            case CHEST -> slots.contains(Piece.CHESTPLATE);
            case LEGS -> slots.contains(Piece.LEGGINGS);
            case FEET -> slots.contains(Piece.BOOTS);
            default -> false;
        };
    }
}
