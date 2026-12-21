package util;

import java.sql.Timestamp;
import java.time.format.DateTimeFormatter;

public class dateFormatting {

    public static String formatDate(Timestamp inputDate){
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        return inputDate.toLocalDateTime().format(formatter);
    }
}
