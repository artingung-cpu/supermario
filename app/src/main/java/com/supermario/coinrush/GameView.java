package com.supermario.coinrush;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.view.MotionEvent;
import android.view.View;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.Random;

public class GameView extends View {
    private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Random random = new Random();
    private final ArrayList<Coin> coins = new ArrayList<>();
    private final Runnable exitAction;
    private long lastFrame, lastSpawn;
    private boolean running = true, touchingLeft, touchingRight;
    private int score = 0, level = 1;
    private float heroX, groundY, scale = 1f;
    private float worldW, worldH;
    private final float[] clouds = {0.12f, 0.39f, 0.68f, 0.88f};
    private final float[] cloudY = {0.15f, 0.24f, 0.11f, 0.31f};

    private static class Coin {
        float x, y, radius, speed;
        Coin(float x, float y, float radius, float speed) {
            this.x=x; this.y=y; this.radius=radius; this.speed=speed;
        }
    }

    public GameView(Context context, Runnable exitAction) {
        super(context);
        this.exitAction = exitAction;
        setLayerType(View.LAYER_TYPE_SOFTWARE, null);
    }

    public void pauseGame() { running = false; }
    public void resumeGame() { running = true; lastFrame = System.currentTimeMillis(); invalidate(); }

    private void color(int c) { p.setColor(c); p.setStyle(Paint.Style.FILL); }
    private void rect(Canvas c, float l,float t,float r,float b,int col) {
        color(col); c.drawRect(l,t,r,b,p);
    }
    private void circle(Canvas c,float x,float y,float rad,int col) {
        color(col); c.drawCircle(x,y,rad,p);
    }
    private void round(Canvas c,float l,float t,float r,float b,float rad,int col) {
        color(col); c.drawRoundRect(new RectF(l,t,r,b),rad,rad,p);
    }

    @Override protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        worldW=getWidth(); worldH=getHeight();
        if (worldW<=0 || worldH<=0) return;
        scale=worldW/400f;
        groundY=worldH-78*scale;
        if (heroX==0) heroX=worldW/2f;
        long now=System.currentTimeMillis();
        if (running) {
            float dt=lastFrame==0?0:Math.min((now-lastFrame)/1000f,0.04f);
            update(dt,now);
        }
        lastFrame=now;
        drawWorld(canvas,now);
        if (running) postInvalidateOnAnimation();
    }

    private void update(float dt,long now) {
        float speed=250*scale;
        if (touchingLeft) heroX-=speed*dt;
        if (touchingRight) heroX+=speed*dt;
        heroX=Math.max(24*scale,Math.min(worldW-24*scale,heroX));

        long spawnDelay=Math.max(260,850-(level-1)*45);
        if (now-lastSpawn>spawnDelay) {
            float r=(13+random.nextInt(5))*scale;
            coins.add(new Coin(24*scale+random.nextFloat()*(worldW-48*scale),
                    -r,r,(150+(level-1)*28+random.nextInt(50))*scale));
            lastSpawn=now;
        }
        Iterator<Coin> it=coins.iterator();
        while(it.hasNext()) {
            Coin coin=it.next();
            coin.y+=coin.speed*dt;
            float dx=coin.x-heroX, dy=coin.y-(groundY-24*scale);
            if (dx*dx+dy*dy<(coin.radius+19*scale)*(coin.radius+19*scale)) {
                score++;
                int newLevel=score/10+1;
                if(newLevel>level) level=newLevel;
                it.remove();
            } else if(coin.y>worldH+coin.radius) it.remove();
        }
    }

    private void drawWorld(Canvas c,long now) {
        // Bright sky gradient-like bands
        rect(c,0,0,worldW,worldH,0xFF63C9F2);
        rect(c,0,worldH*.48f,worldW,worldH*.76f,0xFF8BE0F4);
        // distant hills
        circle(c,worldW*.12f,groundY-15*scale,86*scale,0xFF65C86D);
        circle(c,worldW*.78f,groundY-4*scale,116*scale,0xFF55B95D);
        circle(c,worldW*.48f,groundY+18*scale,72*scale,0xFF78D46B);
        // fluffy clouds
        for(int i=0;i<clouds.length;i++) {
            float x=clouds[i]*worldW+(float)Math.sin(now/4500.0+i)*9*scale;
            float y=cloudY[i]*worldH;
            circle(c,x,y,18*scale,0xFFFFFFFF);
            circle(c,x+17*scale,y-7*scale,23*scale,0xFFFFFFFF);
            circle(c,x+38*scale,y,17*scale,0xFFFFFFFF);
            rect(c,x-2*scale,y,x+38*scale,y+12*scale,0xFFFFFFFF);
        }
        // floating brick platforms
        drawBrick(c,worldW*.15f,groundY-145*scale);
        drawBrick(c,worldW*.68f,groundY-205*scale);
        drawBrick(c,worldW*.43f,groundY-105*scale);
        // ground and tiled grass
        rect(c,0,groundY,worldW,worldH,0xFF9A5A32);
        rect(c,0,groundY,worldW,12*scale,0xFF43B84D);
        for(int x=0;x<worldW;x+=32*scale) {
            rect(c,x,groundY+13*scale,x+2*scale,worldH,0xFF7C452D);
            rect(c,x,groundY+28*scale,x+16*scale,groundY+30*scale,0xFFB87342);
        }
        // coins
        for(Coin coin:coins) {
            circle(c,coin.x,coin.y,coin.radius,0xFFFFA900);
            circle(c,coin.x,coin.y,coin.radius*.72f,0xFFFFD83D);
            rect(c,coin.x-2*scale,coin.y-coin.radius*.55f,coin.x+2*scale,coin.y+coin.radius*.55f,0xFFFFF2A0);
        }
        drawHero(c,heroX,groundY-25*scale,now);
        drawHud(c);
    }

    private void drawBrick(Canvas c,float x,float y) {
        float s=scale;
        round(c,x,y,x+66*s,y+22*s,4*s,0xFFB85D35);
        rect(c,x+2*s,y+9*s,x+64*s,y+12*s,0xFFFFC078);
        rect(c,x+21*s,y,x+24*s,y+9*s,0xFF81402B);
        rect(c,x+47*s,y+12*s,x+50*s,y+22*s,0xFF81402B);
    }

    private void drawHero(Canvas c,float x,float y,long now) {
        float s=scale, bob=(float)Math.sin(now/100.0)*1.5f*s;
        // shoes, blue overalls, face, red cap
        round(c,x-19*s,y+12*s+bob,x-2*s,y+21*s,4*s,0xFF593522);
        round(c,x+2*s,y+12*s+bob,x+20*s,y+21*s,4*s,0xFF593522);
        round(c,x-14*s,y-9*s+bob,x+14*s,y+15*s,5*s,0xFF2369C9);
        round(c,x-13*s,y-29*s+bob,x+13*s,y-7*s,7*s,0xFFFFC28A);
        round(c,x-16*s,y-37*s+bob,x+15*s,y-26*s,5*s,0xFFE53935);
        round(c,x-18*s,y-31*s+bob,x+18*s,y-27*s,3*s,0xFFD52D2D);
        circle(c,x+5*s,y-20*s+bob,2*s,0xFF292929);
        circle(c,x-5*s,y-20*s+bob,2*s,0xFF292929);
        round(c,x-10*s,y-8*s+bob,x-3*s,y-2*s,2*s,0xFFFFD84D);
        round(c,x+3*s,y-8*s+bob,x+10*s,y-2*s,2*s,0xFFFFD84D);
        // waving glove
        circle(c,x+19*s,y-3*s+bob,5*s,0xFFFFFFFF);
    }

    private void drawHud(Canvas c) {
        float s=scale;
        round(c,12*s,14*s,174*s,61*s,16*s,0xCC12345A);
        p.setColor(0xFFFFFFFF); p.setTextSize(19*s); p.setFakeBoldText(true);
        c.drawText("COINS  "+score,25*s,44*s,p);
        round(c,184*s,14*s,277*s,61*s,16*s,0xCC12345A);
        p.setTextSize(17*s); c.drawText("LEVEL "+level,195*s,43*s,p);
        round(c,worldW-91*s,14*s,worldW-12*s,55*s,13*s,0xFFE84A45);
        p.setTextSize(13*s); c.drawText("EXIT",worldW-72*s,39*s,p);
        p.setFakeBoldText(false);
        // control hint
        p.setTextSize(11*s); p.setColor(0xCC173B54);
        c.drawText("TOUCH LEFT / RIGHT TO MOVE",worldW/2f-83*s,worldH-22*s,p);
    }

    @Override public boolean onTouchEvent(MotionEvent e) {
        float x=e.getX(), y=e.getY();
        if(e.getAction()==MotionEvent.ACTION_DOWN || e.getAction()==MotionEvent.ACTION_MOVE) {
            if(e.getAction()==MotionEvent.ACTION_DOWN && y<70*scale && x>worldW-105*scale) {
                touchingLeft=touchingRight=false;
                exitAction.run();
                return true;
            }
            touchingLeft=x<worldW/2f;
            touchingRight=!touchingLeft;
            return true;
        }
        if(e.getAction()==MotionEvent.ACTION_UP || e.getAction()==MotionEvent.ACTION_CANCEL) {
            touchingLeft=touchingRight=false;
            return true;
        }
        return true;
    }
}
