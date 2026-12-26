package site.endmc.realm;

import org.bukkit.ChatColor;
import java.awt.Color;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

final class HexText {
    private static final Pattern HEX = Pattern.compile("&#([A-Fa-f0-9]{6})");
    private HexText() {}
    static String color(String input) {
        if (input == null) return "";
        Matcher m=HEX.matcher(input); StringBuffer out=new StringBuffer();
        while(m.find()) { String h=m.group(1); String repl="§x§"+h.charAt(0)+"§"+h.charAt(1)+"§"+h.charAt(2)+"§"+h.charAt(3)+"§"+h.charAt(4)+"§"+h.charAt(5); m.appendReplacement(out, Matcher.quoteReplacement(repl)); }
        m.appendTail(out); return ChatColor.translateAlternateColorCodes('&', out.toString());
    }
    static String gradient(String text, String from, String to) {
        Color a=Color.decode(from), b=Color.decode(to); StringBuilder out=new StringBuilder();
        int count=Math.max(1,text.length()-1);
        for(int i=0;i<text.length();i++){ float t=(float)i/count; int r=(int)(a.getRed()+(b.getRed()-a.getRed())*t); int g=(int)(a.getGreen()+(b.getGreen()-a.getGreen())*t); int bl=(int)(a.getBlue()+(b.getBlue()-a.getBlue())*t); String h=String.format("%02X%02X%02X",r,g,bl); out.append("§x"); for(char c:h.toCharArray()) out.append('§').append(c); out.append(text.charAt(i)); }
        return out.toString();
    }
}
