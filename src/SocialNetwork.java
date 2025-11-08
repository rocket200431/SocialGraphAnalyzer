import java.util.*;

// Person class
class Person {
    private String id;
    private String name;
    private Set<String> friends;

    public Person(String id, String name) {
        this.id = id;
        this.name = name;
        this.friends = new HashSet<>();
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public Set<String> getFriends() { return friends; }

    public void addFriend(String friendId) {
        friends.add(friendId);
    }

    public void removeFriend(String friendId) {
        friends.remove(friendId);
    }

    @Override
    public String toString() {
        return name + " (" + id + ")";
    }
}

// Main Social Network class
public class SocialNetwork {
    private Map<String, Person> people;
    private Map<String, Set<String>> adjacencyList;

    public SocialNetwork() {
        people = new HashMap<>();
        adjacencyList = new HashMap<>();
    }

    // Add a person to the network
    public void addPerson(String id, String name) {
        if (!people.containsKey(id)) {
            people.put(id, new Person(id, name));
            adjacencyList.put(id, new HashSet<>());
            System.out.println("-> Added: " + name + " (" + id + ")");
        } else {
            System.out.println("-> Person with ID " + id + " already exists!");
        }
    }

    // Add bidirectional friendship
    public void addFriendship(String id1, String id2) {
        if (!people.containsKey(id1) || !people.containsKey(id2)) {
            System.out.println("-> One or both people don't exist!");
            return;
        }
        if (id1.equals(id2)) {
            System.out.println("-> Cannot add self as friend!");
            return;
        }

        adjacencyList.get(id1).add(id2);
        adjacencyList.get(id2).add(id1);
        people.get(id1).addFriend(id2);
        people.get(id2).addFriend(id1);
        
        System.out.println(" ->Friendship added between " + 
            people.get(id1).getName() + " and " + people.get(id2).getName());
    }

    // Remove friendship
    public void removeFriendship(String id1, String id2) {
        if (!people.containsKey(id1) || !people.containsKey(id2)) {
            System.out.println("-> One or both people don't exist!");
            return;
        }

        adjacencyList.get(id1).remove(id2);
        adjacencyList.get(id2).remove(id1);
        people.get(id1).removeFriend(id2);
        people.get(id2).removeFriend(id1);
        
        System.out.println("-> Friendship removed");
    }

    // Find shortest path between two people using BFS
    public List<String> shortestPath(String startId, String endId) {
        if (!people.containsKey(startId) || !people.containsKey(endId)) {
            return null;
        }

        Queue<String> queue = new LinkedList<>();
        Map<String, String> parent = new HashMap<>();
        Set<String> visited = new HashSet<>();

        queue.offer(startId);
        visited.add(startId);
        parent.put(startId, null);

        while (!queue.isEmpty()) {
            String current = queue.poll();

            if (current.equals(endId)) {
                // Reconstruct path
                List<String> path = new ArrayList<>();
                String node = endId;
                while (node != null) {
                    path.add(0, node);
                    node = parent.get(node);
                }
                return path;
            }

            for (String neighbor : adjacencyList.get(current)) {
                if (!visited.contains(neighbor)) {
                    visited.add(neighbor);
                    parent.put(neighbor, current);
                    queue.offer(neighbor);
                }
            }
        }

        return null; // No path found
    }

    // Find mutual friends
    public Set<String> mutualFriends(String id1, String id2) {
        if (!people.containsKey(id1) || !people.containsKey(id2)) {
            return new HashSet<>();
        }

        Set<String> friends1 = adjacencyList.get(id1);
        Set<String> friends2 = adjacencyList.get(id2);
        Set<String> mutual = new HashSet<>(friends1);
        mutual.retainAll(friends2);

        return mutual;
    }

    // Suggest friends (friends of friends who aren't already friends)
    public List<String> suggestFriends(String id) {
        if (!people.containsKey(id)) {
            return new ArrayList<>();
        }

        Map<String, Integer> suggestions = new HashMap<>();
        Set<String> currentFriends = adjacencyList.get(id);

        // Check friends of friends
        for (String friendId : currentFriends) {
            for (String fof : adjacencyList.get(friendId)) {
                // Don't suggest self or current friends
                if (!fof.equals(id) && !currentFriends.contains(fof)) {
                    suggestions.put(fof, suggestions.getOrDefault(fof, 0) + 1);
                }
            }
        }

        // Sort by number of mutual connections
        List<String> result = new ArrayList<>(suggestions.keySet());
        result.sort((a, b) -> suggestions.get(b) - suggestions.get(a));

        return result;
    }

    // Find all connected components using DFS
    public List<Set<String>> findCommunities() {
        List<Set<String>> communities = new ArrayList<>();
        Set<String> visited = new HashSet<>();

        for (String personId : people.keySet()) {
            if (!visited.contains(personId)) {
                Set<String> community = new HashSet<>();
                dfs(personId, visited, community);
                communities.add(community);
            }
        }

        return communities;
    }

    // DFS helper for finding communities
    private void dfs(String personId, Set<String> visited, Set<String> community) {
        visited.add(personId);
        community.add(personId);

        for (String friendId : adjacencyList.get(personId)) {
            if (!visited.contains(friendId)) {
                dfs(friendId, visited, community);
            }
        }
    }

    // Get degree centrality (number of friends)
    public Map<String, Integer> getDegreeCentrality() {
        Map<String, Integer> centrality = new HashMap<>();
        for (Map.Entry<String, Set<String>> entry : adjacencyList.entrySet()) {
            centrality.put(entry.getKey(), entry.getValue().size());
        }
        return centrality;
    }

    // Find most connected person
    public String findMostConnected() {
        String mostConnected = null;
        int maxConnections = -1;

        for (Map.Entry<String, Set<String>> entry : adjacencyList.entrySet()) {
            int connections = entry.getValue().size();
            if (connections > maxConnections) {
                maxConnections = connections;
                mostConnected = entry.getKey();
            }
        }

        return mostConnected;
    }

    // Display network statistics
    public void displayStats() {
        System.out.println("\n=== Network Statistics ===");
        System.out.println("Total People: " + people.size());
        
        int totalConnections = 0;
        for (Set<String> friends : adjacencyList.values()) {
            totalConnections += friends.size();
        }
        System.out.println("Total Friendships: " + (totalConnections / 2));
        
        double avgConnections = people.isEmpty() ? 0 : 
            (double) totalConnections / people.size();
        System.out.printf("Average Connections: %.2f\n", avgConnections);

        List<Set<String>> communities = findCommunities();
        System.out.println("Number of Communities: " + communities.size());

        String mostConnected = findMostConnected();
        if (mostConnected != null) {
            Person person = people.get(mostConnected);
            System.out.println("Most Connected: " + person.getName() + 
                " with " + adjacencyList.get(mostConnected).size() + " friends");
        }
    }

    // Display person's profile
    public void displayProfile(String id) {
        if (!people.containsKey(id)) {
            System.out.println("-> Person not found!");
            return;
        }

        Person person = people.get(id);
        System.out.println("\n=== Profile: " + person.getName() + " ===");
        System.out.println("ID: " + person.getId());
        System.out.println("Number of Friends: " + adjacencyList.get(id).size());
        
        System.out.println("\nFriends:");
        for (String friendId : adjacencyList.get(id)) {
            System.out.println("  - " + people.get(friendId).getName());
        }
    }

    // Display all people
    public void displayAllPeople() {
        System.out.println("\n=== All People in Network ===");
        if (people.isEmpty()) {
            System.out.println("Network is empty!");
            return;
        }
        
        for (Person person : people.values()) {
            System.out.println(person.getId() + ": " + person.getName() + 
                " (" + adjacencyList.get(person.getId()).size() + " friends)");
        }
    }

    // Main method with interactive menu
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        SocialNetwork network = new SocialNetwork();

        // Add sample data
        System.out.println("=== Social Network Analyzer ===");
        System.out.println("\nLoading sample data...");
        
        network.addPerson("1", "Alice");
        network.addPerson("2", "Bob");
        network.addPerson("3", "Charlie");
        network.addPerson("4", "Diana");
        network.addPerson("5", "Eve");
        network.addPerson("6", "Frank");
        network.addPerson("7", "Grace");

        network.addFriendship("1", "2");
        network.addFriendship("1", "3");
        network.addFriendship("2", "3");
        network.addFriendship("2", "4");
        network.addFriendship("3", "5");
        network.addFriendship("4", "5");
        network.addFriendship("6", "7");

        while (true) {
            System.out.println("\n=== Menu ===");
            System.out.println("1. Add person");
            System.out.println("2. Add friendship");
            System.out.println("3. Find shortest path");
            System.out.println("4. Find mutual friends");
            System.out.println("5. Suggest friends");
            System.out.println("6. View profile");
            System.out.println("7. View all people");
            System.out.println("8. Find communities");
            System.out.println("9. Network statistics");
            System.out.println("10. Exit");
            System.out.print("\nChoose option: ");

            int choice = scanner.nextInt();
            scanner.nextLine(); // Consume newline

            switch (choice) {
                case 1:
                    System.out.print("Enter ID: ");
                    String id = scanner.nextLine();
                    System.out.print("Enter name: ");
                    String name = scanner.nextLine();
                    network.addPerson(id, name);
                    break;

                case 2:
                    System.out.print("Enter first person ID: ");
                    String id1 = scanner.nextLine();
                    System.out.print("Enter second person ID: ");
                    String id2 = scanner.nextLine();
                    network.addFriendship(id1, id2);
                    break;

                case 3:
                    System.out.print("Enter start person ID: ");
                    String startId = scanner.nextLine();
                    System.out.print("Enter end person ID: ");
                    String endId = scanner.nextLine();
                    
                    List<String> path = network.shortestPath(startId, endId);
                    if (path != null) {
                        System.out.println("\nShortest path (length " + (path.size() - 1) + "):");
                        for (int i = 0; i < path.size(); i++) {
                            System.out.print(network.people.get(path.get(i)).getName());
                            if (i < path.size() - 1) System.out.print(" -> ");
                        }
                        System.out.println();
                    } else {
                        System.out.println("No path found!");
                    }
                    break;

                case 4:
                    System.out.print("Enter first person ID: ");
                    id1 = scanner.nextLine();
                    System.out.print("Enter second person ID: ");
                    id2 = scanner.nextLine();
                    
                    Set<String> mutual = network.mutualFriends(id1, id2);
                    System.out.println("\nMutual friends (" + mutual.size() + "):");
                    for (String mutualId : mutual) {
                        System.out.println("  - " + network.people.get(mutualId).getName());
                    }
                    break;

                case 5:
                    System.out.print("Enter person ID: ");
                    String personId = scanner.nextLine();
                    
                    List<String> suggestions = network.suggestFriends(personId);
                    System.out.println("\nFriend suggestions:");
                    if (suggestions.isEmpty()) {
                        System.out.println("No suggestions available!");
                    } else {
                        for (int i = 0; i < Math.min(5, suggestions.size()); i++) {
                            System.out.println("  " + (i + 1) + ". " + 
                                network.people.get(suggestions.get(i)).getName());
                        }
                    }
                    break;

                case 6:
                    System.out.print("Enter person ID: ");
                    personId = scanner.nextLine();
                    network.displayProfile(personId);
                    break;

                case 7:
                    network.displayAllPeople();
                    break;

                case 8:
                    List<Set<String>> communities = network.findCommunities();
                    System.out.println("\n=== Communities Found: " + communities.size() + " ===");
                    for (int i = 0; i < communities.size(); i++) {
                        System.out.println("\nCommunity " + (i + 1) + " (" + 
                            communities.get(i).size() + " members):");
                        for (String memberId : communities.get(i)) {
                            System.out.println("  - " + network.people.get(memberId).getName());
                        }
                    }
                    break;

                case 9:
                    network.displayStats();
                    break;

                case 10:
                    System.out.println("\nThank you for using Social Network Analyzer!");
                    scanner.close();
                    return;

                default:
                    System.out.println("Invalid option!");
            }
        }
    }
}

/*
TIME COMPLEXITY ANALYSIS:
- Add person: O(1)
- Add friendship: O(1)
- Shortest path (BFS): O(V + E) where V = people, E = friendships
- Mutual friends: O(min(F1, F2)) where F = friend count
- Suggest friends: O(F * F) where F = average friends per person
- Find communities (DFS): O(V + E)
- Degree centrality: O(V)

SPACE COMPLEXITY:
- Adjacency list: O(V + E)
- BFS/DFS: O(V) for visited set and queue/stack
- Overall: O(V + E)

DATA STRUCTURES USED:
1. HashMap - O(1) person lookup, adjacency list
2. HashSet - O(1) friend existence check
3. Queue - BFS traversal for shortest path
4. Graph (Adjacency List) - network representation
5. DFS - community detection (connected components)

GRAPH ALGORITHMS:
1. BFS - Shortest path between people
2. DFS - Community detection (connected components)
3. Intersection - Mutual friends
4. Union-Find concept - Friend suggestions

HOW TO RUN:
1. Save as SocialNetwork.java
2. Compile: javac SocialNetwork.java
3. Run: java SocialNetwork
*/


