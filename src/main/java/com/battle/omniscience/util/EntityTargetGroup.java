package com.battle.omniscience.util;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ambient.AmbientCreature;
import net.minecraft.world.entity.animal.AgeableWaterCreature;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.allay.Allay;
import net.minecraft.world.entity.animal.fish.WaterAnimal;
import net.minecraft.world.entity.animal.golem.AbstractGolem;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.decoration.HangingEntity;
import net.minecraft.world.entity.decoration.Mannequin;
import net.minecraft.world.entity.monster.Enemy;
//? if >=26.2 {
 import net.minecraft.world.entity.monster.cubemob.SulfurCube;
 //?}
import net.minecraft.world.entity.npc.villager.AbstractVillager;
import net.minecraft.world.entity.player.Player;

/**
 * Utility helper for mapping entities to configured target groups.
 */
public final class EntityTargetGroup {
    // Bitmask values for entity target categories.
    public static final int ALL = 1;
    public static final int PLAYER = 2;
    public static final int MONSTER = 4;
    public static final int VILLAGER = 8;
    public static final int ANIMAL = 16;
    public static final int OBJECT = 32;

    // Mask of all valid target-group bits (ALL through OBJECT).
    public static final int GROUP_MASK = ALL | PLAYER | MONSTER | VILLAGER | ANIMAL | OBJECT;

    private EntityTargetGroup() {
    }

    /**
     * Determines the target group an entity belongs to.
     *
     * @param entity the entity to classify
     * @return the bitmask for the entity's target group, or 0 if it belongs to no group
     */
    public static int getEntityGroup(Entity entity) {
        if (entity instanceof Player) {
            return PLAYER;
        } else if (entity instanceof Enemy) {
            return MONSTER;
        } else if (entity instanceof AbstractVillager) {
            return VILLAGER;
        } else if (entity instanceof Animal
                || entity instanceof WaterAnimal
                || entity instanceof AgeableWaterCreature
                || entity instanceof Allay
                || entity instanceof AbstractGolem
                || entity instanceof AmbientCreature
                //? if >=26.2 {
                || entity instanceof SulfurCube
                //?}
                ) {
            return ANIMAL;
        } else if (entity instanceof ArmorStand
                || entity instanceof HangingEntity
                || entity instanceof Mannequin) {
            return OBJECT;
        }

        return 0;
    }
}
