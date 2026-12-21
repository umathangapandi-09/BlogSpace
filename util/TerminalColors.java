package util;

public class TerminalColors {

    // Reset
    public static final String RESET = "\u001B[0m";

    // Standard Text Colors
    public static final String BLACK = "\u001B[30m";
    public static final String RED = "\u001B[31m";
    public static final String GREEN = "\u001B[32m";
    public static final String YELLOW = "\u001B[33m";
    public static final String BLUE = "\u001B[34m";
    public static final String PURPLE = "\u001B[35m";
    public static final String CYAN = "\u001B[36m";
    public static final String WHITE = "\u001B[37m";

    // Bright / High-Intensity Text Colors
    public static final String GRAY = "\u001B[90m";
    public static final String BRIGHT_RED = "\u001B[91m";
    public static final String BRIGHT_GREEN = "\u001B[92m";
    public static final String BRIGHT_YELLOW = "\u001B[93m";
    public static final String BRIGHT_BLUE = "\u001B[94m";
    public static final String BRIGHT_PURPLE = "\u001B[95m";
    public static final String BRIGHT_CYAN = "\u001B[96m";
    public static final String BRIGHT_WHITE = "\u001B[97m";
    public static final String MAGENTA = "\033[95m";

    // Custom RGB Colors (24-bit True Color)
    public static final String ORANGE = "\u001B[38;2;255;165;0m";
    public static final String PINK = "\u001B[38;2;255;105;180m";
    public static final String TEAL = "\u001B[38;2;0;128;128m";
    public static final String LIME = "\u001B[38;2;50;205;50m";
    public static final String CORAL = "\u001B[38;2;255;127;80m";
    public static final String LAVENDER = "\u001B[38;2;181;126;220m";

    // Background Colors
    public static final String BG_RED = "\u001B[41m";
    public static final String BG_GREEN = "\u001B[42m";
    public static final String BG_YELLOW = "\u001B[43m";
    public static final String BG_BLUE = "\u001B[44m";
    public static final String BG_GOLD = "\u001B[48;2;255;215;0m";

    // Text Styles
    public static final String BOLD = "\u001B[1m";
    public static final String ITALIC = "\u001B[3m";
    public static final String UNDERLINE = "\u001B[4m";
    public static final String STRIKETHROUGH = "\u001B[9m";

    // Helper method for any dynamic RGB color
    public static String rgb(int r, int g, int b) {
        return "\u001B[38;2;" + r + ";" + g + ";" + b + "m";
    }

}
