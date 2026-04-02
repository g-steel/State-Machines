/*************************************************************************
 * DFA
 * Gretchen Lambie
 *************************************************************************/
/* Purpose:
         This program is designed to read in a file with the description
         of a Deterministic Finite Automata. Based on a string input it will
         decide whether the string should be accepted or rejected depending on
         the information in the file.

         the input file should be in the format (all separated by spaces)
         (start state is 0)
          1. number of states
          2. accepting states
          3. characters in the alphabet
          4. table indexed by state number and character
===========================================================================*/

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.Scanner;

public class DFA {
  private int numStates;
  private int[] acceptingStates;
  private char[] alphabet;
  private int[][] transitions;

  private int startState = 0;
  private int currentState;

  /*************************************************************************
   * readFile
   * *************************************************************************/
  /* Purpose:
         Reads in the DFA.txt and sets all values to its specific variables
         such as states, alphabet, and the transition table
   ======================================================================*/
  public void readFile(String filename) throws IOException {
    System.out.println("Loading DFA.txt...");
    BufferedReader br = new BufferedReader(new FileReader(filename));

    // number of states
    numStates = Integer.parseInt(br.readLine().trim());

    //accepting states
    String[] accept = br.readLine().trim().split("\\s+");
    acceptingStates = new int[accept.length];
    for (int i = 0; i < accept.length; i++) {
      acceptingStates[i] = Integer.parseInt(accept[i]);
    }

    //alphabet
    String[] alphabetSet = br.readLine().trim().split("\\s+");
    alphabet = new char[alphabetSet.length];
    for (int i = 0; i < alphabetSet.length; i++) {
      alphabet[i] = alphabetSet[i].charAt(0);
    }

    //transitions
    transitions = new int[numStates][alphabet.length];
    for (int i = 0; i < numStates; i++) {
      String[] row = br.readLine().trim().split("\\s+");
      for (int j = 0; j < alphabet.length; j++) {
        transitions[i][j] = Integer.parseInt(row[j]);
      }
    }
  }

  /*************************************************************************
   * isAcceptingState
   *************************************************************************/
  /* Purpose:
         checks whether the input in an accepting state or not
  ===========================================================================*/
  private boolean isAcceptingState(int state) {
    for (int i = 0; i < acceptingStates.length; i++) {
      if (acceptingStates[i] == state) {
        return true;
      }
    }
    return false;
  }

  /*************************************************************************
   * getIndex
   *************************************************************************/
  /* Purpose:
         finds the index of a character on the alphabet and will return
         the position if it's found or -1 if its invalid
   ===========================================================================*/
  private int getIndex(char c) {
    for (int i = 0; i < alphabet.length; i++) {
      if (alphabet[i] == c) {
        return i;
      }
    }
    return -1; //not found
  }

  /*************************************************************************
   * compute
   *************************************************************************/
  /* Purpose:
         simulates the dfa on an input string and prints out each transition
         at each step and determining if it is accepted or not
  ===========================================================================*/
  public boolean compute(String input) {
    System.out.println("Computing...");
    currentState = startState;
    String remainingInput = input;

    if (remainingInput.equals("e") || remainingInput.length() == 0) {
      System.out.println(currentState + ",{e} -> " + currentState + ",{e}");
      return isAcceptingState(currentState);
    }

    for (int i = 0; i < input.length(); i++) {
      char c = input.charAt(i);

      // empty string
      if (c == 'e' || c == ' ') {
        continue;
      }

      //invalid symbol
      int col = getIndex(c);
      if (col == -1) {
        System.out.println("invalid input character: " + c);
        return false;
      }

      int nextState = transitions[currentState][col];

      String newRemainingInput;
      if (remainingInput.length() > 1) {
        newRemainingInput = remainingInput.substring(1);
      }
      else {
        newRemainingInput = "{e}";
      }

      System.out.println(currentState + "," + remainingInput + " -> " + nextState + "," + newRemainingInput);

      currentState = nextState;
      if (remainingInput.length() > 1) {
        remainingInput = remainingInput.substring(1);
      }
      else {
        remainingInput = "";
      }
    }

    return isAcceptingState(currentState);
  }

  /*************************************************************************
   * main
   *************************************************************************/
   /* Purpose:
         entry point of the program
         loads the file, prompts for an input, prints if accepted or
         rejected, prompts to add another input
   ===========================================================================*/
  public static void main(String[] args) throws IOException {
    DFA dfa = new DFA();

    dfa.readFile("C:\\Users\\steel\\cs 410 project 1\\src\\DFA.txt");

    int cycle = 1;

    while (cycle == 1) {
      Scanner scanner = new Scanner(System.in);
      System.out.println("Enter a string to evaluate: ");
      String input = scanner.nextLine().trim();

      boolean accepted = dfa.compute(input);

      if (accepted) {
        System.out.println("accepted");
      } else {
        System.out.println("rejected");
      }

      System.out.println("enter another input?");
      System.out.println("yes: 1 no: 0");
      cycle = scanner.nextInt();
    }

  }
}