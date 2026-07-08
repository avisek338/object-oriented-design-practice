
//addCharacter(int row, int column, char ch,
//             String fontName, int fontSize,
//             boolean isBold, boolean isItalic)
//
//
//String getStyle(int row, int col)
//
//String readLine(int row)
//
//
//boolean deleteCharacter(int row, int col)


import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

class FlyWeightStyle{
    private  String fontName;
    private int fontSize;
    boolean isBold;
    boolean isItalic;

    @Override
    public String toString() {
        return "FlyWeightStyle{" +
                "fontName='" + fontName + '\'' +
                ", fontSize=" + fontSize +
                ", isBold=" + isBold +
                ", isItalic=" + isItalic +
                '}';
    }

    public FlyWeightStyle(String fontName, int fontSize, boolean isBold, boolean isItalic) {
        this.fontName = fontName;
        this.fontSize = fontSize;
        this.isBold = isBold;
        this.isItalic = isItalic;
    }

    public String getFontName() {
        return fontName;
    }

    public int getFontSize() {
        return fontSize;
    }

    public boolean isBold() {
        return isBold;
    }

    public boolean isItalic() {
        return isItalic;
    }
}


class StyleFactory{
    private static Map<String,FlyWeightStyle>styleMap = new HashMap<>();
    public FlyWeightStyle getStyle(String fontName, int fontSize, boolean isBold, boolean isItalic){
        String key = String.format("%s|%d|%b|%b", fontName, fontSize, isBold, isItalic);
        if(!styleMap.containsKey(key)){
            styleMap.put(key,new FlyWeightStyle(fontName,fontSize,isBold,isItalic));
        }
        return styleMap.get(key);
    }
}


class TextElement{
    private char value;
    private FlyWeightStyle style;

    public TextElement(char value, FlyWeightStyle style) {
        this.value = value;
        this.style = style;
    }

    public String getStyle() {
        return style.toString();
    }

    public char getValue() {
        return value;
    }
}

class Row{
    private List<TextElement>textElements;

    public Row() {
        this.textElements = new ArrayList<>();
    }

    public boolean addTextElement(int pos, TextElement textElement){
        if(pos<=0 || pos>=textElements.size()) {
            System.out.println("Invalid position");
            return false;
        }
        textElements.add(pos,textElement);
        return true;
    }
    public boolean removeElement(int pos) {
        if (pos <= 0 || pos >= textElements.size()) {
            System.out.println("Invalid position");
            return false;
        }
        textElements.remove(pos);
        return true;
    }

    public String getStyle(int pos){
        if (pos <= 0 || pos >= textElements.size()) {
            System.out.println("Invalid position");
            return null;
        }
        return textElements.get(pos).getStyle();
    }
    public String readLine(){
        StringBuilder stringBuilder = new StringBuilder();
        for(TextElement textElement : textElements){
            stringBuilder.append(textElement.getValue());
        }
        return stringBuilder.toString();
    }

}


class Document{
    private List<Row>rows;

    public Document() {
        this.rows = new ArrayList<>();
    }

    public boolean addCharacter(int row, int col, TextElement textElement){
        if(row<0 || row>=rows.size()){
            System.out.println("Invalid column");
            return false;
        }

        return rows.get(row).addTextElement(col,textElement);
    }
    public boolean deleteCharacter(int row, int col){
        if(row<0 || row>=rows.size()){
            System.out.println("Invalid column");
            return false;
        }
        return rows.get(row).removeElement(col);
    }
    public String readLine(int row){
        if(row<0 || row>=rows.size()){
            System.out.println("Invalid column");
            return null;
        }
        return rows.get(row).readLine();
    }
   public String getStyle(int row, int col){
       if(row<0 || row>=rows.size()){
           System.out.println("Invalid column");
           return null;
       }
       return rows.get(row).getStyle(col);
   }

}


class WordProcessor{
    private Document document;
}












public class TextEditor {

}
