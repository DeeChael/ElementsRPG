package net.deechael.elementsrpg.attribute;

import net.deechael.elementsrpg.registry.ElementsRPGRegistries;
import net.minecraft.core.Holder;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.RangedAttribute;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ElementsRPGAttributes {

    public final static Holder<Attribute> CRIT_DAMAGE = register("generic.crit_damage", new RangedAttribute("attribute.name.generic.crit_damage", 100.0, 0.0, 2048.0));
    public final static Holder<Attribute> CRIT_CHANCE = register("generic.crit_chance", new RangedAttribute("attribute.name.generic.crit_chance", 5.0, 0.0, 100.0));

    public final static Holder<Attribute> ELEMENTAL_MASTERY = register("generic.elemental_mastery", new RangedAttribute("attribute.name.generic.elemental_mastery", 100.0, 0.0, 2048.0));

    public final static Holder<Attribute> PHYSICAL_DAMAGE_BONUS = register("element.physical.damage_bonus", new RangedAttribute("attribute.name.element.physical.damage_bonus", 0.0, 0.0, 2048.0));
    public final static Holder<Attribute> PHYSICAL_RESISTANCE = register("element.physical.resistance", new RangedAttribute("attribute.name.element.physical.resistance", 0.0, 0.0, 1.0));

    public static void register() {
        // Just to initialize fields
    }

    private static Holder<Attribute> register(String name, Attribute attribute) {
        return ElementsRPGRegistries.REGISTER_ATTRIBUTE.register(name, () -> attribute);
    }

}
