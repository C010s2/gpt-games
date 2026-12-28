package io.github.n1ming.iceworld.client;

import com.mojang.blaze3d.systems.RenderSystem;
import io.github.n1ming.iceworld.IceWorld;
import io.github.n1ming.iceworld.boss.*;
import io.github.n1ming.iceworld.wardens.Sentinel;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderGuiEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;
import java.util.*;

@Mod.EventBusSubscriber(modid=IceWorld.ID,value=Dist.CLIENT)
public final class ThroneHud {
    private record Crest(ResourceLocation atlas,int tint) {}
    private static final Map<String,Crest> crests=new HashMap<>();
    private static final Map<UUID,Float> trails=new HashMap<>();
    private static final List<IceBoss> court=new ArrayList<>();
    static {
        String[] ids={"frost_troll","ice_emperor","snow_goddess","cinder_wyrm","bell_warden","thorn_matron","prism_weaver"};
        int[] colors={0x83ffe2,0xffc452,0xc1eaff,0xff7d41,0xffdd91,0xff86ad,0x99fced};
        for(int i=0;i<ids.length;i++)crests.put(ids[i],new Crest(IceWorld.id("textures/gui/"+ids[i]+".png"),colors[i]));
    }

    @SubscribeEvent public static void track(TickEvent.ClientTickEvent e){
        if(e.phase!=TickEvent.Phase.END)return;
        var mc=Minecraft.getInstance();
        court.clear();
        if(mc.level!=null && mc.player!=null){
            for(var entity:mc.level.entitiesForRendering())if(entity instanceof IceBoss b && !b.isRemoved()
                    && b.distanceToSqr(mc.player)<(b instanceof SnowGoddess ? 128*128:88*88))court.add(b);
            court.sort(Comparator.comparingDouble(m->m.distanceToSqr(mc.player)));
            for(IceBoss b:court){
                float pct=b.getHealth()/b.getMaxHealth();
                float previous=trails.getOrDefault(b.getUUID(),pct);
                trails.put(b.getUUID(),mc.isPaused()?previous:Math.max(pct,previous-.012f));
            }
        }
        trails.keySet().removeIf(id->court.stream().noneMatch(b->id.equals(b.getUUID())));
        DivineFinale.tick(mc,goddess());
    }
    static int score(){
        var queen=goddess();
        if(queen!=null)return queen.divine()?8:7;
        if(court.isEmpty())return 0;
        var boss=court.get(0);
        if(boss instanceof FrostTroll)return 1;
        if(boss instanceof IceEmperor)return 2;
        if(boss instanceof Sentinel sentinel)return 3+sentinel.kind();
        return 0;
    }
    static SnowGoddess goddess(){
        for(var m:court)if(m instanceof SnowGoddess g)return g;
        return null;
    }

    @SubscribeEvent public static void overlay(RenderGuiEvent.Post e){
        var mc=Minecraft.getInstance();
        if(mc.options.hideGui || mc.player==null || court.isEmpty())return;
        var g=e.getGuiGraphics();
        var queen=goddess();
        if(queen!=null)DivineFinale.veil(mc,queen,g,e.getPartialTick());
        int y=1;
        for(IceBoss boss:court){
            if(boss.isRemoved()||y>g.guiHeight()*.28f)continue;
            var key=ForgeRegistries.ENTITY_TYPES.getKey(boss.getType());
            if(key==null)continue;
            String id=key.getPath();
            Crest crest=crests.get(id);
            if(crest==null)continue;
            float scale=Math.min(1,(g.guiWidth()-4)/320f);
            g.pose().pushPose();
            g.pose().translate(g.guiWidth()/2f-160*scale,y,0);
            g.pose().scale(scale,scale,1);
            int rows=paint(mc,g,boss,crest,id,e.getPartialTick());
            g.pose().popPose();
            y+=(int)(rows*scale);
        }
    }
    private static void slice(GuiGraphics g,ResourceLocation tex,int x,int y,int width,int height,int u,int v){
        if(width>0)g.blit(tex,x,y,width,height,(float)u,(float)v,width*2,height*2,640,128);
    }
    private static int paint(Minecraft mc,GuiGraphics g,IceBoss boss,Crest crest,String id,float partial){
        float hp=Mth.clamp(boss.getHealth()/boss.getMaxHealth(),0,1);
        float past=trails.getOrDefault(boss.getUUID(),hp);
        int w=Math.round(236*hp),tint=crest.tint();
        var tex=crest.atlas();
        float time=boss.tickCount+partial;
        boolean dark=boss instanceof SnowGoddess a && a.eclipse();
        RenderSystem.enableBlend();RenderSystem.defaultBlendFunc();
        slice(g,tex,0,0,320,42,0,0);
        slice(g,tex,42,20,236,8,84,104);
        if(past>hp)g.fill(42+w,20,42+Math.round(236*past),28,0xfff9bc96);
        if(dark)RenderSystem.setShaderColor(1,.37f,.78f,1);
        slice(g,tex,42,20,w,8,84,88);
        RenderSystem.setShaderColor(1,1,1,1);
        RenderSystem.disableBlend();
        int gleam=(int)(time*2.6f)%291;
        for(int i=0;i<12;i++)if(gleam-i>0 && gleam-i<w)
            g.fill(42+gleam-i,20,43+gleam-i,28,((12-i)*7<<24)|0xffffff);
        for(int x=1;x<8;x++) {
            int pos=42+Math.round(x*29.5f);
            g.fill(pos,25,pos+1,28,0x9b10162f);
        }
        if(boss instanceof SnowGoddess goddess && goddess.shielded()){
            int shine=goddess.shieldFlash()>3?0xffffffff:0xff92fff3;
            g.fill(42,19,278,20,shine);
            g.fill(42,28,278,29,shine);
            for(int k=0;k<24;k++){
                int left=42+k*10;
                int offset=(int)(time*.55f)%9;
                for(int i=0;i<8;i++){
                    int x=left+(offset+i)%10;
                    if(x<278)g.fill(x,20+i,x+2,21+i,0x687bffed);
                }
            }
        }
        if(boss instanceof SnowGoddess){
            for(int x:new int[]{101,160}){
                g.fill(x-1,19,x+1,29,0xffedce80);
                g.fill(x-2,18,x+2,20,0xfffff7db);
            }
        }
        String caption=boss.getName().getString();
        String note="";
        float progress=-1;
        if(boss.isDeadOrDying()){
            note=tr("fall");progress=(boss.departureTicks()+partial)/boss.departureDuration();
        } else if(boss.inArrival()){
            note=tr("rise");progress=(boss.arrivalTicks()+partial)/boss.arrivalDuration();
        } else if(boss instanceof SnowGoddess q){
            caption+="  ·  "+tr(q.transforming()?"unseal":dark?"night":q.divine()?"true":"veil");
            if(q.transforming()){note=tr("wings");progress=q.transitionProgress();}
            else if(q.currentCast()!=null && q.currentCast().spell().ordinal()>=14){
                var plan=q.currentCast();
                if(plan.spell()==DivineCast.Spell.AEGIS){
                    note=tr(q.shielded()?"immune":"broken");
                    progress=q.shielded()?1-(q.spellTicks()+partial)/plan.windup():-1;
                }else{
                    note=Component.translatable("skill.ice_world.divine_"+plan.spell().ordinal()).getString();
                    progress=(q.spellTicks()+partial)/plan.duration();
                    if(plan.spell()==DivineCast.Spell.BLIZZARD && q.spellTicks()>=plan.windup())
                        note+="  "+Math.min(6,1+(q.spellTicks()-plan.windup())/12)+" / 6";
                }
            }
            else if(q.spellIndex()>=0){note=Component.translatable("skill.ice_world.divine_"+q.spellIndex()).getString();progress=q.castProgress();}
            else if(!q.divine())note=tr("ward");
        } else if(boss instanceof Sentinel s && s.spellIndex()>=0){
            note=Component.translatable("skill.ice_world."+id+"_"+s.spellIndex()).getString();
            progress=s.castProgress();
        } else if(boss instanceof IceEmperor)note=tr(boss.getMainHandItem().is(io.github.n1ming.iceworld.Gear.BOW.get())?"bow":"blade");
        else if(boss instanceof FrostTroll && boss.action()!=IceBoss.IDLE)
            note=tr(boss.action()==IceBoss.SLAM?"quake":boss.action()==IceBoss.CAST?"boulder":"claw");
        if(dark)tint=0xff9aca;
        if(boss instanceof SnowGoddess goddess && goddess.shielded())tint=0x81ffeb;
        String value=Mth.ceil(boss.getHealth())+" / "+Mth.ceil(boss.getMaxHealth());
        int full=mc.font.width(caption);
        int bg=Math.max(56,full/2+6);
        g.fill(160-bg,5,160+bg,17,0xe0090d21);
        g.drawCenteredString(mc.font,caption,160,7,tint);
        g.pose().pushPose();
        g.pose().translate(160,21,0);g.pose().scale(.77f,.77f,1);
        g.drawCenteredString(mc.font,value,0,0,0xffffff);
        g.pose().popPose();
        if(note.isEmpty())return 39;
        int half=Math.max(43,mc.font.width(note)/2+6);
        g.fill(160-half,31,160+half,44,0xdb0b1427);
        g.drawCenteredString(mc.font,note,160,33,0xfff8ee);
        if(progress>=0){
            int span=Math.round(Math.min(progress,1)*half);
            g.fill(160-span,43,160+span,45,0xff000000|tint);
        }
        return 47;
    }
    static String tr(String key){return Component.translatable("hud.ice_world."+key).getString();}
    private ThroneHud(){}
}
