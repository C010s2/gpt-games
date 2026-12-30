package io.github.n1ming.iceworld.client;

import net.minecraft.client.Minecraft;
import net.minecraft.world.phys.Vec3;
import static java.lang.Math.*;

/** World-space choreography in game ticks. No render-frame counters or target previews. */
final class PhotonScore {
    private static final double TAU=2*PI;
    private static final Vec3 UP=new Vec3(0,1,0);
    private static final int PEARL=0xdfffff;
    private final PhotonStage stage;
    private final String family, action;
    private final double time, t, size, fade;
    private final Vec3 origin, front, side, up;
    private final int base, edge, jewel;

    static String variant(String cue) {
        if (cue.endsWith("_in") || cue.endsWith("_out") || cue.equals("divine_shift")) return "";
        return cue.endsWith("_hit") || cue.endsWith("_rainfall") || cue.endsWith("_melee") || cue.endsWith("_flight") ? "impact" : "cast";
    }

    static void sample(PhotonStage stage,String cue,int age,int duration,Vec3 pos,Vec3 dir,float radius,int color) {
        var frame=new PhotonScore(stage,cue,age,duration,pos,dir,radius,color);
        switch (frame.family) {
            case "armory" -> frame.weapon();
            case "bow" -> frame.bow();
            default -> {
                if (variant(cue).isEmpty()) frame.ceremony();
                else frame.spell();
            }
        }
    }

    private PhotonScore(PhotonStage stage,String cue,int age,int duration,Vec3 pos,Vec3 dir,float radius,int color) {
        this.stage=stage;
        int split=cue.indexOf('_');
        family=cue.substring(0,split);
        action=cue.substring(split+1);
        time=age;
        t=(double)age/max(1,duration-1);
        size=max(.1,radius);
        origin=pos;
        front=dir;
        side=front.cross(abs(front.y)>.98?new Vec3(0,0,1):UP).normalize();
        up=side.cross(front).normalize();
        boolean instant=action.equals("flight") || action.equals("rainfall") || action.equals("hit") || action.equals("melee") || action.equals("release");
        double attack=instant ? 1 : ease(-1,min(9,duration*.14),time);
        fade=attack*(1-ease(duration-min(25,duration*.32),duration,time));
        base=switch (family) {
            case "frost" -> 0x59c6ff;
            case "royal" -> 0x6176ff;
            case "wyrm" -> 0x47efab;
            case "bell" -> 0xff9b3e;
            case "rose" -> 0xff5594;
            case "prism" -> 0xae75ff;
            case "armory" -> color;
            default -> 0x3ce5ff;
        };
        edge=switch(family) {
            case "frost" -> 0x3062d9;
            case "royal","bell" -> 0xffdf75;
            case "wyrm" -> 0x1485b4;
            case "rose" -> 0x9c3cb7;
            case "prism" -> 0x60f5ff;
            case "armory" -> ((base>>16)&255)>(base&255)?0xff8128:0x756aff;
            default -> 0x7c60ff;
        };
        jewel=family.equals("divine")?0xffd889:PEARL;
    }

    private static int mix(int a,int b,double u) {
        int result=0;
        for(int shift=0;shift<=16;shift+=8) {
            int from=(a>>shift)&255, to=(b>>shift)&255;
            result|=(int)round(from+(to-from)*u)<<shift;
        }
        return result;
    }
    private static double ease(double lo,double hi,double x) {
        double v=max(0,min(1,(x-lo)/(hi-lo)));
        return v*v*(3-2*v);
    }
    private static double pulse(double a,double b,double c,double x) {
        return ease(a,b,x)*(1-ease(b,c,x));
    }
    private static Vec3 radial(double a,double r,double height) {
        return new Vec3(r*cos(a),height,r*sin(a));
    }
    private Vec3 plane(double a,double r) {
        return side.scale(r*cos(a)).add(up.scale(r*sin(a)));
    }
    private void disk(Vec3 p,double r,double bank,double yaw,double spin,double alpha) {
        stage.seal(0,p,r,bank,yaw,spin,base,fade*alpha);
        stage.seal(1,p.add(0,.027,0),r*(.71+.053*sin(time*.18)),bank,yaw,-spin*1.38,edge,fade*alpha*.79);
    }
    private void corona(int i,Vec3 pos,double star,double light) {
        int tint=switch(i%3) {case 0->base;case 1->edge;default->jewel;};
        stage.arc(i,pos,tint,fade*light,star*(.88+.18*cos(time*.46+i)),.16*time+i);
    }

    static double afterglowHeight(double t) {
        return 1.25*ease(.63,.81,t)-ease(.735,.89,t)*(2.2+3.0*ease(.865,1,t));
    }

    // Birth, ascension and death use the actor's lifted feet. Moving rings collapse before the release.
    private void ceremony() {
        boolean death=action.equals("out"), shift=action.equals("shift");
        double open=ease(-.06,.25,t);
        double gather=death?pulse(.32,.62,.74,t):shift?pulse(.16,.48,.63,t):pulse(.18,.47,.69,t);
        double burst=death?ease(.63,.81,t):shift?ease(.48,.70,t):ease(.49,.76,t);
        double wash=1-ease(.79,1,t);
        double flash=death?pulse(.6,.69,.82,t):shift?pulse(.46,.56,.68,t):pulse(.43,.62,.74,t);
        double orbit=size*(.22+.57*open-.61*gather+burst*(death?1.07:.47))* (.53+.47*wash);
        double speed=death?.048:shift?.084:.095;
        double angle=time*speed+gather*1.55+burst*4.4;
        double center=switch (family) {
            case "frost" -> 10;
            case "wyrm" -> 2.8;
            case "bell","prism" -> 2.1;
            default -> 1.04;
        };
        boolean divine=family.equals("divine");
        // In the final seconds, pull the far-reaching trails back through six petals
        // and let a single snow crystal settle onto the empty dais.
        double echo=death && divine?ease(.735,.89,t):0;
        double fall=death && divine?ease(.865,1,t):0;
        double rise=shift?.58*gather:death?(divine?afterglowHeight(t):1.25*burst):1.4*(1-open);
        if (divine) {
            orbit=orbit*(1-echo)+(2.65-2.43*fall)*echo;
            angle+=echo*2.8;
        }
        Vec3 heart=origin.add(0,center+rise,0);
        // The goddess can die facing away from the observer. Open the last
        // six petals in the plane of the moving camera, independent of body yaw.
        Vec3 normal=front;
        if (divine) {
            Vec3 toward=Minecraft.getInstance().gameRenderer.getMainCamera().getPosition().subtract(heart);
            if (toward.horizontalDistanceSqr()>.001) normal=new Vec3(toward.x,0,toward.z).normalize();
        }
        Vec3 across=UP.cross(normal);
        double field=size*(.24+.95*open-.8*gather+burst*(death?1.6:.29));
        double roll=.022*time+burst*1.7;
        stage.seal(0,origin.add(0,.18+rise*.18,0),field,PI*.5,0,roll,base,fade*(.73-.44*burst)*(1-echo));
        stage.seal(1,heart.add(normal.scale(-.65)),field*(.57+.18*sin(PI*t))*(1-echo)+echo*(2.7-2.46*fall),
                .26*sin(time*.052)*(1-echo),atan2(normal.x,normal.z),-roll,mix(edge,base,echo),fade*(.38+.32*flash+.6*echo));
        stage.jewel(heart,size*(.045+.16*gather+.29*flash+.11*echo),angle,jewel,fade*(.24+.54*flash+.53*echo));
        for (int i=0;i<stage.threads();i++) {
            double lane=TAU*i/stage.threads();
            double a=lane+angle, h=sin(a*1.65+lane);
            double r=orbit*(1+.074*h);
            Vec3 head=switch (family) {
                case "frost" -> origin.add(radial(a*.57+lane,r,1+(death?1-t:t)*25+1.2*h));
                case "royal" -> heart.add(plane(a,r)).add(front.scale(sin(a*2)*r*.31));
                case "wyrm" -> heart.add(radial(a*.92,r*(.6+.43*cos(a*2)),sin(2*a)*r*.64));
                case "bell" -> origin.add(radial(lane+angle*.52,r,.34+(1+cos(angle+i*PI))*r*.48));
                case "rose" -> heart.add(radial(a,r*(.68+.29*cos(3.5*a)),r*.41*h));
                case "prism" -> heart.add(radial(a,r*abs(cos(a)),r*sin(a)));
                default -> {
                    // Six tips leave the descending crown, braid, then climb in two banks.
                    double tilt=(i%2==0?1:-1)*(.23+.52*gather+.28*burst);
                    double y=r*sin(a)*sin(tilt)+(death?burst*2.7*sin(lane+.6):.55*h);
                    Vec3 path=heart.add(r*cos(a),y,r*sin(a)*cos(tilt));
                    double span=r*(.79+.17*cos(6*a));
                    Vec3 petal=heart.add(across.scale(span*cos(a))).add(0,span*sin(a),0)
                            .add(normal.scale(.23*sin(a*2)));
                    yield path.lerp(petal,echo);
                }
            };
            corona(i,head,min(1.2,.085*size)*(1+flash),.74-.31*burst+.26*flash+.37*echo);
        }
        for(int i=0;i<stage.fragments();i++) {
            double cycle=(time/(30+3*(i%7))+i*.61803399)%1;
            double a=2.4*i+.47*angle+cycle;
            double r=size*(.12+.95*(1-cycle))*(1-.7*gather)+burst*cycle*size*1.6;
            double lift=(death?cycle:1-cycle)*(1.4+size*.71);
            Vec3 p=origin.add(radial(a,r,lift+rise+.13));
            if (echo>0) p=p.lerp(heart.add(radial(a,1.7*(1-cycle)+.18,3.7*(1-cycle))),echo);
            stage.shard(i,p,(.07+.021*size)*(1+.55*flash),-a*.45+i,
                    i%5==1?jewel:i%2==0?base:edge,fade*sin(PI*cycle)*.92);
        }
    }

    private void bow() {
        boolean draw=action.equals("draw"), hit=action.equals("hit"), flying=action.equals("flight");
        double pull=ease(0,20,time);
        double spin=time*(draw?.117:.34)+pull*1.77;
        double r=size*(draw?1.33-.56*pull+.045*sin(time*.29):flying?1:.23+.99*(1-pow(1-t,3)));
        double yaw=atan2(front.x,front.z), bank=-asin(max(-1,min(1,front.y)));
        if (!flying) disk(origin,r,hit?PI*.5:bank,hit?0:yaw,spin*.53,draw?.39+.37*pull:.78);
        stage.jewel(origin,r*(draw?.12:.54),spin,PEARL,fade*(draw?.22:.79));
        for(int i=0;i<stage.threads();i++) {
            double a=spin+i*TAU/stage.threads();
            Vec3 p=hit?radial(a,r,.38*sin(PI*t)):plane(a,r).add(front.scale(r*.28*sin(a*2)));
            corona(i,origin.add(p),flying?.115:.13+.07*pull,.64+.21*pull);
        }
        for(int i=0;i<stage.fragments();i++) {
            double q=(time/16+i*.618)%1;
            double a=2.4*i+spin*.43;
            Vec3 offset=hit ? radial(a,r*(.41+.58*q),size*(.16+.45*q)*sin(PI*t)) :
                    plane(a,r*(1.15-.59*q)).add(front.scale(size*(draw?q-.77:-2.2*q)));
            stage.shard(i,origin.add(offset),flying?.068:.059+.031*pull,-a, i%2==1?edge:base,fade*sin(q*PI));
        }
    }

    private void spell() {
        boolean staff=action.equals("staff");
        boolean rain=action.startsWith("rain"), shield=action.equals("shield"), flight=action.equals("flight");
        boolean impact=action.equals("hit") || action.equals("rainfall");
        boolean dark=action.equals("eclipse"), mirror=action.equals("mirror"), dash=action.equals("blink");
        double gather=pulse(.08,.7,1,t);
        double thrust=1-pow(1-t,3);
        double turn=time*(shield?.138:dark?-.128:.21)+2.6*thrust;
        double r=size*(impact?.22+thrust*.86:flight?.72:shield?.94+.06*cos(time*.32):
                rain?.7+.27*sin(.22*time):.9-.48*gather+.07*sin(time*.4));
        if (staff) {
            double flare=pulse(.22,.55,.98,t);
            double bloom=size*(.52+.65*thrust);
            double face=atan2(front.x,front.z);
            disk(origin,bloom,.11*cos(turn),face,turn*.28,.87);
            stage.jewel(origin,.09+.23*flare,turn,jewel,fade*.75);
            for(int i=0;i<stage.threads();i++) {
                double a=TAU*i/stage.threads()+turn*.86;
                Vec3 tip=origin.add(plane(a,bloom*(.86+.34*cos(PI*t)))).add(front.scale(.14*sin(a)));
                corona(i,tip,.108,.77);
            }
            for(int i=0;i<stage.fragments();i++) {
                double a=2.4*i+.28*turn;
                Vec3 p=origin.add(plane(a,bloom*(1.34-.63*flare))).add(front.scale(.67*thrust));
                stage.shard(i,p,.061,-a,jewel,fade*.76);
            }
            return;
        }
        if (!flight) {
            if (shield) {
                stage.seal(0,origin,r,PI*.5+.62*cos(turn*.55),0,turn,base,fade*.8);
                stage.seal(1,origin,r,.62*sin(turn*.55),turn*.47,-turn,edge,fade*.61);
            } else if (mirror || dash || dark) {
                disk(origin,r,.27*sin(turn),atan2(front.x,front.z),-turn*.55,.79);
            } else disk(origin,r,PI*.5,0,turn*.47,impact?.81:.69);
        }
        stage.jewel(origin,r*(flight?.77:impact?.47:.18),turn,dark?edge:jewel,
                fade*(shield?.12:impact?.75*(1-t):.44+.4*gather));
        for(int i=0;i<stage.threads();i++) {
            double a=turn+i*TAU/stage.threads();
            Vec3 head;
            if (flight) head=plane(a,r);
            else if (shield) head=radial(a,r*cos(a*.7),r*sin(a*.7));
            else if (mirror || dash) head=plane(a,r).add(front.scale(.41*r*cos(a)));
            else if (rain) head=radial(a,r,(impact?1-t:.27*cos(a*3))*size*.77);
            else if (dark) head=radial(a,r*(1+.31*cos(a*2)),r*sin(a)*.58);
            else head=switch(family) {
                case "frost" -> radial(a*.64+i,r*abs(cos(t*PI)),sin(PI*t)*r);
                case "royal" -> plane(a,r).add(front.scale(r*.47*sin(2*a)));
                case "rose" -> radial(a,r*(.68+.32*sin(3*a)),r*.27*cos(3*a));
                case "bell" -> radial(a,r,r*.57*abs(sin(a)));
                case "wyrm" -> radial(a,r*.73,r*.68*sin(a*2));
                case "prism" -> radial(a,r*cos(a),r*sin(a));
                default -> radial(a,r,r*(impact?.14:.46)*sin(a));
            };
            corona(i,origin.add(head),min(.42,.13+.085*r),.82);
        }
        for (int i=0;i<stage.fragments();i++) {
            double q=(i*.618+time/(14+i%4))%1, a=i*2.4+turn*.38;
            double k=impact?.45+.53*q:1.3-.63*q;
            double y=impact?(1.5+.22*r)*sin(t*PI)*q:rain?(1-q)*1.7:r*(q-.5);
            Vec3 pos=flight ? plane(a,k*r).subtract(front.scale(q*size)) : radial(a,r*k,y);
            stage.shard(i,origin.add(pos),min(.34,.087+.052*r),rain?0:a, i%2==0?base:edge,fade*sin(PI*q));
        }
    }

    private void weapon() {
        double travel=1-pow(1-t,3), turn=time*.219;
        boolean melee=action.equals("melee");
        boolean slash=switch(action) {case "GLACIER","FANG","AURORA","MOON" -> true;default -> false;};
        boolean lance=switch(action) {case "SUN","LANCE","ARC","RAPIER","DAWN" -> true;default -> false;};
        boolean vortex=action.equals("CLOUD") || action.equals("ECLIPSE");
        boolean phoenix=action.equals("PHOENIX");
        boolean inward=action.equals("TIDE") || action.equals("ECLIPSE");
        double r=size*(inward?1-.89*t:.12+.88*travel);
        Vec3 center=origin;
        if (lance) center=origin.add(front.scale(r)).add(0,action.equals("RAPIER")||action.equals("DAWN")?1:0,0);
        else if (slash) center=origin.add(front.scale(r*.82)).add(0,.83,0);
        else if (phoenix) center=origin.add(front.scale(5*travel)).add(0,1.4+2*sin(PI*t),0);
        else if (!melee) center=origin.add(0,.24+(vortex?travel*3:0),0);
        double span=melee?.86:lance?.74:slash?1.22:vortex?1.69:phoenix?1.44:r;
        if (lance || melee) disk(center,span,-asin(max(-1,min(1,front.y))),atan2(front.x,front.z),turn,.55);
        else if (!slash && !phoenix) disk(center,span,PI*.5,0,turn*.41,.71);
        stage.jewel(center,min(1.05,span*.47),turn,jewel,fade*.64);
        for(int i=0;i<stage.threads();i++) {
            double a=TAU*i/stage.threads()+turn;
            Vec3 p;
            if (melee) {
                double angle=(i==0?1:-1)*(-2+3.65*travel);
                p=center.add(plane(i*.92+.4,sin(angle))).add(front.scale(.64*cos(angle)-.39));
            } else if (slash) {
                double angle=(i==1?1:-1)*((action.equals("FANG")?.84:1.28)*(2*ease(-.1,.82,t)-1));
                p=origin.add(front.scale(cos(angle)*r)).add(side.scale(sin(angle)*r))
                        .add(0,.94+.39*(i-1)+sin(a)*(action.equals("AURORA")?.92:.33),0);
            } else if (phoenix) p=center.add(side.scale(2.8*cos(a))).add(0,sin(2*a),0);
            else if (lance) p=center.add(plane(a*2,.45+.26*sin(PI*t)));
            else p=center.add(radial(a,span,.25+sin(PI*t)*(.35+.22*i)+(vortex?cos(a)*1.3:0)));
            corona(i,p,melee?.19:.38,.9);
        }
        for (int i=0;i<stage.fragments();i++) {
            double a=TAU*i/stage.fragments()+turn*.37;
            double u=.5+.5*cos(i*37);
            Vec3 p=(lance||melee)?plane(a,span*travel*(.55+u)):radial(a,span*(.6+.32*u),u*sin(t*PI)*1.42);
            stage.shard(i,center.add(p),melee?.1:.22+.1*u,a*.6,i%3==0?edge:base,fade*.9);
        }
    }
}
