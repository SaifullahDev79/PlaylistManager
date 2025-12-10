package main;

//Simple generic queue implementation using a circular array.
//We use this for the "Up Next" list of songs.
public class MyQueue<T> {
 private Object[] data;
 private int front; // points to the first element
 private int rear;  // points to the next free index to insert
 private int size;  // how many elements are currently in the queue

 public MyQueue(int capacity) {
     data = new Object[capacity];
     front = 0;
     rear = 0;
     size = 0;
 }

 public boolean isEmpty() {
     return size == 0;
 }

 // If the queue is full, we double the size and rearrange elements from front.
 private void resize() {
     Object[] newData = new Object[data.length * 2];
     for (int i = 0; i < size; i++) {
         newData[i] = data[(front + i) % data.length];
     }
     data = newData;
     front = 0;
     rear = size;
 }

 // Add element at the back of the queue.
 public void enqueue(T value) {
     if (size == data.length) {
         resize();
     }
     data[rear] = value;
     rear = (rear + 1) % data.length;
     size++;
 }

 // Remove and return element from the front of the queue.
 @SuppressWarnings("unchecked")
 public T dequeue() {
     if (isEmpty()) return null;
     T value = (T) data[front];
     data[front] = null; // free the slot
     front = (front + 1) % data.length;
     size--;
     return value;
 }

 // Look at the front element without removing it.
 @SuppressWarnings("unchecked")
 public T peek() {
     if (isEmpty()) return null;
     return (T) data[front];
 }
}
