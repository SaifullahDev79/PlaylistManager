package main;
import java.io.File;
import java.io.PrintWriter;
import java.util.Scanner;

// This is the main class with the menu.
// It connects everything: Playlist, Queue, Stack, HashTable, Sorting, and File I/O.
public class MainApp {

    // Name of the file where we save our playlist
    private static final String SAVE_FILE = "playlist.txt";

    // Core data structures
    private Playlist playlist = new Playlist();             // linked list of songs
    private MyQueue<Song> upNextQueue = new MyQueue<>(10);  // songs that will be played next
    private MyStack<Song> historyStack = new MyStack<>(10); // songs that were already played
    private MyStack<UndoAction> undoStack = new MyStack<>(10); // undo actions (add/remove)
    private SongHashTable hashTable = new SongHashTable(101);  // search by songID

    public static void main(String[] args) {
        MainApp app = new MainApp();
        app.loadFromFileOnStart();  // Try to load existing playlist when program starts
        app.runMenu();
    }

    // Main menu loop
    private void runMenu() {
        Scanner sc = new Scanner(System.in);
        int choice;

        do {
            printMenu();
            System.out.print("Enter your choice: ");

            // Handle non-integer input safely
            while (!sc.hasNextInt()) {
                System.out.print("Please enter a number from the menu: ");
                sc.next();
            }

            choice = sc.nextInt();
            sc.nextLine(); // consume leftover newline

            switch (choice) {
                case 1:
                    addNewSong(sc);
                    break;
                case 2:
                    removeSong(sc);
                    break;
                case 3:
                    viewPlaylist();
                    break;
                case 4:
                    playNextSong();
                    break;
                case 5:
                    viewPlaybackHistory();
                    break;
                case 6:
                    undoLastAction();
                    break;
                case 7:
                    searchSong(sc);
                    break;
                case 8:
                    viewSortedPlaylist(sc);
                    break;
                case 9:
                    savePlaylistToFile();
                    break;
                case 10:
                    System.out.println("Exiting... Goodbye!");
                    break;
                default:
                    System.out.println("Invalid choice. Please choose between 1 and 10.");
            }
            System.out.println();
        } while (choice != 10);

        sc.close();
    }

    // Just prints menu options
    private void printMenu() {
        System.out.println("This is Saif's Playlist Manager");
        System.out.println("1. Add a new song");
        System.out.println("2. Remove a song");
        System.out.println("3. View current playlist");
        System.out.println("4. Play next song");
        System.out.println("5. View playback history");
        System.out.println("6. Undo last action");
        System.out.println("7. Search for a song");
        System.out.println("8. View playlist (sorted)");
        System.out.println("9. Save playlist to file");
        System.out.println("10. Exit");
    }

    // Option 1: Ask user for song details and add it to playlist and hash table.
    private void addNewSong(Scanner sc) {
        try {
            System.out.print("Enter song ID (integer): ");
            int id = Integer.parseInt(sc.nextLine());

            System.out.print("Enter title: ");
            String title = sc.nextLine();

            System.out.print("Enter artist: ");
            String artist = sc.nextLine();

            System.out.print("Enter genre: ");
            String genre = sc.nextLine();

            System.out.print("Enter duration in minutes (e.g., 3.5): ");
            double duration = Double.parseDouble(sc.nextLine());

            Song song = new Song(id, title, artist, genre, duration);
            int indexWhereAdded = playlist.getSize(); // will be added at the end
            playlist.addSong(song);
            hashTable.put(id, song);

            // Record undo information (we added a song at index indexWhereAdded)
            undoStack.push(new UndoAction(UndoAction.ActionType.ADD, song, indexWhereAdded));

            System.out.println("Song added to playlist.");
        } catch (NumberFormatException e) {
            System.out.println("Invalid number input. Song not added.");
        }
    }

    // Option 2: Remove a song by its ID.
    private void removeSong(Scanner sc) {
        System.out.print("Enter song ID to remove: ");
        String line = sc.nextLine();
        try {
            int id = Integer.parseInt(line);

            Playlist.RemovedSongInfo info = playlist.removeSongById(id);
            if (info == null) {
                System.out.println("Song with that ID not found in playlist.");
            } else {
                hashTable.remove(id);

                // Record undo information (we removed this song from index info.index)
                undoStack.push(new UndoAction(UndoAction.ActionType.REMOVE, info.song, info.index));

                System.out.println("Removed: " + info.song);
            }
        } catch (NumberFormatException e) {
            System.out.println("Invalid ID (not an integer).");
        }
    }

    // Option 3: Display the whole playlist.
    private void viewPlaylist() {
        System.out.println("=== Current Playlist ===");
        playlist.display();
    }

    // Helper: when UpNext queue is empty, load all songs from playlist into it.
    private void refillUpNextFromPlaylist() {
        Song[] songs = playlist.toArray();
        for (Song s : songs) {
            upNextQueue.enqueue(s);
        }
    }

    // Option 4: "Play" the next song from the queue.
    private void playNextSong() {
        if (upNextQueue.isEmpty()) {
            if (playlist.getSize() == 0) {
                System.out.println("Playlist is empty. Add songs first.");
                return;
            }
            System.out.println("Up Next queue is empty. Loading all songs from playlist into Up Next...");
            refillUpNextFromPlaylist();
        }

        Song next = upNextQueue.dequeue();
        if (next != null) {
            next.incrementPlayCount();   // increase play count
            historyStack.push(next);     // add to history
            System.out.println("Now playing: " + next);
        } else {
            System.out.println("No songs to play.");
        }
    }

    // Option 5: Show playback history without destroying it.
    private void viewPlaybackHistory() {
        if (historyStack.isEmpty()) {
            System.out.println("Playback history is empty.");
            return;
        }

        // To print history and still keep it, we use a temporary stack.
        MyStack<Song> temp = new MyStack<>(10);
        System.out.println("=== Playback History (most recent first) ===");

        // Pop from main history into temp and print
        while (!historyStack.isEmpty()) {
            Song s = historyStack.pop();
            System.out.println(s);
            temp.push(s);
        }

        // Put everything back so we don't lose history.
        while (!temp.isEmpty()) {
            historyStack.push(temp.pop());
        }
    }

    // Option 6: Undo the last add or remove.
    private void undoLastAction() {
        if (undoStack.isEmpty()) {
            System.out.println("No actions to undo.");
            return;
        }

        UndoAction action = undoStack.pop();

        if (action.getType() == UndoAction.ActionType.ADD) {
            // Undo ADD: remove the song from the index where it was inserted.
            Song removed = playlist.removeSongAtIndex(action.getIndex());
            if (removed != null) {
                hashTable.remove(removed.getSongID());
                System.out.println("Undo: removed song that was added: " + removed);
            } else {
                System.out.println("Undo failed: couldn't find song at that index.");
            }

        } else if (action.getType() == UndoAction.ActionType.REMOVE) {
            // Undo REMOVE: re-insert song at the original index.
            playlist.addSongAt(action.getSong(), action.getIndex());
            hashTable.put(action.getSong().getSongID(), action.getSong());
            System.out.println("Undo: restored song that was removed: " + action.getSong());
        }
    }

    // Option 7: Search for a song either by ID (hash table) or by title (linked list).
    private void searchSong(Scanner sc) {
        System.out.println("Search by: 1) ID  2) Title");
        System.out.print("Enter choice: ");
        String choiceLine = sc.nextLine();

        if ("1".equals(choiceLine)) {
            // Search by ID using hash table (fast)
            System.out.print("Enter ID: ");
            try {
                int id = Integer.parseInt(sc.nextLine());
                Song s = hashTable.get(id);
                if (s == null) {
                    System.out.println("No song found with that ID.");
                } else {
                    System.out.println("Found: " + s);
                }
            } catch (NumberFormatException e) {
                System.out.println("Invalid ID (not an integer).");
            }

        } else if ("2".equals(choiceLine)) {
            // Search by title using linear traversal in linked list
            System.out.print("Enter title: ");
            String title = sc.nextLine();
            Song s = playlist.searchByTitle(title);
            if (s == null) {
                System.out.println("No song found with that title.");
            } else {
                System.out.println("Found: " + s);
            }

        } else {
            System.out.println("Invalid search option.");
        }
    }

    // Option 8: Show playlist sorted by chosen field and algorithm.
    private void viewSortedPlaylist(Scanner sc) {
        if (playlist.getSize() == 0) {
            System.out.println("Playlist is empty.");
            return;
        }

        // Get a copy of playlist as array so sorting does not change original order.
        Song[] arr = playlist.toArray();

        System.out.println("Sort by: 1) Title  2) Artist  3) Play count");
        System.out.print("Enter choice: ");
        String fieldChoice = sc.nextLine();

        Sorting.SortField field;
        if ("1".equals(fieldChoice)) {
            field = Sorting.SortField.TITLE;
        } else if ("2".equals(fieldChoice)) {
            field = Sorting.SortField.ARTIST;
        } else if ("3".equals(fieldChoice)) {
            field = Sorting.SortField.PLAYCOUNT;
        } else {
            System.out.println("Invalid field choice.");
            return;
        }

        System.out.println("Algorithm: 1) Bubble sort  2) Quick sort");
        System.out.print("Enter choice: ");
        String algoChoice = sc.nextLine();

        if ("1".equals(algoChoice)) {
            Sorting.bubbleSort(arr, field);
        } else if ("2".equals(algoChoice)) {
            Sorting.quickSort(arr, field);
        } else {
            System.out.println("Invalid algorithm choice.");
            return;
        }

        System.out.println("=== Sorted Playlist (does not change original order) ===");
        for (int i = 0; i < arr.length; i++) {
            System.out.println((i + 1) + ". " + arr[i]);
        }
    }

    // Option 9: Save playlist to file.
    private void savePlaylistToFile() {
        try {
            PrintWriter out = new PrintWriter(SAVE_FILE);
            Song[] arr = playlist.toArray();

            for (Song s : arr) {
                out.println(s.toFileString());
            }
            out.close();
            System.out.println("Playlist saved to file: " + SAVE_FILE);
        } catch (Exception e) {
            System.out.println("Error saving playlist: " + e.getMessage());
        }
    }

    // Automatically load playlist from file when program starts (if file exists).
    private void loadFromFileOnStart() {
        File file = new File(SAVE_FILE);
        if (!file.exists()) {
            // No file yet, probably first time running the program.
            return;
        }

        try {
            Scanner fileScanner = new Scanner(file);
            int loadedCount = 0;

            while (fileScanner.hasNextLine()) {
                String line = fileScanner.nextLine();
                Song s = Song.fromFileString(line);
                if (s != null) {
                    playlist.addSong(s);
                    hashTable.put(s.getSongID(), s);
                    loadedCount++;
                }
            }
            fileScanner.close();
            System.out.println("Loaded " + loadedCount + " song(s) from " + SAVE_FILE);
        } catch (Exception e) {
            System.out.println("Error loading playlist: " + e.getMessage());
        }
    }
}
