package fa.dfa;

import fa.State;
import java.util.HashMap;
import java.util.Map;

/**
 * Represents a state in a Deterministic Finite Automaton (DFA). Each state can
 * have transitions to other states based on input symbols.
 * 
 * @author Quinton Duce, Lauren Nutting
 */
public class DFAState extends State {

    /**
     * Maps input symbols to their corresponding destination states
     */
    private Map<Character, DFAState> transitions;

    /**
     * Constructs a new DFA state with the given name.
     *
     * @param name The name/label of the state
     */
    public DFAState(String name) {
        super(name);
        transitions = new HashMap<>();
    }

    /**
     * Adds a transition from this state to another state on the given input
     * symbol. If a transition already exists for the given symbol, it will be
     * overwritten.
     *
     * @param symbol The input symbol for this transition
     * @param toState The destination state for this transition
     */
    public void addTransition(char symbol, DFAState toState) {
        transitions.put(symbol, toState);
    }

    /**
     * Gets the next state based on the input symbol.
     *
     * @param symbol The input symbol to follow
     * @return The destination state for the given symbol, or null if no
     * transition exists
     */
    public DFAState getNextState(char symbol) {
        return transitions.get(symbol);
    }

    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof DFAState)) {
            return false;
        }
        DFAState other = (DFAState) obj;
        return this.getName().equals(other.getName());
    }

    @Override
    public int hashCode() {
        return getName().hashCode();
    }

}
