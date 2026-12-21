package sol.magic;

import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import java.util.*;

// Temporary spell scenery. Use the active resource pack's block atlas, including its animated frames.
final class SpellMaterials {
    private static final Vec3 UP=new Vec3(0,1,0);
    private final Matrix4f mat;
    private final MultiBufferSource buffers;
    private final float alpha;
    private final Map<String,TextureAtlasSprite> tiles=new HashMap<>();
    SpellMaterials(MultiBufferSource buf,Matrix4f mat,float alpha){
        this.mat=mat; this.alpha=alpha;
        buffers=buf;
    }
    static Vec3 ray(double a){return new Vec3(Math.cos(a),0,Math.sin(a));}
    void panel(String name,Vec3 a,Vec3 b,Vec3 c,Vec3 d,int color,float opacity){
        int layer=switch(name){
            case "fire_0","fire_1","soul_fire_0","magma"->5;
            case "water_still","prismarine"->2;
            case "white_concrete","black_concrete","gold_block","iron_block"->6;
            case "sea_lantern","glowstone","shroomlight","amethyst_block","redstone_block","quartz_block_top"->7;
            default->name.contains("glass")||name.contains("ice")?7:-1;
        };
        if(layer>=0){
            int tint=switch(name){
                case "black_concrete"->0x140c23;case "gold_block"->0xffcf66;
                case "blue_ice","packed_ice","ice"->0x9feaff;case "amethyst_block"->0xc09cff;
                case "redstone_block"->0xff384b;default->color;
            };
            new SolLayers(buffers,mat).quad(layer,a,b,c,d,tint,opacity*alpha);
            return;
        }
        var tile=tiles.computeIfAbsent(name,k->Minecraft.getInstance().getTextureAtlas(TextureAtlas.LOCATION_BLOCKS)
            .apply(ResourceLocation.withDefaultNamespace("block/"+k)));
        double width=Math.max(a.distanceTo(b),c.distanceTo(d)),height=Math.max(a.distanceTo(d),b.distanceTo(c));
        if(width<=1&&height<=1){patch(a,b,c,d,tile,color,opacity,(float)width,(float)height);return;}
        int nx=(int)Math.ceil(width),ny=(int)Math.ceil(height);
        for(int i=0;i<nx;i++)for(int j=0;j<ny;j++){
            double x=i/width,y=j/height,u=Math.min(1,(i+1)/width),v=Math.min(1,(j+1)/height);
            Vec3 l=a.lerp(b,x),r=a.lerp(b,u),bl=d.lerp(c,x),br=d.lerp(c,u);
            patch(l.lerp(bl,y),r.lerp(br,y),r.lerp(br,v),l.lerp(bl,v),tile,color,opacity,(float)((u-x)*width),(float)((v-y)*height));
        }
    }
    void patch(Vec3 a,Vec3 b,Vec3 c,Vec3 d,TextureAtlasSprite tile,int color,float opacity,float u,float v){
        var vc=buffers.getBuffer(RenderType.entityTranslucent(TextureAtlas.LOCATION_BLOCKS));
        NaturalPowersRenderer.quad(vc,mat,(float)a.x,(float)a.y,(float)a.z,(float)b.x,(float)b.y,(float)b.z,
            (float)c.x,(float)c.y,(float)c.z,(float)d.x,(float)d.y,(float)d.z,
            tile.getU(.001f),tile.getV(.999f),tile.getU(Math.min(.999f,u)),tile.getV(Math.max(.001f,1-v)),((color>>16)&255)/255f,((color>>8)&255)/255f,(color&255)/255f,opacity*alpha);
    }
    static int shade(int color,float light){
        return ((int)(((color>>16)&255)*light)<<16)|((int)(((color>>8)&255)*light)<<8)|(int)((color&255)*light);
    }
    void timber(String tile,Vec3 a,Vec3 b,double width,double depth,double angle,int tint,float opacity){
        if(width<.005||depth<.005||a.distanceToSqr(b)<.0001)return;
        Vec3 axis=b.subtract(a).normalize();
        Vec3 u=axis.cross(Math.abs(axis.y)>.98?ray(angle):UP).normalize();
        Vec3 v=axis.cross(u).scale(depth);
        u=u.scale(width);
        Vec3 p=a.add(u).add(v),q=a.subtract(u).add(v),r=a.subtract(u).subtract(v),s=a.add(u).subtract(v);
        Vec3 x=b.add(u).add(v),y=b.subtract(u).add(v),z=b.subtract(u).subtract(v),w=b.add(u).subtract(v);
        panel(tile,p,q,y,x,tint,opacity);
        panel(tile,q,r,z,y,shade(tint,.76f),opacity);
        panel(tile,r,s,w,z,shade(tint,.87f),opacity);
        panel(tile,s,p,x,w,shade(tint,.67f),opacity);
        panel(tile,x,y,z,w,tint,opacity);
        panel(tile,s,r,q,p,shade(tint,.58f),opacity);
    }
    void block(String tile,Vec3 c,double size,double angle,int tint,float opacity){
        timber(tile,c.add(0,-size,0),c.add(0,size,0),size,size,angle,tint,opacity);
    }
    void tuft(String tile,Vec3 root,double size,double yaw,int tint,float opacity){
        Vec3 up=root.add(0,size,0);
        for(int i=0;i<2;i++){
            Vec3 offset=ray(yaw+i*Math.PI*.5).scale(size*.48);
            panel(tile,root.subtract(offset),root.add(offset),up.add(offset),up.subtract(offset),tint,opacity);
        }
    }
    void tree(Vec3 foot,double height,double growth,int seed,float time){
        if(growth<=0)return;
        double yaw=seed*2.4;
        Vec3 lean=ray(yaw).scale(height*.1);
        double h=height*Math.min(1,growth*1.55);
        Vec3 fork=foot.add(lean).add(0,h*.58,0);
        Vec3 tip=fork.subtract(lean.scale(.68)).add(0,h*.39,0);
        double width=Math.min(.54,height*.076)*Math.sqrt(growth);
        String bark=seed%3==0?"cherry_log":"oak_log";
        timber(bark,foot,fork,width,width,yaw,0xffffff,1);
        timber(bark,fork,tip,width*.72,width*.72,yaw,0xffefcd,1);
        double leaves=Math.clamp((growth-.33)*1.5,0,1);
        for(int j=0;j<5;j++){
            Vec3 dir=ray(yaw+j*2.4);
            Vec3 ankle=foot.add(dir.scale(width*3)).add(0,.03,0);
            timber(bark,ankle,foot.lerp(fork,.33),width*.32,width*.36,0,0xeab782,1);
            if(leaves<=0)continue;
            Vec3 joint=fork.add(dir.scale(h*.18*leaves)).add(0,h*(.03+.033*j),0);
            Vec3 crown=joint.add(dir.scale(h*.076*leaves)).add(0,h*.17,0);
            timber(bark,fork,joint,width*.45,width*.4,0,0xffdfae,1);
            timber(bark,joint,crown,width*.29,width*.29,0,0xffefc3,1);
            double radius=height*.16*leaves;
            boolean pink=seed%3==0;
            String leaf=pink?"cherry_leaves":j%2==0?"flowering_azalea_leaves":"azalea_leaves";
            timber(leaf,crown.add(0,-radius*.55,0),crown.add(0,radius*.75,0),radius,radius*.92,0,0xe3ffea,1);
            block(leaf,crown.add(0,radius*.75,0),radius*.65,0,0xffffff,1);
            if(j%2==0)tuft("cave_vines",crown.add(dir.scale(radius*.78)).add(0,-radius*1.6,0),radius*1.7,time*.013,0xcaff9e,1);
            tuft(pink?"pink_tulip":"fern",ankle,radius*.92,yaw,0xdcffb0,1);
        }
        block(seed%3==0?"cherry_leaves":"flowering_azalea_leaves",tip,height*.213*leaves,0,0xffffff,1);
    }
    void crystal(Vec3 foot,Vec3 axis,double w,double angle,float opacity){
        if(axis.lengthSqr()<.001||w<.01)return;
        Vec3 top=foot.add(axis);
        Vec3 neck=foot.add(axis.scale(.72));
        for(int j=0;j<6;j++){
            Vec3 a=ray(angle+j*Math.PI/3).scale(w),b=ray(angle+(j+1)*Math.PI/3).scale(w);
            Vec3 lo=foot.add(a),hi=neck.add(a.scale(.79)),next=neck.add(b.scale(.79));
            int tint=switch(j%3){case 0->0xffffff;case 1->0x73c7ff;default->0xbbfaff;};
            panel(j%2==0?"packed_ice":"blue_ice",lo,foot.add(b),next,hi,tint,opacity);
            panel("snow",hi,next,top,top,tint,opacity);
            panel("sea_lantern",lo,lo.lerp(foot.add(b),.06),hi.lerp(next,.06),hi,0xc9ffff,opacity);
        }
    }
    void glacier(Vec3 base,double scale,double rise,double shatter,int seed){
        if(rise<=0)return;
        double yaw=seed*2.4;
        for(int j=0;j<5;j++){
            Vec3 dir=ray(yaw+j*2.4);
            double height=scale*rise*(j==0?1:.35+j*.09);
            Vec3 root=base.add(dir.scale(j==0?0:scale*.13));
            if(shatter<.86){
                Vec3 axis=dir.scale(height*(j==0?.16:.49)).add(0,height*(1-shatter),0);
                crystal(root,axis,height*.15*(1-shatter),yaw,(float)(1-shatter));
            }
            if(shatter>0){
                Vec3 chip=root.add(dir.scale(shatter*scale*.76)).add(0,scale*(.24+.54*Math.sin(shatter*Math.PI+j*.24)),0);
                block(j%2==0?"snow":"blue_ice",chip,scale*.07*(1-shatter),yaw+shatter*6,0xc8ffff,1);
            }
            Vec3 patch=root.add(dir.scale(.4));
            timber("frosted_ice_1",patch,patch.add(0,.07,0),scale*.19,scale*.14,yaw,0xdeffff,.95f);
        }
    }

    void awaken(String key,Vec3 base,Vec3 side,Vec3 forward,float t,double size){
        double k=size/2.5;
        switch(key){
            case "cu_the" -> {
                for(int sign:new int[]{-1,1}){
                    Vec3 p=base.add(side.scale(sign*1.85*k));
                    timber("stone_bricks",p,p.add(0,k*3.5,0),.57,.53,0,0xffffff,1);
                    for(int j=0;j<4;j++)block("polished_andesite",p.add(forward.scale((j-1.5)*.44)).add(0,3.55*k,0),.33,t*.05,0xffffff,1);
                }
            }
            case "hat_nhan" -> {
                Vec3 core=base.add(0,2.7,0);
                block("sea_lantern",core,.52*k,t*.2,0xffffff,1);
                for(int i=0;i<36;i++){
                    double a=t*.16+i*.524;
                    block("magma",core.add(ray(i/12*2.094).scale(Math.cos(a)*size)).add(0,Math.sin(a)*size,0),.115,a,0xffffff,1);
                }
            }
            case "kiem_linh" -> {
                for(int i=0;i<9;i++){
                    Vec3 p=base.add(ray(i*.698+t*.03).scale(size)).add(0,1.4+Math.sin(t*.25+i)*.55,0);
                    crystal(p,UP.scale(2.1),.23,i,1);
                    timber("gold_block",p.subtract(side.scale(.5)),p.add(side.scale(.5)),.08,.08,i,0xffffff,1);
                }
            }
            case "tu_cuc" -> {
                for(int sign:new int[]{-1,1}){
                    Vec3 p=base.add(side.scale(sign*size));
                    timber(sign>0?"copper_block":"oxidized_copper",p,p.add(0,2.4,0),.33,.33,t*.08,0xffffff,1);
                    for(int i=0;i<15;i++){
                        double a=(i/15.+t*.05)%1;
                        block("iron_block",p.subtract(side.scale(sign*2*size*a)).add(0,1.4+sign*Math.sin(Math.PI*a),0),.09,i+t,0xffffff,1);
                    }
                }
            }
            case "di_chat" -> {
                for(int i=0;i<12;i++){
                    Vec3 p=base.add(ray(i*.524+t*.04).scale(size));
                    timber(i%3==0?"oak_log":i%3==1?"iron_block":"light_blue_stained_glass",p,p.add(0,.85+1.4*k,0),.22,.39,i,0xffffff,.9f);
                }
            }
            case "luat_an" -> {
                for(int i=0;i<3;i++){
                    Vec3 p=base.add(ray(i*2.094).scale(size));
                    Vec3 off=ray(i*2.094+Math.PI/2).scale(.76);
                    String tile=i==2?"emerald_block":"calcite";
                    for(int sign:new int[]{1,-1})timber(tile,p.add(off.scale(sign)),p.add(off.scale(sign)).add(0,k*3,0),.11,.11,0,0xffffff,1);
                    timber(tile,p.add(off).add(0,k*3,0),p.subtract(off).add(0,k*3,0),.12,.12,0,0xffffff,1);
                }
            }
            case "doi_no" -> {
                Vec3 p=base.add(0,3,0),arm=side.scale(size).add(0,Math.sin(t*.2)*.48,0);
                timber("gold_block",p.subtract(arm),p.add(arm),.11,.11,0,0xffffff,1);
                for(int sign:new int[]{1,-1}){
                    Vec3 tray=p.add(arm.scale(sign)).add(0,-1.36,0);
                    timber("iron_block",tray,tray.add(0,1.36,0),.05,.05,0,0xffffff,1);
                    timber("gold_block",tray,tray.add(0,.13,0),.63,.63,.78,0xffffff,1);
                    block(sign>0?"redstone_block":"emerald_block",tray.add(0,.45,0),.29,t*.09,0xffffff,1);
                }
            }
        }
    }
    void field(String key,Vec3 o,Vec3 end,Vec3 head,Vec3 side,Vec3 forward,double radius,float u,float t,long seed){
        if(key.equals("song_rut"))head=o.add(forward.scale(36*(1-Math.abs(2*u-1))));
        String dust=switch(key){
            case "roi_trieu","trieu_dao","hoi_luu","song_rut"->"water_still";
            case "dem_trang","manh_suong","bang_toai","han_phong"->"packed_ice";
            case "hoa_dan","hoa_quyen","nhat_viem","hoa_cau"->"fire_0";
            case "lien_loi","thien_loi","loi_giang"->"amethyst_block";
            case "mat_xoay","bao_cheo"->"white_stained_glass";
            default->null;
        };
        if(dust!=null)MicroPixelFx.cloud(this,head,t,Math.clamp(radius*.4,.45,3),dust,0xffffff);
        double rise=Math.min(1,u*4),wave=Math.sin(u*Math.PI),phase=seed%77;
        int count=SpellMotion.budget(12);
        switch(key){
            case "goi_linh","giu_chot","hop_linh" -> {
                boolean merge=key.equals("hop_linh"), guard=key.equals("giu_chot");
                Vec3 core=end.add(0,(merge?1.55:.7)+.14*Math.sin(t*.27),0);
                if(!merge) {
                    block("sea_lantern",core,.24,t*.09,0xdfffff,1);
                    tuft("soul_fire_0",core.add(0,.13,0),.82,t*.07,0xffffff,.94f);
                }
                for(int sign:new int[]{-1,1}) {
                    Vec3 root=core.add(side.scale(sign*(merge?.38:.22)));
                    for(int j=0;j<(merge?8:4);j++){
                        Vec3 tip=root.add(side.scale(sign*(.7+j*(merge?.31:.18))*rise))
                                .add(0,.94-j*.23+.24*Math.sin(t*.22+j*.3),0);
                        timber("prismarine_bricks",root,tip,.13,.045,0,0xb4ffff,.87f);
                        crystal(tip,tip.subtract(root).normalize().scale(.38),.11,j,.85f);
                    }
                }
                if(guard)for(int i=0;i<6;i++){
                    Vec3 foot=end.add(ray(i*Math.PI/3).scale(radius*rise));
                    timber("dark_prismarine",foot,foot.add(0,1.25,0),.23,.17,i,0xffffff,1);
                    tuft("soul_fire_0",foot.add(0,1.22,0),.72,i,0xffffff,1);
                }
            }
            case "rung_thuc","ghep_canh","bang_toai","dem_trang","dia_thanh","bam_dat","doi_chan","tru_bazan" -> {
                boolean ice=key.equals("dem_trang")||key.equals("bang_toai");
                boolean tree=key.equals("rung_thuc")||key.equals("ghep_canh");
                boolean large=radius>10;
                int n=key.equals("tru_bazan")||key.equals("bang_toai")?1:SpellMotion.budget(large?(ice?19:14):6);
                var camera=Minecraft.getInstance().gameRenderer.getMainCamera().getPosition();
                for(int i=0;i<n;i++){
                    double f=(i+.5)/n;
                    double angle=phase+i*2.39996;
                    Vec3 v=ray(angle);
                    double dist=n==1?0:radius*(.26+.7*f);
                    Vec3 foot=key.equals("doi_chan")?o.lerp(end,f).add(0,-1.05,0):end.add(v.scale(dist));
                    if(foot.distanceToSqr(camera)<(large?13:2.25))continue;
                    double growth=Math.clamp((u-f*.25)*5,0,1);
                    double h=(large?5.8:2.35)*(.72+.58*Math.sin(i*2.81+1)*.5);
                    if(tree)tree(foot,h*1.42,growth,i,t);
                    else if(ice)glacier(foot,h,growth,Math.clamp((t-(large?18:10))/10,0,1),i);
                    else {
                        int steps=key.equals("tru_bazan")?6:large?5:2;
                        for(int j=0;j<steps;j++){
                            double size=key.equals("tru_bazan")?.71:large?.91:.39;
                            double height=h*growth/steps;
                            Vec3 bottom=foot.add(0,height*j,0);
                            timber(j%3==2?"cracked_deepslate_bricks":"polished_basalt_side",bottom,bottom.add(0,height,0),size,size,angle,0xfff1d4,1);
                            if(j<steps-1)timber("magma",bottom.add(0,height,0),bottom.add(0,height+.05,0),size+.016,size+.016,angle,0xffbc68,.9f);
                        }
                    }
                }
            }
            case "nhat_viem","hoa_bo","hoa_cau","hoa_quyen","hoa_dan" -> {
                boolean sun=key.equals("nhat_viem");
                if(sun&&t>56){
                    for(int j=0;j<8;j++)tuft("fire_0",end.add(ray(j*Math.PI/4).scale(6)),6+Math.sin(t+j),j,0xffaf53,1);
                }
                if(key.equals("hoa_cau")||key.equals("hoa_dan")){
                    double w=key.equals("hoa_cau")?.88:.28;
                    block("shroomlight",head,w,t*.29,0xffffff,1);
                    tuft("fire_0",head.add(0,-w,0),w*3,t*.23,0xffffff,1);
                }
                for(int i=0;i<count;i++){
                    double f=i/(double)count;
                    Vec3 pt=sun?end.add(ray(phase+i*2.4).scale(radius*(t<56?.88:(t-56)/14))).add(0,.1,0):
                        o.lerp(head,f).add(0,key.equals("hoa_bo")?-1.1:-.28,0);
                    double h=sun?(t<56?.6:2.4+Math.sin(i+t*.5)):key.equals("hoa_quyen")?1.35:.68;
                    tuft("fire_0",pt,h*(.85+.19*Math.sin(i+t)),phase+i,0xffffcc,.91f);
                }
            }
            case "manh_suong","truot_bang","han_phong" -> {
                if(key.equals("manh_suong")){
                    for(int j=-1;j<=1;j++)crystal(head.subtract(forward).add(side.scale(j*u*3)),forward.add(side.scale(j*.2)).scale(1.52),.24,t*.3,1);
                }
                else for(int i=0;i<count;i++){
                    Vec3 c=o.lerp(head,i/(double)count).add(0,-1.1,0);
                    if(key.equals("truot_bang"))timber("blue_ice",c,c.add(0,.13,0),.59,.59,t*.03+i,0xb5ffff,.85f);
                    else crystal(c.add(side.scale(Math.sin(i*1.9)*i*.18)),forward.add(0,.44,0).scale(.55),.16,i,.87f);
                }
            }
            case "vo_go" -> {
                for(int sign:new int[]{-1,1}){
                    Vec3 p=end.add(side.scale(.41*sign));
                    timber("oak_log",p,p.add(0,.36*rise,0),.14,.2,0,0xffefb9,1);
                    block("azalea_leaves",p.add(0,.38*rise,0),.135,t*.04,0xbfff7f,1);
                    timber("oak_log",p.add(0,-.63,0),p.add(0,-.28,0),.16,.1,0,0xffefb9,1);
                }
            }
            case "re_neo","hat_gai" -> {
                for(int i=0;i<7;i++){
                    Vec3 v=ray(i*.898);
                    if(key.equals("re_neo")){
                        Vec3 a=o.lerp(head,i/7.).add(0,-1.09,0),b=o.lerp(head,(i+1)/7.).add(0,-1,0);
                        timber("mangrove_roots_side",a,b,.3,.33,0,0xfaf1a4,1);
                        tuft("sweet_berry_bush_stage3",b,.8,i,0xd7ff98,1);
                    }else tuft("sweet_berry_bush_stage3",head.add(v.scale(.24)),.46,i,0xe1ffa1,1);
                }
            }
            case "thien_loi","loi_giang","lien_loi" -> {
                for(int i=0;i<count;i++){
                    Vec3 pt=end.add(ray(i*2.4).scale((i%4+1)*(key.equals("thien_loi")?2.4:.68)));
                    if(key.equals("thien_loi"))timber("black_concrete_powder",pt.add(0,13+i%3,0),pt.add(0,14+i%3,0),3.2,2,i,0xbacaff,.69f);
                    block("sea_lantern",pt.add(0,.22+Math.abs(Math.sin(t*.27+i))*1.2,0),.088,i+t*.1,0xb7edff,.94f);
                }
            }
            case "mat_xoay","bao_cheo","doi_luong","phong_bo","don_gio","ung_hoa" -> {
                for(int i=0;i<count;i++){
                    double f=(i*.381+t*.038)%1;
                    Vec3 v=ray(t*.32+i*2.4);
                    Vec3 c=key.equals("mat_xoay")?end.add(v.scale(.7+f*5)).add(0,7*f,0):o.lerp(head,f).add(v.scale(1.2)).add(0,.62,0);
                    block(i%3==0?"gravel":"oak_leaves",c,.1+.07*(i%3),t*.25+i,i%3==0?0xe2e1df:0xafff81,.85f);
                }
            }
            case "muc_dem","doat_anh","lan_bong","nhat_thuc" -> {
                for(int i=0;i<count;i++){
                    Vec3 v=ray(i*2.4+t*.02);
                    Vec3 a=key.equals("nhat_thuc")?end.add(v.scale(radius*(1-u))):o.lerp(head,i/(double)count).add(0,-1.04,0);
                    tuft("soul_fire_0",a,key.equals("nhat_thuc")?2.8:.77,i,0xb345ee,.76f);
                }
            }
            case "roi_trieu","trieu_dao","hoi_luu","song_rut" -> {
                for(int i=0;i<count;i++){
                    boolean wavefront=key.equals("song_rut");
                    if(wavefront&&i%3==0)MicroPixelFx.cloud(this,head.add(side.scale((i/(double)count-.5)*32)),t+i,2.8,"water_still",0xffffff);
                    if(wavefront)continue;
                    Vec3 c=o.lerp(head,i/(double)count).add(0,Math.cos(t*.46+i)*.4,0);
                    block("water_still",c,.055,t*.1+i,0x76ceff,.86f);
                    block("snow",c.add(0,.12,0),.033,i,0xdfffff,.82f);
                }
            }
            case "hoi_tu","man_quang","tach_quang","tia_som","xuyen_quang" -> {
                for(int i=0;i<7;i++){
                    Vec3 c=o.add(forward.scale(1.72)).add(side.scale(Math.cos(i*.898+t*.045)*1.21)).add(0,Math.sin(i*.898+t*.045)*1.21,0);
                    crystal(c,forward.scale(.7*wave),.115,i,.91f);
                }
            }
            case "khoanh_ngung","nhip_kep","dau_gio" -> {
                for(int i=0;i<12;i++){
                    double a=i*Math.PI/6;
                    Vec3 p=end.add(ray(a).scale(radius*.91));
                    timber(i%3==0?"gold_block":"cut_copper",p,p.add(0,i%3==0?.44:.16,0),.11,.22,a,0xffe999,1);
                }
            }
            case "luoi_to","thien_la","keo_chi" -> {
                for(int i=0;i<8;i++)tuft("cobweb",head.add(ray(i*.785).scale(radius*.76)),Math.min(2,radius*.32),i,0xdcf3ff,.69f);
            }
        }
    }
}
