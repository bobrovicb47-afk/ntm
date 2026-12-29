package com.ntmprogression.handler;

import com.ntmprogression.capability.CapabilityHandler;
import com.ntmprogression.capability.IPlayerProgress;
import com.ntmprogression.data.ProgressionRegistry;
import com.ntmprogression.data.SkillDefinition;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.attributes.AttributeModifier;
import net.minecraft.entity.ai.attributes.IAttributeInstance;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.MobEffects;
import net.minecraft.potion.PotionEffect;

import java.util.UUID;

public class SkillEffectManager {
    private static final UUID HEALTH_UUID = UUID.fromString("a11c3e20-6c1b-4d4a-8d71-000000000001");
    private static final UUID SPEED_UUID = UUID.fromString("a11c3e20-6c1b-4d4a-8d71-000000000002");
    private static final UUID DAMAGE_UUID = UUID.fromString("a11c3e20-6c1b-4d4a-8d71-000000000003");

    public static void applyAttributes(EntityPlayerMP player) {
        IPlayerProgress cap = CapabilityHandler.get(player);
        if (cap == null) return;

        double bonusHealth = 0.0;
        double bonusSpeed = 0.0;
        double bonusDamage = 0.0;

        for (SkillDefinition s : ProgressionRegistry.getSkills()) {
            if (!cap.isSkillUnlocked(s.id)) continue;
            if ("MAX_HEALTH".equalsIgnoreCase(s.effectType) || "APEX_AURA".equalsIgnoreCase(s.effectType)) {
                bonusHealth += s.effectValue;
            } else if ("MOVE_SPEED".equalsIgnoreCase(s.effectType)) {
                bonusSpeed += s.effectValue;
            } else if ("ATTACK_DAMAGE".equalsIgnoreCase(s.effectType)) {
                bonusDamage += s.effectValue;
            }
        }

        replaceModifier(player.getEntityAttribute(SharedMonsterAttributes.MAX_HEALTH),
                HEALTH_UUID, "ntmprog_health", bonusHealth, 0);
        replaceModifier(player.getEntityAttribute(SharedMonsterAttributes.MOVEMENT_SPEED),
                SPEED_UUID, "ntmprog_speed", bonusSpeed, 2);
        replaceModifier(player.getEntityAttribute(SharedMonsterAttributes.ATTACK_DAMAGE),
                DAMAGE_UUID, "ntmprog_damage", bonusDamage, 0);
    }

    private static void replaceModifier(IAttributeInstance attr, UUID uuid, String name, double amount, int op) {
        if (attr == null) return;
        if (attr.getModifier(uuid) != null) attr.removeModifier(uuid);
        if (amount != 0.0) {
            attr.applyModifier(new AttributeModifier(uuid, name, amount, op));
        }
    }

    public static void applyPeriodicAuras(EntityPlayerMP player) {
        IPlayerProgress cap = CapabilityHandler.get(player);
        if (cap == null) return;

        for (SkillDefinition s : ProgressionRegistry.getSkills()) {
            if (!cap.isSkillUnlocked(s.id)) continue;
            if ("HASTE_AURA".equalsIgnoreCase(s.effectType)) {
                player.addPotionEffect(new PotionEffect(MobEffects.HASTE, 220, 0, true, false));
            } else if ("REGEN_AURA".equalsIgnoreCase(s.effectType)) {
                if (player.getFoodStats().getFoodLevel() >= 16 && player.getHealth() < player.getMaxHealth()) {
                    player.addPotionEffect(new PotionEffect(MobEffects.REGENERATION, 120, 0, true, false));
                }
            } else if ("APEX_AURA".equalsIgnoreCase(s.effectType)) {
                player.addPotionEffect(new PotionEffect(MobEffects.FIRE_RESISTANCE, 220, 0, true, false));
            }
        }
    }
}
