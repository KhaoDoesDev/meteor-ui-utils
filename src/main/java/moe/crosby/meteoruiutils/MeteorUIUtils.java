package moe.crosby.meteoruiutils;

import com.mojang.logging.LogUtils;
import it.unimi.dsi.fastutil.ints.Int2ObjectArrayMap;
import meteordevelopment.meteorclient.MeteorClient;
import meteordevelopment.meteorclient.addons.GithubRepo;
import meteordevelopment.meteorclient.addons.MeteorAddon;
import meteordevelopment.meteorclient.commands.Commands;
import meteordevelopment.meteorclient.events.packets.PacketEvent;
import meteordevelopment.meteorclient.gui.widgets.pressable.WButton;
import meteordevelopment.orbit.EventHandler;
import moe.crosby.meteoruiutils.commands.ClearGUI;
import moe.crosby.meteoruiutils.commands.LoadGUI;
import moe.crosby.meteoruiutils.utils.OverlayContainer;
import moe.crosby.meteoruiutils.utils.SharedVariables;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.screen.SleepingChatScreen;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.client.gui.screen.ingame.LecternScreen;
import net.minecraft.client.gui.screen.ingame.SignEditScreen;
import net.minecraft.network.packet.c2s.play.*;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.screen.sync.ItemStackHash;
import net.minecraft.text.Text;
import org.slf4j.Logger;

import java.util.List;

import static meteordevelopment.meteorclient.MeteorClient.mc;

@Environment(EnvType.CLIENT)
public class MeteorUIUtils extends MeteorAddon {
    public static final String MOD_ID = "meteor-ui-utils";
    public static final String MOD_NAME = "Meteor UI Utils";
    public static final Logger LOG = LogUtils.getLogger();

    private boolean cancelNextSignPacket;

    @Override
    public void onInitialize() {
        Commands.add(new ClearGUI());
        Commands.add(new LoadGUI());
        MeteorClient.EVENT_BUS.subscribe(this);

        OverlayContainer.hookWindow(SleepingChatScreen.class, (container, theme, screen) -> {
            var window = container.addWindow(theme.window("Sleeping Chat"));

            WButton button = window.add(theme.button("Client Wake Up")).expandX().widget();
            button.action = () -> {
                mc.player.wakeUp();
                mc.setScreen(null);
            };
        });

        OverlayContainer.hookWindow(SignEditScreen.class, (container, theme, screen) -> {
            var window = container.addWindow(theme.window("Sign Edit"));

            WButton button = window.add(theme.button("Clientside Close")).expandX().widget();
            button.action = () -> {
                mc.setScreen(null);
                cancelNextSignPacket = true;
            };
        });

        OverlayContainer.hookWindows(
            List.of(HandledScreen.class, LecternScreen.class),
            (container, theme, screen) -> {
                if (mc.player == null || mc.getNetworkHandler() == null) return;
                var window = container.addWindow(theme.window("Handled Screen"));

                window.add(theme.button("Client-Side Close")).expandX().widget().action =
                    () -> mc.setScreen(null);

                window.add(theme.button("Server-Side Close")).expandX().widget().action =
                    () -> mc.getNetworkHandler().sendPacket(
                        new CloseHandledScreenC2SPacket(mc.player.currentScreenHandler.syncId)
                    );

                WButton preventPacketsBtn = window.add(
                    theme.button(SharedVariables.preventPackets ? "Preventing Packets" : "Prevent Packets")
                ).expandX().widget();

                preventPacketsBtn.action = () -> {
                    SharedVariables.preventPackets = !SharedVariables.preventPackets;
                    preventPacketsBtn.set(SharedVariables.preventPackets ? "Preventing Packets" : "Prevent Packets");
                };

                WButton delayPacketsBtn = window.add(
                    theme.button(SharedVariables.delayPackets ? "Delaying Packets" : "Delay Packets")
                ).expandX().widget();

                delayPacketsBtn.action = () -> {
                    SharedVariables.delayPackets = !SharedVariables.delayPackets;
                    delayPacketsBtn.set(SharedVariables.delayPackets ? "Delaying Packets" : "Delay Packets");
                    if (!SharedVariables.delayPackets) {
                        if (!SharedVariables.delayedPacketsList.isEmpty()) {
                            for (var packet : SharedVariables.delayedPacketsList) mc.getNetworkHandler().sendPacket(packet);
                            mc.player.sendMessage(
                                Text.literal("Sent %s packets.".formatted(SharedVariables.delayedPacketsList.size())),
                                false
                            );
                            SharedVariables.delayedPacketsList.clear();
                        }
                    }
                };

                window.add(theme.button("Disconnect")).expandX().widget().action = () -> {
                    if (SharedVariables.delayPackets) {
                        SharedVariables.delayPackets = false;
                        for (var packet : SharedVariables.delayedPacketsList) mc.getNetworkHandler().sendPacket(packet);
                        disconnect("Disconnected [%s packets sent]".formatted(SharedVariables.delayedPacketsList.size()));
                        SharedVariables.delayedPacketsList.clear();
                    } else disconnect("Disconnected");
                };

                WButton load = theme.button("Load GUI");
                WButton save = window.add(theme.button("Save GUI")).expandX().widget();

                save.action = () -> {
                    load.visible = true;
                    SharedVariables.storedScreen = screen;
                    SharedVariables.storedScreenHandler = mc.player.currentScreenHandler;
                };

                load.visible = SharedVariables.storedScreen != null && SharedVariables.storedScreenHandler != null;
                load.action = () -> {
                    if (SharedVariables.storedScreen != null && SharedVariables.storedScreenHandler != null) {
                        mc.setScreen(SharedVariables.storedScreen);
                        mc.player.currentScreenHandler = SharedVariables.storedScreenHandler;
                    }
                };

                window.add(load).expandX();

                window.add(theme.label("Sync ID: " + mc.player.currentScreenHandler.syncId));
                window.add(theme.label("Revision: " + mc.player.currentScreenHandler.getRevision()));

                window.add(theme.button("Copy Sync ID")).expandX().widget().action =
                    () -> mc.keyboard.setClipboard(
                        String.valueOf(mc.player.currentScreenHandler.syncId)
                    );

                window.add(theme.button("Copy Revision")).expandX().widget().action =
                    () -> mc.keyboard.setClipboard(
                        String.valueOf(mc.player.currentScreenHandler.getRevision())
                    );

                var fabricateWindow = container.addWindow(theme.window("Fabricate Packet"));
                fabricateWindow.visible = false;

                fabricateWindow.add(theme.label("Sync ID:"));
                var syncIdInput = fabricateWindow.add(theme.textBox("", String.valueOf(MeteorClient.mc.player.currentScreenHandler.syncId))).expandX().widget();
                fabricateWindow.add(theme.label("Revision:"));
                var revisionInput = fabricateWindow.add(theme.textBox("", String.valueOf(MeteorClient.mc.player.currentScreenHandler.getRevision()))).expandX().widget();
                fabricateWindow.add(theme.label("Slot:"));
                var slotInput = fabricateWindow.add(theme.textBox("")).expandX().widget();
                fabricateWindow.add(theme.label("Button:"));
                var buttonInput = fabricateWindow.add(theme.textBox("")).expandX().widget();
                fabricateWindow.add(theme.label("Action:"));
                var actionInput = fabricateWindow.add(theme.dropdown(CONTAINER_ACTIONS.values(), CONTAINER_ACTIONS.PICKUP)).expandX().widget();
                fabricateWindow.add(theme.label("Amount:"));
                var amountInput = fabricateWindow.add(theme.textBox("1")).expandX().widget();

                fabricateWindow.add(theme.button("Send")).expandX().widget().action = () -> {
                    try {
                        var syncId = Integer.parseInt(syncIdInput.get());
                        var revision = Integer.parseInt(revisionInput.get());
                        var slotId = Short.parseShort(slotInput.get());
                        var button = Byte.parseByte(buttonInput.get());
                        var action = SlotActionType.valueOf(actionInput.get().name());
                        var amount = Integer.parseInt(amountInput.get());
                        if (amount < 1) return;
                        ClickSlotC2SPacket packet = new ClickSlotC2SPacket(
                            syncId,
                            revision,
                            slotId,
                            button,
                            action,
                            new Int2ObjectArrayMap<>(),
                            ItemStackHash.EMPTY
                        );
                        for (int i = 0; i < amount; i++) {
                            if (SharedVariables.delayPackets) SharedVariables.delayedPacketsList.add(packet);
                            else mc.getNetworkHandler().sendPacket(packet);
                        }
                        mc.player.sendMessage(Text.literal("Sent %s fabricated packets.".formatted(amount) + (SharedVariables.delayPackets ? " (Delayed)" : "")), false);
                    } catch (NumberFormatException ignored) {

                    }
                };

                fabricateWindow.add(theme.button("Close")).expandX().widget().action = () -> {
                    // todo: make it completely remove
                    fabricateWindow.visible = false;
                };

                window.add(theme.button("Fabricate Packet")).expandX().widget().action = () -> {
                    if (!fabricateWindow.visible) fabricateWindow.visible = true;
                };
            }
        );
    }

    @EventHandler
    private void onPacket(PacketEvent.Send event) {
        if (cancelNextSignPacket && event.packet instanceof UpdateSignC2SPacket) {
            cancelNextSignPacket = false;
            event.cancel();
            return;
        }

        if (!(event.packet instanceof ClickSlotC2SPacket
            || event.packet instanceof ButtonClickC2SPacket)) return;

        if (SharedVariables.preventPackets) {
            event.cancel();
            return;
        }

        if (SharedVariables.delayPackets) {
            SharedVariables.delayedPacketsList.add(event.packet);
            event.cancel();
        }
    }

    public static void disconnect(String text) {
        disconnect(Text.literal(text));
    }

    public static void disconnect(Text text) {
        if (mc.getNetworkHandler() == null) return;
        mc.getNetworkHandler().getConnection().disconnect(Text.literal("[" + MOD_NAME + "] ").append(text));
    }

    @Override
    public String getPackage() {
        return "moe.crosby.meteoruiutils";
    }

    @Override
    public GithubRepo getRepo() {
        return new GithubRepo("crosby-moe", "meteor-ui-utils", "main");
    }

    enum CONTAINER_ACTIONS {
        PICKUP,
        QUICK_MOVE,
        SWAP,
        CLONE,
        THROW,
        QUICK_CRAFT,
        PICKUP_ALL
    }
}
