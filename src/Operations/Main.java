package Operations;

import java.sql.Connection;
import java.sql.SQLException;
import java.time.DateTimeException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.ResolverStyle;
import java.util.InputMismatchException;
import java.util.Scanner;

import DBOperations.LikesSharesDAO;
import DBOperations.PostDAO;
import DBOperations.UsersDAO;
import DBOperations.makeConnection;
import util.TerminalColors;
import util.emailValidation;
import util.passwordHashing;
import util.passwordValidation;

import java.io.Console;
import java.io.FileInputStream;
import java.io.IOException;
import java.util.logging.LogManager;
import java.util.logging.Logger;

public class Main {

    static Scanner input = new Scanner(System.in);

    public static void main(String[] args) throws SQLException {

        try (FileInputStream configFile = new FileInputStream("Config/logging.properties")) {
            LogManager.getLogManager().readConfiguration(configFile);
        } catch (IOException e) {
            System.err.println("Unable to load logging configuration: " + e.getMessage());
        }

        Logger logger = Logger.getLogger(Main.class.getName());

        logger.info("BlogSpace application started");

        System.out.println(TerminalColors.LAVENDER + TerminalColors.BOLD + TerminalColors.ITALIC
                + """

                        [0;97m▄─▄[0;37m [0;97m▄[0;37m   [0;97m▄─▄[0;37m [0;97m▄─▄[0;37m [0;97m▄─▄[0;37m [0;97m▄─▄[0;37m [0;97m▄─▄[0;37m [0;97m▄─▄[0;37m [0;97m▄─▄[0m
                        [0;97;47m▓[0;97m─▌[0;37m [0;97;47m▓[0;37m   [0;97;47m▓[0;37m [0;97;47m▓[0;37m [0;97;47m▓[0;97m─▄[0;37m [0;97m▀─▄[0;37m [0;97;47m▓[0;97m─▀[0;37m [0;97;47m▓[0;97m─[0;97;47m▓[0;37m [0;97;47m▓[0;37m   [0;97;47m▓[0;97m─[0;37m [0m
                        [0;97m▀─▀[0;37m [0;97m▀─▀[0;37m [0;97m▀─▀[0;37m [0;97m▀─▀[0;37m [0;97m▀─▀[0;37m [0;97m▀[0;37m   [0;97m▀[0;37m [0;97m▀[0;37m [0;97m▀─▀[0;37m [0;97m▀─▀[0m"""

                + TerminalColors.RESET);

        Console console = System.console();

        Connection con = makeConnection.createConnection();
        UsersDAO userFunctions = new UsersDAO(con);
        userOperations process = new userOperations(con);
        int firstChoice;
        while (true) {
            showMainMenu();
            try {
                System.out.print(TerminalColors.BRIGHT_YELLOW + "\n\nEnter your choice: " + TerminalColors.RESET);
                firstChoice = input.nextInt();
                input.nextLine();
                try {
                    switch (firstChoice) {
                        case 1:
                            process.viewPosts();
                            break;
                        case 2:
                            System.out.printf("Email : ");
                            String givenEmail = input.next();

                            System.out.printf("Password : ");
                            String givenPassword = "";
                            char[] password = console.readPassword();

                            for (int i = 0; i < password.length; i++) {
                                givenPassword += password[i];
                            }

                            int userId = userFunctions.getId(givenEmail, givenPassword);
                            int userOption;

                            if (userId != -1) {
                                System.out.println(TerminalColors.BRIGHT_GREEN +
                                        "\nSuccessfully Logged In!✅\n" + TerminalColors.RESET);

                                logger.info("User#" + userId + " Logged In!");

                                while (true) {
                                    userMenu();

                                    System.out.print(TerminalColors.BRIGHT_YELLOW +
                                            "Enter your option: " + TerminalColors.RESET);

                                    userOption = input.nextInt();
                                    input.nextLine();

                                    if (userOption == 13) {
                                        System.out.println(TerminalColors.BRIGHT_GREEN + "Logged out successfully! 👋🏻"
                                                + TerminalColors.RESET);
                                        logger.info("User#" + userId + " Logged out Successfully!");
                                        return;
                                    }

                                    if (userOption < 1 || userOption > 13) {
                                        System.out.println(TerminalColors.BRIGHT_RED +
                                                "Invalid option!" + TerminalColors.RESET);
                                        continue;
                                    }

                                    try {
                                        process.chosenOption(userOption, userId);
                                    } catch (Exception e) {
                                        System.out.println("Error: " + e.getMessage());
                                    }
                                }
                            } else {
                                System.out.println(TerminalColors.BRIGHT_RED +
                                        "\nInvalid Credentials!❌\n" + TerminalColors.RESET);
                                logger.severe("Providing Invalid Credentials");
                            }
                            break;
                        case 3:
                            firstLoop: while (true) {
                                System.out.printf("Name : ");
                                String name = input.nextLine();

                                if (!name.equals("")) {
                                    while (true) {

                                        System.out.printf("Email : ");
                                        String email = input.next();

                                        if (!emailValidation.checkMail(email)) {
                                            System.out.printf("Please enter valid email!");
                                        } else {
                                            while (true) {
                                                System.out.printf("Password : ");
                                                String Userpassword = "";
                                                char[] pass = console.readPassword();

                                                for (int i = 0; i < pass.length; i++) {
                                                    Userpassword += pass[i];
                                                }
                                                String hashedPassword = "";
                                                if (passwordValidation.validatePassword(Userpassword)) {
                                                    hashedPassword = passwordHashing.generateSHA256Hash(Userpassword);
                                                    int planChoice = 0;
                                                    while (true) {
                                                        System.out.println("Which plan do you want ?");
                                                        System.out.println("""
                                                                1. Free
                                                                2. Enterprise - ₹2000/year
                                                                """);

                                                        System.out.printf("Enter your choice: ");
                                                        planChoice = input.nextInt();
                                                        input.nextLine();

                                                        if (planChoice < 1 || planChoice > 2) {
                                                            System.out.printf("Invalid choice!");
                                                        } else {
                                                            break;
                                                        }
                                                    }
                                                    String plan = "";
                                                    if (planChoice == 1) {
                                                        plan = "free";
                                                    } else {
                                                        plan = "enterprise";
                                                    }

                                                    User user = new User(name, email, hashedPassword, plan);
                                                    userFunctions.addUser(user);
                                                    int getuserId = userFunctions.getUserId(email);
                                                    userFunctions.applyPlan(getuserId, plan);
                                                    break firstLoop;
                                                } else {
                                                    System.out.println("Please enter strong Password!");
                                                }
                                            }

                                        }

                                        // System.out.println("Hashed Password : " + hashedPassword);
                                        // System.out.println("\nPassword : " + password);

                                        break;
                                    }
                                } else {
                                    System.out.println("Please enter valid email!");
                                }
                            }
                            break;
                        case 4:
                            System.out.printf(TerminalColors.CORAL + "Thanks for visiting us!" + TerminalColors.RESET);
                            return;
                        default:
                            System.out.println(TerminalColors.BRIGHT_RED + "Invalid Option!" + TerminalColors.RESET);
                            break;
                    }
                } catch (Exception e) {
                    System.out.println("Invalid!");
                }
                // break;
            } catch (InputMismatchException e) {
                System.out.println("Invalid Input!");
                input.nextLine();
            }
        }
    }

    public static void showMainMenu() {
        System.out.println(
                TerminalColors.ITALIC + TerminalColors.BOLD + "\n1. View Blogs\n2. SignIn\n3. SignUp\n4. Exit\n"
                        + TerminalColors.RESET);
    }

    public static void userMenu() {
        System.out.println("\n\n" +
                TerminalColors.BOLD + TerminalColors.TEAL +
                "\n                B L O G S P A C E\n" +
                TerminalColors.RESET +

                TerminalColors.BRIGHT_PURPLE +
                "       W R I T E  •  R E A D  •  C O N N E C T\n" +
                TerminalColors.RESET +

                TerminalColors.TEAL +
                "╔═══════════════════════════════════════════════╗\n" +
                "║                                               ║\n" +
                "║  ✦ DISCOVER                                   ║\n" +
                TerminalColors.RESET +
                "║     ◈  1) Explore Blogs                       ║\n" +

                TerminalColors.TEAL +
                "║                                               ║\n" +
                "║  ✦ MANAGE POSTS                               ║\n" +
                TerminalColors.RESET +
                "║     ◈  2) Create Post                         ║\n" +
                "║     ◈  3) My Posts                            ║\n" +
                "║     ◈  4) Edit Post                           ║\n" +
                "║     ◈  5) Delete Post                         ║\n" +

                TerminalColors.TEAL +
                "║                                               ║\n" +
                "║  ✦ MY ACTIVITY                                ║\n" +
                TerminalColors.RESET +
                "║     ◈  6) Liked Posts                         ║\n" +
                "║     ◈  7) Shared Posts                        ║\n" +
                "║     ◈  8) Private Posts                       ║\n" +
                "║     ◈  9) My Plan                             ║\n" +
                "║     ◈  10) Switch Plan                        ║\n" +
                TerminalColors.TEAL +
                "║                                               ║\n" +
                "║  ✦ SOCIAL                                     ║\n" +
                TerminalColors.RESET +
                "║     ◈  11) Followers                          ║\n" +
                "║     ◈  12) Following                          ║\n" +
                TerminalColors.TEAL +
                "║                                               ║\n" +
                TerminalColors.BRIGHT_RED +
                "║     ◈  13) Logout                             ║\n" +
                TerminalColors.RESET +

                TerminalColors.TEAL +
                "║                                               ║\n" +
                "╚═══════════════════════════════════════════════╝\n" +
                TerminalColors.RESET);

    }

}

class userOperations {

    static Scanner input = new Scanner(System.in);

    Connection con;
    PostDAO postFunctions;
    LikesSharesDAO likeShares;
    UsersDAO userFunctions;

    public static final Logger logger = Logger.getLogger(userOperations.class.getName());

    userOperations(Connection con) {
        this.con = con;
        this.postFunctions = new PostDAO(con);
        this.likeShares = new LikesSharesDAO(con);
        ;
        this.userFunctions = new UsersDAO(con);
    }

    public void chosenOption(int option, int userId) throws SQLException {

        if (option == 1) {
            int blogChoice = 0;
            while (true) {
                System.out.printf("""
                        1. View Blogs
                        2. Search Blogs
                        3. Filter
                        4. Exit
                        """);

                System.out.printf("Enter your option : ");
                blogChoice = input.nextInt();

                if (blogChoice < 1 || blogChoice > 4) {
                    System.out.printf("Invalid Option!");
                } else {
                    break;
                }
            }
            if (blogChoice == 1) {
                if (postFunctions.viewAllPosts(userId)) {

                    while (true) {
                        postOptions();

                        System.out.print("Enter your Option: ");
                        int userPostOption = input.nextInt();

                        if (userPostOption < 1 || userPostOption > 10) {
                            System.out.println("Invalid option!");
                            continue;
                        }

                        if (userPostOption == 1) {
                            System.out.print("Enter the post ID: ");
                            int postId = input.nextInt();

                            if (postFunctions.checkPostExists(postId)) {
                                likeShares.likePost(userId, postId);
                            } else {
                                System.out.printf("Post not found!");
                            }

                        } else if (userPostOption == 2) {
                            System.out.printf("Enter the post ID: ");
                            int postId = input.nextInt();

                            if (postFunctions.checkPostExists(postId)) {
                                likeShares.unlikePost(userId, postId);
                            } else {
                                System.out.printf("Post not found!");
                            }
                        } else if (userPostOption == 3) {
                            System.out.print("Enter the post ID: ");
                            int postId = input.nextInt();

                            if (postFunctions.checkPostExists(postId)) {
                                likeShares.sharePost(userId, postId);
                            } else {
                                System.out.printf("Post not found!");
                            }

                        } else if (userPostOption == 4) {

                            System.out.printf("Enter the Post Id: ");
                            int postId = input.nextInt();

                            if (postFunctions.checkPostExists(postId)) {
                                int authorId = postFunctions.getAuthorId(postId, userId);
                                if (authorId == -1) {
                                    System.out.printf("Post not found!");
                                } else if (userId == authorId) {
                                    System.out.printf("You can't follow yourself!");
                                } else {
                                    likeShares.followAuthor(userId, authorId);
                                }
                            } else {
                                System.out.printf("Post not found!");
                            }

                        } else if (userPostOption == 5) {
                            System.out.printf("Enter the Post Id: ");
                            int postId = input.nextInt();

                            if (postFunctions.checkPostExists(postId)) {
                                int authorId = postFunctions.getAuthorId(postId, userId);
                                if (authorId == -1) {
                                    System.out.printf("Post not found!");
                                } else {
                                    likeShares.unfollowAuthor(userId, authorId);
                                }
                            } else {
                                System.out.printf("Post not found!");
                            }
                        } else if (userPostOption == 6) {
                            System.out.printf("Enter Post Id : ");
                            int postId = input.nextInt();

                            if (postFunctions.checkPostExists(postId)) {
                                int authorId = postFunctions.getAuthorId(postId, userId);
                                if (authorId == -1) {
                                    System.out.printf("Post not found!");
                                } else if (authorId == userId) {
                                    System.out.printf("You can't follow yourself!");
                                } else if (likeShares.checkFollowing(userId, authorId)) {
                                    System.out.printf("Yes you are following this author!");
                                } else {
                                    System.out.printf("Author is not followed by you!");
                                }
                            } else {
                                System.out.printf("Post not found!");
                            }
                        } else if (userPostOption == 7) {
                            postFunctions.mostLikedPosts(userId);
                        } else if (userPostOption == 8) {
                            postFunctions.mostSharedPosts(userId);
                        } else if (userPostOption == 9) {

                            System.out.println(TerminalColors.CORAL + """
                                    \n═════════════Yᴏᴜʀ Pᴏsᴛs═════════════\n
                                        """ + TerminalColors.RESET);

                            postFunctions.viewMyPosts(userId);
                            System.out.printf("Enter the postId: ");
                            int postId = input.nextInt();

                            if (postFunctions.checkPostExists(postId)) {
                                if (postFunctions.isOwner(postId, userId)) {
                                    if (postFunctions.checkPostPrivacy(postId, userId) == 1) {
                                        postFunctions.togglePostPrivacy(postId, userId);
                                        System.out.printf("Your post is changed from private to Public!");
                                    } else {
                                        postFunctions.togglePostPrivacy(postId, userId);
                                        System.out.printf("Your post is changed from public to Private!");
                                    }
                                } else {
                                    System.out.printf("Post not found!");
                                }
                            } else {
                                System.out.printf("Post not found!");
                            }
                        }
                        if (userPostOption == 10) {
                            break;
                        }
                    }
                }
            } else if (blogChoice == 2) {
                int searchChoice = 0;
                while (true) {
                    System.out.printf(TerminalColors.ITALIC + """
                            Search by...
                            1. Search by word
                            2. Back
                            """ + TerminalColors.RESET);

                    System.out.printf("Enter your choice : ");
                    searchChoice = input.nextInt();

                    if (searchChoice < 1 || searchChoice > 2) {
                        System.out.printf("Invalid choice");
                    } else {
                        break;
                    }
                }

                if (searchChoice == 1) {
                    System.out.printf("Enter the word to search : ");
                    String word = input.next();
                    if (word.equals("")) {
                        System.out.printf(TerminalColors.RED + "Enter any word!" + TerminalColors.RESET);
                    } else {
                        postFunctions.searchPostByWord(userId, word);
                    }
                }

            } else if (blogChoice == 3) {
                int filterChoice = 0;
                while (true) {
                    System.out.printf(TerminalColors.ITALIC + """
                            Filter by
                            1. Date
                            2. Recents to Old
                            3. Old to Recents
                            4. Back
                            """ + TerminalColors.RESET);

                    System.out.printf("Enter your choice : ");
                    filterChoice = input.nextInt();

                    if (filterChoice < 1 || filterChoice > 4) {
                        System.out.printf("Invalid");
                    } else {
                        break;
                    }
                }

                if (filterChoice == 1) {
                    DateTimeFormatter formatter = DateTimeFormatter.ofPattern("uuuu-MM-dd")
                            .withResolverStyle(ResolverStyle.STRICT);

                    System.out.printf("Enter Date(YYYY-MM-DD): ");
                    String date = input.next();
                    try {
                        LocalDate parseDate = LocalDate.parse(date, formatter);

                        postFunctions.searchByDate(userId, parseDate);
                    } catch (DateTimeException e) {
                        System.out.printf("Invalid date!");
                    }
                } else if (filterChoice == 3) {
                    postFunctions.previousToNew(userId);
                } else if (filterChoice == 2) {
                    postFunctions.newToPrevious(userId);
                }
            }
        } else if (option == 2) {

            String chosenPlan = userFunctions.getPlan(userId);
            int numOfPosts = postFunctions.countPosts(userId);

            if (chosenPlan.equalsIgnoreCase("free") && numOfPosts >= 5) {
                System.out.printf(TerminalColors.ORANGE + """
                        Your post limit reached!
                        Please choose the enterprise version!""" + TerminalColors.RESET);
            } else {
                boolean isPrivate;

                while (true) {
                    System.out.print("Make your post private? (y/n) : ");

                    String makeAsPrivate = input.next();

                    if (makeAsPrivate.equalsIgnoreCase("y")) {
                        isPrivate = true;
                        break;
                    } else if (makeAsPrivate.equalsIgnoreCase("n")) {
                        isPrivate = false;
                        break;
                    } else {
                        System.out.println("Invalid option!");
                    }
                }
                input.nextLine();

                String blogContent = "";
                boolean canPublish = false;
                String title;

                while (true) {

                    System.out.println(TerminalColors.BRIGHT_YELLOW + "Title : " + TerminalColors.RESET);
                    title = input.nextLine();

                    if (!title.equals("")) {
                        while (true) {

                            System.out.printf(
                                    TerminalColors.BRIGHT_YELLOW + "Enter your blog content:" + TerminalColors.RESET);
                            System.out.println("""
                                        (Type "/publish" to finish or "--notsave" to cancel in a new line):
                                    """);

                            StringBuilder content = new StringBuilder();
                            while (true) {
                                String line = input.nextLine();
                                if (line.equalsIgnoreCase("/publish")) {
                                    canPublish = true;
                                    break;
                                } else if (line.equalsIgnoreCase("--notsave")) {
                                    System.out.printf("Process Stopped!");
                                    break;
                                }
                                content.append(line).append("\n");
                            }
                            blogContent = content.toString().trim();

                            if (!blogContent.equals("")) {
                                if (canPublish) {
                                    postFunctions.createPosts(userId, title, blogContent, isPrivate);
                                    break;
                                }
                            } else {
                                System.out.println("Content cannot be empty!");
                            }
                        }
                        break;
                    } else {
                        System.out.println("Title Must not be empty!");
                    }

                }
            }
        } else if (option == 6) {
            likeShares.viewLikedPosts(userId);
        } else if (option == 7) {
            likeShares.viewSharedPosts(userId);
        } else if (option == 3) {
            postFunctions.viewMyPosts(userId);
        } else if (option == 4) {

            while (true) {
                postFunctions.viewMyPosts(userId);
                System.out.printf("""
                        What you would like to edit in your post?
                        1. Title
                        2. Content
                        3. Both
                        4. Back
                        """);

                System.out.printf("\nEnter your option : ");
                int editOption = input.nextInt();
                input.nextLine();

                if (editOption == 4) {
                    break;
                }

                if (editOption < 1 || editOption > 4) {
                    System.out.printf("Invalid Option!");
                } else if (editOption == 3) {

                    System.out.printf("Post id : ");
                    int postId = input.nextInt();
                    input.nextLine();

                    if (postFunctions.checkPostExists(postId) && postFunctions.isOwner(postId, userId)) {

                        String newTitle;
                        boolean canPublish = false;
                        String newContent;

                        while (true) {

                            System.out.println("New title : ");
                            newTitle = input.nextLine();
                            if (!newTitle.equals("")) {
                                while (true) {
                                    System.out.println("""
                                            (Type "/publish" to finish or "--notsave" to cancel in a new line):
                                            """);

                                    StringBuilder content = new StringBuilder();
                                    text: while (true) {
                                        String line = input.nextLine();
                                        if (line.equalsIgnoreCase("/publish")) {
                                            canPublish = true;
                                            break text;
                                        } else if (line.equalsIgnoreCase("--notsave")) {
                                            System.out.printf("Process Stopped!");
                                            break;
                                        }
                                        content.append(line).append("\n");
                                    }
                                    newContent = content.toString().trim();

                                    if (!newContent.equals("")) {
                                        if (canPublish) {
                                            postFunctions.editPost(userId, postId, newTitle, newContent);
                                        }
                                        break;
                                    } else {
                                        System.out.println("Content cannot be empty!");
                                    }
                                }
                                break;
                            } else {
                                System.out.println("Title cannot be empty!");
                            }
                        }
                    } else {
                        System.out.printf("Post not found!");
                    }
                } else if (editOption == 1) {

                    System.out.printf("Post id : ");
                    int postId = input.nextInt();
                    input.nextLine();

                    if (postFunctions.checkPostExists(postId) && postFunctions.isOwner(postId, userId)) {
                        while (true) {
                            System.out.printf("New title : ");
                            String newTitle = input.nextLine();

                            if (!newTitle.equals("")) {
                                postFunctions.editPostByTitle(newTitle, postId, userId);
                                break;
                            } else {
                                System.out.println("Title cannot be empty!");
                            }
                        }
                    } else {
                        System.out.printf("Post not found!");
                    }
                } else if (editOption == 2) {
                    System.out.printf("Post id : ");
                    int postId = input.nextInt();
                    input.nextLine();

                    if (postFunctions.checkPostExists(postId) && postFunctions.isOwner(postId, userId)) {
                        System.out.println("""
                                (Type "/publish" to finish or "--notsave" to cancel in a new line):
                                """);

                        StringBuilder content = new StringBuilder();
                        boolean canPublish = false;
                        String newContent;
                        while (true) {
                            while (true) {
                                String line = input.nextLine();
                                if (line.equalsIgnoreCase("/publish")) {
                                    canPublish = true;
                                    break;
                                } else if (line.equalsIgnoreCase("--notsave")) {
                                    System.out.printf("Process Stopped!");
                                    break;
                                }
                                content.append(line).append("\n");
                            }
                            newContent = content.toString().trim();

                            if (!newContent.equals("")) {
                                if (canPublish) {
                                    postFunctions.editPostByContent(newContent, postId, userId);
                                }
                                break;
                            } else {
                                System.out.println("Content cannot be empty!");
                            }
                        }
                    } else {
                        System.out.printf("Post not found!");
                    }
                }
            }
        } else if (option == 5) {

            System.out.printf("Enter post id to delete : ");
            int postId = input.nextInt();
            input.nextLine();

            postFunctions.deletePost(postId, userId);
        } else if (option == 11) {
            System.out.printf(TerminalColors.BLUE + """
                    \n\n
                    ┏━╸┏━┓╻  ╻  ┏━┓╻ ╻┏━╸┏━┓┏━┓
                    ┣╸ ┃ ┃┃  ┃  ┃ ┃┃╻┃┣╸ ┣┳┛┗━┓
                    ╹  ┗━┛┗━╸┗━╸┗━┛┗┻┛┗━╸╹┗╸┗━┛
                    \n""" + TerminalColors.RESET);

            postFunctions.viewFollowers(userId);
        } else if (option == 12) {
            System.out.println(TerminalColors.BLUE + """
                     \n\n
                     ┏━╸┏━┓╻  ╻  ┏━┓╻ ╻╻┏┓╻┏━╸
                     ┣╸ ┃ ┃┃  ┃  ┃ ┃┃╻┃┃┃┗┫┃╺┓
                     ╹  ┗━┛┗━╸┗━╸┗━┛┗┻┛╹╹ ╹┗━┛
                    \n """ + TerminalColors.RESET);
            postFunctions.viewFollowing(userId);
        }
        // else if (option == 11) {
        // if (userFunctions.checkProfile(userId)){
        // userFunctions.toggleProfile(userId);
        //
        // System.out.printf(TerminalColors.GREEN+TerminalColors.BOLD+TerminalColors.ITALIC+"Your
        // account is changed from Private to Public!"+TerminalColors.RESET);
        // }
        // else {
        // userFunctions.toggleProfile(userId);
        //
        // System.out.printf(TerminalColors.GREEN+TerminalColors.BOLD+TerminalColors.ITALIC+"Your
        // account is changed from Public to Private!"+TerminalColors.RESET);
        // }
        // }
        else if (option == 8) {
            postFunctions.getPrivatePosts(userId);
        } else if (option == 9) {
            System.out.println(TerminalColors.BRIGHT_CYAN + "\n\nYour Plan : " + TerminalColors.RESET
                    + userFunctions.getPlan(userId));
        } else if (option == 10) {
            System.out.println("""
                    Which plan you want to change?
                    1. Free
                    2. EnterPrise
                    \n\n
                    """);

            System.out.println("Enter your option: ");
            int planOption = input.nextInt();

            if (planOption < 1 || planOption > 2) {
                System.out.println("Invalid Option");
            } else {
                String newPlan = "";
                if (planOption == 1) {
                    newPlan = "free";

                } else if (planOption == 2) {
                    newPlan = "enterprise";
                }

                if (!userFunctions.getPlan(userId).equalsIgnoreCase(newPlan)) {
                    userFunctions.switchPlan(newPlan, userId);
                    System.out.println("Your plan changed!");
                } else {
                    System.out.println("Your already in " + userFunctions.getPlan(userId) + " plan!");
                }
            }
        }
    }

    public void viewPosts() {
        postFunctions.viewPublicPosts();
    }

    public void postOptions() {
        System.out.println(TerminalColors.CORAL + "\n\n═════════════════════ Post Options ═════════════════════════\n"
                + TerminalColors.RESET);
        System.out.println(TerminalColors.BRIGHT_WHITE + TerminalColors.ITALIC
                + "\n1. Like Post\n2. Unlike Post\n3. SharePost\n4. Follow Author\n5. Unfollow Author\n6. Check following\n7. Most Liked Posts\n8. Most Shared Posts\n9. Change Post Privacy\n10. Exit"
                + TerminalColors.RESET);
        System.out.printf("\n═══════════════════════════════════════════════\n");

    }
}
