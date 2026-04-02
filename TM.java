/*************************************************************************
 * TM
 * Gretchen Lambie
 *************************************************************************/
/* Purpose:
         This program is designed to read in a file with the description
         of a Turing Machine. Based on a tape input it will
         decide whether the input halts or not depending on
         the information in the file.

         the input file should be in the format (all separated by spaces)
         (start state is 0)
          1. number of states
          2. halting state
          3. transitions
===========================================================================*/

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.*;

public class TM {
  private int numStates;
  private int haltingState;
  private int startState = 0;
  private int currentState;

  private static class Transition {
    char read;
    char write;
    char direction;
    int nextState;

    /*************************************************************************
     * Transition
     *************************************************************************/
    /* Purpose:
         Represents a single TM transition rule
         Each transition defines a movement from one state to another
         based on reading, writing, and the direction.
    ===========================================================================*/
    Transition(char read, char write, char direction, int nextState) {
      this.read = read;
      this.write = write;
      this.direction = direction;
      this.nextState = nextState;
    }
  }

  private Transition[][] table;
  private Map<Character, Integer> symbolToIndex = new HashMap<>();
  private List<Character> indexToSymbol = new ArrayList<>();

  /*************************************************************************
   * getSymbolIndex
   *************************************************************************/
    /* Purpose:
         helps map a tape symbol to its transition table col, and new symbols
         are added dynamically as it comes across new ones
    ===========================================================================*/

  private int getSymbolIndex(char symbol) {
    if (!symbolToIndex.containsKey(symbol)) {
      symbolToIndex.put(symbol, symbolToIndex.size());
      indexToSymbol.add(symbol);
    }
    return symbolToIndex.get(symbol);
  }

  /*************************************************************************
   * readFile
   * *************************************************************************/
  /* Purpose:
         Reads in the file TM.txt and sets all values to its variables
         such as number of states, the halting state, and the transitions
         which are formatted into a table and symbols are collected when
         reading the data
  ======================================================================*/
  public void readFile(String fileName) throws IOException {
    System.out.println("Loading TM.txt... ");
    BufferedReader br = new BufferedReader(new FileReader(fileName));

    this.numStates = Integer.parseInt(br.readLine().trim());
    this.haltingState = Integer.parseInt(br.readLine().trim());

    List<String[]> temp = new ArrayList<>();

    String line;
    while ((line = br.readLine()) != null) {
      line = line.trim();
      if (line.length() == 0) {
        continue;
      }

      String[] parts = line.split("\\s+");
      // needs to equal 5, just skips over
      if (parts.length != 5) {
        continue;
      }

      temp.add(parts);

      char read = parts[1].charAt(0);
      char write = parts[2].charAt(0);
      getSymbolIndex(read);
      getSymbolIndex(write);
    }

    int numSymbols = symbolToIndex.size();
    table = new Transition[numStates][numSymbols];

    // transition table
    for (int i = 0; i < temp.size(); i++) {
      String[] parts = temp.get(i);
      int state = Integer.parseInt(parts[0]);
      char read = parts[1].charAt(0);
      char write = parts[2].charAt(0);
      char dir = parts[3].charAt(0);
      int next = Integer.parseInt(parts[4]);

      int col = getSymbolIndex(read);
      table[state][col] = new Transition(read, write, dir, next);
    }
  }

  /*************************************************************************
   * mapSymbol
   *************************************************************************/
  /* Purpose:
          maps a symbol on the tape to its transition table column index
          if the symbol doesnt exist -> no transition happens
  ===========================================================================*/
  private int mapSymbol(char read) {
    Integer index = symbolToIndex.get(read);
    if (index == null) {
      return -1;
    }
    return index;
  }


  /*************************************************************************
   * isHaltingState
   *************************************************************************/
  /* Purpose:
         checks whether the current state the halting state or not
  ===========================================================================*/
  private boolean isHaltingState(int state) {
    if (this.haltingState == state) {
      return true;
    }
    return false;
  }

  /*************************************************************************
   * compute
   *************************************************************************/
  /* Purpose:
         simulates the turing machine on an input tape and prints out
         each read and write transition at each step and determining if it halts
  ===========================================================================*/
  public boolean compute(String input) {
    char[] chars = input.toCharArray();
    char[] tape = new char[chars.length];

    for (int i = 0; i < chars.length; i++) {
      tape[i] = chars[i];
    }

    int head = 0;
    currentState = startState;

    System.out.println("Processing...");

    while (currentState != haltingState) {
      print(tape, head, currentState);

      char readChar = tape[head];
      int index = mapSymbol(readChar);
      if (index == -1) {
        System.out.println("[halt]");
        return false;
      }

      Transition t = table[currentState][index];
      if (t == null) {
        System.out.println("[halt]");
        return false;
      }

      tape[head] = t.write;

      if (t.direction == 'R') {
        head++;

        if (head == tape.length) {
          char[] newTape = new char[tape.length + 1];
          for (int i = 0; i < tape.length; i++) {
            newTape[i] = tape[i];
          }
          newTape[newTape.length - 1] = '_';
          tape = newTape;
        }
      } else if (t.direction == 'L') {
        head--;

        if (head < 0) {
          char[] newTape = new char[tape.length + 1];
          newTape[0] = '_';
          for (int i = 0; i < tape.length; i++) {
            newTape[i + 1] = tape[i];
          }
          tape = newTape;
          head = 0;
        }
      }
        currentState = t.nextState;
    }

    print(tape, head, currentState);
    if (currentState == haltingState) {
      System.out.println("[accept]");
    } else {
      System.out.println("[halt]");
    }
    return true;
  }

  /*************************************************************************
   * print
   *************************************************************************/
  /* Purpose:
         prints out each change showing where the head is and the status of
         the rest of the tape, such as changes due to writing a value
  ===========================================================================*/
  private void print(char[] tape, int head, int state) {
    System.out.print(state + ": ");
    for (int i = 0; i < tape.length; i++) {
      if (i == head) {
        System.out.print("[" + tape[i] + "]");
      } else {
        System.out.print(tape[i]);
      }
    }
    System.out.println();
  }


  /*************************************************************************
   * main
   **************************************************************************/
   /* Purpose:
         entry point of the program
         loads the file, prompts for an input, prints if halted and prompts
         to add another input
 ===========================================================================*/
  public static void main(String[] args) throws IOException {
    TM tm = new TM();
    tm.readFile("src/TM.txt");

    Scanner scanner;
    for (int cycle = 1; cycle == 1; cycle = scanner.nextInt()) {
      scanner = new Scanner(System.in);
      System.out.println("Enter the starting tape with one leading and one trailing blank (_): ");
      String input = scanner.nextLine().trim();
      tm.compute(input);

      System.out.println("Enter another input?");
      System.out.println("yes: 1, no: 0");

    }
  }
}
