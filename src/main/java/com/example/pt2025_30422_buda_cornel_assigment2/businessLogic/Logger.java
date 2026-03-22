package com.example.pt2025_30422_buda_cornel_assigment2.businessLogic;

import java.io.FileWriter;
import java.io.IOException;
public class Logger {
    private static final String FILE_PATH = "log.txt";
    public static synchronized void log(String message) {
        try (FileWriter fw = new FileWriter(FILE_PATH, true)) {
            fw.write(message + "\n");
        } catch (IOException e) {
            System.err.println("Log error: " + e.getMessage());
        }
    }
}