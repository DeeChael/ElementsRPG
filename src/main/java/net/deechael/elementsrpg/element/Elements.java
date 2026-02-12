package net.deechael.elementsrpg.element;

import net.deechael.elementsrpg.ElementsRPG;
import net.deechael.elementsrpg.registry.ElementsRPGRegistries;
import net.minecraft.advancements.critereon.*;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.Vec3i;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.network.chat.TextColor;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.tags.EnchantmentTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentEffectComponents;
import net.minecraft.world.item.enchantment.EnchantmentTarget;
import net.minecraft.world.item.enchantment.LevelBasedValue;
import net.minecraft.world.item.enchantment.effects.*;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.levelgen.blockpredicates.BlockPredicate;
import net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProvider;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.predicates.*;
import net.minecraft.world.level.storage.loot.providers.number.EnchantmentLevelProvider;

import java.util.Optional;

public class Elements {

    // Elements
    public static final ResourceKey<Element> ANEMO = key("anemo");
    public static final ResourceKey<Element> CRYO = key("cryo");
    public static final ResourceKey<Element> DENDRO = key("dendro");
    public static final ResourceKey<Element> ELECTRO = key("electro");
    public static final ResourceKey<Element> GEO = key("geo");
    public static final ResourceKey<Element> HYDRO = key("hydro");
    public static final ResourceKey<Element> PYRO = key("pyro");

    // Auras
    public static final ResourceKey<Element> BURNING = key("burning");
    public static final ResourceKey<Element> FREEZE = key("freeze");
    public static final ResourceKey<Element> QUICKEN = key("quicken");

    public static void bootstrap(BootstrapContext<Element> context) {
        register(
                context,
                PYRO,
                Element.element(
                        Element.definition(
                                TextColor.parseColor("#fda96f").getOrThrow(),
                                true,
                                0.8f,
                                true
                        )
                )
        );
    }

    private static void register(BootstrapContext<Element> context, ResourceKey<Element> key, Element.Builder builder) {
        context.register(key, builder.build(key.location()));
    }

    private static ResourceKey<Element> key(String name) {
        return ResourceKey.create(ElementsRPGRegistries.ELEMENT, ElementsRPG.id(name));
    }

}
