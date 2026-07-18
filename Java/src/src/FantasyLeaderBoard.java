import java.util.*;

interface Observer extends Comparable<User> {
    void update(int delta);
}

interface Observable{
    void addObserver(Observer ob);
    void notifyObserver(Observer ob);
}

class User implements Observer {
    private String id;
    private int score;
    private List<Player>players;

    public User(String id) {
        this.id = id;
        this.players = new ArrayList<>();
        this.score = 0;
    }

    @Override
    public void update(int delta) {
        score += delta;
    }
    public void addPlayer(Player player){
        players.add(player);
    }

    public String getId(){
        return id;
    }
    public int getScore(){
        return score;
    }
    @Override
    public int compareTo(User o) {
        int val = score - o.getScore();
       return -(val);
    }
}

class Player implements Observable{
    private String id;
    private List<Observer>observers;
    private int score;
    private int Lastdelta;
    public Player(String id) {
        this.score = 0;
        this.Lastdelta = 0;
        this.observers = new ArrayList<>();
        this.id = id;
    }

    @Override
    public void addObserver(Observer ob) {
        observers.add(ob);
    }

    @Override
    public void notifyObserver(Observer ob) {
        ob.update(Lastdelta);
    }
    public void notifyAllObservers(){
        for(Observer ob:observers){
            ob.update(Lastdelta);
        }
    }
    void addScore(int delta){
        this.Lastdelta = delta;
        score += delta;
        notifyAllObservers();
    }
    List<Observer>getObservers(){
        return observers;
    }
}




public class FantasyLeaderBoard {
   private Map<String,User>userRepository;
   private Map<String,Player>playerRepository;
   private Set<User>leaderBoard;
   private Map<String,List<User>>playerListMap;

    public FantasyLeaderBoard() {
        this.playerRepository = new HashMap<>();
        this.userRepository = new HashMap<>();
        this.leaderBoard = new TreeSet<>();
        this.playerListMap = new HashMap<>();
    }

    public void addUser(String userId, List<String> playerIds){
       if(userRepository.containsKey(userId)) return;
       User user = new User(userId);
       userRepository.put(userId,user);
       leaderBoard.add(user);
       for(String playerId:playerIds){
           if(!playerRepository.containsKey(playerId)){
               playerRepository.put(playerId,new Player(playerId));
           }
           Player player = playerRepository.get(playerId);
           user.addPlayer(player);
           player.addObserver(user);
           if(!playerListMap.containsKey(playerId)){
               playerListMap.put(playerId,new ArrayList<>());
           }

           playerListMap.get(playerId).add(user);
       }
   }
   public void addScore(String playerId, int score){
       if(!playerRepository.containsKey(playerId)) return ;
       Player player = playerRepository.get(playerId);
       player.addScore(score);
       List<User>users = playerListMap.get(playerId);

       for(User user : users){
           leaderBoard.remove(user);
           leaderBoard.add(user);
       }
   }

   public List<String> getTopK(int k){
      List<String>sortedList = new ArrayList<>();

      for(User user : leaderBoard){
          if(k == 0) break;
          sortedList.add(user.getId());
          k--;
      }
      return sortedList;
   }


}



void main(){
    FantasyLeaderBoard fantasyLeaderBoard = new FantasyLeaderBoard();

    fantasyLeaderBoard.addUser("uA",List.of("p1","p2"));
    fantasyLeaderBoard.addUser("uB", List.of("p2"));

    fantasyLeaderBoard.addScore("p2", 10);
  fantasyLeaderBoard.addScore("p1", 3);
  fantasyLeaderBoard.addScore("p2", -6);
    for(String id: fantasyLeaderBoard.getTopK(3)){
        System.out.println(id);
    }


}






