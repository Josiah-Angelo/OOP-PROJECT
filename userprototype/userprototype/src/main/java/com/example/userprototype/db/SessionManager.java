package com.example.userprototype.db;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Paths;

public class SessionManager {
    // Use a local file for persistent auto-login (remember me) to avoid module-info.java changes
    private static final String SESSION_FILE = "session.txt";
    
    // Mock logged-in student (runtime session)
    private static String currentStudentId = "2024-00123";
    private static java.util.Set<String> seenTourUsers = new java.util.HashSet<>();
    private static final String TOUR_FILE = "seen_tours.txt";

    static {
        try {
            java.io.File f = new java.io.File(TOUR_FILE);
            if (f.exists()) {
                seenTourUsers.addAll(java.nio.file.Files.readAllLines(f.toPath()));
            }
        } catch(Exception ignored) {}
    }

    public static boolean hasSeenTour(String studentId) {
        return seenTourUsers.contains(studentId);
    }

    public static void markTourSeen(String studentId) {
        if (seenTourUsers.add(studentId)) {
            try {
                java.nio.file.Files.writeString(java.nio.file.Paths.get(TOUR_FILE), studentId + "\n", 
                        java.nio.file.StandardOpenOption.CREATE, java.nio.file.StandardOpenOption.APPEND);
            } catch(Exception ignored) {}
        }
    }

    public static String getCurrentStudentId() {
        return currentStudentId;
    }

    public static void setCurrentStudentId(String studentId) {
        if (currentStudentId != null && !currentStudentId.equals(studentId)) {
            com.example.userprototype.db.DataStore.updateStudentLoginStatus(currentStudentId, false);
        }
        currentStudentId = studentId;
        if (studentId != null) {
            com.example.userprototype.db.DataStore.updateStudentLoginStatus(studentId, true);
        }
    }

    // Persist login session
    public static void rememberSession(String userType, String id) {
        try {
            Files.writeString(Paths.get(SESSION_FILE), userType + ":" + id);
        } catch (Exception ignored) {}
    }

    public static void clearSession() {
        if (currentStudentId != null) {
            com.example.userprototype.db.DataStore.updateStudentLoginStatus(currentStudentId, false);
            currentStudentId = null;
        }
        try {
            File f = new File(SESSION_FILE);
            if (f.exists()) f.delete();
        } catch (Exception ignored) {}
    }

    public static String[] getRememberedSession() {
        try {
            File f = new File(SESSION_FILE);
            if (f.exists()) {
                String content = Files.readString(f.toPath()).trim();
                String[] parts = content.split(":", 2);
                if (parts.length == 2) {
                    return parts;
                }
            }
        } catch (Exception ignored) {}
        return null;
    }
}
