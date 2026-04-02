/*************************************************************************
 * PDA
 * Gretchen Lambie
 *************************************************************************/
/* Purpose:
         This program is designed to read in a file with the description
         of a Deterministic Pushdown Automata. Based on a string input it will
         decide whether the string should be accepted or rejected depending on
         the information in the file.

         the input file should be in the format (all separated by spaces)
         (start state is 0)
          1. number of states
          2. accepting states
          3. characters in the alphabet
          4. stack alphabet
          + transitions
===========================================================================*/

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.Scanner;
import java.io.*;
import java.util.*;

public class PDA {
  private int numStates;
  private int[] acceptingStates;
  private char[] alphabet;
  private int startState = 0;
  private int currentState;

  private static class Transition {
    int fromState;
    String input;
    String pop;
    int toState;
    String push;

    /*************************************************************************
     * Transition
     *************************************************************************/
    /* Purpose:
         Represents a single PDA transition rule
         Each transition defines a movement from one state to another
         based on input, pop, and push operations on the stack.
    ===========================================================================*/
    Transition(int fromState, String input, String pop, int toState, String push) {
      this.fromState = fromState;
      this.input = input;
      this.pop = pop;
      this.toState = toState;
      this.push = push;
    }
  }

  private List<Transition> transitions = new ArrayList<>();

  /*************************************************************************
   * readFile
   * *************************************************************************/
  /* Purpose:
         Reads in the PDA.txt and sets all values to its specific variables
         such as states, alphabet, stack alphabet, and the transitions
  ======================================================================*/
  public void readFile(String filename) throws IOException {
    System.out.println("Loading PDA.txt...");
    BufferedReader br = new BufferedReader(new FileReader(filename));
    this.numStates = Integer.parseInt(br.readLine().trim());
    String[] accept = br.readLine().trim().split("\\s+");
    this.acceptingStates = new int[accept.length];

    for(int i = 0; i < accept.length; i++) {
      this.acceptingStates[i] = Integer.parseInt(accept[i]);
    }

    String[] alphabetSet = br.readLine().trim().split("\\s+");
    this.alphabet = new char[alphabetSet.length];
    for (int i = 0; i < alphabetSet.length; i++) {
      this.alphabet[i] = alphabetSet[i].charAt(0);
    }

    String[] stackAlphabet = br.readLine().trim().split("\\s+");

    String line;
    while ((line = br.readLine()) != null) {
      line = line.trim();
      if (line.isEmpty()) continue;

      String[] parts = line.split("->");
      if (parts.length != 2) continue;

      String left = parts[0].trim();
      String right = parts[1].trim();

      String[] leftParts = left.split("\\s+");
      int fromState = Integer.parseInt(leftParts[0]);
      String[] inputPop = leftParts[1].split("/");
      String inputChar = inputPop[0];
      String popChar = inputPop[1];

      String[] rightParts = right.split("/");
      int toState = Integer.parseInt(rightParts[0]);
      String pushString = rightParts[1];

      transitions.add(new Transition(fromState, inputChar, popChar, toState, pushString));
    }
  }

  /*************************************************************************
   * isValidInput
   *************************************************************************/
  /* Purpose:
         checks whether the input is valid or not
  ===========================================================================*/
  private boolean isValidInput(String input) {
    for (int i = 0; i < input.length(); i++) {
      char c = input.charAt(i);
      boolean found = false;
      for (int j = 0; j < alphabet.length; j++) {
        if (alphabet[j] == c) {
          found = true;
          break;
        }
      }
      if (!found) {
        return false;
      }
    }
    return true;
  }

  /*************************************************************************
   * findTransition
   *************************************************************************/
  /* Purpose:
         Searches through the transition list to find a matching rule
         for the current state, input character, and top of the stack.
  ===========================================================================*/
  private Transition findTransition(int state, String inputChar, String stackTop) {
    for (int i = 0; i < transitions.size(); i++) {
      Transition t = transitions.get(i);
      if (t.fromState == state && t.input.equals(inputChar) && t.pop.equals(stackTop)) {
        return t;
      }
    }
    return null;
  }

  /*************************************************************************
   * isAcceptingState
   *************************************************************************/
  /* Purpose:
         checks whether the input in an accepting state or not
  ===========================================================================*/
  private boolean isAcceptingState(int state) {
    for (int i = 0; i < this.acceptingStates.length; ++i) {
      if(this.acceptingStates[i] == state) {
        return true;
      }
    }
    return false;
  }

  /*************************************************************************
   * compute
   *************************************************************************/
  /* Purpose:
         simulates the pda on an input string and prints out each stack transition
         at each step and determining if it is accepted or not
  ===========================================================================*/
  public boolean compute(String input) {
    if (!isValidInput(input)) {
      System.out.println("INVALID INPUT");
      return false;
    }

    System.out.println(">>>Computation...");
    this.currentState = this.startState;

    // initialize stack
    Stack<String> stack = new Stack<>();
    //last element of the stack
    String bottomSymbol = "L";
    stack.push(bottomSymbol);

    String remaining = input;

    while (true) {
      String stackTop = stack.peek();
      String currentChar;

      // if we still have input left use the next char... else empty string
      if (remaining.length() > 0) {
        currentChar = "" + remaining.charAt(0);
      } else {
        currentChar = "{e}";
      }

      // find a valid transition
      Transition t = findTransition(currentState, currentChar, stackTop);

      // if no match, try empty string transition
      if (t == null) {
        t = findTransition(currentState, "{e}", stackTop);
      }

      // print current state
      System.out.print(currentState + ", " +
              (remaining.isEmpty() ? "{e}" : remaining) + "/" + stackTop);

      if (t == null) {
        System.out.println(); // no transition found
        break;
      }

      // perform transition
      stack.pop();
      if (!t.push.equals("{e}")) {
        // push in reverse order
        for (int i = t.push.length() - 1; i >= 0; i--) {
          stack.push("" + t.push.charAt(i));
        }
      }

      // consume input character (if not empty string)
      if (!t.input.equals("{e}") && remaining.length() > 0) {
        remaining = remaining.substring(1);
      }

      // move to next state
      currentState = t.toState;

      // build new stack string for printing
      String newStack = "";
      for (int i = 0; i < stack.size(); i++) {
        newStack += stack.get(i);
      }

      System.out.println(" -> " +
              currentState + ", " +
              (remaining.isEmpty() ? "{e}" : remaining) + "/" +
              newStack);

    }

    if (isAcceptingState(currentState)) {
      return true;
    } else {
      return false;
    }
  }
  
  /*************************************************************************
   * main
   **************************************************************************/
   /* Purpose:
         entry point of the program
         loads the file, prompts for an input, prints if accepted or
         rejected, prompts to add another input
 ===========================================================================*/
public static void main(String[] args) throws IOException {
  PDA pda = new PDA();
  pda.readFile("src/PDA.txt");

  Scanner scanner;
  for (int cycle = 1; cycle == 1; cycle = scanner.nextInt()) {
    scanner = new Scanner(System.in);
    System.out.print("Enter a string to evaluate: ");
    String input = scanner.nextLine().trim();
    boolean accepted = pda.compute(input);
    if (accepted) {
      System.out.println("accepted");
    } else {
      System.out.println("rejected");
    }

    System.out.println("enter another input?");
    System.out.println("yes: 1, no: 0");
    }
  }
}

