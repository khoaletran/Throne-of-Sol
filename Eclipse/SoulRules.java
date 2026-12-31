package sol;

import java.util.*;
import sol.BossArt.Move;

/** Pure encounter rules. Times are server ticks, posture is normalized to 100. */
final class SoulRules {
    enum Cue {
        GUARD("Đỡ / né",0xfff5f6ff), HEAVY("Đòn nặng",0xffffca50),
        EVADE("⛨ ×  Chỉ né",0xffff6352), SPECIAL("Cơ chế",0xffd69aff);
        final String label; final int color;
        Cue(String label,int color){this.label=label;this.color=color;}
    }
    static boolean ground(Move a){return a.row()==63||a.row()==115;}
    static Cue cue(Move a){
        if(a.support())return Cue.SPECIAL;
        return switch(a.row()){
            case 15,30,60,72,83,98,113,136,153,155,156 -> Cue.EVADE;
            case 3,17,42,45,53,77,95,109,120,128,142 -> Cue.SPECIAL;
            default -> a.hit()>=30||a.rush()?Cue.HEAVY:Cue.GUARD;
        };
    }
    // Only insert a hold before first contact. All subsequent contact frames advance 1:1.
    static float age(float elapsed,int hit,int hold){
        return elapsed-Math.clamp(elapsed-hit+1,0f,(float)hold);
    }
    static int hold(Move a,int phase,int turn,boolean parried){
        if(a.support()||a.hit()<15||a.lock()>=a.hit()-1)return 0;
        if(parried)return 7;
        if(phase>=3 && a.hit()>=22 && (turn+a.row())%2==0)return 6;
        return phase>1 && a.hit()>=25 && (turn+a.row())%3==0 ? 3+phase : 0;
    }
    static int rest(Move a,int original,boolean chain,boolean missed){
        if(a.support())return original;
        int min=a.hit()>=50?32:a.hit()>=40?22:a.hit()>=25?16:12;
        if(chain)min=Math.min(min,a.hit()>=25?7:4);
        if(missed&&a.rush())min=Math.max(min,20);
        return Math.max(min,original);
    }
    enum Trigger { MISS, CRASH, DEFEND, SIDE, REAR, RECOVER, BANNER, ROD }
    record Weak(int row,Trigger trigger,String part,int ticks){
        String hint(){
            return switch(trigger){
                case MISS -> "Dụ đánh hụt";
                case CRASH -> "Dụ lao hụt / vào tường";
                case DEFEND -> "Đỡ chuẩn hoặc né chuẩn";
                case SIDE -> "Đánh bên sườn";
                case REAR -> "Vòng ra sau";
                case RECOVER -> "Đánh khi hồi thế";
                case BANNER -> "Phá cờ đỏ";
                case ROD -> "Dẫn sét vào cột";
            };
        }
        boolean opens(boolean landed,boolean crashed,boolean perfect){
            return switch(trigger){
                case MISS -> !landed;
                case CRASH -> crashed||!landed;
                case DEFEND -> perfect;
                case SIDE,REAR,RECOVER -> true;
                default -> false;
            };
        }
        boolean angle(double dot){
            return switch(trigger){case REAR -> dot<-.25; case SIDE -> Math.abs(dot)<.7; default -> true;};
        }
    }
    static Weak weak(String id){
        return switch(id){
            case "mercury_door_keeper" -> new Weak(2,Trigger.DEFEND,"Chuông khóa",32);
            case "mercurios" -> new Weak(9,Trigger.CRASH,"Khớp cánh",34);
            case "venus_breath_counter" -> new Weak(17,Trigger.REAR,"Bình hương",36);
            case "vespera" -> new Weak(23,Trigger.SIDE,"Tuyến tơ",36);
            case "mars_war_boar" -> new Weak(31,Trigger.CRASH,"Nanh nứt",36);
            case "ares_varkhan" -> new Weak(42,Trigger.BANNER,"Ấn chỉ huy",38);
            case "jupiter_cyclops" -> new Weak(46,Trigger.MISS,"Mắt bão",32);
            case "jovian" -> new Weak(53,Trigger.ROD,"Lõi quá tải",38);
            case "saturn_ember_guard" -> new Weak(63,Trigger.RECOVER,"Khe giáp",30);
            case "anulus" -> new Weak(72,Trigger.RECOVER,"Nhân vàng",34);
            case "kronar" -> new Weak(77,Trigger.DEFEND,"Mắt xích",38);
            case "uranus_dawnless_stag" -> new Weak(85,Trigger.CRASH,"Gạc băng",34);
            case "ourion" -> new Weak(94,Trigger.MISS,"Tinh thể",40);
            case "neptune_black_tide_guard" -> new Weak(100,Trigger.SIDE,"Khớp càng",34);
            case "nereion" -> new Weak(105,Trigger.DEFEND,"Ngạnh đinh ba",34);
            case "earth_root_guard" -> new Weak(115,Trigger.REAR,"Rễ trụ",38);
            case "typhon" -> new Weak(121,Trigger.MISS,"Nụ sinh mệnh",40);
            case "gaia" -> new Weak(136,Trigger.RECOVER,"Nhụy hoa",40);
            case "aethon" -> new Weak(137,Trigger.MISS,"Lông lửa",34);
            case "sol_aureon" -> new Weak(147,Trigger.CRASH,"Quang miện",36);
            default -> throw new IllegalArgumentException(id);
        };
    }
    enum Art { IMPACT, PRESSURE, CONTROL, PRECISION, ALLY, STORM, STANDARD }
    static Art art(String id){
        if(id==null)return Art.STANDARD;
        return switch(id){
            case "sol_hoa","sol_bong_toi","sol_hat_nhan" -> Art.PRESSURE;
            case "sol_thuy","sol_bang","sol_moc","sol_to_tuyen" -> Art.CONTROL;
            case "sol_thach","sol_trong_luc","sol_cu_the","sol_nemea" -> Art.IMPACT;
            case "sol_anh_sang","sol_cat_khong_gian","sol_khe_gio","sol_dich_chuyen","sol_kiem_linh" -> Art.PRECISION;
            case "sol_phan_than","sol_ho_linh","sol_fenrir" -> Art.ALLY;
            case "sol_loi","sol_gio","sol_roc" -> Art.STORM;
            default -> Art.STANDARD;
        };
    }
    static final class Meter {
        float value;
        long last,brokenUntil,immuneUntil,weakUntil,pressureUntil;
        boolean nativeBroken,spent;
        float resistance;
        boolean broken(long t){return t<brokenUntil;}
        boolean weak(long t){return t<weakUntil&&!broken(t);}
        void expose(long t,int duration){weakUntil=Math.max(weakUntil,t+duration);}
        void add(long t,float amount,int party){
            add(t,amount,party,1.0);
        }
        void add(long t,float amount,int party,double postureMult){
            if(t<immuneUntil||amount<=0)return;
            last=t;
            value=Math.min(100,value+amount/((SoulScale.posture(party)/100f)*(float)Math.max(1.0,postureMult)*(1+resistance)));
        }
        boolean tick(long t,int duration,boolean nativeBreak,float nativeProgress){
            boolean edge=nativeBreak&&!nativeBroken;
            nativeBroken=nativeBreak;
            if(t<immuneUntil)return false;
            if(value<100&&t-last>100&&t>pressureUntil)value=Math.max(0,value-.5f);
            if(!nativeBreak)value=Math.max(value,Math.min(99,nativeProgress));
            if(!edge&&value<100)return false;
            value=0;spent=false;weakUntil=0;
            brokenUntil=t+duration;immuneUntil=brokenUntil+40;
            resistance=Math.min(1f,resistance+.25f);
            return true;
        }
        float riposte(long t,float damage,float hp){
            return riposte(t,damage,hp,1);
        }
        float riposte(long t,float damage,float hp,int party){
            if(spent||!broken(t)||damage<=0)return damage;
            spent=true;
            brokenUntil=t+1;
            float cap=party<=1?0.055f:Math.max(0.030f,0.055f/(1f+0.15f*(party-1)));
            return damage+Math.min(hp*cap,damage*1.5f+hp*.01f);
        }
    }
    static final class Fighter {
        long counterUntil,dodgeUntil,lastPhysical=-100,spellStart=-100;
        int spellBudget;
        final long[] serial={-1,-1,-1,-1,-1};
        int charge(int slot,long cast,long now,int requested){
            if(slot<0||slot>=5||serial[slot]==cast)return 0;
            serial[slot]=cast;
            if(now-spellStart>=20){spellStart=now;spellBudget=22;}
            int amount=Math.min(requested,spellBudget);
            spellBudget-=amount;
            return amount;
        }
    }
}

