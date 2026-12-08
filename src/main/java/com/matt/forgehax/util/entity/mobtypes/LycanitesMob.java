package com.matt.forgehax.util.entity.mobtypes;

import java.lang.reflect.Method;
import javax.annotation.Nullable;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;

/**
 * Lycanites Mobs creatures extend PathfinderMob directly, neither Animal nor Enemy, so every
 * passive or neutral creature fell through to the hostile default. Ask the mod instead, by name,
 * since it isn't a compile dependency.
 */
public class LycanitesMob extends MobType {

  @Nullable
  private static final Class<?> BASE =
      findClass("com.lycanitesmobs.core.entity.base.BaseCreatureEntity");
  // synced TARGET bits, so this sees a neutral creature that has been provoked
  @Nullable
  private static final Method HAS_ATTACK_TARGET = findMethod(BASE, "hasAttackTarget");
  @Nullable
  private static final Method GET_CREATURE_INFO = findMethod(BASE, "getCreatureInfo");
  // the creature json's "peaceful" flag, set on the animal-like creatures
  @Nullable
  private static final Method IS_PEACEFUL =
      findMethod(GET_CREATURE_INFO == null ? null : GET_CREATURE_INFO.getReturnType(), "isPeaceful");

  @Override
  public boolean isMobType(Entity entity) {
    // a renamed member in another Lycanites version leaves it to the generic checks
    return IS_PEACEFUL != null && HAS_ATTACK_TARGET != null && BASE.isInstance(entity);
  }

  @Override
  protected MobTypeEnum getMobTypeUnchecked(Entity entity) {
    // Lycanites overrides Mob.isAggressive() with its own attacks-on-sight check (tamed stance,
    // daylight and light level included), so this is a plain vanilla call that survives SRG names
    if (((Mob) entity).isAggressive()) {
      return MobTypeEnum.HOSTILE;
    }
    try {
      if (Boolean.TRUE.equals(HAS_ATTACK_TARGET.invoke(entity))) {
        return MobTypeEnum.HOSTILE;
      }
      Object info = GET_CREATURE_INFO.invoke(entity);
      return info != null && Boolean.TRUE.equals(IS_PEACEFUL.invoke(info))
             ? MobTypeEnum.FRIENDLY
             : MobTypeEnum.NEUTRAL;
    } catch (ReflectiveOperationException e) {
      return MobTypeEnum.HOSTILE; // same fallback as MobType.getMobType
    }
  }

  @Nullable
  private static Class<?> findClass(String name) {
    try {
      return Class.forName(name, false, LycanitesMob.class.getClassLoader());
    } catch (Throwable t) {
      return null; // mod not installed
    }
  }

  @Nullable
  private static Method findMethod(@Nullable Class<?> clazz, String name) {
    try {
      return clazz == null ? null : clazz.getMethod(name);
    } catch (Throwable t) {
      return null;
    }
  }
}
