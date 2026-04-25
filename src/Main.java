import java.sql.*;
import java.util.Scanner;

public class Main {

    // 🔹 Register user
    static void register(Scanner sc) {
        try {
            System.out.print("Enter name: ");
            String name = sc.next();

            System.out.print("Enter ID: ");
            String id = sc.next();

            System.out.print("Enter password: ");
            String pass = sc.next();

            Connection con = DBConnection.getConnection();

            String query = "INSERT INTO voters (id, name, password) VALUES (?, ?, ?)";
            PreparedStatement pst = con.prepareStatement(query);

            pst.setString(1, id);
            pst.setString(2, name);
            pst.setString(3, pass);

            pst.executeUpdate();

            System.out.println("Registered Successfully!");

        } catch (Exception e) {
            System.out.println(e);
        }
    }

    // 🔹 Login and vote
    static void loginAndVote(Scanner sc) {
        try {
            System.out.print("Enter ID: ");
            String id = sc.next();

            System.out.print("Enter password: ");
            String pass = sc.next();

            Connection con = DBConnection.getConnection();

            String query = "SELECT * FROM voters WHERE id=? AND password=?";
            PreparedStatement pst = con.prepareStatement(query);

            pst.setString(1, id);
            pst.setString(2, pass);

            ResultSet rs = pst.executeQuery();

            if (rs.next()) {

                if (rs.getBoolean("has_voted")) {
                    System.out.println("You already voted!");
                    return;
                }

                System.out.println("\nCandidates:");
                System.out.println("1. BJC");
                System.out.println("2. PJD");
                System.out.println("3. SONGRESS");

                System.out.print("Enter your choice: ");
                int choice = sc.nextInt();

                // increase vote
                String voteQuery = "UPDATE candidates SET votes = votes + 1 WHERE candidate_id=?";
                PreparedStatement pst2 = con.prepareStatement(voteQuery);
                pst2.setInt(1, choice);
                pst2.executeUpdate();

                // mark voter as voted
                String voterQuery = "UPDATE voters SET has_voted = TRUE WHERE id=?";
                PreparedStatement pst3 = con.prepareStatement(voterQuery);
                pst3.setString(1, id);
                pst3.executeUpdate();

                System.out.println("Vote cast successfully!");

            } else {
                System.out.println("Invalid login!");
            }

        } catch (Exception e) {
            System.out.println(e);
        }
    }

    // 🔹 Show results + winner
    static void showResults() {
        try {
            Connection con = DBConnection.getConnection();

            String query = "SELECT * FROM candidates";
            Statement st = con.createStatement();
            ResultSet rs = st.executeQuery(query);

            int maxVotes = -1;
            String winner = "";

            System.out.println("\n--- Results ---");

            while (rs.next()) {
                int votes = rs.getInt("votes");
                String name = rs.getString("name");

                System.out.println(name + " : " + votes + " votes");

                if (votes > maxVotes) {
                    maxVotes = votes;
                    winner = name;
                }
            }

            System.out.println("\nWinner: " + winner);

        } catch (Exception e) {
            System.out.println(e);
        }
    }
    static void resetSystem() {
        try {
            Connection con = DBConnection.getConnection();

            Statement st = con.createStatement();
            st.executeUpdate("UPDATE candidates SET votes = 0");
            st.executeUpdate("UPDATE voters SET has_voted = FALSE");

            System.out.println("System reset successfully!");

        } catch (Exception e) {
            System.out.println(e);
        }
    }

    // 🔹 Main menu
    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);

        while (true) {
            System.out.println("\n1. Register\n2. Login & Vote\n3. Show Results\n4. Reset\n5. Exit");

            int choice = sc.nextInt();

            switch (choice) {
                case 1:
                    register(sc);
                    break;

                case 2:
                    loginAndVote(sc);
                    break;

                case 3:
                    showResults();
                    break;
                case 4:
                    resetSystem();
                    break;

                case 5:
                    System.exit(0);

            }
        }
    }
}