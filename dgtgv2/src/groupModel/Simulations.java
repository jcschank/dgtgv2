package groupModel;

public enum Simulations {
	ALLOFFERS (0),SELF_EQ (1), GENEROUS (2), SEG (3);

	private final int id;
	
	Simulations(int id){
		this.id =id;
	}
	
	public double id() {
		return id;
	}
	
}
