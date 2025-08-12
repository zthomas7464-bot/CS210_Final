import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.*;


//Make all the global variables that we need to use
public class CampusMapUI {
    private static CampusMap campusMap = new CampusMap();
    private static java.util.List<Student> studentList = new ArrayList<>(); //Stundent storage
    private static Stack<String> navigationStack = new Stack<>(); //Navigation for webpages
    private static Queue<String> advisingQueue = new LinkedList<>(); //Advising line
    private static Map<Integer, String> studentMap = new HashMap<>(); //Use forquick student lookup
    private static TreeSet<Student> studentTree = new TreeSet<>(); //Keep students sorted

    public static void main(String[] args) {
        //Get CampusMap all set up
        campusMap.addEdge("Love Library", "West Commons", 5);
        campusMap.addEdge("Love Library", "Arc", 10);
        campusMap.addEdge("West Commons", "Arc", 3);
        campusMap.addEdge("Arc", "Admin", 4);
        campusMap.addEdge("West Commons", "Admin", 6);

        //Setup main window for UI
        JFrame frame = new JFrame("SDSU Virtual Campus Portal"); //SDSU Branding
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(600, 500);
        frame.setLayout(new BorderLayout());


        //Bold red border with SDSU branding
        JLabel title = new JLabel("San Diego State University – Campus Services", JLabel.CENTER);
        title.setFont(new Font("Serif", Font.BOLD, 20));
        title.setForeground(Color.WHITE);
        title.setOpaque(true);
        title.setBackground(new Color(204, 0, 0)); // SDSU Red
        frame.add(title, BorderLayout.NORTH);

        //Make tabs for each option
        JTabbedPane tabbedPane = new JTabbedPane();

        //Setup UI for registration tab (3,2)
        JPanel registerPanel = new JPanel();
        registerPanel.setLayout(new GridLayout(3, 2, 10, 10));


        JTextField nameField = new JTextField();
        JTextField idField = new JTextField();
        JButton registerBtn = new JButton("Register");

        //Input name, ID, and have submittion button
        registerPanel.add(new JLabel("Name:"));
        registerPanel.add(nameField);
        registerPanel.add(new JLabel("Student ID:"));
        registerPanel.add(idField);
        registerPanel.add(new JLabel());
        registerPanel.add(registerBtn);

        //Absolute headache, hated every second of this
        registerBtn.addActionListener(e -> {
            String name = nameField.getText();
            String idStr = idField.getText();
            try {
                int id = Integer.parseInt(idStr);
                Student s = new Student(name, id);
                studentList.add(s);
                studentTree.add(s);
                studentMap.put(id, name);
                JOptionPane.showMessageDialog(frame, "Student registered!");
                nameField.setText("");
                idField.setText("");
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(frame, "Invalid ID.");
            }
        });

        //Create advising queue
        JPanel advisingPanel = new JPanel(new BorderLayout());
        JTextField queueField = new JTextField();
        JButton joinQueueBtn = new JButton("Join Advising Queue");
        JTextArea queueArea = new JTextArea(5, 30);
        queueArea.setEditable(false);

        advisingPanel.add(queueField, BorderLayout.NORTH);
        advisingPanel.add(joinQueueBtn, BorderLayout.CENTER);
        advisingPanel.add(new JScrollPane(queueArea), BorderLayout.SOUTH);

        //Add new names to queue and update text area
        joinQueueBtn.addActionListener(e -> {
            String name = queueField.getText();
            advisingQueue.add(name);
            queueField.setText("");
            queueArea.setText("Current Queue:\n" + String.join("\n", advisingQueue));
        });

        //Navigation and History
        //Simulate moving between the pages
        JPanel historyPanel = new JPanel(new BorderLayout());
        JTextField pageField = new JTextField();
        JButton goPageBtn = new JButton("Go to Page");
        JButton backBtn = new JButton("Go Back");
        JTextArea navArea = new JTextArea(5, 30);
        navArea.setEditable(false);

        JPanel navButtons = new JPanel();
        navButtons.add(goPageBtn);
        navButtons.add(backBtn);

        historyPanel.add(pageField, BorderLayout.NORTH);
        historyPanel.add(navButtons, BorderLayout.CENTER);
        historyPanel.add(new JScrollPane(navArea), BorderLayout.SOUTH);

        //Big pusher, add new page to top
        goPageBtn.addActionListener(e -> {
            String page = pageField.getText();
            navigationStack.push(page);
            navArea.setText("Now on: " + page);
        });

        //Pop when going back
        backBtn.addActionListener(e -> {
            if (!navigationStack.isEmpty()) {
                String prev = navigationStack.pop();
                String msg = "Went back from: " + prev + "\n";
                msg += navigationStack.isEmpty() ? "Home screen." : "Now on: " + navigationStack.peek();
                navArea.setText(msg);
            } else {
                navArea.setText("No history.");
            }
        });

        //View the students
        //UI for the tab
        JPanel studentPanel = new JPanel(new BorderLayout());
        JTextArea studentArea = new JTextArea();
        studentArea.setEditable(false);
        JButton viewBtn = new JButton("View All Students");

        studentPanel.add(new JScrollPane(studentArea), BorderLayout.CENTER);
        studentPanel.add(viewBtn, BorderLayout.SOUTH);

        //Loop through the tree and show all students in text area
        viewBtn.addActionListener(e -> {
            StringBuilder sb = new StringBuilder("Students by ID:\n");
            for (Student s : studentTree) sb.append(s).append("\n");
            studentArea.setText(sb.toString());
        });

        //Campus Navigation
        //Get starting location and crete button for pathfinding
        JPanel mapPanel = new JPanel(new BorderLayout());
        JTextField mapField = new JTextField();
        JButton mapBtn = new JButton("Show Paths");

        //IDK why I took so long to have all the available areas
        JTextArea locationList = new JTextArea();
        locationList.setEditable(false);
        locationList.setText("Available Locations:\n- Love Library\n- West Commons\n- Arc\n- Admin");

        JPanel mapInputPanel = new JPanel(new BorderLayout());
        mapInputPanel.add(new JLabel("Enter starting location:"), BorderLayout.NORTH);
        mapInputPanel.add(mapField, BorderLayout.CENTER);
        mapInputPanel.add(mapBtn, BorderLayout.EAST);

        mapPanel.add(mapInputPanel, BorderLayout.NORTH);
        mapPanel.add(new JScrollPane(locationList), BorderLayout.CENTER);

        //Dijkstra
        mapBtn.addActionListener(e -> {
            String start = mapField.getText();
            campusMap.dijkstra(start);
        });

        //Add all the tabs to UI
        tabbedPane.addTab("Register Student", registerPanel);
        tabbedPane.addTab("Advising", advisingPanel);
        tabbedPane.addTab("Navigation History", historyPanel);
        tabbedPane.addTab("View Students", studentPanel);
        tabbedPane.addTab("Campus Map", mapPanel);

        frame.add(tabbedPane, BorderLayout.CENTER);
        frame.setVisible(true);
    }

    static class CampusMap {
        //Graph with building as a node and paths as the edges
        Map<String, java.util.List<Edge>> adjList = new HashMap<>();

        //Create storage for destination and travel time
        static class Edge {
            String dest;
            int weight;
            Edge(String dest, int weight) {
                this.dest = dest;
                this.weight = weight;
            }
        }

        //Add undirected paths to the graph
        void addEdge(String src, String dest, int weight) {
            src = src.toLowerCase();
            dest = dest.toLowerCase();
            adjList.putIfAbsent(src, new ArrayList<>());
            adjList.get(src).add(new Edge(dest, weight));
            adjList.putIfAbsent(dest, new ArrayList<>());
            adjList.get(dest).add(new Edge(src, weight));
        }

        //Pathfinding system using dijkstra
        void dijkstra(String startRaw) {
            String start = startRaw.toLowerCase(); //Make it case independent
            if (!adjList.containsKey(start)) {
                JOptionPane.showMessageDialog(null, "Invalid starting location. Please try again.");
                return;
            }

            Map<String, Integer> dist = new HashMap<>(); //Store the shortest known time
            PriorityQueue<Map.Entry<String, Integer>> pq = new PriorityQueue<>(Map.Entry.comparingByValue());
            for (String node : adjList.keySet()) dist.put(node, Integer.MAX_VALUE);
            dist.put(start, 0);
            pq.offer(new AbstractMap.SimpleEntry<>(start, 0));

            while (!pq.isEmpty()) {
                //pull node with shortest known distance
                var curr = pq.poll();
                String u = curr.getKey();
                //loop thru every neighbor of the building
                for (Edge e : adjList.get(u)) {
                    int alt = dist.get(u) + e.weight;
                    if (alt < dist.get(e.dest)) { //update if we have a shorter path
                        dist.put(e.dest, alt);
                        pq.offer(new AbstractMap.SimpleEntry<>(e.dest, alt));
                    }
                }
            }

            //Show results
            StringBuilder sb = new StringBuilder("Shortest paths from " + capitalize(start) + ":\n");
            for (var entry : dist.entrySet()) {
                sb.append("To ").append(capitalize(entry.getKey())).append(": ").append(entry.getValue()).append(" min\n");
            }
            JOptionPane.showMessageDialog(null, sb.toString());
        }

        private String capitalize(String word) {
            if (word == null || word.isEmpty()) return word;
            return word.substring(0, 1).toUpperCase() + word.substring(1).toLowerCase();
        }
    }

    static class Student implements Comparable<Student> {
        //Store basic student info
        String name;
        int id;

        Student(String name, int id) {
            this.name = name;
            this.id = id;
        }

        //Make sure the students are sorted by ID
        public int compareTo(Student o) {
            return Integer.compare(this.id, o.id);
        }

        //Output
        public String toString() {
            return name + " (ID: " + id + ")";
        }
    }
}