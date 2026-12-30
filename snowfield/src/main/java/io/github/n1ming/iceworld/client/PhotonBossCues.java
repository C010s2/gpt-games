package io.github.n1ming.iceworld.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import io.github.n1ming.iceworld.IceWorld;
import io.github.n1ming.iceworld.boss.BattleTrace;
import io.github.n1ming.iceworld.boss.DivineCast;
import io.github.n1ming.iceworld.boss.FrostOrb;
import io.github.n1ming.iceworld.boss.FrostTroll;
import io.github.n1ming.iceworld.boss.IceBoss;
import io.github.n1ming.iceworld.boss.IceEmperor;
import io.github.n1ming.iceworld.boss.SnowGoddess;
import io.github.n1ming.iceworld.wardens.Sentinel;
import io.github.n1ming.iceworld.world.Ritual;
import io.github.n1ming.iceworld.world.SnowWorld;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.registries.ForgeRegistries;

/** Rebuild the active tracks from synchronized state, including for late observers. */
final class PhotonBossCues {
    private static final String[] WARDENS = {"wyrm", "bell", "rose", "prism"};
    private static final float[] RADII = {6, 6, 4, 5};
    private static final ResourceLocation MIRROR = IceWorld.id(Ritual.Court.STAR.key);
    private static final ResourceLocation OLD_MIRROR = IceWorld.id(Ritual.Court.STAR.legacy);

    private PhotonBossCues() {}

    static void collect(ClientLevel level, Vec3 eye) {
        if (level.dimension().equals(SnowWorld.KEY)) mirrors(level, eye);
        for (var entity : level.entitiesForRendering()) {
            if (entity instanceof FrostOrb orb && !orb.isRemoved() && !orb.isInvisible()
                    && orb.tickCount < FrostOrb.LIFETIME && eye.distanceToSqr(orb.position()) < 96 * 96) {
                boolean stone = orb.getItem().is(Items.BLUE_ICE);
                PhotonTimeline.track(orb, "flight", stone ? "frost_flight" : "divine_flight",
                        orb.tickCount, FrostOrb.LIFETIME, orb.position(), stone ? 1 : .6f, orb.getDeltaMovement().normalize());
                continue;
            }
            if (!(entity instanceof IceBoss boss) || boss.isRemoved() || boss.isInvisible()
                    || eye.distanceToSqr(boss.position()) > 128 * 128) continue;
            if (boss.isDeadOrDying() || boss.inArrival()) {
                ceremony(level, boss);
            } else if (boss instanceof SnowGoddess queen) {
                divine(queen);
                if (!queen.transforming()) traces(queen, queen.arts(), level.getGameTime());
            } else if (boss instanceof Sentinel warden) {
                sentinel(warden);
            } else if (boss instanceof FrostTroll troll) {
                traces(troll, troll.arts(), level.getGameTime());
            } else if (boss instanceof IceEmperor emperor) {
                traces(emperor, emperor.arts(), level.getGameTime());
            }
        }
    }

    private static void mirrors(ClientLevel level, Vec3 eye) {
        for (var player : level.players()) {
            if (!player.isUsingItem() || player.isSpectator() || player.getXRot() > -65
                    || player.distanceToSqr(eye) > 96 * 96) continue;
            int age = player.getTicksUsingItem();
            if (age >= 40) continue;
            var key = ForgeRegistries.ITEMS.getKey(player.getUseItem().getItem());
            if (!MIRROR.equals(key) && !OLD_MIRROR.equals(key)) continue;
            for (BlockPos focus : BlockPos.withinManhattan(player.blockPosition(), 4, 4, 4)) {
                if (!focus.closerToCenterThan(player.position(), 4) || !level.hasChunkAt(focus)) continue;
                var altar = level.getBlockState(focus);
                if (!altar.is(Ritual.ALTAR.get()) || altar.getValue(Ritual.INDEX) != 8
                        || altar.getValue(Ritual.ACTIVE)) continue;
                Vec3 center = Vec3.atBottomCenterOf(focus).add(0, 2 + age * .24, 0);
                PhotonTimeline.track(player, "mirror", "divine_mirror", age, 40, center, 1.45f, 180);
                break;
            }
        }
    }

    private static float yaw(Vec3 axis) {
        return (float) Math.toDegrees(Math.atan2(-axis.x, axis.z));
    }

    private static void ceremony(ClientLevel level, IceBoss boss) {
        boolean arriving = boss.inArrival();
        int age = arriving ? boss.arrivalTicks() : boss.departureTicks();
        int duration = arriving ? boss.arrivalDuration() : boss.departureDuration();
        if (age < 0 || age >= duration) return;
        String family;
        float radius;
        Vec3 at = boss.position();
        if (boss instanceof Sentinel warden) {
            family = WARDENS[warden.kind()];
            radius = RADII[warden.kind()];
        } else if (boss instanceof FrostTroll) {
            family = "frost";
            radius = 11;
        } else if (boss instanceof IceEmperor) {
            family = "royal";
            radius = 3.5f;
        } else if (boss instanceof SnowGoddess) {
            family = "divine";
            radius = 7;
            at = at.add(0, Ceremony.lift(arriving ? 1 : 3, age / (double) duration), 0);
        } else return;
        PhotonTimeline.track(boss, "ceremony", family + (arriving ? "_in" : "_out"),
                age, duration, at, radius, boss.yBodyRot);

        // Ritual and SealKey place the active altar 29 blocks south of the throne.
        // The boss's arrival clock starts only after a successful summon.
        int travel = duration / 2;
        if (!arriving || age >= travel || !level.dimension().equals(SnowWorld.KEY)) return;
        var altar = boss.blockPosition().south(29);
        if (!level.hasChunkAt(altar)) return;
        var state = level.getBlockState(altar);
        if (boss instanceof Sentinel) {
            if (!state.is(Blocks.REINFORCED_DEEPSLATE)) return;
        } else {
            int index = boss instanceof FrostTroll ? 2 : boss instanceof IceEmperor ? 5 : 8;
            if (!state.is(Ritual.ALTAR.get()) || !state.getValue(Ritual.ACTIVE)
                    || state.getValue(Ritual.INDEX) != index) return;
        }
        double u = Ceremony.ease(0, travel, age);
        Vec3 start = Vec3.atBottomCenterOf(altar).add(0, boss instanceof SnowGoddess ? 11.6 : 1.25, 0);
        double arc = boss instanceof SnowGoddess ? 4 : boss instanceof FrostTroll ? .4 : 3;
        Vec3 focus = start.lerp(at, u).add(0, arc * Math.sin(Math.PI * u), 0);
        PhotonTimeline.track(boss, "offering", family + "_cast", age, travel, focus, 1.35f, 180);
    }

    private static void sentinel(Sentinel boss) {
        int clock = boss.castClock();
        if (clock == 0 || boss.castId() < 0) return;
        String family = WARDENS[boss.kind()];
        Vec3 delta = boss.castDelta();
        Vec3 front = delta.normalize();
        float facing = yaw(front);
        int skill = 4 * boss.kind() + boss.castId();
        if (clock > 0) {
            int length = boss.castDuration();
            Vec3 at = boss.position().add(0, boss.getBbHeight() * .58, 0);
            if (skill == 0 || skill == 4) at = at.add(front.scale(boss.getBbWidth() * .55));
            PhotonTimeline.track(boss, "charge", family + "_cast", length - clock, length,
                    at, 1.1f + .22f * boss.getBbWidth(), facing);
            return;
        }
        // CLOCK flips to -10 on the damage tick. Keep the footprint hidden until then.
        int age = clock + 10;
        Vec3 base = boss.position().add(0, .23, 0);
        Vec3 at = switch (skill) {
            case 0 -> base.add(front.scale(3 + 14 * Ceremony.ease(0, 8, age)));
            case 1, 4, 9 -> base.add(front.scale(skill == 4 ? 5 : 9));
            case 3, 7, 8, 11, 12, 13, 15 -> base.add(delta);
            default -> base;
        };
        float radius = switch (skill) {
            case 2, 5, 6, 10, 14 -> 10;
            case 0, 4, 8, 11 -> 3.6f;
            case 15 -> 8;
            default -> 5;
        };
        PhotonTimeline.track(boss, "release", family + "_hit", age, 10, at, radius, facing);
        if (skill == 11) PhotonTimeline.track(boss, "twin", "rose_hit", age, 10, base.subtract(delta), radius, facing + 180);
    }

    private static void traces(IceBoss boss, BattleTrace trace, long now) {
        for (var arc : trace.view()) {
            long elapsed = now - arc.start();
            int length = arc.kind().duration;
            if (elapsed < 0 || elapsed >= length) continue;
            int age = (int) elapsed;
            String lane = arc.kind() + "/" + arc.start() + "/" + arc.from().hashCode();
            Vec3 origin = arc.from(), direction = arc.vector();
            float facing = yaw(direction);
            switch (arc.kind()) {
                case NIGHTFALL -> PhotonTimeline.track(boss, lane, "divine_eclipse", age, length,
                        boss.position().add(0, 1, 0), 3, facing);
                case QUAKE -> {
                    if (age < 30) PhotonTimeline.track(boss, lane, "frost_cast", age, 30, origin.add(0, 1, 0), 4, facing);
                    else PhotonTimeline.track(boss, lane, "frost_hit", age - 30, length - 30, origin, 12, facing);
                }
                case SWEEP -> {
                    if (age >= 16) PhotonTimeline.track(boss, lane, "frost_hit", age - 16, length - 16,
                            origin.add(direction.scale(7)).add(0, 1.4, 0), 5, facing);
                }
                case BOULDER -> {
                    double u = Ceremony.ease(0, 16, age);
                    Vec3 rock = origin.add(direction.scale(4 * (1 - u))).add(0, 1.3 + 16.1 * u, 0);
                    PhotonTimeline.track(boss, lane, "frost_cast", age, length, rock, 2, facing);
                }
                case IMPACT -> {
                    boolean ice = boss instanceof FrostTroll;
                    PhotonTimeline.track(boss, lane, ice ? "frost_hit" : "divine_hit",
                            age, length, origin, ice ? 3.25f : 4.5f, facing);
                }
                case GATE -> PhotonTimeline.track(boss, lane, "royal_cast", age, length, origin, .85f, facing);
                case BLADE -> PhotonTimeline.track(boss, lane, "royal_hit", age, length, arc.blade(age), 1.45f, facing);
                case TRAP -> {
                    if (age >= 11) PhotonTimeline.track(boss, lane, "royal_hit", age - 11, length - 11, origin, 2.15f, facing);
                }
            }
        }
    }

    private static Vec3 staffFocus(SnowGoddess queen) {
        // Evaluate the same bone chain as SovereignRenderer after its model-space
        // translation cancels the offset in LivingEntityRenderer.
        var motion = new DivineMotion();
        motion.sample(queen, queen.tickCount, 0, 0, 0, false, 0);
        var pose = new PoseStack();
        pose.mulPose(Axis.YP.rotationDegrees(180 - queen.yBodyRot));
        pose.scale(-1, -1, 1);
        motion.body(pose, queen.getBbHeight() / 31.35f);
        motion.bone(pose, "staff");
        motion.focus(pose);
        var matrix = pose.last().pose();
        return queen.position().add(matrix.m30(), matrix.m31(), matrix.m32());
    }

    private static void divine(SnowGoddess queen) {
        if (queen.transforming()) {
            int length = SnowGoddess.TRANSITION_TICKS;
            float progress = queen.transitionProgress();
            PhotonTimeline.track(queen, "ceremony", "divine_shift", Math.round(progress * length), length,
                    queen.position().add(0, Ceremony.lift(2, progress), 0), 5, queen.yBodyRot);
            return;
        }
        Vec3 heart = queen.position().add(0, .99, 0);
        if (!queen.divine()) {
            int frame = queen.staffTicks();
            if (frame >= 0) PhotonTimeline.track(queen, "staff", "divine_staff", frame, 14, staffFocus(queen).add(0,.18,0), .69f, queen.yBodyRot);
            return;
        }
        var cast = queen.currentCast();
        if (cast == null) return;
        int t = queen.spellTicks();
        int release = cast.windup();
        if (cast.spell() == DivineCast.Spell.AEGIS) {
            PhotonTimeline.track(queen, "aegis", "divine_shield", t, cast.duration(), heart, 1.6f, queen.yBodyRot);
            if (queen.shieldFlash() > 0) PhotonTimeline.track(queen, "deflect", "divine_hit",
                    7 - queen.shieldFlash(), 7, heart, 2.1f, queen.yBodyRot);
            return;
        }
        if (t < release) {
            String cue = switch (cast.spell()) {
                case NIGHT, ECLIPSE, GRAVITY -> "divine_eclipse";
                case DANCE -> "divine_blink";
                case MIRRORS -> "divine_mirror";
                case BLIZZARD -> "divine_rain";
                default -> "divine_cast";
            };
            PhotonTimeline.track(queen, "spell", cue, t, release, heart, 1.8f, queen.yBodyRot);
        }
        boolean rain = cast.spell() == DivineCast.Spell.BLIZZARD;
        if (rain && !cast.zones().isEmpty() && t < cast.duration() - 10) {
            Vec3 crown = cast.zones().get(0).from().add(0, 14.9 + .44 * Math.cos(t * .12), 0);
            PhotonTimeline.track(queen, "crown", "divine_rain", t, cast.duration() - 10, crown, 3.6f, queen.yBodyRot);
        }
        for (int i = 0; i < cast.zones().size(); i++) {
            var zone = cast.zones().get(i);
            int strike = release + zone.delay(), age = t - strike;
            if (zone.refuge() || age >= 18) continue;
            if (rain && i > 0 && zone.delay() == cast.zones().get(i - 1).delay()) continue;
            Vec3 start = zone.from(), end = zone.to();
            float facing = zone.lane() ? yaw(end.subtract(start)) : queen.yBodyRot;
            if (cast.spell() == DivineCast.Spell.MIRRORS) {
                int born = 2 * i;
                if (t >= born && age < 15) {
                    Vec3 echo = start.lerp(end, Ceremony.ease(0, 6, age)).add(0, 1.43, 0);
                    PhotonTimeline.track(queen, "mirror/" + i, "divine_mirror", t - born, strike + 15 - born, echo, 1.3f, facing);
                }
            } else if (cast.spell() == DivineCast.Spell.DANCE) {
                if (age >= -6 && age < 8) PhotonTimeline.track(queen, "dash/" + i, "divine_blink",
                        age + 6, 14, heart, 1.4f, facing);
            } else if (age >= 0) {
                // Use one accent for overlapping radial cuts. Existing ice shards fill their actual area.
                if (i > 0 && cast.spell() == DivineCast.Spell.SPOKES) continue;
                Vec3 at = start.lerp(end, .5).add(0, .22, 0);
                float radius = (float) Math.min(12, zone.radius());
                PhotonTimeline.track(queen, "impact/" + i, rain ? "divine_rainfall" : "divine_hit",
                        age, 18, at, radius, facing);
            }
        }
    }
}
