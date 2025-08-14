import javax.swing.*;
import javax.swing.Timer;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.geom.AffineTransform;
import java.util.*;

/**
 * Urban Traffic Simulator (single-file demo)
 * Demonstrates a Flyweight pattern to share heavy intrinsic data (mesh/texture) between many vehicle instances.
 * - VehicleType: intrinsic state (model, manufacturer, color, simulated mesh data)
 * - Vehicle: extrinsic state (x,y,speed,direction,fuel) + reference to VehicleType
 * - VehicleTypeFactory: reuses VehicleType objects to avoid duplicating large mesh/texture data
 * Run: javac UrbanTrafficSimulator_Flyweight.java && java UrbanTrafficSimulator_Flyweight
 */
public class UrbanTrafficSimulator_Flyweight {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            SimulatorFrame frame = new SimulatorFrame();
            frame.setVisible(true);
        });
        System.out.println("Urban Traffic Simulator — Flyweight Pattern Demo");
        System.out.println("Press 'Start' to begin simulation, 'Add 1000 Vehicles' to test performance.");
        System.out.println("Vehicles will share heavy geometry/texture data to save memory.");
    }
}

/* -------------------- Flyweight (Intrinsic) -------------------- */
@SuppressWarnings("unused")
class VehicleType {
    public final String model;
    public final String manufacturer;
    public final Color color; // one of the preset color options
    private final byte[] meshData; // simulate large geometry/mesh resource

    public VehicleType(String model, String manufacturer, Color color, int simulatedMeshSizeBytes) {
        this.model = model;
        this.manufacturer = manufacturer;
        this.color = color;
        // allocate a byte array to simulate heavy geometry/texture memory usage
        this.meshData = new byte[simulatedMeshSizeBytes];
        // fill to make it "used"
        Arrays.fill(this.meshData, (byte) 1);
    }

    // Simulated memory size of the heavy resources (mesh and textures)
    public int getMeshSize() {
        return meshData.length;
    }
}

@SuppressWarnings("unused")
class VehicleTypeFactory {
    private static final Map<String, VehicleType> types = new HashMap<>();

    public static VehicleType getVehicleType(String model, String manufacturer, Color color, int meshSizeBytes) {
        String key = (model + "|" + manufacturer + "|" + color.getRGB()).toUpperCase(Locale.ROOT);
        return types.computeIfAbsent(key, k -> new VehicleType(model, manufacturer, color, meshSizeBytes));
    }

    public static int getTypeCount() { return types.size(); }

    public static Collection<VehicleType> getAllTypes() { return types.values(); }
}

/* -------------------- Extrinsic vehicle instances -------------------- */
class Vehicle {
    public double x, y;       // position (map coords)
    public double speed;      // units per second
    public double direction;  // degrees (0-360) where 0 is to the right
    public double fuel;       // 0..100
    public final VehicleType type;
    public final int id;

    public Vehicle(int id, VehicleType type, double x, double y, double speed, double direction, double fuel) {
        this.id = id;
        this.type = type;
        this.x = x; this.y = y; this.speed = speed; this.direction = direction; this.fuel = fuel;
    }

    public void update(double deltaSeconds) {
        // move, according to a direction
        double rad = Math.toRadians(direction);
        x += Math.cos(rad) * speed * deltaSeconds;
        y += Math.sin(rad) * speed * deltaSeconds;

        // simple world wrap for demo
        if (x < 0) x += SimulatorPanel.WORLD_WIDTH;
        if (y < 0) y += SimulatorPanel.WORLD_HEIGHT;
        if (x > SimulatorPanel.WORLD_WIDTH) x -= SimulatorPanel.WORLD_WIDTH;
        if (y > SimulatorPanel.WORLD_HEIGHT) y -= SimulatorPanel.WORLD_HEIGHT;

        // consume fuel
        fuel -= speed * 0.01 * deltaSeconds;
        if (fuel < 0) fuel = 0;

        // small random steering to produce motion
        direction += (Math.random() - 0.5) * 10 * deltaSeconds;
    }
}

/* -------------------- GUI & Simulation -------------------- */
class SimulatorFrame extends JFrame {
    public SimulatorFrame() {
        setTitle("Urban Traffic Simulator — Flyweight Demo");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1100, 720);
        setLocationRelativeTo(null);

        setLayout(new BorderLayout());
        add(new TopHeader(), BorderLayout.NORTH);

        SimulatorPanel simPanel = new SimulatorPanel();
        add(simPanel, BorderLayout.CENTER);

        add(new ControlPanel(simPanel), BorderLayout.EAST);
    }
}

class TopHeader extends JPanel {
    public TopHeader() {
        setPreferredSize(new Dimension(100, 90));
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        int w = getWidth(), h = getHeight();
        GradientPaint gp = new GradientPaint(0, 0, new Color(20, 120, 80), w, h, new Color(80, 200, 160));
        g2.setPaint(gp);
        g2.fillRect(0, 0, w, h);
        g2.setColor(Color.white);
        g2.setFont(new Font("Poppins", Font.BOLD, 22));
        g2.drawString("Urban Traffic Simulator — Flyweight Pattern Demo", 18, 34);

        g2.setFont(new Font("Inter", Font.PLAIN, 12));
        g2.drawString("Illustrates how thousands of vehicle instances can share heavy geometry/texture data.", 18, 56);
    }
}

class ControlPanel extends JPanel {

    public ControlPanel(SimulatorPanel simPanel) {
        setLayout(new BorderLayout());
        setPreferredSize(new Dimension(300, 0));
        setBorder(new EmptyBorder(12,12,12,12));

        JPanel top = new JPanel();
        top.setLayout(new BoxLayout(top, BoxLayout.Y_AXIS));

        JLabel lbl = new JLabel("Simulation Controls");
        lbl.setFont(new Font("Poppins", Font.BOLD, 16));
        top.add(lbl);
        top.add(Box.createRigidArea(new Dimension(0,8)));

        JButton start = new JButton("Start");
        JButton stop = new JButton("Stop");
        JButton addMany = new JButton("Add 1000 Vehicles");
        JButton clear = new JButton("Clear Vehicles");

        start.addActionListener(e -> simPanel.start());
        stop.addActionListener(e -> simPanel.stop());
        addMany.addActionListener(e -> simPanel.addRandomVehicles(1000));
        clear.addActionListener(e -> simPanel.clearVehicles());

        top.add(start);
        top.add(Box.createRigidArea(new Dimension(0,6)));
        top.add(stop);
        top.add(Box.createRigidArea(new Dimension(0,6)));
        top.add(addMany);
        top.add(Box.createRigidArea(new Dimension(0,6)));
        top.add(clear);

        top.add(Box.createRigidArea(new Dimension(0,12)));

        // stat area
        JTextArea stats = simPanel.getStatsArea();
        stats.setEditable(false);
        stats.setFont(new Font("Monospaced", Font.PLAIN, 12));
        stats.setBackground(new Color(250,250,250));
        top.add(new JScrollPane(stats));

        add(top, BorderLayout.NORTH);
    }
}

class SimulatorPanel extends JPanel implements ActionListener {
    public static final int WORLD_WIDTH = 2000;
    public static final int WORLD_HEIGHT = 1200;

    private final java.util.List<Vehicle> vehicles = new ArrayList<>();
    private final Timer timer;
    private long lastTime;
    private int nextId = 1;

    // stats text area reference
    private final JTextArea statsArea = new JTextArea(10, 28);

    // simulation parameters
    private final int simulatedMeshSizePerType = 200_000; // bytes -> ~200 KB per vehicle type

    public SimulatorPanel() {
        setBackground(new Color(235, 245, 250));
        setPreferredSize(new Dimension(800, 600));
        timer = new Timer(30, this); // ~33 FPS

        // add some default vehicle types and vehicles
        addDefaultVehicles();
        lastTime = System.nanoTime();
    }

    public void start() { if (!timer.isRunning()) { lastTime = System.nanoTime(); timer.start(); } }
    public void stop() { if (timer.isRunning()) timer.stop(); }
    public void clearVehicles() { vehicles.clear(); VehicleTypeFactory.getAllTypes().clear(); /* impossible directly */ refreshStats(); }

    // expose stat area so a control panel can show it
    public JTextArea getStatsArea() { return statsArea; }

    private void addDefaultVehicles() {
        Random rnd = new Random(123);
        Color[] colors = new Color[]{Color.RED, Color.BLUE, Color.ORANGE, Color.MAGENTA, Color.DARK_GRAY};
        String[] models = new String[]{"Civic", "CityBus", "FreightX", "MotoV", "Compact"};
        String[] makers = new String[]{"NovaMotors", "CityMover", "HaulCo", "SwiftCycles", "MiniCorp"};

        // create an initial population (200 vehicles)
        for (int i = 0; i < 50; i++) {
            int t = rnd.nextInt(models.length);
            VehicleType vt = VehicleTypeFactory.getVehicleType(models[t], makers[t], colors[t], simulatedMeshSizePerType);
            Vehicle v = new Vehicle(nextId++, vt, rnd.nextDouble()*WORLD_WIDTH, rnd.nextDouble()*WORLD_HEIGHT, 20 + rnd.nextDouble()*60, rnd.nextDouble()*360, 50 + rnd.nextDouble()*50);
            vehicles.add(v);
        }
        refreshStats();
    }

    public void addRandomVehicles(int count) {
        Random rnd = new Random();
        Color[] colors = new Color[]{Color.RED, Color.BLUE, Color.ORANGE, Color.MAGENTA, Color.DARK_GRAY, Color.GREEN, Color.CYAN};
        String[] models = new String[]{"Civic", "CityBus", "FreightX", "MotoV", "Compact", "LorryZ", "MiniVan"};
        String[] makers = new String[]{"NovaMotors", "CityMover", "HaulCo", "SwiftCycles", "MiniCorp", "TransGlobal", "UrbanMove"};

        for (int i = 0; i < count; i++) {
            int t = rnd.nextInt(models.length);
            VehicleType vt = VehicleTypeFactory.getVehicleType(models[t], makers[t], colors[t], simulatedMeshSizePerType);
            Vehicle v = new Vehicle(nextId++, vt, rnd.nextDouble()*WORLD_WIDTH, rnd.nextDouble()*WORLD_HEIGHT, 15 + rnd.nextDouble()*80, rnd.nextDouble()*360, 30 + rnd.nextDouble()*70);
            vehicles.add(v);
        }
        refreshStats();
    }

    private void refreshStats() {
        SwingUtilities.invokeLater(() -> {
            int vehicleCount = vehicles.size();
            int types = VehicleTypeFactory.getAllTypes().size();
            long meshPerType = simulatedMeshSizePerType;
            long totalMeshIfSeparate = meshPerType * (long) vehicleCount;
            long totalMeshWithFlyweight = meshPerType * (long) types;
            long saved = Math.max(0, totalMeshIfSeparate - totalMeshWithFlyweight);

            String sb = String.format("Vehicles: %d\n", vehicleCount) +
                    String.format("Vehicle types (shared): %d\n", types) +
                    String.format("Simulated mesh per type: %d bytes (~%.2f KB)\n", meshPerType, meshPerType / 1024.0) +
                    String.format("If each vehicle stored its own mesh: %.2f MB\n", totalMeshIfSeparate / 1024.0 / 1024.0) +
                    String.format("With Flyweight (shared): %.2f MB\n", totalMeshWithFlyweight / 1024.0 / 1024.0) +
                    String.format("Estimated memory saved: %.2f MB\n", saved / 1024.0 / 1024.0) +
                    "\nLegend: colors show type grouping. Vehicles move and wrap around world bounds.\n";
            statsArea.setText(sb);
        });
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        int w = getWidth(), h = getHeight();

        // draw subtle grid for city roads
        g2.setColor(new Color(220, 235, 240));
        for (int x = 0; x < w; x += 40) g2.drawLine(x, 0, x, h);
        for (int y = 0; y < h; y += 40) g2.drawLine(0, y, w, y);

        // translate world coords to panel coords (simple scaling)
        double sx = (double) w / WORLD_WIDTH;
        double sy = (double) h / WORLD_HEIGHT;

        // draw vehicles
        for (Vehicle v : vehicles) {
            int px = (int) (v.x * sx);
            int py = (int) (v.y * sy);
            drawVehicle(g2, v, px, py);
        }
    }

    private void drawVehicle(Graphics2D g2, Vehicle v, int px, int py) {
        int w = 18; int h = 10; // visual size
        AffineTransform old = g2.getTransform();
        g2.translate(px, py);
        g2.rotate(Math.toRadians(v.direction));

        // body
        g2.setColor(v.type.color);
        g2.fillRoundRect(-w/2, -h/2, w, h, 4, 4);

        // windows highlight
        g2.setColor(new Color(255,255,255,140));
        g2.fillRect(-w/8, -h/4, w/4, h/2);

        // fuel indicator small rectangle on top
        int fuelW = (int) (w * (v.fuel/100.0));
        g2.setColor(new Color(0,0,0,100));
        g2.fillRect(-w/2, -h/2 - 4, w, 3);
        g2.setColor(new Color(255 - (int)(v.fuel*2.5), (int)(v.fuel*2.5), 0));
        g2.fillRect(-w/2, -h/2 - 4, fuelW, 3);

        g2.setTransform(old);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        long now = System.nanoTime();
        double delta = (now - lastTime) / 1_000_000_000.0;
        lastTime = now;

        for (Vehicle v : vehicles) {
            v.update(delta);
        }
        refreshStats();
        repaint();
    }
}