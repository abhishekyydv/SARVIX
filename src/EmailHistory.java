import java.nio.file.*;
import java.util.*;
import org.json.JSONArray;

public class EmailHistory {

    private static final String FILE =
            "email_history.json";

    public static List<String> loadEmails()
    {
        try
        {
            String json =
                    new String(
                            Files.readAllBytes(
                                    Paths.get(FILE)));

            JSONArray arr =
                    new JSONArray(json);

            List<String> emails =
                    new ArrayList<>();

            for(int i=0;i<arr.length();i++)
            {
                emails.add(
                        arr.getString(i));
            }

            return emails;
        }
        catch(Exception e)
        {
            return new ArrayList<>();
        }
    }

    public static void saveEmail(
            String email)
    {
        List<String> emails =
                loadEmails();

        if(!emails.contains(email))
        {
            emails.add(email);
        }

        JSONArray arr =
                new JSONArray(emails);

        try
        {
            Files.write(
                    Paths.get(FILE),
                    arr.toString(2)
                            .getBytes());
        }
        catch(Exception e)
        {
            e.printStackTrace();
        }
    }
}