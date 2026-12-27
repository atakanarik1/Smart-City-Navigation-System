package city;
import java.nio.file.*;
import java.io.*;
public class Generator {
    public static void write(Path file,int n) throws IOException {
        if(n<3) throw new IllegalArgumentException("At least three locations required");
        try(BufferedWriter out=Files.newBufferedWriter(file)) {
            out.write("# Synthetic city; directed roads; distances in km\n");
            for(int i=0;i<n;i++) out.write("L,Place"+i+"\n");
            for(int i=0;i<n;i++) {
                out.write("R,Place"+i+",Place"+((i+1)%n)+",1\n");
                out.write("R,Place"+i+",Place"+((i+2)%n)+",5\n");
            }
        }
    }
    public static void demo(Path file) throws IOException {
        String[] names={"Central Station","City Library","University","City Hospital","Museum","Airport","Market","City Hall","Park","Stadium","School","Harbor","Old Town","Art Gallery","Bus Terminal","Science Center","Town Square","Convention Center","Botanical Garden","West Station"};
        try(BufferedWriter out=Files.newBufferedWriter(file)) {
            out.write("# Synthetic city, directed roads, km\n");
            for(String name:names) out.write("L,"+name+"\n");
            for(int i=0;i<names.length;i++) {
                out.write("R,"+names[i]+","+names[(i+1)%names.length]+",1\n");
                out.write("R,"+names[i]+","+names[(i+2)%names.length]+",4\n");
            }
        }
    }
    public static void main(String[] args) throws Exception { if(args.length==1) demo(Path.of(args[0])); else write(Path.of(args[0]),Integer.parseInt(args[1])); }
}

