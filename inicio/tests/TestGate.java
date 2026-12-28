package cr.brisa.inicio;

public final class TestGate {
    public static void main(String[] args) {
        Gate g = new Gate();
        g.add("other.app", ".Home");
        g.add(Gate.GOOGLE,null);
        assert !g.available();
        g.add(Gate.GOOGLE, ".Home");
        g.add(Gate.GOOGLE, "tv.vendor.AliasTarget");
        assert g.available();
        assert !g.shouldOpen("other.app",".Home",false,true,0);
        assert !g.shouldOpen(Gate.GOOGLE,".Settings",false,true,0);
        assert !g.shouldOpen(Gate.GOOGLE,"android.app.Dialog",false,true,0);
        assert !g.shouldOpen(Gate.GOOGLE,".Home",true,true,0);
        assert !g.shouldOpen(Gate.GOOGLE,".Home",false,false,0);
        assert g.shouldOpen(Gate.GOOGLE,Gate.GOOGLE+".Home",false,true,1000);
        assert !g.shouldOpen(Gate.GOOGLE,".Home",false,true,1150);
        assert !g.shouldOpen(Gate.GOOGLE,"tv.vendor.AliasTarget",false,true,2500);
        assert g.shouldOpen(Gate.GOOGLE,"tv.vendor.AliasTarget",false,true,3500);
        System.out.println("OK: inicio, alias, exclusiones, pausa, pantalla apagada y eventos repetidos");
    }
}
