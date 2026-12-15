package RadixLab;

import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.io.FileNotFoundException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Scanner;
import java.io.File;

import javax.swing.JFileChooser;
import javax.swing.JPanel;
import javax.swing.JOptionPane;

public class Sorter extends JPanel {
	// Variables
	boolean LSD, isCumulative;
	int base;
	ArrayList<Integer> nums;
	Piece[] pieces;
	int[] counting;
	int delay; // Time to pause for highlights
	// sections being sorted
	int activeStart = -1;
	int activeEnd = -1;
	// current register being incremented
	int activeBucket = -1;
	int currentDigit = 0;
	int speed = 5;

	// Constructor
	public Sorter() {
		isCumulative = false;
		delay = 730;//so it's easy to follow along
		nums = new ArrayList<Integer>();

		// 1. Prompt for Base
		String baseInput = JOptionPane.showInputDialog(null, "Enter the base (default is base 10):", "Base Selection",
				JOptionPane.QUESTION_MESSAGE);
		try {
			base = Integer.parseInt(baseInput);
		} catch (Exception e) {
			base = 10; // Default to 10 if they click cancel or type text
		}

		// 2. Prompt for LSD or MSD
		String[] options = { "LSD", "MSD" };
		int choice = JOptionPane.showOptionDialog(null, "Which sorting method?", "Sort Type",
				JOptionPane.DEFAULT_OPTION, JOptionPane.QUESTION_MESSAGE, null, options, options[0]);
		// choice is 0 for LSD, 1 for MSD
		LSD = (choice == 0);
		counting = new int[base];

		loadCSV();

	}

	// Getters and Setters
	public void setSpeed(int speed) {
		this.speed = speed;
		this.delay = 1500 / speed; // Higher speed = shorter pause (1500ms down to 75ms)
	}

	/**
	 * Loads the CSV numbers into the list
	 */
	public void loadCSV() {
		JFileChooser chooser = new JFileChooser();

		// Opens the dialog window centered on the screen
		int returnVal = chooser.showOpenDialog(null);

		// Check if the user clicked "Open" (Approve)
		if (returnVal == JFileChooser.APPROVE_OPTION) {
			File selectedFile = chooser.getSelectedFile();

			try {
				Scanner scanner = new Scanner(selectedFile);
				while (scanner.hasNext()) {
					String str = scanner.nextLine();
					try {
						nums.add(Integer.parseInt(str));
					} catch (Exception e) {
						// just ignore random strings (if Mr. Mouradov's file is messy
					}
				}
				scanner.close();
				// Create pieces with the numbers in the file
				pieces = new Piece[nums.size()];
				for (int i = 0; i < nums.size(); i++) {
					pieces[i] = new Piece();
					pieces[i].setNumber(nums.get(i));
					// line the pieces up in a queue
					pieces[i].setLocation(50 + (i * 24), 600);
				}

			} catch (FileNotFoundException e) {
				System.out.println("File not found!");
			}
		} else {
			// User closed the window or cancelled file chooser
			System.out.println("No file selected.");
		}
	}

	// Graphics Methods
	// NOTE: AI aided in this heavily (however, I do understand what is going on
	// I made sure to not vibecode without understanding

	public void paintComponent(Graphics g) {
		super.paintComponent(g);// clear background
		Graphics2D g2 = (Graphics2D) g;
		g2.setRenderingHint(java.awt.RenderingHints.KEY_ANTIALIASING, java.awt.RenderingHints.VALUE_ANTIALIAS_ON);

		drawBackground(g2);

		if (pieces == null)
			return;

		g2.setFont(g2.getFont().deriveFont(java.awt.Font.BOLD, 10f));

		for (int i = 0; i < pieces.length; i++) {
			Piece p = pieces[i];
			if (p == null)
				continue;

			// get helpful variables
			int px = p.getX();
			int py = p.getY();

			// 1. Shoulders (top-down rounded torso)
			g2.setColor(p.getShirtColor());
			g2.fillRoundRect(px, py + 10, 22, 12, 8, 8);
			g2.setColor(Color.BLACK);
			g2.drawRoundRect(px, py + 10, 22, 12, 8, 8);

			// 2. Head (centered circle)
			g2.setColor(p.getHairColor());
			g2.fillOval(px + 5, py + 9, 12, 12);
			g2.setColor(Color.BLACK);
			g2.drawOval(px + 5, py + 9, 12, 12);

			// 3. Ticket held in front (slides up with ticketOffset)
			int ty = py - 4 + p.getTicketOffset();
			if (i >= activeStart && i <= activeEnd) {
				g2.setColor(new Color(255, 204, 0)); // Gold (active section)
			} else {
				g2.setColor(Color.WHITE);
			}
			g2.fillRect(px, ty, 22, 14);

			// ticket number
			g2.setColor(Color.BLACK);
			g2.drawRect(px, ty, 22, 14);
			g2.drawString(String.valueOf(p.getNumber()), px + 2, ty + 11);
		}
	}

	/**
	 * Draws the background of McDonald's
	 * 
	 * @param g2
	 */
	private void drawBackground(Graphics2D g2) {
		int w = getWidth();
		int h = getHeight();

		// Wall & Floor
		g2.setColor(new Color(255, 248, 231)); // Cream wall
		g2.fillRect(0, 0, w, 140);
		g2.setColor(new Color(225, 225, 225)); // Tile floor
		g2.fillRect(0, 140, w, h - 140);

		// Red Menu Banner & Golden "M"
		g2.setColor(new Color(218, 41, 28)); // McDonald's Red
		g2.fillRect(0, 0, w, 50);
		g2.setColor(new Color(255, 199, 44)); // Golden Arches Yellow
		g2.setFont(g2.getFont().deriveFont(java.awt.Font.BOLD, 28f));
		g2.drawString("M", 25, 35);

		// Status text (Method & Current Place Value)
		g2.setColor(Color.WHITE);
		g2.setFont(g2.getFont().deriveFont(java.awt.Font.BOLD, 16f));
		String mode = LSD ? "LSD Sort" : "MSD Sort";
		String place = (currentDigit > 0) ? " | Evaluating Digit Place: " + currentDigit : " | Ready / Done";
		g2.drawString(mode + place, 75, 32);
		
		//Draw explanation for the code
		g2.setColor(new Color(255, 199, 44)); // Golden Arches Yellow
		g2.setFont(g2.getFont().deriveFont(java.awt.Font.BOLD, 14f));
		String lore = "Welcome to McDonald's! Meals are served in ascending ticket order.";
		int textWidth = g2.getFontMetrics().stringWidth(lore);
		g2.drawString(lore, w - textWidth - 25, 32);

		// Draw Pickup Counters (Buckets 0 to base - 1)
		g2.setFont(g2.getFont().deriveFont(java.awt.Font.BOLD, 13f));
		for (int i = 0; i < base; i++) {
			int bx = 50 + (i * 120);
			int by = 65;

			// Counter Booth
			g2.setColor(new Color(218, 41, 28));
			g2.fillRect(bx, by, 90, 65);

			// Highlight border when this register is actively counting
			if (i == activeBucket) {
				g2.setColor(new Color(255, 204, 0));
				g2.setStroke(new java.awt.BasicStroke(3f));
				g2.drawRect(bx - 1, by - 1, 92, 67);
				g2.setStroke(new java.awt.BasicStroke(1f));
			}

			// Countertop ledge
			g2.setColor(Color.DARK_GRAY);
			g2.fillRect(bx, by + 50, 90, 15);

			// Register Number Label
			g2.setColor(new Color(255, 199, 44));
			g2.drawString("#" + i, bx + 36, by + 18);

			// Digital Screen Badge for Count
			g2.setColor(new Color(30, 30, 30));
			g2.fillRoundRect(bx + 10, by + 24, 70, 20, 6, 6);

			g2.setColor(i == activeBucket ? new Color(100, 255, 100) : Color.WHITE);
			String prefix = isCumulative ? "Sum: " : "Count: ";
			String countText = prefix + (counting != null ? counting[i] : 0);
			g2.drawString(countText, bx + 17, by + 38);
		}

		// Main Waiting Queue Strip
		g2.setColor(new Color(200, 200, 200));
		g2.fillRect(45, 595, 1210, 40);
		g2.setColor(Color.DARK_GRAY);
		g2.drawString("ORDER QUEUE", 50, 588);
	}

	/**
	 * Helper to pause execution
	 * 
	 * @param ms - the amount of milliseconds the repaints wait by
	 */
	private void sleep(int ms) {
		try {
			Thread.sleep(ms);
		} catch (Exception e) {
		}
	}

	// Helper to smoothly slide all pieces to their targets
	private void animateMovement() {
		boolean isMoving = true;// to begin the loop
		while (isMoving) {
			isMoving = false;// if the objects finally get to their target positions
			for (Piece p : pieces) {
				if (p.stepTowardsTarget(speed)) {// will return false if they are at their positions
					isMoving = true; // Keep looping if anyone is still moving
				}
			}
			repaint();
			sleep(10); // 10ms per frame for smooth 60fps sliding
		}
	}

	// Sort Methods

	public void radixSort() {
		if (pieces == null) {
			System.out.println("Error: no numbers to sort!");
			return;
		}

		// Find Greatest Digit Place (ones, tens, hundreds, etc)
		// Begin with finding greatest number
		int max = pieces[0].getNumber();
		for (Piece p : pieces) {
			if (p.getNumber() > max) {
				max = p.getNumber();
			}
		}

		// Find the highest digit place in this number
		int maxDigit = 1;
		while (max / maxDigit >= 10) {
			maxDigit *= 10;
		}
		if (LSD) {
			lsdHelper(maxDigit, pieces);
		} else {
			msdHelper(maxDigit, 0, pieces.length - 1, pieces);
		}

		// Reset the highlights
		activeStart = -1;
		activeEnd = -1;
		currentDigit = 0;
		counting = new int[base];
		isCumulative = false;
		activeBucket = -1;
		repaint();

		//System.out.println("Sorted Array: " + Arrays.toString(pieces));
	}

	private void lsdHelper(int maxDigit, Piece[] arr) {
		// use counting sort on entire array
		for (int digit = 1; digit <= maxDigit; digit *= 10) {
			countingSort(digit, 0, arr.length - 1, arr);
		}
	}

	private void msdHelper(int digit, int start, int end, Piece[] arr) {
		// If there is nothing else to sort--base case
		if (start >= end || digit == 0)
			return;

		int[] bounds = countingSort(digit, start, end, arr);

		// Recursively sort each sub-bucket based on the next digit
		for (int i = 0; i < base; i++) {
			// recursively check individual section
			int bucketStart = start + (i == 0 ? 0 : bounds[i - 1]);
			int bucketEnd = start + bounds[i] - 1;

			msdHelper(digit / 10, bucketStart, bucketEnd, arr);
			// msdHelper gets called for 2nd largest digit, then repeats for 3rd largest
			// digit, all the way until it reaches the bottom, then it checks for the next
			// section of the cumulative array (bounds)
		}
	}

	private int[] countingSort(int digit, int start, int end, Piece[] arr) {
		// Highlight the current section being sorted
		activeStart = start;
		activeEnd = end;
		currentDigit = digit;
		repaint();

		// 1. fill counting array for each number
		counting = new int[base];// resets the counting array

		// create count frequency & raise tickets being accessed
		for (int i = start; i <= end; i++) {// goes through the section
			int num = (arr[i].getNumber() / digit) % base;// gets the digit
			counting[num]++;// increases the count of numbers with that digit

			// Animation: Raise ticket, highlight corresponding counter pause, lower ticket
			activeBucket = num;
			arr[i].setTicketOffset(-25);
			repaint();
			sleep(delay);
			arr[i].setTicketOffset(0);
			activeBucket = -1;
		}

		// 2. make the counting cumulative
		isCumulative = true;
		int count = 0;
		for (int i = 0; i < counting.length; i++) {
			count += counting[i];
			counting[i] = count;

			activeBucket = i;
			repaint();
			sleep(delay);
		}
		activeBucket = -1;
		repaint();

		// create a copy so we can mutate indices and still send the cumulative array to
		// MSD
		int[] tempCounting = Arrays.copyOf(counting, counting.length);

		// 3. sort array based on counting
		Piece[] aux = new Piece[end - start + 1];// creates a new auxiliary array that is the same length of

		// Split into buckets
		for (int i = end; i >= start; i--) {// counts backwards until it reaches the beginning
			int num = (arr[i].getNumber() / digit) % base;// get the digit
			// place the entire piece into auxiliary array's slot of counting[num]--
			tempCounting[num]--;// decrease to get the index
			aux[tempCounting[num]] = arr[i];// place the number in its corresponding spot

			// Set target to corresponding spot in line behind McDonald's counter (the
			// buckets)

			// get each spot in line
			int bucketStartIdx = (num == 0) ? 0 : counting[num - 1];
			int spotInLine = tempCounting[num] - bucketStartIdx; // 0 = front of line, 1 = second, etc.

			// set corresponding spot in line to targetX & targetY
			int bucketX = 50 + (num * 120) + 34;
			int bucketY = 145 + (spotInLine * 8); // Stacks into a vertical line; fits all 50 above y=600
			arr[i].setTarget(bucketX, bucketY);
		}

		// Run smooth animation
		animateMovement();
		sleep(delay);

		// update pieces with the sorted list and sort them on screen
		for (int i = 0; i < aux.length; i++) {
			arr[start + i] = aux[i];

			// Set target back to the main queue line
			int queueX = 50 + ((start + i) * 24);
			int queueY = 600;
			arr[start + i].setTarget(queueX, queueY);
		}

		// Run smooth animation
		animateMovement();

		return counting;
	}

}