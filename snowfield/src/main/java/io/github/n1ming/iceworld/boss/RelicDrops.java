package io.github.n1ming.iceworld.boss;

import io.github.n1ming.iceworld.IceWorld;
import net.minecraftforge.event.entity.living.LivingDropsEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Roll the loot once with the original killer/looting context, then unlock on the final beat. */
@Mod.EventBusSubscriber(modid=IceWorld.ID)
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
