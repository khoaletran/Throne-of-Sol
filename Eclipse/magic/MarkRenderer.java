package sol.magic;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import java.util.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.phys.Vec3;

final class MarkRenderer {
    static final String[] MODELS={"","bang_nut_bam","dot_day_bong","giap_bom_kim","dau_than_hong","dau_tinh_dien","vach_no_thoi_gian"};
    private static final int[] START={0,4,2,4,3,2,2};
    private record Key(int owner,int target,int kind){}
    private static final Map<Key,MarkRenderer> marks=new HashMap<>();
    private int age,left,count;
    private boolean impact;
    static void clear(){marks.clear();}
    static boolean empty(){return marks.isEmpty();}
    static void accept(SolMagicNet.MarkFx msg){
        if(msg.kind()<1||msg.kind()>=MODELS.length)return;
        var key=new Key(msg.caster(),msg.target(),msg.kind());
        if(msg.ticks()==0){marks.remove(key);return;}
        if(msg.ticks()<0&&!marks.containsKey(key))return;
        var m=marks.computeIfAbsent(key,k->new MarkRenderer());
        if(m.impact||msg.ticks()<0)m.age=0;
        m.impact=msg.ticks()<0;
        m.left=m.impact?5:msg.ticks()+2;m.count=Math.clamp(msg.count(),0,5);
    }
    static void tick(){marks.values().removeIf(m->{m.age++;return --m.left<=0;});}
    static void render(PoseStack ps,MultiBufferSource buf,Vec3 camera,float partial){
        var mc=Minecraft.getInstance();
        if(mc.level==null||mc.player==null)return;
        int budget=96;
        for(var entry:marks.entrySet()){
            var key=entry.getKey();var m=entry.getValue();
            int kind=key.kind;
            var e=mc.level.getEntity(key.target);var p=mc.level.getEntity(key.owner);
            if(e==null||p==null||!e.isAlive()||!p.isAlive()||e.isInvisibleTo(mc.player)||p.isInvisibleTo(mc.player))continue;
            boolean first=mc.options.getCameraType().isFirstPerson();
            var pos=e.getPosition(partial).add(0,e.getBbHeight()*.55,0);
            if(pos.distanceToSqr(camera)>64*64||first&&e==mc.player&&kind!=SkillMarks.LINK)continue;
            float time=m.age+partial;
            String clip=m.impact?"impact":time<START[kind]?"spawn":"loop";
            float frame=clip.equals("loop")?time-START[kind]:time;
            float alpha=m.impact?Math.min(1,m.left*.35f):.95f;
            float scale=Math.clamp(e.getBbWidth()/.6f,.7f,2f);
            ps.pushPose();
            ps.translate(pos.x,pos.y,pos.z);
            int copies=1;
            switch(kind){
                case SkillMarks.LINK -> {
                    var delta=p.getPosition(partial).add(0,p.getBbHeight()*.55,0).subtract(pos);
                    copies=Math.clamp((int)Math.ceil(delta.length()/2),1,10);
                    ps.mulPose(Axis.YP.rotation((float)Math.atan2(delta.x,delta.z)));
                    ps.mulPose(Axis.XP.rotation((float)-Math.atan2(delta.y,delta.horizontalDistance())));
                    ps.scale(1,1,Math.max(0.01f,(float)delta.length()/copies));scale=1;
                }
                case SkillMarks.ICE -> {ps.mulPose(Axis.YP.rotationDegrees(-e.getYRot()));alpha*=.4f+.18f*m.count;}
                case SkillMarks.ARMOR -> {ps.mulPose(Axis.YP.rotationDegrees(-e.getYRot()));copies=2;}
                default -> {
                    ps.translate(0,e.getBbHeight()*.45+.36,0);
                    ps.mulPose(Axis.YP.rotationDegrees(-mc.gameRenderer.getMainCamera().getYRot()));
                    if(kind==SkillMarks.DEBT){copies=1+m.count;scale=.64f;}
                }
            }
            for(int i=0;i<copies&&budget>0;i++,budget--){
                ps.pushPose();
                if(kind==SkillMarks.LINK)ps.translate(0,0,i);
                if(kind==SkillMarks.ARMOR){
                    int side=i==0?-1:1;
                    ps.translate(side*e.getBbWidth()*.44,e.getBbHeight()*.26,0);
                    ps.mulPose(Axis.YP.rotationDegrees(side*60));
                }
                if(kind==SkillMarks.DEBT){
                    ps.mulPose(Axis.ZP.rotationDegrees((i-m.count*.5f)*32));
                    ps.translate(0,.22,0);
                }
                SolBlockModel.renderClip(MODELS[kind],ps,buf,scale,0,0,0,alpha,0xf000f0,true,clip,frame);
                ps.popPose();
            }
            ps.popPose();
            if(budget<=0)break;
        }
    }
}
