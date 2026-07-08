import java.util.ArrayList;
import java.util.List;

class File {
    private long size;
    private String ext;
    private String fileName;
    private  boolean directory;
    private List<File>childrens;

    public String getFileName() {
        return fileName;
    }

    public long getSize() {
        return size;
    }
    public void addChildren(File file){
        childrens.add(file);
    }
    public String getExt() {
        return ext;
    }

    public File(int size, String ext,String name, boolean directory) {
        this.size = size;
        this.ext = ext;
        this.directory = directory;
        this.childrens = new ArrayList<>();
        this.fileName = name;
    }

    public boolean isDirectory(){
        return directory;
    }

    public List<File> getChildrens() {
        return childrens;
    }
}


interface Filter{
    boolean applyFilter(File file);
}

class SizeFilter implements  Filter{
    private long minSize;
    private String operator;

    public SizeFilter(long minSize, String operator) {
        this.minSize = minSize;
        this.operator = operator;
    }

    @Override
    public boolean applyFilter(File file) {
        if(file.isDirectory()) return false;
        long size  = file.getSize();
       return switch (operator){
           case ">"-> size>minSize;
           case "<"->size<minSize;
           case "="->size==minSize;
           default -> throw new IllegalArgumentException();
       };

    }
}

class ExtensionFilter implements Filter{
    private String extension;

    public ExtensionFilter(String extension) {
        this.extension = extension;
    }

    @Override
    public boolean applyFilter(File file) {
        if(file.isDirectory()) return false;
//        System.out.println(file.getExt());
        return file.getExt().equals(extension);
    }
}

class SizeAndExtensionFilter implements Filter{
    List<Filter>filters;

    public SizeAndExtensionFilter(List<Filter> filters) {
        this.filters = filters;
    }

    @Override
    public boolean applyFilter(File file) {
      return filters.stream().allMatch((f)->f.applyFilter(file));
    }
}


class FindService{
    public List<File> find(Filter filter,File root){
        List<File>result = new ArrayList<>();
        searchFiles(root,filter,result);
        return  result;
    }
    private void searchFiles(File currentFile,Filter filter,List<File>result){
        if(currentFile.isDirectory()){
            for(File file:currentFile.getChildrens()){
                searchFiles(file,filter,result);
            }
        }
        else{
            if(filter.applyFilter(currentFile)){
                result.add(currentFile);
            }
        }
    }
}



void main(){

    File folder1 = new File(1024*1024*1000*5,null,"folder1",true);
    File folder2 = new File(1024*1024*1000*5,null,"folder2",true);


    File file3 = new File(1024*1024*1000*1,"xml","file3",false);
    File file4 = new File(1024*1024*1000*1,".cpp","file4",false);
    File file5 = new File(1024*1024*1000*2,"csv","file5",false);
    File file6 = new File(1024*1024*1000*3,"csv","file6",false);
    File file7 = new File(1024*1024*1000*1,"txt","file7",false);

    folder1.addChildren(folder2);
    folder1.addChildren(file4);
    folder1.addChildren(file6);

    folder2.addChildren(file3);
    folder2.addChildren(file7);
    folder2.addChildren(file5);


    Filter f1 = new SizeFilter(1024*1024*1000,">");
    FindService fs = new FindService();

    for(File file: fs.find(f1,folder1)){
        System.out.println(file.getFileName());
    }




}

