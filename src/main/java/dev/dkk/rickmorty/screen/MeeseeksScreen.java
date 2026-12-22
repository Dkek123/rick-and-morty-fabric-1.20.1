package dev.dkk.rickmorty.screen;

import dev.dkk.rickmorty.network.ModNetworking;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

public class MeeseeksScreen extends Screen {
    private static final String[] COMMANDS = {
            "Добывать дерево", "Собрать урожай", "Охранять меня",
            "Собрать вещи", "Добыть руду", "Прокопать туннель",
            "Следовать за мной", "Принести еду", "Подлечить меня", "Потанцевать!"
    };
    private static final String[] COMPACT_COMMANDS = {
            "Дерево", "Урожай", "Охрана", "Вещи", "Руда", "Туннель 1×2",
            "Следуй за мной", "Еда", "Лечение", "Танец"
    };
    private final int entityId;
    private int panelX, panelY, panelW, panelH;

    public MeeseeksScreen(int entityId) {
        super(Text.literal("Mr. Meeseeks task selector"));
        this.entityId = entityId;
    }

    @Override
    protected void init() {
        panelW = Math.max(1, Math.min(360, width - 8));
        panelH = Math.max(1, Math.min(330, height - 8));
        panelX = (width - panelW) / 2;
        panelY = (height - panelH) / 2;
        boolean compact = panelW < 320 || panelH < 240;
        int columns = panelW >= 140 ? 2 : 1;
        int buttonGap = compact ? 4 : 5;
        int innerWidth = Math.max(1, panelW - 24);
        int buttonWidth = columns == 2 ? Math.max(1, (innerWidth - buttonGap) / 2) : innerWidth;
        int rowHeight = compact ? 18 : 24;
        int buttonHeight = compact ? 16 : 21;
        int top = panelY + (compact ? 31 : 40);
        for (int i = 0; i < COMMANDS.length; i++) {
            final int command = i;
            int column = columns == 2 ? i % 2 : 0;
            int row = columns == 2 ? i / 2 : i;
            int x = panelX + 12 + column * (buttonWidth + buttonGap);
            int y = top + row * rowHeight;
            if (y + buttonHeight > panelY + panelH - 24) break;
            String label = compact ? COMPACT_COMMANDS[i] : COMMANDS[i];
            addDrawableChild(ButtonWidget.builder(Text.literal(label), button -> sendCommand(command))
                    .dimensions(x, y, buttonWidth, buttonHeight).build());
        }
        addDrawableChild(ButtonWidget.builder(Text.literal("Закрыть"), button -> close())
                .dimensions(panelX + Math.max(4, panelW - 78), panelY + panelH - 21, Math.min(70, Math.max(1, panelW - 8)), 16).build());
    }

    private void sendCommand(int command) {
        var buf = PacketByteBufs.create();
        buf.writeVarInt(entityId);
        buf.writeVarInt(command);
        ClientPlayNetworking.send(ModNetworking.MEESEEKS_COMMAND, buf);
        close();
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        renderBackground(context);
        context.fill(panelX, panelY, panelX + panelW, panelY + panelH, 0xF20A1A26);
        context.fill(panelX, panelY, panelX + panelW, panelY + 3, 0xFF35E2D0);
        context.fill(panelX, panelY, panelX + 3, panelY + panelH, 0xFF35E2D0);
        context.fill(panelX + panelW - 3, panelY, panelX + panelW, panelY + panelH, 0xFF35E2D0);
        context.fill(panelX, panelY + panelH - 3, panelX + panelW, panelY + panelH, 0xFF35E2D0);
        boolean compact = panelW < 320 || panelH < 240;
        context.drawCenteredTextWithShadow(textRenderer, Text.literal(panelW < 220 ? "MEESEEKS" : "I'M MISTER MEESEEKS!"), width / 2, panelY + (compact ? 7 : 14), 0xFF69F5EC);
        if (!compact) context.drawCenteredTextWithShadow(textRenderer, Text.literal("Что мне сделать?"), width / 2, panelY + 27, 0xFFB8E8E8);
        super.render(context, mouseX, mouseY, delta);
    }

    @Override
    public boolean shouldPause() { return false; }
}
