package com.supermario.coinrush;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.LinearGradient;
import android.graphics.Shader;
import android.view.MotionEvent;
import android.view.View;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.Random;

public class GameView extends View {
    private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Random rng = new Random();
    private final ArrayList<Coin> coins = new ArrayList<>();
    private final ArrayList<Obstacle> obstacles = new ArrayList<>();
    private final ArrayList<Particle> particles = new ArrayList<>();
    private final Runnable exitAction;
    private long lastFrame, lastCoin, lastObstacle, bannerUntil, shieldUntil;
    private boolean running=true, left, right, gameOver;
    private int score, level=1, lives=3, oldWorld;
    private float heroX, width, height, scale=1, jump, jumpSpeed;

    private static class Coin {
        float x,y,r,speed,phase;
        Coin(float x,float y,float r,float speed) {
            this.x=x;this.y=y;this.r=r;this.speed=speed;phase=(float)(Math.random()*6.28);
        }
    }
    private static class Obstacle {
        float x,y,w,h,speed;
        Obstacle(float x,float y,float w,float h,float speed) {
            this.x=x;this.y=y;this.w=w;this.h=h;this.speed=speed;
        }
    }
    private static class Particle {
        float x,y,vx,vy,life,r; int color;
        Particle(float x,float y,float vx,float vy,float life,float r,int color) {
            this.x=x;this.y=y;this.vx=vx;this.vy=vy;this.life=life;this.r=r;this.color=color;
        }
    }

    public GameView(Context context,Runnable exitAction) {
        super(context);this.exitAction=exitAction;
        setLayerType(View.LAYER_TYPE_SOFTWARE,null);
    }
    public void pauseGame(){running=false;}
    public void resumeGame(){if(!gameOver)running=true;lastFrame=System.currentTimeMillis();invalidate();}
    private int world(){return ((level-1)/4)%4;}
    private String worldName(){return new String[]{"Emerald Meadows","Magma Caverns","Mystic Jungle","Frost Kingdom"}[world()];}
    private void fill(int c){p.setShader(null);p.setStyle(Paint.Style.FILL);p.setColor(c);}
    private void rect(Canvas c,float l,float t,float r,float b,int col){fill(col);c.drawRect(l,t,r,b,p);}
    private void circle(Canvas c,float x,float y,float r,int col){fill(col);c.drawCircle(x,y,r,p);}
    private void round(Canvas c,float l,float t,float r,float b,float rad,int col){fill(col);c.drawRoundRect(new RectF(l,t,r,b),rad,rad,p);}
    private void label(Canvas c,String s,float x,float y,float size,int col){fill(col);p.setTextSize(size);p.setFakeBoldText(true);c.drawText(s,x,y,p);p.setFakeBoldText(false);}

    @Override protected void onDraw(Canvas c){
        super.onDraw(c);width=getWidth();height=getHeight();if(width<=0||height<=0)return;
        scale=width/400f;if(heroX==0)heroX=width/2;
        long now=System.currentTimeMillis();
        if(running&&!gameOver){float dt=lastFrame==0?0:Math.min((now-lastFrame)/1000f,.035f);update(dt,now);}
        lastFrame=now;drawScene(c,now);
        if(running&&!gameOver)postInvalidateOnAnimation();
    }

    private void update(float dt,long now){
        if(left)heroX-=285*scale*dt;if(right)heroX+=285*scale*dt;
        heroX=Math.max(22*scale,Math.min(width-22*scale,heroX));
        if(jump>0||jumpSpeed>0){jump+=jumpSpeed*dt;jumpSpeed-=1100*scale*dt;if(jump<0){jump=0;jumpSpeed=0;}}
        if(world()!=oldWorld){oldWorld=world();obstacles.clear();bannerUntil=now+2500;burst(heroX,height*.55f,24,0xFFFFFFFF);}
        if(now-lastCoin>Math.max(300,760-(level-1)*22)){
            float r=(12+rng.nextInt(6))*scale;
            coins.add(new Coin(20*scale+rng.nextFloat()*(width-40*scale),-r,r,(150+(level-1)*13+rng.nextInt(40))*scale));
            lastCoin=now;
        }
        if(now-lastObstacle>Math.max(1200,3000-(level-1)*55)){
            float w=(25+rng.nextInt(20))*scale,h=(18+rng.nextInt(14))*scale;
            obstacles.add(new Obstacle(18*scale+rng.nextFloat()*(width-36*scale),-h,w,h,(115+(level-1)*10)*scale));
            lastObstacle=now;
        }
        Iterator<Coin> ci=coins.iterator();
        while(ci.hasNext()){
            Coin a=ci.next();a.y+=a.speed*dt;
            float dx=a.x-heroX,dy=a.y-(height-101*scale-jump);
            if(dx*dx+dy*dy<(a.r+20*scale)*(a.r+20*scale)){
                score++;level=score/10+1;burst(a.x,a.y,8,0xFFFFD34D);ci.remove();
            }else if(a.y>height+a.r)ci.remove();
        }
        Iterator<Obstacle> oi=obstacles.iterator();
        while(oi.hasNext()){
            Obstacle a=oi.next();a.y+=a.speed*dt;
            boolean hit=jump<18*scale&&now>shieldUntil&&Math.abs(a.x+a.w/2-heroX)<a.w/2+14*scale&&Math.abs(a.y+a.h/2-(height-91*scale))<a.h/2+12*scale;
            if(hit){lives--;shieldUntil=now+1400;burst(heroX,height-100*scale,16,0xFFFF6B58);oi.remove();if(lives<=0)gameOver=true;}
            else if(a.y>height+a.h)oi.remove();
        }
        Iterator<Particle> pi=particles.iterator();
        while(pi.hasNext()){Particle a=pi.next();a.x+=a.vx*dt;a.y+=a.vy*dt;a.life-=dt;if(a.life<=0)pi.remove();}
    }
    private void burst(float x,float y,int n,int col){
        for(int i=0;i<n;i++){double a=rng.nextDouble()*Math.PI*2;float v=(35+rng.nextFloat()*145)*scale;
            particles.add(new Particle(x,y,(float)Math.cos(a)*v,(float)Math.sin(a)*v,.35f+rng.nextFloat()*.45f,(2+rng.nextFloat()*4)*scale,col));}
    }

    private void drawScene(Canvas c,long now){
        int w=world(),sky1,sky2,back,front,soil,edge,glow;
        if(w==0){sky1=0xFF52B8F4;sky2=0xFFBDEEFF;back=0xFF70C982;front=0xFF329C59;soil=0xFF80502F;edge=0xFF52C84F;glow=0xFFFFD64A;}
        else if(w==1){sky1=0xFF27183F;sky2=0xFFB54A36;back=0xFF79414A;front=0xFF402A3C;soil=0xFF382932;edge=0xFFFF632E;glow=0xFFFFB33D;}
        else if(w==2){sky1=0xFF102C43;sky2=0xFF247C78;back=0xFF205D50;front=0xFF123D36;soil=0xFF263B31;edge=0xFF328B58;glow=0xFF9DFFB7;}
        else{sky1=0xFF668DBB;sky2=0xFFE5F6FF;back=0xFFB7D8EC;front=0xFF759EBB;soil=0xFF526D89;edge=0xFFEAF8FF;glow=0xFF8DE7FF;}
        p.setShader(new LinearGradient(0,0,0,height,sky1,sky2,Shader.TileMode.CLAMP));c.drawRect(0,0,width,height,p);p.setShader(null);
        circle(c,width*.78f,height*.18f,33*scale,w==1?0xFFFFA45C:0xFFFFF2C2);
        float horizon=height*.68f;
        for(int i=0;i<5;i++){float x=(i*103f+now*.018f)%(width+100*scale)-45*scale;float y=horizon+(float)Math.sin(i*2.1)*25*scale;circle(c,x,y,72*scale,back);circle(c,x+48*scale,y+12*scale,55*scale,back);}
        for(int i=0;i<4;i++){float x=i*width*.34f; if(w==3)pine(c,x+25*scale,horizon,front);else if(w==1)volcano(c,x+40*scale,horizon,front);else tree(c,x,horizon,front);}
        for(int i=0;i<3;i++)platform(c,width*(.12f+i*.29f),height*(.49f+(i%2)*.11f),edge,w);
        rect(c,0,height-78*scale,width,height,soil);rect(c,0,height-83*scale,width, height-75*scale,edge);
        for(int x=0;x<width;x+=30*scale){rect(c,x,height-70*scale,x+2*scale,height,0x337F7F7F);
            if(w==0)rect(c,x+5*scale,height-81*scale,x+10*scale,height-77*scale,0xFFB9F77B);
            if(w==1)circle(c,x+12*scale,height-38*scale,2*scale,0xFFFF7043);
            if(w==3)circle(c,x+18*scale,height-26*scale,3*scale,0xFFBCEBFF);}
        for(int i=0;i<20;i++){float x=(i*79f+(float)Math.sin(now/900.0+i)*12*scale)%(width+10);float y=(i*47f+now*(w==3?-.035f:.025f))%(height*.7f);if(w>=2)circle(c,x,y,1.5f*scale,0xAAFFFFFF);else if(i%4==0)circle(c,x,y,2*scale,glow);}
        for(Coin a:coins){float pulse=.88f+.12f*(float)Math.sin(now/110.0+a.phase);circle(c,a.x,a.y,a.r*pulse,0xCC9A5100);circle(c,a.x,a.y,a.r*.8f*pulse,0xFFFFC928);circle(c,a.x-a.r*.2f,a.y-a.r*.2f,a.r*.2f,0xFFFFF4A8);}
        for(Obstacle a:obstacles)drawObstacle(c,a,w);
        for(Particle a:particles)circle(c,a.x,a.y,a.r,a.color);
        if(now>shieldUntil||(now/100)%2==0)hero(c,heroX,height-91*scale-jump,now);
        hud(c);
        if(now<bannerUntil){round(c,width*.15f,height*.32f,width*.85f,height*.44f,18*scale,0xDD101D38);label(c,worldName().toUpperCase(),width*.5f-78*scale,height*.39f,18*scale,0xFFFFFFFF);label(c,"WORLD "+(w+1)+"  •  LEVEL "+level,width*.5f-65*scale,height*.42f,10*scale,glow);}
        if(gameOver){rect(c,0,0,width,height,0xAA071321);round(c,width*.12f,height*.34f,width*.88f,height*.62f,22*scale,0xFF172944);label(c,"GAME OVER",width*.5f-65*scale,height*.44f,22*scale,0xFFFFFFFF);label(c,"SCORE  "+score,width*.5f-42*scale,height*.49f,15*scale,glow);label(c,"TAP TO PLAY AGAIN",width*.5f-75*scale,height*.56f,12*scale,0xFFBCEBFF);}
    }
    private void tree(Canvas c,float x,float y,int col){round(c,x-5*scale,y,x+7*scale,y+50*scale,4*scale,0xFF70452E);circle(c,x,y-9*scale,29*scale,col);circle(c,x-18*scale,y+5*scale,21*scale,col);circle(c,x+19*scale,y+5*scale,22*scale,col);}
    private void pine(Canvas c,float x,float y,int col){rect(c,x-4*scale,y+8*scale,x+5*scale,y+50*scale,0xFF6D543F);for(int i=0;i<3;i++){Path a=new Path();a.moveTo(x,y-28*scale+i*16*scale);a.lineTo(x-25*scale+i*5*scale,y+18*scale+i*16*scale);a.lineTo(x+25*scale-i*5*scale,y+18*scale+i*16*scale);a.close();fill(col);c.drawPath(a,p);}}
    private void volcano(Canvas c,float x,float y,int col){Path a=new Path();a.moveTo(x-48*scale,y+42*scale);a.lineTo(x,y-48*scale);a.lineTo(x+52*scale,y+42*scale);a.close();fill(col);c.drawPath(a,p);circle(c,x,y-36*scale,7*scale,0xFFFF7138);}
    private void platform(Canvas c,float x,float y,int edge,int w){round(c,x,y,x+75*scale,y+17*scale,6*scale,w==3?0xFFB9D8EA:(w==1?0xFF653D3B:0xFF9B653D));rect(c,x+4*scale,y+3*scale,x+71*scale,y+6*scale,edge);}
    private void drawObstacle(Canvas c,Obstacle a,int w){if(w==1){round(c,a.x,a.y,a.x+a.w,a.y+a.h,5*scale,0xFF6E2725);circle(c,a.x+a.w/2,a.y+a.h/2,a.w*.3f,0xFFFF6B2D);}else if(w==3){round(c,a.x,a.y,a.x+a.w,a.y+a.h,4*scale,0xFFBDEBFF);circle(c,a.x+a.w/2,a.y+a.h*.4f,a.w*.22f,0xFFFFFFFF);}else{round(c,a.x,a.y,a.x+a.w,a.y+a.h,4*scale,0xFF394B40);for(int i=0;i<3;i++){Path path=new Path();float x=a.x+i*a.w/3;path.moveTo(x,a.y+a.h);path.lineTo(x+a.w/6,a.y);path.lineTo(x+a.w/3,a.y+a.h);path.close();fill(w==2?0xFF77C77D:0xFF4A9D49);c.drawPath(path,p);}}}
    private void hero(Canvas c,float x,float y,long now){float s=scale,b=(float)Math.sin(now/95.0)*1.8f*s;round(c,x-20*s,y+12*s+b,x-2*s,y+22*s,5*s,0xFF4A2B20);round(c,x+2*s,y+12*s+b,x+20*s,y+22*s,5*s,0xFF4A2B20);round(c,x-15*s,y-10*s+b,x+15*s,y+15*s,6*s,0xFF1769C2);round(c,x-13*s,y-30*s+b,x+13*s,y-7*s,8*s,0xFFFFC28A);round(c,x-17*s,y-39*s+b,x+16*s,y-27*s,5*s,0xFFE53935);round(c,x-19*s,y-32*s+b,x+19*s,y-27*s,3*s,0xFFD52D2D);circle(c,x+5*s,y-21*s+b,2*s,0xFF292929);circle(c,x-5*s,y-21*s+b,2*s,0xFF292929);circle(c,x+20*s,y-3*s+b,5*s,0xFFFFFFFF);if(System.currentTimeMillis()<shieldUntil){p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(3*s);p.setColor(0x8877E8FF);c.drawCircle(x,y-8*s,31*s,p);p.setStyle(Paint.Style.FILL);}}
    private void hud(Canvas c){float s=scale;round(c,10*s,12*s,145*s,57*s,13*s,0xDD101D38);label(c,"COINS "+score,21*s,40*s,16*s,0xFFFFFFFF);round(c,151*s,12*s,235*s,57*s,13*s,0xDD101D38);label(c,"LV "+level,166*s,40*s,16*s,0xFFFFFFFF);round(c,241*s,12*s,width-82*s,57*s,13*s,0xDD101D38);label(c,"♥ "+lives,252*s,40*s,16*s,0xFFFF7777);round(c,width-75*s,12*s,width-10*s,50*s,12*s,0xFFE84A45);label(c,"EXIT",width-62*s,38*s,12*s,0xFFFFFFFF);label(c,worldName().toUpperCase(),12*s,height-91*s,9*s,0xDDFFFFFF);label(c,"HOLD LEFT / RIGHT  •  TAP TO JUMP",width/2-87*s,height-18*s,9*s,0xCCFFFFFF);}

    @Override public boolean onTouchEvent(MotionEvent e){
        float x=e.getX(),y=e.getY();
        if(e.getAction()==MotionEvent.ACTION_DOWN){
            if(gameOver){reset();return true;}
            if(y<68*scale&&x>width-100*scale){left=right=false;exitAction.run();return true;}
            if(y>height*.25f&&y<height*.78f&&jump==0)jumpSpeed=440*scale;
            left=x<width/2;right=!left;return true;
        }
        if(e.getAction()==MotionEvent.ACTION_MOVE){left=x<width/2;right=!left;return true;}
        if(e.getAction()==MotionEvent.ACTION_UP||e.getAction()==MotionEvent.ACTION_CANCEL){left=right=false;return true;}
        return true;
    }
    private void reset(){score=0;level=1;lives=3;heroX=width/2;jump=jumpSpeed=0;coins.clear();obstacles.clear();particles.clear();gameOver=false;running=true;oldWorld=0;lastCoin=lastObstacle=0;bannerUntil=System.currentTimeMillis()+2200;invalidate();}
}