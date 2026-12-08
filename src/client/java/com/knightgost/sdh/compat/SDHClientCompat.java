
package com.knightgost.sdh.compat;

public interface SDHClientCompat {

    /**
     * Register keybindings and initialize client tick handling.
     */
    void initialize(Events events);

    /**
     * Play the SDH feedback sound.
     */
    void playPling(float pitch);

    /**
     * Display an action-bar message.
     */
    void sendMessage(String message);

    /**
     * Open the SDH configuration menu.
     */
    void openMenu();

    interface Events {

        /**
         * Called when the player adds or removes an item.
         */
        void onToggleItem(String itemId, String itemName);

        /**
         * Called when the player toggles the highlighter.
         */
        void onToggleHighlighter();

        /**
         * Called when the player opens the menu.
         */
        void onOpenMenu();
    }

    /**
     * Select the implementation for the active Minecraft version.
     */
    static SDHClientCompat create() {
        //? if >=26.1 {
        return new SDHClientCompat26();
        //?} else {
        /*return new SDHClientCompatLegacy();
         *///?}
    }
}
