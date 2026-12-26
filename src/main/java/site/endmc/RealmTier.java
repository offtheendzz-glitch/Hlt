package site.endmc.realm;
import java.util.Locale;
public enum RealmTier {
 LT5(0,"LT 5","#A7A0B5","#C9C3D4","#777184"), LT4(1,"LT 4","#B7A0D8","#E3C9FF","#9470C4"), LT3(2,"LT 3","#C49BE8","#F0D8FF","#A875D6"), LT2(3,"LT 2","#D4A5F2","#F7DFFF","#B77AE0"), LT1(4,"LT 1","#E5B8FF","#FFE8FF","#B77BEB"),
 HT5(5,"HT 5","#D6B66F","#FFF0BC","#A77A35"), HT4(6,"HT 4","#E0BD78","#FFF2C8","#B58A43"), HT3(7,"HT 3","#E8C987","#FFF5D8","#C49A4F"), HT2(8,"HT 2","#EBD7A2","#FFF8E2","#C7A65D"), HT1(9,"HT 1","#F5E2B0","#FFFFFF","#D6A64D");
 private final int order; private final String display,color,start,end;
 RealmTier(int o,String d,String c,String s,String e){order=o;display=d;color=c;start=s;end=e;}
 public int order(){return order;} public String display(){return display;} public String color(){return color;} public String start(){return start;} public String end(){return end;} public boolean isHighRealm(){return name().startsWith("HT");}
 public RealmTier next(){return values()[Math.min(9,order+1)];} public RealmTier previous(){return values()[Math.max(0,order-1)];}
 public static RealmTier parse(String s){return valueOf(s.replace(" ","").toUpperCase(Locale.ROOT));}
}
