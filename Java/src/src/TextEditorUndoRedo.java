

//void addText(int row, int column, String text)
//void deleteText(int row, int startColumn, int length)
//void undo()
//void redo()
//String readLine(int row)

import java.util.ArrayList;
import java.util.List;
import java.util.Stack;

class TextDocument{
    private List<StringBuilder>textRows;

    public TextDocument() {
        this.textRows = new ArrayList<>();
    }
    public void insert(int row,int col,String text){
        if(row>=textRows.size()){
           textRows.add(new StringBuilder());
        }
        textRows.get(row).insert(col,text);
    }
    public String delete(int row, int startColumn, int length){
        if(row<0 || row>=textRows.size()) return null;
        String deletedText = textRows.get(row).substring(startColumn,startColumn+length);
        textRows.get(row).delete(startColumn,startColumn+length);
        return deletedText;
    }
    public String readLine(int row){
        if(row<0 || row>=textRows.size()) return "";
        return textRows.get(row).toString();
    }
}

interface Command{
    void execute();
    void undo();
}

class AddTextCommand implements Command{
    private TextDocument textDocument;
    private int row;
    private int col;
    private String text;

    public AddTextCommand(TextDocument textDocument, int row, int col, String text) {
        this.textDocument = textDocument;
        this.row = row;
        this.col = col;
        this.text = text;
    }

    @Override
    public void execute() {
        textDocument.insert(row,col,text);
    }

    @Override
    public void undo() {
        textDocument.delete(row,col,text.length());
    }
}

class DeleteTextCommand implements Command{
    private TextDocument textDocument;
    private int row;
    private int col;
    private int length;
    private String deletedText;
    public DeleteTextCommand(TextDocument textDocument, int row, int col, int length) {
        this.textDocument = textDocument;
        this.row = row;
        this.col = col;
        this.length = length;
        deletedText = null;
    }

    @Override
    public void execute() {
        deletedText = textDocument.delete(row,col,length);
    }

    @Override
    public void undo() {
      if(deletedText==null){
          return ;
      }
      textDocument.insert(row,col,deletedText);
    }
}


class TexEditor{
    private TextDocument textDocument;
    private Stack<Command>undoStack;
    private Stack<Command>redoStack;
    public TexEditor(TextDocument textDocument) {
        this.textDocument = textDocument;
        this.undoStack = new Stack<>();
        this.redoStack = new Stack<>();
    }
    public void addText(int row, int column, String text){
        Command cmd = new AddTextCommand(textDocument,row,column,text);
        cmd.execute();
        undoStack.add(cmd);
        redoStack.clear();
    }
   public void deleteText(int row, int startColumn, int length){
        Command cmd = new DeleteTextCommand(textDocument,row,startColumn,length);
        cmd.execute();
       undoStack.add(cmd);
       redoStack.clear();
   }
   public void undo(){
        Command cmd = undoStack.peek();
        cmd.undo();
        redoStack.add(cmd);
   }
   public void redo(){
        Command cmd = redoStack.peek();
        cmd.execute();
        undoStack.add(cmd);
   }
   public String readLine(int row){
        return textDocument.readLine(row);
   }

}



void main(){
    TextDocument textDocument = new TextDocument();
    TexEditor texEditor = new TexEditor(textDocument);
    texEditor.addText(0,0,"Hello There");
    texEditor.addText(1,0,"Hi There");

    System.out.println(texEditor.readLine(0));

    texEditor.deleteText(0,1,2);


    System.out.println(texEditor.readLine(0));

    texEditor.undo();

    System.out.println(texEditor.readLine(0));



    System.out.println(texEditor.readLine(0));

    texEditor.addText(0,3,"Test");

    System.out.println(texEditor.readLine(0));

   texEditor.undo();
   texEditor.undo();


    System.out.println(texEditor.readLine(0));



}
