package DBOperations;

public class Queries {

    public static final String addUser = "insert into users(name,email,password) values(?,?,?)";
    public static final String findUser = "select user_id,password from users where email = (?)";
    public static final String createPost = "insert into posts(user_id,title,content,isPrivate) values(?,?,?,?)";
    public static final String viewPosts = "select p.post_id, p.user_id, p.title, p.content, p.likes_count, p.shares_count, p.created_at, u.name from posts p join users u on p.user_id = u.user_id left join follows f on f.following_id = p.user_id and f.follower_id = ? where p.isPrivate = 0 or p.user_id = ? or f.follower_id is not null order by p.created_at desc";
    public static final String updateLikeCount = "update posts set likes_count = likes_count + 1 where post_id = ?";
    public static final String updateShareCount = "update posts set shares_count = shares_count + 1 where post_id = ?";
    public static final String viewSharedPosts = "SELECT p.post_id, p.user_id, p.title, p.content, p.likes_count, p.shares_count, p.created_at, u.name, p.isPrivate FROM shares s JOIN posts p ON s.post_id = p.post_id JOIN users u ON p.user_id = u.user_id WHERE s.user_id = ? AND (p.isPrivate = 0 OR p.user_id = ? OR EXISTS (SELECT 1 FROM follows f WHERE f.follower_id = ? AND f.following_id = p.user_id)) ORDER BY s.shared_at DESC";
    public static final String viewLikedPosts = "SELECT p.post_id, p.user_id, p.title, p.content, p.likes_count, p.shares_count, p.created_at, u.name FROM likes l JOIN posts p ON l.post_id = p.post_id JOIN users u ON p.user_id = u.user_id WHERE l.user_id = ? AND (p.isPrivate = 0 OR p.user_id = ? OR EXISTS (SELECT 1 FROM follows f WHERE f.follower_id = ? AND f.following_id = p.user_id)) ORDER BY l.liked_at DESC";
    public static final String viewMyPosts = "SELECT p.post_id, p.user_id, p.title, p.content, p.likes_count, p.shares_count, p.created_at, u.name FROM posts p JOIN users u ON p.user_id = u.user_id WHERE p.user_id = ? ORDER BY p.created_at DESC";
    public static final String editPost = "UPDATE posts SET title = ?, content = ?, updated_at = CURRENT_TIMESTAMP WHERE post_id = ? AND user_id = ?";
    public static final String deletePost = "DELETE FROM posts WHERE post_id = ? AND user_id = ?";
    public static final String viewFollowers = "SELECT u.user_id, u.name FROM follows f JOIN users u ON f.follower_id = u.user_id WHERE f.following_id = ? ORDER BY f.followed_at DESC";
    public static final String viewFollowing = "SELECT u.user_id, u.name FROM follows f JOIN users u ON f.following_id = u.user_id WHERE f.follower_id = ? ORDER BY f.followed_at DESC";
    public static final String deletePostLikes = "DELETE FROM likes WHERE post_id = ?";
    public static final String deletePostShares = "DELETE FROM shares WHERE post_id = ?";
    public static final String followUser = "INSERT INTO follows(follower_id, following_id) VALUES(?, ?)";
    public static final String unfollowUser = "DELETE FROM follows WHERE follower_id = ? AND following_id = ?";
    public static final String checkFollowing = "SELECT COUNT(1) FROM follows WHERE follower_id = ? AND following_id = ?";
//    public static final String getAuthorId = "SELECT user_id FROM posts WHERE post_id = ?";
    public static final String getAuthorId = "select p.user_id from posts p where p.post_id = ? and (p.isPrivate = false or p.user_id = ? or exists (select 1 from follows f where f.follower_id = ? and f.following_id = p.user_id))";
    public static final String checkPostExists = "select count(1) from posts where post_id = ?";
    public static final String checkUserExists = "SELECT 1 FROM users WHERE user_id = ?";
    public static final String isPostBelongsUser = "SELECT 1 FROM posts WHERE post_id = ? AND user_id = ?";
    public static final String unlikePost = "DELETE FROM likes WHERE user_id = ? AND post_id = ?";
    public static final String updateUnlikeCount = "UPDATE posts SET likes_count = likes_count - 1 WHERE post_id = ? AND likes_count > 0";
    public static final String viewPublicPosts = "select p.post_id, p.user_id, p.title, p.content, p.likes_count, p.shares_count, p.created_at, u.name from posts p join users u on p.user_id = u.user_id where p.isPrivate = 0 order by p.created_at desc";
    public static final String addLike = "insert into likes(user_id, post_id) select ?, p.post_id from posts p join users u on p.user_id = u.user_id where p.post_id = ? and (p.isPrivate = 0 or u.user_id = ? or exists (select 1 from follows f where f.follower_id = ? and f.following_id = u.user_id))";
    public static final String addShare = "insert into shares(user_id, post_id) select ?, p.post_id from posts p join users u on p.user_id = u.user_id where p.post_id = ? and (p.isPrivate = 0 or u.user_id = ? or exists (select 1 from follows f where f.follower_id = ? and f.following_id = u.user_id))";
    public static final String editPostTitle = "update posts set title = ? where post_id = ? and user_id = ?";
    public static final String editPostContent = "update posts set content = ? where post_id = ? and user_id = ?";
    public static final String searchByTitle = "select p.post_id, p.user_id, p.title, p.content, p.likes_count, p.shares_count, p.created_at, u.name from posts p join users u on p.user_id = u.user_id where (u.isPrivate = 0 or p.user_id = ? or exists (select 1 from follows f where f.follower_id = ? and f.following_id = p.user_id)) and p.title like ? order by p.created_at desc";
    public static final String searchByAuthor = "select p.post_id, p.user_id, p.title, p.content, p.likes_count, p.shares_count, p.created_at, u.name from posts p join users u on p.user_id = u.user_id where (u.isPrivate = 0 or p.user_id = ? or exists (select 1 from follows f where f.follower_id = ? and f.following_id = p.user_id)) and u.name like ? order by p.created_at desc";
    public static final String mostLikedPosts = "select p.post_id, p.user_id, p.title, p.content, p.likes_count, p.shares_count, p.created_at, u.name from posts p join users u on p.user_id = u.user_id where (p.isPrivate = 0 or p.user_id = ? or exists (select 1 from follows f where f.follower_id = ? and f.following_id = p.user_id)) order by p.likes_count desc, p.created_at desc limit 10";
    public static final String mostSharedPosts = "select p.post_id, p.user_id, p.title, p.content, p.likes_count, p.shares_count, p.created_at, u.name from posts p join users u on p.user_id = u.user_id where (p.isPrivate = 0 or p.user_id = ? or exists (select 1 from follows f where f.follower_id = ? and f.following_id = p.user_id)) order by p.shares_count desc, p.created_at desc limit 10";
//    public static final String trendingPosts = "select p.post_id, p.user_id, p.title, p.content, p.likes_count, p.shares_count, p.created_at, u.name from posts p join users u on p.user_id = u.user_idwhere (u.isPrivate = 0or p.user_id = ?or exists (select 1 from follows fwhere f.follower_id = ?and f.following_id = p.user_id))";
    public static final String searchByWord = "select p.post_id, p.user_id, p.title, p.content, p.likes_count, p.shares_count, p.created_at, u.name from posts p join users u on p.user_id = u.user_id where (p.isPrivate = 0 or p.user_id = ? or exists (select 1 from follows f where f.follower_id = ? and f.following_id = p.user_id)) and (p.title like ? or p.content like ? or u.name like ?) order by p.created_at desc";
    public static final String newToPrevious = "select p.post_id, p.user_id, p.title, p.content, p.likes_count, p.shares_count, p.created_at, u.name from posts p join users u on p.user_id = u.user_id where (p.isPrivate = 0 or p.user_id = ? or exists (select 1 from follows f where f.follower_id = ? and f.following_id = p.user_id)) order by p.created_at desc";
    public static final String previousToNew = "select p.post_id, p.user_id, p.title, p.content, p.likes_count, p.shares_count, p.created_at, u.name from posts p join users u on p.user_id = u.user_id where (p.isPrivate = 0 or p.user_id = ? or exists (select 1 from follows f where f.follower_id = ? and f.following_id = p.user_id)) order by p.created_at asc";
//    public static final String toggleProfile = "update users set isPrivate = not isPrivate where user_id = ?";
//    public static final String checkProfile = "select isPrivate from users where user_id = ?";
    public static final String applyPlan = "insert into accounts(user_id,plan) values(?,?)";
    public static final String getUserId = "select user_id from users where email = ?";
    public static final String getPlan = "select plan from accounts where user_id = ?";
    public static final String numOfPosts = "select count(*) from posts where user_id = ?";
    public static final String togglePostPrivacy = "update posts set isPrivate = not isPrivate where post_id = ? and user_id = ?";
    public static final String checkPostPrivacy = "select isPrivate from posts where post_id = ? and user_id = ?";
    public static final String getPrivatePosts = "select p.post_id, p.user_id, p.title, p.content, p.likes_count, p.shares_count, p.created_at, p.isPrivate, u.name from posts p join users u on p.user_id = u.user_id where p.user_id = ? and p.isPrivate = 1 order by p.created_at desc";
    public static final String searchByDate = "SELECT p.post_id, p.user_id, p.title, p.content, p.likes_count, p.shares_count, p.created_at, u.name FROM posts p JOIN users u ON p.user_id = u.user_id WHERE (p.isPrivate = 0 OR p.user_id = ? OR EXISTS (SELECT 1 FROM follows f WHERE f.follower_id = ? AND f.following_id = p.user_id)) AND DATE(p.created_at) = ? ORDER BY p.created_at DESC";
    public static final String switchPlan = "Update accounts set plan = ? where user_id = ?";

}

