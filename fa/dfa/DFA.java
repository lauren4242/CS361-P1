package fa.dfa;

import fa.State;
import java.util.*;

/**
 * Implementation of a Deterministic Finite Automaton (DFA). A DFA consists of
 * states, transitions between states on input symbols, a start state, and a set
 * of final (accepting) states.
 * 
 * @author Quinton Duce, Lauren Nutting
 */
public class DFA implements DFAInterface {

    // Private Fields
    private Set<Character> alphabet;
    private Set<DFAState> states;
    private Map<String, DFAState> stateMap;
    private DFAState startState;
    private Set<DFAState> finalStates;

    /**
     * Constructs a new empty DFA. The DFA will have no states, transitions, or
     * alphabet symbols until they are added.
     */
    public DFA() {
        alphabet = new LinkedHashSet<>();
        states = new LinkedHashSet<>();
        stateMap = new HashMap<>();
        finalStates = new LinkedHashSet<>();
    }

    /**
     * Adds a transition between two states on a given input symbol.
     *
     * @param fromState The name of the source state
     * @param toState The name of the destination state
     * @param onSymb The input symbol for this transition
     * @return true if the transition was added successfully, false if any state
     * doesn't exist or the symbol is not in the alphabet
     */
    @Override
    public boolean addTransition(String fromState, String toState, char onSymb) {
        if (fromState == null || toState == null) {
            return false;
        }

        DFAState from = stateMap.get(fromState);
        DFAState to = stateMap.get(toState);

        // Check if both states exist and the symbol is in the alphabet
        if (from == null || to == null || !alphabet.contains(onSymb)) {
            return false;
        }

        from.addTransition(onSymb, to);
        return true;
    }

    /**
     * Creates a new DFA with two symbols swapped in all transitions. The new
     * DFA recognizes the same language as this DFA, but with the two specified
     * symbols interchanged.
     *
     * @param symb1 First symbol to swap
     * @param symb2 Second symbol to swap
     * @return A new DFA with swapped symbols, or null if either symbol is not
     * in the alphabet
     */
    @Override
    public DFA swap(char symb1, char symb2) {
        // Validate that both symbols are in the alphabet
        if (!alphabet.contains(symb1) || !alphabet.contains(symb2)) {
            return null;
        }

        DFA swapped = new DFA();

        // Copy alphabet
        for (char c : alphabet) {
            swapped.addSigma(c);
        }

        // Copy states structure
        for (DFAState s : states) {
            swapped.addState(s.getName());
        }
        if (startState != null) {
            swapped.setStart(startState.getName());
        }
        for (DFAState f : finalStates) {
            swapped.setFinal(f.getName());
        }

        // Copy transitions with swapped symbols
        for (DFAState s : states) {
            for (char c : alphabet) {
                DFAState next = s.getNextState(c);
                if (next != null) {
                    char newSymbol = c;
                    if (c == symb1) {
                        newSymbol = symb2;
                    } else if (c == symb2) {
                        newSymbol = symb1;
                    }
                    swapped.addTransition(s.getName(), next.getName(), newSymbol);
                }
            }
        }

        return swapped;
    }

    /**
     * Adds a new state to the DFA.
     *
     * @param name The name of the state to add
     * @return true if the state was added successfully, false if a state with
     * that name already exists
     */
    @Override
    public boolean addState(String name) {
        if (stateMap.containsKey(name)) {
            return false;
        }
        DFAState state = new DFAState(name);
        states.add(state);
        stateMap.put(name, state);
        return true;
    }

    /**
     * Marks an existing state as a final (accepting) state.
     *
     * @param name The name of the state to mark as final
     * @return true if the state was marked as final, false if no state with
     * that name exists
     */
    @Override
    public boolean setFinal(String name) {
        DFAState state = stateMap.get(name);
        if (state == null) {
            return false;
        }
        finalStates.add(state);
        return true;
    }

    /**
     * Sets an existing state as the start state of the DFA.
     *
     * @param name The name of the state to set as start state
     * @return true if the state was set as start state, false if no state with
     * that name exists
     */
    @Override
    public boolean setStart(String name) {
        DFAState state = stateMap.get(name);
        if (state == null) {
            return false;
        }
        startState = state;
        return true;
    }

    /**
     * Adds a symbol to the DFA's alphabet if it's not already present.
     *
     * @param symbol The symbol to add to the alphabet
     */
    @Override
    public void addSigma(char symbol) {
        if (!alphabet.contains(symbol)) {
            alphabet.add(symbol);
        }
    }

    /**
     * Tests whether the DFA accepts a given input string. The DFA accepts a
     * string if it reaches a final state after processing all input symbols.
     *
     * @param s The input string to test
     * @return true if the DFA accepts the string, false otherwise
     */
    @Override
    public boolean accepts(String s) {
        if (startState == null) {
            return false;
        }
        DFAState current = startState;
        for (char c : s.toCharArray()) {
            current = current.getNextState(c);
            if (current == null) {
                return false;
            }
        }
        return finalStates.contains(current);
    }

    /**
     * Gets the alphabet (set of input symbols) of this DFA. Returns an
     * unmodifiable view to prevent external modifications.
     *
     * @return The set of symbols in the DFA's alphabet
     */
    @Override
    public Set<Character> getSigma() {
        return Collections.unmodifiableSet(alphabet);
    }

    /**
     * Gets a state by its name.
     *
     * @param name The name of the state to get
     * @return The State object with the given name, or null if no such state
     * exists
     */
    @Override
    public State getState(String name) {
        return stateMap.get(name);
    }

    /**
     * Checks if a state is a final (accepting) state.
     *
     * @param name The name of the state to check
     * @return true if the state exists and is a final state, false otherwise
     */
    @Override
    public boolean isFinal(String name) {
        DFAState s = stateMap.get(name);
        return s != null && finalStates.contains(s);
    }

    /**
     * Checks if a state is the start state.
     *
     * @param name The name of the state to check
     * @return true if the state exists and is the start state, false otherwise
     */
    @Override
    public boolean isStart(String name) {
        DFAState s = stateMap.get(name);
        return s != null && s.equals(startState);
    }

    /**
     * Returns a string representation of this DFA in the following format: Q =
     * { states } Sigma = { alphabet } delta = [transition table] q0 = start
     * state F = { final states }
     *
     * @return A string representation of the DFA
     */
    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();

        // States
        sb.append("Q = { ");
        for (DFAState s : states) {
            sb.append(s.getName()).append(" ");
        }
        sb.append("}\n");

        // Alphabet
        sb.append("Sigma = { ");
        for (char c : alphabet) {
            sb.append(c).append(" ");
        }
        sb.append("}\n");

        // Transition function table
        sb.append("delta =\n");
        sb.append("\t");
        for (char c : alphabet) {
            sb.append(c).append(" ");
        }
        sb.append("\n");

        for (DFAState s : states) {
            sb.append(s.getName()).append("\t");
            for (char c : alphabet) {
                DFAState next = s.getNextState(c);
                sb.append((next != null ? next.getName() : "-")).append(" ");
            }
            sb.append("\n");
        }

        // Start state
        sb.append("q0 = ").append(startState != null ? startState.getName() : "").append("\n");

        // Final states
        sb.append("F = { ");
        for (DFAState s : finalStates) {
            sb.append(s.getName()).append(" ");
        }
        sb.append("}\n");

        return sb.toString();
    }

}
