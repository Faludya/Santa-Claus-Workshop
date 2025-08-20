package Task1;

import java.util.Random;

/*This represents the elf as a thread */
public class Elf extends Thread {
	private int id;
	private Coordinates coordinates;
	private int gift = 0;
	private Factory factory;

	public Elf(int id, int X, int Y, Factory factory) {
		this.id = id;
		this.coordinates = new Coordinates(X, Y);
		this.factory = factory;
	}

	public void run() {
		while (true) {
			gift = gift + id;
			// move elf in the factory
			factory.moveElf(this);
			// the elf will rest for 30 milliseconds
			try {
				Thread.sleep(30);
			} catch (InterruptedException e) {
				e.printStackTrace();
			}

			if (Workshop.elfRetireSemaphore.tryAcquire()) {
				factory.retireElf(this);
				
				break;
			}
		}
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
		// if an elf is surrounded it will stop working until a free direction is
		// available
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
