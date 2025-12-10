package main;

//This class contains only static methods to sort arrays of Song objects.
//We support:
//- Sorting by title
//- Sorting by artist
//- Sorting by play count
//And we implement two algorithms: Bubble Sort and Quick Sort.
public class Sorting {

 public enum SortField {
     TITLE,
     ARTIST,
     PLAYCOUNT
 }

 // Helper method that compares two songs based on the chosen field.
 private static int compare(Song a, Song b, SortField field) {
     switch (field) {
         case TITLE:
             return a.getTitle().compareToIgnoreCase(b.getTitle());
         case ARTIST:
             return a.getArtist().compareToIgnoreCase(b.getArtist());
         case PLAYCOUNT:
             return Integer.compare(a.getPlayCount(), b.getPlayCount());
         default:
             return 0; // should not happen
     }
 }

 // Bubble sort: simple but slower (good to show understanding).
 public static void bubbleSort(Song[] arr, SortField field) {
     int n = arr.length;
     boolean swapped;

     for (int i = 0; i < n - 1; i++) {
         swapped = false;
         for (int j = 0; j < n - 1 - i; j++) {
             if (compare(arr[j], arr[j + 1], field) > 0) {
                 // swap arr[j] and arr[j + 1]
                 Song temp = arr[j];
                 arr[j] = arr[j + 1];
                 arr[j + 1] = temp;
                 swapped = true;
             }
         }
         // If we didn't swap anything in this pass, the array is already sorted
         if (!swapped) break;
     }
 }

 // Quick sort: faster on average than bubble sort.
 public static void quickSort(Song[] arr, SortField field) {
     quickSortHelper(arr, 0, arr.length - 1, field);
 }

 private static void quickSortHelper(Song[] arr, int low, int high, SortField field) {
     if (low < high) {
         int p = partition(arr, low, high, field);
         quickSortHelper(arr, low, p - 1, field);
         quickSortHelper(arr, p + 1, high, field);
     }
 }

 // Partition method for quick sort (Lomuto partition scheme).
 private static int partition(Song[] arr, int low, int high, SortField field) {
     Song pivot = arr[high]; // choose the last element as pivot
     int i = low - 1;        // index of smaller element

     for (int j = low; j < high; j++) {
         if (compare(arr[j], pivot, field) <= 0) {
             i++;
             // swap arr[i] and arr[j]
             Song temp = arr[i];
             arr[i] = arr[j];
             arr[j] = temp;
         }
     }

     // place pivot in the correct spot
     Song temp = arr[i + 1];
     arr[i + 1] = arr[high];
     arr[high] = temp;
     return i + 1;
 }
}
