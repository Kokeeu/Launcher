import java.awt.*;
import java.awt.geom.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.Random;
import javax.imageio.ImageIO;

/** Ilustración original. Se renderiza una vez en la PC, nunca en el televisor. */
public final class Art {
    static final Random rng = new Random(836);
    static Color c(int rgb) { return new Color(rgb); }
    static Graphics2D paint(BufferedImage img) {
        Graphics2D g = img.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        return g;
    }
    static void haze(Graphics2D g,int x,int y,int r,int rgb,int alpha) {
        Color a=c(rgb);
        g.setPaint(new RadialGradientPaint(x,y,r,new float[]{0,1},new Color[]{
            new Color(a.getRed(),a.getGreen(),a.getBlue(),alpha), new Color(rgb,true)}));
        g.fillOval(x-r,y-r,r*2,r*2);
    }
    static void pine(Graphics2D g,double x,double y,double h) {
        Path2D p=new Path2D.Float();
        p.moveTo(x,y-h);
        for(int side=1;side>=-1;side-=2) {
            for(int j=1;j<=12;j++) {
                double k=(side==1?j:13-j)/12.;
                double w=side*h*(.04+.13*k)*(.65+rng.nextDouble()*.45);
                p.lineTo(x+w*(side==1?1:.4),y-h*(1-k)+2);
                p.lineTo(x+w*(side==1?.4:1),y-h*(1-k)-2);
            }
        }
        g.fill(p);
    }
    static void ridge(Graphics2D g,int color,int[] heights,double noise,int trees) {
        g.setColor(c(color));
        Path2D path=new Path2D.Double();
        path.moveTo(-1,1080);
        double phase=rng.nextDouble()*99;
        for(int x=0;x<=1920;x+=2) {
            double f=x*(heights.length-1)/1920.;
            int a=Math.min((int)f,heights.length-2);
            double y=heights[a]+(heights[a+1]-heights[a])*(f-a)
                +noise*(Math.sin(x*.053+phase)*.44+Math.sin(x*.131)*.17+Math.sin(x*.027+phase)*.68+rng.nextDouble()*.3);
            path.lineTo(x,y);
            if(trees>0 && rng.nextDouble()<.45) pine(g,x,y+6,trees*(rng.nextDouble()+.25));
        }
        path.lineTo(1922,1080);
        g.fill(path);
    }
    static BufferedImage valley() {
        BufferedImage img=new BufferedImage(1440,810,BufferedImage.TYPE_INT_RGB);
        Graphics2D g=paint(img);
        g.scale(.75,.75);
        g.setPaint(new LinearGradientPaint(0,0,0,530,new float[]{0,.32f,.65f,.89f,1},
            new Color[]{c(0x0a1730),c(0x1b4058),c(0x45859a),c(0xf1a47d),c(0xf1ae80)}));
        g.fillRect(0,0,1920,1080);
        haze(g,1410,342,495,0xffb881,165);
        haze(g,1410,285,227,0xffde96,115);
        for(int i=0;i<210;i++) {
            int x=rng.nextInt(1920),y=rng.nextInt(300);
            g.setColor(new Color(255,255,245,45+rng.nextInt(135)));
            float r=rng.nextFloat()*2.4f+.5f;
            g.fill(new Ellipse2D.Float(x,y,r,r));
        }
        g.setPaint(new GradientPaint(0,170,c(0xfff8d3),0,340,c(0xffca93)));
        g.fillOval(1329,175,162,162);
        for(int i=0;i<38;i++) {
            int x=rng.nextInt(2270)-250,y=rng.nextInt(130)+255;
            g.setColor(new Color(255,216,165,10+rng.nextInt(42)));
            g.fillOval(x,y,60+rng.nextInt(360),1+rng.nextInt(6));
        }
        ridge(g,0x718490,new int[]{194,231,248,301,234,260,306,350,289,320,361,388,334,299,334,305,258},12,0);
        ridge(g,0x42647b,new int[]{235,262,280,266,374,332,352,302,337,368,401,420,381,328,389,312,285},12,0);
        ridge(g,0x234860,new int[]{315,262,325,318,355,386,397,365,400,376,418,443,423,403,367,366,322},11,0);
        ridge(g,0x133449,new int[]{304,342,356,287,350,400,394,418,424,438,471,491,457,455,434,392,353},8,18);
        ridge(g,0x0c2435,new int[]{330,369,394,412,435,418,446,440,470,491,529,559,515,471,452,411,372},7,34);
        ridge(g,0x081a29,new int[]{385,399,412,463,499,481,510,532,536,531,551,571,549,518,486,453,420},7,51);
        for(int i=0;i<85;i++) {
            int x=1560+rng.nextInt(395);
            pine(g,x,583-(x-1560)*.3,(x-1460)*(.07+rng.nextDouble()*.39));
        }
        g.setPaint(new GradientPaint(0,0,new Color(0x071625),1120,45,new Color(0x00071625,true)));
        g.fillRect(0,0,1140,1080);
        g.setPaint(new GradientPaint(0,402,new Color(0x00071220,true),0,678,c(0x071220)));
        g.fillRect(0,402,1920,678);
        g.dispose();
        return img;
    }
    static void mark(Graphics2D g) {
        g.setStroke(new BasicStroke(6,BasicStroke.CAP_ROUND,BasicStroke.JOIN_ROUND));
        g.setColor(c(0x9af7dc));
        for(int i=-1;i<=1;i++) {
            int y=i*14;
            g.draw(new CubicCurve2D.Float(-28+Math.abs(i)*6,y+4,-6,y-17,7,y+16,28-Math.abs(i)*6,y-5));
        }
    }
    public static void main(String[] args) throws Exception {
        File dir=new File(args[0],"drawable-nodpi");
        dir.mkdirs();
        if (args.length > 1 && args[1].equals("inicio")) {
            for (boolean wide : new boolean[]{false,true}) {
                int width=wide?320:192, height=wide?180:192;
                BufferedImage pic=new BufferedImage(width,height,BufferedImage.TYPE_INT_ARGB);
                Graphics2D art=paint(pic);
                art.setPaint(new GradientPaint(0,0,c(0x154454),width,height,c(0x071522)));
                art.fillRoundRect(0,0,width,height,wide?0:50,wide?0:50);
                art.setColor(c(0x9af7dc));
                art.setStroke(new BasicStroke(10,BasicStroke.CAP_ROUND,BasicStroke.JOIN_ROUND));
                if (wide) { art.translate(97,0); art.scale(.65,.65); }
                art.drawPolyline(new int[]{33,96,159},new int[]{83,31,83},3);
                art.drawPolyline(new int[]{49,49,143,143},new int[]{76,154,154,76},4);
                Graphics2D inner=(Graphics2D)art.create();
                inner.translate(96,105);
                mark(inner); inner.dispose(); art.dispose();
                if (wide) {
                    art=paint(pic); art.setColor(Color.WHITE);
                    art.setFont(new Font("SansSerif",Font.BOLD,31));
                    art.drawString("Inicio Brisa",(width-art.getFontMetrics().stringWidth("Inicio Brisa"))/2,148);
                    art.dispose();
                }
                ImageIO.write(pic,"png",new File(dir,wide?"start_banner.png":"start_mark.png"));
            }
            return;
        }
        BufferedImage bg=valley();
        ImageIO.write(bg,"jpg",new File(dir,"valle.jpg"));
        BufferedImage icon=new BufferedImage(192,192,BufferedImage.TYPE_INT_ARGB);
        Graphics2D g=paint(icon);
        g.setPaint(new GradientPaint(0,0,c(0x144157),192,192,c(0x071220)));
        g.fillRoundRect(0,0,192,192,52,52);
        g.translate(96,96); g.scale(2.24,2.24); mark(g); g.dispose();
        ImageIO.write(icon,"png",new File(dir,"mark.png"));
        BufferedImage banner=new BufferedImage(320,180,BufferedImage.TYPE_INT_RGB);
        g=paint(banner);
        g.drawImage(bg,0,0,320,180,0,0,1440,580,null);
        g.setColor(Color.WHITE);
        g.setFont(new Font("SansSerif",Font.BOLD,45));
        g.drawString("Brisa",37,118);
        g.translate(64,50);g.scale(.75,.75);mark(g);g.dispose();
        ImageIO.write(banner,"png",new File(dir,"banner.png"));
    }
}
