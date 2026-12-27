package city;
import java.nio.file.*;
public class Tests {
    static int count;
    static void check(boolean ok,String label) { if(!ok) throw new AssertionError(label); count++; System.out.println("PASS "+label); }
    static void rejects(Runnable r,String label) { try { r.run(); } catch(IllegalArgumentException e) { check(true,label); return; } throw new AssertionError(label); }
    public static void main(String[] args) throws Exception {
        CityMap m=new CityMap(); for(String s:new String[]{"A","B","C","D"}) m.addLocation(s);
        m.addRoad("A","B",1); m.addRoad("B","C",1); m.addRoad("A","C",9);
        check(Routes.dijkstra(m,"A","C").km()==new edu.princeton.cs.algs4.DijkstraSP(m.graph(),m.id("A")).distTo(m.id("C")) && Routes.dijkstra(m,"A","C").km()==2,"weighted shortest path matches algs4");
        check(Routes.bfs(m,"A","C").km()==9,"BFS fewest hops");
        check(Routes.dijkstra(m,"A","A").segments()==0,"same location");
        check(Routes.dijkstra(m,"A","D").stops().isEmpty(),"disconnected destination");
        check(Routes.bfs(m,"A","D").stops().isEmpty(),"BFS disconnected");
        rejects(()->m.id("missing"),"unknown location");
        rejects(()->m.addLocation("A"),"duplicate location");
        rejects(()->m.addRoad("A","B",2),"duplicate road");
        rejects(()->m.addRoad("C","D",-1),"negative weight");
        rejects(()->m.addRoad("C","D",Double.NaN),"NaN weight");
        m.removeRoad("B","C"); check(Routes.dijkstra(m,"A","C").km()==9,"route after removal");
        m.addRoad("B","C",1); check(Routes.dijkstra(m,"A","C").km()==2,"route after addition");
        CityMap loaded=CityMap.load(Path.of("data/city.csv")); check(loaded.locations().size()>=20,"dataset size");
        System.out.println(count+" checks passed");
    }
}

