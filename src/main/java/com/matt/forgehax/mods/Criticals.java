package com.matt.forgehax.mods;

import com.matt.forgehax.asm.events.PacketEvent;
import com.matt.forgehax.asm.events.PlayerAttackEntityEvent;
import com.matt.forgehax.util.PacketHelper;
import com.matt.forgehax.util.mod.Category;
import com.matt.forgehax.util.mod.ToggleMod;
import com.matt.forgehax.util.mod.loader.RegisterMod;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.game.ServerboundInteractPacket;
import net.minecraft.network.protocol.game.ServerboundMovePlayerPacket;
import net.minecraft.network.protocol.game.ServerboundPlayerCommandPacket;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.eventbus.api.SubscribeEvent;

import static com.matt.forgehax.Helper.getLocalPlayer;
import static com.matt.forgehax.Helper.getNetworkManager;

@RegisterMod
public class Criticals extends ToggleMod {

  private volatile boolean restoreSprinting;

  public Criticals() {
    super(Category.COMBAT, "Criticals", false, "Makes attacks critical hits");
  }

  @SubscribeEvent
  public void onAttackEntity(PlayerAttackEntityEvent event) {
    LocalPlayer player = getLocalPlayer();
    Connection networkManager = getNetworkManager();

    if (player == null
        || networkManager == null
        || event.getAttacker() != player
        || player.isInWater()
        || player.isInLava()
        || player.onClimbable()
        || player.isPassenger()
        || player.hasEffect(MobEffects.BLINDNESS)) {
      return;
    }

    if (player.isSprinting()) {
      networkManager.send(new ServerboundPlayerCommandPacket(
          player, ServerboundPlayerCommandPacket.Action.STOP_SPRINTING));
      restoreSprinting = true;
    }

    // The server crits only while it thinks we are airborne with fallDistance > 0. Each hop down
    // adds to its fall distance, which an upward move never resets, so this works from the ground
    // and in the air alike, including on the way up of a jump where vanilla wouldn't crit.
    sendAirborne(networkManager, player, 0.0625D);
    sendAirborne(networkManager, player, 0.D);
    sendAirborne(networkManager, player, 0.000011D);
    sendAirborne(networkManager, player, 0.D);
  }

  /**
   * Ignored so NoFall leaves the airborne flag alone, otherwise mid-fall it would rewrite these to
   * grounded and the server would reset the very fall distance the crit needs
   */
  private static void sendAirborne(Connection networkManager, LocalPlayer player, double dy) {
    ServerboundMovePlayerPacket packet =
        new ServerboundMovePlayerPacket.Pos(player.getX(), player.getY() + dy, player.getZ(), false);
    PacketHelper.ignore(packet);
    networkManager.send(packet);
  }

  @SubscribeEvent
  public void onPacketSent(PacketEvent.Outgoing.Post event) {
    if (restoreSprinting
        && event.getPacket() instanceof ServerboundInteractPacket
        && isAttack((ServerboundInteractPacket) event.getPacket())
    ) {
      restoreSprinting = false;
      LocalPlayer player = getLocalPlayer();
      Connection networkManager = getNetworkManager();
      if (player != null && networkManager != null) {
        networkManager.send(new ServerboundPlayerCommandPacket(
            player, ServerboundPlayerCommandPacket.Action.START_SPRINTING));
      }
    }
  }

  private static boolean isAttack(ServerboundInteractPacket packet) {
    final boolean[] attack = {false};
    packet.dispatch(new ServerboundInteractPacket.Handler() {
      @Override
      public void onInteraction(InteractionHand hand) {
      }

      @Override
      public void onInteraction(InteractionHand hand, Vec3 location) {
      }

      @Override
      public void onAttack() {
        attack[0] = true;
      }
    });
    return attack[0];
  }
}
