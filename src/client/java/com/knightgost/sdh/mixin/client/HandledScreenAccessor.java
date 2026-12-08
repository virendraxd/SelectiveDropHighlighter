package com.knightgost.sdh.mixin.client;

//? if >=26.1 {

import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.world.inventory.Slot;
//?} else {

/*import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.screen.slot.Slot;
*///?}

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

//? if >=26.1 {
@Mixin(AbstractContainerScreen.class)
//?} else {
/*@Mixin(HandledScreen.class)
 *///?}

public interface HandledScreenAccessor {

    @Accessor("focusedSlot")
    Slot getFocusedSlot();
}