package net.deechael.elementsrpg.configuration;

import net.neoforged.neoforge.common.ModConfigSpec;

public class ElementsRPGConfiguration {

    public static class Client {

        private final static ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();

        public static class DamageNumber {

            public final static ModConfigSpec.BooleanValue ENABLED = BUILDER
                    .comment("Enable this will show damage number when entities get hurt.")
                    .define("damage_number.enabled", true);

            public final static ModConfigSpec.IntValue LASTING_DURATION = BUILDER
                    .comment("Enable this will show damage number when entities get hurt.")
                    .defineInRange("damage_number.lasting_duration", 2, 1, 30);

        }

        private final static Object DAMAGE_NUMBER_DUMMY = DamageNumber.LASTING_DURATION;

        public final static ModConfigSpec SPEC = BUILDER.build();

    }

}
