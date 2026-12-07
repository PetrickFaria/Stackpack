package br.com.petrickfaria.stackpack.mixin;

import br.com.petrickfaria.stackpack.backpack.BackpackEquipment;
import br.com.petrickfaria.stackpack.backpack.BackpackWearer;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameRules;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Player.class)
abstract class BackpackPlayerMixin implements BackpackWearer {
    @Unique private static final String STACKPACK_BACKPACK = "StackpackBackpack";
    @Unique private BackpackEquipment stackpack$equipment;

    @Override
    public BackpackEquipment stackpack$getBackpack() {
        if (stackpack$equipment == null) {
            stackpack$equipment = new BackpackEquipment((Player) (Object) this);
        }
        return stackpack$equipment;
    }

    @Inject(method = "addAdditionalSaveData", at = @At("TAIL"))
    private void stackpack$save(CompoundTag playerTag, CallbackInfo callback) {
        ItemStack backpack = stackpack$getBackpack().getItem(0);
        if (!backpack.isEmpty()) {
            playerTag.put(STACKPACK_BACKPACK, backpack.save(new CompoundTag()));
        }
    }

    @Inject(method = "readAdditionalSaveData", at = @At("TAIL"))
    private void stackpack$load(CompoundTag playerTag, CallbackInfo callback) {
        ItemStack backpack = playerTag.contains(STACKPACK_BACKPACK, Tag.TAG_COMPOUND)
            ? ItemStack.of(playerTag.getCompound(STACKPACK_BACKPACK)) : ItemStack.EMPTY;
        stackpack$getBackpack().restore(backpack);
    }

    @Inject(method = "dropEquipment", at = @At("TAIL"))
    private void stackpack$drop(CallbackInfo callback) {
        Player player = (Player) (Object) this;
        if (!player.level.isClientSide && !player.level.getGameRules().getBoolean(GameRules.RULE_KEEPINVENTORY)) {
            ItemStack backpack = stackpack$getBackpack().getItem(0);
            if (!backpack.isEmpty() && player.drop(backpack, true, false) != null) {
                stackpack$getBackpack().clearContent();
            }
        }
    }
}
