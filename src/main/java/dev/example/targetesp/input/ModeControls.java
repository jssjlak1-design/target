package dev.example.targetesp.input;

import com.mojang.brigadier.arguments.StringArgumentType;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.command.CommandSource;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;
import java.util.Arrays;

public final class ModeControls {
    private static KeyBinding cycleKey;
    private ModeControls() {}

    public static void register(ModeManager modes) {
        // VERIFY-1.21.11: с 1.21.9 конструктор KeyBinding принимает KeyBinding.Category, а не String
        KeyBinding.Category cat = KeyBinding.Category.create(Identifier.of("targetesp", "main"));
        cycleKey = KeyBindingHelper.registerKeyBinding(
                new KeyBinding("key.targetesp.cycle", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_BRACKET, cat));

        ClientCommandRegistrationCallback.EVENT.register((dispatcher, access) -> dispatcher.register(
            ClientCommandManager.literal("targetesp")
                .then(ClientCommandManager.literal("next").executes(c -> {
                    c.getSource().sendFeedback(Text.literal("Target ESP: " + modes.next())); return 1; }))
                .then(ClientCommandManager.literal("mode")
                    .then(ClientCommandManager.argument("name", StringArgumentType.word())
                        .suggests((c, b) -> CommandSource.suggestMatching(
                                Arrays.stream(Mode.values()).map(m -> m.name().toLowerCase()).toList(), b))
                        .executes(c -> {
                            Mode m = Mode.parse(StringArgumentType.getString(c, "name"));
                            if (m == null) { c.getSource().sendFeedback(Text.literal("Unknown mode")); return 0; }
                            modes.set(m);
                            c.getSource().sendFeedback(Text.literal("Target ESP: " + m)); return 1;
                        })))));
    }

    public static void tick(MinecraftClient mc, ModeManager modes) {
        while (cycleKey.wasPressed()) {
            Mode m = modes.next();
            if (mc.player != null) mc.player.sendMessage(Text.literal("Target ESP: " + m), true);
        }
    }
}
