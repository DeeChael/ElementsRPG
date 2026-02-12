package net.deechael.elementsrpg.mixin;

import net.deechael.elementsrpg.attachment.AppliedElements;
import net.deechael.elementsrpg.attachment.ElementsRPGAttachmentTypes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.attachment.IAttachmentHolder;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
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

}
