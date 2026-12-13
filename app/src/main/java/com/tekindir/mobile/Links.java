package com.tekindir.mobile;
import java.net.URI;
import java.util.Locale;
final class Links {
 static boolean valid(String value){try{URI u=new URI(value);String h=u.getHost();if(h==null||!"https".equalsIgnoreCase(u.getScheme())||u.getUserInfo()!=null)return false;h=h.toLowerCase(Locale.ROOT);return h.equals("youtu.be")||h.equals("youtube.com")||h.endsWith(".youtube.com");}catch(Exception e){return false;}}
}