package io.github.n1ming.iceworld.armory;

import io.github.n1ming.iceworld.boss.Bosses;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.item.*;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import java.util.*;

import static io.github.n1ming.iceworld.armory.Armory.ForgeSet;
import static io.github.n1ming.iceworld.armory.Flash.Kind;

/** Each relic has a melee profile and a separate right-click technique. No block explosions. */
final class Relic extends SwordItem {
    enum Spec {
        EMBER_RAPIER(ForgeSet.EMBER,Kind.RAPIER,3,-1.7f,4,SoundEvents.BLAZE_SHOOT),
        MAGMA_AXE(ForgeSet.EMBER,Kind.MAGMA,7,-3.15f,9,SoundEvents.GENERIC_EXPLODE.value()),
        SOLAR_DISC(ForgeSet.EMBER,Kind.DISC,3,-2.25f,8,SoundEvents.BEACON_ACTIVATE),
        PHOENIX_ROD(ForgeSet.EMBER,Kind.PHOENIX,1,-2.65f,22,SoundEvents.TOTEM_USE),
        FLARE_LANCE(ForgeSet.EMBER,Kind.LANCE,5,-2.8f,7,SoundEvents.FIREWORK_ROCKET_BLAST),
        MOON_SCYTHE(ForgeSet.LUNAR,Kind.MOON,5,-2.7f,10,SoundEvents.PLAYER_ATTACK_SWEEP),
        GRAVITON_MACE(ForgeSet.LUNAR,Kind.TIDE,6,-3f,10,SoundEvents.CONDUIT_ACTIVATE),
        ECLIPSE_DAGGER(ForgeSet.LUNAR,Kind.ECLIPSE,2,-1.4f,16,SoundEvents.ENDERMAN_TELEPORT),
        WINTER_CHIME(ForgeSet.LUNAR,Kind.CHIME,1,-2.3f,12,SoundEvents.BELL_BLOCK),
        ARC_WAND(ForgeSet.LUNAR,Kind.ARC,2,-2.5f,6,SoundEvents.TRIDENT_THUNDER.value());

        final ForgeSet set;
        final Kind kind;
        final int power,seconds;
        final float speed;
        final SoundEvent sound;
        Spec(ForgeSet set,Kind kind,int power,float speed,int seconds,SoundEvent sound) {
            this.set=set;this.kind=kind;this.power=power;this.speed=speed;this.seconds=seconds;this.sound=sound;
        }
    }
    final Spec spec;
    Relic(Spec spec) {
        super(Tiers.DIAMOND,new Properties().attributes(createAttributes(Tiers.DIAMOND,spec.power,spec.speed)).rarity(Rarity.RARE).durability(1510));
        this.spec=spec;
    }
    @Override public boolean isValidRepairItem(ItemStack stack,ItemStack item){return item.is(spec.set.reagent.get());}
    @Override public void appendHoverText(ItemStack stack,net.minecraft.world.item.Item.TooltipContext level,List<Component> lines,TooltipFlag flag){Arms.hint(this,lines);}

    @Override public InteractionResultHolder<ItemStack> use(Level level,Player p,InteractionHand hand) {
        if (level instanceof ServerLevel world) {
            switch (spec.kind) {
                case LANCE, ARC -> shoot(world,p);
                case PHOENIX -> {
                    p.clearFire();
                    p.heal(7);
                    p.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE,120));
                    Flash.cast(p,spec.kind);
                }
                case ECLIPSE -> {
                    p.addEffect(new MobEffectInstance(MobEffects.INVISIBILITY,100,0,false,false));
                    p.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED,100,2));
                    Flash.cast(p,spec.kind);
                }
                default -> pulse(world,p);
            }
            Arms.pay(p,hand,spec.seconds*20,4,spec.sound,spec.kind==Kind.TIDE?.67f:1.25f);
        }
        return InteractionResultHolder.sidedSuccess(p.getItemInHand(hand),level.isClientSide);
    }

    private static List<LivingEntity> nearby(ServerLevel level, Player p, Vec3 origin, double range) {
        return level.getEntitiesOfClass(LivingEntity.class,new AABB(origin,origin).inflate(range),e->
            Arms.foe(p,e) && e.getBoundingBox().distanceToSqr(origin)<=range*range && p.hasLineOfSight(e));
    }
    private static Vec3 horizontal(Player p){return Vec3.directionFromRotation(0,p.getYRot());}

    static void cleave(ServerLevel level,Player p,InteractionHand hand,boolean blade) {
        Vec3 center=p.position(), aim=horizontal(p);
        for (LivingEntity e:nearby(level,p,center,blade?7:5)) {
            Vec3 offset=e.position().subtract(center).multiply(1,0,1);
            if (aim.dot(offset.normalize())<(blade?.26:.72)) continue;
            if(!e.hurt(level.damageSources().playerAttack(p),blade?10:8)) continue;
            if (blade) e.addEffect(new MobEffectInstance(Bosses.FROSTBITE,80),p);
            else e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN,50,3),p);
        }
        Flash.cast(p,blade?Kind.GLACIER:Kind.FANG);
        Arms.pay(p,hand,blade?100:120,3,blade?SoundEvents.GLASS_BREAK:SoundEvents.AMETHYST_CLUSTER_BREAK,blade?.8f:.6f);
    }

    private void pulse(ServerLevel level,Player p) {
        Vec3 center=p.position(), aim=horizontal(p);
        double range=switch(spec.kind){case RAPIER,TIDE->8;case DISC->7;case CHIME->6;default->5;};
        float damage=switch(spec.kind){case RAPIER->9;case MAGMA->8;case DISC,MOON->6;case CHIME->2;default->3;};
        int drained=0;
        for (LivingEntity e:nearby(level,p,center,range)) {
            Vec3 offset=e.position().subtract(center).multiply(1,0,1);
            double facing=aim.dot(offset.normalize());
            if (spec.kind==Kind.MOON && facing<0) continue;
            if (spec.kind==Kind.RAPIER && (facing<0 || offset.cross(aim).length()>e.getBbWidth()*.5+.8
                    || e.getBoundingBox().maxY<center.y || e.getBoundingBox().minY>center.y+2.5)) continue;
            if (!e.hurt(level.damageSources().playerAttack(p),damage)) continue;
            switch (spec.kind) {
                case RAPIER -> e.igniteForSeconds(5);
                case MAGMA -> {e.push(0,.8,0);e.hurtMarked=true;}
                case DISC -> {
                    e.addEffect(new MobEffectInstance(MobEffects.GLOWING,100),p);
                    e.addEffect(new MobEffectInstance(MobEffects.WEAKNESS,100,1),p);
                }
                case MOON -> drained++;
                case TIDE -> {
                    Vec3 pull=offset.normalize().scale(-Math.min(1.45,offset.length()*.24));
                    e.push(pull.x,.21,pull.z); e.hurtMarked=true;
                }
                case CHIME -> e.addEffect(new MobEffectInstance(Bosses.ROOTED,50),p);
                default -> {}
            }
        }
        if (drained>0) p.heal(Math.min(6,drained*2));
        Flash.cast(p,spec.kind);
    }
    private static boolean clear(ServerLevel world,Player p,Vec3 start,Vec3 end) {
        return world.clip(new ClipContext(start,end,ClipContext.Block.COLLIDER,ClipContext.Fluid.NONE,p)).getType()==HitResult.Type.MISS;
    }
    private void shoot(ServerLevel world,Player p) {
        Vec3 start=p.getEyePosition(),far=start.add(p.getLookAngle().scale(24));
        Vec3 end=world.clip(new ClipContext(start,far,ClipContext.Block.COLLIDER,ClipContext.Fluid.NONE,p)).getLocation();
        var hit=ProjectileUtil.getEntityHitResult(world,p,start,end,new AABB(start,end).inflate(1),e->Arms.foe(p,e));
        if (hit!=null) end=hit.getLocation();
        Flash.cast(p,spec.kind,start,end);
        var source=world.damageSources().thrown(p,p);
        if (spec.kind==Kind.LANCE) {
            Vec3 core=end.subtract(p.getLookAngle().scale(.08));
            for (LivingEntity e:nearby(world,p,core,3.5)) {
                if (clear(world,p,core,e.getBoundingBox().getCenter()) && e.hurt(source,10)) e.igniteForSeconds(3);
            }
        } else if (hit!=null && hit.getEntity() instanceof LivingEntity target) {
            Set<LivingEntity> visited=new HashSet<>();
            for(int hop=0;hop<5 && target!=null;hop++) {
                visited.add(target);
                if (!target.hurt(source,10-hop)) break;
                Vec3 pivot=end;
                target=nearby(world,p,pivot,6).stream().filter(e->!visited.contains(e) && clear(world,p,pivot,e.getBoundingBox().getCenter()))
                    .min(Comparator.comparingDouble(e->e.getBoundingBox().distanceToSqr(pivot))).orElse(null);
                if (target!=null && hop<4) {
                    end=target.getBoundingBox().clip(pivot,target.getBoundingBox().getCenter()).orElse(target.getBoundingBox().getCenter());
                    Flash.cast(p,spec.kind,pivot,end);
                }
            }
        }
    }
}
