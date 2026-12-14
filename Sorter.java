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

public class Sorter extends JPanel {
	boolean LSD;
	int base;
	ArrayList<Integer> nums;
	Piece[] pieces;
	int[] counting;

	public Sorter() {
		nums = new ArrayList<Integer>();
		base = 10;// implement user asking later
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
			msdHelper(0, pieces.length - 1, maxDigit, pieces);
		}
		
		System.out.println("Sorted Array: " + Arrays.toString(pieces));
	}

	private void lsdHelper(int maxDigit, Piece[] arr) {
		// use counting sort on entire array
		for (int digit = 1; digit <= maxDigit; digit *= 10) {
			countingSort(0, arr.length - 1, digit, arr);
		}
	}

	private void msdHelper(int digit, int start, int end, Piece[] arr) {
		//If there is nothing else to sort--base case
		if (start >= end || digit == 0)
			return;
		
		
	}

	private void countingSort(int digit, int start, int end, Piece[] arr) {
		// fill counting array for each number
		counting = new int[counting.length];// resets the counting array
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

		// sort array based on counting
		Piece[] aux = new Piece[end - start + 1];// creates a new auxiliary array that is the same length of
		System.out.println(Arrays.toString(counting));
		for (int i = end; i >= start; i--) {// counts backwards until it reaches the beginning
			int num = (arr[i].getNumber() / digit) % base;// get the digit
			// place the entire piece into the slot of counting[num]--
			counting[num]--;// decrease to get the index
			aux[counting[num]] = arr[i];// place the number in its corresponding spot
		}

		// update pieces with the sorted list
		for (int i = 0; i < aux.length; i++) {
			arr[start + i] = aux[i];
		}
		System.out.println(Arrays.toString(arr));
	}

}
