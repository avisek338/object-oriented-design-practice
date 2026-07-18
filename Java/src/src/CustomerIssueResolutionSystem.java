


enum IssueType{
    PAYMENT_RELATED,
    MUTUAL_FUND_RELATED,
    GOLD_RELATED,
    INSURANCE_RELATED
}


class Agent{
    private String email;
    private String name;
    List<IssueType>experties;
    private boolean available;
    public Agent(String email, String name) {
        this.email = email;
        this.name = name;
        this.experties = experties;
        this.available = true;
    }
    boolean isAvailable(){
        return available;
    }

}


interface AgentAssignmentStrategy{
    Agent assingAgent(List<Agent>agents,Issue issue);
}

class FreeAgentAssignmentStrategy  implements  AgentAssignmentStrategy{

    @Override
    public Agent assingAgent(List<Agent>agents,Issue issue) {
        Agent assignedAgent = null;
        for(Agent agent:agents){
            if(agent.experties.contains(issue.getIssueType())){

                assignedAgent = agent;
            }
        }
        return assignedAgent;
    }
}

class AgentService{
    private List<Agent>agents;
    private Map<Agent,Queue<Issue>>waitList;
    private AgentAssignmentStrategy agentAssignmentStrategy;

    public void addAgent(Agent agent){
        agents.add(agent);
    }
    public void addToWaitList(Agent agent,Issue issue){
        agent.available = false;
        waitList.getOrDefault(agent,new ArrayDeque<>()).offer(issue);
    }
    void assignAgent(Issue issue){
        Agent agent = agentAssignmentStrategy.assingAgent(agents,issue);
        if(agent == null) {
            throw new IllegalArgumentException("No agent found");
        }

        issue.setAgent(agent);
        issue.setResolutionStatus(ResolutionStatus.AGENT_ASSIGNED);

    }
    void processWaitList(Agent agent){
        //code for processing issues;
    }
    boolean isAgentAvailable(Agent agent){
        return agent.isAvailable();
    }
}



enum TransactionStatus{
    SUCCESS,
    FAILED,
    PENDING
}

class Transaction{
    private TransactionStatus transactionStatus;
}


enum ResolutionStatus{
    PENDING,
    AGENT_ASSIGNED,
    RESOLVED
}

class Issue{
    private String id;
    private Transaction transaction;
    private IssueType issueType;
    private String description;
    private String subject;
    private String email;
    private String Resolution;

    public void setResolution(String resolution) {
        Resolution = resolution;
    }

    public IssueType getIssueType() {
        return issueType;
    }

    public void setTransaction(Transaction transaction) {
        this.transaction = transaction;
    }

    public void setIssueType(IssueType issueType) {
        this.issueType = issueType;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public void setSubject(String subject) {
        this.subject = subject;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public void setResolutionStatus(ResolutionStatus resolutionStatus) {
        this.resolutionStatus = resolutionStatus;
    }

    private Agent agent;
    private ResolutionStatus resolutionStatus;
    public Issue(Transaction transaction, IssueType issueType, String description, String subject, String email) {
        this.transaction = transaction;
        this.issueType = issueType;
        this.description = description;
        this.subject = subject;
        this.email = email;
        this.resolutionStatus = ResolutionStatus.PENDING;
    }

    public void setAgent(Agent agent) {
        this.agent = agent;
    }
}

class IssueService{
    private List<Issue>issues;
    private AgentService agentService;
    Issue createIssue(Transaction tx,IssueType issueType,String description,String email,String subject){
       Issue issue = new Issue(tx,issueType,description,subject,email);
        issues.add(issue);
       return issue;
    }
    List<Issue> getIssues(Agent agent){
        List<Issue>issueList = new ArrayList<>();
        for(Issue issue : issues){
            if(issue.agent == agent) {
                issueList.add(issue);
            }
        }
        return issueList;
    }
    void resolveIssue(Issue issue,String Resoulution){
        issue.setResolution(Resoulution);
        issue.setResolutionStatus(ResolutionStatus.RESOLVED);

    }
}



















public class CustomerIssueResolutionSystem {
}



void main(){

}