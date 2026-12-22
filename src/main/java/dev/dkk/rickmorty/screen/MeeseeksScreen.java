package dev.dkk.rickmorty.screen;

import dev.dkk.rickmorty.network.ModNetworking;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

public class MeeseeksScreen extends Screen {
    private final int entityId;
    private int panelX, panelY, panelW, panelH;

    public MeeseeksScreen(int entityId) {
        super(Text.literal("Mr. Meeseeks task selector"));
        this.entityId = entityId;
    }

    @Override
    protected void init() {
        panelW = Math.max(180, Math.min(300, width - 16));
        panelH = Math.max(160, Math.min(190, height - 16));
        panelX = (width - panelW) / 2;
        panelY = (height - panelH) / 2;
        String[] labels = {"Добывать дерево", "Собрать урожай", "Охранять меня", "Собрать вещи"};
        for (int i = 0; i < labels.length; i++) {
            final int command = i;
            addDrawableChild(ButtonWidget.builder(Text.literal(labels[i]), b -> sendCommand(command))
                    .dimensions(panelX + 14, panelY + 34 + i * 25, panelW - 28, 22).build());
        }
        addDrawableChild(ButtonWidget.builder(Text.literal("Закрыть"), b -> close())
                .dimensions(panelX + panelW - 80, panelY + panelH - 24, 66, 18).build());
    }

    private void sendCommand(int command) {
        var buf = PacketByteBufs.create(); buf.writeVarInt(entityId); buf.writeVarInt(command);
        ClientPlayNetworking.send(ModNetworking.MEESEEKS_COMMAND, buf);
        close();
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        renderBackground(context);
        context.fill(panelX, panelY, panelX + panelW, panelY + panelH, 0xEE09232C);
        context.fill(panelX, panelY, panelX + panelW, panelY + 3, 0xFF35E2D0);
        context.fill(panelX, panelY, panelX + 3, panelY + panelH, 0xFF35E2D0);
        context.fill(panelX + panelW - 3, panelY, panelX + panelW, panelY + panelH, 0xFF35E2D0);
        context.drawCenteredTextWithShadow(textRenderer, Text.literal("I'M MISTER MEESEEKS!"), width / 2, panelY + 14, 0xFF69F5EC);
        super.render(context, mouseX, mouseY, delta);
    }

    @Override
    public boolean shouldPause() { return false; }
}
