package com.tpwalke2.plausiblyvanilla.testsupport;

import net.minecraft.advancements.triggers.CriteriaTriggers;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.CommonListenerCookie;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;

/** Mock players for advancement game tests. */
public final class GameTestPlayers {
    private GameTestPlayers() {}

    /** A mock server player whose advancement listeners are registered, as vanilla does when a player joins. */
    public static ServerPlayer joined(GameTestHelper helper) {
        ServerPlayer player = (ServerPlayer) helper.makeMockServerPlayer(GameType.SURVIVAL);
        // The mock player has no connection; vanilla builds this object on join, and it attaches itself to the player.
        new ServerGamePacketListenerImpl(helper.getLevel().getServer(), new Connection(PacketFlow.SERVERBOUND), player,
                CommonListenerCookie.createInitial(player.getGameProfile(), false));
        player.getAdvancements().reload(helper.getLevel().getServer().getAdvancements());
        return player;
    }

    /** Puts a copy of {@code stack} in the inventory and fires the trigger vanilla fires for it. */
    public static void obtain(ServerPlayer player, ItemStack stack) {
        player.getInventory().add(stack.copy());
        CriteriaTriggers.INVENTORY_CHANGED.trigger(player, player.getInventory(), stack);
    }
}
