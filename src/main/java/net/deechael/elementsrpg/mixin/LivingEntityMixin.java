package net.deechael.elementsrpg.mixin;

import net.deechael.elementsrpg.attachment.AppliedElements;
import net.deechael.elementsrpg.attachment.ElementsRPGAttachmentTypes;
import net.deechael.elementsrpg.configuration.ElementsRPGConfiguration;
import net.deechael.elementsrpg.renderer.DamageNumberRenderer;
import net.deechael.elementsrpg.utils.DebugUtils;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import javax.annotation.Nullable;
import java.util.Objects;
import java.util.Optional;

@Mixin(LivingEntity.class)
public abstract class LivingEntityMixin extends Entity {

    @Shadow
    public abstract float getMaxHealth();

    @Shadow public abstract float getHealth();

    @Shadow @Nullable private DamageSource lastDamageSource;

    public LivingEntityMixin(EntityType<?> entityType, Level level) {
        super(entityType, level);
    }

    @Unique
    private float elementsrpg$lastHealth = 0.0F;

    @Inject(method = "<init>", at = @At("TAIL"))
    public void elements$constructor$init(EntityType<?> entityType, Level level, CallbackInfo ci) {
        this.elementsrpg$lastHealth = this.getMaxHealth();
    }

    @Inject(method = "tick", at = @At("HEAD"))
    public void elementsrpg$tick(CallbackInfo ci) {
        this.elementsrpg$tickServer();
        if (this.level().isClientSide)
            this.elementsrpg$tickClient();
    }

    @Inject(method = "actuallyHurt", at = @At("HEAD"), cancellable = true)
    public void elementsrpg$actuallyHurt(DamageSource damageSource, float damageAmount, CallbackInfo ci) {
        // ci.cancel();
        // TODO：受伤处理，之后还需要再玩家的 attack 函数中进行一部分处理
    }

    @Unique
    private void elementsrpg$tickClient() {
        if (ElementsRPGConfiguration.Client.DamageNumber.ENABLED.get()) {
            if (this.getHealth() < this.elementsrpg$lastHealth) {
                // TODO: 判断元素、判断反应
                DamageNumberRenderer.showDamage(
                        (LivingEntity) (Object) this,
                        DebugUtils.textWithRandomGraident(String.valueOf(this.elementsrpg$lastHealth - this.getHealth())),
                        1.25f
                );
                elementsrpg$lastHealth = this.getHealth();
            }
        }
    }

    @Unique
    private void elementsrpg$tickServer() {
        Optional<AppliedElements> optional = this.getExistingData(ElementsRPGAttachmentTypes.APPLIED_ELEMENTS);
        if (optional.isPresent()) {
            AppliedElements elements = optional.get();
            elements.tick(this.level().getGameTime());
            this.setData(ElementsRPGAttachmentTypes.APPLIED_ELEMENTS, elements); // 给 neoforge 刷新一下让他同步到客户端
        }
    }

}
