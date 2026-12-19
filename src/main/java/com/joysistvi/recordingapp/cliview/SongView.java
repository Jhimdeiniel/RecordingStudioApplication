package com.joysistvi.recordingapp.cliview;

import com.joysistvi.recordingapp.model.Song;
import com.joysistvi.recordingapp.service.SongService;

import java.util.List;
import java.util.Scanner;

public class SongView {
    private final SongService songService;
    private final Scanner scanner;

    public SongView(SongService songService, Scanner scanner) {
        this.songService = songService;
        this.scanner = scanner;
    }

    public void handleMenu() {
        while (true) {
            System.out.println("\n=== SONG MANAGEMENT ===");
            System.out.println("1. View All Active Songs");
            System.out.println("2. Create Song");
            System.out.println("3. Update Song");
            System.out.println("4. Search Songs");
            System.out.println("5. Archive Song");
            System.out.println("6. Restore Song");
            System.out.println("7. Delete Song");
            System.out.println("0. Back");

            int choice = promptForInt("Choose an option: ");
            switch (choice) {
                case 1:
                    displayAllSongs();
                    pressEnterToContinue();
                    break;
                case 2:
                    promptCreateSong();
                    pressEnterToContinue();
                    break;
                case 3:
                    promptUpdateSong();
                    pressEnterToContinue();
                    break;
                case 4:
                    promptSearchSongs();
                    pressEnterToContinue();
                    break;
                case 5:
                    promptArchiveSong();
                    pressEnterToContinue();
                    break;
                case 6:
                    promptRestoreSong();
                    pressEnterToContinue();
                    break;
                case 7:
                    promptDeleteSong();
                    pressEnterToContinue();
                    break;
                case 0:
                    return;
                default:
                    System.out.println("Invalid option. Please try again.");
                    pressEnterToContinue();
                    break;
            }
        }
    }

    public void displayAllSongs() {
        printSongTable("----- Active Songs -----", songService.getAllActiveSongs(),
                "No active songs found.");
    }

    public void displayArchivedSongs() {
        printSongTable("----- Archived Songs -----", songService.getAllArchivedSongs(),
                "No archived songs found.");
    }

    public void promptCreateSong() {
        System.out.println("\n=== CREATE Song ===");
        System.out.print("Enter song title: ");
        String title = scanner.nextLine();
        System.out.print("Enter genre: ");
        String genre = scanner.nextLine();
        System.out.print("Enter length (e.g. 3:45): ");
        String length = scanner.nextLine();
        int albumId = promptForInt("Enter album ID: ");

        boolean created = songService.createSong(title, genre, length, albumId);
        if (created) {
            System.out.println("Song '" + title.trim() + "' created successfully!");
        } else {
            System.out.println("Failed to create song.");
        }
    }

    public void promptUpdateSong() {
        System.out.println("\n=== UPDATE Song ===");
        displayAllSongs();
        int id = promptForInt("Enter song ID to update: ");

        Song current = songService.getSongById(id);
        if (current == null) {
            System.out.println("Song not found or invalid ID.");
            return;
        }

        String title = promptKeepCurrent("title", current.getTitle());
        String genre = promptKeepCurrent("genre", current.getGenre());
        String length = promptKeepCurrent("length", current.getLength());
        int albumId = promptForOptionalInt("Enter new album ID (press Enter to keep current ["
                + current.getAlbumId() + "]): ", current.getAlbumId());

        boolean updated = songService.updateSong(id, title, genre, length, albumId);
        if (updated) {
            System.out.println("Song updated successfully!");
            displayAllSongs();
        } else {
            System.out.println("No song updated (check ID or input).");
        }
    }

    public void promptDeleteSong() {
        System.out.println("\n=== DELETE Song ===");
        displayAllSongs();
        int id = promptForInt("Enter song ID to delete: ");

        boolean deleted = songService.deleteSong(id);
        if (deleted) {
            System.out.println("Song ID " + id + " deleted successfully!");
        } else {
            System.out.println("No song deleted (check ID or input).");
        }
    }

    public void promptArchiveSong() {
        System.out.println("\n=== ARCHIVE Song ===");
        displayAllSongs();
        int id = promptForInt("Enter song ID to archive: ");

        boolean archived = songService.archiveSong(id);
        if (archived) {
            System.out.println("Song ID " + id + " archived successfully!");
        } else {
            System.out.println("No song archived (check ID or input).");
        }
    }

    public void promptRestoreSong() {
        System.out.println("\n=== RESTORE Song ===");
        List<Song> archived = songService.getAllArchivedSongs();
        if (archived == null || archived.isEmpty()) {
            System.out.println("There are no archived songs to restore.");
            return;
        }
        printSongTable("----- Archived Songs -----", archived, "No archived songs found.");

        int id = promptForInt("Enter song ID to restore: ");
        boolean restored = songService.restoreSong(id);
        if (restored) {
            System.out.println("Song ID " + id + " restored successfully!");
        } else {
            System.out.println("No archived song restored (check ID or input).");
        }
    }

    public void promptSearchSongs() {
        System.out.println("\n=== SEARCH Songs ===");
        System.out.print("Enter search keyword: ");
        String keyword = scanner.nextLine();

        List<Song> matches = songService.searchSongs(keyword);
        printSongTable("----- Search Results (Keyword: '" + keyword.trim() + "') -----",
                matches, "No matching active songs found.");
    }

    private void printSongTable(String header, List<Song> songs, String emptyMessage) {
        String border = "+------+---------------------------+--------------+--------+---------------------------+";

        System.out.println("\n" + header);
        System.out.println(border);
        System.out.printf("| %-4s | %-25s | %-12s | %-6s | %-25s |%n", "ID", "Title", "Genre", "Length", "Album");
        System.out.println(border);

        if (songs == null || songs.isEmpty()) {
            System.out.printf("| %-87s |%n", truncate(emptyMessage, 87));
            System.out.println(border);
            return;
        }

        for (Song song : songs) {
            System.out.printf("| %-4d | %-25s | %-12s | %-6s | %-25s |%n",
                    song.getId(),
                    truncate(song.getTitle(), 25),
                    truncate(song.getGenre(), 12),
                    truncate(song.getLength(), 6),
                    truncate(song.getAlbumName(), 25));
        }
        System.out.println(border);
    }

    private String promptKeepCurrent(String fieldName, String currentValue) {
        System.out.print("Enter new " + fieldName + " (press Enter to keep current [" + currentValue + "]): ");
        String input = scanner.nextLine().trim();
        return input.isEmpty() ? currentValue : input;
    }

    private String truncate(String text, int maxLength) {
        if (text == null) {
            return "";
        }
        if (text.length() <= maxLength) {
            return text;
        }
        return text.substring(0, maxLength - 3) + "...";
    }

    private void pressEnterToContinue() {
        System.out.print("\nPress Enter to continue...");
        scanner.nextLine();
    }

    private int promptForInt(String promptMessage) {
        while (true) {
            System.out.print(promptMessage);
            String input = scanner.nextLine().trim();
            try {
                return Integer.parseInt(input);
            } catch (NumberFormatException e) {
                System.out.println("Invalid input. Please enter a valid number.");
            }
        }
    }

    private int promptForOptionalInt(String promptMessage, int currentValue) {
        while (true) {
            System.out.print(promptMessage);
            String input = scanner.nextLine().trim();
            if (input.isEmpty()) {
                return currentValue;
            }
            try {
                return Integer.parseInt(input);
            } catch (NumberFormatException e) {
                System.out.println("Invalid input. Please enter a valid number.");
            }
        }
    }
}