package Task2;

import java.util.Random;
import java.util.concurrent.locks.ReentrantLock;

/*This represents the elf as a thread */
public class Elf extends Thread {
	private int id;
	private Coordinates coordinates;
	private int gift = 0;
	private Factory factory;

	private DiagonalSemaphore diagonalSemaphore;
	private ReentrantLock lock;
	
	public Elf(int id, int X, int Y, Factory factory) {
		this.id = id;
		this.coordinates = new Coordinates(X, Y);
		this.factory = factory;
		
		diagonalSemaphore = new DiagonalSemaphore(factory.getSize());
		lock = new ReentrantLock();
	}

	public void run() {
		while (true) {
			gift = gift + id;
			lock.lock();
			// move the elf in the factory
			factory.moveElf(this);
			lock.unlock();
			if(coordinates.X_Coordinate == coordinates.Y_Coordinate) {
				diagonalSemaphore.acquire(id);
			}
			// The elf sleeps 30 milliseconds after creating a gift
			try {
				Thread.sleep(30);
			} catch (InterruptedException e) {
				e.printStackTrace();
			}
		}
	}
	
	public void setDiagonalSemaphore(DiagonalSemaphore semaphore) {
		this.diagonalSemaphore = semaphore;
	}
	
	public void updatePosition(int newX, int newY) {
		coordinates.X_Coordinate = newX;
		coordinates.Y_Coordinate = newY;
	}

	public int getElfId() {
		return id;
	}

	public int getXCoordinate() {
		return coordinates.X_Coordinate;
	}

	public int getYCoordinate() {
		return coordinates.Y_Coordinate;
	}

	public int getGift() {
		return gift;
	}

	public void pauseWork() {
		Random rand = new Random();
		long sleepTime = rand.nextInt(50) + 10;
		// if an elf is surrounded it will stop working until a free direction is available
		try {
			Thread.sleep(sleepTime);
		} catch (InterruptedException e) {
			e.printStackTrace();
		}

	}

	public void reportPosition() {
		System.out.println("Elf #" + id + " is at (" + coordinates.X_Coordinate + "," + coordinates.Y_Coordinate
				+ ") in Factory #" + factory.getFactoryId());
	}

	public void reportSpawnPosition() {
		System.out.println("Spawned Elf #" + id + " at (" + coordinates.X_Coordinate + "," + coordinates.Y_Coordinate
				+ ") in Factory #" + factory.getFactoryId());
	}

}
