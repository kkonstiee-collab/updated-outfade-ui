package dev.autohidehud;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.network.ClientPlayerEntity;

public final class HudFade {
    // ---- Einstellungen ----
    /** Zeit ohne Aktion, bis das HUD ausgeblendet wird (in Millisekunden). */
    public static final long HIDE_DELAY_MS = 6000;
    /** Dauer des Ausblendens in Sekunden. */
    public static final float FADE_OUT_SECONDS = 0.8f;
    /** Dauer des Einblendens in Sekunden. */
    public static final float FADE_IN_SECONDS = 0.15f;
    /** Wie weit das HUD beim Ausblenden nach unten rutscht (in GUI-Pixeln). */
    public static final float SLIDE_PIXELS = 14f;

    // ---- Zustand ----
    /** true, solange InGameHud gerade mit Fade gezeichnet wird. */
    public static boolean rendering = false;

    private static float alpha = 1f;
    private static long lastActivityNs = System.nanoTime();
    private static long lastFrameNs = System.nanoTime();

    private static ClientPlayerEntity lastPlayer = null;
    private static int lastSlot = -1;
    private static float lastHealth = -1f;

    private HudFade() {}

    public static void wake() {
        lastActivityNs = System.nanoTime();
    }

    /** Linearer Wert 0..1 */
    public static float rawAlpha() {
        return alpha;
    }

    /** Weich gemachter Wert 0..1 */
    public static float eased() {
        float a = alpha;
        return a * a * (3f - 2f * a);
    }

    /** Wird einmal pro Frame aufgerufen (aus InGameHud.render). */
    public static void updateAnimation() {
        long now = System.nanoTime();
        float dt = Math.min((now - lastFrameNs) / 1_000_000_000f, 0.1f);
        lastFrameNs = now;

        boolean visible = (now - lastActivityNs) / 1_000_000L < HIDE_DELAY_MS;
        if (visible) {
            alpha = Math.min(1f, alpha + dt / FADE_IN_SECONDS);
        } else {
            alpha = Math.max(0f, alpha - dt / FADE_OUT_SECONDS);
        }
    }

    /** Wird jeden Client-Tick aufgerufen und erkennt Aktionen. */
    public static void tick(MinecraftClient mc) {
        ClientPlayerEntity player = mc.player;
        if (player == null) {
            lastPlayer = null;
            return;
        }

        // Neu beigetreten / Respawn -> HUD zeigen
        if (player != lastPlayer) {
            lastPlayer = player;
            lastSlot = player.getInventory().selectedSlot;
            lastHealth = player.getHealth();
            wake();
            return;
        }

        boolean active = false;

        // Inventar, Chat, Pausenmenü, jedes andere Menü
        if (mc.currentScreen != null) active = true;

        // F3 Debug-Overlay
        if (mc.options.debugEnabled) active = true;

        // Hotbar-Slot gewechselt (Scrollen oder Zahlentasten)
        int slot = player.getInventory().selectedSlot;
        if (slot != lastSlot) {
            lastSlot = slot;
            active = true;
        }

        // Schaden genommen (oder geheilt)
        float health = player.getHealth();
        if (health < lastHealth || player.hurtTime > 0) active = true;
        lastHealth = health;

        // Angreifen / Abbauen, Benutzen (Essen, Platzieren), Item nehmen, Hände tauschen, Droppen, Spielerliste
        if (mc.options.attackKey.isPressed()
                || mc.options.useKey.isPressed()
                || mc.options.pickItemKey.isPressed()
                || mc.options.swapHandsKey.isPressed()
                || mc.options.dropKey.isPressed()
                || mc.options.playerListKey.isPressed()
                || player.isUsingItem()) {
            active = true;
        }

        // Zahlentasten 1-9
        for (KeyBinding key : mc.options.hotbarKeys) {
            if (key.isPressed()) {
                active = true;
                break;
            }
        }

        if (active) wake();
    }
}
