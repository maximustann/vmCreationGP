package functions;

import ec.EvolutionState;
import ec.Problem;
import ec.gp.ADFStack;
import ec.gp.GPData;
import ec.gp.GPIndividual;
import ec.gp.GPNode;
import main.DoubleData;

@SuppressWarnings("serial")
public class If extends GPNode {

    public If() {
        super();
        children = new GPNode[3];
    }

    public String toString() { return "If"; }

    public int expectedChildren() { return 3; }

    public void eval(final EvolutionState state,
                     final int thread,
                     final GPData input,
                     final ADFStack stack,
                     final GPIndividual individual,
                     final Problem problem) {
        Double result;
        DoubleData rd = ((DoubleData)(input));


        children[0].eval(state,thread,input,stack,individual,problem);
        result = rd.x;
        if (result > 0) {
            children[1].eval(state,thread,input,stack,individual,problem);
        }
        else {
            children[2].eval(state,thread,input,stack,individual,problem);
        }
    }
}
