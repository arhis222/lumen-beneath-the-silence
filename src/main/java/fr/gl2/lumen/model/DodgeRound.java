package fr.gl2.lumen.model;

import java.util.*;
import static fr.gl2.lumen.model.GameModel.*;

final class DodgeRound {
    private double heartX = 210, heartY = 104, dodgeTime, spawnTime, invincible;
    private final List<Bullet> bullets = new ArrayList<>();

    double heartX() { return heartX; }
    double heartY() { return heartY; }
    double remaining() { return Math.max(0, 6 - dodgeTime); }
    double invincible() { return invincible; }
    List<Bullet> bullets() { return Collections.unmodifiableList(bullets); }
    void clear() { bullets.clear(); }

    void start() {
        dodgeTime = 0;
        spawnTime = .7;
        invincible = .8;
        heartX = 210;
        heartY = ARENA_H / 2.0;
        bullets.clear();
    }

    void move(double dx, double dy, double dt, boolean slow) {
        double speed = slow ? 70 : 135;
        heartX = clamp(heartX + dx * speed * dt, 9, ARENA_W - 9);
        heartY = clamp(heartY + dy * speed * dt, 9, ARENA_H - 9);
    }

    private static double clamp(double v, double min, double max) {
        return Math.max(min, Math.min(max, v));
    }

    boolean tick(double dt, int turn, int kindness) {
        boolean hit = false;
        dodgeTime += dt;
        invincible = Math.max(0, invincible - dt);
        spawnTime -= dt;
        if (spawnTime <= 0) {
            spawnTime = kindness >= 2 ? .75 : .52;
            int n = (int) (dodgeTime * 10);
            double px = 18 + Math.floorMod(n * 61 + turn * 37, ARENA_W - 36);
            if(turn%2==1)bullets.add(new Bullet(px,-10,Math.sin(n)*12,kindness>=2?58:76,4));
            else bullets.add(new Bullet(turn%4==0?ARENA_W+8:-8,18+Math.floorMod(n*19,ARENA_H-36),turn%4==0?-72:72,Math.sin(n)*12,4));
        }
        for (Iterator<Bullet> it = bullets.iterator(); it.hasNext(); ) {
            Bullet b = it.next();
            b.x += b.vx * dt;
            b.y += b.vy * dt;
            if (b.x < -20 || b.x > ARENA_W + 20 || b.y > ARENA_H + 20) {
                it.remove();
                continue;
            }
            if (invincible == 0 && Math.hypot(b.x - heartX, b.y - heartY) < b.radius + 5) {
                hit = true;
                invincible = 1;
            }
        }
        return hit;
    }
}
