package dev.hittype;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.effect.MobEffects;

public class HitTypeClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        HudElementRegistry.addLast(Identifier.fromNamespaceAndPath("hittype", "label"),
                (graphics, delta) -> render(graphics));
    }

    private static void render(GuiGraphics graphics) {
        Minecraft client = Minecraft.getInstance();
        LocalPlayer player = client.player;
        if (player == null || client.options.hideGui || player.isSpectator()
                || !client.options.getCameraType().isFirstPerson()) {
            return;
        }

        String label;
        int color; // ARGB, alpha must be FF or the text is invisible

        boolean charged = player.getAttackStrengthScale(0.5F) > 0.9F;
        boolean canCrit = player.fallDistance > 0
                && !player.onGround()
                && !player.onClimbable()
                && !player.isInWater()
                && !player.hasEffect(MobEffects.BLINDNESS)
                && !player.isPassenger()
                && !player.isSprinting();
        double maxSweepSpeed = player.getSpeed() * 2.5;
        boolean canSweep = player.onGround()
                && player.getKnownMovement().horizontalDistanceSqr() < maxSweepSpeed * maxSweepSpeed
                && player.getMainHandItem().is(ItemTags.SWORDS);

        if (!charged) {
            label = "PICK";
            color = 0xFFAAAAAA;
        } else if (player.isSprinting()) {
            label = "KB";
            color = 0xFFFF5555;
        } else if (canCrit) {
            label = "CRIT";
            color = 0xFFFFFF55;
        } else if (canSweep) {
            label = "SWEEP";
            color = 0xFF55FFFF;
        } else {
            label = "NORMAL";
            color = 0xFFFFFFFF;
        }

        int x = (graphics.guiWidth() - client.font.width(label)) / 2;
        int y = graphics.guiHeight() / 2 + 18; // below the vanilla attack indicator
        graphics.drawString(client.font, label, x, y, color, true);
    }
}
