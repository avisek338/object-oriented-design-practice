

class Movie{
    private String id;
    private String name;
    private int duration;
}

enum SeatType{
    REGULAR,
    RECLINER
}

abstract class Seat{
    private String id;
    private double price;
    abstract SeatType getSeatType();
}

class Regular extends Seat{

    @Override
    SeatType getSeatType() {
        return SeatType.REGULAR;
    }
}

class Recliner extends Seat{

    @Override
    SeatType getSeatType() {
        return SeatType.RECLINER;
    }
}

class Screen{
    private String id;
    private List<Seat>seats;
}



class Theater{
   List<Screen>screens;
}

class Show{
   private String id;
   private Movie mv;
   private Theater th;
   private int startTime;
   private int endTime;
}


// key, TTL, user_id

interface LockProvider{
    boolean tryLock(String key,int TTL,String user_id);
    boolean unlock(String key);
    boolean isKeyExpired(String key);
}

class InMemoryLockProvider implements LockProvider{

    @Override
    public boolean tryLock(String key, int TTL, String user_id) {
        return false;
    }

    @Override
    public boolean unlock(String key) {
        return false;
    }

    @Override
    public boolean isKeyExpired(String key) {
        return false;
    }
}

class RedisLockProvider implements LockProvider{

    @Override
    public boolean tryLock(String key, int TTL, String user_id) {
        return false;
    }

    @Override
    public boolean unlock(String key) {
        return false;
    }

    @Override
    public boolean isKeyExpired(String key) {
        return false;
    }
}


interface PaymentStrategy{
    boolean pay(double amount);
}

class UPIPaymentStrategy implements  PaymentStrategy{

    @Override
    public boolean pay(double amount) {
        return false;
    }
}

class CardPaymentStrategy implements PaymentStrategy{

    @Override
    public boolean pay(double amount) {
        return false;
    }
}

enum PaymentType{
    UPI,
    CARD
}

class PaymentStrategyFactory{
     PaymentStrategy getPatmentStrategy(PaymentType paymentType){
        switch (paymentType){
            case PaymentType.UPI : return new UPIPaymentStrategy();
            case PaymentType.CARD: return new CardPaymentStrategy();
            default:return null;
        }
    }
}

enum BookingStatus{
    PENDING,
    CONFIRM
}

class Booking{
   private String id;
   private String showId;
   private  String userId;
   private List<String>seatIds;
   private PaymentType paymentType;
   private double amount;
   private BookingStatus bookingStatus;
}


class BookingService{

    Booking createBooking(String userId,Show show,List<Seat>seats){
      return null;

    }

    void ConfirmBooking(Booking booking,PaymentType paymentType){

    }

}


class MovieBookingSystem {

}



void main(){

}