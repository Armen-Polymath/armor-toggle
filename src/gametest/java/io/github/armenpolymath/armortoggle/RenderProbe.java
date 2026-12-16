package io.github.armenpolymath.armortoggle;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.object.equipment.ElytraModel;
import net.minecraft.client.model.player.PlayerCapeModel;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.PlayerSkin;

import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.List;

import static io.github.armenpolymath.armortoggle.ClientTest.check;

/** Run vanilla extraction and layer submission with a recording collector, without drawing a second frame. */
final class RenderProbe {
    final List<Class<?>> models = new ArrayList<>();
    int items;
    boolean glint;
    boolean trim;
    boolean dyed;

    static RenderProbe submit(Minecraft client, LivingEntity entity) {
        var dispatcher = client.getEntityRenderDispatcher();
        var state = dispatcher.extractEntity(entity, 1);
        if (state instanceof AvatarRenderState avatar) {
            // Make the cape check independent of the test account's cosmetics.
            var skin = avatar.skin;
            avatar.skin = PlayerSkin.insecure(skin.body(), skin.body(), null, skin.model());
            avatar.showCape = true;
        }
        var result = new RenderProbe();
        dispatcher.submit(state, new CameraRenderState(), 0, 0, 0, new PoseStack(), result.collector());
        return result;
    }

    private SubmitNodeCollector collector() {
        return (SubmitNodeCollector) Proxy.newProxyInstance(getClass().getClassLoader(),
                new Class<?>[]{SubmitNodeCollector.class}, (proxy, method, args) -> {
                    switch (method.getName()) {
                        case "order" -> { return proxy; }
                        case "submitItem" -> items++;
                        case "submitModel" -> {
                            models.add(args[0].getClass());
                            if (args[0] instanceof PlayerModel && args.length == 9) {
                                glint |= args[3] == RenderTypes.trimmedArmorGlint();
                                trim |= args[7] != null;
                                dyed |= ((int) args[6] & 0xFFFFFF) == 0x23AC89;
                            }
                        }
                    }
                    return null;
                });
    }

    void checkPlayer(int armorPasses, boolean helmet, boolean chest, boolean hasElytra, boolean wingsVisible) {
        long playerModels = models.stream().filter(model -> model == PlayerModel.class).count();
        check(playerModels == 1 + armorPasses, "Expected skin and " + armorPasses + " armor passes, got " + models);
        check(trim == helmet && glint == helmet, "Trim or glint mismatch");
        check(dyed == chest, "Leather dye mismatch");
        check(models.contains(PlayerCapeModel.class) == !hasElytra, "Cape visibility changed");
        check(models.contains(ElytraModel.class) == wingsVisible, "Elytra visibility mismatch");
    }
}
