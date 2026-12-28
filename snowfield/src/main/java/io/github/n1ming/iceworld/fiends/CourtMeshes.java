package io.github.n1ming.iceworld.fiends;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;

import static io.github.n1ming.iceworld.fiends.Fiends.Kind;
import static io.github.n1ming.iceworld.fiends.Fiends.Kind.*;

/** The rig coordinates are in pixels above the pivot, facing toward -Z. */
final class CourtMeshes {
    private static final int BASE=0, DARK=1, PALE=2, BRASS=3, GOLD=4, GEM=5, LIGHT=6, INK=7,
            ROBE=8, HEM=9, BONE=10, EYE=11;
    private static final int[] SIDES = {-1,1};

    static LayerDefinition build(Kind species) {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        switch (species) {
            case BASALT_KEEPER -> keeper(root);
            case SHALE_MAW -> maw(root);
            case FISSURE_BEETLE, CLOCKWORK_CRAB -> arthropod(root, species == CLOCKWORK_CRAB);
            case SLAG_SHAMAN, GILT_HALBERDIER, VERMILION_ARCHER, SERAPH_GUARD -> knight(root, species);
            case MIRROR_BLADE -> sword(root);
            case LUNAR_MOTH -> moth(root);
            case AURORA_JELLY -> jelly(root);
            case PRISM_ORACLE -> oracle(root);
        }
        return LayerDefinition.create(mesh, 288, 192);
    }

    private static final class Part {
        final CubeListBuilder cubes = CubeListBuilder.create();
        Part b(int material, float x, float y, float z, float w, float h, float d) {
            if (2*(w+d) > 94 || d+h > 46) throw new IllegalStateException("Fiend texture tile overflow");
            cubes.texOffs(1 + material%3*96, 1 + material/3*48)
                    .addBox(x-w/2, -y-h/2, z-d/2, w,h,d);
            return this;
        }
        void put(PartDefinition root, String key, float x, float y, float z) {
            put(root,key,x,y,z,0,0,0);
        }
        PartDefinition put(PartDefinition root, String key, float x, float y, float z, float rx, float ry, float rz) {
            return root.addOrReplaceChild(key,cubes,PartPose.offsetAndRotation(x,24-y,z,rx,ry,rz));
        }
    }

    private static int side(int sign) {return sign < 0 ? 0 : 1;}

    private static void keeper(PartDefinition root) {
        Part body = new Part().b(DARK,0,22,0,15,17,10).b(BASE,0,27,0,19,10,12)
                .b(BRASS,0,15,0,17,4,11).b(ROBE,0,11,-5.6f,7,9,1)
                .b(GOLD,0,8,-6.2f,7,1,1).b(INK,0,26,-6.1f,9,8,1)
                .b(GEM,0,26,-7,2,8,1).b(LIGHT,0,26,-7.2f,6,2,1);
        for (int s:SIDES) {
            int i=side(s);
            body.b(PALE,s*6,28,-6,4,5,2).b(BRASS,s*4,20,-5.5f,6,1.5f,1.6f);
            Part arm = new Part().b(BASE,0,-3,0,7,11,9).b(DARK,0,-11,0,7.8f,8,9)
                    .b(GEM,0,-8,0,8,1.6f,9.3f).b(PALE,0,-.5f,0,9,6,10)
                    .b(BASE,s*1.75f,3.2f,0,3,4,5).b(LIGHT,s*1.75f,5.4f,0,2,1.5f,3)
                    .b(BRASS,0,-14,0,8.3f,3,9.4f);
            for(int j=-1;j<=1;j++)arm.b(BASE,j*2.65f,-17,-1,2.4f,4,6);
            arm.put(root,"arm"+i,s*11,29,0,0,0,-s*.09f);
            new Part().b(DARK,0,-6,0,6,13,7).b(BASE,0,-11,-1,7.5f,6.8f,9)
                    .b(BRASS,0,-8,0,7.8f,1.2f,9.6f).b(GEM,0,-11,-5.72f,4,1.35f,.6f)
                    .put(root,"leg"+i,s*4.95f,14.4f,0);
        }
        body.put(root,"body",0,0,0);
        new Part().b(BASE,0,3,0,10,9,9).b(INK,0,3.5f,-4.6f,9,3,1)
                .b(GEM,0,3.5f,-5.2f,6,1.7f,.5f).b(LIGHT,0,3.5f,-5.55f,1.5f,2.7f,.5f)
                .b(PALE,0,6.4f,-.75f,12,3,11).b(BASE,-4,9,0,3,3,5).b(BASE,4,9,0,3,3,5)
                .b(GOLD,0,1,-4.8f,3,2,1).put(root,"head",0,31,-2);
    }

    private static void maw(PartDefinition root) {
        Part body=new Part().b(DARK,0,10,1,15,10,19).b(BASE,0,14,1.7f,16,7,17)
                .b(PALE,0,17.4f,2,11,2,14);
        Part head=new Part().b(BASE,0,3,-1,17,7,10).b(INK,0,-2,-3.3f,16,6,5)
                .b(ROBE,0,-3,-6.1f,11,3,.8f).b(PALE,0,6,0,14,2,8);
        Part jaw=new Part().b(DARK,0,-1,-4,16,3,10).b(HEM,0,.6f,-6,12,1,4);
        for(int s:SIDES) {
            body.b(BRASS,s*7,15.2f,0,3.4f,6,13);
            head.b(INK,s*4.5f,3,-6.3f,6,2.3f,1).b(EYE,s*4.75f,3,-7,2.6f,1.3f,.8f)
                    .b(BRASS,s*7.4f,6,-.7f,4,2,5).b(BONE,s*8.5f,7.5f,-.4f,2.4f,3,2.6f);
            for(int j=0;j<3;j++) {
                head.b(BONE,s*(1.45f+j*2.65f),-1,-6.2f,1.76f,j==2?4:2,1.55f);
                jaw.b(BONE,s*(2.4f+j*2.25f),1.35f,-8,1.48f,j==2?3.4f:2,1.32f);
            }
        }
        body.put(root,"body",0,0,0);
        head.put(root,"head",0,10.5f,-6.8f);
        jaw.put(root,"jaw",0,6,-6.5f,-.09f,0,0);
        for(int i=0;i<4;i++) {
            new Part().b(DARK,0,-3.4f,0,4,7,5).b(BASE,0,-6.7f,-1,5,3,7)
                    .b(BONE,-1,-7,-4.67f,1.2f,2.4f,1.56f).b(BONE,1,-7,-4.67f,1.2f,2.4f,1.56f)
                    .put(root,"leg"+i,(i%2==0?-1:1)*6.3f,8.2f,i<2?-4:7);
        }
        new Part().b(BASE,0,0,3,6,4,9).b(PALE,0,1,7.5f,3,4,4).put(root,"tail",0,10,10);
    }

    private static void arthropod(PartDefinition root, boolean crab) {
        Part shell=new Part().b(DARK,0,5.8f,0,crab?17:11,5,crab?12:15)
                .b(BASE,0,8,1.2f,crab?17:13,5,crab?10:16);
        if(crab){
            shell.b(BRASS,0,10.8f,.7f,15,2,11).b(GOLD,0,12,.7f,10,1.2f,7)
                    .b(INK,0,6,-6,7,4,1).b(LIGHT,0,6,-6.7f,4,1,.5f);
            for (int s:SIDES) {
                shell.b(BRASS,s*5,10,-5,1.85f,6,2).b(INK,s*5,13,-5,3,3,3)
                        .b(EYE,s*5,13,-6.5f,2,2,.65f);
                new Part().b(BRASS,s*1,-1,-2,3,4,7).b(BASE,s*2,-1,-6,6,6,4)
                        .b(GOLD,s*2,1,-9,5,2.25f,5).b(HEM,s*2,-3,-9,5,2.25f,5)
                        .b(GOLD,s*2.4f,-1,-5,6.4f,1.4f,4.2f)
                        .put(root,"claw"+side(s),s*7.9f,8.7f,-3.4f,0,-s*.1f,0);
            }
        } else {
            shell.b(INK,0,6,-7.7f,10,5,6).b(GEM,0,10.7f,1.6f,1.8f,1,12)
                    .b(BRASS,0,8,-8,3,3,5).b(GEM,0,10,-9,2,4,3);
            for(int s:SIDES){
                shell.b(PALE,s*3.7f,10.5f,1,4.6f,2.1f,11).b(EYE,s*3,6.4f,-10.8f,2.9f,1.25f,.8f);
                for(int j=0;j<3;j++)shell.b(GEM,s*6,9.3f,5-j*4,1.9f,3.3f,1.7f);
                new Part().b(BONE,s*.8f,0,-1.7f,1.7f,1.9f,4.5f).b(BONE,-s*.4f,0,-4,2.8f,1.7f,1.3f)
                        .put(root,"claw"+side(s),s*2.8f,4,-9);
            }
        }
        shell.put(root,"body",0,0,0);
        for(int j=0;j<6;j++) {
            int s = j%2==0?-1:1;
            new Part().b(BRASS,s*2,0,0,5.5f,1.8f,2).b(DARK,s*4.1f,-2.5f,0,1.9f,6.4f,1.7f)
                    .b(crab ? GOLD : GEM,s*4.15f,-5.4f,0,1.6f,1.2f,1.8f)
                    .put(root,"leg"+j,s*(crab?7:5),6,(j/2-1)*4,0,-s*(j/2-1)*.28f,0);
        }
    }

    private static void knight(PartDefinition root, Kind k) {
        boolean shaman=k==SLAG_SHAMAN, archer=k==VERMILION_ARCHER, angel=k==SERAPH_GUARD;
        Part body = new Part().b(DARK,0,16,0,9,12,5).b(BASE,0,21,0,10,8,6)
                .b(BRASS,0,13,0,9.6f,2.2f,6.2f).b(GOLD,0,13,-3.4f,3.4f,2.7f,.95f)
                .b(ROBE,0,10,-2.55f,3.6f,4.4f,1.3f).b(HEM,0,8.1f,-3,3.8f,1,1)
                .b(GOLD,0,21,-3.12f,1.65f,7,.78f).b(GEM,0,21,-3.8f,2.7f,2.8f,.94f);
        Part head = new Part().b(DARK,0,3.8f,0,8,8,8).b(INK,0,3.6f,-3.9f,8.1f,4,1)
                .b(BASE,0,7,0,9,3,9).b(GOLD,0,5.7f,-.45f,9.5f,.86f,9.2f);
        for(int s:SIDES){
            head.b(EYE,s*1.87f,3.65f,-4.52f,2.1f,1.15f,.61f)
                    .b(BRASS,s*3.72f,2.6f,-3.52f,1.6f,5.5f,2);
            if(angel)head.b(PALE,s*4.56f,6.63f,0,2,5,4).b(GOLD,s*5.45f,9.24f,0,1.35f,3.1f,2);
            if(shaman)head.b(BONE,s*4.9f,6.3f,.6f,3.8f,2,2.4f).b(BONE,s*6.44f,8,.6f,1.6f,4.2f,1.8f);
            body.b(GOLD,s*3.4f,17.8f,-3,2.4f,1,1);
            Part arm=new Part().b(DARK,0,-5.2f,0,3.75f,12,4).b(BASE,0,-.7f,0,5,4.5f,6)
                    .b(GOLD,0,-2.6f,0,5.2f,.84f,6.2f).b(BRASS,0,-8.5f,0,4.35f,3.1f,4.6f)
                    .b(GOLD,0,-9.8f,0,4.44f,.71f,4.79f);
            if(s==1 && k==GILT_HALBERDIER) {
                arm.b(BRASS,0,-7,-2.5f,7.1f,12,2).b(BASE,0,-7,-3.8f,6,10,1.1f)
                        .b(GOLD,0,-7,-4.4f,1.6f,10,1).b(LIGHT,0,-7,-5,3,2,.55f);
            }
            var joint = arm.put(root,"arm"+side(s),s*6.4f,22,0,archer?-.52f:-.14f,0,-s*.1f);
            if ((s==-1 && !archer) || (s==1 && archer)) {
                var wrist = joint.addOrReplaceChild("wrist", CubeListBuilder.create(), PartPose.offset(0,9,-2.5f));
                Part tool = new Part();
                if (archer) bow(tool); else weapon(tool,k);
                // The weapon coordinates share the shoulder's origin, but articulation is at the wrist.
                wrist.addOrReplaceChild("tool",tool.cubes,PartPose.offset(0,-9,2.5f));
            }
            if(!shaman && !angel){
                new Part().b(ROBE,0,-4.7f,0,4,10,4.4f).b(BASE,0,-8.5f,-.48f,4.55f,6,5.4f)
                        .b(GOLD,0,-6,0,4.67f,1,5.8f).b(DARK,0,-11.2f,-.5f,4.6f,1.5f,6)
                        .put(root,"leg"+side(s),s*2.98f,12,0);
            }
            if(angel) {
                for(int i=0;i<3;i++){
                    Part wing=new Part().b(PALE,s*5.4f,0,0,11,3,1.3f)
                            .b(GOLD,s*5.1f,1.25f,-.75f,9.6f,.75f,.48f);
                    for(int j=0;j<4;j++) wing.b(j%2==0 ? LIGHT : BASE,s*(6+j*2),-1.6f,0,1.65f,5-j*.7f,1);
                    wing.put(root,"wing"+(i*2+side(s)),s*3,23-i*4,4,0,-s*.27f,s*(i-1)*.82f);
                }
            }
        }
        if(shaman || angel) {
            for(int i=0;i<3;i++)
                body.b(i==1?HEM:ROBE,0,10-i*3.2f,.25f,10+i*1.4f,3.32f,6.5f+i);
            body.b(GOLD,0,2.3f,.25f,13,.8f,8.8f);
        } else {
            body.b(ROBE,0,16,4.25f,9,15,1.7f).b(HEM,0,9,4.4f,9.2f,1.3f,1.9f);
        }
        if(archer) head.b(HEM,0,9.2f,1.8f,2.6f,3,7).b(BONE,0,9.4f,6,1.6f,1.8f,3);
        else if(shaman) head.b(BONE,0,1,-4.1f,4,3.1f,1).b(BONE,0,4,-4.2f,1.2f,4,1.1f);
        else head.b(GOLD,0,4.1f,-4.7f,1.1f,7,1).b(LIGHT,0,6,-5.34f,1.4f,1.5f,.6f);
        if(k==GILT_HALBERDIER)head.b(BRASS,0,8.6f,0,2,2,8).b(HEM,0,10.2f,0,1.4f,2.7f,7);
        body.put(root,"body",0,0,0);
        head.put(root,"head",0,24,0);
    }

    private static void weapon(Part arm,Kind k) {
        arm.b(BRASS,0,-7,-2.7f,1.44f,27,1.54f).b(GOLD,0,-19.9f,-2.7f,2,1.8f,2);
        if(k==GILT_HALBERDIER) {
            arm.b(GOLD,0,3,-2.7f,2.8f,2,2.8f).b(PALE,0,7,-2.7f,2,7,2)
                    .b(LIGHT,0,10,-2.7f,1.25f,4.5f,1.4f).b(BASE,0,5.8f,-5,1.7f,4.6f,5)
                    .b(PALE,0,5.8f,-7.3f,2,7,1.8f);
        } else if(k==SLAG_SHAMAN) {
            arm.b(GOLD,0,3.5f,-2.7f,4,1,3).b(GEM,0,6.4f,-2.7f,4,4,4)
                    .b(LIGHT,0,6.4f,-2.8f,2,5.7f,4.6f).b(BONE,0,5.8f,-5.3f,1.5f,5.8f,1);
        } else {
            arm.b(GOLD,0,-3,-2.7f,7,1.4f,1.8f).b(GEM,0,4,-2.7f,3,13,1.8f)
                    .b(LIGHT,0,4,-2.7f,1.2f,15,2.4f);
        }
    }

    private static void bow(Part arm) {
        arm.b(GOLD,0,-8,-2.5f,1.56f,6,1.5f);
        for(int s:SIDES) {
            arm.b(DARK,0,-8+s*5,-1.7f,1.66f,5.7f,2)
                    .b(GOLD,0,-8+s*7.7f,-.16f,1.91f,2.8f,2.2f)
                    .b(HEM,0,-8+s*9.44f,1.3f,1.55f,2.3f,2);
        }
        arm.b(BONE,0,-8,2.26f,.25f,20,.24f);
    }

    private static void sword(PartDefinition root) {
        Part blade=new Part().b(DARK,0,7,0,1.92f,9,2).b(GOLD,0,2,0,3.5f,2.3f,3)
                .b(GOLD,0,9,0,11,1.6f,2).b(BASE,0,15,0,4,12,1.8f)
                .b(PALE,0,21.4f,0,2.8f,3,1.7f).b(LIGHT,0,23,0,1.46f,1.8f,1)
                .b(GEM,0,15,0,1.4f,12.5f,2.4f).b(INK,0,9,0,5,5,4)
                .b(EYE,0,9,-2.3f,2.32f,2.86f,.7f).b(LIGHT,0,9,-2.73f,1.02f,1.48f,.34f);
        for(int s:SIDES)blade.b(BRASS,s*5.3f,10.2f,0,1.6f,3.5f,2).b(PALE,s*5.3f,12.2f,0,1,1.4f,1.5f);
        blade.put(root,"body",0,0,0);
    }

    private static void moth(PartDefinition root) {
        Part core=new Part().b(DARK,0,7,1.6f,4.6f,4.8f,9).b(BONE,0,6,4,3,3,7);
        Part mask=new Part().b(PALE,0,0,0,6,6,5).b(ROBE,0,-1.2f,-2.6f,2,2,.78f);
        for(int s:SIDES) {
            mask.b(INK,s*1.8f,.5f,-2.55f,2,2.75f,.7f).b(EYE,s*1.8f,.5f,-3,1.1f,1.7f,.48f)
                    .b(GOLD,s*2,3.6f,0,1,3,1).b(LIGHT,s*3,5,0,2.5f,1,1);
            Part wing = new Part().b(DARK,s*6.4f,0,-2,12.6f,1.13f,9).b(BASE,s*6.4f,0,-1,13.5f,1.45f,6)
                    .b(PALE,s*8.5f,0,-5,8,1.43f,4).b(GOLD,s*9,.7f,-2,5,.61f,4)
                    .b(INK,s*9,1,-2,2.8f,.46f,2.8f).b(EYE,s*9,1.3f,-2,1.5f,.53f,1.5f)
                    .b(ROBE,s*5,0,5,9.8f,1,5).b(HEM,s*5,0,4,7,1.55f,3)
                    .b(GEM,s*5.4f,0,7.6f,1.54f,.85f,4);
            wing.put(root,"wing"+side(s),s*1.8f,8.3f,0);
        }
        mask.put(root,"head",0,8,-4);
        core.put(root,"body",0,0,0);
    }

    private static void jelly(PartDefinition root) {
        Part bell=new Part().b(ROBE,0,12.6f,0,12,3.8f,12).b(LIGHT,0,13.3f,0,15,2,15)
                .b(BASE,0,16.5f,0,14,5,14).b(PALE,0,19.6f,0,11,2,11)
                .b(GEM,0,21.2f,0,8,2,8).b(LIGHT,0,22.4f,0,5,1.5f,5);
        for(int s:SIDES) bell.b(INK,s*3,16.6f,-7,3,2.3f,1).b(EYE,s*3,16.7f,-7.5f,1.5f,1.7f,.67f);
        bell.put(root,"body",0,0,0);
        for(int i=0;i<8;i++){
            float length = 6.5f + i%3*1.6f;
            new Part().b(HEM,0,-length/2,0,1.8f,length,1.8f)
                    .b(GEM,0,-length,0,2.4f,2.5f,2.4f).b(LIGHT,0,-length-1.22f,0,1.3f,1.4f,1.3f)
                    .put(root,"tendril"+i,5*(float)Math.cos(i*.7854),12.6f,5*(float)Math.sin(i*.7854));
        }
    }

    private static void oracle(PartDefinition root) {
        Part core=new Part().b(DARK,0,15,0,9,9,9).b(BASE,0,21,0,6,4,6)
                .b(GEM,0,24,0,4,3,4).b(LIGHT,0,26.5f,0,2,3,2)
                .b(BASE,0,9,0,6,4,6).b(ROBE,0,6,0,4,2,4).b(HEM,0,3.6f,0,2,3,2)
                .b(INK,0,15,-4.5f,8,6,1).b(EYE,0,15,-5.3f,6,4,.78f)
                .b(DARK,0,15,-5.82f,1.75f,4,.45f).b(LIGHT,-1,16,-6.05f,1.4f,1.5f,.45f);
        core.put(root,"body",0,0,0);
        Part crown = new Part();
        for(int i=0;i<4;i++){
            float x=8*(float)Math.cos(i*Math.PI/2), z=8*(float)Math.sin(i*Math.PI/2);
            crown.b(GOLD,x,0,z,2.2f,8,2.2f).b(HEM,x,0,z,3.1f,4,3.1f)
                    .b(LIGHT,x,4,z,1.3f,2,1.3f).b(GEM,x,-4,z,1.3f,2,1.3f);
        }
        crown.put(root,"crown",0,15,0);
    }
}
