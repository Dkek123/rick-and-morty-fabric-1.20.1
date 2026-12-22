package dev.dkk.rickmorty.client;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.text.Text;
import java.util.Random;

/** Local-only signal corruption overlay; it imitates a glitched broadcast without swapping resource packs. */
public final class GlitchHud {
    private static int ticksLeft;
    private static int style;
    private static int age;
    private static final Random RANDOM = new Random();

    private GlitchHud() {}

    public static void start(int duration, int visualStyle) {
        ticksLeft = Math.max(ticksLeft, duration);
        style = Math.floorMod(visualStyle, 4);
        age = 0;
    }

    public static void register() {
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (ticksLeft > 0) {
                ticksLeft--;
                age++;
            }
        });
        HudRenderCallback.EVENT.register((context, tickDelta) -> {
            MinecraftClient client = MinecraftClient.getInstance();
            if (ticksLeft <= 0 || client.player == null) return;
            render(client, context);
        });
    }

    private static void render(MinecraftClient client, DrawContext context) {
        int width = client.getWindow().getScaledWidth();
        int height = client.getWindow().getScaledHeight();
        int pulse = age % 18;
        int intensity = ticksLeft < 40 ? Math.min(120, ticksLeft * 3) : 72;

        context.fill(0, 0, width, height, style == 1 ? 0x1600FFB5 : 0x180A00A8);
        if (pulse < 4 || pulse > 12) {
            for (int i = 0; i < 7; i++) {
                int y = RANDOM.nextInt(Math.max(1, height));
                int x = RANDOM.nextInt(Math.max(1, width / 2));
                int barWidth = Math.max(12, width / (4 + RANDOM.nextInt(5)));
                int color = switch (style) {
                    case 1 -> 0x5500FFE1;
                    case 2 -> 0x55FF31A8;
                    case 3 -> 0x55D5FF2F;
                    default -> 0x557A4CFF;
                };
                context.fill(x, y, Math.min(width, x + barWidth), y + 1 + RANDOM.nextInt(3), color);
                if (i % 3 == 0) context.fill(Math.max(0, width - x - barWidth), y + 2,
                        Math.max(0, width - x), y + 3, 0x44FFFFFF);
            }
        }
        if (pulse < 3) {
            context.fill(0, height / 3, width, height / 3 + 2, 0x44FFFFFF);
            context.fill(0, height * 2 / 3, width, height * 2 / 3 + 1, 0x3300FFFF);
        }

        String[] labels = {
                "REALITY.EXE // SIGNAL LOST",
                "DIMENSION 404 // PLEASE STAND BY",
                "CABLE TV // CHANNEL HIJACKED",
                "RICK_OS // MEMORY CORRUPTED"
        };
        String label = labels[style];
        int x = 7 + (pulse < 5 ? RANDOM.nextInt(9) - 4 : 0);
        int y = 8 + (pulse < 5 ? RANDOM.nextInt(7) - 3 : 0);
        context.drawTextWithShadow(client.textRenderer, Text.literal(label), x + 1, y + 1, 0xFF171717);
        context.drawTextWithShadow(client.textRenderer, Text.literal(label), x, y,
                style == 2 ? 0xFFFF4DA8 : (style == 3 ? 0xFFB7FF43 : 0xFF61F5E9));

        int counterWidth = Math.max(1, Math.min(width - 14, (width - 14) * ticksLeft / Math.max(1, ticksLeft + 100)));
        context.fill(7, height - 8, Math.min(width - 7, 7 + counterWidth), height - 6, 0xAA52F4E8);
        if (pulse == 1 || pulse == 2) {
            context.fill(width / 2 - 36, height / 2 - 10, width / 2 + 36, height / 2 + 10, 0xAA09001C);
            context.drawCenteredTextWithShadow(client.textRenderer, Text.literal("СИГНАЛ СЛОМАН"),
                    width / 2, height / 2 - 3, 0xFFFF5DB4);
        }
    }
}
