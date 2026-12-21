package sol.magic;
import net.minecraft.world.phys.Vec3;
import net.minecraft.client.Minecraft;

final class MicroPixelFx {
    record Dissolve(Vec3 point,long start,boolean forming,boolean spirit){}
    private static final java.util.Deque<Dissolve> silhouettes=new java.util.ArrayDeque<>();
    static void transition(net.minecraft.world.entity.Entity e,boolean forming){
        if(!(e instanceof SolCloneEntity)||!e.level().isClientSide)return;
        if(silhouettes.size()>=32)silhouettes.removeFirst();
        silhouettes.addLast(new Dissolve(e.position(),e.level().getGameTime(),forming,e instanceof SolSpiritEntity));
    }
    static boolean clear(){return silhouettes.isEmpty();}
    static void reset(){silhouettes.clear();}
    static void silhouettes(SpellMaterials m,float pt){
        var mc=Minecraft.getInstance();
        long now=mc.level.getGameTime();
        silhouettes.removeIf(a->now-a.start>14||now<a.start);
        for(var a:silhouettes){
            if(a.point.distanceToSqr(mc.gameRenderer.getMainCamera().getPosition())>2304)continue;
            double u=Math.clamp((now-a.start+pt)/14,0,1);
            double f=a.forming?1-u:u;
            int count=Math.min(remaining,SpellMotion.quality()==0?42:120);remaining-=count;
            for(int i=0;i<count;i++){
                double h=(i*.618%1)*1.82;
                double width=h>1.5?.26:h>.72?.44:.21;
                Vec3 v=a.point.add(SpellMaterials.ray(i*2.4).scale(width+f*f*(.35+i%5*.2))).add(0,h+f*.45,0);
                m.block(a.spirit?"prismarine_bricks":"quartz_block_top",v,.021+.009*(i%4),i+f,a.spirit?0x80ffef:0xc3c8fa,(float)(a.forming?Math.sin(u*Math.PI):1-u));
            }
        }
    }
    private static int remaining;
    static void frame(){remaining=SpellMotion.quality()==0?420:1200;}
    static void cloud(SpellMaterials m,Vec3 center,double t,double radius,String tile,int tint){
        if(remaining<=0||center.distanceToSqr(Minecraft.getInstance().gameRenderer.getMainCamera().getPosition())>2304)return;
        int count=Math.min(remaining,SpellMotion.quality()==0?13:SpellMotion.budget(38));
        remaining-=count;
        boolean water=tile.equals("water_still");
        for(int i=0;i<count;i++){
            double f=(i*.618+t*.038)%1,theta=i*2.4+t*.08;
            double y=water?(f<.75?1-1.778*f*f:.13*Math.sin((f-.75)*12.566)):f*2-1;
            Vec3 v=SpellMaterials.ray(theta).scale(radius*(water?.2+f:1.7-f)).add(0,radius*y,0);
            int color=water?switch(i%3){case 0->0x1f66b8;case 1->0x4eb8f0;default->0xe8f8ff;}:tint;
            double size=.02+.009*(i%5);
            Vec3 p=center.add(v);
            if((i&1)==0)m.block(tile,p,size,theta,color,.9f);
            else {
                Vec3 dx=SpellMaterials.ray(theta).scale(size);
                m.panel("white_concrete",p.subtract(dx),p.add(dx),p.add(dx).add(0,2*size,0),p.subtract(dx).add(0,2*size,0),color,.92f);
            }
        }
    }
}