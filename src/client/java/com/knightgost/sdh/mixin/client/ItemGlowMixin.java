
package com.knightgost.sdh.mixin.client;

import com.knightgost.sdh.SDHConfig;
import com.knightgost.sdh.SelectiveDropHighlighterClient;

//? if >=26.1 {
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.Items;
import net.minecraft.core.registries.BuiltInRegistries;
//?} else {

/*import net.minecraft.entity.Entity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.item.Items;
import net.minecraft.registry.Registries;
import net.minecraft.util.Formatting;
*///?}

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Entity.class)
public abstract class ItemGlowMixin {

    // Handles WHETHER the item glows
    @Inject(
            //? if >=26.1 {
            method = "isCurrentlyGlowing",
            //?} else {
            /*method = "isGlowing",
            *///?}
            at = @At("HEAD"),
            cancellable = true
    )
    private void sdh$makeSelectedItemsGlow(CallbackInfoReturnable<Boolean> cir) {
        if (!SelectiveDropHighlighterClient.isEnabled) return;

        if ((Object) this instanceof ItemEntity itemEntity) {

            //? if >=26.1 {
            var item = itemEntity.getItem().getItem();
            //?} else {
            /*var item = itemEntity.getStack().getItem();
             *///?}

            //? if >=26.1 {
            String itemId = BuiltInRegistries.ITEM.getKey(item).toString();
            //?} else {
            /*String itemId = Registries.ITEM.getId(item).toString();
             *///?}

            if (SDHConfig.shouldHighlight(itemId)) {
                cir.setReturnValue(true);
            }
        }
    }

    // Handles WHAT COLOR the glow is
    @Inject(
            //? if >=26.1 {
            method = "getTeamColor",
            //?} else {
            /*method = "getTeamColorValue",
            *///?}
            at = @At("HEAD"),
            cancellable = true
    )
    private void sdh$applyRarityColor(CallbackInfoReturnable<Integer> cir) {
        if (!SelectiveDropHighlighterClient.isEnabled) return;

        if ((Object) this instanceof ItemEntity itemEntity) {

            //? if >=26.1 {
            var stack = itemEntity.getItem();
            String itemId = BuiltInRegistries.ITEM.getKey(stack.getItem()).toString();
            //?} else {
            /*var stack = itemEntity.getStack();
            String itemId = Registries.ITEM.getId(stack.getItem()).toString();
            *///?}

            if (SDHConfig.shouldHighlight(itemId)) {

                if (stack.getItem() == Items.DIAMOND) {
                    cir.setReturnValue(0x33EBFF);
                    return;
                }

                if (stack.getItem() == Items.NETHERITE_INGOT) {
                    cir.setReturnValue(0x733E39);
                    return;
                }

                //? if >=26.1 {
                Integer color = stack.getRarity().color().getColor();
                //?} else {
                /*Formatting rarityFormatting = stack.getRarity().getFormatting();
                Integer color = rarityFormatting.getColorValue();
                *///?}

                if (color != null) {
                    cir.setReturnValue(color);
                }
            }
        }
    }
}
