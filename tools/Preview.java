package cr.brisa.tv;

import java.awt.*;
import java.awt.geom.*;
import java.awt.image.BufferedImage;
import java.io.File;
import javax.imageio.ImageIO;

/** La maqueta usa el mismo diseño de la TV. Los iconos reales vienen del equipo. */
public final class Preview implements Design.Ink {
    private Graphics2D g;
    public void box(int x,int y,int w,int h,int r,int a,int b) {
        g.setPaint(new GradientPaint(x,y,new Color(a,true),x,y+h,new Color(b,true)));
        g.fillRoundRect(x,y,w,h,2*r,2*r);
    }
    public void text(String value,int x,int y,int size,int color,int weight,int limit,boolean center) {
        g.setColor(new Color(color,true));
        g.setFont(new Font("SansSerif",weight==1?Font.BOLD:Font.PLAIN,size));
        int width=g.getFontMetrics().stringWidth(value);
        if(width>limit) {
            g.setFont(g.getFont().deriveFont((float)Math.max(size*.77,size*(double)limit/width)));
            if(g.getFontMetrics().stringWidth(value)>limit) {
                while(!value.isEmpty() && g.getFontMetrics().stringWidth(value+"…")>limit)
                    value=value.substring(0,value.length()-1);
                value+="…";
            }
            width=g.getFontMetrics().stringWidth(value);
        }
        g.drawString(value,x-(center?width/2:0),y);
    }
    public void picture(Model.App app,int x,int y,int s,String fallback) {
        int color=Design.BOTTOM[Math.floorMod(app.name.hashCode(),4)];
        box(x-s/2,y-s/2,s,s,s/3,0xfff4f8ff,0xffd5dee9);
        text(fallback,x,y+s/4,s*2/3,color,1,s-8,true);
    }
    public void symbol(int type,int x,int y,int color) {
        g.setColor(new Color(color,true));
        g.setStroke(new BasicStroke(type==0?6:4,BasicStroke.CAP_ROUND,BasicStroke.JOIN_ROUND));
        if(type==0) for(int i=-1;i<=1;i++) {
            int j=y+i*14;
            g.draw(new CubicCurve2D.Float(x-28+Math.abs(i)*6,j+4,x-6,j-17,x+7,j+16,x+28-Math.abs(i)*6,j-5));
        }
        if(type==1) for(int i=0;i<4;i++)g.fillRoundRect(x-15+i%2*17,y-15+i/2*17,13,13,6,6);
        if(type==2) {
            g.drawOval(x-12,y-12,24,24);g.drawOval(x-3,y-3,6,6);
            for(int i=0;i<8;i++){g.drawLine(x,y-13,x,y-16);g.rotate(Math.PI/4,x,y);}
        }
    }
    private void render(BufferedImage bg,Model m,File file) throws Exception {
        BufferedImage image=new BufferedImage(1280,720,BufferedImage.TYPE_INT_RGB);
        g=image.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        if(!m.drawer)g.drawImage(bg,0,0,1280,720,null);
        g.scale(2./3,2./3);
        Design.draw(this,m,"19:42","Domingo, 27 de diciembre",true);
        g.dispose();
        ImageIO.write(image,"png",file);
    }
    public static void main(String[] args) throws Exception {
        Model m=new Model();
        Preview preview=new Preview();
        BufferedImage bg=ImageIO.read(new File(args[0]));
        for(int i=0;i<4;i++)m.favorites[i]=new Model.App("demo"+i,"Home",Model.LABELS[i]);
        preview.render(bg,m,new File(args[1],"Inicio.png"));
        for(String name:new String[]{"Ajustes","Archivos","Crunchyroll","Fotos","Google Play","HBO Max",
            "Netflix","Projectivy","TuneIn","Xuper","YouTube","YouTube Music"})
            m.apps.add(new Model.App("example", "Home",name));
        m.list(-1);
        preview.render(bg,m,new File(args[1],"Apps.png"));
    }
}
