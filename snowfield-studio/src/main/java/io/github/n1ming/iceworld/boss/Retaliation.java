package io.github.n1ming.iceworld.boss;

import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.phys.Vec3;

import java.util.*;

/** Higher priority than passive player acquisition. Never recruits other bosses or nearby animals. */
final class Retaliation extends Goal {
    private static final int MEMORY = 20 * 20;
    private final IceBoss boss;
    // Keep UUIDs, not strong references to entities that can be unloaded or change dimension.
    private final LinkedHashMap<UUID,Long> attackers = new LinkedHashMap<>();
    private LivingEntity selected;
    private int unseen;

    Retaliation(IceBoss boss) {
        this.boss=boss;
        setFlags(EnumSet.of(Flag.TARGET));
    }

    private boolean eligible(LivingEntity foe) {
        if(foe==boss || foe.level()!=boss.level() || !foe.isAlive() || foe.isRemoved()
                || foe.isSpectator() || foe.isInvulnerable() || boss.isAlliedTo(foe) || !boss.canAttack(foe))return false;
        if(foe instanceof Player p && !IceBoss.vulnerable(p))return false;
        // A hit at the far side of a hall must not send its owner outside the arena.
        Vec3 home=boss.hallCenter();
        if(home!=null && foe.position().subtract(home).horizontalDistanceSqr()>60*60)return false;
        return boss.distanceToSqr(foe)<=64*64;
    }

    void remember(DamageSource source) {
        if(boss.level().isClientSide || !boss.isAlive() || boss.inArrival() || boss.isNoAi())return;
        Entity attacker=source.getEntity();
        if(!(attacker instanceof LivingEntity)){
            Entity direct=source.getDirectEntity();
            attacker=direct instanceof Projectile projectile ? projectile.getOwner() : direct;
        }
        if(!(attacker instanceof LivingEntity foe) || !eligible(foe))return;
        attackers.remove(foe.getUUID());
        attackers.put(foe.getUUID(),boss.level().getGameTime()+MEMORY);
        if(attackers.size()>16)attackers.pollFirstEntry();
        if(foe==selected)unseen=0;
    }

    boolean combatant(LivingEntity foe) {
        if(foe instanceof Player player)return IceBoss.vulnerable(player) && !boss.isAlliedTo(player);
        Long until=attackers.get(foe.getUUID());
        return until!=null && until>=boss.level().getGameTime() && eligible(foe);
    }

    // An area effect can still hit the original aggressor if somebody else draws aggro during the windup.
    List<LivingEntity> nearby(Vec3 center,double radius,double height) {
        var world=boss.serverLevel();
        var targets=new ArrayList<LivingEntity>();
        for(var player:world.players()) {
            if(combatant(player) && inside(player,center,radius,height))targets.add(player);
        }
        for(UUID id:attackers.keySet()) {
            if(world.getEntity(id) instanceof LivingEntity foe && !(foe instanceof Player)
                    && combatant(foe) && inside(foe,center,radius,height))targets.add(foe);
        }
        return targets;
    }

    private static boolean inside(LivingEntity foe, Vec3 at, double radius, double height) {
        return Math.abs(foe.getY()-at.y)<=height && foe.position().subtract(at).horizontalDistanceSqr()<=radius*radius;
    }

    private LivingEntity newest() {
        var world=boss.serverLevel();
        while(!attackers.isEmpty()){
            var entry=attackers.lastEntry();
            if(entry.getValue()>=world.getGameTime() && world.getEntity(entry.getKey()) instanceof LivingEntity foe
                    && eligible(foe))return foe;
            attackers.pollLastEntry();
        }
        return null;
    }

    @Override public boolean canUse() { return newest()!=null; }
    @Override public boolean canContinueToUse() { return newest()!=null; }
    @Override public boolean requiresUpdateEveryTick() { return true; }
    @Override public void start() { choose(newest()); }

    private void choose(LivingEntity foe) {
        if(selected==foe && boss.getTarget()==foe)return;
        unseen=0;
        boss.setTarget(foe);
        selected=foe;
    }

    @Override public void tick() {
        choose(newest());
        if(selected==null || boss instanceof SnowGoddess q && q.transforming())return;
        if(boss.getSensing().hasLineOfSight(selected))unseen=0;
        else if(++unseen>100){
            attackers.remove(selected.getUUID());
            choose(newest());
        }
    }

    @Override public void stop() {
        if(boss.getTarget()==selected)boss.setTarget(null);
        selected=null;
        unseen=0;
    }
}
