package io.github.armenpolymath.armortoggle;

import net.minecraft.core.component.DataComponents;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.DyedItemColor;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.item.equipment.trim.ArmorTrim;
import net.minecraft.world.item.equipment.trim.TrimMaterials;
import net.minecraft.world.item.equipment.trim.TrimPatterns;

import java.util.List;
import java.util.stream.IntStream;

import static io.github.armenpolymath.armortoggle.ClientTest.check;
import static net.minecraft.world.entity.EquipmentSlot.*;

record Outfit(List<ItemStack> contents, double armor, double toughness, double resistance) {
    static void equip(LivingEntity entity) {
        var registry = entity.registryAccess();
        var helmet = new ItemStack(Items.DIAMOND_HELMET);
        helmet.setDamageValue(12);
        helmet.enchant(registry.getOrThrow(Enchantments.PROTECTION), 3);
        helmet.set(DataComponents.TRIM, new ArmorTrim(registry.getOrThrow(TrimMaterials.GOLD),
                registry.getOrThrow(TrimPatterns.SENTRY)));
        var chest = new ItemStack(Items.LEATHER_CHESTPLATE);
        chest.set(DataComponents.DYED_COLOR, new DyedItemColor(0x23AC89));
        entity.setItemSlot(HEAD, helmet);
        entity.setItemSlot(CHEST, chest);
        entity.setItemSlot(LEGS, new ItemStack(Items.DIAMOND_LEGGINGS));
        entity.setItemSlot(FEET, new ItemStack(Items.NETHERITE_BOOTS));
        entity.setItemSlot(MAINHAND, new ItemStack(Items.TORCH));
        entity.setItemSlot(OFFHAND, new ItemStack(Items.SHIELD));
        entity.addEffect(new MobEffectInstance(MobEffects.LUCK, 12000));
    }

    static Outfit snapshot(Player player) {
        var inventory = player.getInventory();
        var contents = IntStream.range(0, inventory.getContainerSize())
                .mapToObj(index -> inventory.getItem(index).copy()).toList();
        return new Outfit(contents, player.getAttributeValue(Attributes.ARMOR),
                player.getAttributeValue(Attributes.ARMOR_TOUGHNESS),
                player.getAttributeValue(Attributes.KNOCKBACK_RESISTANCE));
    }

    void verify(Player player) {
        var after = snapshot(player);
        check(contents.size() == after.contents.size(), "Inventory size changed");
        for (int i = 0; i < contents.size(); i++) {
            check(ItemStack.matches(contents.get(i), after.contents.get(i)), "Item changed in slot " + i);
        }
        check(armor > 0 && armor == after.armor, "Armor attribute changed");
        check(toughness > 0 && toughness == after.toughness, "Toughness changed");
        // Unlike armor and toughness, vanilla does not mark knockback resistance as syncable.
        check(resistance == after.resistance, "Knockback resistance changed");
        if (player instanceof net.minecraft.server.level.ServerPlayer) {
            check(resistance > 0, "Test boots must grant server-side knockback resistance");
        }
        check(player.getItemBySlot(HEAD).getDamageValue() == 12, "Durability changed");
        check(player.hasEffect(MobEffects.LUCK), "Status effect lost");
    }
}
