package com.matt.forgehax.mods;

import com.matt.forgehax.util.command.Setting;
import com.matt.forgehax.util.entity.EntityUtils;
import com.matt.forgehax.util.mod.Category;
import com.matt.forgehax.util.mod.ToggleMod;
import com.matt.forgehax.util.mod.loader.RegisterMod;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.entity.EntityLivingBase;
import net.minecraftforge.client.event.RenderLivingEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import org.lwjgl.opengl.GL11;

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

  public boolean shouldDraw(EntityLivingBase entity) {
    if (entity.equals(MC.player) || entity.isDead) {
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
  public void onPreRenderLiving(RenderLivingEvent.Pre event) {
    if (shouldDraw(event.getEntity())) {
      GL11.glEnable(GL11.GL_POLYGON_OFFSET_FILL);
      GlStateManager.enablePolygonOffset();
      GlStateManager.doPolygonOffset(1.0F, -1000000);
    }
  }

  @SubscribeEvent
  public void onPostRenderLiving(RenderLivingEvent.Post event) {
    if (shouldDraw(event.getEntity())) {
      GL11.glDisable(GL11.GL_POLYGON_OFFSET_FILL);
      GlStateManager.doPolygonOffset(1.0F, 1000000);
      GlStateManager.disablePolygonOffset();
    }
  }
}
