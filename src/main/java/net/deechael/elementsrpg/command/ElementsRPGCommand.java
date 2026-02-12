package net.deechael.elementsrpg.command;

import com.mojang.brigadier.CommandDispatcher;
import net.deechael.elementsrpg.element.Element;
import net.deechael.elementsrpg.registry.ElementsRPGRegistries;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.ResourceKeyArgument;
import net.minecraft.core.HolderLookup;
import net.minecraft.network.chat.Component;

public class ElementsRPGCommand {

    public static void register(CommandBuildContext buildContext, CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(
                Commands.literal("elementsrpg")
                        .requires(source -> source.hasPermission(2))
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

}
