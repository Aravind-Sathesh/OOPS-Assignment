### **Project: Digital Circuit Simulator**

**Objective:** To create a Swing-based GUI application for designing, simulating, and analyzing combinational digital logic circuits, strictly adhering to the provided marking scheme.

### **Phase 0: Foundation & Setup (The First Day)**

1.  **IDE Setup:**
    *   Use a modern Java IDE like IntelliJ IDEA, Eclipse, or Visual Studio Code with Java extensions.
    *   Create a new Java project. Select a recent Java version (JDK 11 or later).

2.  **Project Structure (MVC Pattern):**
    *   Create the following packages to keep your code organized:
        *   `com.simulator.main`: For the main application entry point.
        *   `com.simulator.model`: For all data classes (components, nodes, wires).
        *   `com.simulator.view`: For all Swing GUI classes (frames, panels, canvases).
        *   `com.simulator.controller`: For the main logic manager (`CircuitManager`).

3.  **Initial Files:**
    *   `App.java` (in `main`): The main class with the `public static void main(String[] args)` method.
    *   `MainFrame.java` (in `view`): The main `JFrame` for the application.

4.  **Set a Modern Look and Feel**

---

### **Phase 1: The Data Model (The Brains of the Circuit)**

Create the core classes that represent the circuit's data. **Do not write any GUI code yet.**

1.  **`NodeType.java` (Enum):**
    *   An `enum` with two values: `INPUT`, `OUTPUT`.

2.  **`Node.java` (Implements `Serializable`):**
    *   **Attributes:**
        *   `final int id`: A unique integer ID for every node in the circuit.
        *   `Component parentComponent`: A reference to the component it belongs to.
        *   `NodeType type`: INPUT or OUTPUT.
        *   `boolean value`: The current logical state (true for HIGH/VCC, false for LOW/Ground).
        *   `Wire connectedWire`: A reference to the wire connected to this node (null if unconnected). Crucial for simulation.

3.  **`Wire.java` (Implements `Serializable`):**
    *   **Attributes:**
        *   `Node sourceNode`: The output node where the wire starts.
        *   `Node destNode`: The input node where the wire ends.

4.  **`Component.java` (Abstract Class, Implements `Serializable`):**
    *   **Attributes:**
        *   `int id`: A unique ID for the component.
        *   `int x`, `int y`: Top-left coordinates for drawing on the canvas.
        *   `List<Node> inputNodes`, `List<Node> outputNodes`.
    *   **Abstract Methods:**
        *   `void draw(Graphics2D g)`: Logic for how to render this component.
        *   `void evaluate()`: Logic for calculating the component's state.

5.  **Concrete Component Classes (in `model` package):**
    *   **`LogicGate.java` (Abstract, extends `Component`):** Base for all gates.
    *   **`AndGate.java`, `OrGate.java`, `NotGate.java`, `XorGate.java` (Extend `LogicGate`):** In the constructor of each, create the appropriate number of input and output `Node` objects and add them to the lists.
    *   **`Switch.java` (Extends `Component`):** Add a `boolean isOn` attribute. Its output node's value will be determined by this state.
    *   **`LED.java` (Extends `Component`):** Add a `boolean isLit` attribute. Its state will be determined by its single input node.

---

### **Phase 2: The View (The Visual Interface)**

Now, build the GUI that will display the model.

1.  **`MainFrame.java`:**
    *   Set it up with a `BorderLayout`.
    *   Create a `JMenuBar` with "File" (Save, Load) and "Circuit" (Simulate, Truth Table) menus.
    *   Create instances of your custom panels and add them to the frame.

2.  **`ComponentPalette.java` (extends `JPanel`):**
    *   Place this in the `WEST` region of `MainFrame`.
    *   Add `JButton`s for "AND", "OR", "Switch", "LED", etc. Use icons for a professional look.

3.  **`StatusBar.java` (extends `JLabel`):**
    *   Place this in the `SOUTH` region of `MainFrame`.
    *   Use it to display helpful messages to the user.

4.  **`CircuitCanvas.java` (extends `JPanel`):**
    *   This is the most important view component. Place it in the `CENTER`.
    *   Override its `paintComponent(Graphics g)` method.
    *   **Inside `paintComponent`:**
        *   Cast `Graphics` to `Graphics2D` to use advanced features.
        *   Enable anti-aliasing for smooth lines: `g2d.setRenderingHint(...)`.
        *   Iterate through the list of wires from the `CircuitManager` and draw them.
        *   Iterate through the list of components from the `CircuitManager` and call `component.draw(g2d)`.

5.  **Implement Drawing Logic:**
    *   In each concrete component's `draw` method, draw its shape (e.g., `g2d.drawRect(...)`).
    *   Then, call the `draw` method for each of its `Node`s.
    *   In the `Node`'s `draw` method, draw a small circle and use `g2d.drawString()` to render its unique `id` number next to it. This is **critical** for the "number based scheme" requirement.

---

### **Phase 3: The Controller (Making it Interactive)**

This phase connects the Model and the View.

1.  **`CircuitManager.java`:**
    *   **Attributes:**
        *   `List<Component> components`, `List<Wire> wires`.
        *   `HashMap<Integer, Node> nodeRegistry`: The global lookup for all nodes.
        *   `static int nextNodeId = 1`, `static int nextComponentId = 1`: Counters for unique IDs.
    *   **Methods:**
        *   `addComponent(String type, int x, int y)`: Creates a new component, gives it a unique ID, registers all its nodes, and adds it to the list.
        *   `addWire(int sourceNodeId, int destNodeId)`: The core of the number-based connection.
        *   `simulate()`: The simulation engine.

2.  **Adding Components:**
    *   Add `ActionListener`s to the buttons in `ComponentPalette`.
    *   When a button is clicked, set a "current mode" (e.g., `placing_and_gate`).
    *   Add a `MouseListener` to `CircuitCanvas`. On `mouseClicked`, if in a "placing" mode, call `circuitManager.addComponent(...)` at the mouse coordinates, then `repaint()`.

3.  **Wiring Components (Number-Based Scheme):**
    *   Create a "Connect" button or menu item.
    *   When clicked, show a `JDialog` or `JOptionPane` with two text fields: "Source Node ID" and "Destination Node ID".
    *   When the user confirms, parse the IDs and call `circuitManager.addWire(sourceId, destId)`.
    *   **Inside `addWire`**, perform the **Short Circuit Check**:
        *   Use the `nodeRegistry` to find the `Node` objects.
        *   Verify the source is an `OUTPUT` and the destination is an `INPUT`.
        *   Verify the destination node is not already connected.
        *   If any check fails, throw an exception and show an error message to the user.
        *   If successful, create the `Wire` object, add it to the list, and `repaint()`.

---

### **Phase 4: Simulation (Bringing it to Life)**

1.  **Implement Open Connection Logic:**
    *   **`Node.getValue()`:** In this method, if the node is an `INPUT` and its `connectedWire` is `null`, it should return `true` (VCC). Otherwise, it should return the value of the wire's source node.
    *   **`LED.evaluate()`:** This is the special case. It checks its input node. If the node's wire is `null`, it sets `isLit` to `false` (Ground).

2.  **Implement Simulation Propagation:**
    *   In `CircuitManager.simulate()`:
        *   Use a `Queue<Component>` to manage updates.
        *   Initially, add all `Switch` components to the queue.
        *   **Loop:** While the queue is not empty:
            1.  Dequeue a component.
            2.  Call its `evaluate()` method.
            3.  Check if its output value(s) changed as a result.
            4.  If they did, find all components connected to this component's output nodes and add them to the queue (if they aren't already queued).
        *   After the loop finishes, call `canvas.repaint()`.

3.  **Interactive Switches and LEDs:**
    *   In the `CircuitCanvas` `MouseListener`, if the user clicks on a `Switch`, toggle its `isOn` state and then immediately call `circuitManager.simulate()`.
    *   In the `LED.draw()` method, check the `isLit` flag. If true, draw it with a bright color; if false, draw it with a dark color. The `repaint()` from the simulation will automatically update its appearance.

---

### **Phase 5: Core Features (Meeting Final Requirements)**

1.  **Save & Load:**
    *   Ensure all model classes (`Component` and its subclasses, `Node`, `Wire`) implement `java.io.Serializable`.
    *   **Save:** Use a `JFileChooser` to get a file path. Use `ObjectOutputStream` to serialize the `components` and `wires` lists from the `CircuitManager` to a file.
    *   **Load:** Use a `JFileChooser`. Use `ObjectInputStream` to deserialize the lists. After loading, you **must** clear and rebuild the `nodeRegistry` HashMap by iterating through the newly loaded components and their nodes. Finally, call `repaint()`.

2.  **Truth Table Generation:**
    *   Add a "Generate Truth Table" menu item.
    *   When clicked:
        1.  Get a list of all `Switch` components (inputs) and `LED` components (outputs).
        2.  Calculate the number of rows: `2 ^ numberOfSwitches`.
        3.  Loop from `i = 0` to `rows - 1`.
        4.  For each row `i`, use bitwise logic to set the state of each switch. The k-th switch's state corresponds to the k-th bit of `i`. `(i >> k) & 1 == 1` means the switch is ON.
        5.  After setting all switch states for the row, call `circuitManager.simulate()`.
        6.  Record the `isLit` state of all LEDs.
        7.  Create a `JTable` (inside a `JScrollPane`) in a new `JFrame` and populate it with the input combinations and their resulting output states.

---

### **Project Timeline & Checklist**

*   **Week 1: Foundation & Model.**
    *   [ ] Project setup, packages, and main files.
    *   [ ] Implement all model classes: `Node`, `Wire`, `Component`, and all concrete gates/IO.
*   **Week 2: The View & Rendering.**
    *   [ ] Build the `MainFrame` and all its panels (`Palette`, `Canvas`, `StatusBar`).
    *   [ ] Implement the `draw()` methods for all components and nodes.
    *   [ ] Ensure components and their node IDs are visible on the canvas.
*   **Week 3: Interaction & Validation.**
    *   [ ] Implement adding components to the canvas via palette clicks.
    *   [ ] Implement the number-based wiring dialog.
    *   [ ] Implement the short-circuit validation logic in `CircuitManager`.
*   **Week 4: Simulation & Final Requirements.**
    *   [ ] Implement the simulation propagation algorithm.
    *   [ ] Make Switches interactive and ensure LEDs update their color.
    *   [ ] Implement the Save/Load functionality.
    *   [ ] Implement the Truth Table generation.
*   **Post-Mid-Sem: Polish & Refinement.**
    *   [ ] Clean up the UI. Add icons.
    *   [ ] Implement bonus features like component deletion or drag-and-move.
    *   [ ] Add comprehensive comments and prepare documentation (Class Diagrams, etc.).
