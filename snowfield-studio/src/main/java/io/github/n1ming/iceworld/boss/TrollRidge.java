package io.github.n1ming.iceworld.boss;

import io.github.n1ming.iceworld.IceWorld;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.material.PushReaction;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.registries.RegisterEvent;

/** Retain the pre-1.7.0 block and its snowy property for existing saves. New ice is vanilla packed ice. */
@net.neoforged.fml.common.EventBusSubscriber(modid=IceWorld.ID,bus=net.neoforged.fml.common.EventBusSubscriber.Bus.MOD)
public final class TrollRidge extends Block {
    private static final net.minecraft.world.level.block.state.properties.BooleanProperty POWDER=
        net.minecraft.world.level.block.state.properties.BlockStateProperties.SNOWY;
    @Override protected void createBlockStateDefinition(net.minecraft.world.level.block.state.StateDefinition.Builder<Block,BlockState> b){
        b.add(POWDER);
    }
    private TrollRidge(){
        super(Properties.of().strength(.58f,3).sound(SoundType.GLASS).lightLevel(s->5)
            .pushReaction(PushReaction.BLOCK).noLootTable().noOcclusion().isValidSpawn((s,l,p,e)->false));
    }
    @SubscribeEvent public static void register(RegisterEvent event){
        event.register(Registries.BLOCK,IceWorld.id("troll_ridge"),TrollRidge::new);
    }
}
