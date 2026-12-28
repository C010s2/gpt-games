package io.github.n1ming.iceworld.boss;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.phys.Vec3;
import java.util.ArrayList;
import java.util.List;
import static java.lang.Math.*;

/** The server owns a frozen footprint. Only spell bodies use the synchronized coordinates on the client. */
public record DivineCast(Spell spell, Vec3 source, int windup, List<Zone> zones) {
    public enum Spell {
        PILLARS(33,11,0x24cbff), HALO(44,12,0x6e8eff), SPOKES(38,12,0x51edd1), TEMPEST(44,10,0x59bfff),
        COMETS(37,10,0xc987ff), FISSURE(35,11,0xff7299), GRAVITY(41,12,0x9a65ff), PINIONS(34,10,0xffbe48),
        LATTICE(44,10,0x37d9fc), TIDES(37,11,0x37ebb6), AVALANCHE(31,9,0x8eafff), LANCES(32,12,0xf858af),
        NIGHT(45,13,0x966cff), ECLIPSE(55,14,0xff687f),
        BLIZZARD(40,5,0x70eaff), MIRRORS(34,7,0xcb94ff), AEGIS(68,0,0x49ffdc), DANCE(25,7,0xffce67);
        public final int ticks, damage, rgb;
        Spell(int ticks,int damage,int rgb){this.ticks=ticks;this.damage=damage;this.rgb=rgb;}
        private static final Spell[] ALL=values();
        public static Spell at(int index){return ALL[index];}
        public static int count(){return ALL.length;}
    }
    public record Zone(Vec3 from,Vec3 to,double inner,double radius,int delay,boolean refuge) {
        public boolean lane(){return !from.equals(to);}
        public boolean covers(Vec3 position){
            Vec3 at=position.subtract(from).multiply(1,0,1);
            if(lane()){
                Vec3 axis=to.subtract(from);
                at=at.subtract(axis.scale(max(0,min(1,at.dot(axis)/axis.lengthSqr()))));
            }
            double sq=at.horizontalDistanceSqr();
            return sq>=inner*inner && sq<=radius*radius;
        }
        static Zone lane(Vec3 start,Vec3 end,double width,int delay){
            return new Zone(start,end,0,width,delay,false);
        }
        static Zone band(Vec3 at,double inner,double outer,int delay){
            return new Zone(at,at,inner,outer,delay,false);
        }
    }
    public int duration(){
        int end=0;
        for(var zone:zones)end=max(end,zone.delay);
        return windup+end+18;
    }
    private static Vec3 radial(double angle,double r){
        return new Vec3(cos(angle)*r,0,sin(angle)*r);
    }
    private static Vec3 limit(Vec3 v,double d){
        return v.horizontalDistanceSqr()<d*d?v:v.normalize().scale(d);
    }
    private static Zone chord(Vec3 pivot,Vec3 dir,double length,double width,int delay){
        return Zone.lane(pivot.subtract(dir.scale(length)),pivot.add(dir.scale(length)),width,delay);
    }
    static DivineCast plan(Spell spell,Vec3 center,Vec3 aimed,List<Vec3> party,boolean eclipse){
        return plan(spell,center,aimed,party,eclipse,center);
    }
    static DivineCast plan(Spell spell, Vec3 center, Vec3 aimed, List<Vec3> party, boolean eclipse, Vec3 hall){
        List<Zone> out=new ArrayList<>();
        Vec3 local=aimed.subtract(center).multiply(1,0,1);
        double a=atan2(local.z,local.x);
        Vec3 dir=radial(a,1),side=radial(a+PI/2,1);
        Vec3 target=center.add(limit(local,39));
        switch(spell){
            case BLIZZARD -> {
                // Six spiralling salvos. Each footprint and time is also sent to late observers.
                Vec3 pivot=hall.add(limit(aimed.subtract(hall).multiply(1,0,1),29));
                for(int wave=0;wave<6;wave++){
                    double step=a+wave*PI*.381966;
                    out.add(Zone.band(pivot.add(radial(step,wave==0?0:2.65)),0,2.35,12*wave));
                    for(int n=0;n<8;n++) {
                        double angle=step+n*PI/4;
                        double r=(n+wave)%2==0?7.1:13.6;
                        out.add(Zone.band(pivot.add(radial(angle,r)),0,2.35,12*wave));
                    }
                }
            }
            case MIRRORS -> {
                Vec3 pivot=hall.add(limit(aimed.subtract(hall).multiply(1,0,1),32));
                for(int i=0;i<3;i++){
                    Vec3 axis=radial(a+i*2*PI/3,1);
                    out.add(Zone.lane(pivot.add(axis.scale(7.5)),pivot.subtract(axis.scale(10)),1.58,i*14));
                }
            }
            case AEGIS -> { /* The barrier never inflicts contact damage. */ }
            case DANCE -> {
                Vec3 pivot=hall.add(limit(aimed.subtract(hall).multiply(1,0,1),28));
                Vec3 first=pivot.add(dir.scale(5.8)).add(side.scale(1.1));
                Vec3 second=pivot.subtract(dir.scale(4.1)).add(side.scale(4.3));
                Vec3 last=pivot.add(dir.scale(.6)).subtract(side.scale(2.7));
                out.add(Zone.lane(center,first,1.6,0));
                out.add(Zone.lane(first,second,1.65,14));
                out.add(Zone.lane(second,last,1.8,28));
            }
            case PILLARS -> {
                out.add(Zone.band(target,0,5,0));
                for(Vec3 p:party) {
                    Vec3 at=center.add(limit(p.subtract(center).multiply(1,0,1),42));
                    if(out.stream().noneMatch(z->z.from.distanceToSqr(at)<4))out.add(Zone.band(at,0,5,0));
                }
            }
            case HALO -> out.add(Zone.band(center,9,29,0));
            case SPOKES -> {
                for(int i=0;i<3;i++)out.add(chord(center,radial(a+PI*i/3,1),34,2.6,0));
            }
            case TEMPEST -> out.add(Zone.band(center,0,17,0));
            case COMETS -> {
                out.add(Zone.band(target,0,4.6,0));
                for(int i=0;i<6;i++)out.add(Zone.band(center.add(limit(local.add(radial(a+PI*i/3,10)),41)),0,4,6+6*(i%3)));
            }
            case FISSURE -> {
                out.add(chord(center,dir,40,3.1,0));
                for(int i:new int[]{-1,1})out.add(chord(center.add(side.scale(i*8.8)),dir,38,2.9,14));
            }
            case GRAVITY -> out.add(Zone.band(target,0,8,0));
            case PINIONS -> {
                for(int i=-2;i<=2;i++)out.add(Zone.lane(center,center.add(radial(a+.37*i,39)),2,8*abs(i)));
            }
            case LATTICE -> {
                for(int i=-1;i<=1;i++) {
                    out.add(chord(center.add(side.scale(i*10)),dir,37,1.85,0));
                    out.add(chord(center.add(dir.scale(min(27,local.length())+i*10)),side,21,1.85,12));
                }
            }
            case TIDES -> {
                out.add(Zone.band(center,17,36,0));
                out.add(Zone.band(center,0,14,21));
            }
            case AVALANCHE -> {
                for(int i=0;i<5;i++)out.add(Zone.band(center,5+i*7,12+i*7,i*7));
            }
            case LANCES -> {
                for(int i=0;i<4;i++)out.add(chord(center,radial(a+i*PI/4,1),39,1.9,6*i));
            }
            case NIGHT -> {
                out.add(Zone.band(center,0,13,0));
                out.add(Zone.band(center,20,44,0));
            }
            case ECLIPSE -> {
                out.add(Zone.band(center,0,45,0));
                for(int i:new int[]{-1,1}){
                    Vec3 refuge=center.add(dir.scale(i*20));
                    out.add(new Zone(refuge,refuge,0,7.5,0,true));
                }
            }
        }
        return new DivineCast(spell,center,spell.ticks-(eclipse && spell.ordinal()<10?5:0),List.copyOf(out));
    }

    private static void vector(CompoundTag tag,String key,Vec3 p) {
        tag.putDouble(key+"X",p.x); tag.putDouble(key+"Y",p.y); tag.putDouble(key+"Z",p.z);
    }
    private static Vec3 vector(CompoundTag tag,String key) {
        return new Vec3(tag.getDouble(key+"X"),tag.getDouble(key+"Y"),tag.getDouble(key+"Z"));
    }
    CompoundTag encode(){
        var n=new CompoundTag();n.putInt("Spell",spell.ordinal());vector(n,"",source);n.putInt("Windup",windup);
        var zonesTag=new ListTag();
        for(Zone z:zones){
            var t=new CompoundTag();vector(t,"A",z.from);
            if(z.lane())vector(t,"B",z.to);
            t.putDouble("r",z.radius);t.putDouble("i",z.inner);t.putInt("d",z.delay);t.putBoolean("s",z.refuge);
            zonesTag.add(t);
        }
        n.put("Zones",zonesTag);
        return n;
    }
    static DivineCast decode(CompoundTag tag){
        if(tag.isEmpty())return null;
        var z=tag.getList("Zones",Tag.TAG_COMPOUND);
        var zones=new ArrayList<Zone>();
        for(int i=0;i<z.size();i++){
            var t=z.getCompound(i);Vec3 a=vector(t,"A");
            zones.add(new Zone(a,t.contains("BX")?vector(t,"B"):a,t.getDouble("i"),t.getDouble("r"),t.getInt("d"),t.getBoolean("s")));
        }
        return new DivineCast(Spell.at(tag.getInt("Spell")),vector(tag,""),tag.getInt("Windup"),List.copyOf(zones));
    }
}
