package moe.crosby.meteoruiutils.commands;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import meteordevelopment.meteorclient.commands.Command;
import moe.crosby.meteoruiutils.utils.SharedVariables;
import net.minecraft.command.CommandSource;

public class ClearGUI extends Command {
    public ClearGUI() {
        super("cleargui", "Clears the GUI you have saved.");
    }

    @Override
    public void build(LiteralArgumentBuilder<CommandSource> builder) {
        builder.executes(context -> {
            if (SharedVariables.storedScreen != null && SharedVariables.storedScreenHandler != null) {
                SharedVariables.storedScreen = null;
                SharedVariables.storedScreenHandler = null;
                info("Cleared your saved gui.");
            } else {
                error("You haven't saved a gui yet!");
            }
            return SINGLE_SUCCESS;
        });
    }
}
