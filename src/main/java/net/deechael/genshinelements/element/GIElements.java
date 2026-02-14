package net.deechael.genshinelements.element;

import net.deechael.elementsrpg.chat.Color;
import net.deechael.elementsrpg.element.Element;
import net.deechael.elementsrpg.registry.ElementsRPGRegistries;
import net.deechael.genshinelements.GenshinElements;
import net.deechael.genshinelements.entity.GIAttributes;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.world.entity.EntityType;

public class GIElements {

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
        HolderGetter<EntityType<?>> entityTypes = context.lookup(Registries.ENTITY_TYPE);

        register(
                context,
                PYRO,
                Element.element(
                        Element.definition(
                                Color.fromHex("#bf2818"),
                                // just example, I will make a separated mod to implmenet genshin elements so that this mod has no copyright issue
                                entityTypes.getOrThrow(EntityTypeTags.ZOMBIES),
                                GIAttributes.PYRO_DAMAGE_BONUS,
                                GIAttributes.PYRO_RESISTANCE,
                                1,
                                true,
                                0.8f,
                                true,
                                Element.DEFAULT_DECAY_RATE
                        )
                )
        );
        register(
                context,
                HYDRO,
                Element.element(
                        Element.definition(
                                Color.fromHex("#0b4dda"),
                                // just example, I will make a separated mod to implmenet genshin elements so that this mod has no copyright issue
                                entityTypes.getOrThrow(EntityTypeTags.ZOMBIES),
                                GIAttributes.HYDRO_DAMAGE_BONUS,
                                GIAttributes.HYDRO_RESISTANCE,
                                1,
                                true,
                                0.8f,
                                false,
                                Element.DEFAULT_DECAY_RATE
                        )
                )
        );
        register(
                context,
                ELECTRO,
                Element.element(
                        Element.definition(
                                Color.fromHex("#9336b0"),
                                // just example, I will make a separated mod to implmenet genshin elements so that this mod has no copyright issue
                                entityTypes.getOrThrow(EntityTypeTags.ZOMBIES),
                                GIAttributes.HYDRO_DAMAGE_BONUS,
                                GIAttributes.HYDRO_RESISTANCE,
                                1,
                                true,
                                0.8f,
                                true,
                                Element.DEFAULT_DECAY_RATE
                        )
                )
        );
    }

    private static void register(BootstrapContext<Element> context, ResourceKey<Element> key, Element.Builder builder) {
        context.register(key, builder.build(key.location()));
    }

    private static ResourceKey<Element> key(String name) {
        return ResourceKey.create(ElementsRPGRegistries.ELEMENT, GenshinElements.id(name));
    }

}
