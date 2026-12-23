package br.com.petrickfaria.stackpack.mixin;

import br.com.petrickfaria.stackpack.backpack.BackpackEquipment;
import br.com.petrickfaria.stackpack.backpack.BackpackWearer;
import br.com.petrickfaria.stackpack.backpack.EmergencyStorage;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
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
    private void stackpack$save(ValueOutput output, CallbackInfo callback) {
        ItemStack backpack = stackpack$getBackpack().getItem(0);
        if (!backpack.isEmpty()) {
            output.store(STACKPACK_BACKPACK, ItemStack.CODEC, backpack);
        }
    }

    @Inject(method = "readAdditionalSaveData", at = @At("TAIL"))
    private void stackpack$load(ValueInput input, CallbackInfo callback) {
        stackpack$getBackpack().restore(input.read(STACKPACK_BACKPACK, ItemStack.CODEC).orElse(ItemStack.EMPTY));
        input.read("ForgeData", CompoundTag.CODEC)
            .ifPresent(data -> EmergencyStorage.importForgeRecovery((Player) (Object) this, data));
    }

    @Inject(method = "dropEquipment", at = @At("TAIL"))
    private void stackpack$drop(ServerLevel level, CallbackInfo callback) {
        if ((Object) this instanceof ServerPlayer player && !level.getGameRules().get(GameRules.KEEP_INVENTORY)) {
            ItemStack backpack = stackpack$getBackpack().getItem(0);
            if (backpack.isEmpty()) {
                return;
            }
            var drop = ((ItemDropInvoker) player).stackpack$createDrop(backpack, true, false);
            if (drop != null) {
                var captured = player.captureDrops();
                boolean accepted = captured != null ? captured.add(drop) : level.addFreshEntity(drop);
                if (accepted) {
                    stackpack$getBackpack().clearContent();
                }
            }
        }
    }
}
