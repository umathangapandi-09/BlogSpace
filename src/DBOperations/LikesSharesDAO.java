package DBOperations;

import Operations.Post;
import util.TerminalColors;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.LinkedHashMap;
import java.util.logging.Logger;

import static util.dateFormatting.formatDate;


public class LikesSharesDAO {

    private final Connection con;

    public static final Logger logger = Logger.getLogger(LikesSharesDAO.class.getName());

    public LikesSharesDAO(Connection con) {
        this.con = con;
    }

    public void likePost(int userId, int postId) throws SQLException {
        try {
            con.setAutoCommit(false);
            try(PreparedStatement ptsmt = con.prepareStatement(Queries.addLike); PreparedStatement update = con.prepareStatement(Queries.updateLikeCount)){

                ptsmt.setInt(1, userId);
                ptsmt.setInt(2, postId);
                ptsmt.setInt(3, userId);
                ptsmt.setInt(4, userId);

                update.setInt(1,postId);
                int rows = ptsmt.executeUpdate();

                if (rows > 0){
                    int updatedlikes = update.executeUpdate();
                    System.out.println("\n\n"+TerminalColors.MAGENTA+rows + " likes ❤ added!"+TerminalColors.RESET+"\n\n");

                    if (updatedlikes > 0){
                        con.commit();
//                        System.out.println(updatedlikes + " updated");
                        logger.info("Post#"+postId+" is liked by the user#"+userId);
                    }
                    else{
                        con.rollback();
                    }
                }
                else {
                    con.rollback();
                    System.out.printf("Unable to like this post!");
                    logger.warning("Unable to like this post");
                }

            }

        } catch (SQLException e) {
            con.rollback();
            if (e.getErrorCode() == 1062){
                System.out.printf(TerminalColors.ORANGE+"You already liked this post!"+TerminalColors.RESET);
                logger.warning("Trying to like the already liked post!");
            }
            else {
                System.out.println("Error wqqqq: " + e.getMessage());
                logger.severe("Database error found!");

            }
        }
        finally {
            try {
                con.setAutoCommit(true);
            } catch (SQLException e) {
                System.out.println("Error: " + e.getMessage());
                logger.severe("Database error found!");

            }
        }
    }


    public void unlikePost(int userId, int postId) throws SQLException {
        try {
            con.setAutoCommit(false);

            int first;
            int second;

            try (PreparedStatement ptsmt = con.prepareStatement(Queries.unlikePost)) {
                ptsmt.setInt(1, userId);
                ptsmt.setInt(2, postId);
                first = ptsmt.executeUpdate();
            }

            if (first == 0) {
                con.rollback();
                System.out.println(TerminalColors.ORANGE+"You haven't liked this post!"+TerminalColors.RESET);
                return;
            }

            try (PreparedStatement ptsmt = con.prepareStatement(Queries.updateUnlikeCount)) {
                ptsmt.setInt(1, postId);
                second = ptsmt.executeUpdate();
            }

            if (second > 0) {
                con.commit();
                System.out.println(TerminalColors.GRAY+"Like removed successfully!"+TerminalColors.RESET);
                logger.info("Like removed Successfully");
            } else {
                con.rollback();
            }

        } catch (SQLException e) {
            con.rollback();
            System.out.println("Error: " + e.getMessage());
        } finally {
            try {
                con.setAutoCommit(true);
            } catch (SQLException e) {
                System.out.println("Error: " + e.getMessage());
                logger.severe("Database error found!");

            }
        }
    }

    public void sharePost(int userId, int postId) throws SQLException {
        try {
            con.setAutoCommit(false);
            try(PreparedStatement ptsmt = con.prepareStatement(Queries.addShare);PreparedStatement update = con.prepareStatement(Queries.updateShareCount)){

                ptsmt.setInt(1, userId);
                ptsmt.setInt(2, postId);
                ptsmt.setInt(3, userId);
                ptsmt.setInt(4, userId);

                update.setInt(1,postId);
                int rows = ptsmt.executeUpdate();

                if (rows > 0){
                    System.out.println(rows + " shares added!");
                    int updatedShares = update.executeUpdate();

                    if (updatedShares > 0){
//                        System.out.println(updatedShares + " updated");
                        logger.info("Shares added");
                        con.commit();
                    }
                    else{
                        con.rollback();
                        System.out.printf("Unable to share this post!");
                        logger.warning("Unable to share this post");
                    }
                }
                else {
                    con.rollback();
                    System.out.printf("Unable to share this post!");
                    logger.warning("Unable to share this post");

                }
            }

        } catch (SQLException e) {
            con.rollback();
            logger.severe("Database error found!");

        }
        finally {
            try {
                con.setAutoCommit(true);
            } catch (SQLException e) {
                System.out.println("Error : " + e.getMessage());
            }
        }
    }

    public void viewLikedPosts(int userid) throws SQLException{
        try (PreparedStatement ptsmt = con.prepareStatement(Queries.viewLikedPosts)){

            ptsmt.setInt(1, userid);
            ptsmt.setInt(2, userid);
            ptsmt.setInt(3, userid);

            ResultSet res = ptsmt.executeQuery();

            boolean hasPosts = false;



            System.out.printf(TerminalColors.TEAL + """
                    
                    [0;97m▄─▄[0;37m [0;97m▄[0;37m   [0;97m▄─▄[0;37m [0;97m▄─▄[0;37m [0;97m▄─▄[0m
                    [0;97;47m▓[0;97m─▌[0;37m [0;97;47m▓[0;37m   [0;97;47m▓[0;37m [0;97;47m▓[0;37m [0;97;47m▓[0;97m─▄[0;37m [0;97m▀─▄[0m
                    [0;97m▀─▀[0;37m [0;97m▀─▀[0;37m [0;97m▀─▀[0;37m [0;97m▀─▀[0;37m [0;97m▀─▀[0m
                    """ + TerminalColors.RESET);
            while (res.next()) {
                hasPosts = true;

                System.out.println("\n────────────────────────────────────────────────────");
                System.out.println(TerminalColors.BOLD + TerminalColors.BRIGHT_PURPLE
                        + "🔥 " + res.getString("title") + TerminalColors.RESET);

                System.out.println(TerminalColors.CYAN + "By " + res.getString("name")
                        + " • Post #" + res.getInt("post_id") + TerminalColors.RESET
                        + "  |  " + TerminalColors.BRIGHT_GREEN + formatDate(res.getTimestamp("created_at")) + TerminalColors.RESET);

                System.out.println("\n" + res.getString("content") + "\n");

                System.out.println(TerminalColors.CORAL
                        + "♥ " + res.getInt("likes_count") + " Likes   "
                        + "↗ " + res.getInt("shares_count") + " Shares" + TerminalColors.RESET);
                System.out.println("────────────────────────────────────────────────────");
            }

            if (!hasPosts) {
                System.out.println("Ｎｏ ｂｌｏｇｓ Ａｖａｉｌｂｌａｅ");
                logger.warning("No liked posts available!");
            }
            else if (hasPosts){
                logger.info("Viewed liked posts");
            }

        }
        catch (SQLException e){
            System.out.printf("Error : "+e.getMessage());
            logger.severe("Database error found!");

        }
    }

    public void viewSharedPosts(int userid) throws SQLException{
        try (PreparedStatement ptsmt = con.prepareStatement(Queries.viewSharedPosts)) {
            ptsmt.setInt(1, userid);
            ptsmt.setInt(2, userid);
            ptsmt.setInt(3, userid);

            ResultSet res = ptsmt.executeQuery();
            boolean hasPosts = false;
            LinkedHashMap<Integer, Post> posts = new LinkedHashMap<>();
            Post post = null;



            System.out.printf(TerminalColors.TEAL + """
                    
                    [0;97m▄─▄[0;37m [0;97m▄[0;37m   [0;97m▄─▄[0;37m [0;97m▄─▄[0;37m [0;97m▄─▄[0m
                    [0;97;47m▓[0;97m─▌[0;37m [0;97;47m▓[0;37m   [0;97;47m▓[0;37m [0;97;47m▓[0;37m [0;97;47m▓[0;97m─▄[0;37m [0;97m▀─▄[0m
                    [0;97m▀─▀[0;37m [0;97m▀─▀[0;37m [0;97m▀─▀[0;37m [0;97m▀─▀[0;37m [0;97m▀─▀[0m
                    """ + TerminalColors.RESET);

            while (res.next()) {
                hasPosts = true;
                post = new Post(res.getInt("post_id"), res.getString("name"), res.getString("content"), res.getString("title"), res.getInt("likes_count"), res.getInt("shares_count"), res.getTimestamp("created_at"),res.getBoolean("isPrivate"));
                posts.put(res.getInt("post_id"), post);
            }


            for (Post p : posts.values()) {
                System.out.println("\n────────────────────────────────────────────────────");
                System.out.println(TerminalColors.BOLD + TerminalColors.BRIGHT_PURPLE
                        + "🔥 " + p.getTitle() + TerminalColors.RESET);

                System.out.println(TerminalColors.CYAN + "By " + p.getName()
                        + " • Post #" + p.getPostId() + TerminalColors.RESET
                        + "  |  " + TerminalColors.BRIGHT_GREEN + formatDate(p.getCreateAt()) + TerminalColors.RESET);

                System.out.println("\n" + p.getContent() + "\n");

                System.out.println(TerminalColors.CORAL
                        + "♥ " + p.getLikes() + " Likes   "
                        + "↗ " + p.getShares() + " Shares" + TerminalColors.RESET);
                System.out.println("────────────────────────────────────────────────────");
            }


            if (!hasPosts) {
                System.out.println("Ｎｏ ｂｌｏｇｓ Ａｖａｉｌｂｌａｅ");
                logger.warning("No shared posts available");
            } else if (hasPosts) {
                logger.info("Viewing Shared Posts!");
            }
        }
        catch (SQLException e){
            System.out.printf("Error : "+e.getMessage());
            logger.severe("Database error found!");

        }
    }

    public void followAuthor(int followerId, int followingId) throws SQLException {

        if (followerId == followingId){
            System.out.printf(TerminalColors.RED+"You can't follow yourself!"+TerminalColors.RESET);
        }
        else{
            try(PreparedStatement ptsmt = con.prepareStatement(Queries.followUser)) {
                ptsmt.setInt(1,followerId);
                ptsmt.setInt(2,followingId);

                int rows = ptsmt.executeUpdate();

                if (rows > 0){
                    System.out.printf(TerminalColors.GREEN+"Followed Successfully!"+TerminalColors.RESET);
                    logger.info("Started following!");
                }
                else{
                    System.out.printf(TerminalColors.YELLOW+"You are already following!"+TerminalColors.RESET);
                    logger.warning("Trying to follow the already following author");
                }
            }
            catch (SQLException e){
                if (e.getErrorCode() == 1062){
                    System.out.printf(TerminalColors.YELLOW+"You are already following!"+TerminalColors.RESET);
                    logger.warning("Trying to follow the already following author");
                }
                else{
                    System.out.printf("Error : "+e.getMessage());
                    logger.severe("Database error found!");

                }
            }

        }
    }

    public void unfollowAuthor(int followerId, int followingId) throws SQLException {

        try(PreparedStatement ptsmt = con.prepareStatement(Queries.unfollowUser)) {
            ptsmt.setInt(1,followerId);
            ptsmt.setInt(2,followingId);

            int rows = ptsmt.executeUpdate();

            if (rows > 0){
//                System.out.printf(rows + " Affected!");
                System.out.printf(TerminalColors.GREEN+"Unfollowed Successfully!"+TerminalColors.RESET);
                logger.info("Unfollowing the author!");

            }
            else{
                System.out.printf(TerminalColors.RED + "You didn't follow the author!"+TerminalColors.RESET);
                logger.warning("Trying to unfollow without even following!");
            }
        }
        catch (SQLException e){
            System.out.printf("Error : "+e.getMessage());
            logger.severe("Database error found!");

        }
    }

    public boolean checkFollowing(int followerId,int followingId) throws SQLException {
        if (followerId == followingId){
            return false;
        }
        try (PreparedStatement ptsmt = con.prepareStatement(Queries.checkFollowing)){
            ptsmt.setInt(1,followerId);
            ptsmt.setInt(2,followingId);

            ResultSet res = ptsmt.executeQuery();
//            System.out.println("Follower ID: " + followerId);
//            System.out.println("Following ID: " + followingId);

            if (res.next()){
                logger.info("Checking whether they are following");
                return res.getInt(1) > 0;
            }
        }
        catch (SQLException e){
            System.out.printf("Error : "+e.getMessage());
            logger.severe("Database error found!");

        }
        return false;
    }



}