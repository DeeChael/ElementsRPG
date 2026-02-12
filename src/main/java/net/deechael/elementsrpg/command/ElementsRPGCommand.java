package net.deechael.elementsrpg.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.BoolArgumentType;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import net.deechael.elementsrpg.element.Element;
import net.deechael.elementsrpg.registry.ElementsRPGRegistries;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.commands.arguments.ResourceArgument;
import net.minecraft.commands.arguments.ResourceKeyArgument;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;

public class ElementsRPGCommand {

    public static void register(CommandBuildContext buildContext, CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(
                Commands.literal("elementsrpg")
                        .requires(source -> source.hasPermission(2))
                        .then(
                                elements(buildContext)
                        )
                        .then(
                                Commands.literal("debug")
                                        .then(
                                                Commands.literal("list")
                                                        .then(
                                                                Commands.literal("elements")
                                                                        .executes(context -> {
                                                                            HolderLookup.RegistryLookup<Element> registry = context.getSource().registryAccess().lookupOrThrow(ElementsRPGRegistries.ELEMENT);
                                                                            try {
                                                                                registry.listElements().forEach((element) -> {
                                                                                    context.getSource().sendSystemMessage(Component.literal(element.getKey().location().toString()));
                                                                                });
                                                                            } catch (Exception e) {
                                                                                context.getSource().sendSystemMessage(Component.literal("error occurs"));
                                                                                e.printStackTrace();
                                                                            }
                                                                            return 1;
                                                                        })
                                                        )
                                        )
                                        .then(
                                                Commands.literal("elements")
                                                        .then(
                                                                Commands.argument("element", ResourceKeyArgument.key(ElementsRPGRegistries.ELEMENT))
                                                                        .executes(context -> {
                                                                            return 1;
                                                                        })
                                                        )
                                        )
                        )

        );
    }

    private static LiteralArgumentBuilder<CommandSourceStack> elements(CommandBuildContext buildContext) {
        return Commands.literal("elements")
                .then(
                        Commands.literal("apply")
                                .then(
                                        Commands.argument("target", EntityArgument.entity())
                                                .then(
                                                        Commands.argument("element", ResourceArgument.resource(buildContext, ElementsRPGRegistries.ELEMENT))
                                                                .then(
                                                                        Commands.argument("gauge", IntegerArgumentType.integer(1))
                                                                                .then(
                                                                                        Commands.argument("forceInitial", BoolArgumentType.bool())
                                                                                                .executes(context -> {
                                                                                                    applyElement(
                                                                                                            context,
                                                                                                            EntityArgument.getEntity(context, "target"),
                                                                                                            ResourceArgument.getResource(context, "element", ElementsRPGRegistries.ELEMENT),
                                                                                                            IntegerArgumentType.getInteger(context, "gauge"),
                                                                                                            BoolArgumentType.getBool(context, "forceInitial")
                                                                                                    );
                                                                                                    return 1;
                                                                                                })
                                                                                )
                                                                                .executes(context -> {
                                                                                    applyElement(
                                                                                            context,
                                                                                            EntityArgument.getEntity(context, "target"),
                                                                                            ResourceArgument.getResource(context, "element", ElementsRPGRegistries.ELEMENT),
                                                                                            IntegerArgumentType.getInteger(context, "gauge"),
                                                                                            false
                                                                                    );
                                                                                    return 1;
                                                                                })
                                                                )
                                                )

                                )
                );
    }

    private static void applyElement(CommandContext<CommandSourceStack> context, Entity target, Holder<Element> elementHolder, int gauge, boolean forceInitial) {
        // TODO
    }

}
