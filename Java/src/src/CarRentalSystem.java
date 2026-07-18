

// select car type from branch->rent car-> destination->pay rent->complete
// admin can add cars, branches
// each barnch has it's own car inventary
// diffrent type of payment method like upi,cash

import java.util.List;
import java.util.Map;

enum VehicleType{
    SEDAN,
    SUV,
    BIKE
}

enum RideStatus{
    STARTED,
    COMPLETED
}

class Vehicle{
    private int vehicleNumber;
    private VehicleType vehicleType;

    public Vehicle(int vehicleNumber, VehicleType vehicleType) {
        this.vehicleNumber = vehicleNumber;
        this.vehicleType = vehicleType;
    }

    public int getVehicleNumber() {
        return vehicleNumber;
    }

}

class Address{
    private double x;
    private double y;

    public double getX() {
        return x;
    }

    public double getY() {
        return y;
    }

    public Address(double x, double y) {
        this.x = x;
        this.y = y;
    }


}

class VehicleInventory{
   private List<Vehicle> vehicleList;
   private  Map<Vehicle,Boolean>isAvailable;
   private  Map<Vehicle,Integer>vehicleRideNumbers;
}

class Branch{
    private VehicleInventory vehicleInventory;
    private Address adr;
}

class Booking{
    private Branch startBranch;
    private Branch destinationBranch;
    private int startTime;
    RideStatus rideStatus;
    Vehicle Vehicle;

}

interface VehicleAllocationStrategy{
    Vehicle getAvailableVehicle(VehicleType vehicleType,List<Vehicle> vehicleList, Map<Vehicle,Integer>vehicleRideNumbers,
    Map<VehicleType,Boolean>isAvailable);
}

class leastRidesStrategy implements VehicleAllocationStrategy{

    @Override
    public Vehicle getAvailableVehicle(VehicleType vehicleType, List<Vehicle> vehicleList, Map<Vehicle, Integer> vehicleRideNumbers, Map<VehicleType, Boolean> isAvailable) {
       return null;
    }
}

interface RentCalculationStrategy{
    double calculateRent(Address start,Address end,int startTime);
}

class HourlyAndDistanceStrategy implements  RentCalculationStrategy{

    @Override
    public double calculateRent(Address start, Address end, int startTime) {
        return 0;
    }
}

interface PaymentStrategy{
    boolean pay(double rent);
}

class UPIPaymentStrategy implements PaymentStrategy{

    @Override
    public boolean pay(double rent) {
        return false;
    }
}

//singleton
class BranchManager{
    List<Branch>branches;
    Map<Address,Branch>addressBranchMap;
    Branch getBranchByAddress(Address adr){
        return null;
    }
}

class BookingService{
    private PaymentStrategy ps;

    public BookingService(PaymentStrategy ps) {
        this.ps = ps;
    }

    Booking bookVehicle(Branch br, VehicleType vehicleType) {
            return null;
    }
    Booking completeRide(Booking bk){
        return null;
    }
}





public class CarRentalSystem {
    void main(){
        System.out.println("Hello");
    }
}
