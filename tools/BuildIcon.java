import java.awt.*;
import java.awt.image.BufferedImage;
import java.nio.file.*;
import javax.imageio.ImageIO;

/** Package the original Frisk sprite as a nearest-neighbor application icon. */
public class BuildIcon {
    public static void main(String[] args) throws Exception {
        Path dir=Path.of(args[0]); Files.createDirectories(dir);
        BufferedImage atlas=ImageIO.read(Path.of("src/main/resources/assets/original/frisk.png").toFile());
        BufferedImage sprite=new BufferedImage(20,30,BufferedImage.TYPE_INT_ARGB);
        for(int y=0;y<30;y++) for(int x=0;x<20;x++) {
            int c=atlas.getRGB(x+2,y+2),rgb=c&0xffffff;
            sprite.setRGB(x,y,rgb==0x8a5a9d||rgb==0xc386ff?0:c);
        }
        for(int s:new int[]{16,32,64,128,256,512,1024}) {
            BufferedImage im=new BufferedImage(s,s,BufferedImage.TYPE_INT_ARGB);
            Graphics2D g=im.createGraphics();
            g.setRenderingHint(RenderingHints.KEY_INTERPOLATION,RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
            int h=s*7/8,w=h*2/3;
            g.drawImage(sprite,(s-w)/2,(s-h)/2,w,h,null); g.dispose();
            if(s<=512)ImageIO.write(im,"png",dir.resolve("icon_"+s+"x"+s+".png").toFile());
            if(s>=32)ImageIO.write(im,"png",dir.resolve("icon_"+(s/2)+"x"+(s/2)+"@2x.png").toFile());
        }
    }
}
