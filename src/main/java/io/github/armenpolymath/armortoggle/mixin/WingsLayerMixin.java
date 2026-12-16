package io.github.armenpolymath.armortoggle.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.mojang.blaze3d.vertex.PoseStack;
import io.github.armenpolymath.armortoggle.RenderFilter;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.layers.WingsLayer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(WingsLayer.class)
abstract class WingsLayerMixin {
    // Only the wings layer's local read changes. Capes and other layers still see the original stack.
    @ModifyExpressionValue(method = "submit", at = @At(value = "FIELD",
            target = "Lnet/minecraft/client/renderer/entity/state/HumanoidRenderState;chestEquipment:Lnet/minecraft/world/item/ItemStack;"))
    private ItemStack armorToggle$filterWings(ItemStack stack, PoseStack pose, SubmitNodeCollector collector,
                                             int light, HumanoidRenderState state) {
        if (state instanceof AvatarRenderState avatar && RenderFilter.of(avatar).hideElytra() && stack.is(Items.ELYTRA)) {
            return ItemStack.EMPTY;
        }
        return stack;
    }
}
