package com.matt.forgehax.mods;

import com.matt.forgehax.util.command.Setting;
import com.matt.forgehax.util.entity.EntityUtils;
import com.matt.forgehax.util.mod.Category;
import com.matt.forgehax.util.mod.ToggleMod;
import com.matt.forgehax.util.mod.loader.RegisterMod;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.client.event.RenderLivingEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

@RegisterMod
public class ChamsMod extends ToggleMod {

  public final Setting<Boolean> players =
      getCommandStub()
          .builders()
          .<Boolean>newSettingBuilder()
          .name("players")
          .description("Enables players")
          .defaultTo(true)
          .build();

  public final Setting<Boolean> mobs_hostile =
      getCommandStub()
          .builders()
          .<Boolean>newSettingBuilder()
          .name("mobs_hostile")
          .description("Enables hostile mobs")
          .defaultTo(true)
          .build();

  public final Setting<Boolean> mobs_friendly =
      getCommandStub()
          .builders()
          .<Boolean>newSettingBuilder()
          .name("mobs_friendly")
          .description("Enables friendly mobs")
          .defaultTo(true)
          .build();

  public ChamsMod() {
    super(Category.RENDER, "Chams", false, "Render living models behind walls");
  }

  public boolean shouldDraw(LivingEntity entity) {
    if (entity.equals(MC.player) || !entity.isAlive()) {
      return false;
    }
    // same classification as Targets/ESP, so modded mobs (Lycanites) land where they belong
    switch (EntityUtils.getRelationship(entity)) {
      case PLAYER:
        return players.get();
      case HOSTILE:
        return mobs_hostile.get();
      case NEUTRAL:
      case FRIENDLY:
        return mobs_friendly.get();
      case INVALID:
      default:
        return false;
    }
  }

  @SubscribeEvent
  public void onPreRenderLiving(RenderLivingEvent.Pre<?, ?> event) {
    if (shouldDraw(event.getEntity())) {
      RenderSystem.disableDepthTest();
    }
  }

  @SubscribeEvent
  public void onPostRenderLiving(RenderLivingEvent.Post<?, ?> event) {
    if (shouldDraw(event.getEntity())) {
      RenderSystem.enableDepthTest();
    }
  }
}
