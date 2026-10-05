package fr.gl2.lumen;

import fr.gl2.lumen.model.*;
import fr.gl2.lumen.view.*;

import javax.imageio.ImageIO;
import java.nio.file.*;

/**
 * Deterministic screenshots of real rendering, not separate mockups.
 */
public final class RenderPreviews {
    public static void main(String[] args) throws Exception {
        Path out = Path.of(args.length > 0 ? args[0] : "target/previews");
        Files.createDirectories(out);
        GameModel m = new GameModel();
        GameView v = new GameView(m);
        capture(out, "01-title", v);
        m.newGame();
        ModelChecks.dismiss(m);
        for (int i = 0; i < 40; i++) m.tick(.05);
        capture(out, "02-garden", v);
        ModelChecks.open(m, 328, 110); // dialogue is dismissed by the navigation helper
        m.interact();
        v.snapshot();
        for (int i = 0; i < 150; i++) m.tick(.05);
        capture(out, "03-dialogue", v);
        ModelChecks.dismiss(m);
        ModelChecks.open(m, 240, 28);
        ModelChecks.open(m, 450, 126);
        capture(out, "04-moon-garden", v);
        m = ModelChecks.toGuardian();
        v = new GameView(m);
        capture(out, "05-battle-choice", v);
        ModelChecks.talk(m);
        for (int i = 0; i < 48; i++) m.tick(.05);
        capture(out, "06-dodge", v);
        ModelChecks.survive(m);
        ModelChecks.talk(m);
        ModelChecks.survive(m);
        ModelChecks.spare(m);
        ModelChecks.dismiss(m);
        ModelChecks.finishJourney(m);
        capture(out, "07-ending", v);
        Assets a = new Assets();
        ImageIO.write(a.player[0][0], "png", out.resolve("sprite-frisk.png").toFile());
        ImageIO.write(AnimationChecks.contactSheet(a), "png", out.resolve("walk-directions.png").toFile());
        ImageIO.write(a.frog, "png", out.resolve("sprite-froggit.png").toFile());
        m=new GameModel();m.newGame();ModelChecks.dismiss(m);v=new GameView(m);
        m.inventory();capture(out,"08-bag-empty",v);
        m.installCheckpoint(new GameModel.SaveData(2,240,180,12,1,true,true,false,false,false,0,0));
        m.continueGame();for(int i=0;i<80;i++)m.tick(.05);
        m.inventory();capture(out,"09-bag-key",v);
        m.selectInventorySlot(1);capture(out,"10-bag-tea",v);
        m=new GameModel();m.installCheckpoint(new GameModel.SaveData(5,240,190,24,0,false,false,false,true,true,2,300));m.continueGame();
        for(int i=0;i<80;i++)m.tick(.05);v=new GameView(m);capture(out,"11-inn",v);
        m.installCheckpoint(new GameModel.SaveData(6,240,190,24,0,false,false,false,true,true,2,300));m.continueGame();for(int i=0;i<80;i++)m.tick(.05);capture(out,"12-bells",v);
        m.installCheckpoint(new GameModel.SaveData(10,240,190,24,0,false,false,false,true,true,2,300));m.continueGame();for(int i=0;i<80;i++)m.tick(.05);capture(out,"13-mirrors",v);
        m.installCheckpoint(new GameModel.SaveData(11,240,190,24,0,false,false,false,true,true,2,300));m.continueGame();for(int i=0;i<80;i++)m.tick(.05);capture(out,"14-observatory",v);
        ModelChecks.open(m,350,170);m.interact();for(int i=0;i<80;i++)m.tick(.05);capture(out,"15-echo-dialogue",v);
        Journey items=new Journey();items.gearFound=true;items.lensFound=true;items.cookieFound=true;items.cookie=true;items.journal=true;
        m.installCheckpoint(new GameModel.SaveData(9,240,190,16,1,true,false,true,true,true,2,500,items.encode()));m.continueGame();for(int i=0;i<80;i++)m.tick(.05);
        m.inventory();m.selectInventorySlot(3);capture(out,"16-expanded-bag",v);
        // Export original synthesized dialogue samples for an optional listening check.
        for(String who:new String[]{"Toriel","Froggit","Napstablook","Rabbit Kid"}) {
            byte[] pcm=fr.gl2.lumen.audio.Soundscape.voicePcm(who);
            javax.sound.sampled.AudioFormat format=new javax.sound.sampled.AudioFormat(22050,16,1,true,false);
            try(var stream=new javax.sound.sampled.AudioInputStream(new java.io.ByteArrayInputStream(pcm),format,pcm.length/2)){
                javax.sound.sampled.AudioSystem.write(stream,javax.sound.sampled.AudioFileFormat.Type.WAVE,out.resolve("voice-"+who.toLowerCase()+".wav").toFile());
            }
        }
        m=ModelChecks.toGuardian();v=new GameView(m);m.chooseBattle(1);capture(out,"17-battle-act",v);
        m.backBattleMenu();m.chooseBattle(0);m.confirm();for(int i=0;i<22;i++)m.tick(.05);capture(out,"18-battle-timing",v);
        for(int i=0;i<6;i++)m.tick(.05);m.confirm();for(int i=0;i<4;i++)m.tick(.05);capture(out,"19-battle-hit",v);
        for (int room = 0; room < World.ROOMS.size(); room++) {
            m.installCheckpoint(new GameModel.SaveData(room,240,190,24,0,false,false,false,true,true,2,300));
            m.continueGame();
            for (int i=0;i<80;i++) m.tick(.05);
            capture(out, String.format("room-%02d", room), v);
        }
        System.out.println("Rendered 19 gameplay screens and all 13 rooms to " + out.toAbsolutePath());
    }

    private static void capture(Path out, String name, GameView v) throws Exception {
        ImageIO.write(v.snapshot(), "png", out.resolve(name + ".png").toFile());
    }
}
