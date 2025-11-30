package com.example.saferelief;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Rect;
import android.util.AttributeSet;
import android.view.View;
import java.util.*;

public class GraphView extends View {

    public enum NodeType {
        REGULAR, SHELTER, HOSPITAL, USER, DANGER, DESTINATION
    }

    public static class Node {
        String name;
        float x, y;
        NodeType type;
        List<Edge> edges;

        public Node(String name, float x, float y, NodeType type) {
            this.name = name;
            this.x = x;
            this.y = y;
            this.type = type;
            this.edges = new ArrayList<>();
        }

        public void addEdge(Node destination, double weight) {
            edges.add(new Edge(destination, weight));
        }
    }

    public static class Edge {
        Node destination;
        double weight;

        public Edge(Node destination, double weight) {
            this.destination = destination;
            this.weight = weight;
        }
    }

    public static class PathResult {
        List<Node> path;
        double totalDistance;
        Node nearestShelter;
        double distanceToShelter;

        public PathResult(List<Node> path, double totalDistance,
                          Node nearestShelter, double distanceToShelter) {
            this.path = path;
            this.totalDistance = totalDistance;
            this.nearestShelter = nearestShelter;
            this.distanceToShelter = distanceToShelter;
        }
    }

    private List<Node> nodes;
    private Node userLocation;
    private Node destination;
    private Set<Node> dangerZones;
    private PathResult safePath;
    private Paint nodePaint, edgePaint, textPaint, pathPaint, labelPaint, bgPaint;

    public GraphView(Context context, AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    private void init() {
        nodes = new ArrayList<>();
        dangerZones = new HashSet<>();

        nodePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        nodePaint.setStyle(Paint.Style.FILL);

        edgePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        edgePaint.setColor(Color.rgb(180, 180, 180));
        edgePaint.setStrokeWidth(2);
        edgePaint.setAlpha(150);

        textPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        textPaint.setColor(Color.BLACK);
        textPaint.setTextSize(20);
        textPaint.setTextAlign(Paint.Align.CENTER);
        textPaint.setStyle(Paint.Style.FILL);

        labelPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        labelPaint.setColor(Color.DKGRAY);
        labelPaint.setTextSize(16);
        labelPaint.setTextAlign(Paint.Align.CENTER);

        bgPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        bgPaint.setStyle(Paint.Style.FILL);

        pathPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        pathPaint.setColor(Color.rgb(33, 150, 243));
        pathPaint.setStrokeWidth(10);
        pathPaint.setStyle(Paint.Style.STROKE);
    }

    public void setupBagerhatMap() {
        nodes.clear();

        // Better positioned nodes - no overlaps
        Node sadar = new Node("Sadar", 350, 200, NodeType.REGULAR);
        Node chitalmari = new Node("Chitalmari", 100, 350, NodeType.REGULAR);
        Node rupsa = new Node("Rupsa", 580, 320, NodeType.REGULAR);
        Node shelter1 = new Node("Shelter", 370, 360, NodeType.SHELTER);
        Node mollahat = new Node("Mollahat", 200, 520, NodeType.REGULAR);
        Node kachua = new Node("Kachua", 450, 520, NodeType.REGULAR);
        Node fakirhat = new Node("Fakirhat", 800, 420, NodeType.REGULAR);
        Node hospital1 = new Node("Hospital", 420, 680, NodeType.HOSPITAL);
        Node morrelganj = new Node("Morrelganj", 150, 780, NodeType.REGULAR);
        Node khola = new Node("Khola", 550, 780, NodeType.REGULAR);
        Node rampal = new Node("Rampal", 800, 680, NodeType.REGULAR);

        // Add edges with distances
        sadar.addEdge(chitalmari, 25);
        sadar.addEdge(rupsa, 22);
        sadar.addEdge(shelter1, 8);
        sadar.addEdge(mollahat, 20);

        chitalmari.addEdge(sadar, 25);
        chitalmari.addEdge(mollahat, 15);

        rupsa.addEdge(sadar, 22);
        rupsa.addEdge(kachua, 16);
        rupsa.addEdge(fakirhat, 20);

        shelter1.addEdge(sadar, 8);
        shelter1.addEdge(mollahat, 12);
        shelter1.addEdge(kachua, 10);

        mollahat.addEdge(chitalmari, 15);
        mollahat.addEdge(sadar, 20);
        mollahat.addEdge(shelter1, 12);
        mollahat.addEdge(morrelganj, 18);

        kachua.addEdge(rupsa, 16);
        kachua.addEdge(shelter1, 10);
        kachua.addEdge(fakirhat, 18);
        kachua.addEdge(khola, 17);
        kachua.addEdge(hospital1, 12);

        fakirhat.addEdge(rupsa, 20);
        fakirhat.addEdge(kachua, 18);
        fakirhat.addEdge(rampal, 14);

        hospital1.addEdge(kachua, 12);
        hospital1.addEdge(morrelganj, 22);
        hospital1.addEdge(khola, 10);

        morrelganj.addEdge(mollahat, 18);
        morrelganj.addEdge(hospital1, 22);
        morrelganj.addEdge(khola, 25);

        khola.addEdge(kachua, 17);
        khola.addEdge(hospital1, 10);
        khola.addEdge(morrelganj, 25);
        khola.addEdge(rampal, 19);

        rampal.addEdge(fakirhat, 14);
        rampal.addEdge(khola, 19);

        nodes.addAll(Arrays.asList(sadar, chitalmari, rupsa, shelter1, mollahat,
                kachua, fakirhat, hospital1, morrelganj, khola, rampal));
    }

    public void setUserLocation(String nodeName) {
        if (userLocation != null && userLocation.type == NodeType.USER) {
            userLocation.type = NodeType.REGULAR;
        }

        for (Node node : nodes) {
            if (node.name.equals(nodeName)) {
                userLocation = node;
                node.type = NodeType.USER;
                break;
            }
        }
        invalidate();
    }

    public void setDestination(String nodeName) {
        if (destination != null && destination.type == NodeType.DESTINATION) {
            destination.type = NodeType.REGULAR;
        }

        for (Node node : nodes) {
            if (node.name.equals(nodeName)) {
                destination = node;
                node.type = NodeType.DESTINATION;
                break;
            }
        }
        invalidate();
    }

    public void markDangerZone(String nodeName) {
        for (Node node : nodes) {
            if (node.name.equals(nodeName) && node != userLocation && node != destination) {
                node.type = NodeType.DANGER;
                dangerZones.add(node);
                break;
            }
        }
        invalidate();
    }

    public void clearDangerZones() {
        for (Node node : dangerZones) {
            if (node.type == NodeType.DANGER) {
                node.type = NodeType.REGULAR;
            }
        }
        dangerZones.clear();
        invalidate();
    }

    public PathResult findSafestPath(Node start, Node end) {
        if (start == null || end == null) return null;

        Map<Node, Double> distances = new HashMap<>();
        Map<Node, Node> previous = new HashMap<>();
        PriorityQueue<NodeDistance> queue = new PriorityQueue<>(
                Comparator.comparingDouble(nd -> nd.distance)
        );

        for (Node node : nodes) {
            distances.put(node, Double.MAX_VALUE);
        }
        distances.put(start, 0.0);
        queue.offer(new NodeDistance(start, 0.0));

        while (!queue.isEmpty()) {
            NodeDistance current = queue.poll();
            Node currentNode = current.node;

            if (currentNode == end) break;

            if (dangerZones.contains(currentNode) && currentNode != start) {
                continue;
            }

            for (Edge edge : currentNode.edges) {
                if (dangerZones.contains(edge.destination) && edge.destination != end) {
                    continue;
                }

                double newDist = distances.get(currentNode) + edge.weight;

                if (newDist < distances.get(edge.destination)) {
                    distances.put(edge.destination, newDist);
                    previous.put(edge.destination, currentNode);
                    queue.offer(new NodeDistance(edge.destination, newDist));
                }
            }
        }

        List<Node> path = new ArrayList<>();
        Node current = end;
        while (current != null) {
            path.add(0, current);
            current = previous.get(current);
        }

        if (path.isEmpty() || path.get(0) != start) {
            return null;
        }

        Node nearestShelter = findNearestShelter(start, distances);
        double distanceToShelter = nearestShelter != null ?
                distances.getOrDefault(nearestShelter, Double.MAX_VALUE) : 0;

        return new PathResult(path, distances.get(end), nearestShelter, distanceToShelter);
    }

    private Node findNearestShelter(Node start, Map<Node, Double> distances) {
        Node nearest = null;
        double minDist = Double.MAX_VALUE;

        for (Node node : nodes) {
            if (node.type == NodeType.SHELTER) {
                double dist = distances.getOrDefault(node, Double.MAX_VALUE);
                if (dist < minDist && !dangerZones.contains(node)) {
                    minDist = dist;
                    nearest = node;
                }
            }
        }
        return nearest;
    }

    public void calculateAndShowSafePath() {
        if (userLocation == null || destination == null) {
            safePath = null;
            return;
        }

        safePath = findSafestPath(userLocation, destination);
        invalidate();
    }

    public PathResult getSafePath() {
        return safePath;
    }

    public Node getUserLocation() {
        return userLocation;
    }

    public Node getDestination() {
        return destination;
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);

        Set<String> drawnEdges = new HashSet<>();

        // Draw edges with distance labels
        for (Node node : nodes) {
            for (Edge edge : node.edges) {
                String edgeKey = getEdgeKey(node, edge.destination);
                if (drawnEdges.contains(edgeKey)) continue;
                drawnEdges.add(edgeKey);

                boolean isInPath = isEdgeInPath(node, edge.destination);

                if (!isInPath) {
                    // Draw gray edge
                    canvas.drawLine(node.x, node.y, edge.destination.x, edge.destination.y, edgePaint);

                    // Draw small distance label
                    drawSmallDistanceLabel(canvas, node, edge.destination, edge.weight);
                }
            }
        }

        // Draw highlighted path
        if (safePath != null && safePath.path.size() > 1) {
            Path path = new Path();
            Node first = safePath.path.get(0);
            path.moveTo(first.x, first.y);

            for (int i = 1; i < safePath.path.size(); i++) {
                path.lineTo(safePath.path.get(i).x, safePath.path.get(i).y);
            }

            // Shadow
            Paint shadowPaint = new Paint(pathPaint);
            shadowPaint.setStrokeWidth(14);
            shadowPaint.setColor(Color.argb(80, 0, 0, 0));
            canvas.drawPath(path, shadowPaint);

            // Main path
            canvas.drawPath(path, pathPaint);

            // Draw larger distance labels on path
            for (int i = 0; i < safePath.path.size() - 1; i++) {
                Node n1 = safePath.path.get(i);
                Node n2 = safePath.path.get(i + 1);

                for (Edge e : n1.edges) {
                    if (e.destination == n2) {
                        drawLargeDistanceLabel(canvas, n1, n2, e.weight);
                        break;
                    }
                }
            }
        }

        // Draw nodes
        for (Node node : nodes) {
            float radius = 35;

            if (node.type == NodeType.USER || node.type == NodeType.DESTINATION) {
                radius = 42;
            }

            // Node color
            switch (node.type) {
                case SHELTER:
                    nodePaint.setColor(Color.rgb(0, 191, 255));
                    break;
                case HOSPITAL:
                    nodePaint.setColor(Color.rgb(255, 87, 34));
                    break;
                case USER:
                    nodePaint.setColor(Color.rgb(33, 150, 243));
                    break;
                case DESTINATION:
                    nodePaint.setColor(Color.rgb(76, 175, 80));
                    break;
                case DANGER:
                    nodePaint.setColor(Color.rgb(244, 67, 54));
                    break;
                default:
                    nodePaint.setColor(Color.rgb(158, 158, 158));
            }

            // White border
            Paint borderPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
            borderPaint.setColor(Color.WHITE);
            canvas.drawCircle(node.x, node.y, radius + 4, borderPaint);

            // Node
            canvas.drawCircle(node.x, node.y, radius, nodePaint);

            // Icon above node
            textPaint.setTextSize(32);
            if (node.type == NodeType.SHELTER) {
                canvas.drawText("🏠", node.x, node.y - radius - 8, textPaint);
            } else if (node.type == NodeType.HOSPITAL) {
                canvas.drawText("🏥", node.x, node.y - radius - 8, textPaint);
            } else if (node.type == NodeType.USER) {
                canvas.drawText("📍", node.x, node.y - radius - 8, textPaint);
            } else if (node.type == NodeType.DESTINATION) {
                canvas.drawText("🎯", node.x, node.y - radius - 8, textPaint);
            } else if (node.type == NodeType.DANGER) {
                canvas.drawText("⚠️", node.x, node.y - radius - 8, textPaint);
            }

            // Label below node
            drawNodeLabel(canvas, node, radius);
        }
    }

    private void drawNodeLabel(Canvas canvas, Node node, float radius) {
        textPaint.setTextSize(20);
        textPaint.setColor(Color.BLACK);
        textPaint.setFakeBoldText(true);

        Rect bounds = new Rect();
        textPaint.getTextBounds(node.name, 0, node.name.length(), bounds);

        float labelY = node.y + radius + 30;

        // White background
        bgPaint.setColor(Color.WHITE);
        bgPaint.setAlpha(245);
        canvas.drawRoundRect(
                node.x - bounds.width() / 2 - 8,
                labelY - bounds.height() - 4,
                node.x + bounds.width() / 2 + 8,
                labelY + 4,
                8, 8, bgPaint
        );

        // Text
        canvas.drawText(node.name, node.x, labelY, textPaint);
        textPaint.setFakeBoldText(false);
    }

    private void drawSmallDistanceLabel(Canvas canvas, Node n1, Node n2, double weight) {
        float midX = (n1.x + n2.x) / 2;
        float midY = (n1.y + n2.y) / 2;

        // Small white oval
        bgPaint.setColor(Color.WHITE);
        bgPaint.setAlpha(230);
        canvas.drawRoundRect(midX - 28, midY - 16, midX + 28, midY + 16, 12, 12, bgPaint);

        // Gray text
        labelPaint.setTextSize(15);
        labelPaint.setColor(Color.DKGRAY);
        labelPaint.setFakeBoldText(false);
        canvas.drawText(String.format("%.0f km", weight), midX, midY + 5, labelPaint);
    }

    private void drawLargeDistanceLabel(Canvas canvas, Node n1, Node n2, double weight) {
        float midX = (n1.x + n2.x) / 2;
        float midY = (n1.y + n2.y) / 2;

        // Large blue circle
        bgPaint.setColor(Color.rgb(33, 150, 243));
        bgPaint.setAlpha(255);
        canvas.drawCircle(midX, midY, 30, bgPaint);

        // White text
        labelPaint.setTextSize(18);
        labelPaint.setColor(Color.WHITE);
        labelPaint.setFakeBoldText(true);
        canvas.drawText(String.format("%.0f", weight), midX, midY + 6, labelPaint);
        labelPaint.setFakeBoldText(false);
    }

    private boolean isEdgeInPath(Node n1, Node n2) {
        if (safePath == null || safePath.path.size() < 2) return false;

        for (int i = 0; i < safePath.path.size() - 1; i++) {
            if ((safePath.path.get(i) == n1 && safePath.path.get(i + 1) == n2) ||
                    (safePath.path.get(i) == n2 && safePath.path.get(i + 1) == n1)) {
                return true;
            }
        }
        return false;
    }

    private String getEdgeKey(Node n1, Node n2) {
        int id1 = System.identityHashCode(n1);
        int id2 = System.identityHashCode(n2);
        return (id1 < id2) ? (id1 + "-" + id2) : (id2 + "-" + id1);
    }

    public List<Node> getNodes() {
        return nodes;
    }

    private static class NodeDistance {
        Node node;
        double distance;

        NodeDistance(Node node, double distance) {
            this.node = node;
            this.distance = distance;
        }
    }
}


