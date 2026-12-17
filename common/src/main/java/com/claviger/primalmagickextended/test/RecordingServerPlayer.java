package com.claviger.primalmagickextended.test;

import com.mojang.authlib.GameProfile;
import com.verdantartifice.primalmagick.platform.Services;
import io.netty.channel.ChannelHandler;
import io.netty.channel.embedded.EmbeddedChannel;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.ProtocolInfo;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.network.protocol.game.GameProtocols;
import net.minecraft.network.protocol.game.ServerGamePacketListener;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.CommonListenerCookie;
import net.minecraft.server.network.ServerGamePacketListenerImpl;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * A mock server player, set up like the ones made by Primal Magick's AbstractBaseTest, that records every system and
 * overlay message sent to it so tests can confirm which feedback the player was given. Official Primal Magick has no
 * hook for a custom mock player class, so the mock connection setup is repeated here.
 */
public class RecordingServerPlayer extends ServerPlayer {
    private final List<Component> systemMessages = new ArrayList<>();
    private final List<Component> overlayMessages = new ArrayList<>();

    private RecordingServerPlayer(ServerLevel level, CommonListenerCookie cookie) {
        super(level.getServer(), level, cookie.gameProfile(), cookie.clientInformation());
    }

    /**
     * Creates a recording mock player with a working mock connection, optionally adding it to the test level.
     */
    public static RecordingServerPlayer create(GameTestHelper helper, boolean joinLevel) {
        ServerLevel level = helper.getLevel();
        CommonListenerCookie cookie = CommonListenerCookie.createInitial(new GameProfile(UUID.randomUUID(), "test-mock-player"), false);
        RecordingServerPlayer player = new RecordingServerPlayer(level, cookie);
        // Fully qualified: inside a ServerPlayer subclass, a bare Connection is the inherited WaypointTransmitter.Connection
        net.minecraft.network.Connection connection = new net.minecraft.network.Connection(PacketFlow.SERVERBOUND);
        new EmbeddedChannel(new ChannelHandler[]{connection});
        MinecraftServer server = level.getServer();
        ServerGamePacketListenerImpl listener = new ServerGamePacketListenerImpl(server, connection, player, cookie);
        ProtocolInfo<ServerGamePacketListener> info = GameProtocols.SERVERBOUND_TEMPLATE.bind(RegistryFriendlyByteBuf.decorator(server.registryAccess()), listener);
        connection.setupInboundProtocol(info, listener);
        Services.TEST.configureMockConnection(connection);
        if (joinLevel) {
            server.getPlayerList().placeNewPlayer(connection, player, cookie);
        }
        return player;
    }

    @Override
    public boolean isSpectator() {
        return false;
    }

    @Override
    public boolean isCreative() {
        return true;
    }

    @Override
    public void sendSystemMessage(Component message, boolean overlay) {
        (overlay ? this.overlayMessages : this.systemMessages).add(message);
        super.sendSystemMessage(message, overlay);
    }

    public boolean hasSystemMessage(String translationKey) {
        return hasKey(this.systemMessages, translationKey);
    }

    public boolean hasOverlayMessage(String translationKey) {
        return hasKey(this.overlayMessages, translationKey);
    }

    private static boolean hasKey(List<Component> messages, String translationKey) {
        return messages.stream().anyMatch(m -> m.getContents() instanceof TranslatableContents contents && contents.getKey().equals(translationKey));
    }
}
