
package com.knightgost.sdh.compat;

import com.knightgost.sdh.SDHMenu;
import com.knightgost.sdh.mixin.client.HandledScreenAccessor;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.client.sound.PositionedSoundInstance;
import net.minecraft.item.Item;
import net.minecraft.registry.Registries;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;

//? if >=1.21.9 {
import net.minecraft.util.Identifier;
//?}

import org.lwjgl.glfw.GLFW;

public class SDHClientCompatLegacy implements SDHClientCompat {

    private KeyBinding toggleKey;
    private KeyBinding menuKey;

    private boolean wasHeld = false;

    //? if >=1.21.9 {
    private static final KeyBinding.Category CATEGORY =
            KeyBinding.Category.create(
                    Identifier.of("selective-drop-highlighter", "general")
            );
    //?} else {
    /*private static final String CATEGORY =
            "category.selective-drop-highlighter.general";
    *///?}

    @Override
    public void initialize(Events events) {

        toggleKey = KeyBindingHelper.registerKeyBinding(
                new KeyBinding(
                        "key.sdh.toggle",
                        GLFW.GLFW_KEY_H,
                        CATEGORY
                )
        );

        menuKey = KeyBindingHelper.registerKeyBinding(
                new KeyBinding(
                        "key.sdh.menu",
                        GLFW.GLFW_KEY_O,
                        CATEGORY
                )
        );

        ClientTickEvents.END_CLIENT_TICK.register(client -> {

            if (client.player == null) return;

            InputUtil.Key boundKey =
                    KeyBindingHelper.getBoundKeyOf(toggleKey);

            //? if >=1.21.9 {
            boolean isHeld = InputUtil.isKeyPressed(
                    client.getWindow(),
                    boundKey.getCode()
            );
            //?} else {
            /*boolean isHeld = InputUtil.isKeyPressed(
                    client.getWindow().getHandle(),
                    boundKey.getCode()
            );
            *///?}

            if (isHeld && !wasHeld) {

                if (client.currentScreen instanceof HandledScreen<?> screen) {

                    var slot = ((HandledScreenAccessor) screen)
                            .getFocusedSlot();

                    if (slot != null && slot.hasStack()) {

                        Item item = slot.getStack().getItem();

                        String itemId =
                                Registries.ITEM.getId(item).toString();

                        String itemName =
                                item.getName().getString();

                        events.onToggleItem(itemId, itemName);
                    }

                } else if (client.currentScreen == null) {

                    events.onToggleHighlighter();
                }
            }

            while (menuKey.wasPressed()) {
                events.onOpenMenu();
            }

            wasHeld = isHeld;
        });
    }

    @Override
    public void playPling(float pitch) {
        MinecraftClient client = MinecraftClient.getInstance();

        //? if >=1.21.11 {
        client.getSoundManager().play(
                PositionedSoundInstance.ui(
                        SoundEvents.BLOCK_NOTE_BLOCK_PLING,
                        pitch
                )
        );
        //?} else {
        /*client.getSoundManager().play(
                PositionedSoundInstance.master(
                        SoundEvents.BLOCK_NOTE_BLOCK_PLING,
                        pitch
                )
        );
        *///?}
    }

    @Override
    public void sendMessage(String message) {
        MinecraftClient client = MinecraftClient.getInstance();

        if (client.player != null) {
            client.player.sendMessage(Text.literal(message), true);
        }
    }

    @Override
    public void openMenu() {
        MinecraftClient client = MinecraftClient.getInstance();

        client.setScreen(
                SDHMenu.createScreen(client.currentScreen)
        );
    }
}
