package Operations;

import java.sql.Timestamp;

public class Post {


    String content;
    String title;
    int userId;
    int likes;
    int shares;
    int postId;
    String name;
    Timestamp createAt;
    boolean isPostPrivate;

    public Post(int postId, String name, String content, String title, int likes, int shares, Timestamp createdAt,boolean isPostPrivate) {
        this.postId = postId;
        this.name = name;
        this.content = content;
        this.title = title;
        this.likes = likes;
        this.shares = shares;
        this.createAt = createdAt;
        this.isPostPrivate = isPostPrivate;
    }

    public int getUserId() {
        return userId;
    }


    public int getLikes() {
        return likes;
    }

    public int getShares() {
        return shares;
    }

    public String getContent() {
        return content;
    }

    public String getTitle() {
        return title;
    }

    public void setContent(String content) {
        this.content = content;
    }


    public void setTitle(String title) {
        this.title = title;
    }

    public int getPostId() {
        return postId;
    }

    public String getName() {
        return name;
    }

    public Timestamp getCreateAt() {
        return createAt;
    }

    public boolean isPostPrivate() {
        return isPostPrivate;
    }

}
