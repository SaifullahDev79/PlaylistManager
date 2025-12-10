package main;

//This is a very simple hash table for mapping songID -> Song.
//We use linear probing (if a slot is taken, move to the next one).
public class SongHashTable {
 private int[] keys;
 private Song[] values;
 private boolean[] used; // true if this slot has ever been used
 private int capacity;

 public SongHashTable(int capacity) {
     this.capacity = capacity;
     keys = new int[capacity];
     values = new Song[capacity];
     used = new boolean[capacity];
 }

 // Basic hash function: keeps index in bounds
 private int hash(int key) {
     return Math.abs(key) % capacity;
 }

 // Insert or update a key-value pair (songID -> Song).
 public void put(int key, Song value) {
     int idx = hash(key);
     int start = idx;

     do {
         // If this slot is empty OR it's the same key, we can use it.
         if (!used[idx] || keys[idx] == key) {
             keys[idx] = key;
             values[idx] = value;
             used[idx] = true;
             return;
         }
         // Otherwise, move to next slot (linear probing)
         idx = (idx + 1) % capacity;
     } while (idx != start);

     System.out.println("HashTable is full, cannot insert song with ID: " + key);
 }

 // Get the Song for a given songID.
 public Song get(int key) {
     int idx = hash(key);
     int start = idx;

     do {
         if (!used[idx]) {
             // If we reach an unused slot, key is definitely not in table
             return null;
         }
         if (keys[idx] == key) {
             return values[idx];
         }
         idx = (idx + 1) % capacity;
     } while (idx != start);

     return null; // not found
 }

 // Remove a song by its ID (simple version).
 public void remove(int key) {
     int idx = hash(key);
     int start = idx;

     do {
         if (!used[idx]) {
             // not found
             return;
         }
         if (keys[idx] == key) {
             used[idx] = false;
             values[idx] = null;
             return;
         }
         idx = (idx + 1) % capacity;
     } while (idx != start);
 }
}
