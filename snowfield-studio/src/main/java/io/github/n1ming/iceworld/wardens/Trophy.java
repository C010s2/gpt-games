package io.github.n1ming.iceworld.wardens;

import io.github.n1ming.iceworld.boss.Bosses;
import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.*;
import net.minecraft.world.*;
import net.minecraft.world.effect.*;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import java.util.List;

/** The treasures require no ammunition. A cooldown is shared across duplicate copies. */
final class Trophy extends Item {
    private final int kind;
    Trophy(int kind){super(new Properties().stacksTo(1).rarity(Rarity.EPIC).fireResistant());this.kind=kind;}
    @Override public void appendHoverText(ItemStack s, net.minecraft.world.item.Item.TooltipContext l,List<Component> lines,TooltipFlag f){
        lines.add(Component.translatable(getDescriptionId()+".info").withStyle(ChatFormatting.AQUA));
    }
    @Override public InteractionResultHolder<ItemStack> use(Level level, Player p, InteractionHand hand){
        if(level instanceof ServerLevel world){
            Vec3 dir=p.getLookAngle().multiply(1,0,1).normalize();
            var particle=switch(kind){case 0->ParticleTypes.FLAME;case 1->ParticleTypes.WAX_ON;case 2->ParticleTypes.CHERRY_LEAVES;default->ParticleTypes.END_ROD;};
            double range=kind==3?12:8;
            if(kind!=2)for(Monster foe:world.getEntitiesOfClass(Monster.class,p.getBoundingBox().inflate(range),
                    m->m.isAlive() && !p.isAlliedTo(m)&&m.distanceToSqr(p)<=range*range && p.hasLineOfSight(m))){
                Vec3 away=foe.position().subtract(p.position()).multiply(1,0,1).normalize();
                if(kind==0 && away.dot(dir)<.54)continue;
                if(!foe.hurt(level.damageSources().playerAttack(p),kind==0?12:5))continue;
                if(kind==0)foe.igniteForSeconds(5);
                if(kind==1){foe.push(away.x*1.6,.46,away.z*1.6);foe.hurtMarked=true;}
                if(kind==3) {
                    foe.addEffect(new MobEffectInstance(Bosses.ROOTED,55),p);
                    foe.addEffect(new MobEffectInstance(MobEffects.GLOWING,160),p);
                }
                world.sendParticles(particle,foe.getX(),foe.getY(.54),foe.getZ(),28,.48,.83,.48,.1);
            }
            if(kind==1)p.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE,100,1));
            if(kind==2)for(var ally:world.getPlayers(q->q.distanceToSqr(p)<=64 && !q.isSpectator() && (p==q||q.isAlliedTo(p)))){
                ally.removeEffect(MobEffects.POISON);ally.removeEffect(Bosses.FROSTBITE);
                ally.addEffect(new MobEffectInstance(MobEffects.REGENERATION,125,1));
                world.sendParticles(ParticleTypes.HEART,ally.getX(),ally.getY()+2,ally.getZ(),9,.5,.4,.5,0);
            }
            for(int i=0;i<40;i++){
                double a=i*Math.PI/20;
                Vec3 v=kind==0?dir.yRot((i-20)*.05f):new Vec3(Math.cos(a),0,Math.sin(a));
                Vec3 at=p.position().add(v.scale(kind==2?2:range*.76)).add(0,.26+.14*(i%6),0);
                world.sendParticles(particle,at.x,at.y,at.z,4,.32,.36,.3,.03);
            }
            level.playSound(null,p.blockPosition(),Sentinel.cue(kind,true),SoundSource.PLAYERS,1.5f,1.16f);
            p.getCooldowns().addCooldown(this,new int[]{140,320,440,260}[kind]);
        }
        return InteractionResultHolder.sidedSuccess(p.getItemInHand(hand),level.isClientSide);
    }
}
