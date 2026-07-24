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

	private final String userId;
	private final String userName;

	public User(String userId, String userName) {
		this.userId = userId;
		this.userName = userName;
	}

	public String getUserId() {
		return userId;
	}

	public String getUserName() {
		return userName;
	}

}


class Transaction {

	private final String transactionId;
	private final double amount;
	private final TransactionType type;
	private final LocalDateTime timestamp;

	private TransactionStatus status;

	public Transaction(double amount, TransactionType type) {
		this.transactionId = UUID.randomUUID().toString();
		this.amount = amount;
		this.type = type;
		this.timestamp = LocalDateTime.now();
		this.status = TransactionStatus.IN_PROCESS;
	}

	public String getTransactionId() {
		return transactionId;
	}

	public TransactionStatus getTransactionStatus() {
		return status;
	}

	public void setTransactionStatus(TransactionStatus status) {
		this.status = status;
	}
}



class Card {

	private final String cardNumber;
	private final String pin;
	private final String accountId;
	private final String bankId;

	public Card(String cardNumber, String pin, String accountId, String bankId) {
		this.cardNumber = cardNumber;
		this.pin = pin;
		this.accountId = accountId;
		this.bankId = bankId;
	}	

	public String getCardNumber() {
		return cardNumber;
	}

	public String getAccountId() {
		return accountId;
	}

	public String getBankId() {
		return bankId;
	}

	public boolean validatePin(String enteredPin) {
		return this.pin.equals(enteredPin);
	}
}


class BankAccount {

	private final String accountId;
	private double balance;
	private final User user;

	public BankAccount(String accountId, double balance, User user) {
		this.accountId = accountId;
		this.balance = balance;
		this.user = user;
	}


	public boolean withdraw(double amount) {
		if(amount <= 0 || amount > balance) return false;
		balance -= amount;
		return true;
	}

	public boolean deposit(double amount) {
		if(amount <= 0) return false;
		balance += amount;
		return true;
	}

	public double getBalance() {
		return balance;
	}

	public User getUser() {
		return user;
	}

	public String getAccountId() { 
		return accountId;
	}
}

class Bank {

	private final String bankId;
	private final String bankName;

	private Map<String, BankAccount> accounts = new HashMap<>();

	public Bank(String bankId, String bankName) {
		this.bankId = bankId;
		this.bankName = bankName;
	}

	public String getBankId(){
		return bankId;
	}
	
	public String getBankName() {
		return bankName;
	}

	
	public void addAccount(BankAccount bankAccount) {
		accounts.put(bankAccount.getAccountId(), bankAccount);
	}

	public BankAccount getAccount(String accountId) {
		return accounts.get(accountId);
	}
}

class ATMSession {

	private final Card card;
	private final BankAccount bankAccount;

	private boolean authenticated;

	private LocalDateTime sessionStartTime;

	public ATMSession(Card card, BankAccount bankAccount)  {
		this.card = card;
		this.bankAccount = bankAccount;
		this.authenticated = false;
		sessionStartTime = LocalDateTime.now();
	}

	public Card getCard() {
		return card;
	}

	public BankAccount getAccount() {
		return bankAccount;
	}

	public boolean isAuthenticated() {
		return authenticated;
	}

	public void markAuthenticated() {
		this.authenticated = true;
	}
}

class CashInventory {

	private double availableCash;

	public CashInventory(double availableCash) {
		this.availableCash = availableCash;
	} 

	public boolean hasCash(double amount) {
		return availableCash >= amount;
	}

	public void deductCash(double amount) {
		availableCash -= amount;
	}

	public void addCash(double amount) {
		availableCash += amount;
	}

	public double getAvailableCash() {
		return availableCash;
	} 
}


class ATM {

	private final Map<String, Bank> banks;
	private final CashInventory cashInventory;

	private ATMSession atmSession;
	private ATMState state;

	public ATM(Map<String, Bank> banks, CashInventory cashInventory) {
		this.banks = banks;
		this.cashInventory = cashInventory;
		this.state = ATMState.IDLE;
		this.atmSession = null;
	}

	public void insertCard(Card card) {
		if(state == ATMState.OUT_OF_SERVICE || state != ATMState.IDLE) {
			System.out.println("ATM is out of service or busy !!!");
			return;
		}
		Bank bank = banks.get(card.getBankId());
		if(bank == null) {
			System.out.println("Unsupported bank");
			return;
		}

		BankAccount account = bank.getAccount(card.getAccountId());
		if(account == null){
			System.out.println("Invalid account");
			return;
		}

		atmSession = new ATMSession(card, account);
		state = ATMState.CARD_INSERTED;

		System.out.println("Card with cardNumber :" + card.getCardNumber() + " accepted");
		System.out.println("Please enter you PIN");
	}

	public void authenticate(String pin) {
		if(state == ATMState.OUT_OF_SERVICE) {
			System.out.println("ATM is out of service");
			return;
		}

		if(atmSession == null || state != ATMState.CARD_INSERTED){
			System.out.println("Insert Card first !!!");
			return;
		}

		Card card = atmSession.getCard();

		if(card.validatePin(pin)){
			atmSession.markAuthenticated();
			state = ATMState.AUTHENTICATED;
			System.out.println("Authentication Successful");

		}else{
			System.out.println("Invalid Pin !!!");
			ejectCard();
		}

		
	}
	public void withdraw(double amount) {

		
		if(state == ATMState.OUT_OF_SERVICE) {
			System.out.println("ATM is out of service");
			return;
		}



		if(atmSession == null){
			System.out.println("Insert Card first !!!");
			return;
		}

		if(!isAuthenticatedSession()) {
			System.out.println("Please authenticate first !!");
			return;
		}

		Transaction t = new Transaction(
						amount,
						TransactionType.WITHDRAW
					);

		BankAccount account = atmSession.getAccount();

		if(!cashInventory.hasCash(amount)) {
			t.setTransactionStatus(TransactionStatus.FAILURE);
			System.out.println("ATM does not have enough cash");
			return;
		}

		boolean withdrawn = account.withdraw(amount);

		if(!withdrawn){
			t.setTransactionStatus(TransactionStatus.FAILURE);
			System.out.println("Insufficient Account balance");
			return;
		}

		cashInventory.deductCash(amount);
		t.setTransactionStatus(TransactionStatus.SUCCESS);

		System.out.println("withdrawn Successful, transactionId : " + t.getTransactionId());

	}

	public void deposit(double amount) {

		if(state == ATMState.OUT_OF_SERVICE) {
			System.out.println("ATM is out of service");
			return;
		}

		
		if(atmSession == null){
			System.out.println("Insert Card first !!!");
			return;
		}

		if(!isAuthenticatedSession()) {
			System.out.println("Please authenticate first !!");
			return;
		}

		Transaction t = new Transaction(
						amount,
						TransactionType.DEPOSIT
					);

		BankAccount account = atmSession.getAccount();
		boolean deposited = account.deposit(amount);
		if(!deposited){
			t.setTransactionStatus(TransactionStatus.FAILURE);
			System.out.println("Deposit FAiled, Invalid deposit amount");
			return;
		}

		cashInventory.addCash(amount);
		t.setTransactionStatus(TransactionStatus.SUCCESS);

		System.out.println("Deposit Successful, transactionId : " + t.getTransactionId());
	}

	public void checkBalance() {
		if(!isAuthenticatedSession()) {
			System.out.println("Please authenticate first !!");
			return;
		}
		System.out.println("Balance : " + atmSession.getAccount().getBalance());
	}
	public void ejectCard() {

		if(state == ATMState.OUT_OF_SERVICE) {
			System.out.println("ATM is out of service");
			return;
		}

		if(atmSession == null || !atmSession.isAuthenticated()){
			System.out.println("Insert Card first !!!");
			return;
		}


		this.state = ATMState.IDLE;
		atmSession = null;
		System.out.println("Ejected card ");
		System.out.println("Thank you for using our service");
	}

	private boolean isAuthenticatedSession() {
		return state == ATMState.AUTHENTICATED &&
				atmSession != null
				&& atmSession.isAuthenticated();
	}
}

public class Main {

	public static void main(String[] args) throws InterruptedException {
		
		User u1 = new User("u1", "Sumeet");
		BankAccount ba1 = new BankAccount("acc1", 5000, u1);

		Bank b1 = new Bank("bank1", "SBI");
		b1.addAccount(ba1);

		Map<String, Bank> banks = new HashMap<>();
		banks.put(b1.getBankId(), b1);

		CashInventory cashInventory = new CashInventory(10000);

		ATM atm = new ATM(banks, cashInventory);

		Card c1 = new Card("CARD1", "456", "acc1", "bank1");

		atm.withdraw(1000);

		System.out.println();

		atm.insertCard(c1);
		atm.authenticate("456");
		System.out.println();

		atm.checkBalance();
		System.out.println();

		atm.withdraw(1000);
		atm.checkBalance();
		System.out.println();

		atm.deposit(100);
		atm.checkBalance();
		System.out.println();

		atm.ejectCard();
		System.out.println();
		
		atm.withdraw(1000);
		System.out.println();



	}
}