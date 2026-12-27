package city;
import java.nio.file.*;
import java.util.*;
public class Main {
    public static void main(String[] args) throws Exception {
        CityMap map=CityMap.load(Path.of(args.length>0?args[0]:"data/city.csv"));
        Scanner in=new Scanner(System.in);
        while(true) {
            System.out.println("\nSmart City Navigation\n1 Locations  2 Shortest route  3 Compare  4 Roads  5 Add road  6 Remove road  0 Exit");
            if(!in.hasNextLine()) break;
            String choice=in.nextLine().trim();
            try {
                if(choice.equals("0")) break;
                if(choice.equals("1")) { System.out.println(map.locations()); continue; }
                if(!Set.of("2","3","4","5","6").contains(choice)) { System.out.println("Invalid option."); continue; }
                System.out.print("Location / start: "); String a=in.nextLine().trim();
                if(choice.equals("4")) { System.out.println(map.outgoing(a)); continue; }
                System.out.print("Destination: "); String b=in.nextLine().trim();
                switch(choice) {
                    case "2" -> System.out.println(Routes.dijkstra(map,a,b));
                    case "3" -> { System.out.println("Dijkstra: "+Routes.dijkstra(map,a,b)); System.out.println("BFS: "+Routes.bfs(map,a,b)); }
                    case "5" -> { System.out.print("Distance in km: "); map.addRoad(a,b,Double.parseDouble(in.nextLine().trim())); System.out.println("Road added."); }
                    case "6" -> { map.removeRoad(a,b); System.out.println("Road removed."); }
                }
            } catch(IllegalArgumentException e) { System.out.println("Error: "+e.getMessage()); }
              catch(NoSuchElementException e) { break; }
        }
    }
}

