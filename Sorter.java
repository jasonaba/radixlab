package RadixLab;

import java.awt.Graphics;
import java.awt.Graphics2D;
import java.util.Arrays;

import javax.swing.JPanel;

public class Sorter extends JPanel {
	boolean LSD;
	int base;
	Piece[] pieces;
	int[] counting;

	public Sorter() {
		base = 10;// implement user asking

		counting = new int[base];
		pieces = new Piece[10];
		for (int i = 0; i < 10; i++) {
			pieces[i] = new Piece();//change it so you pass "number" into it from the csv
		}

		radixSort();

	}

	public void paintComponent(Graphics g) {
		Graphics2D g2 = (Graphics2D) g;
	}

	public void radixSort() {
		//start with ones place
		radixHelper(1);
		//repeat for tens place
		radixHelper(10);
		//repeat for hundreds place
		radixHelper(100);
	}

	private void radixHelper(int digit) {
		// fill counting array for each number
		counting = new int[counting.length];
		for (Piece piece : pieces) {
			int num = (piece.getNumber()/ digit) % base;// gets the digit
			counting[num]++;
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
		Piece[] aux = new Piece[pieces.length];
		System.out.println(Arrays.toString(counting));
		for (int i = pieces.length-1; i>=0; i--) {
			//System.out.println(pieces[i]);
			int num = (pieces[i].getNumber()/ digit) % base ;// get the digit
			//System.out.println(num);
			// place the entire piece into the slot of counting[num]--
			//System.out.println(counting[num]);
			counting[num]--;
			//System.out.println(counting[num]);
			aux[counting[num]] = pieces[i];
		}
		//System.out.println(Arrays.toString(aux));
		// update pieces with the sorted list
		for (int i = 0; i < aux.length; i++) {
			pieces[i] = aux[i];
		}
		System.out.println(Arrays.toString(pieces));
	}

}
