package groupModel;

/*
 * Three strategies are introduced to explain the behavior of people around the world when they play the dictator game.
 * the EQUITABLE strategy is used by (a) dictator(s) when they attempt to divide a resource exactly evenly
 * The SELF_INTERESTED strategy is use by (a) dictator(s) when they keep all of the resource.
 * The GENEROUS strategy is more complicated, but the generous dictator always give a positive amount to
 * recipients. However, how much a dictator using the generous strategy gives to recipients depends on the quantities
 * relationship to an equitable division. Generous dictators are more likely to give a positive amount up to equitability and
 * much less likey to give an amount greater than equitability. There are indefinitely many function that could describe the
 * generocity of dictators. One plausible model is a step function at equitability:
 * 
 *            |0 < x ≤ equitability       if rand <= p, p > 0.5
 *     offer =|
 *            |equitability < x ≤ 1.0     otherwise 
 *            
 * How is x selected? There are indefenitely many possible distributions. How often does an agent change offer amounts?
 * Every game? At some interval? There are clearly a number of possible decision rules that could fall under this strategy. We use
 * the uniform random (UR) distribution 
 * 
 * 
 *            |0 < UR(x) ≤ equitability       if rand <= p, p > 0.5
 *     offer =|
 *            |equitability < UR(x) ≤ 1.0     otherwise 
 *   
 *  where x in {0 < x >= 1.0| increment delta}
 * 
 */

public enum Strategies {
	SELF_INTERESTED (0.0), EQUITABLE (1.0),GENEROUS(2.0),ALLOFFERS(3.0);//
	
	/**
	 * For the chart used in this simulation the code below allows you to get the numerical id of a strategy from
	 * the agent's strategy.  So, for an agent a, the id would be a.strategy.id();  If the agent's strategy was
	 * a.strategy = GENEROUS, then a.strategy.id()== 2.0.
	 */
	private final double id;
	
	Strategies(double id){
		this.id =id;
	}
	
	public double id() {
		return id;
	}
}
