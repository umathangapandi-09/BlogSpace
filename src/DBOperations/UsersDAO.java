package DBOperations;

import Operations.User;
import util.passwordHashing;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.logging.Logger;

public class UsersDAO {

    private Connection con = null;

    public UsersDAO(Connection con) {
        this.con = con;
    }

    public static final Logger logger = Logger.getLogger(UsersDAO.class.getName());

    public void addUser(User user) {
        try (PreparedStatement ptsmt = con.prepareStatement(Queries.addUser)) {
            ptsmt.setString(1, user.getUserName());
            ptsmt.setString(2, user.getEmail());
            ptsmt.setString(3, user.getPassword());

            int rows = ptsmt.executeUpdate();
            if (rows > 0) {
                // System.out.println(rows + " rows Affected!");
                logger.info("User added Successfully!");
            } else {
                System.out.println("Data is not pushed into the table!");
                logger.warning("User is not added");
            }

        } catch (SQLException e) {
            System.out.printf("Error : " + e.getMessage());
            logger.severe("Database error found!");

        }
    }

    public int getId(String email, String givenPassword) {
        try (PreparedStatement ptsmt = con.prepareStatement(Queries.findUser)) {
            ptsmt.setString(1, email);

            try (ResultSet res = ptsmt.executeQuery()) {
                if (res.next()) {
                    int userId = res.getInt("user_id");
                    String storedPassword = res.getString("password");
                    if (passwordHashing.verifyPassword(givenPassword, storedPassword)) {
                        System.out.println("User Id : " + userId);
                        return userId;
                    }

                }
            }
        } catch (SQLException e) {
            System.out.printf("Error : " + e.getMessage());
            logger.severe("Database error found!");

        }
        return -1;
    }

    // public boolean checkProfile(int userId) throws SQLException{
    // try (PreparedStatement ptsmt = con.prepareStatement(Queries.checkProfile)){
    //
    // ptsmt.setInt(1,userId);
    //
    // ResultSet res = ptsmt.executeQuery();
    //
    // if (res.next()){
    // return res.getBoolean("isPrivate");
    // }
    // } catch (SQLException e) {
    // throw new RuntimeException(e);
    // }
    // return false;
    // }

    // public void toggleProfile(int userId) throws SQLException {
    // try (PreparedStatement ptsmt = con.prepareStatement(Queries.toggleProfile)){
    // ptsmt.setInt(1,userId);
    //
    // int rows = ptsmt.executeUpdate();
    //
    // if (rows > 0){
    ////                System.out.printf("UpdateD!");

    // }
    // else {
    // System.out.printf("Profile not changed!");
    // }
    //
    // }
    // catch (SQLException e){
    // e.printStackTrace();
    //// System.out.printf("Error : "+);
    // }
    // }

    public void applyPlan(int userId, String plan) throws SQLException {
        try (PreparedStatement ptsmt = con.prepareStatement(Queries.applyPlan)) {
            ptsmt.setInt(1, userId);
            ptsmt.setString(2, plan);

            int rows = ptsmt.executeUpdate();

            if (rows > 0) {
                System.out.printf("");
                logger.info("Plan is applied!");
            } else {
                System.out.printf("Plan is not applied!");
                logger.warning("Plan is not applied!");
            }
        } catch (SQLException e) {
            System.out.printf("Error : " + e.getMessage());
            logger.severe("Database error found!");

        }
    }

    public int getUserId(String email) throws SQLException {
        try (PreparedStatement ptsmt = con.prepareStatement(Queries.getUserId)) {
            ptsmt.setString(1, email);

            ResultSet res = ptsmt.executeQuery();

            if (res.next()) {
                return res.getInt("user_id");
            }
        } catch (SQLException e) {
            System.out.printf("Error : " + e.getMessage());
            logger.severe("Database error found!");

        }
        return 0;
    }

    public String getPlan(int userId) throws SQLException {
        try (PreparedStatement ptsmt = con.prepareStatement(Queries.getPlan)) {
            ptsmt.setInt(1, userId);

            ResultSet res = ptsmt.executeQuery();

            while (res.next()) {
                logger.info("User viewing their plan!");
                return res.getString("plan");
            }
        } catch (SQLException e) {
            System.out.printf("Error : " + e.getMessage());
            logger.severe("Database error found!");

        }
        return "";
    }

    public void switchPlan(String plan, int userId) throws SQLException {

        try (PreparedStatement ptsmt = con.prepareStatement(Queries.switchPlan)) {
            ptsmt.setString(1, plan);
            ptsmt.setInt(2, userId);

            int rows = ptsmt.executeUpdate();

            if (rows > 0) {
                logger.info("User Plan changed");
            }
        } catch (SQLException e) {
            System.out.println("Error: " + e.getMessage());
            logger.severe("Database error found!");
        }
    }
}
