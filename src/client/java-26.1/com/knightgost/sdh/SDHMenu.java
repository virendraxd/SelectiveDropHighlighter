
package com.knightgost.sdh;

import dev.isxander.yacl3.api.*;
import dev.isxander.yacl3.api.controller.TickBoxControllerBuilder;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ItemStack;
import java.util.Comparator;

public class SDHMenu {

    public static Screen createScreen(Screen parent) {

        YetAnotherConfigLib.Builder builder =
                YetAnotherConfigLib.createBuilder()
                        .title(Component.literal("SDH Settings"));

        // CATEGORY 1: Settings
        ConfigCategory settingsCategory =
                ConfigCategory.createBuilder()
                        .name(Component.literal("Settings"))
                        .option(Option.<Boolean>createBuilder()
                                .name(Component.literal("Enable Highlighter"))
                                .binding(
                                        true,
                                        () -> SelectiveDropHighlighterClient.isEnabled,
                                        val -> SelectiveDropHighlighterClient.isEnabled = val
                                )
                                .controller(TickBoxControllerBuilder::create)
                                .build())
                        .build();

        // CATEGORY 2: Highlighted Items
        ConfigCategory.Builder listCategoryBuilder =
                ConfigCategory.createBuilder()
                        .name(Component.literal("Highlighted Items"));

        SDHConfig.HIGHLIGHTED_ITEMS.stream()
                .map(id -> {
                    Identifier identifier = Identifier.tryParse(id);
                    Item item = identifier == null
                            ? Items.AIR
                            : BuiltInRegistries.ITEM.getValue(identifier);

                    return new java.util.AbstractMap.SimpleEntry<>(id, item);
                })
                .filter(entry -> entry.getValue() != Items.AIR)
                .sorted(Comparator.comparing(
                        entry -> new ItemStack(entry.getValue()).getHoverName().getString(),
                        String.CASE_INSENSITIVE_ORDER
                ))
                .forEach(entry -> {

                    String itemId = entry.getKey();
                    Item item = entry.getValue();

                    listCategoryBuilder.option(
                            Option.<Boolean>createBuilder()
                                    .name(new ItemStack(item).getHoverName())
                                    .description(OptionDescription.of(
                                            Component.literal("Uncheck to remove this item.")
                                    ))
                                    .binding(
                                            true,
                                            () -> SDHConfig.HIGHLIGHTED_ITEMS.contains(itemId),

                                            val -> {
                                                boolean changed = val
                                                        ? SDHConfig.HIGHLIGHTED_ITEMS.add(itemId)
                                                        : SDHConfig.HIGHLIGHTED_ITEMS.remove(itemId);

                                                if (changed) {
                                                    SDHConfig.save();
                                                }
                                            }
                                    )
                                    .controller(TickBoxControllerBuilder::create)
                                    .build()
                    );
                });

        if (SDHConfig.HIGHLIGHTED_ITEMS.isEmpty()) {
            listCategoryBuilder.option(
                    Option.<String>createBuilder()
                            .name(Component.literal("No Items Selected"))
                            .description(OptionDescription.of(
                                    Component.literal("Hover over an item and press H!")
                            ))
                            .binding("None", () -> "None", ignored -> {
                            })
                            .controller(
                                    dev.isxander.yacl3.api.controller.StringControllerBuilder::create
                            )
                            .build()
            );
        }

        return builder
                .category(settingsCategory)
                .category(listCategoryBuilder.build())
                .build()
                .generateScreen(parent);
    }
}
