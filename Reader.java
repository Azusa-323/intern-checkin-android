package cn.local.intern;
import android.graphics.*;
import java.util.*;
// Restricted vocabulary. Compare sampled ink masks against Android glyphs.
final class Reader {
 static Map<String,Rect> read(Bitmap src){
 Map<String,Rect> result=new HashMap<>();
 int w=600,h=(int)(600f*src.getHeight()/src.getWidth());
 if(h<600||h>1900)return result;
 Bitmap b=Bitmap.createScaledBitmap(src,w,h,true);
 int[] pixels=new int[w*h];b.getPixels(pixels,0,w,0,0,w,h);
 boolean[] mask=new boolean[w*h];boolean[] rows=new boolean[h];
 for(int y=0;y<h;y++)for(int x=0;x<w;x++){
 int i=y*w+x,c=pixels[i],r=Color.red(c),g=Color.green(c),bl=Color.blue(c);
 if((r<125&&g<150&&bl<175)||(g>120&&g>r+45&&g>bl+45)||(bl>175&&r<80&&g<145))mask[i]=rows[y]=true;
 }
 Map<String,boolean[]> templates=new HashMap<>();
 for(String key:new String[]{"工作台","学生实习","首页","周志","打卡","打卡成功","本周打卡进度","点击刷新位置","打卡明细"})templates.put(key,template(key));
 for(int y=0;y<h;){
 if(!rows[y]){y++;continue;}int top=y++;while(y<h&&rows[y])y++;
 int size=y-top;if(size<12||size>39)continue;
 boolean[] cols=new boolean[w];for(int j=top;j<y;j++)for(int x=0;x<w;x++)if(mask[j*w+x])cols[x]=true;
 for(int x=0;x<w;x++){
 if(!cols[x]||(x>0&&cols[x-1]))continue;
 for(String key:templates.keySet()){
 int n=key.length();int left=Math.max(1,(int)(size*n*.94)),right=(int)(size*n*1.18);
 for(int len=left;len<=right&&x+len<w;len++){
 if(!cols[x+len-1]||cols[x+len])continue;
 boolean[] t=templates.get(key);int both=0,sum=0;
 for(int j=0;j<20;j++)for(int k=0;k<n*20;k++){
 boolean m=mask[(top+(2*j+1)*size/40)*w+x+(2*k+1)*len/(40*n)],v=t[j*n*20+k];
 if(v)sum++;if(m)sum++;if(v&&m)both++;
 }
 if(sum>0&&2.0*both/sum>.76){
 float scale=src.getWidth()/600f;
 result.put(key,new Rect((int)(x*scale),(int)(top*scale),(int)((x+len)*scale),(int)(y*scale)));
 }
 }
 }
 }
 }
 return result;
 }
 static boolean[] template(String s){
 int w=20*s.length();Bitmap b=Bitmap.createBitmap(w,20,Bitmap.Config.ARGB_8888);
 Paint p=new Paint(1);p.setTextSize(20);p.setColor(Color.BLACK);Rect rect=new Rect();p.getTextBounds(s,0,s.length(),rect);
 Canvas c=new Canvas(b);c.scale(w/(float)Math.max(1,rect.width()),20f/Math.max(1,rect.height()));c.drawText(s,-rect.left,-rect.top,p);
 boolean[] v=new boolean[w*20];for(int i=0;i<v.length;i++)v[i]=Color.alpha(b.getPixel(i%w,i/w))>100;
 b.recycle();return v;
 }
}
