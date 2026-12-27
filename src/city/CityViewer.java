package city;

import edu.princeton.cs.algs4.DirectedEdge;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.*;
import java.awt.image.BufferedImage;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.Set;
import javax.imageio.ImageIO;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

/** Graphical front end for the same CityMap and Routes used by the console. */
public class CityViewer extends JFrame {
    private static final Color NAVY = new Color(24, 49, 83);
    private static final Color TEAL = new Color(0, 128, 136);
    private static final Color ORANGE = new Color(217, 111, 28);
    private static final Color PAPER = new Color(244, 247, 250);
    private final CityMap map;
    private final JComboBox<String> start, end;
    private final MapPanel panel;
    private final JTextArea results = new JTextArea(4, 60);
    private boolean selectStart = true;

    public CityViewer(CityMap map) {
        super("Smart City Navigation");
        this.map = map;
        panel = new MapPanel(map);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(900, 650));
        setSize(1150, 790);
        setLocationRelativeTo(null);
        JPanel root = new JPanel(new BorderLayout(12, 12));
        root.setBackground(PAPER);
        root.setBorder(new EmptyBorder(18, 22, 18, 22));
        setContentPane(root);
        JPanel header = new JPanel();
        header.setOpaque(false);
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        JLabel title = new JLabel("Smart City Navigation");
        title.setFont(new Font("SansSerif", Font.BOLD, 27));
        title.setForeground(NAVY);
        header.add(title);
        JLabel subtitle = new JLabel("Interactive city map  |  Choose two locations or click nodes on the map");
        subtitle.setForeground(TEAL);
        header.add(subtitle);
        JPanel controls = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 8));
        controls.setOpaque(false);
        String[] names = map.locations().toArray(new String[0]);
        start = new JComboBox<>(names);
        end = new JComboBox<>(names);
        if (map.locations().contains("Central Station")) start.setSelectedItem("Central Station");
        if (map.locations().contains("University")) end.setSelectedItem("University");
        controls.add(new JLabel("From"));
        controls.add(start);
        controls.add(new JLabel("To"));
        controls.add(end);
        JButton compare = new JButton("Compare routes");
        compare.setBackground(TEAL);
        compare.setForeground(Color.WHITE);
        compare.addActionListener(e -> compare());
        controls.add(compare);
        JButton add = new JButton("Add road");
        JButton remove = new JButton("Remove road");
        add.addActionListener(e -> editRoad(true));
        remove.addActionListener(e -> editRoad(false));
        controls.add(add);
        controls.add(remove);
        JCheckBox roads = new JCheckBox("All roads", true);
        roads.setOpaque(false);
        roads.addActionListener(e -> { panel.showRoads = roads.isSelected(); panel.repaint(); });
        controls.add(roads);
        header.add(controls);
        root.add(header, BorderLayout.NORTH);
        panel.onNode = name -> {
            if (selectStart) start.setSelectedItem(name); else end.setSelectedItem(name);
            selectStart = !selectStart;
            if (selectStart) compare();
        };
        root.add(panel, BorderLayout.CENTER);
        results.setEditable(false);
        results.setLineWrap(true);
        results.setWrapStyleWord(true);
        results.setFont(new Font("Monospaced", Font.PLAIN, 13));
        results.setBackground(Color.WHITE);
        results.setForeground(NAVY);
        results.setBorder(new EmptyBorder(10, 12, 10, 12));
        JPanel footer = new JPanel(new BorderLayout(0, 5));
        footer.setOpaque(false);
        JLabel legend = new JLabel("   Teal: Dijkstra distance     Orange dashed: BFS road count");
        legend.setForeground(NAVY);
        legend.setFont(new Font("SansSerif", Font.BOLD, 13));
        footer.add(legend, BorderLayout.NORTH);
        footer.add(new JScrollPane(results), BorderLayout.CENTER);
        root.add(footer, BorderLayout.SOUTH);
        compare();
    }

    private void compare() {
        String a = (String) start.getSelectedItem(), b = (String) end.getSelectedItem();
        if (a == null || b == null) return;
        try {
            Routes.Route d = Routes.dijkstra(map, a, b);
            Routes.Route bfs = Routes.bfs(map, a, b);
            panel.distance = d;
            panel.hops = bfs;
            results.setText("Dijkstra  " + d + "\nBFS       " + bfs);
            results.setCaretPosition(0);
            panel.repaint();
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Route error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void editRoad(boolean add) {
        String a = (String) start.getSelectedItem(), b = (String) end.getSelectedItem();
        if (a == null || b == null) return;
        try {
            if (add) {
                String value = JOptionPane.showInputDialog(this, "Distance for " + a + " -> " + b + " (km)", "1");
                if (value == null) return;
                map.addRoad(a, b, Double.parseDouble(value.trim()));
            } else {
                if (JOptionPane.showConfirmDialog(this, "Remove " + a + " -> " + b + "?", "Remove road",
                        JOptionPane.OK_CANCEL_OPTION) != JOptionPane.OK_OPTION) return;
                map.removeRoad(a, b);
            }
            compare();
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Road error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private interface NodeClick { void accept(String name); }

    static class MapPanel extends JPanel {
        private final CityMap map;
        Routes.Route distance, hops;
        boolean showRoads = true;
        NodeClick onNode;
        MapPanel(CityMap map) {
            this.map = map;
            setBackground(Color.WHITE);
            setBorder(BorderFactory.createLineBorder(new Color(205, 217, 226)));
            setToolTipText("Click a start location, then a destination.");
            addMouseListener(new MouseAdapter() {
                public void mouseClicked(MouseEvent e) {
                    for (int i = 0; i < map.locations().size(); i++) {
                        Point2D p = point(i);
                        if (Math.abs(e.getX() - p.getX()) <= nodeWidth()/2 &&
                            Math.abs(e.getY() - p.getY()) <= 20) {
                            if (onNode != null) onNode.accept(map.name(i));
                            break;
                        }
                    }
                }
            });
        }
        private int columns() { return Math.min(5, Math.max(1, map.locations().size())); }
        private double nodeWidth() { return Math.max(64, Math.min(145, (getWidth()-30.0)/columns()-16)); }
        private Point2D point(int i) {
            int cols = columns(), rows = Math.max(1, (map.locations().size()+cols-1)/cols);
            int row = i / cols, col = i % cols;
            if ((row & 1) == 1) col = cols-1-col;
            double x = 15 + (getWidth()-30.0)*(col+0.5)/cols;
            double y = 20 + (getHeight()-40.0)*(row+0.5)/rows;
            return new Point2D.Double(x,y);
        }
        private Set<String> edges(Routes.Route r) {
            Set<String> set = new HashSet<>();
            if (r != null) for (int i=1;i<r.stops().size();i++)
                set.add(map.id(r.stops().get(i-1)) + ":" + map.id(r.stops().get(i)));
            return set;
        }
        private Point2D clip(Point2D a, Point2D b, double extra) {
            double dx=b.getX()-a.getX(), dy=b.getY()-a.getY();
            double sx=dx==0?Double.POSITIVE_INFINITY:(nodeWidth()/2+extra)/Math.abs(dx);
            double sy=dy==0?Double.POSITIVE_INFINITY:(19+extra)/Math.abs(dy);
            double t=Math.min(sx,sy);
            if (!Double.isFinite(t)) return a;
            return new Point2D.Double(a.getX()+dx*t,a.getY()+dy*t);
        }
        private void drawEdge(Graphics2D g, int from, int to, double weight, Color c, float width, boolean dashed) {
            Point2D a=point(from), b=point(to);
            boolean curved=false;
            Line2D direct=new Line2D.Double(a,b);
            for (int i=0;i<map.locations().size();i++) {
                if (i==from || i==to) continue;
                Point2D n=point(i);
                if (new Rectangle2D.Double(n.getX()-nodeWidth()/2-5,n.getY()-23,nodeWidth()+10,46)
                        .intersectsLine(direct)) { curved=true; break; }
            }
            Point2D control=null, p, q;
            if (curved) {
                double mx=(a.getX()+b.getX())/2, my=(a.getY()+b.getY())/2;
                double vx=b.getX()-a.getX(), vy=b.getY()-a.getY(), length=Math.hypot(vx,vy);
                double nx=-vy/length, ny=vx/length;
                if ((Math.abs(ny)>0.5 && ((my<getHeight()/2 && ny<0) || (my>=getHeight()/2 && ny>0))) ||
                    (Math.abs(nx)>0.5 && ((mx<getWidth()/2 && nx<0) || (mx>=getWidth()/2 && nx>0)))) {
                    nx=-nx; ny=-ny;
                }
                control=new Point2D.Double(mx+nx*90,my+ny*90);
                p=clip(a,control,3); q=clip(b,control,3);
            } else {
                p=clip(a,b,3); q=clip(b,a,3);
            }
            double dx=q.getX()-(curved?control.getX():p.getX());
            double dy=q.getY()-(curved?control.getY():p.getY());
            double len=Math.hypot(dx,dy);
            if (len < 1) return;
            g.setColor(c);
            g.setStroke(dashed ? new BasicStroke(width, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND, 1,
                new float[]{7,5},0) : new BasicStroke(width, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            if (curved) g.draw(new QuadCurve2D.Double(p.getX(),p.getY(),control.getX(),control.getY(),q.getX(),q.getY()));
            else g.draw(new Line2D.Double(p,q));
            double ux=dx/len, uy=dy/len, size=width>2?9:6;
            Path2D arrow=new Path2D.Double();
            arrow.moveTo(q.getX(),q.getY());
            arrow.lineTo(q.getX()-size*ux+size*0.5*uy,q.getY()-size*uy-size*0.5*ux);
            arrow.lineTo(q.getX()-size*ux-size*0.5*uy,q.getY()-size*uy+size*0.5*ux);
            arrow.closePath(); g.fill(arrow);
            if (width>2) {
                double x=curved?(p.getX()+2*control.getX()+q.getX())/4:(p.getX()+q.getX())/2;
                double y=curved?(p.getY()+2*control.getY()+q.getY())/4:(p.getY()+q.getY())/2;
                String label=String.format(java.util.Locale.US,"%s km", java.math.BigDecimal.valueOf(weight).stripTrailingZeros().toPlainString());
                g.setFont(new Font("SansSerif",Font.BOLD,11));
                FontMetrics fm=g.getFontMetrics();
                g.setColor(Color.WHITE);
                g.fillRoundRect((int)(x-fm.stringWidth(label)/2-3),(int)y-17,fm.stringWidth(label)+6,15,5,5);
                g.setColor(c);
                g.drawString(label,(float)(x-fm.stringWidth(label)/2.0),(float)y-6);
            }
        }
        protected void paintComponent(Graphics raw) {
            super.paintComponent(raw);
            Graphics2D g=(Graphics2D)raw.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            Set<String> d=edges(distance), b=edges(hops);
            if (showRoads) for (DirectedEdge e:map.graph().edges())
                drawEdge(g,e.from(),e.to(),e.weight(),new Color(206,218,227),1.4f,false);
            for (DirectedEdge e:map.graph().edges())
                if (d.contains(e.from()+":"+e.to())) drawEdge(g,e.from(),e.to(),e.weight(),TEAL,4f,false);
            for (DirectedEdge e:map.graph().edges())
                if (b.contains(e.from()+":"+e.to())) drawEdge(g,e.from(),e.to(),e.weight(),ORANGE,2.5f,true);
            for (int i=0;i<map.locations().size();i++) {
                Point2D p=point(i);
                double x=p.getX()-nodeWidth()/2, y=p.getY()-19;
                RoundRectangle2D node=new RoundRectangle2D.Double(x,y,nodeWidth(),38,12,12);
                g.setColor(NAVY); g.fill(node);
                String text=map.name(i);
                Font font=new Font("SansSerif",Font.BOLD,12);
                g.setFont(font); FontMetrics fm=g.getFontMetrics();
                while (text.length()>1 && fm.stringWidth(text)>nodeWidth()-10)
                    text=text.substring(0,text.length()-1);
                if (!text.equals(map.name(i))) {
                    while (text.length()>1 && fm.stringWidth(text+"…")>nodeWidth()-10)
                        text=text.substring(0,text.length()-1);
                    text+="…";
                }
                g.setColor(Color.WHITE);
                g.drawString(text,(float)(p.getX()-fm.stringWidth(text)/2.0),
                    (float)(p.getY()+(fm.getAscent()-fm.getDescent())/2.0));
            }
            g.dispose();
        }
    }

    public static void main(String[] args) throws Exception {
        Path code=Path.of(CityViewer.class.getProtectionDomain().getCodeSource().getLocation().toURI());
        Path data=java.nio.file.Files.isRegularFile(code)
                ? code.getParent().resolve("data/city.csv") : Path.of("data/city.csv");
        CityMap map=CityMap.load(data);
        if (args.length==2 && args[0].equals("--preview")) {
            MapPanel panel=new MapPanel(map);
            panel.distance=Routes.dijkstra(map,"Central Station","University");
            panel.hops=Routes.bfs(map,"Central Station","University");
            panel.setSize(1000,470);
            BufferedImage image=new BufferedImage(1000,470,BufferedImage.TYPE_INT_RGB);
            Graphics2D g=image.createGraphics(); panel.paint(g); g.dispose();
            ImageIO.write(image,"png",Path.of(args[1]).toFile());
            return;
        }
        SwingUtilities.invokeLater(() -> new CityViewer(map).setVisible(true));
    }
}

