
package com.knightgost.sdh.compat;

import com.knightgost.sdh.SDHMenu;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import com.knightgost.sdh.mixin.client.HandledScreenAccessor26;
import net.minecraft.sounds.SoundEvent;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.Minecraft;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.inventory.Slot;
import net.minecraft.core.registries.BuiltInRegistries;
import org.lwjgl.glfw.GLFW;

public class SDHClientCompat26 implements SDHClientCompat {

    private KeyMapping toggleKey;
    private KeyMapping menuKey;
    private boolean wasHeld = false;

    private static final KeyMapping.Category CATEGORY =
            KeyMapping.Category.register(
                    Identifier.fromNamespaceAndPath(
                            "selective-drop-highlighter",
                            "general"
                    )
            );

    @Override
    public void initialize(Events events) {

        toggleKey = KeyMappingHelper.registerKeyMapping(
                new KeyMapping(
                        "key.sdh.toggle",
                        InputConstants.Type.KEYSYM,
                        GLFW.GLFW_KEY_H,
                        CATEGORY
                )
        );

        menuKey = KeyMappingHelper.registerKeyMapping(
                new KeyMapping(
                        "key.sdh.menu",
                        InputConstants.Type.KEYSYM,
                        GLFW.GLFW_KEY_O,
                        CATEGORY
                )
        );

        ClientTickEvents.END_CLIENT_TICK.register(client -> {

            if (client.player == null) return;

            InputConstants.Key boundKey =
                    KeyMappingHelper.getBoundKeyOf(toggleKey);

            boolean isHeld = InputConstants.isKeyDown(
                    client.getWindow(),
                    boundKey.getValue()
            );

            if (isHeld && !wasHeld) {

                if (client.screen instanceof AbstractContainerScreen<?> screen) {

                    sendMessage("§e[DEBUG] Inventory detected");

                    Slot slot = ((HandledScreenAccessor26) screen).sdh$getHoveredSlot();

                    if (slot != null && !slot.getItem().isEmpty()) {

                        Item item = slot.getItem().getItem();

                        String itemId = BuiltInRegistries.ITEM.getKey(item).toString();
                        String itemName = new ItemStack(item).getHoverName().getString();

                        events.onToggleItem(itemId, itemName);

                    } else {
                        sendMessage("§c[DEBUG] No item under cursor");
                    }

                } else if (client.screen == null) {

                    events.onToggleHighlighter();
                }
            }

            wasHeld = isHeld;

            // Detects O key
            while (menuKey.consumeClick()) {
                events.onOpenMenu();
            }
        });
    }

    @Override
    public void playPling(float pitch) {
        Minecraft client = Minecraft.getInstance();

        SoundEvent pling = SoundEvent.createVariableRangeEvent(
                Identifier.fromNamespaceAndPath(
                        "minecraft",
                        "block.note_block.pling"
                )
        );

        client.getSoundManager().play(
                SimpleSoundInstance.forUI(pling, pitch)
        );
    }

    @Override
    public void sendMessage(String message) {
        Minecraft client = Minecraft.getInstance();

        if (client.player != null) {
            client.gui.setOverlayMessage(Component.literal(message), false);
        }
    }

    @Override
    public void openMenu() {
        Minecraft client = Minecraft.getInstance();

        client.setScreen(
                SDHMenu.createScreen(client.screen)
        );
    }
}
