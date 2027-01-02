package io.github.n1ming.iceworld.boss;

import io.github.n1ming.iceworld.IceWorld;
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.Mod;

/** Roll the loot once with the original killer/looting context, then unlock on the final beat. */
@net.neoforged.fml.common.EventBusSubscriber(modid=IceWorld.ID)
public final class RelicDrops {
    private RelicDrops() {}

    @SubscribeEvent(priority=EventPriority.LOWEST)
    public static void unveil(LivingDropsEvent event) {
        if (!(event.getEntity() instanceof IceBoss boss)) return;
        for (var relic:event.getDrops()) {
            relic.setGlowingTag(true);
            relic.setPickUpDelay(boss.departureDuration());
        }
    }
}
