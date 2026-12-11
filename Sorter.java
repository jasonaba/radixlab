package RadixLab;

import java.awt.Graphics;
import java.awt.Graphics2D;
import java.io.FileNotFoundException;
import java.util.Arrays;
import java.util.Scanner;
import java.io.File;

import javax.swing.JPanel;

public class Sorter extends JPanel {
	boolean LSD;
	int base;
	Piece[] pieces;
	int[] counting;

	public Sorter() {
		base = 10;// implement user asking

		counting = new int[base];
		loadCSV();
		pieces = new Piece[10];
		for (int i = 0; i < 10; i++) {
			pieces[i] = new Piece();// change it so you pass "number" into it from the csv
		}

		radixSort();

	}

	public void loadCSV() {

		try {
			Scanner scanner = new Scanner(new File("input1.csv"));
			int length = 0;
			while (scanner.hasNextInt()) {
				length++;
			}
			scanner.close();
			
			//create pieces with the correct length
			pieces = new Piece[length];
			
			scanner = new Scanner(new File("input1.csv"));
			while(scanner.hasNextInt()) {
				//add a piece with that number as the variable
				//look at leelah's code to implement loading the ints in an easier way
				
			}
			scanner.close();
		} catch (FileNotFoundException e) {
			System.out.println("File not found!");
		}
	}

	public void paintComponent(Graphics g) {
		Graphics2D g2 = (Graphics2D) g;
	}

	public void radixSort() {
		// start with ones place
		radixHelper(1, 0, pieces.length - 1, pieces);
		// repeat for tens place
		radixHelper(10, 0, pieces.length - 1, pieces);
		// repeat for hundreds place
		radixHelper(100, 0, pieces.length - 1, pieces);
	}

	private void radixHelper(int digit, int start, int end, Piece[] arr) {
		if (LSD) {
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
			// System.out.println(Arrays.toString(counting));
			// System.out.println(Arrays.toString(pieces));

			// sort array based on counting
			Piece[] aux = new Piece[end - start + 1];// creates a new auxiliary array that is the same length of
			System.out.println(Arrays.toString(counting));
			for (int i = end; i >= start; i--) {// counts backwards until it reaches the beginning
				// System.out.println(pieces[i]);
				int num = (pieces[i].getNumber() / digit) % base;// get the digit
				// System.out.println(num);
				// place the entire piece into the slot of counting[num]--
				// System.out.println(counting[num]);
				counting[num]--;// decrease to get the index
				// System.out.println(counting[num]);
				aux[counting[num]] = pieces[i];// place the number in its corresponding spot
			}
			// System.out.println(Arrays.toString(aux));
			// update pieces with the sorted list
			for (int i = 0; i < aux.length; i++) {
				pieces[i] = aux[i];
			}
			System.out.println(Arrays.toString(pieces));
		} else {

		}
	}

	private void msdHelper(int arr, int start, int end) {

	}

}
