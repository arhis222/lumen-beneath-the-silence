package fr.gl2.lumen.model;

import static fr.gl2.lumen.model.World.Kind.DOOR;
import static fr.gl2.lumen.model.GameModel.MAX_HP;

final class Hero {
    private double x = 240, y = 195, walkTime;
    private int direction, hp = MAX_HP;
    private boolean walking;

    double x() { return x; }
    double y() { return y; }
    double walkTime() { return walkTime; }
    int direction() { return direction; }
    int hp() { return hp; }
    boolean walking() { return walking; }
    void stop() { walking = false; }
    void heal(int amount) { hp = Math.min(MAX_HP, hp + amount); }
    void hit() { hp = Math.max(0, hp - 3); }

    void restore(double x, double y, int hp) {
        this.x = x;
        this.y = y;
        this.hp = hp;
        direction = 0;
        walkTime = 0;
        stop();
    }

    void arrive(World.Room room, World.Prop back) {
        if(back.x()<50){x=52;y=back.y();direction=2;}
        else if(back.x()>room.width()-50){x=room.width()-55;y=back.y();direction=1;}
        else if(back.y()<40){x=back.x();y=52;direction=0;}
        else{x=back.x();y=room.height()-43;direction=3;}
        walking = false;
        walkTime = 0;
    }

    World.Prop step(World.Room room, double dx, double dy, double dt) {
        int facing = Math.abs(dx) > Math.abs(dy) ? (dx < 0 ? 1 : 2) : (dy < 0 ? 3 : 0);
        if (direction != facing) walkTime = 0;
        direction = facing;
        double nx = x + dx * 76 * dt, ny = y + dy * 76 * dt;
        double oldX = x, oldY = y;
        if (room.walkable(nx, y)) x = nx;
        if (room.walkable(x, ny)) y = ny;
        walking = x != oldX || y != oldY;
        if (walking) walkTime += dt;
        else walkTime = 0;
        // Check the attempted step too: a slow frame may overshoot the solid boundary.
        for(World.Prop exit:room.props())if(exit.kind()==DOOR) {
            boolean crossed=exit.y()<40 ? dy<0&&ny<=26&&Math.abs(x-exit.x())<18
                    : exit.y()>room.height()-40 ? dy>0&&ny>=room.height()-16&&Math.abs(x-exit.x())<18
                    : exit.x()<50 ? dx<0&&nx<=26&&Math.abs(y-exit.y())<18
                    : dx>0&&nx>=room.width()-26&&Math.abs(y-exit.y())<18;
            if (crossed) return exit;
        }
        return null;
    }
}
