package moe.crosby.meteoruiutils.utils;

import net.minecraft.client.gui.screen.Screen;
import net.minecraft.network.packet.Packet;
import net.minecraft.screen.ScreenHandler;

import java.util.ArrayList;

public class SharedVariables {
    public static boolean preventPackets = false;
    public static boolean delayPackets = false;

    public static ArrayList<Packet<?>> delayedPacketsList = new ArrayList<>();

    public static Screen storedScreen = null;
    public static ScreenHandler storedScreenHandler = null;
}
