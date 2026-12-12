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
        for(int angle=0;angle<4;angle++) {
            Journey direction=new Journey();direction.mirrorA=angle;direction.mirrorB=angle;direction.mirrorC=angle;
            m=new GameModel();m.installCheckpoint(new GameModel.SaveData(10,240,190,24,0,false,false,false,true,true,2,300,direction.encode()));
            m.continueGame();v=new GameView(m);capture(out,"mirror-direction-"+angle,v);
        }
        int[][] viewpoints={{1,680,126},{1,900,126},{8,240,360},{8,240,557},{10,656,150}};
        for(int i=0;i<viewpoints.length;i++) {
            int[] point=viewpoints[i];
            m=new GameModel();m.installCheckpoint(new GameModel.SaveData(point[0],point[1],point[2],24,0,false,false,false,true,true,2,300));
            m.continueGame();for(int tick=0;tick<80;tick++)m.tick(.05);
            v=new GameView(m);capture(out,"scroll-"+i,v);
        }
        m=new GameModel();m.installCheckpoint(new GameModel.SaveData(1,500,126,24,0,false,false,false,true,true,2,300));m.continueGame();v=new GameView(m);
        cameraAnimation(out,m,v);
        System.out.println("Rendered 19 gameplay screens, all 13 rooms, 5 scrolling views and camera animation to " + out.toAbsolutePath());
    }

    private static void cameraAnimation(Path out,GameModel m,GameView v)throws Exception {
        var writer=ImageIO.getImageWritersBySuffix("gif").next();
        try(var stream=ImageIO.createImageOutputStream(out.resolve("corridor-camera.gif").toFile())) {
            writer.setOutput(stream);writer.prepareWriteSequence(null);
            for(int frame=0;frame<115;frame++) {
                m.move(1,0,.05,false);m.tick(.05);
                var screenshot=v.snapshot();
                if(frame%3!=0)continue;
                var metadata=writer.getDefaultImageMetadata(javax.imageio.ImageTypeSpecifier.createFromRenderedImage(screenshot),null);
                String format=metadata.getNativeMetadataFormatName();
                var tree=(javax.imageio.metadata.IIOMetadataNode)metadata.getAsTree(format);
                var control=(javax.imageio.metadata.IIOMetadataNode)tree.getElementsByTagName("GraphicControlExtension").item(0);
                control.setAttribute("delayTime","15");control.setAttribute("disposalMethod","none");
                if(frame==0) {
                    var extensions=new javax.imageio.metadata.IIOMetadataNode("ApplicationExtensions");
                    var loop=new javax.imageio.metadata.IIOMetadataNode("ApplicationExtension");
                    loop.setAttribute("applicationID","NETSCAPE");loop.setAttribute("authenticationCode","2.0");
                    loop.setUserObject(new byte[]{1,0,0});extensions.appendChild(loop);tree.appendChild(extensions);
                }
                metadata.setFromTree(format,tree);
                writer.writeToSequence(new javax.imageio.IIOImage(screenshot,null,metadata),null);
            }
            writer.endWriteSequence();
        } finally {writer.dispose();}
    }

    private static void capture(Path out, String name, GameView v) throws Exception {
        ImageIO.write(v.snapshot(), "png", out.resolve(name + ".png").toFile());
    }
}
