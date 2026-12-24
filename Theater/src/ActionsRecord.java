import java.io.FileWriter;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.time.LocalDateTime;


public class ActionsRecord {
    private int actionId;
    private String actionUser;
    private String actionTaken;
    private String actionDate;

    public ActionsRecord(int actionId, String actionUser, String actionTaken, String actionDate) {
        this.actionId = actionId;
        this.actionUser = actionUser;
        this.actionTaken = actionTaken;
        this.actionDate = actionDate;
    }

    public ActionsRecord(String actionUser, String actionTaken, String actionDate) {
        this.actionUser = actionUser;
        this.actionTaken = actionTaken;
        this.actionDate = actionDate;
    }

    public int getActionId() {
        return actionId;
    }

    public String getActionUser() {
        return actionUser;
    }

    public String getActionTaken() {
        return actionTaken;
    }

    public String getActionDate() {
        return actionDate;
    }

    public static void recordAction (String userName , String actionTaken){
        Connection con = null;
        PreparedStatement stmt = null;

        // this will add the current date up to the milliseconds boi which is the same format as DATETIME
        String actionDate = LocalDateTime.now().toString().replace("T"," ");

        // the login username can be anything the user types, but real usernames are 32 characters max
        // actionUser fits 256 characters, a longer name could make the insert fail and the action would not be recorded
        if (userName.length() > 32) {
            userName = userName.substring(0, 32);
        }

        // write to the file first, so the action is still saved if the database is down
        writeToLogFile(userName, actionTaken, actionDate);

        try {
            con = DBUtils.establishConnection();

            String query = "INSERT INTO actions (actionUser, actionTaken, actionDate) VALUES (?, ?, ?)";
            stmt = con.prepareStatement(query);
            stmt.setString(1, userName);
            stmt.setString(2, actionTaken);
            stmt.setString(3, actionDate);


            stmt.executeUpdate();


            DBUtils.closeConnection(con, stmt);
            System.out.println("action taken");


        } catch (Exception ex) {
            System.out.println("Insert error:" + ex.getMessage());
            try {
                DBUtils.closeConnection(con, stmt);
            } catch (Exception ignored) {}
        }
    }

    // write the same action to actions.log, one line for every action, so it can be read outside the app
    private static void writeToLogFile(String userName, String actionTaken, String actionDate) {
        // remove double quotes and new lines so nobody can add a fake field or a fake line to the log
        String cleanUser = userName.replaceAll("[\"\\r\\n]", "'");
        String cleanAction = actionTaken.replaceAll("[\"\\r\\n]", "'");

        // true means add to the end of the file, not replace it
        try (FileWriter writer = new FileWriter("actions.log", true)) {
            writer.write(actionDate + " user=\"" + cleanUser + "\" action=\"" + cleanAction + "\"\n");
        } catch (Exception ex) {
            System.out.println("Log file error:" + ex.getMessage());
        }
    }

    }
