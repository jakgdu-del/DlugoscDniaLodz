package pl.dzien.lodz;
import android.appwidget.*; import android.content.*; import android.widget.RemoteViews; import java.time.*; import java.time.format.DateTimeFormatter; import java.util.Locale;
public class Widget extends AppWidgetProvider {
 static final ZoneId Z=ZoneId.of("Europe/Warsaw");
 static int duration(LocalDate d) {
  double jd=d.toEpochDay()+2440587.5+.5, t=(jd-2451545)/36525;
  double L=(280.46646+t*(36000.76983+t*.0003032))%360;
  double M=357.52911+t*(35999.05029-.0001537*t);
  double C=Math.sin(Math.toRadians(M))*(1.914602-t*(.004817+.000014*t))+Math.sin(Math.toRadians(2*M))*(.019993-.000101*t)+Math.sin(Math.toRadians(3*M))*.000289;
  double om=125.04-1934.136*t, lam=L+C-.00569-.00478*Math.sin(Math.toRadians(om));
  double eps=23+(26+(21.448-t*(46.815+t*(.00059-t*.001813)))/60)/60+.00256*Math.cos(Math.toRadians(om));
  double dec=Math.asin(Math.sin(Math.toRadians(eps))*Math.sin(Math.toRadians(lam))), lat=Math.toRadians(51.7592);
  double h=Math.acos(Math.cos(Math.toRadians(90.833))/(Math.cos(lat)*Math.cos(dec))-Math.tan(lat)*Math.tan(dec));
  return (int)Math.round(Math.toDegrees(h)*480);
 }
 static String fmt(int s){return String.format(Locale.ROOT,"%02d:%02d:%02d",s/3600,s%3600/60,s%60);}
 public static void update(Context c,int[] ids){
  LocalDate d=LocalDate.now(Z); int today=duration(d), min=Integer.MAX_VALUE,max=0;
  for(LocalDate p=d.withDayOfYear(1);p.getYear()==d.getYear();p=p.plusDays(1)){int v=duration(p);min=Math.min(min,v);max=Math.max(max,v);}
  int delta=today-duration(d.minusDays(1)); AppWidgetManager m=AppWidgetManager.getInstance(c);
  for(int id:ids){RemoteViews v=new RemoteViews(c.getPackageName(),R.layout.widget);
   v.setTextViewText(R.id.date,d.format(DateTimeFormatter.ofPattern("d MMMM yyyy",new Locale("pl"))));
   v.setTextViewText(R.id.longer,fmt(today-min));v.setTextViewText(R.id.shorter,fmt(max-today));
   v.setTextViewText(R.id.extra,"Dziś "+fmt(today)+"  •  "+(delta>=0?"przybyło ":"ubyło ")+fmt(Math.abs(delta)));
   m.updateAppWidget(id,v);
  }
 }
 @Override public void onUpdate(Context c,AppWidgetManager m,int[] ids){update(c,ids);}
 @Override public void onReceive(Context c,Intent i){super.onReceive(c,i); String a=i.getAction();if(Intent.ACTION_DATE_CHANGED.equals(a)||Intent.ACTION_TIME_CHANGED.equals(a)||Intent.ACTION_TIMEZONE_CHANGED.equals(a)){AppWidgetManager m=AppWidgetManager.getInstance(c);update(c,m.getAppWidgetIds(new ComponentName(c,Widget.class)));}}
}