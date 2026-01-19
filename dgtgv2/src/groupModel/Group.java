/*
Copyright 2020 by Jeffrey C. Schank
Licensed under the Academic Free License version 3.0
See https://opensource.org/licenses/AFL-3.0 for more information
 */
package groupModel;
/**
 * This class implements groups located in space.  Groups only handle playing the
 * nDG.
 */
import java.awt.Color;

import sim.engine.SimState;
import sim.engine.Steppable;
import sim.engine.Stoppable;
import sim.portrayal.simple.OvalPortrayal2D;
import sim.util.Bag;
import sweep.GUIStateSweep;

public class Group implements Steppable {
	int x; //x location
	int y; //y location
	Bag members = null; //contains the members of the group
	public Stoppable event;//so the group can be removed from the schedule
	Environment state;
	Bag dictatorsTargets = new Bag();
	Bag recipientsTakers = new Bag();
	Bag  accepters = new Bag();

	public double getShare() {
		double share = 0;
		for (int i=0;i<members.numObjs;i++) {
			Agent a = (Agent)members.objs[i];
			share += a.offer;
		}
		return share/(double)members.numObjs;
	}

	public Group(Environment state, int x, int y, Bag members) {
		super();
		this.x = x;
		this.y = y;
		this.members = members;
		this.state = state;
		if(!state.paramSweeps)
			setColor();
		for(int i=0;i<this.members.numObjs;i++) {
			Agent a = (Agent)this.members.objs[i];
			a.setGroup(this);
		}
	}

	public void setColor(){
		double offer = 0;
		for (int i=0;i<members.numObjs;i++) {
			Agent a = (Agent)members.objs[i];
			offer+= a.offer;
		}
		offer = offer/(double)members.numObjs;
		double[] oA =state.offerArray;
		Color[] colors = {Color.RED/*0.0*/,Color.ORANGE/*0.1*/,Color.YELLOW/*0.2*/,Color.MAGENTA/*0.3*/,Color.GREEN/*0.4*/,Color.BLUE/*0.5*/,
				Color.CYAN/*0.6*/,Color.BLACK/*0.6<>1*/,Color.BLACK/*0.6<>1*/,Color.BLACK/*0.6<>1*/,Color.BLACK/*0.6<>1*/};
		Color c = Color.BLACK;
		for(int i=0;i<colors.length;i++) {
			if(offer <= oA[i]) {
				c = colors[i];
				break;
			}
		}
		OvalPortrayal2D o = new OvalPortrayal2D(c);
		GUIStateSweep guiState = (GUIStateSweep)state.gui;
		guiState.agentsPortrayalSparseGrid.setPortrayalForObject(this, o);

	}	

	

	/**
	 * This method implements the UG at the group level. The proposers and responders
	 * for each round are randomly determined and sorted into proposer and responder 
	 * bags. The recipients are randomly shuffled and then the proposers play the
	 * responders in order until the responders are exhausted.  For odd sized groups,
	 * they the odd agent plays a ug half game.
	 */

	public void dg() {
		if(this.members.numObjs <= 1) {//this case should not happen
			System.out.println("Group too small!");
			return; //we are done
		}
		dictatorsTargets.clear();//bags used for dictators and recipients.  Created at
		recipientsTakers.clear();//construction time and cleared for each round of play.
		Bag players = new Bag(members);
		
		for(int i=0;i<players.numObjs;i++) {
			Agent a;
			a = (Agent)players.objs[i];//cast each as an agent
			if(state.random.nextBoolean(a.ability)) {//if true
				a.getResourceTN(state);
				dictatorsTargets.add(a);
			}else {
				recipientsTakers.add(a);
			}
		}
		if(dictatorsTargets.numObjs>1)
			dictatorsTargets.shuffle(this.state.random);
		if(recipientsTakers.numObjs >=1)
			recipientsTakers.shuffle(this.state.random);
		for (int i=0; i<dictatorsTargets.numObjs;i++) {//start with the first proposer and work through the array
			Agent p = (Agent)dictatorsTargets.objs[i];//cast as a proposer agent
			Agent r = null;
			double offer = 0.0;
			if(i < recipientsTakers.numObjs) {//if there are no more recipients go to else
				r = (Agent)recipientsTakers.objs[i];
				offer = p.offer(state) * p.endowment;
				p.resources+=(p.endowment- offer);//the amount of the resource endowment the dictator keeps
				r.resources+= offer;//give it the offer
			}
			else {//keep resource
				p.resources += p.endowment  ; //we are done
			}
			
		}//end for
		//an extra recipient receives nothing

		dictatorsTargets.clear();//clear the bags just in case an agent dies, it won't
		recipientsTakers.clear();//hang around for a while
	}
	
	public void tg() {
		if(this.members.numObjs <= 1) {//this case should not happen
			System.out.println("Group too small!");
			return; //we are done
		}
		dictatorsTargets.clear();//bags used for dictators and recipients.  Created at
		recipientsTakers.clear();//construction time and cleared for each round of play.
		Bag players = new Bag(members);
		
		for(int i=0;i<players.numObjs;i++) {
			Agent a;
			a = (Agent)players.objs[i];//cast each as an agent
			if(state.random.nextBoolean(a.ability)) {//if true
				a.getResourceTN(state);
				dictatorsTargets.add(a);
			}else {
				recipientsTakers.add(a);
			}
		}
		if(dictatorsTargets.numObjs>1)
			dictatorsTargets.shuffle(this.state.random);
		if(recipientsTakers.numObjs >=1)
			recipientsTakers.shuffle(this.state.random);
		for (int i=0; i<dictatorsTargets.numObjs;i++) {//start with the first proposer and work through the array
			Agent target = (Agent)dictatorsTargets.objs[i];//cast as a proposer agent
			Agent taker = null;
			double offer = 0.0;
			double keep = 0.0;
			if(i < recipientsTakers.numObjs) {//if there are no more takers
				taker = (Agent)recipientsTakers.objs[i];
				offer = taker.offer(state) * target.endowment;
				keep =(target.endowment- offer);
				taker.resources+= keep;//the amount of the resource endowment of the target keeps
				target.resources+= offer;//keep what is left it the 
			}
			else {//target keep resource
				target.resources += target.endowment; //we are done
			}
			
		}//end for
		//an extra recipient receives nothing

		dictatorsTargets.clear();//clear the bags just in case an agent dies, it won't
		recipientsTakers.clear();//hang around for a while
	}



	/**
	 * Handles the end of a group, when it has no members.
	 * @param state
	 */
	public boolean die(Environment state) {
		if(members == null || members.numObjs==0) {
			state.sparseSpace.remove(this);
			event.stop();
			return true;
		}
		return false;
	}
	
	public void groupDisperse(Environment state) {
		if(members.numObjs < state.minGroupSize) {
			Agent a = (Agent)members.objs[0];//there is at least one
			a.groupDisperse(state);//disperse
			die(state);
			System.out.println("Group dispersed");
		}
	}

	/**
	 * Step method for groups.  First check to see if it is empty.  Second,
	 * if not empty, play the nDG.
	 */
	public void step(SimState state) {
		Environment eState = (Environment)state;
		if(die(eState))
			return;//if no members
		groupDisperse(eState);//if too few
		if(eState.gameDG)
			dg();
		else
			tg();
	}
}
