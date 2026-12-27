package city;
import java.nio.file.*;
import java.util.*;
public class Benchmark {
    public static void main(String[] args) throws Exception {
        System.out.println("vertices,edges,dijkstra_us,bfs_us");
        for(int n:new int[]{20,100,500,1000}) {
            Path p=Files.createTempFile("city",".csv"); Generator.write(p,n); CityMap m=CityMap.load(p); Files.delete(p);
            String end="Place"+(n-1);
            for(int i=0;i<15;i++) { Routes.dijkstra(m,"Place0",end); Routes.bfs(m,"Place0",end); }
            long[] d=new long[25], b=new long[25];
            for(int i=0;i<25;i++) {
                long t=System.nanoTime(); Routes.dijkstra(m,"Place0",end); d[i]=System.nanoTime()-t;
                t=System.nanoTime(); Routes.bfs(m,"Place0",end); b[i]=System.nanoTime()-t;
            }
            Arrays.sort(d); Arrays.sort(b);
            System.out.printf(Locale.US,"%d,%d,%.1f,%.1f%n",n,2*n,d[12]/1000.0,b[12]/1000.0);
        }
    }
}

