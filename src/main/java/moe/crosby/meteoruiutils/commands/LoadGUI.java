package moe.crosby.meteoruiutils.commands;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import meteordevelopment.meteorclient.commands.Command;
import moe.crosby.meteoruiutils.utils.SharedVariables;
import net.minecraft.command.CommandSource;

public class LoadGUI extends Command {
    public LoadGUI() {
        super("loadgui", "Loads the saved gui if exists.");
    }

    @Override
    public void build(LiteralArgumentBuilder<CommandSource> builder) {
        builder.executes(context -> {
            if (SharedVariables.storedScreen != null && SharedVariables.storedScreenHandler != null) {
                mc.setScreen(null);
                mc.setScreen(SharedVariables.storedScreen);
                mc.player.currentScreenHandler = SharedVariables.storedScreenHandler;
                info("Loaded your saved gui.");
            } else {
                error("You haven't saved a gui yet!");
            }
            return SINGLE_SUCCESS;
        });
    }
}
