import java.util.Map;
import java.util.HashMap;
import java.util.List;
import java.util.ArrayList;

class User {
	
	private final String userId;
	private final String name;

	public User(String userId, String name) {
		this.userId = userId;
		this.name = name;
	}

	public String getUserId() {
		return userId;
	}

	public String getUserName(){
		return name;
	}


}

class Split {
	
	private final User user;
	private final double amount;

	public Split(User user, double amount) {
		this.user = user;
		this.amount = amount;
	}

	public User getUser() {
		return user;
	}

	public double getAmount() {
		return amount;
	}
}

class Expense {

	private final String expenseId;
	private final User paidBy;
	private final double amount;
	private final List<Split> splits;

	public Expense(String expenseId, User paidBy, double amount, List<Split> splits) {
		this.expenseId = expenseId;
		this.paidBy = paidBy;
		this.amount = amount;
		this.splits = splits;
	}

}

interface SplitStrategy {
	List<Split> calculate(
		double amount,
		List<User> participants
	);
}

class EqualSplitStrategy implements SplitStrategy {

	@Override
	public List<Split> calculate(double amount, List<User> participants) {

		double share = amount / participants.size();

		List<Split> splits = new ArrayList<>();
		for(User user : participants) {
			splits.add(new Split(user, share));
		}

		return splits;
	}
}

class BalanceSheet {

	private final Map<User, Map<User, Double>> balances = new HashMap<>();

	public void updateBalance(User lender, User borrower, double amount) {

		balances
			.computeIfAbsent(lender, k -> new HashMap<>())
			.merge(borrower, amount, Double::sum);
	}

	public Map<User, Map<User, Double>> getBalances() {
		return balances;
	}
}

class ExpenseManager {

	private final BalanceSheet balanceSheet;

	public ExpenseManager(BalanceSheet balanceSheet) {
		this.balanceSheet = balanceSheet;
	}

	public void addExpense(
		User paidBy,
		double amount,
		List<User> participants,
		SplitStrategy strategy
		){

		List<Split> splits = strategy.calculate(
								amount,
								participants);

		for(Split split : splits) {
			if(split.getUser().equals(paidBy)) {
				continue;
			}
			balanceSheet.updateBalance(
							paidBy,
							split.getUser(),
							split.getAmount()
						);
		}
	}

	public Map<User, Map<User, Double>> getBalanceSheet(){
		return balanceSheet.getBalances();
	}
}

public class Main {

	public static void main(String[] args) throws InterruptedException {
		
		User A = new User("1", "A");
		User B = new User("2", "B");
		User C = new User("3", "C");

		ExpenseManager manager = new ExpenseManager(new BalanceSheet());

		manager.addExpense(A, 700, List.of(A, B, C), new EqualSplitStrategy());

		manager.addExpense(B, 200, List.of(A), new EqualSplitStrategy());

		for(Map.Entry<User, Map<User, Double>> balances : manager.getBalanceSheet().entrySet()) {
			User lender = balances.getKey();
			Map<User, Double> borrower = balances.getValue();
			for(User user : borrower.keySet()){
				System.out.println(lender.getUserName() + " -> " + user.getUserName() + " : " + borrower.get(user));
			}

		}



	}
}