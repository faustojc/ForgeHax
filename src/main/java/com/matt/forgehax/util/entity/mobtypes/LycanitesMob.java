package com.matt.forgehax.util.entity.mobtypes;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import javax.annotation.Nullable;
import net.minecraft.entity.Entity;

/**
 * Lycanites Mobs creatures extend EntityLiving directly, so the vanilla creature type checks can't
 * tell them apart: CREATURE never matches and MONSTER only reports Lycanites' own aggression flag,
 * which left every passive or neutral creature falling through to the hostile default. Ask the
 * mod instead, by name, since it isn't a compile dependency.
 */
public class LycanitesMob extends MobType {

  @Nullable
  private static final Class<?> BASE =
      findClass("com.lycanitesmobs.core.entity.BaseCreatureEntity");
  // all false on the client unless the mob attacks on sight right now (tamed, daylight and light
  // level are already factored in by the creature itself)
  @Nullable
  private static final Method IS_AGGRESSIVE = findMethod(BASE, "isAggressive");
  // synced TARGET bits, so this sees a neutral creature that has been provoked
  @Nullable
  private static final Method HAS_ATTACK_TARGET = findMethod(BASE, "hasAttackTarget");
  @Nullable
  private static final Field CREATURE_INFO = findField(BASE, "creatureInfo");
  // the creature json's "peaceful" flag, set on the animal-like creatures
  @Nullable
  private static final Field PEACEFUL =
      findField(CREATURE_INFO == null ? null : CREATURE_INFO.getType(), "peaceful");

  @Override
  public boolean isMobType(Entity entity) {
    // a renamed member in another Lycanites version leaves it to the generic checks
    return PEACEFUL != null
        && IS_AGGRESSIVE != null
        && HAS_ATTACK_TARGET != null
        && BASE.isInstance(entity);
  }

  @Override
  protected MobTypeEnum getMobTypeUnchecked(Entity entity) {
    try {
      if (Boolean.TRUE.equals(IS_AGGRESSIVE.invoke(entity))
          || Boolean.TRUE.equals(HAS_ATTACK_TARGET.invoke(entity))) {
        return MobTypeEnum.HOSTILE;
      }
      Object info = CREATURE_INFO.get(entity);
      return info != null && PEACEFUL.getBoolean(info)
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

  @Nullable
  private static Field findField(@Nullable Class<?> clazz, String name) {
    try {
      return clazz == null ? null : clazz.getField(name);
    } catch (Throwable t) {
      return null;
    }
  }
}
