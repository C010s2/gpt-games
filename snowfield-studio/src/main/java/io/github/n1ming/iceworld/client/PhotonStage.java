package io.github.n1ming.iceworld.client;

import com.lowdragmc.photon.client.fx.*;
import com.lowdragmc.photon.client.gameobject.IFXObject;
import com.lowdragmc.photon.client.gameobject.emitter.data.RendererSetting;
import com.lowdragmc.photon.client.gameobject.emitter.data.material.TextureMaterial;
import com.lowdragmc.photon.client.gameobject.emitter.data.number.NumberFunction;
import com.lowdragmc.photon.client.gameobject.emitter.particle.ParticleEmitter;
import com.lowdragmc.photon.client.gameobject.emitter.trail.TrailEmitter;
import com.lowdragmc.photon.client.gameobject.particle.TileParticle;
import io.github.n1ming.iceworld.IceWorld;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;
import org.joml.Vector4f;

import java.util.*;
import static java.lang.Math.*;

/** Photon owns simulation, sorting, ribbon histories and interpolation. A stage owns one runtime. */
final class PhotonStage implements IEffectExecutor {

    private final ClientLevel level;
    private final Vec3 anchor;
    private final FXRuntime runtime;
    private final TrailEmitter[] arcs;
    private final Glyph[] seals, sparks, flakes;

    static void reload() {
        FXHelper.clearCache();
    }

    private static void surface(RendererSetting setting,String file){
        var texture=new TextureMaterial(IceWorld.id("textures/photon/"+file+".png"));
        var mat=new com.lowdragmc.photon.client.gameobject.emitter.data.MaterialSetting(texture);
        mat.setCull(false).setDepthMask(false).setDepthTest(true);
        setting.setMaterials(new ArrayList<>(List.of(mat)));
    }
    private static FXData tracks(String family,String variant) {
        List<IFXObject> objects=new ArrayList<>();
        int count=variant.isEmpty()?6:variant.equals("cast")?3:4;
        for(int i=0;i<count;i++){
            var ribbon=new TrailEmitter();
            ribbon.setName("ribbon"+i);
            var c=ribbon.config;
            c.setTime(variant.isEmpty()?12:7);
            c.setLooping(true);
            c.setMinVertexDistance(.05f);
            c.setWidthOverTrail(NumberFunction.constant((variant.isEmpty()?.33f:variant.equals("cast")?.143f:.22f)*(i==0?1f:.68f)));
            c.setColorOverTrail(NumberFunction.color(0xffffffff));
            c.lights.setEnable(true);
            surface(c.renderer,"silk");
            objects.add(ribbon);
        }
        for(String name:List.of("seal","spark","flake")){
            var sheet=new ParticleEmitter();sheet.setName(name);
            var c=sheet.config;
            c.setLooping(true);c.setMaxParticles(40);c.setParallelUpdate(false);
            c.emission.setEmissionRate(NumberFunction.constant(0));
            c.setStartSpeed(NumberFunction.constant(0));
            c.setStartLifetime(NumberFunction.constant(1200));
            c.lights.setEnable(true);
            if(name.equals("seal"))c.renderer.setRenderMode(com.lowdragmc.photon.client.gameobject.emitter.particle.ParticleRendererSetting.Mode.Vertical);
            surface(c.renderer,name.equals("seal")?family:name.equals("spark")?"spark":"shard");
            objects.add(sheet);
        }
        return new FXData(objects);
    }







































    PhotonStage(ClientLevel level, String family, String variant, Vec3 anchor) {
        this.level = level;
        this.anchor = anchor;
        runtime=new FXRuntime(tracks(family,variant));

        arcs = runtime.objects.values().stream().filter(TrailEmitter.class::isInstance)
                .map(TrailEmitter.class::cast).toArray(TrailEmitter[]::new);
        var random = RandomSource.create(73191);
        for (var obj : runtime.objects.values()) if (obj != runtime.root) obj.updatePos(vec(anchor));
        try {
            runtime.emit(this);
            seals = glyphs("seal", 2, random);
            sparks = glyphs("spark", arcs.length + 1, random);
            flakes = glyphs("flake", variant.isEmpty() ? 24 : variant.equals("cast") ? 9 : 12, random);
        } catch (RuntimeException ex) {
            close();
            throw ex;
        }
    }

    private Glyph[] glyphs(String name, int count, RandomSource random) {
        var emitter = (ParticleEmitter) Objects.requireNonNull(runtime.findObject(name), name);
        var result = new Glyph[count];
        for (int i=0; i<count; i++) {
            result[i] = new Glyph(emitter, random);
            emitter.emitParticle(result[i]);
        }
        return result;
    }

    // A fixed pool. Photon snapshots the previous pose in TileParticle.tick before the next score sample.
    private static final class Glyph extends TileParticle {
        Glyph(ParticleEmitter emitter, RandomSource random) {
            super(emitter, emitter.config);
            setSize(new Vector3f());
            setColor(new Vector4f());
            setSimPos(0,0,0,true);
            setLifetime(1200);
            updateOrigin();
        }
        @Override protected void updateChanges(float delta) { }
        void place(Vec3 relative, double w, double h, double bank, double yaw, double roll, int rgb, double opacity) {
            setSimPos(vec(relative), false);
            setSize(new Vector3f((float)w,(float)h,1));
            setRotation(new Vector3f((float)bank,(float)yaw,(float)roll));
            setColor(tint(rgb, opacity));
            if (age == 0) updateOrigin();
        }
    }

    @Override public Level getLevel() { return level; }
    void close() {
        // Cancel both pending and active particles on world change or interrupted casts.

        for (var object : runtime.objects.values()) {
            if (object instanceof ParticleEmitter emitter) emitter.waitToAdded.clear();
        }
        runtime.destroy(true);
    }
    int threads() { return arcs.length; }
    int fragments() { return flakes.length; }

    private static Vector3f vec(Vec3 p) { return new Vector3f((float)p.x, (float)p.y, (float)p.z); }
    private static Vector4f tint(int rgb, double alpha) {
        return new Vector4f((rgb>>16 & 255)/255f,(rgb>>8 & 255)/255f,(rgb & 255)/255f,
                (float)max(0,min(1,alpha)));
    }

    void arc(int i, Vec3 head, int rgb, double brightness, double star, double spin) {
        arcs[i].updatePos(vec(head));
        arcs[i].setRGBAColor(tint(rgb, brightness));
        sparks[i].place(head.subtract(anchor), star, star*1.38, 0,0,spin,rgb,brightness);
    }
    void jewel(Vec3 pos, double radius, double angle, int color, double alpha) {
        sparks[arcs.length].place(pos.subtract(anchor),radius*1.35,radius,0,0,angle,color,alpha);
    }
    void seal(int i, Vec3 pos, double radius, double bank, double yaw, double roll, int rgb, double alpha) {
        seals[i].place(pos.subtract(anchor),radius,radius,bank,yaw,roll,rgb,alpha);
    }
    void shard(int i, Vec3 pos, double size, double angle, int rgb, double alpha) {
        flakes[i].place(pos.subtract(anchor),size*.62,size,0,0,angle,rgb,alpha);
    }
}
