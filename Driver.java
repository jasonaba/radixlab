package RadixLab;

import java.awt.BorderLayout;

import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSlider;

public class Driver {

	public static void main(String[] args) {
		//Creation of the Frame
		JFrame frame = new JFrame("McDonald's Radix Sort");
		frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		frame.setSize(1300, 750); // Wide enough for 10 buckets
		frame.setLocationRelativeTo(null); // Centers window on screen
		
		Sorter lab = new Sorter();
		frame.add(lab, BorderLayout.CENTER);
		
		// Speed Control Bar
		JPanel controls = new JPanel();
		JSlider speedSlider = new JSlider(1, 20, 5); // Min: 1 (slow), Max: 20 (fast), Default: 5
		speedSlider.addChangeListener(e -> lab.setSpeed(speedSlider.getValue()));
		
		controls.add(new JLabel("Animation Speed:"));
		controls.add(speedSlider);
		frame.add(controls, BorderLayout.SOUTH);
		
		frame.setVisible(true);
		
		// Run sorting in a background thread so paintComponent can update
		new Thread(() -> {
			lab.radixSort();
		}).start();
	}

}