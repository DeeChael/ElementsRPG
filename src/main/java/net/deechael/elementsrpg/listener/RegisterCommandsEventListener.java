package net.deechael.elementsrpg.listener;

import net.deechael.elementsrpg.Constants;
import net.deechael.elementsrpg.command.ElementsRPGCommand;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.event.RegisterCommandsEvent;

@EventBusSubscriber(modid = Constants.MOD_ID, bus = EventBusSubscriber.Bus.GAME)
public class RegisterCommandsEventListener {

    @SubscribeEvent
    public static void onCommandsRegister(RegisterCommandsEvent event) {
        ElementsRPGCommand.register(event.getBuildContext(), event.getDispatcher());
    }

}
