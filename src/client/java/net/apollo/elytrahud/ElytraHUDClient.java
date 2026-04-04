package net.apollo.elytrahud;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.fabricmc.loader.api.FabricLoader;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.TextColor;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.text.DecimalFormat;

import static net.apollo.elytrahud.config.load_save.load;

public class ElytraHUDClient implements ClientModInitializer {
    //#################  CONFIG  #########################

    // HUD
    public static boolean showDurability = true;
    public static int position = 6;
    public static boolean HUD_show_percent = true;

    // message
    public static boolean showWarning = true;
    public static String messageText = "Elytra is about to break!";
    public static int message_color = 12451840;

    //####################################################
    private static final DecimalFormat df = new DecimalFormat("###.#");
    private static final float minPerc = 0.046f;
    public static final String config_file_path = FabricLoader.getInstance().getConfigDir().toAbsolutePath() + "\\ElytraHUD_config.toml";

    @Override
    public void onInitializeClient() {
        load();

        HudElementRegistry.attachElementBefore(
                VanillaHudElements.CHAT,
                Identifier.fromNamespaceAndPath("elytra-hud", "before_chat"),
                ElytraHUDClient::showDurability
        );
    }

    private static void showDurability(GuiGraphicsExtractor gui, DeltaTracker deltaTracker) {
        Minecraft minecraft = Minecraft.getInstance();
        LocalPlayer player = minecraft.player;

        if (player == null || !showDurability || player.isCreative() || minecraft.options.hideGui) {
            return;
        }

        ItemStack chestStack = player.getItemBySlot(EquipmentSlot.CHEST);
        if (!chestStack.is(Items.ELYTRA)) {
            return;
        }

        int itemMaxDamage = chestStack.getMaxDamage();
        int dmg = itemMaxDamage - chestStack.getDamageValue();
        float durabilityFloat = (dmg == 1) ? 0.0f : (float) dmg / itemMaxDamage;

        String durabilityText;
        if (HUD_show_percent) {
            durabilityText = df.format(durabilityFloat * 100) + " %";
        } else {
            durabilityText = dmg + " / " + itemMaxDamage;
        }

        if (player.isFallFlying() && durabilityFloat < minPerc && showWarning) {
            player.sendOverlayMessage(
                    Component.literal(messageText)
                            .setStyle(Style.EMPTY.withColor(TextColor.fromRgb(message_color)).withBold(true))
            );
        }

        int width = minecraft.getWindow().getGuiScaledWidth();
        int height = minecraft.getWindow().getGuiScaledHeight();

        int renderX;
        int renderY;

        final int upperY = 22;
        final int centerY = height / 2;
        final int lowerY = height - 3;

        final int leftX = 5;
        final int rightX = width - 78;

        // X position
        switch (position) {
            case 0, 2, 4 -> renderX = leftX;
            case 1, 3, 7 -> renderX = rightX;
            case 5 -> renderX = -172 + (width / 2);
            default -> renderX = 92 + (width / 2);
        }
        // Y position
        switch (position) {
            case 0, 1 -> renderY = upperY;
            case 2, 3 -> renderY = centerY;
            default -> renderY = lowerY;
        }

        Identifier elytraTexture = Identifier.fromNamespaceAndPath("minecraft", "textures/item/elytra.png");
        gui.blit(RenderPipelines.GUI_TEXTURED, elytraTexture, renderX + 5, renderY - 16, 0, 0, 16, 16, 16, 16);
        gui.text(minecraft.font, durabilityText, renderX + 23, renderY - 12, 0xFFFFFFFF, true);
    }
}
