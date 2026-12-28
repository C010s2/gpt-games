package io.github.n1ming.iceworld.client;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.math.Axis;
import io.github.n1ming.iceworld.IceWorld;
import io.github.n1ming.iceworld.boss.SnowGoddess;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraftforge.client.event.ViewportEvent;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.joml.Vector3f;
import static java.lang.Math.*;

/** Local score, camera and powder. Entity data is the only clock, including after a reconnect. */
@Mod.EventBusSubscriber(modid=IceWorld.ID,value=Dist.CLIENT)
public final class DivineFinale {
    private static final ResourceLocation FROST=ResourceLocation.withDefaultNamespace("textures/misc/powder_snow_outline.png");
    private static final DustParticleOptions LILAC=new DustParticleOptions(new Vector3f(.68f,.32f,1),1.6f);
    private static final DustParticleOptions ICE=new DustParticleOptions(new Vector3f(.18f,.85f,1),1.46f);
    private static final RandomSource random=RandomSource.create();
    private static int current,previous=-1;
    private static SnowGoddess star;
    private static int scene(SnowGoddess q) {
        return q.isDeadOrDying()?3:q.inArrival()?1:q.transforming()?2:q.eclipse()?4:0;
    }
    private static int clock(SnowGoddess q,int which) {
        return switch(which){
            case 1->q.arrivalTicks();case 2->Math.round(q.transitionProgress()*SnowGoddess.TRANSITION_TICKS);
            case 3->q.departureTicks();default->q.tickCount;
        };
    }
    public static boolean cinematic(){return star!=null && current>0 && current<=3;}
    static void tick(Minecraft mc,SnowGoddess q) {
        if(mc.level==null || q==null || q.isRemoved())DivineCamera.reset();
        if(mc.isPaused())return;
        if(q==null||q.isRemoved()||mc.level==null){star=null;current=0;previous=-1;return;}
        int s=scene(q),n=clock(q,s);
        if(star!=q||current!=s) {
            DivineCamera.begin(mc,q,s,n);
            star=q;current=s;previous=Math.max(-1,n-2);
            if(s==4){sound(SoundEvents.WARDEN_SONIC_BOOM,.67f,.56f);sound(SoundEvents.BEACON_DEACTIVATE,.7f,.7f);}
        }
        if(n==previous)return;
        for(int k=max(previous+1,n-4);k<=n;k++)beat(s,k);
        previous=n;
        if(s==0 && !q.divine())return;
        int rate=s==0?2:s==4?3:s==3 && n>294 && n<334?94:14;
        rate=max(2,rate>>mc.options.particles().get().getId());
        for(int i=0;i<rate;i++) {
            double a=random.nextDouble()*2*PI, r=random.nextDouble(), y=random.nextDouble();
            double bloom=s==3?Ceremony.ease(294,351,n):0;
            double radius=(s==1?5.4:s==2?3.6:s==3?3.7+bloom*27:2.1)*sqrt(r);
            double height=(s==1?8.4:s==2?5.5:s==3?6.1+bloom*24:2.9);
            double dy=.026+random.nextDouble()*.12;
            double speed=.13;
            if(s==3 && n<300){speed=-.085;dy=.047;}
            if(s==3 && n>=300){speed=.75;dy=-.3;}
            if(s==2 && n<128){speed=-.073;dy=.128;}
            if(s==1)dy=-.18;
            q.level().addParticle(i%6==0?ParticleTypes.END_ROD:i%3==0?ParticleTypes.SNOWFLAKE:
                    (i%2==0||q.eclipse()?LILAC:ICE),true,q.getX()+radius*cos(a),
                    q.getY()+y*height,q.getZ()+radius*sin(a),
                    speed*cos(a)-.06*sin(a),dy,speed*sin(a)+.06*cos(a));
        }
    }

    private static void sound(SoundEvent event,float volume,float pitch){
        Minecraft.getInstance().getSoundManager().play(new SimpleSoundInstance(event.getLocation(),SoundSource.HOSTILE,
                volume,pitch,random,false,0,SoundInstance.Attenuation.NONE,0,0,0,true));
    }

    private static void beat(int s,int k) {
        if(s==1) {
            if(k==1)sound(SoundEvents.BEACON_ACTIVATE,.77f,.52f);
            if(k%24==8&&k<124)sound(SoundEvents.AMETHYST_CLUSTER_BREAK,.46f,.68f+k*.008f);
            if(k==52||k==91)sound(SoundEvents.ELYTRA_FLYING,.23f,.87f);
            if(k==122)sound(SoundEvents.ENDER_DRAGON_FLAP,.87f,.65f);
            if(k==132)sound(SoundEvents.WARDEN_SONIC_BOOM,.64f,.75f);
            if(k==156)sound(SoundEvents.BELL_RESONATE,.75f,.77f);
        } else if(s==2) {
            if(k==2)sound(SoundEvents.CONDUIT_ACTIVATE,.81f,.65f);
            if(k<124 && k%20==4)sound(SoundEvents.WARDEN_HEARTBEAT,.64f,.62f+.004f*k);
            if(k>=45&&k<131&&k%9==0)sound(SoundEvents.GLASS_BREAK,.31f,.54f+(k-45)*.012f);
            if(k==80)sound(SoundEvents.WARDEN_ROAR,.32f,.53f);
            if(k==127){sound(SoundEvents.GENERIC_EXPLODE,.87f,.65f);sound(SoundEvents.GLASS_BREAK,.79f,1.17f);}
            if(k==133||k==148)sound(SoundEvents.ENDER_DRAGON_FLAP,.83f,.58f);
            if(k==179)sound(SoundEvents.BELL_BLOCK,.96f,.53f);
            if(k==189){sound(SoundEvents.TRIDENT_THUNDER,.59f,.68f);sound(SoundEvents.BEACON_POWER_SELECT,.84f,.83f);}
        } else if(s==3) {
            if(k==1){sound(SoundEvents.ENDER_DRAGON_DEATH,.63f,.66f);sound(SoundEvents.CONDUIT_DEACTIVATE,.61f,.56f);}
            if(k<132&&k%28==11)sound(SoundEvents.WARDEN_HEARTBEAT,.54f,.74f-k*.0016f);
            if(k==70||k==120||k==174){sound(SoundEvents.IRON_GOLEM_DAMAGE,.86f,.52f);sound(SoundEvents.GLASS_BREAK,.65f,1);}
            if(k>80&&k<213&&k%12==0)sound(SoundEvents.AMETHYST_CLUSTER_BREAK,.4f,.74f+random.nextFloat()*.92f);
            if(k==203)sound(SoundEvents.WARDEN_SONIC_CHARGE,.87f,.5f);
            if(k>210&&k<277&&k%10==0)sound(SoundEvents.END_PORTAL_FRAME_FILL,.34f,.5f+(k-210)*.02f);
            if(k==300){sound(SoundEvents.WARDEN_SONIC_BOOM,.98f,.52f);sound(SoundEvents.GENERIC_EXPLODE,.77f,.79f);}
            if(k==309)sound(SoundEvents.LIGHTNING_BOLT_THUNDER,.68f,.63f);
            if(k==325)sound(SoundEvents.BELL_RESONATE,.83f,.69f);
            if(k>335 && k<425 && k%15==0)sound(SoundEvents.AMETHYST_BLOCK_CHIME,(438-k)*.006f,.83f+random.nextFloat()*.83f);
        }
    }

    static float wave(float tick,float at,float len){
        float x=(tick-at)/len;
        return x<0||x>1?0:(float)pow(1-x,2);
    }
    private static float shock(float t) {
        return switch(current){
            case 1 ->wave(t,128,25);
            case 2 ->wave(t,127,28)+.76f*wave(t,183,31);
            case 3 ->.33f*wave(t,70,17)+.4f*wave(t,120,23)+.58f*wave(t,174,20)+wave(t,300,55);
            default->0;
        };
    }
    @SubscribeEvent public static void tremor(ViewportEvent.ComputeCameraAngles e){
        if(!cinematic())return;
        var opt=Minecraft.getInstance().options;
        float t=clock(star,current)+(float)e.getPartialTick();
        DivineCamera.track(e,star,current,t);
        float v=shock(t)*opt.damageTiltStrength().get().floatValue()*opt.screenEffectScale().get().floatValue();
        if(v<=0)return;
        e.setRoll(e.getRoll()+v*Mth.sin(t*.87f)*1.85f);
        e.setPitch(e.getPitch()+v*Mth.sin(t*2.07f)*1.24f);
        e.setYaw(e.getYaw()+v*Mth.sin(t*1.87f)*.85f);
    }
    @SubscribeEvent public static void field(ViewportEvent.ComputeFov e){
        if(!cinematic()||!e.usedConfiguredFov())return;
        var opt=Minecraft.getInstance().options;
        float t=clock(star,current)+(float)e.getPartialTick();
        float pull=current==3?Ceremony.ease(210,286,t)*Ceremony.ease(306,295,t):0;
        e.setFOV(DivineCamera.lens(star,current,t,e.getFOV())*(1+opt.fovEffectScale().get()*opt.screenEffectScale().get()*(shock(t)*.17-pull*.11)));
    }
    private static int alpha(int color,float a){return (Mth.clamp((int)(a*255),0,255)<<24)|(color&0xffffff);}
    private static void wash(GuiGraphics g,int color,float a){
        if(a>.02)g.fill(0,0,g.guiWidth(),g.guiHeight(),alpha(color,a));
    }
    static void veil(Minecraft mc,SnowGoddess q,GuiGraphics g,float partial){
        int s=scene(q);
        if(s==0)return;
        int w=g.guiWidth(),h=g.guiHeight();
        float t=clock(q,s)+partial,intensity=mc.options.screenEffectScale().get().floatValue();
        if(intensity<=.01)return;
        if(s==4){
            g.fillGradient(0,0,w,h/4,alpha(0x441159,.47f*intensity),0x00441159);
            g.fillGradient(0,h*3/4,w,h,0x00441159,alpha(0x440d68,.34f*intensity));return;
        }
        float progress=t/(s==1?180:s==2?220:440);
        float fade=Ceremony.ease(0,.08,progress)*Ceremony.ease(1,.89,progress)*intensity;
        float impact=shock(t)*intensity;
        float eclipse=s==3?Ceremony.ease(174,275,t)*Ceremony.ease(317,299,t):0;
        wash(g,s==3?0x170a44:0x063065,.19f*fade);
        wash(g,0x040020,eclipse*.63f*intensity);
        RenderSystem.enableBlend();RenderSystem.defaultBlendFunc();
        g.setColor(.55f,.83f,1f,(.47f+.24f*Mth.sin(.065f*t))*fade);
        g.blit(FROST,0,0,w,h,0,0,256,256,256,256);
        g.setColor(1,1,1,1);
        RenderSystem.disableBlend();
        // Fragments sweep radially, staying outside the central aiming area.
        g.pose().pushPose();g.pose().translate(w*.5f,h*.5f,0);
        int total=mc.options.particles().get().getId()==2?25:76;
        for(int i=0;i<total;i++){
            float a=i*2.39996f;
            float r=(float)((i*.137+t*(.0045f+.0009f*(i%7)))%1);
            if(s==3 && t<300)r=1-r;
            float rad=(.19f+.54f*r)*h;
            float x=Mth.cos(a)*rad*w/h,y=Mth.sin(a)*rad;
            float f=fade*Mth.sin(r*Mth.PI);
            if(f<.075f)continue;
            int length=1+(int)(impact*r*42)+i%4;
            g.pose().pushPose();g.pose().translate(x,y,0);g.pose().mulPose(Axis.ZP.rotation(a));
            g.fill(0,0,length,1,alpha(i%3==0?0x80d9ff:0xffffff,.86f*f));
            g.pose().popPose();
        }
        g.pose().popPose();
        wash(g,0xe3fbff,impact*.62f);
        int bars=(int)(h*.055f*fade);
        g.fill(0,0,w,bars,0xe2081023);g.fill(0,h-bars,w,h,0xe2081023);
        String key=s==1?"arrival":s==2?(t<128?"cocoon":"awaken"):(t<175?"fracture":t<300?"silence":"afterglow");
        if(fade>.12f)g.drawCenteredString(mc.font,ThroneHud.tr(key),w/2,h-bars-16,alpha(0xd6ffff,fade));
    }
    private DivineFinale(){}
}
