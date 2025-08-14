import java.io.*;
import java.nio.file.*;
import java.util.*;
import org.json.JSONArray;
import org.json.JSONObject;

public class ProjectManager {
    private static final String PROJECT_LIST_FILE = "projects.json";
    private static final String PROJECT_DIR = "projects";

    // Save only project name in the main list
    public static void saveProject(String name) {
        List<String> existing = getProjects();
        if (!existing.contains(name)) {
            existing.add(name);
            writeProjects(existing);
        }
    }

    // Return list of saved project names
    public static List<String> getProjects() {
        try {
            String json = new String(Files.readAllBytes(Paths.get(PROJECT_LIST_FILE)));
            JSONArray arr = new JSONArray(json);
            List<String> list = new ArrayList<>();
            for (int i = 0; i < arr.length(); i++) {
                list.add(arr.getString(i));
            }
            return list;
        } catch (Exception e) {
            return new ArrayList<>();
        }
    }

    // Save full project JSON to a file
public static void saveProjectToFile(String projectName, JSONObject data) {
    try {
        // Add to list
        saveProject(projectName);

        // Ensure folder exists
        File dir = new File("projects");
        if (!dir.exists()) dir.mkdir();

        // Save project structure
        FileWriter writer = new FileWriter("projects/" + projectName + ".json");
        writer.write(data.toString(2));
        writer.close();
    } catch (IOException e) {
        e.printStackTrace();
    }
}

public static void deleteProject(String name) {
    // Remove from projects.json
    List<String> existing = getProjects();
    existing.remove(name);
    writeProjects(existing);

    // Delete the actual .json file
    File file = new File("projects/" + name + ".json");
    if (file.exists()) file.delete();
}


    // Read project file into JSON
    public static JSONObject loadProject(String projectName) {
        try {
            String path = PROJECT_DIR + "/" + projectName + ".json";
            String content = new String(Files.readAllBytes(Paths.get(path)));
            return new JSONObject(content);
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    private static void writeProjects(List<String> list) {
        JSONArray arr = new JSONArray(list);
        try {
            Files.write(Paths.get(PROJECT_LIST_FILE), arr.toString().getBytes());
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
