package net.deechael.genshinelements.element;

import net.deechael.elementsrpg.chat.Color;
import net.deechael.elementsrpg.element.Element;
import net.deechael.elementsrpg.element.reaction.ElementalReaction;
import net.deechael.elementsrpg.registry.ElementsRPGRegistries;
import net.deechael.genshinelements.GenshinElements;
import net.minecraft.core.HolderGetter;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.resources.ResourceKey;

public class GIElementalReactions {

    // Elemental reactions

    // Lunar reactions
    public static final ResourceKey<ElementalReaction> LUNAR_CHARGED = key("lunar_charged");


    public static void bootstrap(BootstrapContext<ElementalReaction> context) {
        HolderGetter<Element> elements = context.lookup(ElementsRPGRegistries.ELEMENT);

        register(
                context,
                LUNAR_CHARGED,
                ElementalReaction.reaction(
                        ElementalReaction.definition(
                                Color.gradient(
                                        Color.colorStop(Color.fromHex("#cba3fb"), 0.0f),
                                        Color.colorStop(Color.WHITE, 1f)
                                ),
                                elements.getOrThrow(GIElements.HYDRO),
                                elements.getOrThrow(GIElements.ELECTRO),
                                0,
                                true,
                                null,
                                null // TODO: replace with electro_charged
                        )
                )
        );
    }

    private static void register(BootstrapContext<ElementalReaction> context, ResourceKey<ElementalReaction> key, ElementalReaction.Builder builder) {
        context.register(key, builder.build(key.location()));
    }

    private static ResourceKey<ElementalReaction> key(String name) {
        return ResourceKey.create(ElementsRPGRegistries.ELEMENTAL_REACTION, GenshinElements.id(name));
    }

}
