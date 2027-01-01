package de.txtprofiles;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;

public class ProfilesScreen extends Screen {
    private static final int PER_PAGE = 5;
    private final Screen parent;
    private int page = 0;

    public ProfilesScreen(Screen parent) {
        super(Component.literal("TXT Profiles"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        var names = new ArrayList<>(ProfileStore.PROFILES.keySet());
        int pages = Math.max(1, (names.size() + PER_PAGE - 1) / PER_PAGE);
        page = Math.min(page, pages - 1);
        int x = width / 2 - 155, y = 35;
        for (int i = page * PER_PAGE; i < Math.min(names.size(), (page + 1) * PER_PAGE); i++) {
            String name = names.get(i);
            button("Anwenden: " + name, x, y, 190, () -> ProfileStore.apply(name));
            button("Bearbeiten", x + 195, y, 60, () -> minecraft.setScreen(new EditProfileScreen(this, name)));
            button("Löschen", x + 260, y, 50, () -> {
                ProfileStore.PROFILES.remove(name);
                ProfileStore.save();
                rebuildWidgets();
            });
            y += 24;
        }
        if (pages > 1) {
            button("<", x, height - 52, 30, () -> { page = Math.max(0, page - 1); rebuildWidgets(); });
            button(">", x + 280, height - 52, 30, () -> { page++; rebuildWidgets(); });
        }
        button("Erstellen", width / 2 - 105, height - 28, 100, () -> minecraft.setScreen(new EditProfileScreen(this, null)));
        button("Zurück", width / 2 + 5, height - 28, 100, this::onClose);
    }

    private void button(String text, int x, int y, int w, Runnable action) {
        addRenderableWidget(Button.builder(Component.literal(text), b -> action.run()).bounds(x, y, w, 20).build());
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
        super.render(g, mouseX, mouseY, delta);
        g.drawCenteredString(font, title, width / 2, 15, 0xFFFFFFFF);
    }

    @Override
    public void onClose() {
        minecraft.setScreen(parent);
    }
}
