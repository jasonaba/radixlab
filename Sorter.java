package RadixLab;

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
	boolean LSD;
	int base;
	ArrayList<Integer> nums;
	Piece[] pieces;
	int[] counting;

	public Sorter() {
		nums = new ArrayList<Integer>();
		
		// 1. Prompt for Base
		String baseInput = JOptionPane.showInputDialog(null, "Enter the base (e.g., 10 for decimal):", "Base Selection", JOptionPane.QUESTION_MESSAGE);
		try {
		    base = Integer.parseInt(baseInput);
		} catch (Exception e) {
		    base = 10; // Default to 10 if they click cancel or type text
		}
		
		// 2. Prompt for LSD or MSD
		String[] options = {"LSD", "MSD"};
		int choice = JOptionPane.showOptionDialog(null, "Which sorting method?", "Sort Type",
		        JOptionPane.DEFAULT_OPTION, JOptionPane.QUESTION_MESSAGE, null, options, options[0]);

		// choice is 0 for LSD, 1 for MSD
		LSD = (choice == 0);
		
		counting = new int[base];
		loadCSV();

		radixSort();

	}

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
				}

			} catch (FileNotFoundException e) {
				System.out.println("File not found!");
			}
		} else {
			// User closed the window or cancelled file chooser
			System.out.println("No file selected.");
		}
	}

	// continue with implementation
	public void paintComponent(Graphics g) {
		Graphics2D g2 = (Graphics2D) g;
	}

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

		System.out.println("Sorted Array: " + Arrays.toString(pieces));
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
			// recursively check each individual section
			int bucketStart = start + (i == 0 ? 0 : bounds[i - 1]);
			int bucketEnd = start + bounds[i] - 1;

			msdHelper(digit / 10, bucketStart, bucketEnd, arr);
		}
	}

	private int[] countingSort(int digit, int start, int end, Piece[] arr) {
		// fill counting array for each number
		counting = new int[base];// resets the counting array

		// create count frequency
		for (int i = start; i <= end; i++) {// goes through the section
			int num = (arr[i].getNumber() / digit) % base;// gets the digit
			counting[num]++;// increases the count of numbers with that digit
		}

		// make the counting cumulative
		int count = 0;
		for (int i = 0; i < counting.length; i++) {
			count += counting[i];
			counting[i] = count;
		}

		// create a copy so we can mutate indices and still send the cumulative array to
		// MSD
		int[] tempCounting = Arrays.copyOf(counting, counting.length);

		// sort array based on counting
		Piece[] aux = new Piece[end - start + 1];// creates a new auxiliary array that is the same length of

		for (int i = end; i >= start; i--) {// counts backwards until it reaches the beginning
			int num = (arr[i].getNumber() / digit) % base;// get the digit
			// place the entire piece into auxiliary array's slot of counting[num]--
			tempCounting[num]--;// decrease to get the index
			aux[tempCounting[num]] = arr[i];// place the number in its corresponding spot
		}

		// update pieces with the sorted list
		for (int i = 0; i < aux.length; i++) {
			arr[start + i] = aux[i];
		}
		return counting;
	}

}
