package io.github.n1ming.iceworld.fauna;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;

/** Cuboid models in sixteenths of a block, facing -Z. Body, head and each limb have independent pivots. */
final class AnimalMeshes {
    private static final int FUR=0, DARK=1, CREAM=2, TIP=3, SPOT=4, TINT=5, DEEP=6, IRIS=7,
            PUPIL=8, PALE=9, HORN=10, TRIM=11, ALT=12, FOOT=13, NOSE=14, GLINT=15;
    private static final int[] SIGNS = {-1,1};

    static LayerDefinition make(String id) {
        MeshDefinition m = new MeshDefinition();
        var root = m.getRoot();
        switch(id) {
            case "snowshoe_hare" -> hare(root);
            case "moon_fox" -> fox(root);
            case "crown_penguin" -> penguin(root);
            case "snow_leopard" -> leopard(root);
            case "winter_wolf" -> wolf(root);
            case "musk_ox" -> ox(root);
            case "cloud_ram" -> ram(root);
            case "dawn_bear" -> bear(root);
            case "aurora_crane" -> crane(root);
            case "ice_seal" -> seal(root);
            case "pine_marten" -> marten(root);
            case "quartz_ibex" -> ibex(root);
            default -> throw new IllegalArgumentException(id);
        }
        return LayerDefinition.create(m,384,192);
    }

    private static final class Part {
        final CubeListBuilder list = CubeListBuilder.create();
        Part cube(int tile, double x, double y, double z, double w, double h, double d) {
            if (2*(w+d)>94 || h+d>46) throw new IllegalArgumentException("UV spill");
            list.texOffs(tile%4*96+1,tile/4*48+1)
                    .addBox((float)(x-w/2),(float)(y-h/2),(float)(z-d/2),(float)w,(float)h,(float)d);
            return this;
        }
        void join(PartDefinition parent,String name,double x,double y,double z) {
            join(parent,name,x,y,z,0,0,0);
        }
        void join(PartDefinition parent,String name,double x,double y,double z,double rx,double ry,double rz) {
            parent.addOrReplaceChild(name,list,PartPose.offsetAndRotation((float)x,(float)y,(float)z,(float)rx,(float)ry,(float)rz));
        }
        Part eyes(double span,double y,double z,double width) {
            for (int s:SIGNS) {
                cube(IRIS,s*span,y,z,width,width*1.2,.42);
                cube(PUPIL,s*(span-.05),y-.07,z-.18,width*.67,width*.94,.36);
                cube(GLINT,s*(span+.12),y-width*.29,z-.4,width*.32,width*.31,.15);
            }
            return this;
        }
    }

    private static void legs(PartDefinition parent,double x,double z,double h,double width,int thigh,int sock,int paw) {
        for(int i=0;i<4;i++) {
            double upper=h*.61;
            new Part().cube(thigh,0,upper*.5,0,width,upper,width*1.15)
                    .cube(sock,0,h*.76,0,width*.78,h*.41,width*.8)
                    .cube(paw,0,h-.67,-.31,width*.94,1.34,width*1.13)
                    .join(parent,"limb"+i,(i%2==0?-1:1)*x,24-h,(i<2?-1:1)*z);
        }
    }

    private static void hare(PartDefinition root) {
        new Part().cube(FUR,0,0,0,5.4,5,7.2).cube(CREAM,0,1.65,-.5,4.9,2.3,6.4)
                .cube(ALT,0,-.6,2,5.8,5.4,4)
                .join(root,"body",0,19.3,.35);
        Part head=new Part().cube(FUR,0,0,-1.4,5,4.3,4.5).cube(CREAM,0,1.1,-3.7,3.3,1.6,1.2)
                .cube(NOSE,0,.39,-4.43,1,.64,.5).eyes(1.72,-.45,-3.6,.9);
        for(int s:SIGNS) {
            head.cube(FUR,s*1.4,-4.24,-.81,1.64,5.53,1.37)
                    .cube(SPOT,s*1.4,-4.22,-1.55,.89,4.2,.22)
                    .cube(TIP,s*1.4,-7.05,-.81,1.68,.9,1.39);
        }
        head.join(root,"head",0,17.32,-2.93);
        for(int i=0;i<4;i++) {
            double k=i<2 ? 1.45 : 2.53;
            new Part().cube(i<2?FUR:ALT,0,1.35,0,k,3.6,k+.25)
                    .cube(CREAM,0,3.45,-.83,k+.3,1.1,k+1.47)
                    .join(root,"limb"+i,(i%2==0?-1:1)*2.19,20,i<2?-2.26:2.12);
        }
        new Part().cube(CREAM,0,0,1,2.8,2.65,2.65).join(root,"tail",0,18.48,4.08);
    }

    private static void fox(PartDefinition root) {
        new Part().cube(FUR,0,0,0,6,5.7,11.4).cube(CREAM,0,2.25,-1,5.9,2.13,9.86)
                .cube(PALE,0,-.2,-4.63,7,6.7,3)
                .join(root,"body",0,15.8,0);
        Part head=new Part().cube(FUR,0,0,-1.6,7.7,5.9,6).cube(CREAM,0,1.15,-4.41,4.1,2.3,3.6)
                .cube(NOSE,0,.47,-6.12,1.85,1.17,1.21).eyes(2.41,-.18,-4.56,1.21)
                .cube(TIP,0,-2.36,-4.65,2,.6,.32).cube(TIP,0,-1.73,-4.65,1.16,.75,.32);
        for(int s:SIGNS) {
            head.cube(DEEP,s*2.42,-3.83,-1.25,2.5,3.37,2.18)
                    .cube(DARK,s*2.68,-5.64,-1.25,1.39,1.37,1.98)
                    .cube(TINT,s*2.42,-3.77,-2.41,1.41,2.09,.28)
                    .cube(PALE,s*3.2,1.42,-2.49,2.22,2.19,4.38);
        }
        head.join(root,"head",0,13.94,-5.8);
        legs(root,2.09,3.81,7.56,1.9,FUR,DARK,FOOT);
        new Part().cube(DARK,0,0,2.31,3.4,3.56,5.45).cube(FUR,0,0,5.54,5.68,5.17,5.36)
                .cube(PALE,0,0,9.2,4.95,4.8,2.98).cube(TIP,0,0,11.18,3.24,3.19,1.91)
                .join(root,"tail",0,15.49,5.22,.33,0,0);
    }

    private static void penguin(PartDefinition root) {
        new Part().cube(FUR,0,0,0,8.56,10.52,6.8).cube(CREAM,0,.53,-2.78,7.06,8.28,2)
                .cube(PALE,0,4.05,-2.31,6.6,2.11,2.12)
                .cube(TIP,0,-3.32,-3.21,3.56,1.65,.89).join(root,"body",0,16.76,0);
        Part head=new Part().cube(FUR,0,-.52,-.43,7.5,6.21,6.9)
                .cube(TRIM,0,.93,-4.46,3.2,1.5,3.8).cube(HORN,0,1.5,-4.26,2.62,.96,3.42);
        for(int s:SIGNS) {
            head.cube(CREAM,s*2.04,.07,-3.77,2.39,3.76,.65)
                    .cube(TIP,s*2.04,-2.08,-3.69,3.09,.87,1.14)
                    .cube(TINT,s*3.84,-2.92,-3.25,1.45,1.23,2)
                    .cube(TIP,s*4.38,-3.9,-1.77,.68,1.5,2.77);
        }
        head.eyes(2.18,-.03,-4.1,1.29).join(root,"head",0,11.15,-.2);
        for(int i=0;i<2;i++) {
            int s=i==0?-1:1;
            new Part().cube(TRIM,0,.28,0,2.5,2.5,2).cube(FOOT,0,1.51,-1,3.79,.98,4.66)
                    .join(root,"limb"+i,2.52*s,22,0);
            new Part().cube(FUR,0,3,0,1.75,6.5,3.93).cube(DARK,0,6.58,.39,1.39,2.1,2.9)
                    .cube(CREAM,0,7.34,.39,1.16,.87,2.42)
                    .join(root,"limb"+(i+2),4.34*s,12.9,0,.23,0,-.17*s);
        }
        new Part().cube(DARK,0,0,1.67,4.74,1.83,4.06).join(root,"tail",0,20,2.68,-.38,0,0);
    }

    private static void leopard(PartDefinition root) {
        Part body=new Part().cube(FUR,0,0,0,8.83,7.84,16.42)
                .cube(CREAM,0,2.85,-1,8.36,3.23,13.9)
                .cube(ALT,0,-1.2,-5.48,9.56,6.8,5.78);
        for(int s:SIGNS) for(int j=0;j<5;j++) {
            double z=-2.45+2.34*j;
            body.cube(SPOT,4.44*s,-2.29+(j%2),z, .32,1.35,1.45)
                    .cube(DARK,4.45*s,.35+(j%2),z-.5,.31,1.5,1.33);
        }
        body.join(root,"body",0,13.96,0);
        Part head=new Part().cube(FUR,0,0,-2.3,8.33,6.48,7.28)
                .cube(CREAM,0,1.83,-5.6,5.14,2.75,3.34)
                .cube(NOSE,0,.92,-7.01,2.02,1.04,1.26).eyes(2.48,-.3,-5.98,1.32);
        for(int s:SIGNS) head.cube(SPOT,s*2.68,-3.49,-1.19,2.61,2.69,1.98)
                .cube(CREAM,s*2.68,-3.5,-2.19,1.5,1.7,.23)
                .cube(DEEP,s*2.67,-1.55,-5.91,2.17,.67,.53)
                .cube(SPOT,s*.95,-2.54,-5.91,1,.86,.32)
                .cube(SPOT,s*3.35,1.32,-5.91,.91,.78,.32);
        head.join(root,"head",0,12.51,-7.99);
        legs(root,3.08,5.72,10.6,2.91,ALT,FUR,CREAM);
        Part tail=new Part().cube(FUR,0,0,6.03,2.56,2.57,13.33);
        for(int i=0;i<4;i++) tail.cube(SPOT,0,0,2+3*i,2.65,2.67,1.12);
        tail.cube(CREAM,0,-.37,13.79,2.45,2.49,2.46)
                .join(root,"tail",0,12.19,7.71,-.39,0,0);
    }

    private static void wolf(PartDefinition root) {
        new Part().cube(FUR,0,0,0,7.15,7.17,13.86)
                .cube(CREAM,0,3.01,-.8,6.92,2,11.1)
                .cube(DARK,0,-.73,-4,9.4,9.29,7.66)
                .cube(PALE,0,1.38,-6.51,7.45,7.42,3.31)
                .cube(TINT,0,3.3,-8.01,3,2.75,.82)
                .join(root,"body",0,13.88,0);
        Part head=new Part().cube(FUR,0,0,-1.72,7.41,6.48,6.02)
                .cube(CREAM,0,1.21,-5.35,4.31,2.79,4.19)
                .cube(NOSE,0,.23,-7.33,2.44,1.4,1.36)
                .cube(PALE,0,-.72,-4.67,1.12,3.8,.66).eyes(2.34,-.52,-4.74,1.29);
        for(int s:SIGNS) {
            head.cube(DARK,s*2.46,-3.53,-.69,2.49,3.94,2.32)
                    .cube(TIP,s*2.75,-5.83,-.68,1.57,1.43,1.76)
                    .cube(ALT,s*2.47,-3.58,-1.83,1.43,2.23,.59)
                    .cube(CREAM,s*3.46,1.04,-1.73,1.83,3.82,4.55)
                    .cube(DEEP,s*2.48,-1.69,-4.76,2.06,.61,.55);
        }
        head.join(root,"head",0,11.63,-6.71);
        legs(root,2.54,4.7,10.65,2.52,FUR,PALE,FOOT);
        new Part().cube(FUR,0,0,4,3.8,3.69,8.42).cube(TIP,0,-.45,8.69,3.22,3.2,2.44)
                .join(root,"tail",0,12.87,5.97,-.48,0,0);
    }

    private static void ox(PartDefinition root) {
        Part body=new Part().cube(FUR,0,0,0,17.88,14,23.65)
                .cube(DARK,0,3.48,.36,18.41,11.58,22.53)
                .cube(SPOT,0,-5.85,-3.34,16.79,5.04,14)
                .cube(TRIM,0,-7.31,-3.14,11.43,2.69,11.94);
        for(int s:SIGNS) for(int i=0;i<6;i++)
            body.cube(i%2==0?ALT:FUR,s*9.16,2+(i%3),-9+i*3.54,1.22,12.52,3.25);
        body.join(root,"body",0,10.52,.94);
        Part head=new Part().cube(DEEP,0,0,-3.72,13.45,14,10.4)
                .cube(FUR,0,-2,-4.66,14.18,11.44,9.74)
                .cube(NOSE,0,3.95,-9.81,8.72,4.99,4.49)
                .cube(HORN,0,-6.34,-5.81,12.21,4,6.44)
                .cube(ALT,0,-3.44,-9.47,8,5.77,1.65)
                .cube(DEEP,0,7.35,-7.81,6.56,4.85,4.97).eyes(4.63,0,-9.59,1.82);
        for(int s:SIGNS) {
            head.cube(HORN,s*7.47,-5.45,-5.9,5.49,3.95,5.17)
                    .cube(HORN,s*10.21,-2.65,-5.99,3.37,6.85,4.39)
                    .cube(HORN,s*11.58,.26,-7.92,4.16,2.73,4.96)
                    .cube(TIP,s*13.12,-1.46,-9.95,2.08,4.53,2.98)
                    .cube(TIP,s*13.27,-4.18,-10.42,1.36,2.57,1.85)
                    .cube(PUPIL,s*2.58,3.83,-12.05,1.48,.95,.47);
        }
        head.join(root,"head",0,11.6,-9.72);
        legs(root,5.79,7.19,11.52,4.85,FUR,CREAM,FOOT);
        new Part().cube(DARK,0,3.69,.53,2.57,8.28,2.78).cube(ALT,0,8.68,.54,3.5,3.71,3.53)
                .join(root,"tail",0,6.84,12.2,.17,0,0);
    }

    private static void ram(PartDefinition root) {
        new Part().cube(ALT,0,0,0,10.08,8.47,14.2).join(root,"body",0,12,0);
        Part fleece=new Part().cube(FUR,0,0,0,13.56,12.37,17.4)
                .cube(PALE,0,-4.33,0,11.63,5.91,15.67)
                .cube(CREAM,0,-5.05,-4.61,12.23,5.84,6.66);
        for(int s:SIGNS) for(int i=0;i<3;i++)
            fleece.cube(i==1?ALT:PALE,s*6.4,1.42,-5.41+i*5.41,2.47,8.18,5.13);
        fleece.join(root,"fleece",0,12,0);
        Part head=new Part().cube(DARK,0,0,-2.77,7.86,8.25,7.11)
                .cube(CREAM,0,-3.79,-1.95,8.83,3.7,8.13)
                .cube(CREAM,0,2.32,-6.32,5.46,3.39,2.35)
                .cube(NOSE,0,2.21,-7.59,2,1.08,.69).eyes(2.35,-.11,-6.34,1.54);
        for(int s:SIGNS) {
            head.cube(TRIM,s*4.89,-2.42,-3.35,4.84,3.2,4.34)
                    .cube(HORN,s*7.1,-.26,-3.73,2.77,5.46,3.39)
                    .cube(HORN,s*6.34,2.19,-4.51,3.69,2.72,3.43)
                    .cube(TRIM,s*5.06,1.3,-5.36,1.91,2.85,2.3);
        }
        head.join(root,"head",0,9.62,-7.3);
        legs(root,3.66,5.13,11,2.87,FUR,DARK,FOOT);
        new Part().cube(CREAM,0,.72,1.37,4.18,3.89,3.7).join(root,"tail",0,10.2,7.91);
    }

    private static void bear(PartDefinition root) {
        new Part().cube(FUR,0,0,0,16.3,14.41,24.26).cube(PALE,0,-3.41,-5.84,16.74,10.6,11.77)
                .cube(SPOT,0,-5.02,-5.84,17.18,4,9.77)
                .cube(TIP,0,-7.42,-6.32,14.89,3.88,10.14)
                .cube(CREAM,0,5.46,0,14.63,5.54,18.73)
                .join(root,"body",0,10.17,1.5);
        Part head=new Part().cube(FUR,0,0,-4,12,10.3,10.46)
                .cube(CREAM,0,2.94,-9.52,8.3,4.88,6)
                .cube(NOSE,0,1.44,-12.19,4.65,2.45,2)
                .cube(SPOT,0,-4.57,-7.76,6.94,2.08,3.83)
                .cube(TIP,0,-3.17,-9.4,2.71,2.13,1.16).eyes(3.68,-.62,-9.21,1.55);
        for(int s:SIGNS) head.cube(SPOT,s*4.42,-5.25,-3.12,3.78,3.74,3.09)
                .cube(HORN,s*4.42,-5.68,-4.61,2.15,2,.63)
                .cube(ALT,s*5.18,1.36,-8.43,2.04,1.9,2.45);
        head.join(root,"head",0,10.73,-9.8);
        for(int i=0;i<4;i++) {
            Part paw=new Part().cube(FUR,0,5.63,0,5.81,12.14,6.31)
                    .cube(ALT,0,11.7,-.46,5.93,3.61,7.21);
            for(int j=-1;j<2;j++) paw.cube(FOOT,j*1.63,13.25,-3.84,.96,1.28,1.8);
            paw.join(root,"limb"+i,i%2==0?-5.12:5.12,10.1,i<2?-7.49:9.22);
        }
        new Part().cube(CREAM,0,0,1.09,3.7,3.92,3.73).join(root,"tail",0,9,13.64);
    }

    private static void crane(PartDefinition root) {
        new Part().cube(FUR,0,0,0,6.39,6.51,11.87)
                .cube(PALE,0,1.8,-1,5.38,4.88,8.67)
                .cube(DEEP,0,-3.29,-4,3.95,7.26,3.38)
                .cube(FUR,0,-6.33,-4.71,3.18,6.93,3.11)
                .join(root,"body",0,11.26,.7);
        new Part().cube(FUR,0,0,-1.4,4.64,4.46,6.79).cube(TIP,0,-2.05,-1,4.19,1.19,4.06)
                .cube(TRIM,0,.31,-7.62,1.66,1.16,6.71)
                .cube(HORN,0,.88,-7.65,1.55,.47,6.83).cube(NOSE,0,.4,-11.31,1.06,.81,1.46)
                .cube(TINT,0,-.89,2.77,2.81,1.49,3.37).eyes(1.37,-.16,-4.81,.91)
                .join(root,"head",0,1.51,-4.36);
        for(int i=0;i<2;i++) {
            int s=i==0?-1:1;
            new Part().cube(FOOT,0,5.58,0,1.14,11.53,1.13).cube(TRIM,0,7,0,1.23,1.53,1.2)
                    .cube(FOOT,0,11.49,-.87,1.83,1.01,3.04)
                    .join(root,"limb"+i,s*1.71,12,.68);
            Part wing=new Part().cube(SPOT,0,2.56,1,1.93,5.72,9.89)
                    .cube(TINT,s*.42,1.45,-1.28,1.84,3.59,6.26);
            for(int j=0;j<4;j++) wing.cube(j%2==0?TIP:DEEP,s*.28,4.25+j*.66,1.1+2.25*j,1.38,5.9+j*.66,2.11);
            wing.join(root,"limb"+(i+2),s*3.16,8.7,-1.1);
        }
        new Part().cube(DEEP,0,0,2.3,4.36,2.37,5.68).cube(SPOT,0,-.43,4.56,2.34,2.25,4.51)
                .join(root,"tail",0,10.2,5.31,.16,0,0);
    }

    private static void seal(PartDefinition root) {
        Part body=new Part().cube(FUR,0,0,0,10.65,7.61,15.88)
                .cube(CREAM,0,2.95,-.39,9.52,2.47,13.88)
                .cube(DARK,0,.56,8.14,8.36,5.74,5.69);
        for(int s:SIGNS) for(int i=0;i<4;i++) body.cube(i%2==0?SPOT:PALE,s*5.34,-1.81+(i%2),-4.6+3*i,.27,1.68,1.53);
        body.join(root,"body",0,19.77,0);
        Part head=new Part().cube(FUR,0,0,-2.24,7.7,6.77,6.27).eyes(2.07,-.63,-5.38,1.61)
                .cube(CREAM,0,1.44,-5.39,5.36,2.78,2.3).cube(NOSE,0,.5,-6.59,1.82,.99,.84);
        for(int s:SIGNS) {
            head.cube(CREAM,s*3.02,1.1,-6.29,3.05,.29,.48)
                    .cube(CREAM,s*3.14,1.82,-6.3,3.71,.29,.48);
            new Part().cube(ALT,0,.15,1.65,3.82,1.97,5.81)
                    .cube(FOOT,0,.28,4.33,3.44,1.59,2.19)
                    .join(root,s<0?"limb0":"limb1",s*4.67,22.36,-4.87,0,s*.78,0);
            new Part().cube(DARK,0,0,2.68,3.46,1.98,6.73).cube(SPOT,0,0,5.89,4.08,1.87,2.44)
                    .join(root,s<0?"limb2":"limb3",s*2.35,21.1,10,.19,s*.36,0);
        }
        head.join(root,"head",0,16.66,-6.61);
        new Part().cube(DARK,0,0,1,4.34,3.24,3.72).join(root,"tail",0,20.85,9.71);
    }

    private static void marten(PartDefinition root) {
        new Part().cube(FUR,0,0,0,4.88,4.57,10.22)
                .cube(CREAM,0,.76,-3.98,5.08,4.18,3.43)
                .cube(TIP,0,-.14,-5.52,2.89,3.79,.82)
                .join(root,"body",0,19.67,0);
        Part head=new Part().cube(FUR,0,0,-1.46,5.3,4.17,4.75)
                .cube(PALE,0,1.08,-3.87,3.23,1.7,2.35).cube(NOSE,0,.49,-4.96,1.38,.76,.65)
                .eyes(1.68,-.16,-3.85,.91);
        for(int s:SIGNS) head.cube(FUR,s*1.99,-2.39,-.74,1.97,1.88,1.4)
                .cube(TRIM,s*1.97,-2.41,-1.45,1.24,1.14,.38);
        head.join(root,"head",0,17.6,-4.56);
        legs(root,1.71,3.28,4.53,1.37,FUR,DARK,FOOT);
        new Part().cube(ALT,0,0,3.31,2.86,2.86,7.56).cube(DARK,0,.49,7.31,2.42,2.48,3.26)
                .join(root,"tail",0,18.63,4.63,.59,0,0);
    }

    private static void ibex(PartDefinition root) {
        new Part().cube(FUR,0,0,0,9.69,8.71,15)
                .cube(CREAM,0,2.96,-.76,9.18,3.63,13.16)
                .cube(DARK,0,-3.51,-5.52,8.1,7.91,5.83)
                .join(root,"body",0,11.54,0);
        Part head=new Part().cube(FUR,0,0,-2.43,6.64,7.91,6.91)
                .cube(CREAM,0,2.39,-5.28,5.07,3.33,4.37)
                .cube(NOSE,0,2.25,-7.16,3.03,1.47,1.27)
                .cube(DARK,0,4.69,-5.38,2.65,3.31,2.28)
                .cube(TIP,0,-1.14,-5.98,1.01,4.98,.46).eyes(2.14,-.37,-5.99,1.07);
        for(int s:SIGNS) {
            head.cube(TRIM,s*4.18,-1.52,-1.49,2.84,1.92,2.11)
                    .cube(DEEP,s*2.29,-4.65,-2.78,2.68,3.45,3.13)
                    .cube(HORN,s*2.68,-7.23,-1.34,2.13,3.29,3.34)
                    .cube(TINT,s*3.11,-9.29,.81,1.69,2.3,3.79)
                    .cube(TIP,s*3.34,-10.28,3.1,1.24,1.61,2.78);
        }
        head.join(root,"head",0,6.34,-6.78);
        legs(root,3.26,5.19,12.67,2.57,FUR,DARK,FOOT);
        new Part().cube(CREAM,0,0,1.31,2.92,2.71,3.82).join(root,"tail",0,9.59,7.31,.42,0,0);
    }
}
