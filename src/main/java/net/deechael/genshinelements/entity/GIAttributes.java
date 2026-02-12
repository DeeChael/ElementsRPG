package net.deechael.genshinelements.entity;

import net.deechael.genshinelements.GIConstants;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.RangedAttribute;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;

public class GIAttributes {

    private final static DeferredRegister<Attribute> REGISTRY = DeferredRegister.create(Registries.ATTRIBUTE, GIConstants.MOD_ID);

    public final static Holder<Attribute> PYRO_DAMAGE_BONUS = register("element.pyro.damage_bonus", new RangedAttribute("attribute.name.element.pyro.damage_bonus", 0.0, 0.0, 2048.0));
    public final static Holder<Attribute> HYDRO_DAMAGE_BONUS = register("element.hydro.damage_bonus", new RangedAttribute("attribute.name.element.hydro.damage_bonus", 0.0, 0.0, 2048.0));
    public final static Holder<Attribute> ELECTRO_DAMAGE_BONUS = register("element.electro.damage_bonus", new RangedAttribute("attribute.name.element.electro.damage_bonus", 0.0, 0.0, 2048.0));

    public final static Holder<Attribute> PYRO_RESISTANCE = register("element.pyro.resistance", new RangedAttribute("attribute.name.element.pyro.resistance", 0.0, 0.0, 1.0));
    public final static Holder<Attribute> HYDRO_RESISTANCE = register("element.hydro.resistance", new RangedAttribute("attribute.name.element.hydro.resistance", 0.0, 0.0, 1.0));
    public final static Holder<Attribute> ELECTRO_RESISTANCE = register("element.electro.resistance", new RangedAttribute("attribute.name.element.electro.resistance", 0.0, 0.0, 1.0));

    public static void register(IEventBus bus) {
        REGISTRY.register(bus);
    }

    private static Holder<Attribute> register(String name, Attribute attribute) {
        return REGISTRY.register(name, () -> attribute);
    };

}
