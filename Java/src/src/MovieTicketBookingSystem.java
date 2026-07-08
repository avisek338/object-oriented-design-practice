

//user search movie at a location->shows list of cinemas->clicks on cinema->shows list of shows->select one show->
//->select seats and booking->make payment->confirm booking.



// list down cinema based on rating->extensible
//sort list of shows based on start time->extensible
//handle concurrency
//different payment methods UPI, cash
// lock the seats for TTL;
// diffrent type of seats->price based on types

// model
//<interface>
//CinemaListingStrategy

//RatingbasedListingStrategy
// getList(List<Cinema>cinmeas)






import java.util.List;
import java.util.Map;

enum SeatType{
    STANDARD,
    ECONOMY,
    PREMIUM
}
enum BookingStatus{
    CREATED,
    CONFIRMED
}
enum PaymentStatus{
    PENDING,
    CONFIRMED;
}

class Movie{
    private String id;
    private String name;
    private long duration; // in millisecons

    public Movie(String id, String name, long duration) {
        this.id = id;
        this.name = name;
        this.duration = duration;
    }
}

interface Seat{
   double getPrice();
   SeatType getSeatType();
   boolean isBooked();
}

class StandardSeat implements Seat{
    private double price;
    private SeatType seatType;
    private boolean isBooked;
    private String id;
    public StandardSeat() {
        this.price = 300;
        this.seatType = SeatType.STANDARD;
        this.isBooked = false;
    }

    @Override
    public double getPrice() {
        return price;
    }

    @Override
    public SeatType getSeatType() {
        return seatType;
    }

    @Override
    public boolean isBooked() {
        return isBooked;
    }

}

class EconomySeat implements Seat{
    private double price;
    private SeatType seatType;
    private boolean isBooked;
    private String id;
    public EconomySeat() {
        this.price = 200;
        this.seatType = SeatType.ECONOMY;
        this.isBooked = false;
    }

    @Override
    public double getPrice() {
        return price;
    }

    @Override
    public SeatType getSeatType() {
        return seatType;
    }

    @Override
    public boolean isBooked() {
        return isBooked;
    }

}


class PremiumSeat implements Seat{
    private double price;
    private SeatType seatType;
    private boolean isBooked;
    private String id;
    public PremiumSeat() {
        this.price = 600;
        this.seatType = SeatType.STANDARD;
        this.isBooked = false;
    }

    @Override
    public double getPrice() {
        return price;
    }

    @Override
    public SeatType getSeatType() {
        return SeatType.PREMIUM;
    }

    @Override
    public boolean isBooked() {
        return isBooked;
    }

}

class Screen{
    private String id;
    private List<Seat>seats;
    public Screen(List<Seat> seats, String id) {
        this.seats = seats;
        this.id = id;
    }
    void addSeat(Seat seat){};// check id seat is null and check if seat belongs to SeatType enum;
}

class Show{
    private String id;
    private Movie movie;
    private Screen screen;
    private long startTime;
    private long endTime;

    public Show(String id,Movie movie, Screen screen, long startTime, long endTime) {
        this.movie = movie;
        this.screen = screen;
        this.startTime = startTime;
        this.endTime = endTime;
        this.id = id;
    }
}

class Address{
    private double x;
    private double y;
    private String city;
    public Address(double x, double y, String city) {
        this.x = x;
        this.y = y;
        this.city = city;
    }
    String getCity() {
        return city;
    }
}

class Cinema{
    private Address address;
    private List<Show>shows;

    public Cinema(Address address) {
        this.address = address;
    }

    public void addShow(Show show){}; // check for null value and check for start and end time;
}

class MovieRepository{
    private Map<String,Movie>movies;
    // save, saveall, find, findAll,update;
}

class MovieService{
    private MovieRepository movieRepository;
    // create,updatemovie,delete movie
}

class Booking{
    private String id;
    private BookingStatus status;
    private PaymentStatus paymentStatus;
    private Show show;
    private List<Seat>seats;
    private double price;
    // constructore to initialize paymentStatus->pending,BookingStatus->pending;
}
//bokking repository;



class LockingService{
    private long TTL;
    private Map<String,List<Seat>>userSeatLocks;

}


class BookingService{
    //booking repository
    public Booking createBooking(){

        return null;
    }
}

interface priceCalculationStrategy{
    int calculatePrice();
}

public class MovieTicketBookingSystem {

}

