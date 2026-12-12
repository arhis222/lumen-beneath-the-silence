package fr.gl2.lumen.view;

import fr.gl2.lumen.model.World;

/** Smooth world-space camera with a dead zone, clamped to the actual room bounds. */
public final class Camera {
    public static final int VIEW_WIDTH=480, VIEW_HEIGHT=240;
    private double x,y,lastTime,lastPlayerX,lastPlayerY;
    private int room=-1;

    public void follow(World.Room layout,double playerX,double playerY,double time) {
        double maxX=Math.max(0,layout.width()-VIEW_WIDTH),maxY=Math.max(0,layout.height()-VIEW_HEIGHT);
        if(room!=layout.id() || time<lastTime || Math.abs(playerX-lastPlayerX)>320 || Math.abs(playerY-lastPlayerY)>200) {
            x=clamp(playerX-VIEW_WIDTH/2.0,0,maxX);
            y=clamp(playerY-VIEW_HEIGHT/2.0,0,maxY);
            room=layout.id();lastTime=time;lastPlayerX=playerX;lastPlayerY=playerY;return;
        }
        double targetX=x,targetY=y;
        if(playerX-x>300)targetX=playerX-300;
        else if(playerX-x<180)targetX=playerX-180;
        if(playerY-y>150)targetY=playerY-150;
        else if(playerY-y<90)targetY=playerY-90;
        double dt=Math.max(0,Math.min(.1,time-lastTime));
        double blend=1-Math.exp(-12*dt);
        x=clamp(x+(clamp(targetX,0,maxX)-x)*blend,0,maxX);
        y=clamp(y+(clamp(targetY,0,maxY)-y)*blend,0,maxY);
        lastTime=time;lastPlayerX=playerX;lastPlayerY=playerY;
    }
    // Whole world pixels preserve sharp sprite edges during camera movement.
    public int x(){return (int)Math.round(x);}
    public int y(){return (int)Math.round(y);}
    private static double clamp(double value,double min,double max){return Math.max(min,Math.min(max,value));}
}
