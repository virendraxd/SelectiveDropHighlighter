package com.knightgost.sdh;

import com.knightgost.sdh.compat.SDHClientCompat;
import net.fabricmc.api.ClientModInitializer;

public class SelectiveDropHighlighterClient implements ClientModInitializer {

    public static boolean isEnabled = true;

    private SDHClientCompat compat;

    @Override
    public void onInitializeClient() {
        SDHConfig.load();

        compat = SDHClientCompat.create();

        compat.initialize(new SDHClientCompat.Events() {

            @Override
            public void onToggleItem(String itemId, String itemName) {
                if (SDHConfig.HIGHLIGHTED_ITEMS.remove(itemId)) {
                    compat.sendMessage("§6[SDH] §eRemoved: §f" + itemName);
                    compat.playPling(0.8f);
                } else {
                    SDHConfig.HIGHLIGHTED_ITEMS.add(itemId);
                    compat.sendMessage("§6[SDH] §aAdded: §f" + itemName);
                    compat.playPling(1.2f);
                }

                SDHConfig.save();
            }

            @Override
            public void onToggleHighlighter() {
                isEnabled = !isEnabled;

                compat.sendMessage(
                        "§6[SDH] §eHighligher: "
                                + (isEnabled ? "§aEnabled" : "§cDisabled")
                );

                compat.playPling(isEnabled ? 1.2f : 0.8f);
            }

            @Override
            public void onOpenMenu() {
                compat.openMenu();
            }
        });
    }
}