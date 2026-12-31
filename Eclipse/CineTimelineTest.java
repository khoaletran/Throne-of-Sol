package sol.magic;

import java.nio.file.*;
import com.google.gson.*;
import java.util.*;

public final class CineTimelineTest {
    static void check(boolean ok,String why){if(!ok)throw new AssertionError(why);}
    static final java.util.Set<String> silhouettes=new java.util.HashSet<>();
    static void textures(Path root,String key)throws Exception{
        var folder=root.resolve("assets/solrpg/textures/cine40/"+key);
        var files=key.startsWith("race_")?List.of("base","break","shards"):List.of("base","flow","break","shards");
        
        for(String name:files){
            var image=javax.imageio.ImageIO.read(folder.resolve(name+".png").toFile());
            check(image.getWidth()==512&&image.getHeight()==288&&image.getColorModel().hasAlpha(),key+" RGBA");
            {
                var alpha=image.getAlphaRaster().getSamples(0,0,512,288,0,(int[])null);
                check(silhouettes.add(name+Arrays.hashCode(alpha)),key+" duplicate silhouette "+name);
            }
            if(name.equals("shards")){
                var hashes=new HashSet<Integer>();
                for(int i=0;i<6;i++){
                    int[] pixels=image.getRGB(14+i%3*170,i/3*144,144,144,null,0,144);
                    long count=Arrays.stream(pixels).filter(p->(p>>>24)>32).count();
                    check(count>140&&count<144*144*.75&&hashes.add(Arrays.hashCode(pixels)),key+" fragment "+i);
                }
            }else{
                var center=image.getRGB(46,26,420,236,null,0,420);
                check(Arrays.stream(center).allMatch(p->(p>>>24)==0),key+" center");
                int[] px=image.getRGB(0,0,512,288,null,0,512);
                check(Arrays.stream(px).anyMatch(p->(p>>>24)>40),key+" empty "+name);
                if(name.endsWith("base")){
                    check(Arrays.stream(px).map(p->p>>>24).distinct().count()>128,key+" gradient");
                    for(int x:new int[]{0,472})for(int y:new int[]{0,248}){
                        long corner=Arrays.stream(image.getRGB(x,y,40,40,null,0,40)).map(p->p>>>24).sum();
                        long edge=Arrays.stream(image.getRGB(236,y,40,40,null,0,40)).map(p->p>>>24).sum();
                        check(corner>edge,key+" corner");
                    }
                }
            }
        }
    }
    public static void main(String[] args)throws Exception{
        Path root=Path.of("Eclipse/resources");
        var powers=JsonParser.parseString(Files.readString(root.resolve("data/solrpg/solmagic/registry.json"))).getAsJsonObject().getAsJsonArray("powers");
        var paths=new HashSet<List<CineTimeline.Shot>>();
        for(var elem:powers){
            String slug=elem.getAsJsonObject().get("slug").getAsString();
            textures(root,slug);
            var path=new ArrayList<CineTimeline.Shot>();
            for(int i=0;i<=100;i++)path.add(CineTimeline.orbit(slug,i*.01));
            check(paths.add(path),slug);
        }
        check(paths.size()==22,"registry");
        for(int id=1;id<=9;id++)for(int tier=2;tier<=3;tier++){
            textures(root,"race_"+id+"/c"+tier);
            check(CineTimeline.valid(id,tier),"validation");
            var path=new ArrayList<CineTimeline.Shot>();
            for(int i=0;i<=100;i++)path.add(CineTimeline.race(id,tier==3,i*.01));
            check(paths.add(path),"race orbit");
            for(String locale:List.of("vi_vn","en_us")){
                var lang=JsonParser.parseString(Files.readString(root.resolve("assets/solrpg/lang/"+locale+".json"))).getAsJsonObject();
                check(lang.has("solrpg.race."+id+".t"+tier+".title"),locale+id);
            }
        }
        for(var path:paths)for(var p:path)
            check(Double.isFinite(p.angle())&&Math.abs(p.height())<4&&p.distance()>3&&p.distance()<=7,"camera bounds");
        for(var film:List.of(CineTimeline.POWER,CineTimeline.T2,CineTimeline.T3)){
            boolean high=film==CineTimeline.T3;
            check(film.shards()==(high?36:24)&&film.borderScale(0)==1.18f&&film.borderScale(film.peak())==1,"border");
            check(film.crack(film.peak()-(high?10:8))==0&&film.crack(film.peak()-1)>.9&&film.crack(film.peak())==0,"fracture");
            check(film.flash(film.peak())==.30f&&film.flash(film.peak()+3)==0,"glint");
            check(film.length()==(high?150:120)&&film.peak()==(high?50:40),"time");
            check(film.exit(film.returnAt())==0&&film.exit(film.length())==1,"restore");
            check(film.title(film.peak())==0&&film.title(film.titleIn()+8)==1&&film.title(film.titleOut())==0,"title");
        }
        float prev=0;
        for(int i=0;i<=1200;i++){
            float t=i/10f,f=CineTimeline.modelTime(t);
            check(f>=prev&&f-prev<=.111f,"timeline "+t);
            if(t>=40&&t<=54)check(Math.abs(f-(t-23))<.001,"impact");
            prev=f;
        }
        check(prev==76&&!CineTimeline.valid(0,3)&&!CineTimeline.valid(1,1)&&!CineTimeline.valid(10,2),"end");
        System.out.println("22 powers + 18 evolutions, 4040 orbit samples, 1201 frames, VI/EN titles, 142 active RGBA textures, 240 sprites");
    }
}
