package io.github.n1ming.iceworld.armory;

import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;

import static io.github.n1ming.iceworld.armory.Armory.ForgeSet;

/** Client-only extension. One separate baked mesh per piece follows vanilla humanoid poses. */
final class RegaliaModel implements IClientItemExtensions {
    private static final int BASE=0, DARK=1, STEEL=2, TRIM=3, LIT=4, EDGE=5, FUR=6, LEATHER=7, GLASS=8, LINING=9;
    private HumanoidModel<?> model;

    @Override
    public HumanoidModel<?> getHumanoidArmorModel(LivingEntity wearer, ItemStack stack, EquipmentSlot slot, HumanoidModel<?> original) {
        if (model==null) {
            var armor=(ArmorItem)stack.getItem();
            model=new HumanoidModel<>(layer((ForgeSet)armor.getMaterial(),armor.getType()).bakeRoot());
        }
        return model;
    }

    static LayerDefinition layer(ForgeSet set, ArmorItem.Type type) {
        MeshDefinition mesh=new MeshDefinition();
        PartDefinition root=mesh.getRoot();
        var head=bone(root,"head",0,0);
        bone(root,"hat",0,0);
        var body=bone(root,"body",0,0);
        var rightArm=bone(root,"right_arm",-5,2);
        var leftArm=bone(root,"left_arm",5,2);
        var rightLeg=bone(root,"right_leg",-1.9f,12);
        var leftLeg=bone(root,"left_leg",1.9f,12);
        switch (type) {
            case HELMET -> helm(head,set);
            case CHESTPLATE -> {
                torso(body,set);
                shoulder(rightArm,set,-1);
                shoulder(leftArm,set,1);
            }
            case LEGGINGS -> {
                thigh(rightLeg,set,-1);
                thigh(leftLeg,set,1);
                box(body,"belt",LEATHER,0,11,0,9.1f,2.5f,5.1f,0);
                box(body,"buckle",TRIM,0,11.6f,-2.6f,2,2,.6f,45);
            }
            case BOOTS -> {
                boot(rightLeg,set,-1);
                boot(leftLeg,set,1);
            }
        }
        return LayerDefinition.create(mesh,256,64);
    }

    private static PartDefinition bone(PartDefinition root,String name,float x,float y) {
        return root.addOrReplaceChild(name,CubeListBuilder.create(),PartPose.offset(x,y,0));
    }
    private static void box(PartDefinition p,String key,int tile,float x,float y,float z,float w,float h,float d,float roll) {
        p.addOrReplaceChild(key,CubeListBuilder.create().texOffs(tile%5*48,tile/5*20)
                .addBox(-w/2,-h/2,-d/2,w,h,d),PartPose.offsetAndRotation(x,y,z,0,0,(float)Math.toRadians(roll)));
    }

    private static void helm(PartDefinition p,ForgeSet set) {
        box(p,"skull",BASE,0,-7.65f,0,9.7f,2.8f,9.75f,0);
        box(p,"nape",DARK,0,-3.8f,4.2f,9.5f,6.4f,1.1f,0);
        box(p,"brow",TRIM,0,-6.52f,-4.75f,9.8f,.77f,.88f,0);
        box(p,"center",EDGE,0,-7.23f,-4.97f,2.1f,2.1f,.75f,45);
        box(p,"crystal",LIT,0,-7.23f,-5.39f,1.14f,1.14f,.45f,45);
        for(int s:new int[]{-1,1}) {
            box(p,"side"+s,BASE,4.3f*s,-3.93f,-.13f,1.14f,5.77f,8.5f,0);
            box(p,"cheek"+s,STEEL,3.95f*s,-3.58f,-4.53f,1.44f,5.25f,1.1f,-s*6);
            box(p,"ear"+s,TRIM,4.95f*s,-4.4f,-1.4f,1.14f,3.52f,2.74f,0);
            box(p,"stud"+s,GLASS,5.54f*s,-4.45f,-1.49f,.31f,1.79f,1.64f,0);
            switch(set) {
                case CRAG -> {
                    box(p,"base"+s,LEATHER,5.18f*s,-7.52f,.37f,2.73f,2.59f,2.93f,s*28);
                    box(p,"horn"+s,FUR,6.63f*s,-8.58f,.37f,1.73f,3.22f,2.09f,s*44);
                    box(p,"tip"+s,FUR,7.51f*s,-10.5f,.37f,1.12f,2.37f,1.33f,-s*4);
                    box(p,"fang"+s,EDGE,2.94f*s,-1.62f,-4.65f,.75f,2.72f,.96f,-s*14);
                }
                case SUNSTEEL -> {
                    box(p,"spike"+s,TRIM,4.33f*s,-9.09f,-.11f,1.31f,4.94f,2.34f,s*18);
                    box(p,"tip"+s,EDGE,5.11f*s,-11.72f,-.11f,.73f,1.64f,1.2f,s*24);
                    box(p,"crown"+s,TRIM,2.52f*s,-9.19f,-4.22f,1.15f,2.96f,1.19f,s*9);
                    box(p,"pin"+s,LIT,2.76f*s,-10.38f,-4.23f,.75f,1.47f,.89f,s*11);
                }
                case EMBER -> {
                    for(int i=0;i<3;i++) {
                        box(p,"plume"+s+"_"+i,i==0?EDGE:i==1?GLASS:LINING,(2.1f+i*1.5f)*s,-9.9f+i*.55f,-4.1f+i*1.3f,
                                1.5f,6.5f-i*.4f,1.5f,s*(14+i*11));
                    }
                    box(p,"beak"+s,TRIM,1.3f*s,-5.85f,-5.34f,.75f,3.62f,1,s*42);
                }
                case LUNAR -> {
                    box(p,"silver"+s,EDGE,4.75f*s,-8.45f,.2f,1.4f,4.38f,2.57f,s*31);
                    box(p,"crescent"+s,TRIM,5.62f*s,-11.29f,.2f,1.1f,3.07f,1.93f,-s*5);
                    box(p,"point"+s,EDGE,4.83f*s,-13.65f,.2f,.68f,2.43f,1.34f,-s*29);
                    box(p,"drop"+s,GLASS,5.16f*s,-1.55f,-1.39f,1.47f,1.47f,1.51f,45);
                }
                case BOREAL -> {
                    for(int i=0;i<3;i++){
                        box(p,"fan"+s+"_"+i, i==1?GLASS:FUR,(5.65f+i*.38f)*s,-7.4f+i*.84f,-1.55f+i*.86f,
                                .93f,7.6f-i*.94f,1.28f,s*(24+i*16));
                    }
                    box(p,"tiara"+s,EDGE,1.32f*s,-9.17f,-4.11f,.86f,3.55f,1.27f,s*26);
                }
            }
        }
        if(set==ForgeSet.SUNSTEEL)box(p,"sun",TRIM,0,-9.64f,-4.18f,1.21f,3.65f,1.47f,0);
        if(set==ForgeSet.CRAG)box(p,"nose",STEEL,0,-5.04f,-4.83f,.89f,2.81f,1.01f,0);
    }

    private static void torso(PartDefinition p,ForgeSet set) {
        box(p,"mail",DARK,0,5.5f,0,9.55f,12.12f,5.56f,0);
        box(p,"belt",LEATHER,0,10.41f,0,9.86f,1.88f,5.89f,0);
        box(p,"buckle",TRIM,0,10.37f,-3.07f,2.35f,1.71f,.5f,0);
        box(p,"mantle",set==ForgeSet.CRAG?FUR:LINING,0,1.52f,1.47f,10.15f,3.56f,3.51f,0);
        box(p,"back",BASE,0,5.49f,2.96f,8.86f,10.31f,.83f,0);
        box(p,"crest",TRIM,0,4.39f,3.45f,3.27f,3.27f,.53f,45);
        box(p,"crest_gem",GLASS,0,4.39f,3.76f,1.86f,1.86f,.27f,45);
        for(int s:new int[]{-1,1}){
            box(p,"pec"+s,BASE,s*2.18f,2.65f,-2.63f,4.44f,5.67f,1.48f,-s*8);
            box(p,"edge"+s,TRIM,s*2.22f,4.89f,-3.52f,4.75f,.75f,.54f,-s*21);
            box(p,"collar"+s,set==ForgeSet.CRAG?FUR:EDGE,s*2.42f,1.06f,-3.17f,4.65f,1.11f,1.32f,-s*20);
            if(set==ForgeSet.BOREAL)for(int i=0;i<3;i++) {
                box(p,"wing"+s+"_"+i,i==1 ? LIT : GLASS,s*(5.43f+i*.53f),2.21f+i*2.56f,4+i*.41f,
                        1.62f,9.72f-i*1.15f,.98f,s*(54+17*i));
            }
            if(set==ForgeSet.EMBER)for(int i=0;i<4;i++){
                box(p,"quill"+s+"_"+i,i%2==0?LINING:GLASS,s*(4.75f+i*1.06f),6.3f-i*1.93f,4.33f+i*.56f,
                        2.37f,13.48f-i*.82f,1.02f,-s*(17+i*14));
                box(p,"barb"+s+"_"+i,TRIM,s*(6.76f+i*1.8f),9.17f-i*2.61f,4.9f+i*.56f,
                        .81f,5.66f,1.04f,-s*(17+i*14));
            }
            if(set==ForgeSet.LUNAR)for(int i=0;i<6;i++){
                double t=Math.PI*(i+.5)/6;
                box(p,"halo"+s+"_"+i,i%3==0?GLASS:EDGE,s*(float)Math.sin(t)*6.28f,4.94f+(float)Math.cos(t)*6.28f,4.85f,
                        3.43f,.61f,.88f,-s*(float)Math.toDegrees(t));
            }
            if(set==ForgeSet.SUNSTEEL)
                box(p,"sash"+s,LINING,s*2.38f,10.87f,3.22f,2.72f,9.1f,.86f,-s*8);
        }
        for(int i=0;i<2;i++)
            box(p,"scale"+i,i==0?STEEL:BASE,0,6.41f+i*1.92f,-2.82f,8.72f-i*.32f,1.67f,.76f,0);
        box(p,"setting",TRIM,0,3.28f,-3.57f,2.95f,2.95f,.76f,45);
        box(p,"jewel",GLASS,0,3.28f,-4.06f,2,2,.45f,45);
        box(p,"glint",LIT,0,3.28f,-4.34f,.96f,.96f,.23f,45);
    }
    private static void shoulder(PartDefinition p,ForgeSet set,int s) {
        box(p,"arm",DARK,s,2.34f,0,5.12f,8.89f,5.2f,0);
        box(p,"pauldron",BASE,1.52f*s,-.68f,0,5.91f,4.48f,6.67f,s*9);
        box(p,"rim",TRIM,1.25f*s,1.23f,0,5.94f,.83f,6.8f,s*9);
        box(p,"top",set==ForgeSet.CRAG?FUR:STEEL,1.88f*s,-2.41f,0,5.61f,1.61f,6.35f,s*10);
        box(p,"cuff",BASE,s,5.6f,0,5.52f,2.97f,5.64f,0);
        box(p,"brace",TRIM,s,6.77f,0,5.64f,.7f,5.76f,0);
        box(p,"spark",GLASS,s,5.21f,-2.91f,1.14f,1.14f,.49f,45);
        if(set==ForgeSet.CRAG || set==ForgeSet.BOREAL)
            box(p,"spike",set==ForgeSet.CRAG?STEEL:GLASS,s*4,-3,0,1.2f,3.23f,2.1f,s*43);
    }
    private static void thigh(PartDefinition p,ForgeSet set,int s) {
        box(p,"legging",DARK,.5f*s,3.39f,0,4.48f,8.06f,4.9f,0);
        box(p,"skirt",BASE,s*2.18f,1.57f,0,1.4f,4.91f,5.33f,-s*10);
        box(p,"edge",TRIM,s*2.5f,3.57f,0,1.57f,.75f,5.39f,-s*10);
        box(p,"knee",STEEL,s*.34f,5.34f,-2.44f,3.78f,3.18f,.98f,0);
        box(p,"stud",set==ForgeSet.SUNSTEEL?TRIM:GLASS,s*.34f,5.34f,-3,1.31f,1.31f,.38f,45);
    }
    private static void boot(PartDefinition p,ForgeSet set,int s) {
        box(p,"boot",BASE,s*.64f,9.61f,-.08f,4.51f,5.31f,5.56f,0);
        box(p,"sole",DARK,s*.64f,12.3f,-.48f,4.66f,.94f,6.56f,0);
        box(p,"toe",STEEL,s*.64f,10.96f,-2.53f,4.48f,1.88f,2.14f,0);
        box(p,"ring",set==ForgeSet.CRAG?FUR:TRIM,s*.66f,7.24f,-.08f,4.88f,1.17f,5.98f,0);
        box(p,"seal",GLASS,s*.25f,8.51f,-2.85f,1.29f,1.29f,.45f,45);
        if (set==ForgeSet.BOREAL)box(p,"fin",FUR,s*2.94f,8.31f,.82f,.86f,4.22f,2.12f,s*18);
    }
}
