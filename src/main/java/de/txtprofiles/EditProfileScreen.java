package de.txtprofiles;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.server.packs.repository.Pack;

import java.util.ArrayList;
import java.util.List;

public class EditProfileScreen extends Screen {
    private final Screen parent;
    private final String oldName;
    private final List<String> selected = new ArrayList<>();
    private String name;
    private int page = 0;

    public EditProfileScreen(Screen parent, String oldName) {
        super(Component.literal("Profil bearbeiten"));
        this.parent = parent;
        this.oldName = oldName;
        this.name = oldName == null ? "Profil " + (ProfileStore.PROFILES.size() + 1) : oldName;
        if (oldName != null) selected.addAll(ProfileStore.PROFILES.get(oldName));
    }

    @Override
    protected void init() {
        var repo = minecraft.getResourcePackRepository();
        repo.reload();
        List<Pack> packs = repo.getAvailablePacks().stream().filter(p -> !p.isRequired()).toList();

        EditBox box = new EditBox(font, width / 2 - 100, 28, 200, 20, Component.literal("Name"));
        box.setValue(name);
        box.setResponder(text -> name = text);
        addRenderableWidget(box);

        int perPage = Math.max(1, (height - 120) / 22);
        int pages = Math.max(1, (packs.size() + perPage - 1) / perPage);
        page = Math.min(page, pages - 1);
        int y = 54;
        for (int i = page * perPage; i < Math.min(packs.size(), (page + 1) * perPage); i++) {
            Pack pack = packs.get(i);
            String id = pack.getId();
            String mark = selected.contains(id) ? "[X] " : "[  ] ";
            button(Component.literal(mark).append(pack.getTitle()), width / 2 - 150, y, 300, () -> {
                if (!selected.remove(id)) selected.add(id);
                rebuildWidgets();
            });
            y += 22;
        }
        if (pages > 1) {
            button(Component.literal("<"), width / 2 - 150, height - 52, 30, () -> { page = Math.max(0, page - 1); rebuildWidgets(); });
            button(Component.literal(">"), width / 2 + 120, height - 52, 30, () -> { page++; rebuildWidgets(); });
        }
        button(Component.literal("Speichern"), width / 2 - 105, height - 28, 100, this::saveProfile);
        button(Component.literal("Abbrechen"), width / 2 + 5, height - 28, 100, this::onClose);
    }

    private void saveProfile() {
        String newName = name.trim();
        // leerer oder schon vergebener Name wird nicht gespeichert
        if (newName.isEmpty() || (!newName.equals(oldName) && ProfileStore.PROFILES.containsKey(newName))) return;
        if (oldName != null) ProfileStore.PROFILES.remove(oldName);
        ProfileStore.PROFILES.put(newName, new ArrayList<>(selected));
        ProfileStore.save();
        onClose();
    }

    private void button(Component text, int x, int y, int w, Runnable action) {
        addRenderableWidget(Button.builder(text, b -> action.run()).bounds(x, y, w, 20).build());
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
        super.render(g, mouseX, mouseY, delta);
        g.drawCenteredString(font, title, width / 2, 12, 0xFFFFFFFF);
    }

    @Override
    public void onClose() {
        minecraft.setScreen(parent);
    }
}
