package net.deechael.elementsrpg.mixin;

import net.deechael.elementsrpg.attribute.ElementsRPGAttributes;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Player.class)
public class PlayerMixin {

    @Inject(method = "createAttributes", at = @At("RETURN"), cancellable = true)
    private static void elementsrpg$createAttributes(CallbackInfoReturnable<AttributeSupplier.Builder> cir) {
        AttributeSupplier.Builder builder = cir.getReturnValue();
        builder.add(ElementsRPGAttributes.CRIT_CHANCE, 5.0f)
                .add(ElementsRPGAttributes.CRIT_DAMAGE, 100.0f)
                .add(ElementsRPGAttributes.ELEMENTAL_MASTERY, 100.0f);
        cir.setReturnValue(builder);
    }

}