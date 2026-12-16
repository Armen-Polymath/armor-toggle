package io.github.armenpolymath.armortoggle.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import io.github.armenpolymath.armortoggle.RenderFilter;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(HumanoidArmorLayer.class)
abstract class HumanoidArmorLayerMixin {
    // All material passes, including dyed overlays, glint and trims, are downstream of this call.
    @Inject(method = "renderArmorPiece", at = @At("HEAD"), cancellable = true)
    private void armorToggle$filterPiece(PoseStack pose, SubmitNodeCollector collector, ItemStack stack,
                                         EquipmentSlot slot, int light, HumanoidRenderState state, CallbackInfo ci) {
        if (state instanceof AvatarRenderState avatar && RenderFilter.of(avatar).hides(slot)) {
            ci.cancel();
        }
    }
}
