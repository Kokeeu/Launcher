package cr.brisa.tv;
import java.util.*;

public class Check {
    public static void main(String[] args) {
        Model m=new Model();
        for(int n=0;n<120;n++) {
            if(n>0)m.apps.add(new Model.App("test."+n,"A","Test "+n));
            for(int slot=0;slot<4;slot++) {
                m.focus=m.slot=slot;
                m.move(0,1); assert m.focus==4;
                m.move(1,0); assert m.focus==5;
                m.move(0,-1); assert m.focus==slot;
                m.list(slot);
                for(int i=0;i<n;i++){assert m.index==i; m.move(1,0);}
                assert m.index==Math.max(0,n-1);
                m.move(0,1); assert m.index==Math.max(0,n-1);
                m.close();assert m.focus==slot && !m.drawer;
            }
        }
        Model.App music=new Model.App("com.google.android.youtube.tvmusic","A","YouTube Music");
        Model.App x=new Model.App("test.player","A","XUPER TV");
        Model.App x2=new Model.App("test.player2","A","Xuper TV");
        assert Model.find(Arrays.asList(music),0,null)==null;
        assert Model.find(Arrays.asList(x),1,null)==x;
        assert Model.find(Arrays.asList(x,x2),1,null)==null;
        assert Model.find(Arrays.asList(x,x2),1,x2.pkg)==x2;
        assert Model.find(Arrays.asList(x),1,"other.missing")==null;
        System.out.println("OK: mando, paginación, asignación y coincidencias ambiguas");
    }
}
