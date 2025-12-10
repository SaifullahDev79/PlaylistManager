package main;

//This class represents ONE song in our playlist.
public class Song {
 // Basic song information (fields / attributes)
 private int songID;
 private String title;
 private String artist;
 private String genre;
 private double duration; // in minutes
 private int playCount;

 // Main constructor used when we create a new song from user input
 public Song(int songID, String title, String artist, String genre, double duration) {
     this.songID = songID;
     this.title = title;
     this.artist = artist;
     this.genre = genre;
     this.duration = duration;
     this.playCount = 0; // new song starts with 0 plays
 }

 // Extra constructor used when loading songs from file (we already know playCount)
 public Song(int songID, String title, String artist, String genre, double duration, int playCount) {
     this.songID = songID;
     this.title = title;
     this.artist = artist;
     this.genre = genre;
     this.duration = duration;
     this.playCount = playCount;
 }

 // Getters (we only need readers, not setters, for this project)
 public int getSongID() {
     return songID;
 }

 public String getTitle() {
     return title;
 }

 public String getArtist() {
     return artist;
 }

 public String getGenre() {
     return genre;
 }

 public double getDuration() {
     return duration;
 }

 public int getPlayCount() {
     return playCount;
 }

 // Every time we play the song, we call this to increase the counter by 1
 public void incrementPlayCount() {
     playCount++;
 }

 // How we want the song to look when we print it in the console
 @Override
 public String toString() {
     return "[" + songID + "] " + title + " - " + artist + " (" + genre + ", " +
             duration + " min, plays: " + playCount + ")";
 }

 // Turn a song into a single line of text so we can save it in a file
 public String toFileString() {
     // Using '|' as separator because it's unlikely to appear in normal text
     return songID + "|" + title + "|" + artist + "|" + genre + "|" + duration + "|" + playCount;
 }

 // Build a Song object again from a single line in the file
 public static Song fromFileString(String line) {
     String[] parts = line.split("\\|");
     if (parts.length != 6) return null;

     int id = Integer.parseInt(parts[0]);
     String title = parts[1];
     String artist = parts[2];
     String genre = parts[3];
     double duration = Double.parseDouble(parts[4]);
     int playCount = Integer.parseInt(parts[5]);

     // Use the constructor that also sets playCount directly
     return new Song(id, title, artist, genre, duration, playCount);
 }
}
