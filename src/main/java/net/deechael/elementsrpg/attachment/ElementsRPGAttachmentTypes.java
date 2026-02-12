package net.deechael.elementsrpg.attachment;

import net.deechael.elementsrpg.registry.ElementsRPGRegistries;
import net.neoforged.neoforge.attachment.AttachmentType;

import java.util.function.Supplier;

public class ElementsRPGAttachmentTypes {

    public static final Supplier<AttachmentType<Crit>> CRIT = register(
            "crit",
            AttachmentType.builder(() -> new Crit())
                    .serialize(Crit.CODEC)
                    .copyOnDeath()
                    .build()
    );

    public static final Supplier<AttachmentType<AppliedElements>> APPLIED_ELEMENTS = register(
            "applied_elements",
            AttachmentType.builder(AppliedElements::new)
                    .serialize(AppliedElements.CODEC)
                    .build()
    );

    public static void register() {
        // Just to initialize fields
    }

    private static <T> Supplier<AttachmentType<T>> register(String name, AttachmentType<T> attachmentType) {
        return ElementsRPGRegistries.REGISTER_ATTACHMENT_TYPE.register(name, () -> attachmentType);
    }

}
