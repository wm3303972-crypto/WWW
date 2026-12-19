package de.nxy.nixie;

import net.minecraft.block.BlockState;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.particle.ParticleEffect;
import net.minecraft.text.Text;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.Vec3d;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ThreadLocalRandom;

/** Gesamte Modul-Logik (Tick, Klicks, Tests). */
public final class Logic {
    private static final ArrayDeque<Long> LEFT = new ArrayDeque<>();
    private static final ArrayDeque<Long> RIGHT = new ArrayDeque<>();
    private static boolean prevL, prevR;

    public static int combo;
    public static long lastHit;
    public static LivingEntity lastTarget;
    public static long lastTargetTime;
    public static double speed;

    private static double lastX, lastZ;
    private static boolean hasLast;
    private static boolean sprintForced, zooming, fbActive;
    private static int savedFov = 70;
    private static double savedGamma = 1.0;
    private static int previousSlot = -1;
    private static boolean wasAlive = true;
    private static double aliveX, aliveY, aliveZ;
    private static String aliveDim = "overworld";
    private static int tickCount;

    // FPS-Test
    public static boolean testRunning;
    private static long testStart, lastFrame;
    private static final List<Double> FRAMES = new ArrayList<>();
    public static List<String> testResult = new ArrayList<>();
    public static long testResultUntil;

    private Logic() {}

    // ---------------- Klicks ----------------

    public static void pollClicks(MinecraftClient mc) {
        boolean l = mc.options.attackKey.isPressed();
        boolean r = mc.options.useKey.isPressed();
        long now = System.currentTimeMillis();
        if (l && !prevL) LEFT.addLast(now);
        if (r && !prevR) RIGHT.addLast(now);
        prevL = l;
        prevR = r;
        trim(LEFT, now);
        trim(RIGHT, now);
    }

    private static void trim(ArrayDeque<Long> q, long now) {
        while (!q.isEmpty() && now - q.peekFirst() > 1000L) q.pollFirst();
    }

    public static int cpsLeft() { return LEFT.size(); }
    public static int cpsRight() { return RIGHT.size(); }

    // ---------------- Tick ----------------

    public static void tick(MinecraftClient mc) {
        tickCount++;
        // Haustier wächst rein lokal: pro Spielminute ein Alters-/Bindungspunkt.
        if (Modules.PET.isEnabled() && tickCount % 1200 == 0) Settings.growPet();

        // Fullbright
        if (Modules.FULLBRIGHT.isEnabled()) {
            if (!fbActive) {
                savedGamma = mc.options.getGamma().getValue();
                fbActive = true;
            }
            mc.options.getGamma().setValue(15.0);
        } else if (fbActive) {
            mc.options.getGamma().setValue(savedGamma);
            fbActive = false;
        }

        // Zoom
        boolean wantZoom = Modules.ZOOM.isEnabled() && KeyBinds.isHeld(mc, Modules.ZOOM.getKey()) && mc.currentScreen == null;
        if (wantZoom) {
            if (!zooming) {
                savedFov = mc.options.getFov().getValue();
                zooming = true;
            }
            mc.options.getFov().setValue(30);
        } else if (zooming) {
            mc.options.getFov().setValue(savedFov);
            zooming = false;
        }

        ClientPlayerEntity p = mc.player;
        if (p == null || mc.world == null) {
            hasLast = false;
            previousSlot = -1;
            wasAlive = true;
            return;
        }

        // Geschwindigkeit
        if (hasLast) {
            double dx = p.getX() - lastX;
            double dz = p.getZ() - lastZ;
            speed = speed * 0.7 + Math.sqrt(dx * dx + dz * dz) * 20.0 * 0.3;
        }
        hasLast = true;
        lastX = p.getX();
        lastZ = p.getZ();

        // Auto-Sprint
        if (Modules.SPRINT.isEnabled() && mc.currentScreen == null) {
            mc.options.sprintKey.setPressed(true);
            sprintForced = true;
        } else if (sprintForced) {
            mc.options.sprintKey.setPressed(false);
            sprintForced = false;
        }

        // AutoTool
        boolean mining = mc.options.attackKey.isPressed() && mc.currentScreen == null;
        PlayerInventory inv = p.getInventory();
        if (Modules.AUTOTOOL.isEnabled() && mining
                && mc.crosshairTarget instanceof BlockHitResult hit
                && hit.getType() == HitResult.Type.BLOCK) {
            BlockState state = mc.world.getBlockState(hit.getBlockPos());
            int current = inv.getSelectedSlot();
            int best = current;
            float bestSpeed = inv.getStack(current).getMiningSpeedMultiplier(state);
            for (int i = 0; i < 9; i++) {
                float s = inv.getStack(i).getMiningSpeedMultiplier(state);
                if (s > bestSpeed + 0.01f) {
                    best = i;
                    bestSpeed = s;
                }
            }
            if (best != current) {
                if (previousSlot < 0) previousSlot = current;
                inv.setSelectedSlot(best);
            }
        } else if (previousSlot >= 0 && !mining) {
            inv.setSelectedSlot(previousSlot);
            previousSlot = -1;
        }

        // Todes-Koordinaten
        if (p.isAlive()) {
            wasAlive = true;
            aliveX = p.getX();
            aliveY = p.getY();
            aliveZ = p.getZ();
            aliveDim = mc.world.getRegistryKey().getValue().getPath();
        } else if (wasAlive) {
            wasAlive = false;
            if (Modules.DEATHCOORDS.isEnabled()) {
                p.sendMessage(Text.literal(String.format(Locale.ROOT,
                        "[Nixie] Du bist gestorben bei X %d  Y %d  Z %d (%s)",
                        (int) Math.floor(aliveX), (int) Math.floor(aliveY), (int) Math.floor(aliveZ), aliveDim)), false);
            }
        }

        // Partikel-Trail
        if (Modules.TRAIL.isEnabled() && tickCount % 2 == 0) {
            Vec3d vel = p.getVelocity();
            if (vel.lengthSquared() > 0.004) {
                ParticleEffect effect = Settings.trailParticle();
                ThreadLocalRandom rnd = ThreadLocalRandom.current();
                for (int i = 0; i < 2; i++) {
                    mc.particleManager.addParticle(effect,
                            p.getX() - vel.x * 3.0 + (rnd.nextDouble() - 0.5) * 0.5,
                            p.getY() + 0.1 + rnd.nextDouble() * 0.4,
                            p.getZ() - vel.z * 3.0 + (rnd.nextDouble() - 0.5) * 0.5,
                            0.0, 0.01, 0.0);
                }
            }
        }

        // Combo zurücksetzen
        if (p.hurtTime > 0 || System.currentTimeMillis() - lastHit > 3000L) combo = 0;
    }

    public static void restore(MinecraftClient mc) {
        if (fbActive) {
            mc.options.getGamma().setValue(savedGamma);
            fbActive = false;
        }
        if (zooming) {
            mc.options.getFov().setValue(savedFov);
            zooming = false;
        }
    }

    // ---------------- Kampf ----------------

    public static void onAttack(LivingEntity target) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (Modules.COMBO.isEnabled()) {
            combo++;
            lastHit = System.currentTimeMillis();
        }
        if (Modules.HITFX.isEnabled()) {
            ThreadLocalRandom rnd = ThreadLocalRandom.current();
            ParticleEffect effect = Settings.hitParticle();
            for (int i = 0; i < 8; i++) {
                mc.particleManager.addParticle(effect,
                        target.getX() + (rnd.nextDouble() - 0.5) * target.getWidth(),
                        target.getY() + target.getHeight() * (0.3 + 0.6 * rnd.nextDouble()),
                        target.getZ() + (rnd.nextDouble() - 0.5) * target.getWidth(),
                        (rnd.nextDouble() - 0.5) * 0.3, rnd.nextDouble() * 0.3, (rnd.nextDouble() - 0.5) * 0.3);
            }
        }
    }

    // ---------------- AutoText ----------------

    public static void sendAutoText(MinecraftClient mc) {
        if (!Modules.AUTOTEXT.isEnabled() || mc.player == null || mc.getNetworkHandler() == null) return;
        String text = Settings.autoText();
        if (text.startsWith("/")) mc.getNetworkHandler().sendChatCommand(text.substring(1));
        else mc.getNetworkHandler().sendChatMessage(text);
    }

    // ---------------- Tools ----------------

    public static void copyCoords() {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null) return;
        String s = String.format(Locale.ROOT, "%d %d %d",
                (int) Math.floor(mc.player.getX()), (int) Math.floor(mc.player.getY()), (int) Math.floor(mc.player.getZ()));
        mc.keyboard.setClipboard(s);
        mc.player.sendMessage(Text.literal("[Nixie] Koordinaten kopiert: " + s), false);
    }

    public static void startFpsTest() {
        if (testRunning) return;
        testRunning = true;
        testStart = System.nanoTime();
        lastFrame = 0L;
        FRAMES.clear();
        testResult = new ArrayList<>();
        testResultUntil = 0L;
    }

    public static int testSecondsLeft() {
        long left = 10_000_000_000L - (System.nanoTime() - testStart);
        return (int) Math.max(0, Math.ceil(left / 1_000_000_000.0));
    }

    /** Wird jedes Bild aufgerufen. */
    public static void frame(MinecraftClient mc) {
        if (!testRunning) return;
        long now = System.nanoTime();
        if (lastFrame != 0L) FRAMES.add((now - lastFrame) / 1_000_000.0);
        lastFrame = now;
        if (now - testStart >= 10_000_000_000L) finishTest(mc);
    }

    private static void finishTest(MinecraftClient mc) {
        testRunning = false;
        List<String> lines = new ArrayList<>();
        if (FRAMES.size() < 10) {
            lines.add("FPS-Test: zu wenige Bilder gemessen");
        } else {
            double total = 0, min = Double.MAX_VALUE, max = 0;
            for (double f : FRAMES) {
                total += f;
                min = Math.min(min, f);
                max = Math.max(max, f);
            }
            double avg = 1000.0 * FRAMES.size() / total;
            List<Double> sorted = new ArrayList<>(FRAMES);
            Collections.sort(sorted);
            int n = Math.max(1, sorted.size() / 100);
            double worst = 0;
            for (int i = 0; i < n; i++) worst += sorted.get(sorted.size() - 1 - i);
            worst /= n;
            String rating = avg >= 144 ? "Hervorragend" : avg >= 60 ? "Gut" : avg >= 30 ? "Spielbar" : "Schwach";
            lines.add(String.format(Locale.ROOT, "Durchschnitt: %.0f FPS (%s)", avg, rating));
            lines.add(String.format(Locale.ROOT, "Min: %.0f  |  Max: %.0f", 1000.0 / max, 1000.0 / min));
            lines.add(String.format(Locale.ROOT, "1%% Low: %.0f FPS", 1000.0 / worst));
        }
        testResult = lines;
        testResultUntil = System.currentTimeMillis() + 20_000L;
        if (mc.player != null) {
            mc.player.sendMessage(Text.literal("[Nixie] FPS-Test fertig:"), false);
            for (String l : lines) mc.player.sendMessage(Text.literal("[Nixie] " + l), false);
        }
    }
}
