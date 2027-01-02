package io.github.n1ming.iceworld.world;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;
import java.util.UUID;

/** A dimension-wide seat. An unloaded encounter still owns it until the final death beat. */
public final class WinterThrone extends SavedData {
    private UUID ruler;
    private BlockPos center;
    private boolean storm;
    private transient boolean announced;
    public boolean storm(){return storm;}

    public void awaken(UUID id){
        if(!storm && id.equals(ruler)){storm=true;setDirty();}
    }
    // Re-send to cover new arrivals, respawns and players outside entity tracking range.
    void broadcast(ServerLevel world){
        if(storm!=announced || (storm && world.getGameTime()%20==0)){
            announced=storm;
            if(!world.players().isEmpty())StormStatus.send(world,storm);
        }
    }
    private static WinterThrone load(CompoundTag n){
        var t=new WinterThrone();
        if(n.hasUUID("Ruler")){
            t.ruler=n.getUUID("Ruler");
            t.storm=n.getBoolean("Storm");
            t.center=BlockPos.of(n.getLong("Center"));
        }
        return t;
    }
    public static WinterThrone get(ServerLevel level) {
        return level.getDataStorage().computeIfAbsent(new Factory<>(WinterThrone::new,(tag,registries)->WinterThrone.load(tag),null),"ice_world_throne");
    }
    public BlockPos palace(){return center;}
    void claim(UUID id,BlockPos origin){ruler=id;center=origin;setDirty();}
    void release(UUID id){
        if(id.equals(ruler)){ruler=null;center=null;storm=false;setDirty();}
    }
    @Override public CompoundTag save(CompoundTag n,net.minecraft.core.HolderLookup.Provider registries){
        if(ruler!=null){n.putUUID("Ruler",ruler);n.putBoolean("Storm",storm);n.putLong("Center",center.asLong());}
        return n;
    }
}
