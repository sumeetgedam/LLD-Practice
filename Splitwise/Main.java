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
	
	private final String userId;
	private final double amount;

	public Split(String userId, double amount) {
		this.userId = userId;
		this.amount = amount;
	}

	public String getUserId() {
		return userId;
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
		List<String> participants
	);
}

class EqualSplitStrategy implements SplitStrategy {

	@Override
	public List<Split> calculate(double amount, List<String> participants) {

		double share = amount / participants.size();

		List<Split> splits = new ArrayList<>();
		for(String userId : participants) {
			splits.add(new Split(userId, share));
		}

		return splits;
	}
}

class BalanceSheet {

	// borrower --> lender : amount
	private final Map<String, Map<String, Double>> balances = new HashMap<>();

	public void addDebt(
			String borrowerId, 
			String lenderId, 
			double amount) {

		balances
			.computeIfAbsent(borrowerId, k -> new HashMap<>())
			.merge(lenderId, amount, Double::sum);
	}

	public void settleDebt(String borrowerId, String lenderId, double amount) {

		Map<String, Double> lenderMap = balances.get(borrowerId);

		if(lenderMap == null) {
			return; // for now only forcusing on settling existing Debt, not covering an exess payment
		}

		double existingDebt = lenderMap.getOrDefault(lenderId, 0.0);

		double remaining = existingDebt - amount;
		if(remaining <= 0) {
			lenderMap.remove(lenderId);
		} else {
			lenderMap.put(lenderId, remaining);
		}

		if(lenderMap.isEmpty()) {
			balances.remove(borrowerId);
		}
	}

	public void showBalances() {

		for(String borrower : balances.keySet()) {

			for(Map.Entry<String, Double> entry : balances.get(borrower).entrySet()) {

				System.out.println(borrower + " owes " + entry.getKey() + " : " + entry.getValue());
			}
		}
	}
}

class ExpenseManager {

	private final BalanceSheet balanceSheet;

	public ExpenseManager(BalanceSheet balanceSheet) {
		this.balanceSheet = balanceSheet;
	}

	public void addExpense(
		String paidBy,
		double amount,
		List<String> participants,
		SplitStrategy strategy
		){

		List<Split> splits = strategy.calculate(
								amount,
								participants);

		for(Split split : splits) {
			if(split.getUserId().equals(paidBy)) {
				continue;
			}
			balanceSheet.addDebt(
							split.getUserId(),
							paidBy,
							split.getAmount()
						);
		}
	}

	public void settleBalance(
		String borrowerId,
		String lenderId,
		double amount) {

		balanceSheet.settleDebt(borrowerId, lenderId, amount);
	}

	public void getBalanceSheet(){
		balanceSheet.showBalances();
	}
}

public class Main {

	public static void main(String[] args) throws InterruptedException {
		
		

		ExpenseManager manager = new ExpenseManager(new BalanceSheet());

		manager.addExpense("A", 900, List.of("A", "B", "C"), new EqualSplitStrategy());

		manager.getBalanceSheet();

		manager.settleBalance("B", "A", 200);

		manager.getBalanceSheet();



	}
}