package pl.dzien.lodz;
import android.appwidget.*; import android.content.*; import android.widget.RemoteViews; import java.time.*; import java.time.format.DateTimeFormatter; import java.util.Locale;
public class Widget extends AppWidgetProvider {
 static final ZoneId Z=ZoneId.of("Europe/Warsaw");
 static double rad(double x){return Math.toRadians(x);}
 static double[] solar(double jd){
  double t=(jd-2451545.0)/36525.0;
  double l=(280.46646+t*(36000.76983+t*.0003032))%360;
  double m=357.52911+t*(35999.05029-.0001537*t);
  double e=.016708634-t*(.000042037+.0000001267*t);
  double c=Math.sin(rad(m))*(1.914602-t*(.004817+.000014*t))+Math.sin(rad(2*m))*(.019993-.000101*t)+Math.sin(rad(3*m))*.000289;
  double omega=125.04-1934.136*t;
  double lambda=l+c-.00569-.00478*Math.sin(rad(omega));
  double eps=23+(26+(21.448-t*(46.815+t*(.00059-t*.001813)))/60)/60+.00256*Math.cos(rad(omega));
  double decl=Math.asin(Math.sin(rad(eps))*Math.sin(rad(lambda)));
  double y=Math.pow(Math.tan(rad(eps)/2),2);
  double eq=4*Math.toDegrees(y*Math.sin(2*rad(l))-2*e*Math.sin(rad(m))+4*e*y*Math.sin(rad(m))*Math.cos(2*rad(l))-.5*y*y*Math.sin(4*rad(l))-1.25*e*e*Math.sin(2*rad(m)));
  return new double[]{decl,eq};
 }
 static double event(double jd,boolean rise){
  double lat=rad(51.7592), lon=19.4560, minutes=rise?400:900;
  for(int i=0;i<5;i++){
   double[] s=solar(jd+minutes/1440);
   double h=Math.acos(Math.cos(rad(90.833))/(Math.cos(lat)*Math.cos(s[0]))-Math.tan(lat)*Math.tan(s[0]));
   minutes=720-4*lon-s[1]+(rise?-1:1)*4*Math.toDegrees(h);
  }
  return minutes;
 }
 static int duration(LocalDate d){
  double jd=d.toEpochDay()+2440587.5;
  return (int)(Math.round(event(jd,false)*60)-Math.round(event(jd,true)*60));
 }
 static String eventTime(LocalDate d,boolean rise){
  double jd=d.toEpochDay()+2440587.5;
  long seconds=Math.round(event(jd,rise)*60.0);
  return LocalDate.ofEpochDay(d.toEpochDay()).atStartOfDay(ZoneOffset.UTC).toInstant()
    .plusSeconds(seconds).atZone(Z).format(DateTimeFormatter.ofPattern("HH:mm"));
 }
 static String fmt(int s){return String.format(Locale.ROOT,"%02d:%02d:%02d",s/3600,s%3600/60,s%60);}
 public static void update(Context c,int[] ids){
  LocalDate d=LocalDate.now(Z); int today=duration(d), min=Integer.MAX_VALUE,max=0;
  for(LocalDate p=d.withDayOfYear(1);p.getYear()==d.getYear();p=p.plusDays(1)){int v=duration(p);min=Math.min(min,v);max=Math.max(max,v);}
  int delta=today-duration(d.minusDays(1)); AppWidgetManager m=AppWidgetManager.getInstance(c);
  String trend=delta>0?"↑ Dzień wydłuża się":delta<0?"↓ Dzień skraca się":"• Długość dnia bez zmian";
  for(int id:ids){RemoteViews v=new RemoteViews(c.getPackageName(),R.layout.widget);
   v.setTextViewText(R.id.date,d.format(DateTimeFormatter.ofPattern("d MMMM yyyy",new Locale("pl"))));
   v.setTextViewText(R.id.longer,fmt(today-min));v.setTextViewText(R.id.shorter,fmt(max-today));
   v.setTextViewText(R.id.current,"Długość dnia: "+fmt(today));
   v.setTextViewText(R.id.sunrise,"Wschód słońca: "+eventTime(d,true));
   v.setTextViewText(R.id.sunset,"Zachód słońca: "+eventTime(d,false));
   v.setTextViewText(R.id.trend,trend);
   v.setTextViewText(R.id.extra,(delta>0?"przybyło ":delta<0?"ubyło ":"bez zmian ")+fmt(Math.abs(delta))+" od wczoraj");
   m.updateAppWidget(id,v);
  }
 }
 @Override public void onUpdate(Context c,AppWidgetManager m,int[] ids){update(c,ids);}
 @Override public void onReceive(Context c,Intent i){super.onReceive(c,i); String a=i.getAction();if(Intent.ACTION_DATE_CHANGED.equals(a)||Intent.ACTION_TIME_CHANGED.equals(a)||Intent.ACTION_TIMEZONE_CHANGED.equals(a)){AppWidgetManager m=AppWidgetManager.getInstance(c);update(c,m.getAppWidgetIds(new ComponentName(c,Widget.class)));}}
}