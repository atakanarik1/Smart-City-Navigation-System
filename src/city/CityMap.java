package city;
import edu.princeton.cs.algs4.*;
import java.util.*;
import java.nio.file.*;
import java.io.*;
public class CityMap {
    private final ArrayList<String> names = new ArrayList<>();
    private final SeparateChainingHashST<String,Integer> ids = new SeparateChainingHashST<>();
    private final LinkedHashMap<String,Double> roads = new LinkedHashMap<>();
    public void addLocation(String name) {
        if(name == null || name.isBlank() || name.contains("|") || ids.contains(name)) throw new IllegalArgumentException("Invalid or duplicate location");
        ids.put(name,names.size()); names.add(name);
    }
    public int id(String name) {
        if(!ids.contains(name)) throw new IllegalArgumentException("Unknown location: "+name);
        return ids.get(name);
    }
    private String key(int a,int b) { return a+"|"+b; }
    public void addRoad(String from,String to,double km) {
        int a=id(from), b=id(to);
        if(a==b || !Double.isFinite(km) || km<=0 || roads.containsKey(key(a,b))) throw new IllegalArgumentException("Invalid or duplicate road");
        roads.put(key(a,b),km);
    }
    public void removeRoad(String from,String to) {
        if(roads.remove(key(id(from),id(to)))==null) throw new IllegalArgumentException("Road not found");
    }
    public List<String> locations() { return List.copyOf(names); }
    public EdgeWeightedDigraph graph() {
        EdgeWeightedDigraph g=new EdgeWeightedDigraph(names.size());
        for(var e:roads.entrySet()) {
            String[] p=e.getKey().split("\\|");
            g.addEdge(new DirectedEdge(Integer.parseInt(p[0]),Integer.parseInt(p[1]),e.getValue()));
        }
        return g;
    }
    public List<String> outgoing(String name) {
        List<String> result=new ArrayList<>();
        for(DirectedEdge e:graph().adj(id(name))) result.add(names.get(e.to())+" : "+e.weight()+" km");
        return result;
    }
    public String name(int i) { return names.get(i); }
    public static CityMap load(Path path) throws IOException {
        CityMap m=new CityMap();
        for(String line:Files.readAllLines(path)) {
            if(line.isBlank() || line.startsWith("#")) continue;
            String[] p=line.split(",",-1);
            try {
                if(p[0].equals("L") && p.length==2) m.addLocation(p[1]);
                else if(p[0].equals("R") && p.length==4) m.addRoad(p[1],p[2],Double.parseDouble(p[3]));
                else throw new IllegalArgumentException("Invalid record");
            } catch(IllegalArgumentException e) { throw new IOException("Invalid line: "+line,e); }
        }
        return m;
    }
}


