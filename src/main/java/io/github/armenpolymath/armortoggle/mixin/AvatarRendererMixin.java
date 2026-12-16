package io.github.armenpolymath.armortoggle.mixin;

import io.github.armenpolymath.armortoggle.RenderFilter;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.world.entity.Avatar;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AvatarRenderer.class)
abstract class AvatarRendererMixin {
    @Inject(method = "extractRenderState(Lnet/minecraft/world/entity/Avatar;"
            + "Lnet/minecraft/client/renderer/entity/state/AvatarRenderState;F)V", at = @At("RETURN"))
    private void armorToggle$capture(Avatar entity, AvatarRenderState state, float partialTick, CallbackInfo ci) {
        // Mannequins also use AvatarRenderer.
        if (entity instanceof Player) {
            var local = Minecraft.getInstance().player;
            if (local != null) RenderFilter.capture(state, entity == local);
        }
    }
}
