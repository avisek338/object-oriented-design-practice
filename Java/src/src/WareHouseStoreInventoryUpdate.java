
//boolean addInventory(String warehouseId, String productId, int quantity)
//boolean registerStore(String storeId, String warehouseId)

//List<String> getWarehouseInventory(String warehouseId)
//List<String> getStoreInventory(String storeId)
//List<String> getStoresForWarehouse(String warehouseId)

// waherhouses has stores
// add inventory to wharehouse
// store musthave exact copy of inventory
// inventoru update must update mirror inventory of store

//List.of("productId=BOOK, quantity=50", "productId=PEN, quantity=120")

//Entity


// add w
// register stores
// add products in w-> stores
// add store inside w;



import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;


class WareHouse{
    private String id;
    private List<Store> storeList; // observers
    private Map<String,Integer>products;

    public WareHouse(String id) {
        this.id = id;
        this.storeList = new ArrayList<>();
        this.products = new HashMap<>();
    }

    public boolean addStore(Store store){
        storeList.add(store);
        return true;
    }

    private void notifyStore(String productId,int count,Store store){
        boolean success = store.update(productId,count);
        if(!success){
            System.out.println("store update failed");
        }
        System.out.println("store update success");
    }

    private void notifyAllStore(String productId,int count){
        storeList.stream().forEach((store)->notifyStore(productId,count,store));
    }

    public boolean addInventory(String productId,int count){
        if(count<=0) return false;

        products.merge(productId,count,Integer::sum);
        notifyAllStore(productId,count);
        return true;

    }

    public List<String> getInventory(){
        List<String>result  =new ArrayList<>();
        for(Map.Entry<String,Integer>entry:products.entrySet()){
            result.add(entry.getKey() + entry.getValue() + " ");
        }
        return result;
    }


    public List<String> getStores(){

        return storeList.stream().map(Store::getId).toList();

    }

}


interface Observer{
    boolean update(String productId,int count);
}

class Store implements Observer{
    private Map<String,Integer>products;
    private String id;

    public Store(String id) {
        this.products = new HashMap<>();
        this.id = id;
    }
    public String getId(){
        return id;
    }

    public List<String> getInventory(){
   //     System.out.println("prudcts size :"+products.size() );
        List<String>result  = new ArrayList<>();
        for(Map.Entry<String,Integer>entry:products.entrySet()){
            result.add(entry.getKey() + entry.getValue() + " ");
        }
        return result;
    }


    @Override
    public boolean update(String productId, int count) {
        if(count<=0) return false;
        System.out.println("updated store inventory, storeId "+id);
        products.merge(productId,count,Integer::sum);
        return true;
    }
}



class WarehouseStoreInventoryUpdate{
    private Map<String,WareHouse>wareHouseRepo;
    private Map<String,Store>storeRepo;

    private Store getStore(String storeId){
        if(!storeRepo.containsKey(storeId)){
            return null;
        }
        Store store = storeRepo.get(storeId);
        return store;
    }

    private WareHouse getWareHouse(String wareHouseId){
        if(!wareHouseRepo.containsKey(wareHouseId)){
            return null;
        }
        WareHouse wareHouse = wareHouseRepo.get(wareHouseId);
        return wareHouse;
    }

    public WarehouseStoreInventoryUpdate(List<String>wareHouseIds) {
        wareHouseRepo = new HashMap<>();
        storeRepo = new HashMap<>();
        wareHouseIds.stream().forEach((id)->{
            if(wareHouseRepo.containsKey(id)){
                System.out.println("already present, invalid id");
                return;
            }
            WareHouse wareHouse = new WareHouse(id);
            wareHouseRepo.put(id,wareHouse);
        });
    }

    boolean registerStore(String storeId, String warehouseId){
        WareHouse wareHouse = wareHouseRepo.get(warehouseId);
        if(storeRepo.containsKey(storeId)){
            System.out.println("already present, invalid id");
            return false;
        }
        Store store = new Store(storeId);
        wareHouse.addStore(store);
        storeRepo.put(storeId,store);
        return true;
    }

    public boolean addInventory(String warehouseId, String productId, int quantity){

        if(!wareHouseRepo.containsKey(warehouseId)){
            return false;
        }

        WareHouse wareHouse = wareHouseRepo.get(warehouseId);

        wareHouse.addInventory(productId,quantity);
        return true;
    }


    public List<String> getWarehouseInventory(String warehouseId){
        if(!wareHouseRepo.containsKey(warehouseId)){
            return null;
        }

        WareHouse wareHouse = wareHouseRepo.get(warehouseId);

        return  wareHouse.getInventory();
    }

    public List<String> getStoreInventory(String storeId){
        if(!storeRepo.containsKey(storeId)){

            return null;
        }
        Store store = storeRepo.get(storeId);
        return  store.getInventory();
    }

    public List<String> getStoresForWarehouse(String warehouseId){
        if(!wareHouseRepo.containsKey(warehouseId)){
            return null;
        }

        WareHouse wareHouse = wareHouseRepo.get(warehouseId);

        return wareHouse.getStores();
    }
}




void main(){
    WarehouseStoreInventoryUpdate system = new WarehouseStoreInventoryUpdate(List.of("WH-1", "WH-2"));

   System.out.println(system.registerStore("STORE-1","WH-1"));
    System.out.println(system.registerStore("STORE-2","WH-1"));

  System.out.println( system.getStoresForWarehouse("WH-1"));
   System.out.println(system.addInventory("WH-1", "PEN",100));

    System.out.println(system.getWarehouseInventory("WH-1"));

    System.out.println(system.getStoreInventory("STORE-2"));
    System.out.println(system.getStoreInventory("STORE-1"));

    system.addInventory("WH-1","PEN",100);

    System.out.println(system.getStoreInventory("STORE-2"));
    System.out.println(system.getStoreInventory("STORE-1"));
}