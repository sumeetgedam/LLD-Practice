import java.util.*;
import java.io.*;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.stream.Collectors;
import java.util.concurrent.Semaphore;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;
// everything inside java.lang is imported by default
// custom exception by extending exception class

// As per your concern, please follow the steps below:
// Step:1 If you do not have the challan receipt: 
//     Log into the e-Filing portal using your credentials. Navigate to e-File > e-Pay Tax > Payment History From here,you can download the challan details. 
//         1) if payment status is success-payment status is success 
//         2) if payment status is fail-visit bank for refund 
//         3) Awaiting for Bank Confirmation-visit bank 
// Step:2 If you already have the challan receipt: 
//     You are required to enter the payment details manually navigate to
//      e-File > Income Tax Return > File Income Tax Return > Select Assessment Year Click on Resume Filing 
//      and go to the "Tax Paid" section under Advance Tax and Self-Assessment Tax payments. 
//      Click on Add Another and enter all the payment details (BSR code, Serial Number of Challan, Amount, and Date of Deposit). 
//      Then click on Save and Confirm and proceed to submit the return. Date of Deposit. Then click Save and Confirm and proceed to submit the return.


class treeNode {
    int data;
    treeNode left;
    treeNode right;

    public treeNode(int key){
        data = key;
        left = null;
        right = null;
    }

}


class Node 
{
    int data;
    Node next;
}
class LinkedList 
{
    Node head;
    
    public void insert(int data)
    {
        Node node = new Node();
        node.data = data;
        node.next = null;
        
        if(head==null)
        {
            head = node;
        }
        else
        {
            Node n = head;
            while(n.next!=null)
            {
                n = n.next;
            }
            n.next =  node;
        }
        
    }
    public void insertAtStart(int data)
    {
        Node node = new Node();
        node.data = data;
        node.next = null;
        node.next = head;
        head = node;
    }
    
    public void insertAt(int index,int data)
    {
        Node node = new Node();
        node.data = data;
        node.next = null;
        
        if(index==0)
        {
            insertAtStart(data);
        }
        else{
        Node n = head;
        for(int i=0;i<index-1;i++)
        {
            n = n.next;
        }
        node.next = n.next;
        n.next = node;
        }
    }
    
    public void deleteAt(int index)
    {
        if(index==0)
        {
            head = head.next;
        }
        else
        {
            Node n = head;
            Node n1 = null;
            for(int i=0;i<index-1;i++)
            {
                n = n.next;
            }
            n1 = n.next;
            n.next = n1.next;
            //System.out.println("n1 " + n1.data);
            n1 = null;
        }
    }
    
    public void show()
    {
        Node node = head;
        
        while(node.next!=null)
        {
            System.out.println(node.data);
            node = node.next;
        }
        System.out.println(node.data);
    }

    public List<Integer> inOrderTraversal(treeNode root){
        List<Integer> list  = new ArrayList<>();
        if(root == null){
            return list;
        }
        Stack<treeNode> stack = new Stack<>();
        while(root != null || !stack.empty()){
            while(root != null){
                stack.push(root);
                root = root.left;
            }
            root = stack.pop();
            list.add(root.data);
            root = root.right;
        }
        return list;
    }

}

class Person {
    void greet(Person person){
        System.out.println("Hello, "+ person);
    }
    void introduce(){
        greet(this);
    }
    @Override
    public String toString(){
        return "I am a Person instance";
    }
}


class SampleDemo implements Runnable{
    // private Thread t;
    // private String threadName;
    private boolean doStop = false;

    // SampleDemo(String threadName){
    //     this.threadName = threadName;
    // }
    public synchronized void doStop(){
        this.doStop = true;
    }

    public synchronized boolean keepRunning(){
        return this.doStop == false;
    }

    @Override
    public void run(){
        while(keepRunning()){
            System.out.println("myRunnable Running");
            try{
                Thread.sleep(5*1000);
            }catch(InterruptedException e){
                e.printStackTrace();
            }
        }
    }
    // public void start(){
    //     if(t == null){
    //         t = new Thread(this, threadName);
    //         t.start();
    //     }
    // }
}

class SemaphoreVsLock {
    private final Semaphore semaphore = new Semaphore(3);
    private final Lock lock = new ReentrantLock();

    public void accessWithSemaphore(){
        try{
            semaphore.acquire();
            System.out.println(Thread.currentThread().getName() + " accessing resource with Semaphore");
            Thread.sleep(1000);
        }catch(InterruptedException e){
            e.printStackTrace();
        }finally{
            System.out.println(Thread.currentThread().getName() + " releasing Semaphore permit");
            semaphore.release();
        }
    }

    public void accessWithLock(){
        lock.lock();
        try{
            System.out.println(Thread.currentThread().getName() +  " accessing resource with Lock");
            Thread.sleep(1000);
        }catch(InterruptedException e){
            e.printStackTrace();
        }finally{
            System.out.println(Thread.currentThread().getName() + " releasing lock");
            lock.unlock();
        }
    }

}

class MyThread extends Thread {

    public void run(){
        System.out.println("in MyThread");
    }
}

public class HelloWorld {

    private volatile boolean hasNewFrame = false;
    long iterations = 1_000_000_000;
    private ThreadLocal threadLocal = new ThreadLocal();
    private static boolean printLetter = true;
    private static final Object lockObject = new Object();
    

    
	
	public static void main(String args[]) throws IOException{
        // t = new int[wt.length + 1][W + 1];
        // Arrays.stream(t).forEach(a -> Arrays.fill(a, -1));
		// String[] arr = {"Morgan", "Stanley", "Accolite"};
        // int n=arr.length;
        // String s = "";
        // for (int i=0; i < n ;i++ ) {

        //     s += arr[i].toLowerCase();
        // }
        // int count[] = new int[256];
        // int len = s.length();
        // for(int i=0;i < len; i++){
        //     count[s.charAt(i)]++;
        // }
        // char ch[] = new char[s.length()];
        // for (int i = 0; i < len; i++) {
        //     ch[i] = s.charAt(i);
        //     int find = 0;
        //     for (int j = 0; j <= i; j++) {
 
        //         // If any matches found
        //         if (s.charAt(i) == ch[j])
        //             find++;
        //     }
 
        //     if (find == 1)
        //         System.out.println(
        //             "Number of Occurrence of "
        //             + s.charAt(i)
        //             + " is:" + count[s.charAt(i)]);
        // }

        // Map<String, Integer> mp = new HashMap<>();

        // for(int i =0; i < n ; i++){
        //     String x = arr[i].toLowerCase();
        //     int l = x.length();
        //     for(int j = 0; j < l; j++){
        //         if (!mp.containsKey(x[i]))
        //             mp.put(x[j], 0);
        //         mp.put(x[j], mp.get(x[j]) + 1);
        //     }
        // }
        // for(Map.Entry<String, Integer> x:mp.entryset()){
        //     System.out.println(x.getKey() + " " + x.getValue());
        // }

        // String s1 = "AB34D";
        // String s2 = "";
        // for(int i = 0; i < s1.length(); i++){
        //     if(!Character.isDigit(s1.charAt(i))){
        //         s2 += s1.charAt(i);
        //     }
        // }
        // System.out.println(s2);
        // System.out.println((int)('a'));
        // System.out.println(Integer.parseInt(String.valueOf(97)));
        // SampleDemo A = new SampleDemo("A");
        // SampleDemo B = new SampleDemo("B");
        // B.start();
        // A.start();
        // HashMap<Integer,Integer> map=new HashMap<Integer,Integer>();//Creating HashMap    
        //    map.put(1,3);  //Put elements in Map  
        //    map.put(2,3);    
        //    map.put(3,3);   
        //    map.put(4,3);  
        //    System.out.println(map.get(1)+1);

        // int[] dp = new int[3];
        // System.out.println(dp[0]);

        // String ddd = "asasasa";
        // System.out.println(ddd.length());
        // boolean flag = true;
        // int arr[] = new int[4];
        System.out.println(Thread.currentThread().getName());
        // Thread t_1 = new Thread("MyThread"){
        //     public void run(){
        //         System.out.println("anonymous class");
        //     }
        // };
        // t_1.start();
        // System.out.println(t_1.getName());
        // for(int i=0; i < 10; i++){
        //     new Thread(""+i){
        //         public void run(){
        //             System.out.println("Thread: "+getName()+ " running");
        //         }
        //     }.start();
        //     try{
        //         Thread.sleep(6 * 1000);
        //     }catch(InterruptedException e){
        //         e.printStackTrace();
        //     }
        // }
        // System.out.println(Thread.currentThread().getName());

        // SampleDemo myRunnable = new SampleDemo();
        // Thread thread = new Thread(myRunnable);
        // thread.start();
        // try{
        //     Thread.sleep(3*1000);
        // }catch(InterruptedException e){
        //     e.printStackTrace();
        // }
        // myRunnable.doStop();
        // Thread thread = new Thread(new Runnable(){
        //     @Override
        //     public void run(){
        //         System.out.println("Daemon Thread Running");
        //     }
        // });
        // thread.setDaemon(true);
        // thread.start();
        // try{
        //     // thread.join();
        //     Thread.sleep(2000);
        // }catch(InterruptedException e){
        //     e.printStackTrace();
        //     throw new RuntimeException(e);
        // }
        // Runnable runnable = () -> {
        //     for(int i = 0; i < 10; i++){
        //         System.out.println("Index : "+ i);
        //     }
        // };
        // Thread vThread = Thread.ofVirtual().unstarted(runnable);
        // vThread.start();
        // try{
        //     vThread.join();
        //     // Thread.sleep(2000);
        // }catch(InterruptedException e){
        //     e.printStackTrace();
        //     throw new RuntimeException(e);
        // }
        
        // Runnable letterRunnable = new Runnable(){
        //     @Override
        //     public void run(){
        //         for(char ch = 'A'; ch <= 'Z'; ch++){
        //             synchronized(lockObject){
        //                 if(!printLetter){
        //                     try{
        //                         lockObject.wait();
        //                     }catch(InterruptedException e){
        //                         throw new RuntimeException(e);
        //                     }
        //                 }
        //                 System.out.print(ch + " ");
        //                 printLetter = false;
        //                 lockObject.notify();
        //             }
        //         }
        //     }
        // };
        // Runnable numberRunnable = new Runnable(){
        //     @Override
        //     public void run(){
        //         for(int i = 1; i <= 26; i++){
        //             synchronized(lockObject){
        //                 if(printLetter){
        //                     try{
        //                         lockObject.wait();
        //                     }catch(InterruptedException e){
        //                         throw new RuntimeException(e);
        //                     }
        //                 }

        //                 System.out.print(i + " ");
        //                 printLetter = true;
        //                 lockObject.notify();
        //             }
        //         }
        //     }
        // };

        // Thread letterThread = new Thread(letterRunnable);
        // Thread numberThread = new Thread(numberRunnable);

        // letterThread.start();
        // numberThread.start();

        // try{
        //     letterThread.join();
        //     numberThread.join();
        // }catch(InterruptedException e){
        //     throw new RuntimeException(e);
        // }
        // List<String> list = new ArrayList<>();
        // list.add("124");
        // list.add("465");
        // list.add("975");
        // Collections.addAll(list, "1", "2", "3");
        // Set<String> set = new HashSet<>();
        // set.add("124");
        // set.add("465");
        // set.add("975");
        // System.out.println();
        // Iterator<String> iter_1 = list.iterator();
        // while(iter_1.hasNext()){
        //     String value = iter_1.next();
        //     System.out.print(value + " ");

        // }
        // iter_1.forEachRemaining((ele)->{
        //     System.out.print(ele + " ");
        // });
        // for(String ele: list){
        //     System.out.print(ele.toString() + " ");
        // }
        // list.forEach((ele)->System.out.print(ele + " "));
        // System.out.println();
        // Iterator<String> iter_2 = set.iterator();
        // while(iter_2.hasNext()){
        //     System.out.print(iter_2.next() + " ");
        // }
        // System.out.println();

        // for(int i = 0; i < 8; i++){
        //     System.out.print(list.get(0) + " ");
        //     Collections.shuffle(list);
        // }
        // System.out.println();
        // List<Integer> list_1 = new ArrayList<>();
        // list_1.add(1);
        // list_1.add(2);
        // list_1.add(3);
        // list_1.add(4);
        // list_1.add(5);
        // list_1.add(6);
        // System.out.println(list_1.stream().distinct().collect(Collectors.toList()));
        // list_1.stream().forEach((ele)->System.out.print(ele+ " "));
        // System.out.println(list_1.stream().min((val_1, val_2) -> {return val_1.compareTo(val_2);}));
        // System.out.println(list_1.stream().max((val_1, val_2) -> {return val_1.compareTo(val_2);}));

        // Map<Object, String> mp = new HashMap<>();
        // mp.put(1, "avd");
        // mp.put(2, "bfd");
        // mp.put(new treeNode(2), "osid");
        // ExecutorService executor = Executors.newFixedThreadPool(3);
        
        // SemaphoreVsLock example = new SemaphoreVsLock();
        // for(int i=1; i <=5; i++){
        //     Thread semaphoreThread = new Thread(example::accessWithSemaphore, "semaphoreThread-"+i);
        //     Thread lockThread = new Thread(example::accessWithLock, "LockThread-"+i);

        //     semaphoreThread.start();
        //     lockThread.start();
        // }
        // System.out.println(Runtime.getRuntime().availableProcessors());

        // System.out.println(Double.POSITIVE_INFINITY);
        // System.out.println(Integer.MAX_VALUE);
        // System.out.println(new StringBuilder(124).reverse().toString());
        // List<Integer> arrInt = new ArrayList<>(100);

        // String str = "aaaaabbbbbbbnjjjj";
        // int[] count = new int[26];
        // str.chars().forEach(val -> count[val-'a']++);
        // Arrays.stream(count).forEach(System.out::print);
        // System.out.println();
        // System.out.println(String.valueOf(str.toCharArray()));
        // String s = "B10+H";
        // System.out.println(Character.isLetter(s.charAt(0)));
        BufferedReader read = new BufferedReader(new InputStreamReader(System.in));
        StringTokenizer stok = new StringTokenizer(read.readLine());
        System.out.println( Integer.parseInt(stok.nextToken()) + " " + Integer.parseInt(stok.nextToken()));
        System.out.println(Thread.currentThread().getName());



        


	}
    
    
    
}



// To Run
// javac HelloWorld.java
// java -classpath F:\Java\tp HelloWorld

