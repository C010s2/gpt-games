package io.github.n1ming.iceworld.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import io.github.n1ming.iceworld.Gear;
import io.github.n1ming.iceworld.IceWorld;
import io.github.n1ming.iceworld.boss.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

import java.io.*;
import java.util.LinkedHashMap;
import java.util.Map;

final class SovereignRenderer<T extends IceBoss> extends MobRenderer<T, SovereignRenderer.Rig<T>> {
    private static final ResourceLocation SKIN = IceWorld.id("textures/entity/regalia.png");
    private static final RenderType CIRCLE = RenderType.entityTranslucentEmissive(
            IceWorld.id("textures/entity/snow_seal.png"), false);
    private static final RenderType ICE_LIGHT = RenderType.entityTranslucentEmissive(SKIN,false);

    SovereignRenderer(EntityRendererProvider.Context context, String rig, float radius) {
        super(context, new Rig<>(rig), radius);
    }

    @Override public ResourceLocation getTextureLocation(T entity) { return SKIN; }
    @Override protected float getFlipDegrees(T entity) { return 0; }

    @Override
    public void render(T mob, float yaw, float partial, PoseStack poses, MultiBufferSource buffers, int light) {
        super.render(mob, yaw, partial, poses, buffers, light);
        if (!mob.isInvisible() && (mob.inArrival() || mob.isDeadOrDying() || mob instanceof SnowGoddess q && (q.transforming()||q.divine()))) {
            new Ceremony(poses,buffers.getBuffer(ICE_LIGHT),mob,partial);
        }
        if (!(mob instanceof SnowGoddess queen) || mob.isInvisible())return;
        DivineCast cast=queen.currentCast();
        if(queen.isAlive() && cast!=null && cast.spell()==DivineCast.Spell.MIRRORS) {
            var anchor=queen.getPosition(partial);
            float elapsed=queen.spellTicks()+partial;
            var vc=buffers.getBuffer(RenderType.entityTranslucentCull(SKIN));
            int order=0;
            for (var zone:cast.zones()) {
                var start=zone.from().add(0,.42,0);
                var aim=zone.to().subtract(zone.from());
                var offset=start.subtract(anchor);
                float strike=elapsed-cast.windup()-zone.delay();
                float opacity=Ceremony.ease(order*2,order*2+7,elapsed)*Ceremony.ease(17,4,strike);
                if(opacity>.01f) {
                    poses.pushPose();
                    poses.translate(offset.x,offset.y,offset.z);
                    poses.mulPose(Axis.YP.rotation((float)Math.atan2(-aim.x,-aim.z)));
                    poses.scale(-1,-1,1);
                    model.reflection(poses,vc,queen,partial,strike,opacity,order);
                    poses.popPose();
                }
                order++;
            }
        }
        if(!queen.transforming())return;
        float progress = queen.ascension();
        float time = mob.tickCount + partial;
        float opacity = Mth.clamp(6 * (1 - progress), 0, 1);
        VertexConsumer vc = buffers.getBuffer(CIRCLE);
        // A counter-rotating pair of snow crystals passes up through her wings.
        seal(poses, vc, .1f, 1.4f + 4.2f * progress, time * .019f, opacity * .9f);
        seal(poses, vc, Ceremony.lift(2,queen.transitionProgress())+.23f + progress * mob.getBbHeight(), .97f + 1.06f * progress, -time * .038f, opacity * .75f);
    }

    private static void seal(PoseStack poses, VertexConsumer vc, float y, float r, float angle, float opacity) {
        poses.pushPose();
        poses.translate(0, y, 0);
        poses.mulPose(Axis.YP.rotation(angle));
        var transform = poses.last();
        for (int corner=0; corner<4; corner++) {
            int u = corner >= 2 ? 1 : 0;
            int v = corner == 1 || corner == 2 ? 1 : 0;
            vc.vertex(transform.pose(), (2*u-1)*r, 0, (2*v-1)*r).color(1f,1f,1f,opacity).uv(u,v)
                    .overlayCoords(OverlayTexture.NO_OVERLAY).uv2(LightTexture.FULL_BRIGHT)
                    .normal(transform.normal(),0,1,0).endVertex();
        }
        poses.popPose();
    }

    static final class Rig<T extends IceBoss> extends EntityModel<T> {
        private final Map<String, Face[]> groups = new LinkedHashMap<>();
        private final boolean troll;
        private final DivineMotion dancer;
        private float size, walk, age, nod, turn, swing;
        private boolean bow, entering, leaving;
        private float t, kneel, dissipation;
        private int action;

        Rig(String name) {
            super(name.equals("goddess")?RenderType::entityTranslucent:RenderType::entityCutoutNoCull);
            troll = name.equals("troll");
            dancer = name.equals("goddess")?new DivineMotion():null;
            // GLB geometry is baked once in tools/bake.py. Reload on resource refresh.
            try (DataInputStream in = new DataInputStream(new BufferedInputStream(Minecraft.getInstance()
                    .getResourceManager().open(IceWorld.id("models/rig/" + name + ".rig"))))) {
                int count = in.readInt();
                if (count < 1 || count > 32) throw new IOException("Invalid bone count");
                for (int i = 0; i < count; i++) {
                    String group = in.readUTF();
                    int n = in.readInt();
                    if (n < 1 || n > 4096) throw new IOException("Invalid face count");
                    Face[] faces = new Face[n];
                    for (int j = 0; j < n; j++) faces[j] = new Face(in);
                    groups.put(group, faces);
                }
            } catch (IOException err) {
                throw new UncheckedIOException("Failed loading " + name, err);
            }
        }

        @Override
        public void setupAnim(T mob, float stride, float amount, float time, float yaw, float pitch) {
            if(dancer!=null){
                size=mob.getBbHeight()/31.35f;
                dancer.sample((SnowGoddess)mob,time,yaw,pitch,Mth.sin(Mth.sqrt(attackTime)*Mth.PI),false,0);
                return;
            }
            age = time;
            size = mob.getBbHeight() / (troll ? 30.08f : 33.05f);
            walk = Mth.cos(stride*(troll ? .34f : .666f))*amount*(troll ? .35f : .92f);
            turn = Mth.clamp(yaw, -55, 55) * Mth.DEG_TO_RAD;
            nod = Mth.clamp(pitch, -32, 32) * Mth.DEG_TO_RAD;
            swing = Mth.sin(Mth.sqrt(attackTime) * Mth.PI);
            action = mob.action();
            bow = mob.getMainHandItem().is(Gear.BOW.get());
            entering=mob.inArrival();
            leaving=mob.isDeadOrDying();
            float partial=Mth.clamp(time-mob.tickCount,0,1);
            t=leaving ? (mob.departureTicks()+partial)/mob.departureDuration()
                    : entering ? (mob.arrivalTicks()+partial)/mob.arrivalDuration()
                    : 0;
            kneel=dissipation=0;
            if(entering || leaving) {
                walk=turn=swing=0;
                if(troll) {
                    kneel=entering ? 1-Ceremony.ease(.15,.46,t)+.64f*Ceremony.ease(.50,.64,t)*Ceremony.ease(.89,.64,t)
                            : .58f*Ceremony.ease(.04,.25,t)*Ceremony.ease(.49,.23,t);
                    nod=kneel*.53f-(entering?.67f*Ceremony.ease(.64,.8,t)*Ceremony.ease(1,.81,t):.38f);
                    if(leaving)dissipation=Ceremony.ease(.63,.96,t);
                } else {
                    bow=false;
                    kneel=leaving?Ceremony.ease(.07,.37,t):0;
                    nod=leaving?.62f*kneel:.32f*Ceremony.ease(.53,.19,t);
                    if(entering)swing=Ceremony.ease(.28,.46,t)*Ceremony.ease(.8,.56,t);
                }
            }
        }

        // Reuse the loaded mesh, never recurse into MobRenderer or register a second entity.
        private void reflection(PoseStack p,VertexConsumer vc,SnowGoddess q,float partial,float strike,float opacity,int order) {
            dancer.sample(q,q.tickCount+partial,0,0,0,true,strike);
            dancer.body(p,q.getBbHeight()/31.35f);
            renderDancer(p,vc,LightTexture.FULL_BRIGHT,OverlayTexture.NO_OVERLAY,
                    order==1?.85f:.39f,order==1?.63f:1f,1,.69f*opacity);
        }
        // The same matrix that holds the staff transforms the magic seal. This
        // keeps both rings attached when the upper body banks during a dodge.
        private void inscription(PoseStack p,VertexConsumer vc){
            dancer.focus(p);
            float t=dancer.clock;
            float charge=dancer.runes;
            float r=4.6f+7.3f*charge;
            for(int j=0;j<2;j++){
                float radius=r*(j==0?1:.79f);
                float spin=t*(j==0?.074f:-.084f);
                for(int k=0;k<60;k++){
                    if(j==1 && k%5==4)continue;
                    float a=spin+k*Mth.TWO_PI/60;
                    float b=spin+(k+1)*Mth.TWO_PI/60;
                    line(p,vc,radius*Mth.cos(a),radius*Mth.sin(a),radius*Mth.cos(b),radius*Mth.sin(b),
                            .23f+.27f*charge, j==0?.42f:1f, j==0?1:.72f,charge*.95f);
                    if(k%5==0){
                        float d=radius+(j==0?1.23f:-.78f);
                        line(p,vc,radius*Mth.cos(a),radius*Mth.sin(a),d*Mth.cos(a),d*Mth.sin(a),
                               .44f,1,1,.95f*charge);
                    }
                }
            }
            for(int k=0;k<6;k++){
                float a=.074f*t+k*Mth.TWO_PI/6;
                float b=a+Mth.TWO_PI/3;
                float d=r*.94f;
                line(p,vc,d*Mth.cos(a),d*Mth.sin(a),d*Mth.cos(b),d*Mth.sin(b),
                        .34f,.81f,1,charge*.98f);
                float f=.31f+.69f*((t*.12f+k*.415f)%1);
                line(p,vc,f*d*Mth.cos(a),f*d*Mth.sin(a),(f+.11f)*d*Mth.cos(a),(f+.11f)*d*Mth.sin(a),
                        .61f,1,.9f,charge);
            }
        }
        private static void line(PoseStack p,VertexConsumer vc,float x,float y,float u,float v,
                                 float width,float red,float green,float alpha) {
            float k=width*.5f/(float)Math.hypot(u-x,v-y);
            float dx=(y-v)*k,dy=(u-x)*k;
            var tr=p.last();
            for(int i=0;i<4;i++){
                float sign=i<2?1:-1;
                vc.vertex(tr.pose(),((i==0||i==3)?x:u)+sign*dx,((i==0||i==3)?y:v)+sign*dy,0)
                        .color(red,green,1,alpha).uv(24.5f/128,24.5f/64)
                        .overlayCoords(OverlayTexture.NO_OVERLAY).uv2(LightTexture.FULL_BRIGHT)
                        .normal(tr.normal(),0,0,-1).endVertex();
            }
        }
        private void fracture(PoseStack p,Face[] faces,int index,boolean staff){
            // Each crystal scatters as one solid, not six disconnected faces.
            int seed=(index/6*73+53)%113;
            float u=staff?dancer.fracture:1-dancer.assembly;
            float scatter=Ceremony.ease(seed*.0025,.69+seed*.0027,u);
            float scale=Math.max(.001f,1-Ceremony.ease(.25,1,scatter));
            float angle=index*1.935f+scatter*3.9f;
            float x=0,y=0,z=0;
            for(int face=index;face<index+6;face++)for(int i=0;i<12;i+=3){
                x+=faces[face].v[i];y+=faces[face].v[i+1];z+=faces[face].v[i+2];
            }
            x/=24;y/=24;z/=24;
            float burst=scatter*(7+seed%17);
            p.translate(x+Mth.cos(angle)*burst,y-scatter*(seed%32-8),z+Mth.sin(angle)*burst);
            p.mulPose(Axis.ZP.rotation(scatter*(3+seed%9)));
            p.mulPose(Axis.XP.rotation(scatter*4));
            p.scale(scale,scale,scale);
            p.translate(-x,-y,-z);
        }
        private void renderDancer(PoseStack p,VertexConsumer vc,int light,int overlay,
                                  float red,float green,float blue,float alpha) {
            float phase=dancer.t;
            if(phase>0)overlay=OverlayTexture.NO_OVERLAY;
            boolean shard=dancer.dying && phase>.23f;
            if(dancer.dying && phase>.33f)light=LightTexture.FULL_BRIGHT;
            for(var bone:groups.entrySet()) {
                String key=bone.getKey();
                if(!dancer.visible(key))continue;
                p.pushPose();
                dancer.bone(p,key);
                boolean wing=key.startsWith("wing");
                boolean staff=key.equals("staff");
                boolean magic=staff||key.equals("shard");
                boolean morph=(staff&&dancer.fracture>0)||(key.equals("shard")&&dancer.assembly<1);
                if(staff && dancer.runes>.02f){
                    p.pushPose();inscription(p,vc);p.popPose();
                }
                Face[] faces=bone.getValue();
                for(int index=0;index<faces.length;index++) {
                    if(morph && index%6==0){
                        p.pushPose();
                        fracture(p,faces,index,staff);
                    }else if(shard && index%6==0){
                        int seed=(key.hashCode()*31+index/6)&65535;
                        float delay=(seed%15)*.006f;
                        float scatter=Ceremony.ease(.23+delay,.5+delay,phase)*Ceremony.ease(.68,.53,phase);
                        float a=seed*2.39996f+5*phase;
                        p.pushPose();
                        p.translate(Mth.cos(a)*scatter*10,-scatter*(seed%16),Mth.sin(a)*scatter*9);
                    }
                    var transform=p.last();
                    Face f=faces[index];
                    boolean dark=dancer.midnight&&!f.glow;
                    float r=wing?(dancer.midnight?.92f:.61f):dark?.82f:1;
                    float g=wing?(dancer.midnight?.42f:1):dark?.54f:1;
                    float a=wing?(f.glow?.81f:.42f)*dancer.wing:1;
                    for(int i=0;i<4;i++){
                        vc.vertex(transform.pose(),f.v[i*3],f.v[i*3+1],f.v[i*3+2])
                                .color(red*r,green*g,blue,alpha*a)
                                .uv((f.u+(i==1||i==2?15.8f:.2f))/128,(f.t+(i>=2?15.8f:.2f))/64)
                                .overlayCoords(overlay).uv2(f.glow||magic||wing?LightTexture.FULL_BRIGHT:light)
                                .normal(transform.normal(),f.x,f.y,f.z).endVertex();
                    }
                    if((morph||shard) && index%6==5)p.popPose();
                }
                p.popPose();
            }
        }

        private static void pose(PoseStack p, float x, float y, float z, float rx, float ry, float rz) {
            p.translate(x,-y,z);
            if (ry != 0) p.mulPose(Axis.YP.rotation(ry));
            if (rz != 0) p.mulPose(Axis.ZP.rotation(rz));
            if (rx != 0) p.mulPose(Axis.XP.rotation(rx));
            p.translate(-x,y,-z);
        }

        private void arm(PoseStack p, boolean right) {
            float sign = right ? -1 : 1;
            float lift = sign*walk*.69f, side = -sign*(.06f+.045f*Mth.cos(age*.09f)), twist = 0;
            if (troll) {
                if (action == 2) lift = -2.47f;
                else if (action == 4) lift = -1.18f;
                else if (action == 1 && right) lift = -1.35f;
                if (right || action == 2) lift += (action == 2 ? 1.73f : -.92f)*swing;
            } else if (bow) {
                lift = -1.47f + nod + (right ? .04f*Mth.sin(age*.91f) : .06f);
                twist = right ? -.3f : .98f;
                side = 0;
            } else if (right) {
                lift = -.47f - 1.22f*swing;
                twist = -.24f + swing*1.06f;
                side = .21f + .37f*swing;
            }
            if(entering || leaving) {
                if(troll) {
                    float wind=entering?Ceremony.ease(.15,.43,t)*Ceremony.ease(.625,.48,t):0;
                    lift=entering ? -.21f-wind*2.45f : -.28f-.93f*Ceremony.ease(.09,.26,t);
                    side=-sign*(.14f+.33f*wind+(leaving?.57f*Ceremony.ease(.19,.59,t):0));
                } else if(leaving) {
                    lift=right ? -.62f : -.36f-.79f*kneel;
                    side=right?.23f:-.14f;
                    twist=right ? -.29f : .44f*kneel;
                } else if(right) {
                    lift=-.47f-1.07f*swing;
                    twist=-1.39f+2.32f*Ceremony.ease(.28,.54,t)-1.17f*Ceremony.ease(.61,.98,t);
                    side=.21f+.39f*swing;
                } else {
                    lift=-.61f*Ceremony.ease(.85,.45,t);
                    side=-.31f;
                }
            }
            pose(p,sign*(troll ? 8f : 5.78f),troll ? 19 : 21,0,lift,twist,side);
        }

        @Override
        public void renderToBuffer(PoseStack p, VertexConsumer vc, int light, int overlay,
                                   float red, float green, float blue, float alpha) {
            if(dancer!=null) {
                if(dancer.dying && dancer.t>=.681f)return;
                p.pushPose();
                p.translate(0,1.501f,0);
                dancer.body(p,size);
                renderDancer(p,vc,light,overlay,red,green,blue,alpha);
                p.popPose();
                return;
            }
            if(leaving && troll && t>=.999f)return;
            p.pushPose();
            p.translate(0,1.501f,0);
            p.scale(size,size,size);
            if (entering || leaving) {
                overlay=OverlayTexture.NO_OVERLAY;
                if(troll) {
                    if(leaving) {
                        float fall=Ceremony.ease(.21,.59,t);
                        // Roll about the center of the back. This keeps the head inside
                        // the arena even when the last blow lands near its outer edge.
                        p.translate(0,-4.15f*fall+.86f*Mth.sin(32*t)*fall*(1-fall),-12*fall);
                        p.mulPose(Axis.XP.rotation(-1.51f*fall));
                    }
                } else if(entering) {
                    float rush=1-Ceremony.ease(.11,.39,t);
                    p.translate(0,0,38*rush);
                    p.mulPose(Axis.YP.rotation(.69f*rush-.41f*swing));
                }
            }
            for (var bone : groups.entrySet()) {
                String key = bone.getKey();
                if ((key.equals("bow") && !bow) || (key.equals("sword") && bow)) continue;
                p.pushPose();
                boolean right = key.endsWith("R");
                float sign = right ? -1 : 1;
                boolean lower=key.startsWith("leg")||key.startsWith("shin");
                if(kneel>0 && !lower) {
                    p.translate(0,(troll?4.08f:4.74f)*kneel,0);
                    pose(p,0,10,0,(troll?.54f:.31f)*kneel,0,0);
                }
                switch (key) {
                    case "legL", "legR", "shinL", "shinR" -> {
                        float hip=troll?10:11.4f;
                        float flex=troll?-.92f*kneel:(right?-1.42f:.13f)*kneel;
                        float stride=-sign*walk+flex;
                        float knee=Math.max(0,-sign*walk)*.54f;
                        if(troll)knee+=1.84f*kneel;
                        else knee+=(right?1.43f:1.28f)*kneel;
                        p.translate(0,(troll?4.08f:4.74f)*kneel,0);
                        pose(p,sign*(troll?3.6f:2.39f),hip,0,stride,0,0);
                        if(key.startsWith("shin"))pose(p,sign*(troll?3.95f:2.55f),5.8f,0,knee,0,0);
                    }
                    case "armL", "armR" -> arm(p,right);
                    case "sword" -> {
                        arm(p,true);
                        pose(p,-5.78f,10.8f,0,leaving?.07f+.62f*kneel:-.25f+swing*.91f,0,0);
                    }
                    case "bow" -> {
                        arm(p,true);
                        // Forward is -Z. After undoing the shoulder yaw, the string
                        // must face +Z and meet the other hand, not pass through the chest.
                        p.translate(-5.78,-10.8,0);
                        p.mulPose(Axis.XP.rotation(1.47f));
                        p.mulPose(Axis.YP.rotation(.30f));
                        p.scale(1,1,.46f+.028f*Mth.sin(age*.91f));
                        p.translate(5.78,10.8,0);
                    }
                    case "head","veil" -> pose(p,0,22,troll ? -2 : 0,nod,turn,0);
                    case "cape" -> pose(p,0,22,3,.07f+Math.abs(walk)*.35f+.06f*Mth.sin(age*.09f),0,0);
                }
                Face[] faces=bone.getValue();
                for (int index=0;index<faces.length;index++) {
                    Face f=faces[index];
                    // Each knot of ice settles into a complete cuboid on the crouched troll.
                    if(entering && troll) {
                        int base=index-index%6;
                        float height=-(faces[base].v[1]+faces[base+1].v[1])*.5f;
                        float reveal=height*.005f+.009f*((key.hashCode()+base/6)&7);
                        if(t<reveal)continue;
                    }
                    // The emperor is erased by rising parallel cuts. Whole solids share a pivot.
                    if(leaving && !troll) {
                        int base=index-index%6;
                        float h=-(faces[base].v[1]+faces[base+1].v[1])*.5f;
                        int band=Math.max(0,(int)(h/4));
                        float shift=Ceremony.ease(.36+.043*band,.58+.043*band,t);
                        if(shift>=1)continue;
                        if(index%6==0) {
                            p.pushPose();
                            p.translate((band%2==0?1:-1)*shift*shift*29,-h,0);
                            p.scale(1,1-shift,1);
                            p.translate(0,h,0);
                        }
                    }
                    if(dissipation>0 && index%6==0) {
                        int seed=key.hashCode()+index/6;
                        float a=seed%31*2.39996f;
                        float split=Ceremony.ease(.63+(seed&7)*.016,.91+.012*(seed&7),t);
                        float scale=Math.max(.001f,1-split);
                        p.pushPose();
                        // The fallen troll's local Z axis is now vertical.
                        p.translate(Mth.cos(a)*split*11,-14+Mth.sin(a)*split*9,-split*(1-split)*14);
                        p.scale(scale,scale,scale);
                        p.translate(0,14,0);
                    }
                    var pose = p.last();
                    float flash=leaving ? Ceremony.ease(.33,.62,t) : troll && entering ? Ceremony.ease(.39,.16,t) : 0;
                    for (int i = 0; i < 4; i++) {
                        vc.vertex(pose.pose(), f.v[i*3],f.v[i*3+1],f.v[i*3+2])
                                .color(red*(1-(troll?.4f:0)*flash),green,blue*(1-(troll?0:.62f)*flash),alpha)
                                .uv((f.u + (i==1 || i==2 ? 15.8f : .2f))/128, (f.t + (i>=2 ? 15.8f : .2f))/64)
                                .overlayCoords(overlay).uv2(f.glow || flash>.2f ? LightTexture.FULL_BRIGHT : light)
                                .normal(pose.normal(),f.x,f.y,f.z).endVertex();
                    }
                    if((dissipation>0 || (leaving && !troll)) && index%6==5) p.popPose();
                }
                p.popPose();
            }
            p.popPose();
        }
    }

    private static final class Face {
        final float[] v = new float[12];
        final boolean glow;
        final float x,y,z,u,t;
        Face(DataInputStream in) throws IOException {
            int tile = in.readUnsignedByte();
            u = tile%8*16; t = tile/8*16;
            glow = in.readBoolean();
            x=in.readFloat(); y=in.readFloat(); z=in.readFloat();
            for (int i=0;i<v.length;i++) v[i]=in.readFloat();
        }
    }
}
