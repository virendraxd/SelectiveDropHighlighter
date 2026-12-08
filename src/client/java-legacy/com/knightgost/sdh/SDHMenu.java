
package com.knightgost.sdh;

import dev.isxander.yacl3.api.*;
import dev.isxander.yacl3.api.controller.TickBoxControllerBuilder;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import net.minecraft.registry.Registries;
import net.minecraft.util.Identifier;
import net.minecraft.item.Item;

import java.util.Comparator;

public class SDHMenu {

    public static Screen createScreen(Screen parent) {

        YetAnotherConfigLib.Builder builder =
                YetAnotherConfigLib.createBuilder()
                        .title(Text.literal("SDH Settings"));

        // CATEGORY 1: Settings
        ConfigCategory settingsCategory =
                ConfigCategory.createBuilder()
                        .name(Text.literal("Settings"))
                        .option(Option.<Boolean>createBuilder()
                                .name(Text.literal("Enable Highlighter"))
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
                        .name(Text.literal("Highlighted Items"));

        SDHConfig.HIGHLIGHTED_ITEMS.stream()
                .map(id -> {
                    Item item = Registries.ITEM.get(Identifier.of(id));
                    return new java.util.AbstractMap.SimpleEntry<>(id, item);
                })
                .filter(entry -> entry.getValue() != net.minecraft.item.Items.AIR)
                .sorted(Comparator.comparing(
                        entry -> entry.getValue().getName().getString(),
                        String.CASE_INSENSITIVE_ORDER
                ))
                .forEach(entry -> {

                    String itemId = entry.getKey();
                    Item item = entry.getValue();

                    listCategoryBuilder.option(
                            Option.<Boolean>createBuilder()
                                    .name(item.getName())
                                    .description(OptionDescription.of(
                                            Text.literal("Uncheck to remove this item.")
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
                            .name(Text.literal("No Items Selected"))
                            .description(OptionDescription.of(
                                    Text.literal("Hover over an item and press H!")
                            ))
                            .binding("None", () -> "None", v -> {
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
