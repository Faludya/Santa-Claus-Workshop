package Task1;

import java.util.ArrayList;
import java.util.Random;
import java.util.concurrent.Semaphore;
import java.util.concurrent.locks.ReentrantLock;

public class Factory extends Thread {
	private int id;
	private int size;
	private boolean map[][];
	private ArrayList<Elf> elves = new ArrayList<Elf>();
	private ArrayList<Integer> gifts = new ArrayList<Integer>();
	private ReentrantLock factoryLock = new ReentrantLock();
	private ReentrantLock elvesListLock = new ReentrantLock();
	private Semaphore reindeerSemaphore = new Semaphore(10);
	private ReentrantLock giftsLock = new ReentrantLock();

	public Factory(int id, int size) {
		this.id = id;
		this.size = size;
		this.map = new boolean[size][size];
	}

	public void run() {
		while (true) {
			// ask the elves for their position every 3 seconds
			try {
				askElvesForPosition();
				Thread.sleep(3000);
			} catch (InterruptedException e) {
				e.printStackTrace();
			}

		}
	}

	public boolean createElf() {
		Random rand = new Random();

		// no other thread can access the list while an elf is created
		elvesListLock.lock();

		// create random coordinates at which to spawn
		int X = rand.nextInt(size);
		int Y = rand.nextInt(size);

		// if the place is not available (other elf is on it)
		if (map[X][Y]) {
			elvesListLock.unlock();
			return false;
		} else {
			// create new elf, mark the place on the map and start its thread
			Elf newElf = new Elf(Workshop.noTotalEvles, X, Y, this);
			map[X][Y] = true;
			elves.add(newElf);

			newElf.start();
			newElf.reportSpawnPosition();

			// now that we finished altering the list, we can unlock it
			elvesListLock.unlock();
			return true;
		}
	}

	public void retireElf(Elf elf) {
		try {
			//no elf is allowed to move or be created while another is retired
			elvesListLock.lock();
			factoryLock.lock();

			elves.remove(elf);
			int X = elf.getXCoordinate();
			int Y = elf.getYCoordinate();
			map[X][Y] = false;

			System.out.println("Retired Elf #" + elf.getElfId() + " from Factory #" + id);

		} finally {
			elvesListLock.unlock();
			factoryLock.unlock();
		}
	}
	
	public void moveElf(Elf elf) {
		// getting elf information
		int X = elf.getXCoordinate();
		int Y = elf.getYCoordinate();
		int gift = elf.getGift();
		int elfId = elf.getElfId();

		try {
			// one elf at a time can move inside the factory
			factoryLock.lock();

			if (canMoveRight(X, Y)) {
				// update factory map
				map[X][Y] = false;
				map[X][Y + 1] = true;
				// because the elf moved, it created a gift
				createGift(gift, elfId);
				// update its position
				elf.updatePosition(X, Y + 1);
				// request all elves to report their position
				askElvesForPosition();

			} else if (canMoveUp(X, Y)) {
				// update factory map
				map[X][Y] = false;
				map[X - 1][Y] = true;
				// because the elf moved, it created a gift
				createGift(gift, elfId);
				// update its position
				elf.updatePosition(X - 1, Y);
				// request all elves to report their position
				askElvesForPosition();

			} else if (canMoveDown(X, Y)) {
				// update factory map
				map[X][Y] = false;
				map[X + 1][Y] = true;
				// because the elf moved, it created a gift
				createGift(gift, elfId);
				// update its position
				elf.updatePosition(X + 1, Y);
				// request all elves to report their position
				askElvesForPosition();

			} else if (canMoveLeft(X, Y)) {
				// update factory map
				map[X][Y] = false;
				map[X][Y - 1] = true;
				// because the elf moved, it created a gift
				createGift(gift, elfId);
				// update its position
				elf.updatePosition(X, Y - 1);
				// request all elves to report their position
				askElvesForPosition();
			} else {
				// if an elf cannot move, it will stop until it can find a new direction
				elf.pauseWork();
			}
		} finally {
			factoryLock.unlock();
		}
	}

	private void askElvesForPosition() {
		try {
			factoryLock.lock(); // elves are unable to move while reporting position
			elvesListLock.lock(); // elves cannot be created while others are reporting their position
			giftsLock.lock(); // because they cannot move, they should not be able to sent gifts

			for (Elf elf : elves) {
				elf.reportPosition();
			}
		} finally {
			elvesListLock.unlock();
			factoryLock.unlock();
			giftsLock.unlock();
		}
	}

	public int getGift() {
		int gift = 0;
		try {
			try {
				reindeerSemaphore.acquire(); // try to acquire permit to take the gifts
			} catch (InterruptedException e) {
				e.printStackTrace();
			}

			// only one reindeer at a time can use the list of gifts
			giftsLock.lock();
			try {
				gift = gifts.get(gifts.size() - 1);
				gifts.remove(gifts.size() - 1);
			} catch (Exception exception) {
				gift = 0;
			}
		} finally {
			giftsLock.unlock();
			reindeerSemaphore.release();
		}

		return gift;
	}

	private void createGift(int gift, int elfId) {
		try {
			giftsLock.lock(); // reindeer are not allowed to take gifts while one is created

			gifts.add(gift);
			System.out.println("Gift ~" + gift + "~ was created by Elf #" + elfId);
		} finally {
			giftsLock.unlock();
		}
	}

	public ReentrantLock getFactoryLock() {
		return factoryLock;
	}

	public int getNoElves() {
		return elves.size();
	}

	public int getSize() {
		return size;
	}

	public int getFactoryId() {
		return id;
	}

	private boolean canMoveLeft(int X, int Y) {
		if (Y - 1 > 0) {
			if (!map[X][Y - 1]) {
				return true;
			}
		}
		return false;
	}

	private boolean canMoveDown(int X, int Y) {
		if (X + 1 < size) {
			if (!map[X + 1][Y]) {
				return true;
			}
		}
		return false;
	}

	private boolean canMoveUp(int X, int Y) {
		if (X - 1 > 0) {
			if (!map[X - 1][Y]) {
				return true;
			}
		}
		return false;
	}

	private boolean canMoveRight(int X, int Y) {
		if (Y + 1 < size) {
			if (!map[X][Y + 1]) {
				return true;
			}
		}
		return false;
	}
}
