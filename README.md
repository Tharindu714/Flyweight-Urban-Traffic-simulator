# 🚦 Flyweight Urban Traffic Simulator

<img width="1366" height="728" alt="image" src="https://github.com/user-attachments/assets/9c553219-81dc-49ca-abbe-13f2cb93b6bd" />


**Flyweight-Urban-Traffic-Simulator** — a colourful, real-time 2D/3D-style demo (single-file Java Swing) that demonstrates the **Flyweight Design Pattern** to efficiently simulate thousands of vehicles without duplicating heavy geometry/texture data.

---

## ✨ Highlights

* ✅ **Memory-efficient**: heavy intrinsic data (mesh/texture) is shared as `VehicleType` flyweights.
* 🚗 **Thousands of moving vehicles** with small per-instance extrinsic state (position, speed, direction, fuel).
* 🎨 **Colourful, attractive GUI** with gradient header, city-grid background and live stats.
* 🧮 **Estimated memory savings** displayed in real-time based on simulated mesh size per type.
* 🛠️ Single-file demo: `UrbanTrafficSimulator_Flyweight.java` — easy to run and extend.

---

## 🔧 Build & Run

1. Clone the repo:

```bash
git clone https://github.com/Tharindu714/Flyweight-Urban-Traffic-simulator.git
cd Flyweight-Urban-Traffic-simulator
```

2. Compile & run:

```bash
javac UrbanTrafficSimulator_Flyweight.java
java UrbanTrafficSimulator_Flyweight
```

> The app opens a colourful window where you can `Start`, `Stop`, `Add 1000 Vehicles` and `Clear Vehicles`.

---

## 🧩 Design (Flyweight Pattern)

**Intrinsic state (shared by many vehicles)** — stored once per `VehicleType`:

* model name
* manufacturer
* color option
* simulated heavy mesh/texture (large `byte[]` in demo)

**Extrinsic state (unique per vehicle instance)** — stored in `Vehicle`:

* x, y coordinates
* speed
* direction
* fuel level

**VehicleTypeFactory** returns shared `VehicleType` instances keyed by (model, manufacturer, color). This avoids duplicating heavy resources and dramatically reduces memory usage.

---

## 🧠 Why Flyweight fits the problem

* Thousands of vehicles share the same model + texture → **high duplication** if stored per-instance.
* Flyweight centralizes large resources and each vehicle only keeps a reference + its small, changing state.
* Result: much lower memory footprint and better rendering performance.

---

## 📐 UML (PlantUML)

### Class Diagram

<p align="center">
  <img width="800" alt="image" src="https://github.com/user-attachments/assets/8a2df22a-42bc-49ed-815c-a142f7b83637" />
</p> 


### Sequence Diagram (render & update)

<p align="center">
<img width="763" height="368" alt="image" src="https://github.com/user-attachments/assets/1a8535d5-be2b-48cb-acfe-6cd8a50524d8" />
</p> 

---

## 📸 Uploads / Screenshots

* **Question screenshot** (upload here):
  
<p align="center">
<img width="854" height="479" alt="image" src="https://github.com/user-attachments/assets/ff808c24-2cb2-4dd1-b200-0c84dcf68953" />
</p> 

---

## 🧪 Example usage & behavior

* Click **Add 1000 Vehicles** to populate the world and watch the stats update — notice how the number of unique `VehicleType` objects remains small while vehicle count grows.
* Stats show simulated memory if each vehicle had its own mesh vs. memory with shared flyweights (estimated MB saved).

---

## 🛠️ Extending the demo

* Add real 3D meshes/textures and a rendering engine (JOGL, LWJGL) while still keeping `VehicleType` as the shared resource.
* Add road networks, traffic lights, pathfinding and lane logic — keep visual resources in flyweights.

---

## 📝 License

MIT — free to reuse and modify.

---

Developed By Tharindu Chanaka 
