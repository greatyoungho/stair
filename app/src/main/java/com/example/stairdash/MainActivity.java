package com.example.stairdash;

import android.app.Activity;
import android.os.Bundle;
import android.view.View;
import android.view.MotionEvent;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Typeface;
import android.graphics.Color;
import android.os.Handler;
import android.os.Looper;
import java.util.Random;

public class MainActivity extends Activity {
    @Override public void onCreate(Bundle b) { super.onCreate(b); getWindow().getDecorView().setSystemUiVisibility(4|1024|4096); setContentView(new Game()); }
    class Game extends View {
        Paint p=new Paint(3); Handler h=new Handler(Looper.getMainLooper()); Random rng=new Random();
        int score=0, best=0, lives=3, combo=0; long end=0; boolean playing=false, dead=false; int[] pattern=new int[300];
        float scale, w, height; String banner="";
        Game(){super(MainActivity.this); setLayerType(View.LAYER_TYPE_SOFTWARE,null); for(int i=0;i<pattern.length;i++) pattern[i]=rng.nextBoolean()?1:-1;}
        void color(Canvas c,int col){p.setColor(col);p.setStyle(Paint.Style.FILL);p.setShader(null);}
        void rect(Canvas c,float l,float t,float r,float b,int col){color(c,col);c.drawRect(l,t,r,b,p);}
        void text(Canvas c,String s,float x,float y,float size,int col,boolean bold){color(c,col);p.setTypeface(bold?Typeface.create("sans-serif",Typeface.BOLD):Typeface.create("sans-serif-medium",0));p.setTextSize(size);p.setTextAlign(Paint.Align.CENTER);c.drawText(s,x,y,p);}
        @Override protected void onDraw(Canvas c){
            w=getWidth();height=getHeight(); scale=w/400f;
            c.save(); c.scale(scale,scale); float H=height/scale;
            rect(c,0,0,400,H,Color.rgb(12,20,43));
            // soft night sky
            color(c,Color.rgb(37,60,91)); c.drawCircle(320,150,44,p);
            for(int i=0;i<12;i++){float x=(i*73+31)%400,y=(i*113+76)%350;color(c,0x66ffffff);c.drawCircle(x,y,1.5f,p);}
            text(c,"계단 대시",200,64,29,Color.WHITE,true);
            text(c,"SCORE",95,112,12,0xffaabbd4,true); text(c,"BEST  "+best,305,112,12,0xffaabbd4,true);
            text(c,String.valueOf(score),95,158,39,Color.WHITE,true); text(c,"♥  "+lives,305,151,20,0xffff7188,true);
            float remain=playing?Math.max(0,(end-System.currentTimeMillis())/1000f):20f;
            rect(c,55,177,345,187,0xff263654); rect(c,55,177,55+290*Math.min(1,remain/20f),187,remain<5?0xffff6178:0xff4de2bd);
            // receding staircase, with the next turn highlighted
            int facing=score%2==0?1:-1;
            for(int i=7;i>=0;i--){int idx=score+i; float y=H-95-i*48; float offset=(float)Math.sin((score+i)*.8)*34; float x=200+offset;
                int dir=pattern[idx]; float nx=x+dir*54;
                Path step=new Path(); step.moveTo(x-38,y-14);step.lineTo(x+38,y-14);step.lineTo(nx+38,y+16);step.lineTo(nx-38,y+16);step.close();
                color(c,i==0?0xff39d9b0:0xff354f70); c.drawPath(step,p);
                rect(c,Math.min(x,nx)-38,y+10,Math.max(x,nx)+38,y+17,i==0?0xff208f83:0xff263b58);
                if(i==0){color(c,0xfff6cb72);c.drawCircle(x,y-39,17,p);rect(c,x-11,y-22,x+11,y-3,0xfff6cb72);}
            }
            if(!playing){
                rect(c,25,H-155,375,H-45,0xee101b34);
                text(c,dead?"다시 도전!":"계단을 올라가요",200,H-112,22,Color.WHITE,true);
                text(c,dead?"탭해서 새 게임":"왼쪽 / 오른쪽을 번갈아 탭",200,H-77,14,0xffb9c8dc,false);
            } else {
                text(c,combo>2?"COMBO ×"+combo:"한쪽씩 번갈아 탭!",200,H-43,15,0xffa7f2dc,true);
            }
            // tap zones
            text(c,"◀",92,H-205,28,0x887fffff,true); text(c,"▶",308,H-205,28,0x887fffff,true);
            c.restore(); if(playing){if(System.currentTimeMillis()>=end){playing=false;dead=true;invalidate();}else postInvalidateDelayed(100);}
        }
        void start(){score=0;lives=3;combo=0;dead=false;playing=true;end=System.currentTimeMillis()+20000;for(int i=0;i<pattern.length;i++)pattern[i]=rng.nextBoolean()?1:-1;invalidate();}
        @Override public boolean onTouchEvent(MotionEvent e){if(e.getAction()!=MotionEvent.ACTION_DOWN)return true;
            float x=e.getX()/(getWidth()/400f); if(!playing){start();return true;}
            int dir=x<200?-1:1; int expected=pattern[score%pattern.length];
            if(dir==expected){score++;combo++;best=Math.max(best,score);end=Math.min(end+500,System.currentTimeMillis()+23000);}
            else {lives--;combo=0;if(lives<=0){playing=false;dead=true;}}
            invalidate();return true;
        }
    }
}
