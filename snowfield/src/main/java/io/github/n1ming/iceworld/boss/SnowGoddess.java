package io.github.n1ming.iceworld.boss;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import net.minecraft.server.level.ServerPlayer;
import io.github.n1ming.iceworld.boss.DivineCast.Spell;

public final class SnowGoddess extends IceBoss {
    public static final int TRANSITION_TICKS = 220;
    private static final EntityDataAccessor<Integer> STAGE =
            SynchedEntityData.defineId(SnowGoddess.class, EntityDataSerializers.INT);

    private static final EntityDataAccessor<CompoundTag> PLAN =
            SynchedEntityData.defineId(SnowGoddess.class, EntityDataSerializers.COMPOUND_TAG);
    private static final EntityDataAccessor<Integer> CLOCK =
            SynchedEntityData.defineId(SnowGoddess.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> STAFF =
            SynchedEntityData.defineId(SnowGoddess.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> NIGHTFALL =
            SynchedEntityData.defineId(SnowGoddess.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Integer> SHIELD_FLASH =
            SynchedEntityData.defineId(SnowGoddess.class, EntityDataSerializers.INT);
    private static final int[] DIVINE_ORDER={15,14,17,16,0,2,4,15,1,7,17,3,14,5,6,16,8,9};
    private static final int[] DARK_ORDER={12,17,15,10,14,11,16,13,4,17,8,2,6,15,9,5,14,7,1,3,0};
    private DivineCast casting;
    private int rotation;

    private final Set<UUID> struck=new HashSet<>();
    private double hoverBase = Double.NaN;
    private int cooldown = 10;
    private LivingEntity staffTarget;
    public void focusStaff(LivingEntity target){
        if(divine()||transforming()||inArrival()||!isAlive()||level().isClientSide)return;
        staffTarget=target;
        pose(CAST);
        entityData.set(STAFF,0);
        playSound(SoundEvents.AMETHYST_CLUSTER_HIT,1.9f,1.6f);
    }
    private boolean guardThreshold;

    public SnowGoddess(EntityType<? extends SnowGoddess> type, Level level) {
        super(type, level, 350, false);
        setNoGravity(true);
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        entityData.define(STAGE, 0);
        entityData.define(PLAN, new CompoundTag());
        entityData.define(CLOCK, 0);
        entityData.define(SHIELD_FLASH, 0);
        entityData.define(STAFF,-1);
        entityData.define(NIGHTFALL,false);
    }

    public int staffTicks(){return entityData.get(STAFF);}
    public boolean shielded(){
        return isAlive() && casting!=null && casting.spell()==Spell.AEGIS && spellTicks()<casting.windup();
    }
    public int shieldFlash(){return entityData.get(SHIELD_FLASH);}
    public boolean eclipse(){return divine() && (entityData.get(NIGHTFALL) || getHealth()<=getMaxHealth()*.25f);}
    public float transitionProgress(){return entityData.get(STAGE)/(float)TRANSITION_TICKS;}
    public int spellCount(){return Spell.count();}
    public DivineCast currentCast(){return casting;}
    public int spellTicks(){return entityData.get(CLOCK);}
    public int spellIndex(){return isAlive() && casting!=null && spellTicks()<casting.windup()?casting.spell().ordinal():-1;}
    public float castProgress(){return spellIndex()<0?0:spellTicks()/(float)casting.windup();}

    public float ascension() {
        float t = entityData.get(STAGE) / (float) TRANSITION_TICKS;
        return t * t * (3 - 2 * t);
    }

    public boolean transforming() {
        return entityData.get(STAGE) > 0 && !divine();
    }

    public boolean divine() {
        return entityData.get(STAGE) >= TRANSITION_TICKS;
    }

    @Override
    public EntityDimensions getDimensions(Pose pose) {
        return EntityDimensions.scalable(.65f,1.95f);
    }

    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> key) {
        super.onSyncedDataUpdated(key);
        if (PLAN.equals(key)) casting=DivineCast.decode(entityData.get(PLAN));
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("Ascension", entityData.get(STAGE));
        tag.putInt("AscensionDuration", TRANSITION_TICKS);
        tag.putInt("RotationIndex",rotation);
        tag.putBoolean("Midnight",eclipse());
        if (Double.isFinite(hoverBase)) tag.putDouble("HoverBase", hoverBase);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        // Before 1.4, vanilla NBT persisted the previous 580 HP base and a 120-tick clock.
        // Retain the health fraction, custom attribute modifiers and the exact stage boundary.
        boolean legacy=!tag.contains("AscensionDuration");
        var maxHp=getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH);
        if(legacy && maxHp!=null && maxHp.getBaseValue()==580.0) {
            float fraction=getHealth()/getMaxHealth();
            maxHp.setBaseValue(920.0);
            setHealth(fraction*getMaxHealth());
        }
        int previous=legacy ? 120 : Math.max(1,tag.getInt("AscensionDuration"));
        int saved=Mth.clamp(tag.getInt("Ascension"),0,previous);
        int progress=saved==0 ? 0 : saved==previous ? TRANSITION_TICKS
                : Mth.clamp((int)Math.round(saved*(double)TRANSITION_TICKS/previous),1,TRANSITION_TICKS-1);
        entityData.set(STAGE,progress);
        // Always restart with a fresh warning after a re-load.
        rotation=tag.getInt("RotationIndex");
        entityData.set(NIGHTFALL,tag.getBoolean("Midnight"));
        entityData.set(PLAN,new CompoundTag());
        entityData.set(CLOCK,0);
        if (tag.contains("HoverBase")) hoverBase = tag.getDouble("HoverBase");
        if (transforming()) pose(ASCEND);
        setNoGravity(true);
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    public boolean isInvulnerableTo(DamageSource source) {
        if (source.is(DamageTypes.GENERIC_KILL)) return super.isInvulnerableTo(source);
        if (transforming() || shielded()) return true;
        if (!divine() && (source.is(DamageTypeTags.IS_PROJECTILE)
                || source.getDirectEntity() instanceof Projectile)) return true;
        return super.isInvulnerableTo(source);
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (shielded() && !source.is(DamageTypes.GENERIC_KILL)) {
            if(!level().isClientSide && shieldFlash()<5) {
                entityData.set(SHIELD_FLASH,7);
                playSound(SoundEvents.AMETHYST_BLOCK_HIT,2.1f,1.15f+random.nextFloat()*.46f);
                Vec3 attacker=source.getSourcePosition();
                Vec3 mid=position().add(0,.96,0);
                Vec3 point=attacker==null?mid:mid.add(attacker.subtract(mid).normalize().scale(1.18));
                serverLevel().sendParticles(ParticleTypes.ELECTRIC_SPARK,point.x,point.y,point.z,14,.13,.13,.13,.08);
            }
            return false;
        }
        if (isInvulnerableTo(source)) return false;
        if (divine() && source.getEntity() instanceof ServerPlayer attacker && vulnerable(attacker)
                && !source.is(DamageTypes.GENERIC_KILL) && hallCenter()!=null) {
            Vec3 delta=attacker.position().subtract(hallCenter());
            if(delta.horizontalDistanceSqr()>42*42 || Math.abs(delta.y)>12) {
                attacker.displayClientMessage(Component.translatable("msg.ice_world.outside_dome"),true);
                return false;
            }
        }
        guardThreshold = !divine() && !source.is(DamageTypes.GENERIC_KILL);
        try {
            return super.hurt(source, amount);
        } finally {
            guardThreshold = false;
            checkPhase();
        }
    }

    @Override
    public void setHealth(float value) {
        // Clamp the final, post-armor health only during phase-one damage.
        // Even a lethal crit cannot skip the transformation, while NBT still loads freely.
        super.setHealth(guardThreshold ? Math.max(value, getMaxHealth() / 2) : value);
    }

    private void checkPhase() {
        if (level().isClientSide || !isAlive() || divine() || transforming()
                || getHealth() > getMaxHealth() / 2) return;
        pose(ASCEND);
        entityData.set(STAGE, 1);
        entityData.set(STAFF,-1);
        staffTarget=null;
        calmArena();
        for (var orb : level().getEntitiesOfClass(FrostOrb.class,getBoundingBox().inflate(108),
                ball->ball.getOwner()==this))orb.discard();
        // Send a single gentle ripple through the melee group when the shell closes.
        for (var player : nearby(position(), 8, 6)) {
            Vec3 out = player.position().subtract(position()).multiply(1, 0, 1).normalize();
            player.push(out.x * .33, .12, out.z * .33);
            player.hurtMarked = true;
        }
        getNavigation().stop();
        setDeltaMovement(Vec3.ZERO);
        playSound(SoundEvents.BEACON_ACTIVATE, 4, 0.6f);
    }

    private void calmArena(){
        Vec3 center=hallCenter();
        for(var p:nearby(center==null?position():center,52,16)){
            p.removeEffect(Bosses.FROSTBITE.get());
            p.removeEffect(Bosses.ROOTED.get());
        }
    }
    @Override
    protected void tickDeath(){
        if(!level().isClientSide && departureTicks()==0){
            calmArena();
            entityData.set(PLAN,new CompoundTag());
        }
        super.tickDeath();
    }

    @Override
    public void tick() {
        if (!level().isClientSide && isAlive()) {
            if(staffTicks()>=0){
                int frame=staffTicks()+1;
                entityData.set(STAFF,frame>13?-1:frame);
                if(frame==7 && staffTarget!=null && staffTarget.isAlive() && hasLineOfSight(staffTarget)){
                    swing(InteractionHand.MAIN_HAND);
                    FrostOrb.fire(this,staffTarget,false);
                    playSound(SoundEvents.SNOW_GOLEM_SHOOT,2.1f,1.4f);
                }
                if(frame>13){staffTarget=null;pose(IDLE);}
            }
            if(shieldFlash()>0)entityData.set(SHIELD_FLASH,shieldFlash()-1);
            checkPhase();
            if((transforming() || divine()) && isAddedToWorld())
                io.github.n1ming.iceworld.world.WinterThrone.get(serverLevel()).awaken(getUUID());
            if (transforming()) transform();
            else if (divine() && !inArrival()) {
                if(eclipse() && !entityData.get(NIGHTFALL)){
                    entityData.set(NIGHTFALL,true);
                    rotation=0;
                    addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE,100,0));
                    playSound(SoundEvents.WARDEN_SONIC_BOOM,3,.64f);
                    ring(position(),9,72,ParticleTypes.REVERSE_PORTAL);
                }
                if(casting!=null)tickSpell();
            }
        }
        super.tick();
    }

    private void transform() {
        setDeltaMovement(Vec3.ZERO);
        int frame = entityData.get(STAGE) + 1;
        Vec3 shrine=hallCenter();
        if (shrine!=null) {
            // Finish centering before the wings are fully open. The remaining-time
            // blend also resumes smoothly if the world is saved partway through.
            Vec3 destination=shrine.add(0,.48,0);
            Vec3 next=position().lerp(destination,Math.min(1,2.0/Math.max(1,96-frame)));
            setPos(next.x,next.y,next.z);
            hoverBase=destination.y;
        }
        entityData.set(STAGE, frame);
        if (frame % 5 == 0) {
            ring(position(), 1.9 + 6 * ascension(), 19, ParticleTypes.END_ROD);
            flurry(position(), 1.8, .16, 5);
        }
        // The ordinary 32-block particle cutoff hides the helix above the heads of ground observers.
        var observers = serverLevel().getPlayers(p -> p.distanceToSqr(this) < 80 * 80);
        for (int i = 0; i < 3; i++) {
            double a = frame * 0.16 + i * Math.PI * 2 / 3;
            double r = 1.89+.33*Math.sin(frame*.11);
            for (var observer : observers)
                serverLevel().sendParticles(observer, ParticleTypes.END_ROD, true, getX() + Math.cos(a) * r,
                        getY() + 1.4 + 3.3 * Math.pow(Math.sin(Math.PI*frame/TRANSITION_TICKS),2), getZ() + Math.sin(a) * r, 1, 0.18, 0.3, 0.18, 0.05);
        }
        if (frame % 20 == 0) playSound(SoundEvents.AMETHYST_BLOCK_CHIME, 4, 0.65f + ascension());
        if (divine()) {
            pose(IDLE);
            cooldown = 24;
            playSound(SoundEvents.TRIDENT_THUNDER, 3, 0.7f);
            ring(position(), 16, 54, ParticleTypes.CLOUD);
        }
    }

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        if (transforming()) return;
        LivingEntity target = getTarget();
        if (target != null && !target.isAlive()) target = null;
        if (target != null) face(target);
        if (!divine()) {
            glide(target,false);
            if (target != null && --cooldown <= 0 && hasLineOfSight(target)) {
                focusStaff(target);
                cooldown = 23;
            }
            return;
        }
        if(casting!=null || target==null) {
            if(casting==null){
                pose(IDLE);
                glide(null,true);
            }else if(target!=null && (casting.spell()==Spell.MIRRORS || casting.spell()==Spell.BLIZZARD
                    || casting.spell()==Spell.PILLARS || casting.spell()==Spell.COMETS)){
                // Her double strikes at the locked line while the real dancer slips to a flank.
                Vec3 tangent=target.position().subtract(position()).multiply(1,0,1).normalize();
                double stride=(casting.spell()==Spell.MIRRORS?.24:.105)*Math.cos(spellTicks()*.067);
                Vec3 travel=new Vec3(-tangent.z*stride,.028*Math.cos(spellTicks()*.161),tangent.x*stride);
                setDeltaMovement(level().noCollision(this,getBoundingBox().move(travel))?travel:Vec3.ZERO);
            }else setDeltaMovement(Vec3.ZERO);
        } else if (--cooldown <= 0) {
            int[] choices=eclipse()?DARK_ORDER:DIVINE_ORDER;
            int next=choices[Math.floorMod(rotation,choices.length)];
            if(invokeSpell(next,target))rotation++;
        } else glide(target,true);
    }

    // Curl around the target, reversing the orbit with a short sidestep. The last
    // portion of each turn leaves her within reach of a player wielding a sword.
    private void glide(LivingEntity target,boolean awakened){
        Vec3 floor=hallCenter();
        if (!Double.isFinite(hoverBase)) hoverBase=getY()+.58;
        if(floor!=null)hoverBase=floor.y+.56;
        else if(target!=null)hoverBase=target.getY()+.56;
        double dy=Mth.clamp((hoverBase+.18*Math.sin(tickCount*.15)-getY())*.32,-.27,.25);
        if(target==null){setDeltaMovement(0,dy,0);return;}
        Vec3 diff=target.position().subtract(position()).multiply(1,0,1);
        double d=diff.length(),beat=tickCount%72;
        double speed=awakened?(eclipse()?.61:.48):.285;
        double towards=Mth.clamp((d-2.05)*.19,-.17,speed);
        double sideways=(beat<12?.37:beat<48?.087:.019)*((tickCount/72)%2==0?1:-1);
        if(awakened)sideways*=1.48;
        Vec3 forward=diff.normalize();
        Vec3 move=forward.scale(towards).add(-forward.z*sideways,dy,forward.x*sideways);
        if(!level().noCollision(this,getBoundingBox().move(move)))move=new Vec3(0,dy,0);
        setDeltaMovement(move);
        if(beat<12 && beat%2==0 && move.horizontalDistanceSqr()>.04)
            serverLevel().sendParticles(ParticleTypes.SNOWFLAKE,getX(),getY()+.35,getZ(),7,.11,.25,.11,.024);
    }

    /** Coordinates lock at the start. Late observers receive the whole plan on tracking. */
    public boolean invokeSpell(int index, LivingEntity target) {
        if(level().isClientSide || !isAlive() || !divine() || casting!=null || inArrival()
                || index<0 || index>=spellCount() || target==null || target.level()!=level())return false;
        Vec3 floor=hallCenter();
        Vec3 origin=new Vec3(getX(),floor==null?target.getY():floor.y,getZ());
        var spell=Spell.at(index);
        var plan=DivineCast.plan(spell,origin,target.position(),nearby(origin,44,14).stream().limit(8)
                .map(ServerPlayer::position).toList(),eclipse(),floor==null?origin:floor);
        setDeltaMovement(Vec3.ZERO);
        struck.clear();
        entityData.set(CLOCK,0);
        entityData.set(PLAN,plan.encode());
        pose(switch(spell){
            case TEMPEST, AVALANCHE, TIDES -> SLAM;
            case NIGHT,ECLIPSE,GRAVITY,BLIZZARD -> ASCEND;
            case DANCE -> STRIKE;
            default -> CAST;
        });
        if(spell==Spell.AEGIS)
            addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE,plan.windup()+40,1,false,false,true));
        if(spell==Spell.HALO || spell==Spell.NIGHT)
            addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE,plan.windup(),0));
        if(spell==Spell.ECLIPSE)for(var player:nearby(origin,45,14)){
            player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED,55,1),this);
            player.displayClientMessage(Component.translatable("skill.ice_world.refuge"),true);
        }
        playSound(switch(spell){
            case LANCES, PINIONS, FISSURE, SPOKES -> SoundEvents.TRIDENT_THUNDER;
            case ECLIPSE, GRAVITY, NIGHT -> SoundEvents.WARDEN_SONIC_CHARGE;
            case COMETS,LATTICE,MIRRORS -> SoundEvents.EVOKER_PREPARE_SUMMON;
            case BLIZZARD -> SoundEvents.TRIDENT_RIPTIDE_2;
            case DANCE -> SoundEvents.TRIDENT_THROW;
            case AEGIS -> SoundEvents.BEACON_POWER_SELECT;
            default -> SoundEvents.BEACON_ACTIVATE;
        },3,.72f+.1f*(index%6));
        return true;
    }

    private void rush(DivineCast.Zone zone,int age){
        if(age< -6 || age>0)return;
        double u=(age+6)/6.;
        Vec3 goal=zone.from().lerp(zone.to(),u*u*(3-2*u)).add(0,.45+.31*Math.sin(Math.PI*u),0);
        Vec3 delta=goal.subtract(position());
        // Swept clearance also checks player-placed obstacles between the endpoints.
        if(level().noCollision(this,getBoundingBox().expandTowards(delta))){
            setPos(goal.x,goal.y,goal.z);
            setDeltaMovement(Vec3.ZERO);
            serverLevel().sendParticles(ParticleTypes.SNOWFLAKE,getX(),getY()+.6,getZ(),11,.19,.32,.19,.065);
        }
        if(age==-6)playSound(SoundEvents.PLAYER_ATTACK_SWEEP,2.3f,1.4f);
    }

    private void tickSpell(){
        int clock=spellTicks()+1;
        entityData.set(CLOCK,clock);
        int offset=clock-casting.windup();
        Spell spell=casting.spell();
        Vec3 source=casting.source();
        if(offset<0 && spell==Spell.GRAVITY && offset<=-12 && clock%3==0){
            Vec3 pit=casting.zones().get(0).from();
            for(var player:nearby(pit,17,12)){
                var pull=pit.subtract(player.position()).multiply(1,0,1).normalize().scale(.13);
                player.push(pull.x,0,pull.z);player.hurtMarked=true;
            }
        }
        if(offset==-8)playSound(SoundEvents.AMETHYST_BLOCK_CHIME,3,1.66f);
        if(spell==Spell.AEGIS){
            if(clock<casting.windup() && clock%10==0){
                // Six fixed pulses. Extra hits cannot be farmed for more healing.
                heal(6f);
                playSound(SoundEvents.AMETHYST_BLOCK_CHIME,1.65f,.8f+clock*.012f);
                serverLevel().sendParticles(ParticleTypes.HAPPY_VILLAGER,getX(),getY()+1,getZ(),7,.48,.5,.48,.01);
            }
            if(clock==casting.windup()){
                playSound(SoundEvents.GLASS_BREAK,2.1f,.82f);
                ring(position(),1.58,32,ParticleTypes.ELECTRIC_SPARK);
            }
        }
        if(spell==Spell.BLIZZARD && clock<casting.windup() && clock%8==0)
            playSound(SoundEvents.AMETHYST_BLOCK_CHIME,2,.57f+clock*.025f);
        boolean pulse=false;
        for(var zone:casting.zones()) {
            if(spell==Spell.DANCE)rush(zone,offset-zone.delay());
            if(zone.delay()!=offset || zone.refuge())continue;
            if(!pulse) {
                // A volley can strike each target at most once. Separate volleys can hit again.
                if(spell==Spell.BLIZZARD || spell==Spell.MIRRORS || spell==Spell.DANCE)struck.clear();
                swing(InteractionHand.MAIN_HAND);
                playSound(switch(spell){
                    case GRAVITY, NIGHT, ECLIPSE -> SoundEvents.WARDEN_SONIC_BOOM;
                    case COMETS, TEMPEST, AVALANCHE -> SoundEvents.GENERIC_EXPLODE;
                    case PINIONS, LANCES, LATTICE, SPOKES -> SoundEvents.TRIDENT_RETURN;
                    default -> SoundEvents.GLASS_BREAK;
                },3,.66f+offset*.023f);
                pulse=true;
            }
            Vec3 arena=hallCenter();
            for(var player:nearby(arena==null?source:arena,46,14)){
                if(struck.contains(player.getUUID()) || !zone.covers(player.position()))continue;
                if(spell==Spell.AVALANCHE && player.getY()-source.y>.72)continue;
                if(spell==Spell.ECLIPSE && casting.zones().stream().anyMatch(z->z.refuge()&&z.covers(player.position()))){
                    player.addEffect(new MobEffectInstance(MobEffects.REGENERATION,75,0),this);
                    player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE,95,0),this);
                } else impact(spell,player);
                struck.add(player.getUUID());
            }
        }
        if(clock>=casting.duration()){
            entityData.set(PLAN,new CompoundTag());
            cooldown=spell==Spell.AEGIS?22:eclipse()?11:17;
            pose(IDLE);
        }
    }

    private void impact(Spell spell,ServerPlayer player){
        double knock=switch(spell){
            case TEMPEST -> 1.3;
            case AVALANCHE,PINIONS -> .84;
            case GRAVITY,HALO -> -.68;
            default -> .23;
        };
        double rise=switch(spell){
            case PILLARS,FISSURE -> .58;
            case AVALANCHE,COMETS -> .42;
            default -> .19;
        };
        if(!hit(player,spell.damage,spell==Spell.ECLIPSE?75:45,knock,rise))return;
        var effect=switch(spell){
            case PILLARS,LATTICE -> new MobEffectInstance(Bosses.ROOTED.get(),12);
            case COMETS,HALO -> new MobEffectInstance(MobEffects.DIG_SLOWDOWN,67,1);
            case FISSURE,GRAVITY -> new MobEffectInstance(MobEffects.LEVITATION,14,1);
            case PINIONS,LANCES -> new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN,45,1);
            case BLIZZARD -> new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN,15,0);
            case MIRRORS -> new MobEffectInstance(MobEffects.WEAKNESS,42,0);
            case DANCE -> new MobEffectInstance(MobEffects.DIG_SLOWDOWN,36,0);
            case ECLIPSE,NIGHT -> new MobEffectInstance(MobEffects.DARKNESS,57,0);
            default -> new MobEffectInstance(MobEffects.WEAKNESS,70,0);
        };
        player.addEffect(effect,this);
        if(spell==Spell.NIGHT || spell==Spell.TIDES)addEffect(new MobEffectInstance(MobEffects.ABSORPTION,84,1));
    }

    @Override protected SoundEvent getHurtSound(DamageSource source) { return SoundEvents.AMETHYST_CLUSTER_BREAK; }
    @Override protected SoundEvent getDeathSound() { return SoundEvents.BEACON_DEACTIVATE; }
}
