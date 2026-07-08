


//  insert card->authenticate using pin->select amount->withdraw

// insertCard()
// enterPin()
// withdraw();
//cancle()
// removeCard();


// Ready,cardInsertedState->authentictedState->withdraw state->ready
                 // cancel or failed tranaction-> abort;


class Card{
    private double balance;
    private String pin;

    public Card(double balance, String pin) {
        this.balance = balance;
        this.pin = pin;
    }

    public boolean authenticatePin(String pin){
        return pin.equals(this.pin);
    }
    public double getBalance(){
        return balance;
    }
    synchronized public void debit(double amount){
        balance -= amount;
    }
}

class ATMMachine{
    private Card card;
    private ATMState atmState;
    private CashStore cashStore;
    public ATMMachine(CashStore cashStore) {
        this.atmState = new ReadyState();
        this.cashStore = cashStore;
    }
    public void insertCard(Card card){
        atmState = atmState.insertCard(this,card);
    }
    public void  enterPin(String pin){
        atmState = atmState.enterPin(card,pin);
    }
   public void withdraw(double amount){
        atmState = atmState.withdraw(card,amount);
    }
    public void cancel(){
        atmState = atmState.cancel();
    }
    public void removeCard(){
      atmState = atmState.removeCard(this);
    }
   public void ejectCard(){
        card = null;
   }
   public void plugCard(Card card){
        this.card = card;
   }
  public void restart(){
        atmState = atmState.restart();
  }

}

enum CashType{
    FIVE_HUNDRED,
    THOUSAND,
    HUNDRED

}

class CashStore{
    private Map<CashType,Integer>cashCount;

    public CashStore() {
        this.cashCount  = new HashMap<>();
    }

    int getCashCount(CashType cashType){
        if(!cashCount.containsKey(cashType)){
            System.out.println("cash not found");
            return 0;
        }
        return cashCount.get(cashType);
    }
    boolean addCash(CashType cashType,int count){
        if(count<=0){
            System.out.println("count must be greater then zero");
            return false;
        }
        cashCount.merge(cashType,count,Integer::sum);
        return true;
    }
    void deductCount(CashType cashType,int count){
        if(count<=0 && cashCount.get(cashType)<count){
            return;
        }
        cashCount.merge(cashType,count,Integer::compare);
    }
}

interface ATMState{
    ATMState restart();
    ATMState insertCard(ATMMachine atmSystem,Card card);
    ATMState enterPin(Card card,String pin);
    ATMState withdraw(Card card,double amount);
    ATMState cancel();
    ATMState removeCard(ATMMachine atmSystem);
}


class ReadyState implements ATMState{

    @Override
    public ATMState restart() {
        return this;
    }

    @Override
    public ATMState insertCard(ATMMachine atmSystem, Card card) {
        System.out.println("Card is inserted");
        atmSystem.plugCard(card);
        return new CardInsertedState();
    }

    @Override
    public ATMState enterPin(Card card, String pin) {
        System.out.println("enter pin is not allowed in ready state");
        return this;
    }

    @Override
    public ATMState withdraw(Card card, double amount) {
        // log
        return this;
    }

    @Override
    public ATMState cancel() {
        //log
        return this;
    }

    @Override
    public ATMState removeCard(ATMMachine atmSystem) {
        //log
        atmSystem.ejectCard();
        return this;
    }
}

class CardInsertedState implements ATMState{

    @Override
    public ATMState restart() {
        System.out.println("please remove the card");
        return this;
    }

    @Override
    public ATMState insertCard(ATMMachine atmSystem, Card card) {
        //logs
        return this;
    }

    @Override
    public ATMState enterPin(Card card, String pin) {
         boolean success = card.authenticatePin(pin);
         if(success) {
              System.out.println("authentication successfully");
             return new AuthenticatedState();
         }
        System.out.println("authentication failed");
         return new AbortState();
    }

    @Override
    public ATMState withdraw(Card card, double amount) {
        return this;
    }

    @Override
    public ATMState cancel() {
        return new AbortState();
    }

    @Override
    public ATMState removeCard(ATMMachine atmSystem) {
        atmSystem.ejectCard();
        return new AbortState();
    }
}

class AuthenticatedState implements ATMState{

    @Override
    public ATMState restart() {
        System.out.println("please remove the card");
        return this;
    }

    @Override
    public ATMState insertCard(ATMMachine atmSystem, Card card) {
        return this;
    }

    @Override
    public ATMState enterPin(Card card, String pin) {
        return this;
    }

    @Override
    synchronized public ATMState withdraw(Card card, double amount) {
        if(card.getBalance()<amount){
            System.out.println("insufficient balance");
            return new AbortState();
        }
        card.debit(amount);
        System.out.println(amount + " is debited");
        return new WithdrawCashState();
    }

    @Override
    public ATMState cancel() {
        return new AbortState();
    }

    @Override
    public ATMState removeCard(ATMMachine atmSystem) {
        atmSystem.ejectCard();
        return new AbortState();
    }
}

class WithdrawCashState implements ATMState{
    
    @Override
    public ATMState restart() {
        System.out.println("please remove the card");
        return this;
    }

    @Override
    public ATMState insertCard(ATMMachine atmSystem, Card card) {
        return this;
    }

    @Override
    public ATMState enterPin(Card card, String pin) {
        return this;
    }

    @Override
    public ATMState withdraw(Card card, double amount) {
        return this;
    }

    @Override
    public ATMState cancel() {
        return this;
    }

    @Override
    public ATMState removeCard(ATMMachine atmSystem) {
        atmSystem.ejectCard();
        System.out.println("Card is removed");
        return new ReadyState();
    }
}



class AbortState implements ATMState{

    @Override
    public ATMState restart() {
        System.out.println("please remove the card");
        return this;
    }

    @Override
    public ATMState insertCard(ATMMachine atmSystem, Card card) {
        return this;
    }

    @Override
    public ATMState enterPin(Card card, String pin) {
        return this;
    }

    @Override
    public ATMState withdraw(Card card, double amount) {
        return this;
    }

    @Override
    public ATMState cancel() {
        return this;
    }

    @Override
    public ATMState removeCard(ATMMachine atmSystem) {
        atmSystem.ejectCard();
        System.out.println("Card is removed");
        return  new ReadyState();
    }
}


interface CashDispenser{
     CashDispenser next();
     boolean canDispense(CashStore cashStore,double amount);
     void setNext(CashDispenser cashDispenser);
     void dispense(CashStore cashStore,double amount);
}

class FiveHundredDispenser implements CashDispenser{
    private CashDispenser nextDispenser;


    @Override
    public CashDispenser next() {
        return nextDispenser;
    }

    @Override
    public boolean canDispense(CashStore cashStore, double amount) {
       int count = cashStore.getCashCount(CashType.FIVE_HUNDRED);
       if(count<=0) return false;
       return amount>=500;
    }

    @Override
    public void setNext(CashDispenser cashDispenser) {
        nextDispenser = cashDispenser;
    }

    @Override
    public void dispense(CashStore cashStore, double amount) {
       if(amount<=0){
           System.out.println("amount can not be zero");
           return;
       }
       if(!canDispense(cashStore,amount)){
           next().dispense(cashStore,amount);
       }
       // 2200%500 == , 2000
       int count = Math.min(cashStore.getCashCount(CashType.FIVE_HUNDRED),((int)amount%500));
       cashStore.deductCount(CashType.FIVE_HUNDRED,count);
       double remainingAmount = amount - count*500;
       next().dispense(cashStore,remainingAmount);
    }
}

class HundredDispenser implements  CashDispenser{
    private CashDispenser nextDispenser;

    @Override
    public CashDispenser next() {
        return nextDispenser;
    }

    @Override
    public boolean canDispense(CashStore cashStore, double amount) {
        int count = cashStore.getCashCount(CashType.HUNDRED);
        if(count<=0) return false;
        return amount>=100;
    }

    @Override
    public void setNext(CashDispenser cashDispenser) {
        nextDispenser = cashDispenser;
    }

    @Override
    public void dispense(CashStore cashStore, double amount) {
        if(amount<=0){
            System.out.println("amount can not be zero");
            return;
        }
        if(!canDispense(cashStore,amount)){
            next().dispense(cashStore,amount);
        }
        // 2200%500 == , 2000
        int count = Math.min(cashStore.getCashCount(CashType.HUNDRED),((int)amount%100));
        cashStore.deductCount(CashType.HUNDRED,count);
        double remainingAmount = amount - count*100;
        next().dispense(cashStore,remainingAmount);
    }
}


void main(){
    Card card = new Card(1000,"123456");

    ATMMachine atmMachine = new ATMMachine();

    // tx1
    atmMachine.insertCard(card);
    atmMachine.enterPin("23456");
    atmMachine.withdraw(10010);
    atmMachine.removeCard();
    atmMachine.restart();

    //tx2
//    atmMachine.insertCard(card);
//    atmMachine.enterPin("123456");
//    atmMachine.withdraw(200);
//    atmMachine.removeCard();
//    atmMachine.restart();


}








