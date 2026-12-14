package RadixLab;

public class Piece {
	
	private int number;
	
	public Piece() {//change it so you pass "number" into it from the csv
		//number = (int) (Math.random()*1000);//numbers 0-999
	}

	
	
	public int getNumber() {
		return number;
	}



	public void setNumber(int number) {
		this.number = number;
	}



	@Override
	public String toString() {
		return "Piece [number=" + number + "]";
	}
	
	
	
}
