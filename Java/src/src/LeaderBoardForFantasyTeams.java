//S, M, L, XL, XXL

//addSlot(size: String): void
//findSlot(size: String): Locker
//occupySlot(lockerId: String): boolean
//freeSlot(lockerId: String): boolean



import java.util.*;
import java.util.concurrent.locks.Lock;



enum LockerSize{
    S,
    M,
    XL,
    XLL,
    XXL;
    static boolean isValid(String size){
        try {
            LockerSize.valueOf(size);
            return true;
        }catch (IllegalArgumentException e){
            return false;
        }
    }
}


class Locker{
    private String id;
    private String size;
    private static int lockerNumber = 0;
    private boolean isOccupied;

    public Locker(String size) {
        lockerNumber++;
        this.id = size + lockerNumber;
        this.size = size;
        this.isOccupied = false;
    }
    String getId(){
        return id;
    }

    public String getSize() {
        return size;
    }

    public void setOccupied(boolean occupied) {
        isOccupied = occupied;
    }
    public boolean isOccupied(){
        return isOccupied;
    }
}



class LockerRepository{
    private Map<String,Locker>lockers;

    public LockerRepository() {
        this.lockers = new HashMap<>();
    }

    public void save(Locker locker){
        lockers.put(locker.getId(),locker);
    }
    public Locker findOne(String id){
        return lockers.getOrDefault(id,null);
    }
    public List<Locker> findAll(){
      List<Locker>lockerList = new ArrayList<>();
      for(Map.Entry<String,Locker>entry:lockers.entrySet()){
          lockerList.add(entry.getValue());
      }
     return lockerList;
    }

}

interface LockerAssignmentStratgy{
    Locker getLocker(List<Locker>lockers,String size);
}

class FreeSlotStrategy implements LockerAssignmentStratgy{

    @Override
    public Locker getLocker(List<Locker> lockers, String size) {
        List<Locker>lockerList = new ArrayList<>();
        for(Locker locker:lockers){
            if(!locker.isOccupied() && locker.getSize().equals(size)) lockerList.add(locker);
        }

        if(lockerList.isEmpty()) return null;

        lockerList.sort(Comparator.comparing(Locker::getId));
        return lockerList.getFirst();
    }
}



class LockerManager{
   private LockerRepository lockerRepository;
   private LockerAssignmentStratgy lockerAssignmentStratgy;

    public LockerManager() {
        this.lockerRepository = new LockerRepository();
        this.lockerAssignmentStratgy = new FreeSlotStrategy();
    }
    public void addSlot(String size){
        lockerRepository.save(new Locker(size));
    }
    public Locker findSlot(String size){
        List<Locker>lockers = lockerRepository.findAll();
        return lockerAssignmentStratgy.getLocker(lockers,size);
    }
    public boolean occupySlot(String id){
        Locker locker = lockerRepository.findOne(id);
        if(locker == null){
            System.out.println("No locker found");
            return false;
        }
        // lock
        if(locker.isOccupied()) return false;
        locker.setOccupied(true);
        // unlock
        return true;
    }



    public boolean freeSlot(String lockerId){
        Locker locker = lockerRepository.findOne(lockerId);
        if(locker == null){
            System.out.println("No locker found");
            return false;
        }
        locker.setOccupied(false);
        return true;
    }
}




void main(){

    // Example 2
    LockerManager sys = new LockerManager();
    sys.addSlot("S"); // S1
    sys.addSlot("S"); // S2

    Locker sA = sys.findSlot("S");     // get one small locker S1
    System.out.println(sys.occupySlot(sA.getId()));        // true
   System.out.println(sys.occupySlot(sA.getId()));        // false (already taken)

    Locker sB = sys.findSlot("S");

    System.out.println(sB.getId());


}

