package net.deechael.elementsrpg.listener;

import net.deechael.elementsrpg.Constants;
import net.deechael.elementsrpg.attachment.CritAttachment;
import net.deechael.elementsrpg.attachment.ElementsRPGAttachmentTypes;
import net.deechael.elementsrpg.attribute.ElementsRPGAttributes;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.CriticalHitEvent;

@EventBusSubscriber(modid = Constants.MOD_ID)
public class CritListener {

    @SubscribeEvent
    public static void onCriticalHit(CriticalHitEvent event) {
        Player player = event.getEntity();

        CritAttachment data = player.getData(ElementsRPGAttachmentTypes.CRIT_ATTACHMENT);

        double chance = player.getAttributeValue(ElementsRPGAttributes.CRIT_CHANCE);
        double damageModifier = player.getAttributeValue(ElementsRPGAttributes.CRIT_DAMAGE) / 100.0d;

        if (crit(player, data, chance)) {
            event.setCriticalHit(true);
            event.setDamageMultiplier((float) damageModifier);
            data.reset();
        } else {
            event.setCriticalHit(false);
            data.increment();
        }
        player.getAttributeValue(ElementsRPGAttributes.CRIT_CHANCE);
    }

    private static boolean crit(Player player, CritAttachment crit, double chance) {
        if (chance <= 0)
            return false;
        if (chance >= 100)
            return true;

        double hiddenBonus = crit.getCounter() * (chance * 0.15f);
        double finalChance = chance + hiddenBonus;

        return player.getRandom().nextDouble() < (finalChance / 100.0d);
    }

}
