package de.nxy.nixie;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/** Zeichnet das gesamte HUD des Nixie Clients. */
public final class Hud {
    private static final EquipmentSlot[] ARMOR_SLOTS = {
            EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
    private static final String[] DIRS = {"S", "SW", "W", "NW", "N", "NO", "O", "SO"};
    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("HH:mm");
    private static Item[] countItems;
    private static ItemStack[] countStacks;

    private Hud() {}

    public static void render(DrawContext ctx) {
        MinecraftClient mc = MinecraftClient.getInstance();
        Logic.pollClicks(mc);
        Logic.frame(mc);

        ClientPlayerEntity p = mc.player;
        if (p == null || mc.world == null || mc.options.hudHidden) return;

        TextRenderer tr = mc.textRenderer;
        int w = ctx.getScaledWindowWidth();
        int h = ctx.getScaledWindowHeight();
        int accent = Settings.accent();
        long now = System.currentTimeMillis();

        // ---------- Info-Zeilen oben links ----------
        int y = 5;
        int x = 5;
        if (Modules.WATERMARK.isEnabled()) y = pill(ctx, tr, x, y, "NIXIE CLIENT", accent, accent);
        if (Modules.SERVERIP.isEnabled()) y = pill(ctx, tr, x, y, Nixie.SERVER_NAME + "  " + Nixie.SERVER_IP, accent, 0xFFFFFFFF);
        if (Modules.FPS.isEnabled()) y = pill(ctx, tr, x, y, "FPS: " + mc.getCurrentFps(), accent, 0xFFFFFFFF);
        if (Modules.PING.isEnabled()) {
            String ping = "-";
            if (mc.getNetworkHandler() != null) {
                PlayerListEntry e = mc.getNetworkHandler().getPlayerListEntry(p.getUuid());
                if (e != null && e.getLatency() > 0) ping = e.getLatency() + " ms";
            }
            y = pill(ctx, tr, x, y, "Ping: " + ping, accent, 0xFFFFFFFF);
        }
        if (Modules.CPS.isEnabled()) y = pill(ctx, tr, x, y, "CPS: " + Logic.cpsLeft() + " | " + Logic.cpsRight(), accent, 0xFFFFFFFF);
        if (Modules.COORDS.isEnabled() && !Modules.STREAMER.isEnabled()) {
            y = pill(ctx, tr, x, y, "XYZ: " + (int) Math.floor(p.getX()) + " " + (int) Math.floor(p.getY()) + " " + (int) Math.floor(p.getZ()), accent, 0xFFFFFFFF);
        }
        if (Modules.DIRECTION.isEnabled()) {
            float yaw = ((p.getYaw() % 360f) + 360f) % 360f;
            y = pill(ctx, tr, x, y, "Richtung: " + DIRS[Math.round(yaw / 45f) % 8], accent, 0xFFFFFFFF);
        }
        if (Modules.SPEED.isEnabled()) y = pill(ctx, tr, x, y, String.format(Locale.ROOT, "Speed: %.1f b/s", Logic.speed), accent, 0xFFFFFFFF);
        if (Modules.MEMORY.isEnabled()) {
            Runtime rt = Runtime.getRuntime();
            long used = (rt.totalMemory() - rt.freeMemory()) / 1048576L;
            long max = rt.maxMemory() / 1048576L;
            y = pill(ctx, tr, x, y, "RAM: " + used + "/" + max + " MB", accent, 0xFFFFFFFF);
        }
        if (Modules.CLOCK.isEnabled()) y = pill(ctx, tr, x, y, "Zeit: " + LocalTime.now().format(TIME), accent, 0xFFFFFFFF);

        // ---------- Clientseitige Cosmetics / Haustier ----------
        if (Modules.PET.isEnabled()) {
            String pet = Settings.petName() + "  •  Alter " + Settings.petAge() + "  •  Bindung " + Settings.petBond() + "%";
            y = pill(ctx, tr, x, y, pet, accent, 0xFFFFFFFF);
        }
        if (Modules.WINGS.isEnabled()) {
            int wx = w / 2 - 20, wy = h / 2 + 42;
            int wing = Settings.withAlpha(accent, 210);
            // Kleine stilisierte Flügel-Silhouette als rein clientseitiges HUD-Cosmetic.
            ctx.fill(wx - 15, wy, wx - 3, wy + 3, wing);
            ctx.fill(wx - 12, wy + 4, wx - 2, wy + 7, wing);
            ctx.fill(wx - 9, wy + 8, wx - 1, wy + 11, wing);
            ctx.fill(wx + 3, wy, wx + 15, wy + 3, wing);
            ctx.fill(wx + 2, wy + 4, wx + 12, wy + 7, wing);
            ctx.fill(wx + 1, wy + 8, wx + 9, wy + 11, wing);
            ctx.drawCenteredTextWithShadow(tr, Settings.wingName(), w / 2, wy + 14, accent);
        }
        if (Modules.STREAMER.isEnabled()) y = pill(ctx, tr, x, y, "STREAMER MODUS", accent, 0xFFFFFFFF);
        if (Modules.AUCTION.isEnabled()) y = pill(ctx, tr, x, y, "Auction House: /ah", 0xFF35D07F, 0xFFFFFFFF);
        if (Modules.RANK.isEnabled()) y = pill(ctx, tr, x, y, "Rangliste: Serverdaten erforderlich", accent, 0xFFFFFFFF);

        // ---------- Trank-HUD ----------
        if (Modules.POTIONS.isEnabled()) {
            y += 4;
            for (StatusEffectInstance effect : p.getStatusEffects()) {
                String name = effect.getEffectType().value().getName().getString();
                int amp = effect.getAmplifier() + 1;
                String time = effect.getDuration() < 0 ? "--" : (effect.getDuration() / 20 / 60) + ":" + String.format(Locale.ROOT, "%02d", (effect.getDuration() / 20) % 60);
                y = pill(ctx, tr, x, y, name + (amp > 1 ? " " + amp : "") + "  " + time, accent, 0xFFFFFFFF);
            }
        }

        // ---------- Keystrokes unten links ----------
        if (Modules.KEYSTROKES.isEnabled()) {
            int kx = 6;
            int ky = h - 78;
            key(ctx, tr, kx + 20, ky, 18, "W", mc.options.forwardKey.isPressed(), accent);
            key(ctx, tr, kx, ky + 20, 18, "A", mc.options.leftKey.isPressed(), accent);
            key(ctx, tr, kx + 20, ky + 20, 18, "S", mc.options.backKey.isPressed(), accent);
            key(ctx, tr, kx + 40, ky + 20, 18, "D", mc.options.rightKey.isPressed(), accent);
            wideKey(ctx, tr, kx, ky + 40, 29, 18, Logic.cpsLeft() + " L", mc.options.attackKey.isPressed(), accent);
            wideKey(ctx, tr, kx + 31, ky + 40, 27, 18, Logic.cpsRight() + " R", mc.options.useKey.isPressed(), accent);
            ctx.fill(kx, ky + 60, kx + 58, ky + 68, mc.options.jumpKey.isPressed() ? Settings.withAlpha(accent, 0xB0) : 0x80000000);
        }

        // ---------- Rüstung + Item-Zähler rechts ----------
        int ax = w - 24;
        int ay = h / 2 - 44;
        boolean armorWarn = false;
        for (int i = 0; i < ARMOR_SLOTS.length; i++) {
            ItemStack s = p.getEquippedStack(ARMOR_SLOTS[i]);
            if (s.isEmpty() || !s.isDamageable()) continue;
            int pct = (s.getMaxDamage() - s.getDamage()) * 100 / s.getMaxDamage();
            if (pct < 10) armorWarn = true;
            if (Modules.ARMOR.isEnabled()) {
                ctx.drawItem(s, ax, ay + i * 20);
                String t = pct + "%";
                int color = pct > 60 ? 0xFF4ADE80 : pct > 25 ? 0xFFFBBF24 : 0xFFF87171;
                ctx.drawTextWithShadow(tr, t, ax - tr.getWidth(t) - 3, ay + i * 20 + 4, color);
            }
        }
        if (Modules.ITEMS.isEnabled()) {
            if (countItems == null) {
                countItems = new Item[]{Items.TOTEM_OF_UNDYING, Items.ENDER_PEARL, Items.END_CRYSTAL, Items.GOLDEN_APPLE, Items.EXPERIENCE_BOTTLE};
                countStacks = new ItemStack[countItems.length];
                for (int i = 0; i < countItems.length; i++) countStacks[i] = new ItemStack(countItems[i]);
            }
            PlayerInventory inv = p.getInventory();
            int iy = ay + 4 * 20 + 8;
            for (int i = 0; i < countItems.length; i++) {
                int count = 0;
                for (int slot = 0; slot < inv.size(); slot++) {
                    ItemStack st = inv.getStack(slot);
                    if (st.isOf(countItems[i])) count += st.getCount();
                }
                if (count <= 0) continue;
                ctx.drawItem(countStacks[i], ax, iy);
                String t = String.valueOf(count);
                ctx.drawTextWithShadow(tr, t, ax - tr.getWidth(t) - 3, iy + 4, 0xFFFFFFFF);
                iy += 20;
            }
        }

        // ---------- Target-HUD ----------
        if (Modules.TARGET.isEnabled()) {
            if (mc.targetedEntity instanceof LivingEntity le) {
                Logic.lastTarget = le;
                Logic.lastTargetTime = now;
            }
            LivingEntity t = Logic.lastTarget;
            if (t != null && t.isAlive() && now - Logic.lastTargetTime < 2000L) {
                int bw = 130;
                int bx = w / 2 - bw / 2;
                int by = h / 2 + 24;
                ctx.fill(bx, by, bx + bw, by + 30, 0xA0000000);
                ctx.fill(bx, by, bx + 2, by + 30, accent);
                String nm = tr.trimToWidth(t.getName().getString(), bw - 12);
                ctx.drawTextWithShadow(tr, nm, bx + 7, by + 4, 0xFFFFFFFF);
                float max = Math.max(1f, t.getMaxHealth());
                float frac = Math.max(0f, Math.min(1f, t.getHealth() / max));
                int barW = bw - 14;
                ctx.fill(bx + 7, by + 17, bx + 7 + barW, by + 24, 0xFF2A1515);
                int hc = frac > 0.6f ? 0xFF4ADE80 : frac > 0.3f ? 0xFFFBBF24 : 0xFFF87171;
                ctx.fill(bx + 7, by + 17, bx + 7 + (int) (barW * frac), by + 24, hc);
                String hp = String.format(Locale.ROOT, "%.1f", t.getHealth());
                ctx.drawTextWithShadow(tr, hp, bx + bw - 7 - tr.getWidth(hp), by + 4, hc);
            }
        }

        // ---------- Combo ----------
        if (Modules.COMBO.isEnabled() && Logic.combo > 1 && now - Logic.lastHit < 3000L) {
            ctx.drawTextWithShadow(tr, "x" + Logic.combo + " Combo", w / 2 + 16, h / 2 - 4, accent);
        }

        // ---------- Rüstungs-Warnung ----------
        if (Modules.ARMORWARN.isEnabled() && armorWarn && (now / 400L) % 2L == 0L) {
            ctx.drawCenteredTextWithShadow(tr, "! Rüstung fast kaputt !", w / 2, 26, 0xFFF87171);
        }

        // ---------- FPS-Test ----------
        if (Logic.testRunning) {
            panel(ctx, tr, w / 2, 40, accent, "FPS-Test läuft ... " + Logic.testSecondsLeft() + "s", "Bitte nicht das Fenster wechseln");
        } else if (!Logic.testResult.isEmpty() && now < Logic.testResultUntil) {
            String[] r = Logic.testResult.toArray(new String[0]);
            panel(ctx, tr, w / 2, 40, accent, "FPS-Test Ergebnis", r);
        }
    }

    private static int pill(DrawContext ctx, TextRenderer tr, int x, int y, String text, int accent, int textColor) {
        int tw = tr.getWidth(text);
        ctx.fill(x, y - 2, x + tw + 9, y + 10, 0x99000000);
        ctx.fill(x, y - 2, x + 2, y + 10, accent);
        ctx.drawTextWithShadow(tr, text, x + 5, y, textColor);
        return y + 14;
    }

    private static void key(DrawContext ctx, TextRenderer tr, int x, int y, int s, String label, boolean on, int accent) {
        ctx.fill(x, y, x + s, y + s, on ? Settings.withAlpha(accent, 0xB0) : 0x80000000);
        ctx.drawCenteredTextWithShadow(tr, label, x + s / 2, y + 5, 0xFFFFFFFF);
    }

    private static void wideKey(DrawContext ctx, TextRenderer tr, int x, int y, int bw, int bh, String label, boolean on, int accent) {
        ctx.fill(x, y, x + bw, y + bh, on ? Settings.withAlpha(accent, 0xB0) : 0x80000000);
        ctx.drawCenteredTextWithShadow(tr, label, x + bw / 2, y + 5, 0xFFFFFFFF);
    }

    private static void panel(DrawContext ctx, TextRenderer tr, int cx, int y, int accent, String title, String... lines) {
        int width = tr.getWidth(title);
        for (String l : lines) width = Math.max(width, tr.getWidth(l));
        width += 20;
        int height = 20 + lines.length * 12;
        int x = cx - width / 2;
        ctx.fill(x, y, x + width, y + height, 0xB0000000);
        ctx.fill(x, y, x + width, y + 2, accent);
        ctx.drawCenteredTextWithShadow(tr, title, cx, y + 6, accent);
        for (int i = 0; i < lines.length; i++) {
            ctx.drawCenteredTextWithShadow(tr, lines[i], cx, y + 20 + i * 12 - 2, 0xFFFFFFFF);
        }
    }
}
