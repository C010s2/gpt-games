package io.github.n1ming.iceworld;

import io.github.n1ming.iceworld.armory.Workshop;
import io.github.n1ming.iceworld.flora.Flora;
import io.github.n1ming.iceworld.food.Thawing;
import io.github.n1ming.iceworld.mining.Mining;
import io.github.n1ming.iceworld.boss.Bosses;
import io.github.n1ming.iceworld.labyrinth.Labyrinth;
import io.github.n1ming.iceworld.wardens.Wardens;
import io.github.n1ming.iceworld.bow.CrystalBow;
import io.github.n1ming.iceworld.world.Ritual;
import io.github.n1ming.iceworld.world.SnowWorld;
import io.github.n1ming.iceworld.wild.Wildlife;
import io.github.n1ming.iceworld.world.Palace;
import io.github.n1ming.iceworld.armory.Armory;
import io.github.n1ming.iceworld.fauna.Fauna;
import io.github.n1ming.iceworld.ecology.Ecology;
import io.github.n1ming.iceworld.fiends.Fiends;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

@Mod(IceWorld.ID)
public final class IceWorld {
    public static final String ID = "ice_world";
    private static final DeferredRegister<CreativeModeTab> TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, ID);
    private static final DeferredRegister<SoundEvent> SOUNDS = DeferredRegister.create(ForgeRegistries.SOUND_EVENTS, ID);
    private static RegistryObject<SoundEvent> sound(String name) {
        return SOUNDS.register(name, () -> SoundEvent.createVariableRangeEvent(id(name)));
    }
    public static final RegistryObject<SoundEvent> MUSIC=sound("music.polar_light"), ROAM=sound("music.roam"),
            HALL=sound("music.hall"), DUEL=sound("music.duel"), CROWN=sound("music.crown"), GALE=sound("weather.gale"),
            WYRM=sound("music.wyrm"), KNELL=sound("music.knell"), ROSE=sound("music.rose"),
            SILK=sound("music.silk"), SCEPTER=sound("music.scepter");

    public static ResourceLocation id(String name) { return ResourceLocation.fromNamespaceAndPath(ID, name); }

    public IceWorld(FMLJavaModLoadingContext context) {
        IEventBus bus = context.getModEventBus();
        SnowWorld.register(bus);
        io.github.n1ming.iceworld.world.StormStatus.register();
        Palace.register(bus);
        Ritual.register(bus);
        CrystalBow.register(bus);
        Wildlife.register(bus);
        Fauna.register(bus);
        Ecology.register(bus);
        Fiends.register(bus);
        Armory.register(bus);
        Workshop.register(bus);
        Flora.register(bus);
        Thawing.register(bus);
        Mining.register(bus);
        Bosses.register(bus);
        Gear.register(bus);
        Wardens.register(bus);
        Labyrinth.register(bus);
        SOUNDS.register(bus);
        TABS.register("snowfield", () -> CreativeModeTab.builder()
                .title(Component.translatable("tab.ice_world.snowfield"))
                .icon(() -> new ItemStack(Gear.COMPASS.get()))
                .displayItems((params, output) -> {
                    Gear.ITEMS.getEntries().stream().filter(it -> !it.getId().getPath().endsWith("_spawn_egg")).forEach(it -> output.accept(it.get()));
                    Labyrinth.KEYS.forEach(it -> output.accept(it.get()));
                    Wardens.REWARDS.forEach(it -> output.accept(it.get()));
                    Armory.GEAR.forEach(it -> output.accept(it.get()));
                    Workshop.items(output);
                    Mining.items(output);
                    Flora.items(output);
                    Thawing.items(output);
                    SnowWorld.BLOCKS.forEach(block -> output.accept(block.get()));
                    Wildlife.EGGS.forEach(egg -> output.accept(egg.get()));
                    Fauna.EGGS.forEach(egg -> output.accept(egg.get()));
                    Ecology.EGGS.forEach(egg -> output.accept(egg.get()));
                    Fiends.EGGS.forEach(egg -> output.accept(egg.get()));
                }).build());
        TABS.register(bus);
    }
}
