package city;
import edu.princeton.cs.algs4.*;
import java.util.*;
public class Routes {
    public record Route(List<String> stops,double km) {
        public int segments() { return Math.max(0,stops.size()-1); }
        public String toString() { return stops.isEmpty() ? "Unreachable" : String.join(" -> ",stops)+String.format(Locale.US," | %.2f km | %d %s",km,segments(),segments()==1?"road":"roads"); }
    }
    // Independent Dijkstra implementation. The library supplies the indexed heap.
    public static Route dijkstra(CityMap map,String start,String end) {
        int s=map.id(start), t=map.id(end);
        EdgeWeightedDigraph g=map.graph();
        double[] dist=new double[g.V()]; Arrays.fill(dist,Double.POSITIVE_INFINITY);
        int[] prev=new int[g.V()]; Arrays.fill(prev,-1);
        IndexMinPQ<Double> pq=new IndexMinPQ<>(g.V());
        dist[s]=0; pq.insert(s,0.0);
        while(!pq.isEmpty()) {
            int v=pq.delMin();
            if(v==t) break;
            for(DirectedEdge e:g.adj(v)) {
                int w=e.to(); double candidate=dist[v]+e.weight();
                if(candidate<dist[w]) {
                    dist[w]=candidate; prev[w]=v;
                    if(pq.contains(w)) pq.decreaseKey(w,candidate); else pq.insert(w,candidate);
                }
            }
        }
        if(!Double.isFinite(dist[t])) return new Route(List.of(),Double.POSITIVE_INFINITY);
        LinkedList<String> path=new LinkedList<>();
        for(int v=t;v!=-1;v=prev[v]) path.addFirst(map.name(v));
        return new Route(path,dist[t]);
    }
    public static Route bfs(CityMap map,String start,String end) {
        int s=map.id(start), t=map.id(end);
        EdgeWeightedDigraph wg=map.graph(); Digraph g=new Digraph(wg.V());
        for(DirectedEdge e:wg.edges()) g.addEdge(e.from(),e.to());
        BreadthFirstDirectedPaths bfs=new BreadthFirstDirectedPaths(g,s);
        if(!bfs.hasPathTo(t)) return new Route(List.of(),Double.POSITIVE_INFINITY);
        List<Integer> ids=new ArrayList<>(); for(int v:bfs.pathTo(t)) ids.add(v);
        List<String> names=new ArrayList<>(); for(int v:ids) names.add(map.name(v));
        double km=0;
        for(int i=1;i<ids.size();i++)
            for(DirectedEdge e:wg.adj(ids.get(i-1))) if(e.to()==ids.get(i)) { km+=e.weight(); break; }
        return new Route(names,km);
    }
}

