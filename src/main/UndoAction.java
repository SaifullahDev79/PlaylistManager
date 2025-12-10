package main;

//This class represents ONE undoable action.
//For now we only undo ADD and REMOVE.
public class UndoAction {
 public enum ActionType {
     ADD,    // a song was added
     REMOVE  // a song was removed
 }

 private ActionType type;
 private Song song;
 private int index; // position in playlist where action happened

 public UndoAction(ActionType type, Song song, int index) {
     this.type = type;
     this.song = song;
     this.index = index;
 }

 public ActionType getType() {
     return type;
 }

 public Song getSong() {
     return song;
 }

 public int getIndex() {
     return index;
 }
}
