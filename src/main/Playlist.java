package main;

//This class is our custom linked list that stores Song objects.
//We are NOT using ArrayList or LinkedList from Java, only our own.
public class Playlist {

 // Inner Node class: one node = one song + pointer to next node
 private static class Node {
     Song song;
     Node next;

     Node(Song song) {
         this.song = song;
     }
 }

 private Node head; // first node in the list
 private int size;  // how many songs are in the playlist

 public Playlist() {
     head = null;
     size = 0;
 }

 public int getSize() {
     return size;
 }

 // Public method: add song at the END of the playlist
 public void addSong(Song song) {
     addSongAt(song, size); // adding at position size means "after the last element"
 }

 // Add song at a specific index (0 to size).
 // Example: index = 0 -> insert at start, index = size -> insert at end.
 public void addSongAt(Song song, int index) {
     if (index < 0 || index > size) {
         System.out.println("Invalid index. Adding at the end instead.");
         index = size;
     }

     Node newNode = new Node(song);

     // Case 1: insert at the head (front of list)
     if (index == 0) {
         newNode.next = head;
         head = newNode;
     } else {
         // Case 2: insert somewhere after the head
         Node prev = getNode(index - 1); // node before the position where we insert
         newNode.next = prev.next;
         prev.next = newNode;
     }
     size++;
 }

 // Helper method: returns the node at a given index (0-based)
 // We use this a lot: to insert, remove, etc.
 private Node getNode(int index) {
     Node curr = head;
     for (int i = 0; i < index && curr != null; i++) {
         curr = curr.next;
     }
     return curr;
 }

 // This small class is just a "bundle" to return both the removed song and its original index.
 public static class RemovedSongInfo {
     public Song song;
     public int index;

     public RemovedSongInfo(Song song, int index) {
         this.song = song;
         this.index = index;
     }
 }

 // Remove song by its songID.
 // Returns info about the removed song (so we can undo it later).
 public RemovedSongInfo removeSongById(int songID) {
     if (head == null) return null; // empty playlist

     Node curr = head;
     Node prev = null;
     int index = 0;

     // Normal linked list traversal, look for matching songID
     while (curr != null) {
         if (curr.song.getSongID() == songID) {
             // If we are removing the head
             if (prev == null) {
                 head = curr.next;
             } else {
                 prev.next = curr.next;
             }
             size--;
             return new RemovedSongInfo(curr.song, index);
         }
         prev = curr;
         curr = curr.next;
         index++;
     }
     // Song not found
     return null;
 }

 // Remove song based on its position in the list (0-based index)
 // Used when we undo an ADD.
 public Song removeSongAtIndex(int index) {
     if (index < 0 || index >= size) return null;

     Node removed;
     if (index == 0) {
         removed = head;
         head = head.next;
     } else {
         Node prev = getNode(index - 1);
         removed = prev.next;
         prev.next = removed.next;
     }
     size--;
     return removed.song;
 }

 // Print the whole playlist in order.
 public void display() {
     if (head == null) {
         System.out.println("Playlist is empty.");
         return;
     }
     Node curr = head;
     int index = 0;
     while (curr != null) {
         System.out.println((index + 1) + ". " + curr.song);
         curr = curr.next;
         index++;
     }
 }

 // Linear search by title (case-insensitive).
 // This is our "backup" search if we don't want to use hash table.
 public Song searchByTitle(String title) {
     Node curr = head;
     while (curr != null) {
         if (curr.song.getTitle().equalsIgnoreCase(title)) {
             return curr.song;
         }
         curr = curr.next;
     }
     return null;
 }

 // Convert the linked list into an array.
 // We use this for sorting and for saving the playlist to file.
 public Song[] toArray() {
     Song[] arr = new Song[size];
     Node curr = head;
     int i = 0;
     while (curr != null) {
         arr[i++] = curr.song;
         curr = curr.next;
     }
     return arr;
 }

 // Remove everything from the playlist.
 public void clear() {
     head = null;
     size = 0;
 }

 // Add all songs from an array back into this playlist.
 // Useful if we ever want to rebuild from a sorted array.
 public void addAllFromArray(Song[] arr) {
     for (Song s : arr) {
         addSong(s);
     }
 }
}
