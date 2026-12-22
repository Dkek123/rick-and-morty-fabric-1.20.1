package dev.dkk.rickmorty.screen;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

/** A compact in-game quick-start guide, designed to fit small GUI scales. */
public class GuidebookScreen extends Screen {
    private static final String[][] PAGES = {
        {"Добро пожаловать в мультивселенную!","","Рик оставил тебе несколько","полезных устройств. Некоторые","сломаны. Некоторые опасны.","Почти все — плохая идея.","","Эта книга объяснит, как","пользоваться технологиями."},
        {"ПОРТАЛЬНАЯ ПУШКА","","Shift + ПКМ — открыть навигатор.","Введи X, Y, Z вручную или","оставь текущие координаты.","Мир / Незер / Энд / Цитадель /","Кроненбергские пустоши.","","Если точка над пустотой, портал","поищет ближайший остров."},
        {"МИСТЕР МИСИКС","","Нажми на Коробку Мисиксов.","ПКМ по Мисиксу — список задач.","","Он добывает дерево, руду,","урожай и предметы.","Новая команда: туннель 1×2 до","10 блоков. Он проверит пол и","не станет копать лаву."},
        {"ГАДЖЕТЫ РИКА","","Криоизлучатель: удерживай ПКМ.","4 секунды луча, затем 2 секунды","перезарядки.","","Сингулярность тянет существ","даже сквозь стены.","Масло заставляет цель скользить.","Сыворотка даёт случайную","мутацию с побочными эффектами."},
        {"МУЛЬТИВСЕЛЕНСКИЙ ХАОС","","Включи Переключатель хаоса.","Событие появляется примерно","раз в минуту.","","В кабеле есть лаборатория-данж","и босс с второй фазой.","Get Schwifty длится 32 секунды.","Петрик игнорирует капусточку."}
    };

    private final int page;
    public GuidebookScreen() { this(0); }
    private GuidebookScreen(int page) {
        super(Text.literal("Путеводитель по мультивселенной"));
        this.page = Math.max(0, Math.min(PAGES.length - 1, page));
    }

    @Override
    protected void init() {
        int panelWidth = Math.min(290, width - 12);
        int panelX = (width - panelWidth) / 2;
        int panelHeight = Math.min(244, height - 8);
        int y = Math.max(4, (height - panelHeight) / 2);
        addDrawableChild(ButtonWidget.builder(Text.literal("‹ Назад"), b -> {
            if (page > 0 && client != null) client.setScreen(new GuidebookScreen(page - 1));
        }).dimensions(panelX + 8, y + panelHeight - 48, 82, 18).build()).active = page > 0;
        addDrawableChild(ButtonWidget.builder(Text.literal("Дальше ›"), b -> {
            if (page < PAGES.length - 1 && client != null) client.setScreen(new GuidebookScreen(page + 1));
        }).dimensions(panelX + panelWidth - 90, y + panelHeight - 48, 82, 18).build()).active = page < PAGES.length - 1;
        addDrawableChild(ButtonWidget.builder(Text.literal("Закрыть"), b -> close())
                .dimensions(width / 2 - 38, y + panelHeight - 25, 76, 16).build());
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        renderBackground(context);
        int panelWidth = Math.min(290, width - 12);
        int panelHeight = Math.min(244, height - 8);
        int x = (width - panelWidth) / 2;
        int y = Math.max(6, (height - panelHeight) / 2);
        context.fill(x, y, x + panelWidth, y + panelHeight, 0xF5DCC99A);
        context.fill(x + 3, y + 3, x + panelWidth - 3, y + panelHeight - 3, 0xFF2A1D19);
        context.fill(x + 6, y + 6, x + panelWidth - 6, y + panelHeight - 6, 0xFFF0DFAF);
        context.fill(x + 6, y + 6, x + panelWidth - 6, y + 27, 0xFF7B4B2D);
        context.drawCenteredTextWithShadow(textRenderer, Text.literal("RICK'S MULTIVERSE FIELD GUIDE"),
                width / 2, y + 12, 0xFFB8FF83);
        int lineY = y + 38;
        for (String line : PAGES[page]) {
            if (line.isEmpty()) { lineY += 5; continue; }
            int color = line.equals(line.toUpperCase()) && line.length() < 30 ? 0xFF247B4B : 0xFF3B2E24;
            context.drawText(textRenderer, line, x + 17, lineY, color, false);
            lineY += 10;
        }
        context.drawCenteredTextWithShadow(textRenderer, Text.literal((page + 1) + " / " + PAGES.length),
                width / 2, y + panelHeight - 61, 0xFF5C4936);
        super.render(context, mouseX, mouseY, delta);
    }

    @Override public boolean shouldPause() { return false; }
}
