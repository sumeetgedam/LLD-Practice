import java.util.*;
import java.util.concurrent.*;

import java.time.LocalDateTime;

enum TransactionType {
	WITHDRAW,
	DEPOSIT
}

enum TransactionStatus {
	IN_PROCESS,
	SUCCESS,
	FAILURE,
	ABORTED
}

enum ATMState {
	IDLE,
	CARD_INSERTED,
	AUTHENTICATED,
	OUT_OF_SERVICE
}

class User {

	private final int userId;
	private final String userName;

	public User(int userId, String userName) {
		this.userId = userId;
		this.userName = userName;
	}

	public int getUserId() {
		return userId;
	}

	public String getUserName() {
		return userName;
	}

}


class Transaction {

	private final String transactionId;
	private final int amount;
	private final TransactionType type;
	private LocalDateTime timestamp;
	private TransactionStatus status;

	public Transaction(String transactionId, int amount, TransactionType type) {
		this.transactionId = transactionId;
		this.amount = amount;
		this.type = type;
		this.timestamp = LocalDateTime.now();
		this.status = TransactionStatus.IN_PROCESS;
	}

	public String getTransactionId() {
		return transactionId;
	}

	public int getAmount() {
		return amount;
	}

	public TransactionType getTransactionType() {
		return type;
	}

	public LocalDateTime getTimeStamp() {
		return timestamp;
	}

	public TransactionStatus getTransactionStatus() {
		return status;
	}

	public void setTransactionStatus(TransactionStatus status) {
		this.status = status;
	}
}



class Card {

	private final int cardNumber;
	private final String pin;
	private final int accountId;
	private final int bankId;

	public Card(int cardNumber, String pin, int accountId, int bankId) {
		this.cardNumber = cardNumber;
		this.pin = pin;
		this.accountId = accountId;
		this.bankId = bankId;
	}	

	public int getCardNumber() {
		return cardNumber;
	}

	public String getPin() {
		return pin;
	}

	public int getAccountId() {
		return accountId;
	}

	public int getBankId() {
		return bankId;
	}

	public boolean validatePin(String enteredPin) {
		return pin.equals(enteredPin);
	}
}


class BankAccount {

	private final int accountId;
	private int balance;
	private User user;

	public BankAccount(int accountId, int balance, User user) {
		this.accountId = accountId;
		this.balance = balance;
		this.user = user;
	}


	public boolean withdraw(Transaction transaction) {
		int amount = transaction.getAmount();
		if(amount < 0 || amount > balance) return false;
		balance -= amount;
		return true;
	}

	public boolean deposit(Transaction transaction) {
		int amount = transaction.getAmount();
		if(amount < 0) return false;
		balance += amount;
		return true;
	}

	public int getBalance() {
		return balance;
	}

	public User getUser() {
		return user;
	}

	public int getAccountId() { 
		return accountId;
	}
}

class Bank {

	private final int bankId;
	private final String bankName;
	private Map<Integer, BankAccount> accounts;

	public Bank(int bankId, String bankName) {
		this.bankId = bankId;
		this.bankName = bankName;
		this.accounts = new HashMap<>();
	}

	public int getBankId(){
		return bankId;
	}
	
	public String getBankName() {
		return bankName;
	}

	public Map<Integer, BankAccount> getAccounts() {
		return accounts;
	}

	public void addAccount(BankAccount bankAccount) {
		accounts.put(bankAccount.getAccountId(), bankAccount);
	}
}

class ATMSession {

	private Card card;
	private BankAccount bankAccount;

	private boolean authenticated;

	private LocalDateTime sessionStartTime;

	public ATMSession(Card card, BankAccount bankAccount)  {
		this.card = card;
		this.bankAccount = bankAccount;
		this.authenticated = false;
		sessionStartTime = LocalDateTime.now();
	}

	public boolean getAuthenticated() {
		return authenticated;
	}

	public void setAuthenticated(boolean value) {
		this.authenticated = value;
	}
}


class ATM {

	private final Map<Integer, Bank> banks;
	private ATMSession atmSession;
	private ATMState state;

	public ATM(Map<Integer, Bank> banks) {
		this.banks = banks;
		this.state = ATMState.IDLE;
	}

	public void insertCard(Card card) {
		if(state == ATMState.OUT_OF_SERVICE) {
			System.out.println("ATM is out of service");
			return;
		}
		this.atmSession = new ATMSession(card, banks.get(card.getBankId()).getAccounts().get(card.getAccountId()));
		this.state = ATMState.CARD_INSERTED;
		System.out.println("Card with cardNumber :" + card.getCardNumber() + " accepted");
		System.out.println("Please enter you PIN");
	}
	public void authenticate(Card card, String pin) {
		if(state == ATMState.OUT_OF_SERVICE) {
			System.out.println("ATM is out of service");
			return;
		}

		if(atmSession == null){
			System.out.println("Insert Card first !!!");
			return;
		}

		if(!card.validatePin(pin)){
			System.out.println("Invalid Pin for given card, Please try again");
			atmSession.setAuthenticated(false);
			return;
		}

		atmSession.setAuthenticated(true);
		this.state = ATMState.AUTHENTICATED;
		System.out.println("Pin verified successfully!");
	}
	public void withdraw(int amount, Card card) {
		
		if(state == ATMState.OUT_OF_SERVICE) {
			System.out.println("ATM is out of service");
			return;
		}

		if(atmSession == null){
			System.out.println("Insert Card first !!!");
			return;
		}

		if(!atmSession.getAuthenticated()) {
			System.out.println("PIN Authentication failed! cannot perform this operation");
			return;
		}

		Transaction t = new Transaction(
						UUID.randomUUID().toString(),
						amount,
						TransactionType.WITHDRAW
					);

		BankAccount account = banks.get(card.getBankId()).getAccounts().get(card.getAccountId());

		if(account.withdraw(t)){
			t.setTransactionStatus(TransactionStatus.SUCCESS);
			System.out.println("withdraw completed, current balance : " + account.getBalance());
			return;
		}

		t.setTransactionStatus(TransactionStatus.FAILURE);
		System.out.println("Transaction failed, current balance : " + account.getBalance());

	}

	public void deposit(int amount, Card card) {

		if(state == ATMState.OUT_OF_SERVICE) {
			System.out.println("ATM is out of service");
			return;
		}

		if(atmSession == null){
			System.out.println("Insert Card first !!!");
			return;
		}

		if(!atmSession.getAuthenticated()) {
			System.out.println("PIN Authentication failed! cannot perform this operation");
			return;
		}

		Transaction t = new Transaction(
						UUID.randomUUID().toString(),
						amount,
						TransactionType.DEPOSIT
					);


		BankAccount account = banks.get(card.getBankId()).getAccounts().get(card.getAccountId());
		if(account.deposit(t)){
			t.setTransactionStatus(TransactionStatus.SUCCESS);
			System.out.println("withdraw completed, current balance : " + account.getBalance());
			return;
		}

		t.setTransactionStatus(TransactionStatus.FAILURE);
		System.out.println("Transaction failed, current balance : " + account.getBalance());
	}

	public void ejectCard(Card card) {

		if(state == ATMState.OUT_OF_SERVICE) {
			System.out.println("ATM is out of service");
			return;
		}

		if(atmSession == null || !atmSession.getAuthenticated()){
			System.out.println("Insert Card first !!!");
			return;
		}


		this.state = ATMState.IDLE;
		atmSession = null;
		System.out.println("Removing card " + card.getCardNumber());
		System.out.println("Thank you for using our service");
	}
}

public class Main {

	public static void main(String[] args) throws InterruptedException {
		
		User u1 = new User(1, "abc");
		BankAccount ba1 = new BankAccount(1, 1000, u1);
		Bank b1 = new Bank(1, "SBI");
		b1.addAccount(ba1);
		Card c1 = new Card(123, "456", ba1.getAccountId(), b1.getBankId());

		ATM atm = new ATM(Map.of(b1.getBankId(), b1));
		atm.insertCard(c1);
		atm.authenticate(c1, "456");
		atm.withdraw(200, c1);
		atm.deposit(400, c1);
		atm.ejectCard(c1);

		atm.authenticate(c1, "102");


	}
}