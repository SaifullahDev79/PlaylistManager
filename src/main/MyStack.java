package main;

//Simple generic stack implementation using an array.
//We use this for:
//1) Playback history (stack of Songs)
//2) Undo actions (stack of UndoAction)
public class MyStack<T> {
 private Object[] data; // we can't create generic arrays directly, so we use Object[]
 private int top;       // index of the top element in the stack

 public MyStack(int capacity) {
     data = new Object[capacity];
     top = -1; // -1 means "empty"
 }

 public boolean isEmpty() {
     return top == -1;
 }

 // Push a new element on top of the stack.
 public void push(T value) {
     // If the array is full, we resize it (double the size).
     if (top == data.length - 1) {
         Object[] newData = new Object[data.length * 2];
         for (int i = 0; i < data.length; i++) {
             newData[i] = data[i];
         }
         data = newData;
     }
     top++;
     data[top] = value;
 }

 // Remove and return the top element of the stack.
 // If stack is empty, return null.
 @SuppressWarnings("unchecked")
 public T pop() {
     if (isEmpty()) return null;
     T value = (T) data[top];
     data[top] = null; // optional: clear reference
     top--;
     return value;
 }

 // Just look at the top element without removing it.
 @SuppressWarnings("unchecked")
 public T peek() {
     if (isEmpty()) return null;
     return (T) data[top];
 }
}
