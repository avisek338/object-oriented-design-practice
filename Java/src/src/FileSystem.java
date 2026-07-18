import java.util.List;

interface FileSystemItem{
   String getName();
   void ls();
   FileSystemItem cd(String path);
   void openAll();
   boolean isFolder();
}

class File implements FileSystemItem{
    private int size;
    private String name;
    public File(int size, String name) {
        this.name = name;
        this.size = size;
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public void ls() {
         throw new UnsupportedOperationException();
    }

    @Override
    public FileSystemItem cd(String path) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void openAll() {
         System.out.println(name);
    }

    @Override
    public boolean isFolder() {
        return false;
    }
}


class Folder implements FileSystemItem{
    private int size;
    private String name;
    private List<FileSystemItem>fileSystemItems;
    public Folder(int size, String name) {
        this.size = size;
        this.name = name;
    }
    void addItem(FileSystemItem fileSystemItem){
        fileSystemItems.add(fileSystemItem);
    }
    @Override
    public String getName() {
        return name;
    }

    @Override
    public void ls() {
      for(FileSystemItem fileSystemItem:fileSystemItems){
          System.out.println(fileSystemItem.getName());
      }
    }

    @Override
    public FileSystemItem cd(String name) {
        for(FileSystemItem fileSystemItem:fileSystemItems){
            if(fileSystemItem.isFolder() && fileSystemItem.getName()==name){
                return fileSystemItem;
            }
        }
        return null;
    }

    @Override
    public void openAll() {
        for(FileSystemItem fileSystemItem:fileSystemItems){
            fileSystemItem.openAll();
        }
    }

    @Override
    public boolean isFolder() {
        return true;
    }
}





public class FileSystem {
}
