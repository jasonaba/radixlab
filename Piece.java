package RadixLab;

import java.awt.Color;

public class Piece {

	private static final Color[] SHIRT_COLORS = {
			new Color(66, 135, 245),  // Blue
			new Color(46, 204, 113),  // Green
			new Color(155, 89, 182),  // Purple
			new Color(230, 126, 34),  // Orange
			new Color(26, 188, 156),  // Teal
			new Color(231, 76, 60),   // Coral
			new Color(241, 196, 15)   // Mustard
		};

		private static final Color[] HAIR_COLORS = {
			new Color(44, 27, 16),    // Dark Brown
			new Color(111, 78, 55),   // Brown
			new Color(20, 20, 20),    // Black
			new Color(218, 165, 32),  // Blonde
			new Color(165, 42, 42)    // Auburn
		};
	
	private int number;
	private int x, y, targetX, targetY;// position and position it is moving to
	private int ticketOffset = 0; // 0 = normal spot | negative = raised above head
	private Color shirtColor, hairColor;

	public Piece() {
		shirtColor = SHIRT_COLORS[(int)(Math.random() * SHIRT_COLORS.length)];
		hairColor = HAIR_COLORS[(int) (Math.random() * HAIR_COLORS.length)];
	}

	// Getters and Setters
	public Color getShirtColor() { return shirtColor; }
	public Color getHairColor() { return hairColor; }
	
	public int getNumber() {
		return number;
	}

	public void setNumber(int number) {
		this.number = number;
	}

	public void setLocation(int x, int y) {
		this.x = x;
		this.y = y;
		this.targetX = x;
		this.targetY = y;// so that it doesn't accidentally move somewhere we don't want it to
	}

	public void setTarget(int targetX, int targetY) {
		this.targetX = targetX;
		this.targetY = targetY;
	}

	public void setTicketOffset(int offset) {
		this.ticketOffset = offset;
	}

	public int getTicketOffset() {
		return ticketOffset;
	}

	public int getX() {
		return x;
	}

	public int getY() {
		return y;
	}

	// Methods
	/**
	 * Moves the piece a few pixels toward its target each frame
	 * @param speed - how fast the movements occur (pixels per frame)
	 * @return
	 */
	public boolean stepTowardsTarget(int speed) {
		
		boolean moved = false;

		if (x < targetX) {
			x = Math.min(x + speed, targetX);
			moved = true;
		} else if (x > targetX) {
			x = Math.max(x - speed, targetX);
			moved = true;
		}

		if (y < targetY) {
			y = Math.min(y + speed, targetY);
			moved = true;
		} else if (y > targetY) {
			y = Math.max(y - speed, targetY);
			moved = true;
		}

		return moved;
	}

	@Override
	public String toString() {
		return "Piece [number=" + number + "]";
	}

}