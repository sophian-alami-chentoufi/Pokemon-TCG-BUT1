package fr.umontpellier.iut.ui;

public class Utils {
    public static String getCommand(String message) {
        return message.split(":")[0];
    }

    public static String getArgument(String message) {
        return message.split(":")[1];
    }
}
