package DBOperations;

import util.TerminalColors;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.logging.Logger;

import static util.dateFormatting.formatDate;

public class PostDAO {

    public static final Logger logger = Logger.getLogger(PostDAO.class.getName());

    private Connection con;

    public PostDAO(Connection con) {
        this.con = con;
    }

    public boolean viewAllPosts(int userId) {

        try (PreparedStatement pstmt = con.prepareStatement(Queries.viewPosts)) {
            pstmt.setInt(1, userId);
            pstmt.setInt(2, userId);
            ResultSet res = pstmt.executeQuery();

            logger.info("Listed All posts to user#" + userId);
            return postDetailView(res);

        } catch (SQLException e) {
            System.out.println("Error : " + e.getMessage());
            logger.severe("Database error found!");
        }
        return false;
    }

    public void createPosts(int userId, String title, String content, boolean isPrivate) throws SQLException {
        try (PreparedStatement ptsmt = con.prepareStatement(Queries.createPost)) {
            ptsmt.setInt(1, userId);
            ptsmt.setString(2, title);
            ptsmt.setString(3, content);
            ptsmt.setBoolean(4, isPrivate);

            int rows = ptsmt.executeUpdate();

            if (rows > 0) {
                // System.out.println(rows+" Affected!");
                System.out.println("Post Created Successfully!");
                logger.info("Post created Successfully by user#" + userId);
            } else {
                System.out.println("Error");
                logger.warning("Unable to create Post");
            }
        } catch (SQLException e) {
            System.out.println("Error : " + e.getMessage());
            logger.severe("Database error found!");

        }
    }

    public void viewMyPosts(int userId) throws SQLException {
        try (PreparedStatement ptsmt = con.prepareStatement(Queries.viewMyPosts)) {

            ptsmt.setInt(1, userId);

            ResultSet res = ptsmt.executeQuery();

            logger.info("User#" + userId + " viewed their posts");
            postDetailView(res);

        } catch (SQLException e) {
            System.out.printf("Error : " + e.getMessage());
            logger.severe("Database error found!");

        }
    }

    public void editPost(int userId, int postId, String title, String content) throws SQLException {
        try (PreparedStatement ptsmt = con.prepareStatement(Queries.editPost)) {

            ptsmt.setString(1, title);
            ptsmt.setString(2, content);
            ptsmt.setInt(3, postId);
            ptsmt.setInt(4, userId);

            int rows = ptsmt.executeUpdate();

            if (rows > 0) {
                System.out.printf("Post edited!");
                logger.info("Post#" + postId + " edited by user#" + userId);
            }

        } catch (SQLException e) {
            System.out.printf("Error : " + e.getMessage());
            logger.severe("Database error found!");

        }
    }

    public void deletePost(int postId, int userId) throws SQLException {
        try {
            con.setAutoCommit(false);

            try (PreparedStatement ptsmt = con.prepareStatement(Queries.deletePostLikes)) {
                ptsmt.setInt(1, postId);
                ptsmt.executeUpdate();
            }

            try (PreparedStatement ptsmt = con.prepareStatement(Queries.deletePostShares)) {
                ptsmt.setInt(1, postId);
                ptsmt.executeUpdate();
            }

            try (PreparedStatement ptsmt = con.prepareStatement(Queries.deletePost)) {
                ptsmt.setInt(1, postId);
                ptsmt.setInt(2, userId);

                int rows = ptsmt.executeUpdate();

                if (rows > 0) {
                    con.commit();
                    System.out.println("Post Deleted!");
                    logger.info("Post#" + postId + "Deleted by User#" + userId);
                } else {
                    con.rollback();
                    System.out.println("Post not found!");
                    logger.warning("Post not found");
                }
            }

        } catch (SQLException e) {
            con.rollback();
            System.out.println("Error: " + e.getMessage());
            logger.severe("Database error found!");

        } finally {
            con.setAutoCommit(true);
        }
    }

    public int getAuthorId(int postId, int userId) throws SQLException {
        try (PreparedStatement ptsmt = con.prepareStatement(Queries.getAuthorId)) {
            ptsmt.setInt(1, postId);
            ptsmt.setInt(2, userId);
            ptsmt.setInt(3, userId);

            try (ResultSet rs = ptsmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("user_id");
                }
            } catch (SQLException e) {
                System.out.println("Error : " + e.getMessage());
                logger.severe("Database error found!");

            }
        }
        return -1;
    }

    public void viewFollowers(int followingId) throws SQLException {
        try (PreparedStatement ptsmt = con.prepareStatement(Queries.viewFollowers)) {
            ptsmt.setInt(1, followingId);

            ResultSet res = ptsmt.executeQuery();
            boolean hasPosts = false;

            while (res.next()) {
                hasPosts = true;
                System.out.printf("\n⦿ " + res.getString("name"));
                logger.info("Viewed their followers");
            }

            if (!hasPosts) {
                System.out.printf("No followers!");
                logger.warning("No followers detected");

            }
        } catch (SQLException e) {
            System.out.printf("Error : " + e.getMessage());
            logger.severe("Database error found!");

        }
    }

    public void viewFollowing(int followerId) throws SQLException {
        try (PreparedStatement ptsmt = con.prepareStatement(Queries.viewFollowing)) {
            ptsmt.setInt(1, followerId);

            ResultSet res = ptsmt.executeQuery();
            boolean hasPosts = false;

            while (res.next()) {
                hasPosts = true;
                System.out.printf("\n⦿ " + res.getString("name"));
                logger.info("Viewed their followers");

            }

            if (!hasPosts) {
                System.out.printf("No following!");
                logger.warning("No following detected");

            }
        } catch (SQLException e) {
            System.out.printf("Error : " + e.getMessage());
            logger.severe("Database error found!");

        }
    }

    public boolean checkPostExists(int postId) throws SQLException {
        try (PreparedStatement ptsmt = con.prepareStatement(Queries.checkPostExists)) {
            ptsmt.setInt(1, postId);

            ResultSet res = ptsmt.executeQuery();

            return res.next() && res.getInt(1) > 0;
        } catch (SQLException e) {
            System.out.printf("Error : " + e.getMessage());
            logger.severe("Database error found!");

        }
        return false;
    }

    public boolean checkUserExists(int userId) throws SQLException {
        try (PreparedStatement ptsmt = con.prepareStatement(Queries.checkUserExists)) {
            ptsmt.setInt(1, userId);
            ResultSet res = ptsmt.executeQuery();

            return res.next();
        } catch (SQLException e) {
            System.out.printf("Error : " + e.getMessage());
            logger.severe("Database error found!");

        }
        return false;
    }

    public boolean isOwner(int postId, int userId) throws SQLException {
        try (PreparedStatement ptmst = con.prepareStatement(Queries.isPostBelongsUser)) {
            ptmst.setInt(1, postId);
            ptmst.setInt(2, userId);

            ResultSet res = ptmst.executeQuery();

            return res.next();
        } catch (SQLException e) {
            System.out.printf("Error : " + e.getMessage());
            logger.severe("Database error found!");

        }
        return false;
    }

    public void viewPublicPosts() {

        try (PreparedStatement pstmt = con.prepareStatement(Queries.viewPublicPosts)) {
            ResultSet res = pstmt.executeQuery();

            postDetailView(res);
            logger.info("Viewed all public posts");

        } catch (SQLException e) {
            System.out.println("Error : " + e.getMessage());
            logger.severe("Database error found!");

        }
    }

    public boolean postDetailView(ResultSet res) throws SQLException {
        try {

            boolean hasPosts = false;

            System.out.printf(TerminalColors.TEAL
                    + """
                            [0;97m▄─▄[0;37m [0;97m▄[0;37m   [0;97m▄─▄[0;37m [0;97m▄─▄[0;37m [0;97m▄─▄[0m
                            [0;97;47m▓[0;97m─▌[0;37m [0;97;47m▓[0;37m   [0;97;47m▓[0;37m [0;97;47m▓[0;37m [0;97;47m▓[0;97m─▄[0;37m [0;97m▀─▄[0m
                            [0;97m▀─▀[0;37m [0;97m▀─▀[0;37m [0;97m▀─▀[0;37m [0;97m▀─▀[0;37m [0;97m▀─▀[0m
                            """
                    + TerminalColors.RESET);

            while (res.next()) {
                hasPosts = true;

                System.out.println("\n────────────────────────────────────────────────────");
                System.out.println(TerminalColors.BOLD + TerminalColors.BRIGHT_PURPLE
                        + "🔥 " + res.getString("title") + TerminalColors.RESET);

                System.out.println(TerminalColors.CYAN + "By " + res.getString("name") + " • Post #"
                        + res.getInt("post_id") + TerminalColors.RESET + "  |  " + TerminalColors.BRIGHT_GREEN
                        + formatDate(res.getTimestamp("created_at"))
                        + TerminalColors.RESET);

                System.out.println("\n" + res.getString("content") + "\n");

                System.out.println(TerminalColors.CORAL + "♥ " + res.getInt("likes_count") + " Likes   " + "↗ "
                        + res.getInt("shares_count") + " Shares" + TerminalColors.RESET);
                System.out.println("────────────────────────────────────────────────────");

            }

            if (!hasPosts) {
                System.out.println("Ｎｏ ｂｌｏｇｓ Ａｖａｉｌａｂｌｅ");
                logger.warning("No blogs available!");
            }

            return hasPosts;

        } catch (SQLException e) {
            System.out.printf("Error : " + e.getMessage());
            logger.severe("Database error found!");

        }
        return false;
    }

    public void editPostByTitle(String newTitle, int postId, int userid) throws SQLException {
        try (PreparedStatement ptsmt = con.prepareStatement(Queries.editPostTitle)) {
            ptsmt.setString(1, newTitle);
            ptsmt.setInt(2, postId);
            ptsmt.setInt(3, userid);

            int rows = ptsmt.executeUpdate();

            if (rows > 0) {
                // System.out.printf("Updated!");
                System.out.println("Post title edited Successfully!");
                logger.info("Post#" + postId + "is edited by the user#" + userid);
            }
        } catch (SQLException e) {
            System.out.printf("Error : " + e.getMessage());
            logger.severe("Database error found!");

        }
    }

    public void editPostByContent(String newContent, int postId, int userid) throws SQLException {
        try (PreparedStatement ptsmt = con.prepareStatement(Queries.editPostContent)) {
            ptsmt.setString(1, newContent);
            ptsmt.setInt(2, postId);
            ptsmt.setInt(3, userid);

            int rows = ptsmt.executeUpdate();

            if (rows > 0) {
                System.out.println("Post content edited Successfully!");
                logger.info("Post#" + postId + "is edited by the user#" + userid);
            }
        } catch (SQLException e) {
            System.out.printf("Error : " + e.getMessage());
            logger.severe("Database error found!");

        }
    }

    public void searchByTitle(int userId, String keyword) throws SQLException {
        try (PreparedStatement ptsmt = con.prepareStatement(Queries.searchByTitle)) {
            ptsmt.setInt(1, userId);
            ptsmt.setInt(2, userId);
            ptsmt.setString(3, "%" + keyword + "%");

            ResultSet res = ptsmt.executeQuery();
            postDetailView(res);
        } catch (SQLException e) {
            System.out.printf("Error : " + e.getMessage());
        }
    }

    public void searchByAuthor(int userId, String keyword) throws SQLException {
        try (PreparedStatement ptsmt = con.prepareStatement(Queries.searchByAuthor)) {
            ptsmt.setInt(1, userId);
            ptsmt.setInt(2, userId);
            ptsmt.setString(3, "%" + keyword + "%");

            ResultSet res = ptsmt.executeQuery();
            postDetailView(res);
        } catch (SQLException e) {
            System.out.printf("Error : " + e.getMessage());
            logger.severe("Database error found!");

        }
    }

    public void searchByDate(int userId, LocalDate date) throws SQLException {
        try (PreparedStatement ptsmt = con.prepareStatement(Queries.searchByDate)) {
            ptsmt.setInt(1, userId);
            ptsmt.setInt(2, userId);
            ptsmt.setDate(3, java.sql.Date.valueOf(date));

            ResultSet res = ptsmt.executeQuery();
            postDetailView(res);
            logger.info("Post is searched by date" + java.sql.Date.valueOf(date));
        } catch (SQLException e) {
            System.out.printf("Error : " + e.getMessage());
            logger.severe("Database error found!");

        }
    }

    public void mostLikedPosts(int userId) throws SQLException {
        try (PreparedStatement ptsmt = con.prepareStatement(Queries.mostLikedPosts)) {
            ptsmt.setInt(1, userId);
            ptsmt.setInt(2, userId);

            ResultSet res = ptsmt.executeQuery();

            postDetailView(res);
            logger.info("Viewed Most liked posts");
        } catch (SQLException e) {
            System.out.printf("Error : " + e.getMessage());
            logger.severe("Database error found!");

        }
    }

    public void mostSharedPosts(int userId) throws SQLException {
        try (PreparedStatement ptsmt = con.prepareStatement(Queries.mostSharedPosts)) {
            ptsmt.setInt(1, userId);
            ptsmt.setInt(2, userId);

            ResultSet res = ptsmt.executeQuery();

            postDetailView(res);
            logger.info("Viewed Most shared posts");

        } catch (SQLException e) {
            System.out.printf("Error : " + e.getMessage());
            logger.severe("Database error found!");

        }
    }

    // public void trendingPosts(int userId) throws SQLException{
    // try (PreparedStatement ptsmt = con.prepareStatement(Queries.trendingPosts)){
    //
    // ptsmt.setInt(1,userId);
    // ptsmt.setInt(2,userId);
    //
    // double trendingRate = 0;
    //
    // ResultSet res = ptsmt.executeQuery();
    //
    // postDetailView(res);
    //
    // }
    // }

    public void searchPostByWord(int userId, String keyword) throws SQLException {

        try (PreparedStatement ptsmt = con.prepareStatement(Queries.searchByWord)) {
            ptsmt.setInt(1, userId);
            ptsmt.setInt(2, userId);
            ptsmt.setString(3, "%" + keyword + "%");
            ptsmt.setString(4, "%" + keyword + "%");
            ptsmt.setString(5, "%" + keyword + "%");

            ResultSet res = ptsmt.executeQuery();

            postDetailView(res);
            logger.info("Post is searched by word");
        } catch (SQLException e) {
            System.out.printf("Error : " + e.getMessage());
            logger.severe("Database error found!");

        }
    }

    public void previousToNew(int userId) throws SQLException {
        try (PreparedStatement ptsmt = con.prepareStatement(Queries.previousToNew)) {
            ptsmt.setInt(1, userId);
            ptsmt.setInt(2, userId);

            ResultSet res = ptsmt.executeQuery();

            postDetailView(res);
            logger.info("Post is seen from previous to new");

        } catch (SQLException e) {
            System.out.printf("Error : " + e.getMessage());
            logger.severe("Database error found!");

        }
    }

    public void newToPrevious(int userId) throws SQLException {
        try (PreparedStatement ptsmt = con.prepareStatement(Queries.newToPrevious)) {
            ptsmt.setInt(1, userId);
            ptsmt.setInt(2, userId);

            ResultSet res = ptsmt.executeQuery();

            postDetailView(res);
            logger.info("Post is seen from new to previous");

        } catch (SQLException e) {
            System.out.printf("Error : " + e.getMessage());
            logger.severe("Database error found!");

        }
    }

    public int countPosts(int userId) throws SQLException {
        try (PreparedStatement ptsmt = con.prepareStatement(Queries.numOfPosts)) {
            ptsmt.setInt(1, userId);

            ResultSet res = ptsmt.executeQuery();
            if (res.next()) {
                return res.getInt(1);
            }

        } catch (SQLException e) {
            System.out.printf("Error : " + e.getMessage());
            logger.severe("Database error found!");

        }
        return 0;
    }

    public void togglePostPrivacy(int postId, int userId) throws SQLException {
        try (PreparedStatement ptsmt = con.prepareStatement(Queries.togglePostPrivacy)) {
            ptsmt.setInt(1, postId);
            ptsmt.setInt(2, userId);

            int rows = ptsmt.executeUpdate();

            if (rows > 0) {
                // System.out.printf("Your post privacy is changed!");
                logger.info("Post privacy is changed");
            } else {
                System.out.printf("Post privacy is not changed!");
                logger.warning("Post privacy is not changed");

            }
        } catch (SQLException e) {
            System.out.printf("Error : " + e.getMessage());
            logger.severe("Database error found!");

        }
    }

    public int checkPostPrivacy(int post_id, int user_id) throws SQLException {
        try (PreparedStatement ptsmt = con.prepareStatement(Queries.checkPostPrivacy)) {
            ptsmt.setInt(1, post_id);
            ptsmt.setInt(2, user_id);

            ResultSet res = ptsmt.executeQuery();

            if (res.next()) {
                logger.info("Checking post Privacy");
                return res.getInt("isPrivate");
            }
        } catch (SQLException e) {
            System.out.printf("Error : " + e.getMessage());
            logger.severe("Database error found!");

        }
        return 0;
    }

    public void getPrivatePosts(int userId) throws SQLException {
        try (PreparedStatement ptsmt = con.prepareStatement(Queries.getPrivatePosts)) {
            ptsmt.setInt(1, userId);

            ResultSet res = ptsmt.executeQuery();
            logger.info("Viewed Private posts");
            postDetailView(res);
        } catch (SQLException e) {
            System.out.printf("Error: " + e.getMessage());
            logger.severe("Database error found!");

        }
    }
}
