package net.deechael.elementsrpg.mixin;

import net.deechael.elementsrpg.attachment.AppliedElements;
import net.deechael.elementsrpg.attachment.ElementsRPGAttachmentTypes;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Optional;

@Mixin(LivingEntity.class)
public abstract class LivingEntityMixin extends Entity {

    public LivingEntityMixin(EntityType<?> entityType, Level level) {
        super(entityType, level);
    }

    @Inject(method = "tick", at = @At("HEAD"))
    public void elementsrpg$tick(CallbackInfo ci) {
        Optional<AppliedElements> optional = this.getExistingData(ElementsRPGAttachmentTypes.APPLIED_ELEMENTS);
        if (optional.isEmpty())
            return;
        AppliedElements elements = optional.get();
        elements.tick(this.level().getGameTime());
    }

    @Inject(method = "actuallyHurt", at = @At("HEAD"), cancellable = true)
    public void elementsrpg$actuallyHurt(DamageSource damageSource, float damageAmount, CallbackInfo ci) {
        // ci.cancel();
        // TODO：受伤处理，之后还需要再玩家的 attack 函数中进行一部分处理
    }

}
