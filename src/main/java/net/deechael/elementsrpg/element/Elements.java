package net.deechael.elementsrpg.element;

import net.deechael.elementsrpg.ElementsRPG;
import net.deechael.elementsrpg.chat.Color;
import net.deechael.elementsrpg.registry.ElementsRPGRegistries;
import net.deechael.genshinelements.entity.GIAttributes;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.network.chat.TextColor;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.world.entity.EntityType;

public class Elements {

    // why register a physical element? to register all reactions with datapack, shatter reaction is triggered with geo or physical
    // i need a physical element to trigger shatter
    public static final ResourceKey<Element> PHYSICAL = key("physical");

    public static void bootstrap(BootstrapContext<Element> context) {
        HolderGetter<EntityType<?>> entityTypes = context.lookup(Registries.ENTITY_TYPE);

        register(
                context,
                PHYSICAL,
                Element.element(
                        Element.definition(
                                Color.WHITE,
                                // just example, I will make a separated mod to implmenet genshin elements so that this mod has no copyright issue
                                entityTypes.getOrThrow(EntityTypeTags.ZOMBIES),
                                GIAttributes.PYRO_DAMAGE_BONUS,
                                GIAttributes.PYRO_RESISTANCE,
                                false,
                                0.0f,
                                true,
                                Element.NO_DECAY_RATE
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
