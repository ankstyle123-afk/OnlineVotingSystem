import javax.swing.*;
import java.awt.*;
import java.sql.*;

public class DashboardUI {

    static JFrame frame;
    static JPanel mainPanel;

    public static void main(String[] args) {

        frame = new JFrame("Voting Dashboard");
        frame.setSize(900, 500);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLocationRelativeTo(null);
        frame.setLayout(new BorderLayout());

        setupDashboard();
        showDashboard();

        frame.setVisible(true);
    }

    // 🧱 MAIN STRUCTURE
    static void setupDashboard() {

        JPanel sidebar = new JPanel();
        sidebar.setPreferredSize(new Dimension(200, 500));
        sidebar.setBackground(new Color(30, 40, 60));
        sidebar.setLayout(new GridLayout(7, 1, 10, 10));

        JButton dashboardBtn = new JButton("Dashboard");
        JButton registerBtn = new JButton("Register");
        JButton voteBtn = new JButton("Vote");
        JButton resultBtn = new JButton("Results");
        JButton resetBtn = new JButton("Reset");

        JButton[] buttons = {dashboardBtn, registerBtn, voteBtn, resultBtn, resetBtn};

        for (JButton b : buttons) {
            b.setFocusPainted(false);
            b.setBackground(new Color(50,70,100));
            b.setForeground(Color.WHITE);

            b.addMouseListener(new java.awt.event.MouseAdapter() {
                public void mouseEntered(java.awt.event.MouseEvent evt) {
                    b.setBackground(new Color(80,120,160));
                }
                public void mouseExited(java.awt.event.MouseEvent evt) {
                    b.setBackground(new Color(50,70,100));
                }
            });

            sidebar.add(b);
        }

        // 🔹 Top Bar
        JPanel topbar = new JPanel();
        topbar.setPreferredSize(new Dimension(900,50));
        topbar.setBackground(new Color(60,120,180));

        JLabel title = new JLabel("Voting Dashboard");
        title.setForeground(Color.WHITE);
        title.setFont(new Font("Arial", Font.BOLD, 18));

        topbar.add(title);

        // 🔹 Main Panel
        mainPanel = new JPanel(new BorderLayout());

        frame.add(topbar, BorderLayout.NORTH);
        frame.add(sidebar, BorderLayout.WEST);
        frame.add(mainPanel, BorderLayout.CENTER);

        // Actions
        dashboardBtn.addActionListener(e -> showDashboard());
        registerBtn.addActionListener(e -> showRegister());
        voteBtn.addActionListener(e -> showVote());
        resultBtn.addActionListener(e -> showResults());
        resetBtn.addActionListener(e -> resetSystem());

        frame.revalidate();
    }

    // 📊 DASHBOARD
    static void showDashboard() {
        try {
            Connection con = DBConnection.getConnection();
            Statement st = con.createStatement();

            ResultSet r1 = st.executeQuery("SELECT COUNT(*) FROM voters");
            r1.next();
            int total = r1.getInt(1);

            ResultSet r2 = st.executeQuery("SELECT COUNT(*) FROM candidates");
            r2.next();
            int cand = r2.getInt(1);

            ResultSet r3 = st.executeQuery("SELECT COUNT(*) FROM voters WHERE has_voted=true");
            r3.next();
            int voted = r3.getInt(1);

            int remaining = total - voted;

            JPanel panel = new JPanel(new GridLayout(2,2,20,20));
            panel.setBorder(BorderFactory.createEmptyBorder(20,20,20,20));

            panel.add(createCard("Total Voters", String.valueOf(total), new Color(0,150,200)));
            panel.add(createCard("Candidates", String.valueOf(cand), new Color(0,180,100)));
            panel.add(createCard("Votes Cast", String.valueOf(voted), new Color(255,150,0)));
            panel.add(createCard("Remaining", String.valueOf(remaining), new Color(200,50,50)));

            mainPanel.removeAll();
            mainPanel.add(panel);
            mainPanel.revalidate();

        } catch(Exception e){
            e.printStackTrace();
        }
    }

    // 🎨 CARD UI
    static JPanel createCard(String title, String value, Color color) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(color);
        card.setBorder(BorderFactory.createEmptyBorder(15,15,15,15));

        JLabel t = new JLabel(title);
        t.setForeground(Color.WHITE);

        JLabel v = new JLabel(value);
        v.setForeground(Color.WHITE);
        v.setFont(new Font("Arial", Font.BOLD, 28));

        card.add(t, BorderLayout.NORTH);
        card.add(v, BorderLayout.CENTER);

        return card;
    }

    // 📝 REGISTER
    static void showRegister() {

        JPanel panel = new JPanel(null);

        JLabel title = new JLabel("Register Voter");
        title.setBounds(300, 30, 200, 30);
        title.setFont(new Font("Arial", Font.BOLD, 20));

        JTextField name = new JTextField();
        JTextField id = new JTextField();
        JPasswordField pass = new JPasswordField();

        name.setBounds(300, 100, 200, 30);
        id.setBounds(300, 150, 200, 30);
        pass.setBounds(300, 200, 200, 30);

        JButton submit = new JButton("Register");
        submit.setBounds(320, 260, 150, 40);

        panel.add(title);
        panel.add(new JLabel("Name")).setBounds(220, 100, 100, 30);
        panel.add(new JLabel("ID")).setBounds(220, 150, 100, 30);
        panel.add(new JLabel("Password")).setBounds(220, 200, 100, 30);

        panel.add(name);
        panel.add(id);
        panel.add(pass);
        panel.add(submit);

        submit.addActionListener(e -> {
            try {
                Connection con = DBConnection.getConnection();

                PreparedStatement pst = con.prepareStatement(
                        "INSERT INTO voters VALUES (?, ?, ?, false)");

                pst.setString(1, id.getText());
                pst.setString(2, name.getText());
                pst.setString(3, pass.getText());

                pst.executeUpdate();

                JOptionPane.showMessageDialog(frame, "Registered Successfully!");
                showDashboard();

            } catch (Exception ex) {
                JOptionPane.showMessageDialog(frame, ex.toString());
            }
        });

        mainPanel.removeAll();
        mainPanel.add(panel);
        mainPanel.revalidate();
    }

    // 🗳 VOTE
    static void showVote() {
        JPanel panel = new JPanel();

        try {
            Connection con = DBConnection.getConnection();
            ResultSet rs = con.createStatement().executeQuery("SELECT * FROM candidates");

            while (rs.next()) {
                String name = rs.getString("name");
                int id = rs.getInt("candidate_id");

                JButton btn = new JButton(name);

                btn.addActionListener(e -> {
                    String voterId = JOptionPane.showInputDialog("Enter Your ID:");

                    try {
                        PreparedStatement check = con.prepareStatement(
                                "SELECT * FROM voters WHERE id=? AND has_voted=false");
                        check.setString(1, voterId);

                        ResultSet r = check.executeQuery();

                        if (r.next()) {

                            PreparedStatement vote = con.prepareStatement(
                                    "UPDATE candidates SET votes=votes+1 WHERE candidate_id=?");
                            vote.setInt(1, id);
                            vote.executeUpdate();

                            PreparedStatement mark = con.prepareStatement(
                                    "UPDATE voters SET has_voted=true WHERE id=?");
                            mark.setString(1, voterId);
                            mark.executeUpdate();

                            JOptionPane.showMessageDialog(frame, "Vote Submitted!");
                            showDashboard();

                        } else {
                            JOptionPane.showMessageDialog(frame, "Already voted or invalid ID!");
                        }

                    } catch (Exception ex) {
                        ex.printStackTrace();
                    }
                });

                panel.add(btn);
            }

        } catch(Exception e){
            e.printStackTrace();
        }

        mainPanel.removeAll();
        mainPanel.add(panel);
        mainPanel.revalidate();
    }

    // 📊 RESULTS
    static void showResults() {
        try {
            Connection con = DBConnection.getConnection();
            ResultSet rs = con.createStatement().executeQuery("SELECT * FROM candidates");

            JPanel panel = new JPanel(new GridLayout(0,1));

            int max = -1;
            String winner = "";

            while (rs.next()) {
                int votes = rs.getInt("votes");
                String name = rs.getString("name");

                JProgressBar bar = new JProgressBar(0,100);
                bar.setValue(votes * 10);
                bar.setString(name + " : " + votes);
                bar.setStringPainted(true);

                panel.add(bar);

                if (votes > max) {
                    max = votes;
                    winner = name;
                }
            }

            JOptionPane.showMessageDialog(frame, panel,
                    "🏆 Winner: " + winner, JOptionPane.PLAIN_MESSAGE);

        } catch(Exception e){
            e.printStackTrace();
        }
    }

    // 🔁 RESET
    static void resetSystem() {
        try {
            Connection con = DBConnection.getConnection();
            Statement st = con.createStatement();

            st.executeUpdate("UPDATE candidates SET votes=0");
            st.executeUpdate("UPDATE voters SET has_voted=false");

            JOptionPane.showMessageDialog(frame, "System Reset!");
            showDashboard();

        } catch(Exception e){
            e.printStackTrace();
        }
    }
}