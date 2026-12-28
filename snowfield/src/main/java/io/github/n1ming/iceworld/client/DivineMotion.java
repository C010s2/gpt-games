package io.github.n1ming.iceworld.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import io.github.n1ming.iceworld.boss.DivineCast;
import io.github.n1ming.iceworld.boss.SnowGoddess;
import net.minecraft.util.Mth;

import static io.github.n1ming.iceworld.client.Ceremony.ease;
import static net.minecraft.util.Mth.cos;
import static net.minecraft.util.Mth.sin;

/** Frame-local poses for the articulated dancer. Positive local heights point up, forward is -Z. */
final class DivineMotion {
    private final Hand right=new Hand(), left=new Hand();
    private float age,turn,nod,lean,twist,bank,spin,speed,fold,reach,rise;
    private float up,drop,point,sweep,slash,stance;
    private float toolPitch, toolYaw, toolRoll;
    private boolean staff,blade;
    float runes,clock,fracture,assembly;
    float wing,t;
    boolean midnight,dying,mirror;

    void sample(SnowGoddess q,float time,float yaw,float pitch,float swing,boolean reflection,float strike){
        mirror=reflection;
        midnight=q.eclipse()&&!mirror;
        age=time;
        float partial=Mth.clamp(time-q.tickCount,0,1);
        turn=Mth.clamp(yaw,-48,48)*Mth.DEG_TO_RAD;
        nod=Mth.clamp(pitch,-26,26)*Mth.DEG_TO_RAD;
        dying=q.isDeadOrDying();
        int phase=dying?3:q.inArrival()?1:q.transforming()?2:0;
        t=switch(phase){
            case 1 -> (q.arrivalTicks()+partial)/q.arrivalDuration();
            case 2 -> q.transitionProgress()+partial/SnowGoddess.TRANSITION_TICKS;
            case 3 -> (q.departureTicks()+partial)/q.departureDuration();
            default -> 0;
        };
        rise=Ceremony.lift(phase,t);
        speed=phase!=0||mirror?0:Mth.clamp((float)Math.hypot(q.getX()-q.xo,q.getZ()-q.zo)*2.45f,0,1);
        // A dash moves the entity as much as two blocks per tick. It is not
        // walking speed, so it must not drive the idle lean during the same pose.
        if(q.currentCast()!=null || q.staffTicks()>=0)speed*=.16f;
        float drift=sin(age*.118f), sway=sin(age*.084f);
        lean=.035f*drift+speed*.14f;
        twist=.075f+.044f*sway;
        bank=.025f*drift+speed*.045f*cos(age*.143f);
        sweep=0;slash=0;spin=0;reach=0;stance=0;
        up=.39f+.095f*drift;
        drop=.12f+.08f*sway;
        point=.24f;
        wing=q.divine()?1:0;
        fold=.10f+.36f*speed;
        clock=time;
        blade=q.divine()||mirror;
        staff=!blade;
        fracture=0;assembly=1;runes=0;
        toolPitch=staff?.11f:1.86f-.11f*drift;
        toolYaw=staff?.11f:.77f+.16f*sway;
        toolRoll=staff?-.15f+.04f*sway:-.21f;
        if(staff)right.set(-.18f,.48f+.05f*sway,.11f,-.79f,-.21f);
        else right.set(-.16f+.39f*speed,.39f+.13f*sway,.12f,-.64f+.38f*speed,-.14f);
        left.set(.05f+.54f*speed,.53f-.15f*sway,-.19f,-.22f,.34f);
        if(phase!=0){
            ceremony(phase);
        } else if(mirror){
            wing=0;
            sword(strike,1);
        } else if(staff){
            float tick=q.staffTicks();
            if(tick<0)return;
            tick+=partial;
            float draw=ease(0,5,tick)*ease(9,5,tick);
            float fire=ease(4,7,tick)*ease(14,9,tick);
            runes=ease(0,5,tick)*ease(14,8,tick);
            right.mix(draw,-.56f,.8f,.24f,-1.12f,-.32f);
            right.mix(fire,-1.46f,.18f,-.09f,-.21f,.29f);
            left.mix(runes,.34f,.99f,-.28f,-.15f,.27f);
            toolPitch+=.81f*fire-.18f*draw;
            toolYaw-=.12f*fire;
            toolRoll-=.15f*draw;
            twist+=.14f*draw-.14f*fire;
            lean+=.13f*fire-.08f*draw;
            nod-=.18f*draw;
            up+=.23f*draw;
        } else if(q.currentCast()!=null){
            cast(q.currentCast(),q.spellTicks()+partial,q.shieldFlash());
        } else if(swing>0){
            right.mix(swing,-1.55f,.05f,-.06f,-.06f,.19f);
            left.mix(swing,.68f,.86f,0,-.34f,0);
            twist-=swing*.59f;
            lean+=swing*.28f;
            up+=swing*.25f;
        }
    }

    private void ceremony(int stage){
        turn=0;
        float unfurl;
        if(stage==1){
            unfurl=ease(.18,.55,t);
            float land=ease(.63,.81,t)*ease(.98,.84,t);
            spin=-Mth.TWO_PI*(1-ease(.025,.63,t));
            nod=.48f*(1-unfurl)-.18f*unfurl+.47f*land;
            bank=.25f*sin(t*6.4f)*unfurl;
            up=.89f-.52f*unfurl+.52f*land;
            lean=.28f*land;
            wing=0;
            runes=ease(.16,.49,t)*ease(.85,.62,t);
            toolPitch=.16f+.48f*land;
            toolRoll=-.18f-.73f*runes;
            right.set(-.42f,.42f,.19f,-1.18f,-.13f);
            left.set(-.65f,-.29f,-.78f,-1.58f,-.15f);
            right.mix(unfurl,-.48f,1.53f,-.12f,-.18f,.58f);
            left.mix(unfurl,-.21f,1.38f,-.18f,-.21f,.58f);
            right.mix(ease(.61,.85,t),-.16f,.35f,.11f,-.65f,.16f);
            left.mix(ease(.61,.85,t),.05f,.52f,-.19f,-.22f,.34f);
        }else if(stage==2){
            float curl=ease(.01,.26,t)*ease(.61,.50,t);
            unfurl=ease(.5,.68,t);
            float crest=unfurl*ease(.94,.71,t);
            spin=Mth.TWO_PI*ease(.15,.635,t);
            lean=.42f*curl-.21f*crest;
            bank=sin(t*9.82f)*.14f*curl;
            wing=ease(.49,.71,t);
            staff=t<.43f;
            blade=t>=.48f;
            fracture=ease(.14,.43,t);
            assembly=ease(.48,.70,t);
            runes=ease(0,.14,t)*ease(.31,.16,t);
            toolPitch=staff?.16f+.44f*fracture:.17f+1.69f*ease(.72,.96,t);
            toolYaw=staff?.19f:.77f*ease(.68,.93,t);
            toolRoll=staff?-.28f:-.31f-.67f*crest;
            fold=1.17f*curl;
            reach=crest;
            up+=.81f*curl-.29f*crest;
            drop+=.43f*curl;
            nod=.75f*curl-.49f*crest;
            right.mix(curl,-.77f,.67f,-.04f,-1.38f,.23f);
            left.mix(curl,-.52f,-.36f,.32f,-1.95f,.19f);
            right.mix(unfurl,-.13f-2.52f*crest,.39f+.86f*crest,-.17f,-.58f+.5f*crest,.29f);
            left.mix(unfurl,.04f-1.81f*crest,.51f+.78f*crest,-.13f,-.25f,.43f);
        }else{
            float gather=ease(0,.28,t);
            float release=ease(.31,.5,t);
            spin=.47f*sin(9*t)+Mth.TWO_PI*ease(.405,.677,t);
            lean=.39f*gather-.69f*release;
            nod=.61f*gather-1.15f*release;
            up+=.48f*gather-.72f*release;
            wing=blade?1-ease(.28,.59,t):0;
            fracture=ease(.12,.44,t);
            assembly=1-fracture;
            toolPitch=blade?1.7f-1.42f*gather:.15f;
            toolYaw=.88f*(1-gather);
            fold=ease(.18,.48,t);
            right.mix(gather,-.53f,-.13f,-.15f,-1.95f,.12f);
            left.mix(gather,-.55f,-.18f,.23f,-1.83f,.09f);
            right.mix(release,-2.4f,1.43f,-.37f,-.11f,.55f);
            left.mix(release,-2.05f,1.26f,.11f,-.24f,.25f);
        }
    }

    private void cast(DivineCast plan,float tick,int flash){
        float offset=tick-plan.windup();
        float wind=ease(0,.82*plan.windup(),tick);
        float hold=wind*ease(plan.duration(),plan.duration()-14,tick);
        float hit=ease(-6,1,offset)*ease(15,1,offset);
        switch(plan.spell()){
            case BLIZZARD -> {
                // Draw snow upwards. Each volley is conducted with a downward flick.
                float wave=offset< -5?0:Math.max(0,cos(offset*Mth.TWO_PI/12));
                wave*=ease(-5,0,offset)*ease(72,61,offset);
                nod-=.25f*hold-.17f*wave;
                bank-=.039f*hold;
                right.mix(hold,-2.46f+1.11f*wave,.42f,.13f,-.12f,.48f-.85f*wave);
                left.mix(hold,-.53f,1.45f,.09f,-.33f,.33f);
                up+=.43f*hold;
                reach=hold;
                toolPitch=Mth.lerp(hold,toolPitch,.1f+1.06f*wave);
                toolYaw=Mth.lerp(hold,toolYaw,.22f);
                toolRoll-=.36f*hold;
            }
            case MIRRORS -> {
                float open=ease(.18,.95,wind);
                spin=Mth.TWO_PI*ease(0,plan.windup(),tick);
                right.mix(hold,-.45f,1.36f*open,.14f,-.41f,.62f);
                left.mix(hold,-.34f,1.45f*open,-.23f,-.29f,.61f);
                bank-=.052f*hold;
                reach=hold;
                twist+=.20f*hold*sin(offset*.224f);
                toolPitch-=.42f*hold;
                toolYaw+=.66f*hold;
            }
            case AEGIS -> {
                float brace=ease(0,9,tick)*ease(12,0,offset);
                float pulse=Mth.clamp(flash/7f,0,1);
                right.mix(brace,-.91f+.38f*pulse,.12f,.28f,-.76f,.85f);
                left.mix(brace,-1.38f+.38f*pulse,.11f,-.22f,-.29f,.85f);
                lean-=pulse*.064f;
                twist-=brace*.14f;
                fold+=.41f*brace;
                up+=.41f*brace;
                toolPitch=Mth.lerp(brace,toolPitch,.15f+.36f*pulse);
                toolYaw-=.48f*brace;
                toolRoll+=.38f*brace;
            }
            case DANCE -> {
                float prep=ease(0,9,tick)*ease(0,-6,offset);

                float rem=offset<7?offset:offset<21?offset-14:offset-28;
                sword(rem,offset<7?1:offset<21?-1:1);
                right.mix(prep,-1.83f,.52f,-.85f,-.69f,.11f);
                toolPitch-=.78f*prep;
            }
            case COMETS, NIGHT, ECLIPSE, GRAVITY, PILLARS -> {
                // The empty hand lifts the sky while the blade stays beyond her right shoulder.
                float height=switch(plan.spell()){
                    case ECLIPSE, NIGHT -> 1f;
                    case PILLARS -> .42f;
                    case GRAVITY -> .24f;
                    default -> .73f;
                };
                right.mix(hold,-1.17f-height*.91f,.60f,.22f,-.43f,.2f);
                left.mix(hold,-1.85f-height*.57f,.48f,-.27f,-.33f,.23f);
                left.mix(hit,-1.07f,.29f,.13f,-.20f,.12f);
                right.mix(hit,-1.38f,.36f,-.16f,-.23f,.20f);
                nod+=hold*(-.23f*height)+hit*.21f;
                up+=.24f*hold;reach=hold;
                twist-=.22f*hold-.28f*hit;
                toolPitch=Mth.lerp(hold,toolPitch,.27f+.92f*hit);
                toolRoll-=.18f*hold;
            }
            case HALO, TEMPEST, TIDES, AVALANCHE -> {
                float release=ease(-7,3,offset)*ease(plan.duration(),plan.duration()-12,tick);
                right.mix(hold,-.66f,.56f,.16f,-1.32f,.31f);
                left.mix(hold,-.68f,.09f,.36f,-1.28f,.21f);
                right.mix(release,-.19f,1.32f,.09f,-.25f,.28f);
                left.mix(release,-.13f,1.34f,-.16f,-.20f,.23f);
                lean+=.11f*hold-.19f*release;
                reach=release;
                toolPitch=Mth.lerp(hold,toolPitch,.31f+1.15f*release);
                toolYaw+=.34f*release;
                drop+=.15f*release;
            }
            default -> {
                float side=plan.spell()==DivineCast.Spell.FISSURE?-1:1;
                right.mix(hold,-1.26f,.72f,.25f,-.86f,.12f);
                left.mix(hold,-.68f,1.04f,-.19f,-.33f,.30f);
                right.mix(hit,-1.52f,.27f,-.22f,-.08f,.13f);
                left.mix(hit,.14f,1.02f,.11f,-.21f,.29f);
                lean+=hit*.18f;
                twist+=side*(.27f*hold-.55f*hit);
                up+=hold*.19f;
                toolPitch=Mth.lerp(hold,toolPitch,.54f+1.02f*hit);
                toolYaw+=side*(.27f*hold-.52f*hit);
            }
        }
        // Keep the floating body's axis stable. The shoulders and hand arcs
        // carry the motion, without pushing the head off the pelvis.
        bank=Mth.clamp(bank,-.082f,.082f);
        lean=Mth.clamp(lean,-.17f,.26f);
        twist=Mth.clamp(twist,-.42f,.42f);
        nod=Mth.clamp(nod,-.37f,.39f);
    }
    private void sword(float age,float side){
        blade=true;
        // Complete each stroke in fourteen ticks. Both ends return to guard
        // so the next alternating stroke cannot snap the spine or weapon.
        float gather=ease(-7,-4,age)*ease(7,3,age);
        float lunge=ease(-5,-1,age)*ease(6,1,age);
        float arc=ease(-4,1,age);
        slash=side*(2*arc-1)*gather;
        twist-=slash*.39f;
        toolYaw=Mth.lerp(gather,toolYaw,.44f)-.57f*slash;
        toolPitch=Mth.lerp(gather,toolPitch,1.36f)+.32f*slash;
        toolRoll+=.12f*slash;
        bank+=.053f*side*lunge;
        lean+=.21f*lunge;
        right.mix(gather,-1.53f-.22f*(1-arc),.36f,-.56f*slash,-.17f,.11f);
        left.mix(gather,.65f,.77f,-.31f,-.24f,.23f);
        sweep=.62f*lunge;
        up+=.24f*gather;
        drop+=.34f*lunge;
        stance+=.12f*gather;
        fold+=.52f*lunge;
    }
    private static final class Hand {
        float lift,spread,twist,elbow,wrist;
        void set(float a,float b,float c,float d,float e){lift=a;spread=b;twist=c;elbow=d;wrist=e;}
        void mix(float f,float a,float b,float c,float d,float e){
            set(Mth.lerp(f,lift,a),Mth.lerp(f,spread,b),Mth.lerp(f,twist,c),Mth.lerp(f,elbow,d),Mth.lerp(f,wrist,e));
        }
    }
    private static void pivot(PoseStack p,float x,float h,float z,float rx,float ry,float rz){
        p.translate(x,-h,z);
        if(ry!=0)p.mulPose(Axis.YP.rotation(ry));
        if(rz!=0)p.mulPose(Axis.ZP.rotation(rz));
        if(rx!=0)p.mulPose(Axis.XP.rotation(rx));
        p.translate(-x,h,-z);
    }
    private void sleeve(PoseStack p,float sign,Hand a,String bone){
        float x=sign*3.97f;
        pivot(p,x,23.14f,0,a.lift,a.twist,-sign*a.spread);
        if(bone.startsWith("arm"))return;
        pivot(p,x,18.67f,0,a.elbow,0,0);
        if(bone.startsWith("fore"))return;
        pivot(p,x,14.33f,0,a.wrist,0,-sign*.11f);
        if(bone.equals("staff") || bone.equals("shard")){
            // Cancel wrist orientation only. The grip still follows the sampled elbow
            // and wrist, while the tip follows a separate, deliberate arc.
            p.translate(x,-13.61f,0);
            p.mulPose(Axis.XP.rotation(-a.wrist));
            p.mulPose(Axis.ZP.rotation(sign*.11f));
            p.mulPose(Axis.XP.rotation(-a.elbow-a.lift));
            p.mulPose(Axis.ZP.rotation(sign*a.spread));
            p.mulPose(Axis.YP.rotation(-a.twist));
            p.mulPose(Axis.YP.rotation(toolYaw));
            p.mulPose(Axis.XP.rotation(toolPitch));
            p.mulPose(Axis.ZP.rotation(toolRoll));
            p.translate(bone.equals("staff")?21.75f:-21.75f,13.61f,0);
        }
    }
    void focus(PoseStack p){
        p.translate(-21.75f,-27.27f,0);
        p.mulPose(Axis.ZP.rotation(-toolRoll));
        p.mulPose(Axis.XP.rotation(-toolPitch));
        p.translate(0,0,-.83f);
    }
    boolean visible(String key){
        if(key.equals("shard"))return blade;
        if(key.equals("staff"))return staff;
        if(key.equals("veil"))return midnight;
        if(key.equals("halo")||key.startsWith("wing"))return wing>.012f;
        return true;
    }
    void body(PoseStack p,float size) {
        p.translate(0,-rise,0);
        p.scale(size,size,size);
        p.mulPose(Axis.YP.rotation(spin));
        pivot(p,0,15,0,lean*.33f,0,bank);
        if(dying){
            float shrink=Math.max(.001f,1-ease(.48,.681,t));
            p.translate(0,-17.6,0);
            p.scale(shrink,shrink,shrink);
            p.translate(0,17.6,0);
        }
    }
    void bone(PoseStack p,String key){
        boolean r=key.endsWith("R")||key.equals("shard")||key.equals("staff");
        float s=r?-1:1;
        float trail=.13f*sin(age*.12f+s)+.58f*speed+.51f*sweep;
        if(key.startsWith("leg")||key.startsWith("shin")||key.startsWith("foot")){
            float kick=r?-up:drop;
            pivot(p,s*1.69f,15.05f,0,kick,.09f*s,-s*(.033f+stance));
            if(key.startsWith("leg"))return;
            float knee=r?.31f+.87f*up:.16f+.22f*drop;
            pivot(p,s*1.77f,8.05f,0,knee,0,0);
            if(key.startsWith("foot"))pivot(p,s*1.77f,1.72f,0,point+(r?.26f:.11f),0,0);
            return;
        }
        if(key.startsWith("skirt")){
            pivot(p,s*2.31f,16,0,.17f+.41f*trail+.38f*drop,.12f*s,-s*(.11f+.088f*sin(age*.083f+s)+stance));
            return;
        }
        pivot(p,0,17.25f,0,lean*.67f,twist,0);
        switch(key){
            case "head","veil" -> pivot(p,0,24.8f,0,nod-lean*.69f,turn-twist*.81f,-.76f*bank);
            case "armL","armR","foreR","foreL","handR","handL","shard","staff" -> sleeve(p,s,r?right:left,key);
            case "tailL","tailR" -> pivot(p,s*1.26f,26.3f,2.92f,.10f+.52f*trail,.11f*sin(age*.11f)-twist*.21f,-s*.13f);
            case "scarfL","scarfR","tipL","tipR" -> {
                pivot(p,s*1.72f,17.54f,1.64f,.28f+.8f*trail,-twist*.53f,-s*(.21f+.17f*sin(age*.13f)));
                if(key.startsWith("tip"))pivot(p,s*6.79f,11.49f,3.49f,.14f+.41f*cos(age*.15f+s),s*.38f,-s*(.49f+.38f*cos(age*.11f)));
            }
            case "halo" -> pivot(p,0,24.9f,8.1f,-lean*.6f,-twist*.32f,.021f*age);
            case "wingL","wingR" -> {
                float tilt=.09f+.076f*sin(age*.126f)+.16f*reach;
                float fan=wing;
                p.translate(0,-19,3);
                p.mulPose(Axis.YP.rotation(-s*(.18f+fold+.125f*sin(.16f*age))));
                p.mulPose(Axis.ZP.rotation(-s*tilt));
                p.scale(.85f*fan,.91f*fan,fan);
                p.translate(0,19,-3);
            }
        }
    }
}
