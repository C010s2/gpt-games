package io.github.n1ming.iceworld.armory;

import com.google.common.collect.ImmutableMultimap;
import com.google.common.collect.Multimap;
import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.item.*;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.ForgeMod;

import java.util.List;
import java.util.UUID;

import static io.github.n1ming.iceworld.armory.Armory.ForgeSet;

final class Arms {
    private Arms() {}

    static void hint(Item item,List<Component> lines) {
        lines.add(Component.translatable(item.getDescriptionId()+".info").withStyle(ChatFormatting.AQUA));
    }

    static void pay(Player player, InteractionHand hand, int cooldown, int wear, SoundEvent sound, float pitch) {
        ItemStack stack=player.getItemInHand(hand);
        player.getCooldowns().addCooldown(stack.getItem(), cooldown);
        player.level().playSound(null,player.blockPosition(),sound,SoundSource.PLAYERS,1.1f,pitch);
        stack.hurtAndBreak(wear,player,p -> p.broadcastBreakEvent(hand));
    }

    static boolean foe(Player user,Entity e) {
        return e instanceof Enemy && e instanceof LivingEntity && e.isAlive() && !e.isAlliedTo(user) && user.canAttack((LivingEntity)e);
    }

    /** Area abilities never damage allies, pets or blocks. Use the closest point on large hitboxes. */
    private static void strike(ServerLevel level,Player player,boolean quake) {
        double radius=quake ? 5 : 8;
        Vec3 center=player.position();
        Vec3 ahead=Vec3.directionFromRotation(0,player.getYRot());
        for (LivingEntity target : level.getEntitiesOfClass(LivingEntity.class, player.getBoundingBox().inflate(radius,3,radius),
                e -> foe(player,e))) {
            if (target.getBoundingBox().distanceToSqr(center)>radius*radius || !player.hasLineOfSight(target)) continue;
            Vec3 direction=target.position().subtract(center).multiply(1,0,1).normalize();
            if (!quake && ahead.dot(direction)<.5) continue;
            if (!target.hurt(level.damageSources().playerAttack(player),quake ? 7 : 6)) continue;
            if (quake) {
                target.knockback(.95,-direction.x,-direction.z);
            } else {
                target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN,60,1),player);
                target.addEffect(new MobEffectInstance(MobEffects.WEAKNESS,60,0),player);
            }
        }
        Flash.cast(player,quake?Flash.Kind.QUAKE:Flash.Kind.AURORA);
        int points=quake ? 36 : 22;
        for (int i=0;i<points;i++) {
            double angle=quake ? 2*Math.PI*i/points : Math.PI/3*(2.0*i/(points-1)-1);
            Vec3 dir=ahead.yRot((float)angle);
            for (double r=radius*.5;r<=radius;r+=radius*.5) {
                Vec3 at=center.add(dir.scale(r));
                level.sendParticles(quake ? ParticleTypes.CLOUD : ParticleTypes.SNOWFLAKE,
                        at.x,at.y+(quake ? .15 : 1),at.z,2,.08,.15,.08,.035);
            }
        }
    }

    static final class Maul extends PickaxeItem {
        Maul(){super(Tiers.DIAMOND,6,-3.15f,new Properties().durability(1270).rarity(Rarity.UNCOMMON));}
        @Override public InteractionResultHolder<ItemStack> use(Level level,Player player,InteractionHand hand) {
            if (level instanceof ServerLevel server) {
                strike(server,player,true);
                pay(player,hand,160,6,SoundEvents.WARDEN_ATTACK_IMPACT,.75f);
            }
            return InteractionResultHolder.sidedSuccess(player.getItemInHand(hand),level.isClientSide);
        }
        @Override public boolean isValidRepairItem(ItemStack item,ItemStack ingredient){return ingredient.is(ForgeSet.CRAG.reagent.get());}
        @Override public void appendHoverText(ItemStack stack, Level level,List<Component> lines,TooltipFlag flag){hint(this,lines);}
    }

    static final class Cleaver extends AxeItem {
        Cleaver(){super(Tiers.IRON,6.5f,-3f,new Properties().durability(845).rarity(Rarity.UNCOMMON));}
        @Override public InteractionResultHolder<ItemStack> use(Level level,Player player,InteractionHand hand) {
            if (level instanceof ServerLevel server) Relic.cleave(server,player,hand,false);
            return InteractionResultHolder.sidedSuccess(player.getItemInHand(hand),level.isClientSide);
        }
        @Override public boolean hurtEnemy(ItemStack stack,LivingEntity target,LivingEntity owner) {
            if (owner.level() instanceof ServerLevel level) {
                target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN,60,1),owner);
                level.sendParticles(ParticleTypes.SNOWFLAKE,target.getX(),target.getY(.4),target.getZ(),11,.3,.25,.3,.03);
            }
            return super.hurtEnemy(stack,target,owner);
        }
        @Override public boolean isValidRepairItem(ItemStack item,ItemStack ingredient){return ingredient.is(ForgeSet.CRAG.reagent.get());}
        @Override public void appendHoverText(ItemStack stack, Level level,List<Component> lines,TooltipFlag flag){hint(this,lines);}
    }

    static final class Saber extends SwordItem {
        Saber(){super(Tiers.DIAMOND,3,-1.85f,new Properties().durability(1450).rarity(Rarity.RARE));}
        @Override public InteractionResultHolder<ItemStack> use(Level level,Player player,InteractionHand hand) {
            if (level instanceof ServerLevel server) {
                Vec3 dir=Vec3.directionFromRotation(0,player.getYRot()).scale(1.32);
                player.setDeltaMovement(dir.x,Math.max(player.getDeltaMovement().y,.09),dir.z);
                player.hurtMarked=true;
                server.sendParticles(ParticleTypes.WAX_ON,player.getX(),player.getY(.5),player.getZ(),30,.36,.45,.36,.1);
                Flash.cast(player,Flash.Kind.DAWN);
                pay(player,hand,100,3,SoundEvents.PLAYER_ATTACK_SWEEP,1.5f);
            }
            return InteractionResultHolder.sidedSuccess(player.getItemInHand(hand),level.isClientSide);
        }
        @Override public boolean isValidRepairItem(ItemStack item,ItemStack ingredient){return ingredient.is(ForgeSet.SUNSTEEL.reagent.get());}
        @Override public void appendHoverText(ItemStack stack, Level level,List<Component> lines,TooltipFlag flag){hint(this,lines);}
    }

    static final class Glaive extends SwordItem {
        private static final UUID REACH_ID = UUID.fromString("3603ebc8-e6d6-49c6-a496-0015c515f994");
        private Multimap<Attribute,AttributeModifier> modifiers;
        Glaive(){
            super(Tiers.DIAMOND,5,-2.85f,new Properties().durability(1690).rarity(Rarity.RARE));
        }
        @Override public Multimap<Attribute,AttributeModifier> getAttributeModifiers(EquipmentSlot slot, ItemStack stack) {
            if (slot!=EquipmentSlot.MAINHAND || !ForgeMod.ENTITY_REACH.isPresent())
                return super.getAttributeModifiers(slot,stack);
            if (modifiers==null) modifiers=ImmutableMultimap.<Attribute,AttributeModifier>builder()
                    .putAll(super.getDefaultAttributeModifiers(EquipmentSlot.MAINHAND))
                    .put(ForgeMod.ENTITY_REACH.get(),new AttributeModifier(REACH_ID,"Glaive reach",1.5,AttributeModifier.Operation.ADDITION))
                    .build();
            return modifiers;
        }
        @Override public InteractionResultHolder<ItemStack> use(Level level,Player player,InteractionHand hand) {
            if (level instanceof ServerLevel server) {
                strike(server,player,false);
                pay(player,hand,140,4,SoundEvents.AMETHYST_BLOCK_RESONATE,.8f);
            }
            return InteractionResultHolder.sidedSuccess(player.getItemInHand(hand),level.isClientSide);
        }
        @Override public boolean isValidRepairItem(ItemStack item,ItemStack ingredient){return ingredient.is(ForgeSet.BOREAL.reagent.get());}
        @Override public void appendHoverText(ItemStack stack, Level level,List<Component> lines,TooltipFlag flag){hint(this,lines);}
    }

    static final class Staff extends Item {
        final ForgeSet set;
        Staff(ForgeSet set){super(new Properties().durability(set==ForgeSet.BOREAL ? 285 : 488).rarity(Rarity.RARE)); this.set=set;}
        @Override public InteractionResultHolder<ItemStack> use(Level level,Player player,InteractionHand hand) {
            if (level instanceof ServerLevel server) {
                if (set==ForgeSet.SUNSTEEL) {
                    ray(server,player);
                    pay(player,hand,40,1,SoundEvents.BLAZE_SHOOT,1.64f);
                } else {
                    var delta=player.getDeltaMovement();
                    player.setDeltaMovement(delta.x,1.26,delta.z);
                    player.hurtMarked=true;
                    player.fallDistance=0;
                    player.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING,140));
                    server.sendParticles(ParticleTypes.CLOUD,player.getX(),player.getY()+.1,player.getZ(),46,.45,.1,.45,.16);
                    Flash.cast(player,Flash.Kind.CLOUD);
                    pay(player,hand,280,1,SoundEvents.PHANTOM_FLAP,1.6f);
                }
            }
            return InteractionResultHolder.sidedSuccess(player.getItemInHand(hand),level.isClientSide);
        }
        private static void ray(ServerLevel level,Player player) {
            Vec3 start=player.getEyePosition();
            Vec3 far=start.add(player.getLookAngle().scale(22));
            Vec3 end=level.clip(new ClipContext(start,far,ClipContext.Block.COLLIDER,ClipContext.Fluid.NONE,player)).getLocation();
            var hit=ProjectileUtil.getEntityHitResult(level, player,start,end,
                    player.getBoundingBox().expandTowards(end.subtract(start)).inflate(.8),e -> foe(player,e));
            if (hit!=null && hit.getEntity() instanceof LivingEntity target) {
                end=hit.getLocation();
                // Thrown damage keeps the goddess's projectile ward intact.
                if (target.hurt(level.damageSources().thrown(player,player),8f))
                    target.addEffect(new MobEffectInstance(MobEffects.GLOWING,100),player);
            }
            Flash.cast(player,Flash.Kind.SUN,start,end);
            Vec3 delta=end.subtract(start);
            int count=(int)Math.ceil(delta.length()*2);
            for (int i=1;i<=count;i++) {
                Vec3 p=start.add(delta.scale((double)i/count));
                level.sendParticles(ParticleTypes.WAX_ON,p.x,p.y,p.z,2,.04,.04,.04,.014);
            }
            level.sendParticles(ParticleTypes.FLAME,end.x,end.y,end.z,7,.08,.08,.08,.024);
        }
        @Override public int getEnchantmentValue(){return 15;}
        @Override public boolean isValidRepairItem(ItemStack item,ItemStack ingredient){return ingredient.is(set.reagent.get());}
        @Override public void appendHoverText(ItemStack stack, Level level,List<Component> lines,TooltipFlag flag){hint(this,lines);}
    }
}
