import java.util.Map;
import java.util.HashMap;
import java.util.List;
import java.util.ArrayList;
import java.util.Queue;
import java.util.LinkedList;


enum Direction {
	UP,
	DOWN,
	NONE
}

enum ElevatorState {
	IDLE,
	RUNNING,
	MAINTAINENCE
}


class ElevatorRequest {

	private final int sourceFloor;
	private final int destinationFloor;
	private final Direction direction;

	public ElevatorRequest(int sourceFloor, int destinationFloor) {
		this.sourceFloor = sourceFloor;
		this.destinationFloor = destinationFloor;

		this.direction = destinationFloor > sourceFloor ? Direction.UP : Direction.DOWN;
	}

	public int getSourceFloor() {
		return sourceFloor;
	}

	public int getDestinationFloor() {
		return destinationFloor;
	}

	public Direction getDirection() {
		return direction;
	}
}

class Elevator {

	private final int id;
	private int currentFloor;
	
	private Direction direction;
	private ElevatorState elevatorState;
	
	private Queue<Integer> pendingStops;

	public Elevator(int id) {
		this.id = id;
		this.currentFloor = 0;

		this.direction = Direction.NONE;
		this.elevatorState = ElevatorState.IDLE;

		this.pendingStops = new LinkedList<>();
	}

	public int getId() {
		return id;
	}

	public Direction getDirection() {
		return direction;
	}

	public int getCurrentFloor() {
		return currentFloor;
	}

	public ElevatorState getElevatorState() {
		return elevatorState;
	}

	public void move(){
		
		if(elevatorState == ElevatorState.MAINTAINENCE) {
			return;
		}
		
		if(pendingStops.isEmpty()) {
			elevatorState = ElevatorState.IDLE;
			direction = Direction.NONE;
			return;
		}

		int targetFloor = pendingStops.peek();
		if(currentFloor < targetFloor){
			direction = Direction.UP;
			currentFloor++;
		}else if(currentFloor > targetFloor) {
			direction = Direction.DOWN;
			currentFloor--;
		}

		if(currentFloor == targetFloor) {
			pendingStops.poll();

			openDoor();
			closeDoor();
		}
	}


	public void addStop(int floor){
		pendingStops.offer(floor);
		if(elevatorState != ElevatorState.MAINTAINENCE) {
			elevatorState = ElevatorState.RUNNING;
		}
	}

	public void openDoor() {
		System.out.println("Elevator " + id + " open door at floor " + currentFloor);
		// direction = Direction.NONE;
		// elevatorState = ElevatorState.IDLE;

	}
	public void closeDoor() {
		System.out.println("Elevator " + id + " closing door at floor " + currentFloor);
		
		if(pendingStops.isEmpty()) {
			elevatorState = ElevatorState.IDLE;
			direction = Direction.NONE;
		}
	}

	public void outOnMaintenance() {
		elevatorState = ElevatorState.MAINTAINENCE;
		direction = Direction.NONE;
	}
}

class ElevatorController {

	private final List<Elevator> elevators;

	public ElevatorController(List<Elevator> elevators) {
		this.elevators = elevators;
	}

	public boolean canServeRequest(Elevator elevator, ElevatorRequest request) {

		if(elevator.getElevatorState() == ElevatorState.MAINTAINENCE) return false;
		if(elevator.getElevatorState() == ElevatorState.IDLE) return true;

		if(elevator.getDirection() == Direction.UP 
				&& request.getDirection() == Direction.UP 
				&& elevator.getCurrentFloor() <= request.getDestinationFloor()
			){
			return true;
		}
		
		if(elevator.getDirection() == Direction.DOWN 
				&& request.getDirection() == Direction.DOWN 
				&& elevator.getCurrentFloor() >= request.getDestinationFloor()
			){
			return true;
		}

		

		return false;

	}

	public Elevator findBestElevator(ElevatorRequest request) {
		
		
		Elevator bestElevator = null;
		
		int bestScore = Integer.MAX_VALUE;

		for(Elevator elevator : elevators) {
			
			if(canServeRequest(elevator, request)) {
				int distance = Math.abs(elevator.getCurrentFloor() - request.getSourceFloor());

				if(distance < bestScore) {
					bestScore  = distance;
					bestElevator = elevator;
				}
			}
		}


		return bestElevator;
	}

	public void assignRequest(ElevatorRequest request) {
		
		Elevator elevator = findBestElevator(request);

		if(elevator == null) {
			System.out.println("No available Elevator");
			return;
		}

		elevator.addStop(request.getSourceFloor());
		elevator.addStop(request.getDestinationFloor());

		System.out.println("Elevator  "+ elevator.getId() + " assigned");
	}

}




class Building {

	private int id;
	private int floors;
	private final List<Elevator> elevators;
	private final ElevatorController controller;

	public Building(int id, int floors, List<Elevator> elevators) {
		this.id = id;
		this.floors = floors;
		this.elevators = elevators;
		this.controller = new ElevatorController(elevators);
	}

	public void requestElevator(ElevatorRequest request) {
		if(request.getDestinationFloor() > floors) {
			System.out.println("Max floors in Building " + id + " are : " + floors);
			
		}
		controller.assignRequest(request);
	}

	public List<Elevator> getElevators() {
		return elevators;
	}

	
}




public class Main {

	public static void main(String[] args) throws InterruptedException {
		
		Elevator E1 = new Elevator(1);
		Elevator E2 = new Elevator(2);
		Elevator E3 = new Elevator(3);
		Elevator E4 = new Elevator(4);

		Building b1 = new Building(1, 5, List.of(E1, E2, E3, E4));
		ElevatorRequest er = new ElevatorRequest(0, 2);
		b1.requestElevator(er);
		b1.requestElevator(new ElevatorRequest(0, 5));
		b1.requestElevator(new ElevatorRequest(4, 5));
		b1.requestElevator(new ElevatorRequest(5, 2));
		b1.requestElevator(new ElevatorRequest(0, 1));
		b1.requestElevator(new ElevatorRequest(2, 4));
		
		for(int i =0; i < 15; i++) {
			E1.move();
			E2.move();
			E3.move();
			E4.move();
		}


	}
}