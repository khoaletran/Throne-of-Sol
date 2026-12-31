package sol.magic;
import java.nio.file.*;
import java.util.Properties;
import static sol.magic.LowHealthRules.*;
public class LowHealthTest {
    public static void main(String[] args)throws Exception{
        assert ratio(0,20)==1&&ratio(14,140)==.1f&&ratio(2,0)==1;
        assert alpha(.30f)==0&&alpha(.1f)==.50f&&alpha(.05f)==.70f;
        for(int i=1;i<=3000;i++){
            float h=i/10000f;
            assert alpha(h)<=alpha((i-1)/10000f);
            assert depth(h)<=depth((i-1)/10000f);
            assert pulse(h,.12f,true)==0;
        }
        var state=new LowHealthRules();
        assert !state.tick(.10f)&&state.tick(.09f);
        state.tick(.09f);state.tick(.09f);
        assert state.shown==.09f;
        for(int i=0;i<11;i++)assert !state.tick(1);
        assert state.shown<.30f;
        state.tick(1);assert state.shown==.30f;
        for(float hp:new float[]{.12f,.1f,.09f,.03f}){
            state=new LowHealthRules();
            int count=0;
            for(int i=0;i<1200;i++)if(state.tick(hp))count++;
            assert hp>=.1f?count==0:Math.abs(count-bpm(hp))<=1;
        }
        Properties props=new Properties();
        FxOptions.read(props);
        assert FxOptions.lowHealth();
        props.setProperty("lowHealth","false");FxOptions.read(props);
        Properties saved=new Properties();FxOptions.write(saved);
        assert "false".equals(saved.getProperty("lowHealth"));
        for(String name:new String[]{"blood_vignette","blood_edges","blood_veins","death_shadow"}){
            var im=javax.imageio.ImageIO.read(Path.of("Eclipse/resources/assets/solrpg/textures/gui/low_health/"+name+".png").toFile());
            assert im.getWidth()==512&&im.getHeight()==288&&im.getColorModel().hasAlpha();
            for(int x=113;x<399;x++)for(int y=63;y<225;y++)assert im.getRGB(x,y)>>>24==0;
        }
        System.out.println("HP thresholds, fade 3/12, BPM, reduced flash, option persistence, 4 transparent centers");
    }
}
