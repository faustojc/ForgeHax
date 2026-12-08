package com.matt.forgehax.mods;

import com.matt.forgehax.asm.events.PacketEvent;
import com.matt.forgehax.mixin.accessor.ServerboundMovePlayerPacketAccessor;
import com.matt.forgehax.util.PacketHelper;
import com.matt.forgehax.util.mod.Category;
import com.matt.forgehax.util.mod.ToggleMod;
import com.matt.forgehax.util.mod.loader.RegisterMod;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.protocol.game.ServerboundMovePlayerPacket;
import net.minecraftforge.eventbus.api.SubscribeEvent;

import static com.matt.forgehax.Helper.getLocalPlayer;

/**
 * The server keeps its own fall distance: every movement packet ends in
 * ServerPlayer#doCheckFallDamage(dy, packet.isOnGround()), which adds the drop while the packet
 * says airborne and deals the total the first time one says grounded. So claim grounded on every
 * packet of the fall and the server never accumulates anything to deal. (The 1.12.2 trick of a
 * fake +1337 hop on landing doesn't help here: that hop itself claims grounded and takes the
 * damage.)
 */
@RegisterMod
public class NoFallMod extends ToggleMod {

  /**
   * Below the 3 block safe fall, so whatever the server added before the first spoofed packet
   * still deals nothing
   */
  private static final float SPOOF_FALL_DISTANCE = 2.F;

  public NoFallMod() {
    super(Category.PLAYER, "NoFall", false, "Prevents fall damage from being taken");
  }

  @SubscribeEvent
  public void onPacketSend(PacketEvent.Outgoing.Pre event) {
    if (!(event.getPacket() instanceof ServerboundMovePlayerPacket)
        || PacketHelper.isIgnored(event.getPacket())) {
      return;
    }
    LocalPlayer player = getLocalPlayer();
    // grounded stops elytra flight server side
    if (player != null && player.fallDistance > SPOOF_FALL_DISTANCE && !player.isFallFlying()) {
      ((ServerboundMovePlayerPacketAccessor) event.getPacket()).setOnGround(true);
    }
  }
}
