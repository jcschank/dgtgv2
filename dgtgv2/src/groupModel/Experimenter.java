/*
Copyright 2022 by Jeffrey C. Schank
Licensed under the Academic Free License version 3.0
See https://opensource.org/licenses/AFL-3.0 for more information
 */
package groupModel;
/**
 * The experimenter class extends the observer class in MASONplus7.  Experimenters
 * collect and save data to files.  They also manage charts.
 */
import observer.Bin;
import observer.Observer;
import sim.util.Bag;
import sim.engine.SimState;
import sweep.ParameterSweeper;
import sweep.SimStateSweep;

public class Experimenter extends Observer{
	public Environment state = null;//handle to the environment
	public double offer = 0;//used for average offers
	public double nO = 0;//count agents for average offers
	public Bin fitness;//for binning agent fitness based on offer
	public Bin offers;//frequency of offers
	public Bin clusters; //measures the density of groups for each group
	double[] values = {1,2,3,4,5,6,7,8,9,10,11,12,13,14,15,16,17,18,19,20,21,22,23,24,25};
	public Bin clusterOffers;//mean offer for cluster size
	public Bin clusterN; //total number of agents in cluster
	public double offerAtT = 0;//offers at the selected round
	public double nAtTo = 0;//total agents at the selected round for offer
	public double dispersion = 0.0;
	public double dispersionN = 0.0;
	public double[] strategies = new double[Strategies.values().length];//creates a double array with slots for each strategy
	/**
	 * Experimenter constructor.
	 * @param fileName
	 * @param folderName
	 * @param state
	 * @param sweeper
	 * @param precision
	 * @param headers
	 */
	public Experimenter(String fileName, String folderName, SimStateSweep state, ParameterSweeper sweeper,
			String precision, String[] headers) {
		super(fileName, folderName, state, sweeper, precision, headers);
		this.state = (Environment)state;//set the enviroment to the internal state

	}
	
	public void initialize(Environment state, double[] offerArray) {
		this.reSet();
		this.setEstate(state);//pass the experimenter the Environment
		this.initializeFitnessBins(offerArray);
		this.initializeOfferBins(offerArray);
		this.intializeClusterBins(values);
	}

	public void recordStrategy(Agent a) {
		if(state.burnIn <= state.schedule.getSteps()) {
			switch(a.strategy) {
			case SELF_INTERESTED:
				strategies[0]++;
				break;
			case EQUITABLE:
				strategies[1]++;
				break;
			case GENEROUS:
				strategies[2]++;
				break;
			case ALLOFFERS:
				strategies[3]++;
				break;
			}
		}
	}
	
	public double[] getStrategiesFreq() {
		double[] array = new double[strategies.length];
		double total = 0;
		for(int i=0;i<strategies.length;i++) {
			total += strategies[i];
		}
		if(total > 1) {
			for(int i=0;i<strategies.length;i++) {
				array[i]=strategies[i]/total;
			}
			return array;
		}
		else {
			return array;
		}
	}


	/**
	 * reset offers and n to 0.
	 */
	/**
	 * reset offers and n to 0.
	 */
	public void reSet() {
		offer=0;
		nO=0;
		dispersion = 0.0;
		dispersionN = 0.0;
		for(int i=0;i<strategies.length;i++)
			strategies[i]=0.0; //reinitialize array
	}
	/**
	 * reset offerAtT and nAtT to 0.
	 */
	public void reSetAtT() {
		offerAtT = 0;
		nAtTo = 0;
	}

	public void setEstate(Environment state) {
		this.state = state;
	}

	/**
	 * Calculate mean offers at a given round.
	 * @param state
	 * @return
	 */
	public double getMeanOfferAtT(Environment state) {
		Bag groups = state.sparseSpace.getAllObjects();
		for(int i = 0;i<groups.numObjs;i++) {
			Group g = (Group)groups.objs[i];
			for(int j=0;j<g.members.numObjs;j++) {
				Agent a = (Agent)g.members.objs[j];
				offerAtT += a.offer;
				nAtTo++;
			}
		}
		if(nAtTo>0)
			return offerAtT/nAtTo;
		else
			return 0.0;
	}


	/**
	 * If there are no more groups, then stop the experimenter.
	 * @param state
	 */
	public void stop(Environment state) {
		Bag a = state.sparseSpace.getAllObjects();
		if(a == null || a.numObjs == 0) event.stop();
	}

	public void initializeFitnessBins(double[] mutationArray) {
		fitness = new Bin(mutationArray);
	}

	public void initializeOfferBins(double[] mutationArray) {
		offers= new Bin(mutationArray);
	}
	
	public void intializeClusterBins(double[] values) {
		this.clusters = new Bin(values);
		this.clusterOffers = new Bin(values);
		this.clusterN = new Bin(values);
	}

	public void recordCluster(double n) {
		clusters.binDataF(n,true);	
	}

	public void recordCluster(double n, double meanoffer, double numAgents) {
		clusters.binDataF(n,true);	
		clusterOffers.binData(n, meanoffer, true);
		clusterN.binData(n, numAgents, true);
	}


	public double sizeCluster (Bag cluster) {
		double n = 0;
		for(int i=0;i<cluster.numObjs;i++) {
			Group g = (Group)cluster.objs[i];
			n+= g.members.numObjs;
		}
		return n;
	}

	public double meanOfferCluster (Bag cluster) {
		double n = 0;
		double offer =0.0;
		for(int i=0;i<cluster.numObjs;i++) {
			Group g = (Group)cluster.objs[i];
			n+= g.members.numObjs;
			for(int j=0;j<g.members.numObjs;j++) {
				Agent a = (Agent)g.members.objs[j];
				offer += a.offer;

			}
		}
		if(n >0)
			return offer/n;
		else
			return 0.0;
	}


	public void getClusterSizes(Environment state) {
		if(state.burnIn <= state.schedule.getSteps()) {
			Bag groups = new Bag();
			Bag cluster = new Bag();
			groups.addAll(state.sparseSpace.getAllObjects());//add the groups
			while(groups.numObjs > 0) {
				Group g = (Group)groups.pop(); //get top most object
				Bag neighbors = state.sparseSpace.getMooreNeighbors(g.x, g.y, 1, state.sparseSpace.TOROIDAL, false);
				cluster.add(g);
				cluster.addAll(neighbors);
				cluster = cluster(state,cluster,neighbors);
				double meanOffer = meanOfferCluster(cluster);
				double numAgents = sizeCluster(cluster);
				groups.removeAll(cluster);
				recordCluster(cluster.numObjs, meanOffer, numAgents);
				cluster.clear();
			}
		}


		return;
	}

	public Bag cluster(Environment state, Bag cluster, Bag toCheck ) {
		Bag nextToCheck = new Bag();
		for(int i = 0; i < toCheck.numObjs; i++) {
			Group g = (Group)toCheck.objs[i];
			Bag neighbors = state.sparseSpace.getMooreNeighbors(g.x, g.y, 1, state.sparseSpace.TOROIDAL, false);
			for(int j = 0; j<neighbors.numObjs;j++) {
				if(!cluster.contains(neighbors.objs[j])) {
					cluster.add(neighbors.objs[j]);
					nextToCheck.add(neighbors.objs[j]);
				}
			}
		}//end for
		if(nextToCheck.numObjs > 0) {
			return cluster(state,cluster,nextToCheck);
		}
		else {
			return cluster;
		}
	}

	
	
	public void recordOffspring(Agent a) {
		if(state.burnIn <= state.schedule.getSteps()) {
			fitness.binData(a.offer, a.offspring);

		}
	}

	public void recordOffer(Agent a) {
		if(state.burnIn <= state.schedule.getSteps()) {
			offer+= a.offer;
			nO++;
		}
	}

	public void recordOffers(Agent a) {
		if(state.burnIn <= state.schedule.getSteps())
			offers.binDataF(a.offer);
	}
	

	public void recordDispersion(boolean dispersed) {
		if(dispersed)
			this.dispersion++;
		this.dispersionN++;
	}

	public double meanDispersion() {
		if(dispersionN>0)
			return dispersion/dispersionN;
		else
			return 0.0;
	}


	double variance(double sum, double square, double n){
		double var=0;
		final double mean = sum/n;
		if(n > 3){
			var = (square/n - mean*mean)/(n-1);//sample correction
			if(var > 0)
				return var;
			else
				return 0;
		}
		else{
			return 0;
		}
	}

	public double variancePop(Environment state) {
		double sum = 0;
		double sum2 = 0;
		double n = 0;
		Bag agents = state.sparseSpace.getAllObjects();

		for(int i=0; i< agents.numObjs; i++) {
			Group g = (Group)agents.objs[i];
			for(int j=0;j<g.members.numObjs;j++) {
				Agent a = (Agent)g.members.objs[j];
				if(a.offer > 0) {
					sum += 1.0;
					sum2 += 1.0;//since it is 1, we waste nothing by not squaring
				}
				n++;
			}
		}
		return variance( sum, sum2, n);
	}

	/**
	 * This method saves data to a data matrix for later saving to file if
	 * parameter sweeps are run.
	 * @return
	 */
	public boolean nextInterval() {
		if(!state.paramSweeps)
			return false; //exit if we are not saving data in a sweep
		data.add((double)(state.sparseSpace.getAllObjects().numObjs));//add the number of groups
		data.add(offers.getMean());//add average offer
		data.add(offers.getSD());
		data.add(getMeanOfferAtT(state));
		double[] fstrategies =getStrategiesFreq();
		for(int i=0;i<fstrategies.length;i++) {
			data.add(fstrategies[i]);
		}
		//data.add(accepts.getMean());//add average accept
		//data.add(accepts.getSD());
		//data.add(getMeanAcceptAtT(state));
		//data.add(sampleRejection(state));
		//offer distribution
		double[] offerDis = offers.getFrequencyDis();
		for(int i=0;i<offerDis.length;i++) {
			data.add(offerDis[i]);
		}
		//rejection distribution
		/*double[] rejectDis = rejects.bin;
		double[] rejectDisN = rejects.binN;
		for(int i=0;i<rejectDis.length;i++) {
			if(rejectDisN[i] > 0)
				data.add(rejectDis[i]/rejectDisN[i]);
			else
				data.add(0.0);
		}*/
		//accept distribution
		/*double[] acceptDis = accepts.getFrequencyDis();
		for(int i=0;i<acceptDis.length;i++) {
			data.add(acceptDis[i]);
		}*/
		
		data.add(meanDispersion() );
		getClusterSizes( state);
		double[] fCluster = clusters.getFrequencyDis();
		double[] meanOffers = this.clusterOffers.getMeanDis();
		double[] meanNumAgents = this.clusterN.getMeanDis();
		data.add(clusters.getMean(fCluster));
		data.add(Math.sqrt(clusters.getVariance(fCluster)));//standard deviation
		for(int i=0;i<fCluster.length;i++) {
			data.add(fCluster[i]);
		}
		for(int i=0;i<meanOffers.length;i++) {
			data.add(meanOffers[i]);
		}
		for(int i=0;i<meanNumAgents.length;i++) {
			data.add(meanNumAgents[i]);
		}
		reSetAtT();//reset for next time

		return true;	
	}


	public double meanOffer() {
		if(nO>0)
			return offer/nO;
		else
			return 0.0;
	}

	public int countAgents(Environment state){
		int n = 0;
		Bag agents = state.sparseSpace.getAllObjects();
		for(int i=0; i< agents.numObjs; i++) {
			Group g = (Group)agents.objs[i];
			n+=g.members.numObjs;
		}
		return n;
	}

	/**
	 * Plots the fequency distribution of agents for offer levels.
	 * @param state
	 */
	public void offerLevels(Environment state) {
		Bag agents = state.sparseSpace.getAllObjects();
		int n = countAgents(state);
		double[] data = new double[n];
		int k = 0;
		for(int i=0;i<agents.numObjs;i++) {
			Group g = (Group)agents.objs[i];

			for(int j=0;j<g.members.numObjs;j++) {
				Agent a = (Agent)g.members.objs[j];
				data[k] = a.offer;
				k++;
			}

		} 

		this.upDateHistogramChart(0,(int)state.schedule.getSteps(), data, 1000);//give it the data with a 1000 milisecond delay
	}
	
	/**
	 * Calculates mean offer for time series chart.
	 * @param state
	 */
	public void meanOfferOffer(Environment state) {
		double offer = 0, accept=0.0;
		Bag agents = state.sparseSpace.getAllObjects();
		int n = 0;
		for(int i=0; i< agents.numObjs; i++) {
			Group g = (Group)agents.objs[i];
			for(int j=0;j<g.members.numObjs;j++) {
				Agent a = (Agent)g.members.objs[j];
				offer += a.offer;
				n++;
			}

		}
		offer = offer/(double)n;

		double time = (double)state.schedule.getTime();//get the current time
		this.upDateTimeChart(0,time, offer, true, 1000);//update the chart with up to a 1000 milisecond delay
	}
	public void strategies(Environment state) {
		Bag agents = state.sparseSpace.getAllObjects();
		int n = countAgents(state);
		double[] data = new double[n];
		int k = 0;
		for(int i=0;i<agents.numObjs;i++) {
			Group g = (Group)agents.objs[i];

			for(int j=0;j<g.members.numObjs;j++) {
				Agent a = (Agent)g.members.objs[j];
				data[k] = a.strategy.id();
				k++;
			}

		} 

		this.upDateHistogramChart(1,(int)state.schedule.getSteps(), data, 1000);//give it the data with a 1000 milisecond delay
	}


	/**
	 * Step method for experimenter, which handles collecting and displaying data.
	 */
	public void step(SimState state) {
		super.step(this.state);
		if(step %this.state.dataSamplingInterval == 0) {//If a sampling interval, record data{
			nextInterval();
			if(this.state.gui.arrayChartTypeXY )//only if true
				meanOfferOffer(this.state);
			if(this.state.gui.arrayChartTypeH) {//only if true
				offerLevels(this.state);
				strategies(this.state);
			}
		}
	}
}
