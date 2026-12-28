package io.github.n1ming.iceworld.wardens;

import io.github.n1ming.iceworld.IceWorld;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.*;
import io.github.n1ming.iceworld.world.BattleDebris;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.*;
import net.minecraft.world.phys.shapes.*;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.RegisterEvent;

/** All newly placed debris uses vanilla blocks except for thorn roots on bare rock. */
@Mod.EventBusSubscriber(modid=IceWorld.ID,bus=Mod.EventBusSubscriber.Bus.MOD)
public final class BattleFloor {
    private static final BattleDebris[] DEBRIS={BattleDebris.MAGMA,BattleDebris.PILLAR,BattleDebris.BRIAR,BattleDebris.WEB};
    private static Block rockBriar;

    @SubscribeEvent public static void register(RegisterEvent event){
        // Save compatibility. Existing blocks are no longer removed by scheduled ticks.
        event.register(Registries.BLOCK,IceWorld.id("wyrm_crust"),()->new MagmaBlock(
                Block.Properties.copy(Blocks.MAGMA_BLOCK).dropsLike(Blocks.MAGMA_BLOCK).noOcclusion()){
            @Override public VoxelShape getShape(BlockState state,BlockGetter level,BlockPos pos,CollisionContext context){
                return Block.box(0,0,0,16,1,16);
            }
        });
        event.register(Registries.BLOCK,IceWorld.id("knell_pillar"),()->new Block(
                Block.Properties.copy(Blocks.CHISELED_DEEPSLATE).dropsLike(Blocks.CHISELED_DEEPSLATE)));
        event.register(Registries.BLOCK,IceWorld.id("mirror_web"),()->new WebBlock(
                Block.Properties.copy(Blocks.COBWEB).dropsLike(Blocks.COBWEB)));
        event.register(Registries.BLOCK,IceWorld.id("rose_briar"),()->rockBriar=new RockBriar());
    }

    /** Keep vanilla growth, thorn damage, harvest, and bonemeal behaviour on the frozen floor. */
    private static final class RockBriar extends SweetBerryBushBlock {
        RockBriar(){
            super(Properties.copy(Blocks.SWEET_BERRY_BUSH).randomTicks());
            registerDefaultState(defaultBlockState().setValue(AGE,MAX_AGE));
        }
        @Override public boolean canSurvive(BlockState state,LevelReader level,BlockPos pos){
            BlockPos below=pos.below();
            return level.getBlockState(below).isFaceSturdy(level,below,Direction.UP) || super.canSurvive(state,level,pos);
        }
    }

    static SoundEvent sound(int n, boolean hit){
        return switch(n){
            case 0 -> hit?SoundEvents.FIRECHARGE_USE:SoundEvents.LAVA_AMBIENT;
            case 1 -> hit?SoundEvents.BASALT_BREAK:SoundEvents.WARDEN_DIG;
            case 2 -> hit?SoundEvents.PLAYER_ATTACK_SWEEP:SoundEvents.ENDER_DRAGON_FLAP;
            case 3 -> hit?SoundEvents.GENERIC_EXPLODE:SoundEvents.BLAZE_SHOOT;
            case 4 -> hit?SoundEvents.ANVIL_LAND:SoundEvents.CHAIN_PLACE;
            case 5 -> hit?SoundEvents.BELL_BLOCK:SoundEvents.IRON_GOLEM_REPAIR;
            case 6 -> hit?SoundEvents.CONDUIT_DEACTIVATE:SoundEvents.BELL_RESONATE;
            case 7 -> hit?SoundEvents.IRON_GOLEM_DAMAGE:SoundEvents.ANVIL_USE;
            case 8 -> hit?SoundEvents.PLAYER_HURT_SWEET_BERRY_BUSH:SoundEvents.FLOWERING_AZALEA_PLACE;
            case 9 -> hit?SoundEvents.CHORUS_FLOWER_GROW:SoundEvents.ROOTED_DIRT_BREAK;
            case 10 -> hit?SoundEvents.SOUL_ESCAPE:SoundEvents.EVOKER_PREPARE_WOLOLO;
            case 11 -> hit?SoundEvents.BIG_DRIPLEAF_BREAK:SoundEvents.AZALEA_LEAVES_PLACE;
            case 12 -> hit?SoundEvents.AMETHYST_CLUSTER_BREAK:SoundEvents.SPIDER_STEP;
            case 13 -> hit?SoundEvents.GLASS_BREAK:SoundEvents.CROSSBOW_LOADING_START;
            case 14 -> hit?SoundEvents.FISHING_BOBBER_RETRIEVE:SoundEvents.TRIDENT_RETURN;
            default -> hit?SoundEvents.ENDERMAN_TELEPORT:SoundEvents.AMETHYST_BLOCK_CHIME;
        };
    }
    static final class Field {
        private final ServerLevel world;
        private final BlockPos base;
        private final BattleDebris debris;
        private int left;
        Field(ServerLevel world,Vec3 floor,Sentinel owner){
            this.world=world;
            base=BlockPos.containing(floor);
            debris=DEBRIS[owner.kind()];
            left=debris==BattleDebris.PILLAR?5:10;
        }
        void place(Vec3 at) {
            if(left<=0)return;
            if(debris.place(world,base,at,debris==BattleDebris.PILLAR?2:1,rockBriar))left--;
        }
    }
}
