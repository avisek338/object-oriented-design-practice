import java.util.HashMap;
import java.util.List;
import java.util.Map;

class ParkingLot{
    private int maxFloor;
    List<Floor>floors;
    SpotAllocationStrategy sat;
    feeCalculationStrategy fct;
    PaymentStrategy ps;

    public ParkingLot(int maxFloor, List<Floor> floors, SpotAllocationStrategy sat, feeCalculationStrategy fct, PaymentStrategy ps) {
        this.maxFloor = maxFloor;
        this.floors = floors;
        this.sat = sat;
        this.fct = fct;
        this.ps = ps;
    }

    ParkingTicket park(Vehicle vh) {
      ParkingSpot parkingSpot =  sat.allocateSpot(floors,vh);
      if(parkingSpot == null){
          System.out.println("No paring spot found");
          return null;
      }
      parkingSpot.park(vh);
      return new ParkingTicket(1,vh,parkingSpot);
    }

    double unpark(ParkingTicket ticket) {
        if(ticket == null){
            System.out.println("ticket not found");
            return -1;
        }
        ParkingSpot parkingSpot = ticket.getSpot();
        if(parkingSpot.isAvailable()){
            System.out.println("spot is already empty");
            return -1;
        }
        parkingSpot.unpark();
        double fee = fct.calculateFee(ticket);
        return fee;
    }

    void pay(double fee) {
       ps.pay(fee);
    }
}

interface PaymentStrategy{
    boolean pay(double price);
}
class UPIPaymentStrategy implements PaymentStrategy{
    @Override
    public boolean pay(double price) {
      if(price<0){
          System.out.println("price can not be negative, payment failed");
          return false;
      }
      System.out.println("Paid by upi");
      return true;
    }
}
class CashPaymentStrategy implements PaymentStrategy{
    @Override
    public boolean pay(double price) {
        return false;
    }
}

class Floor{
    private int maxSpots;

    public Floor(int maxSpots, List<ParkingSpot> parkingSpots) {
        this.maxSpots = maxSpots;
        this.parkingSpots = parkingSpots;
    }

    List<ParkingSpot>parkingSpots;
    void addParkingSpot(ParkingSpot spot){};
}


class ParkingSpot{
    boolean available;
    Vehicletype vehicleType;

    public ParkingSpot(Vehicletype vehicleType) {
        this.available = true;
        this.vehicleType = vehicleType;
    }

    void park(Vehicle vh) {
      available = false;
    }

    void unpark() {
      available = true;
    }

    boolean isAvailable() {
        return available;
    }
    Vehicletype getType(){
        return vehicleType;
    }
}

class Vehicle{
    private Vehicletype vehicleType;

    public Vehicle(Vehicletype vehicleType) {
        this.vehicleType = vehicleType;
    }

    Vehicletype getVehicleType() {
        return vehicleType;
    }
}

enum Vehicletype{
    CAR,
    BIKE,
    TRUCK
}




class ParkingTicket{
    int entryTime;
    Vehicle vh;
    ParkingSpot spot;

    public ParkingTicket(int entryTime, Vehicle vh, ParkingSpot spot) {
        this.entryTime = entryTime;
        this.vh = vh;
        this.spot = spot;
    }

    public int getEntryTime() {
        return entryTime;
    }

    public Vehicle getVh() {
        return vh;
    }

    public ParkingSpot getSpot() {
        return spot;
    }



}



interface feeCalculationStrategy{
    int calculateFee(ParkingTicket pt);
}

class FixedTimeBasedFeeCalculationStrategy implements feeCalculationStrategy{

    @Override
    public int calculateFee(ParkingTicket pt) {
        return 0;
    }
}

class HybridFeeCalculationStrategy implements feeCalculationStrategy{
   private final int PERHOUR_RATE = 70;
   private Map<Vehicletype,Integer>rateMap = new HashMap<>();

    public HybridFeeCalculationStrategy(){
        rateMap.put(Vehicletype.CAR,100);
        rateMap.put(Vehicletype.BIKE,100);
        rateMap.put(Vehicletype.TRUCK,100);
    }
    @Override
    public int calculateFee(ParkingTicket pt) {
        int exit_time = 4;
        if(!rateMap.containsKey(pt.getVh().getVehicleType())){
         throw new IllegalArgumentException("vehicle type is not found");
        }
        return rateMap.get(pt.getVh().getVehicleType()) + (exit_time- pt.entryTime)*PERHOUR_RATE ;
    }
}


interface SpotAllocationStrategy{
    ParkingSpot allocateSpot(List<Floor> floors, Vehicle vh);
}

class VehicleTypeMatchingStrategy implements SpotAllocationStrategy{

    @Override
    public ParkingSpot allocateSpot(List<Floor> floors, Vehicle vh) {
        for(Floor floor : floors){
            for(ParkingSpot parkingSpot : floor.parkingSpots){
                if(parkingSpot.isAvailable() && parkingSpot.getType() == vh.getVehicleType()){
                    return parkingSpot;
                }
            }
        }
        System.out.println("No available spot found");
        return null;
    }
}





public class ParkingLotBasic {
    public static void main(String[] args) {
        // Create parking spots
        ParkingSpot spot1 = new ParkingSpot(Vehicletype.CAR);


        ParkingSpot spot2 = new ParkingSpot(Vehicletype.BIKE);

        // Create floor
        List<ParkingSpot> spots = List.of(spot1, spot2);
        Floor floor1 = new Floor(7,spots);

        // Create parking lot
        ParkingLot lot = new ParkingLot(
                1,
                List.of(floor1),
                new VehicleTypeMatchingStrategy(),
                new HybridFeeCalculationStrategy(),
                new UPIPaymentStrategy()
        );

        // Create vehicle
        Vehicle car = new Vehicle(Vehicletype.CAR);

        // Park vehicle
        ParkingTicket ticket = lot.park(car);
        System.out.println("Vehicle parked");

        // Unpark vehicle
        double fee = lot.unpark(ticket);
        System.out.println("Fee: " + fee);

        // Pay
        lot.pay(fee);
    }
}

