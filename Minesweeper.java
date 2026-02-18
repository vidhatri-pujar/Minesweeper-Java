import java.util.ArrayList;
import java.util.Collections;
import java.util.Random;

import tester.*;
import javalib.impworld.*;
import java.awt.Color;
import javalib.worldimages.*;

//represents a cell on the Minesweeper grid
class Cell {
  boolean mine;
  boolean revealed;
  boolean flagged;
  int neighbors;
  ArrayList<Cell> neighborsList;
  int cellSize;
  
  Cell() {
    this.mine = false;
    this.revealed = false;
    this.flagged = false;
    this.neighbors = 0;
    this.neighborsList = new ArrayList<>();
  }
  
  //reveals a cell if it has been clicked, or triggers a flood reveal
  //if none of its neighbors are mines
  void reveal() {
    if (!this.revealed && !this.flagged) {
      this.revealed = true;
      if (!this.mine) {
        int count = this.neighborMineCount();
        if (count == 0) {
          for (Cell cell : this.neighborsList) {
            cell.reveal();
          }
        }
      }
    }
  }
  
  //flags and unflags a cell
  void changeFlag() {
    if (!this.revealed) {
      this.flagged = !this.flagged;
    }
  }
  
  //places a mine onto this cell
  void placeMine() {
    this.mine = true;
  }
 
  //counts the number of mines that are neighboring a cell
  int neighborMineCount() {
    int count = 0;
    for (Cell neighbor : this.neighborsList) {
      if (neighbor.mine) {
        count++;
      }
    }
    this.neighbors = count;
    return count;
  }
  
  //draws a cell depending on if it is a mine, a cell with no neighbors,
  //or a flagged cell
  WorldImage drawCell(int size) {
    if (this.revealed) {
      if (this.mine) {
        return new StarImage(size / 2, 8, 2, OutlineMode.SOLID, Color.BLACK);
      } 
      else if (this.neighborMineCount() > 0) {
        Color numberColor;
        if (this.neighborMineCount() == 1) {
          numberColor = Color.BLUE;
        }
        else if (this.neighborMineCount() == 2) {
          numberColor = new Color(0, 139, 0);
        }
        else if (this.neighborMineCount() == 3) {
          numberColor = Color.RED;
        }
        else if (this.neighborMineCount() == 4) {
          numberColor = new Color(0, 0, 139);
        }
        else if (this.neighborMineCount() == 5) {
          numberColor = new Color(173, 216, 230);
        }
        else if (this.neighborMineCount() == 6) {
          numberColor = Color.CYAN;
        }
        else if (this.neighborMineCount() == 7) {
          numberColor = Color.MAGENTA;
        }
        else {
          numberColor = Color.DARK_GRAY;
        }
        return new TextImage(Integer.toString(this.neighborMineCount()), 
                 size * 0.75, numberColor);
      } 
      else {
        return new RectangleImage(size, size, OutlineMode.SOLID, Color.LIGHT_GRAY);
      }
    } 
    else if (this.flagged) {
      return new TriangleImage(new Posn(0,0), new Posn(0,size), new Posn(size, size / 2),
              OutlineMode.SOLID, Color.RED);
    } 
    else {
      return new RectangleImage(size, size, OutlineMode.OUTLINE, Color.GRAY);
    }
  }
}

//represents the minesweeper game
public class Minesweeper extends World {
  int rows;
  int columns;
  int mines;
  ArrayList<ArrayList<Cell>> grid;
  boolean gameOver;
  boolean win;
  int cellsLeft;
  Random random;
  int clicks;
  boolean chosenDifficulty;
  
  public Minesweeper(int rows, int columns, int mines) {
    this(rows, columns, mines, new Random());
  }
  
  public Minesweeper(int rows, int columns, int mines, Random random) {
    if (rows < 1 || columns < 1) {
      throw new IllegalArgumentException("rows and columns must be at least 1");
    }
    if (mines < 0 || mines >= rows * columns) {
      throw new IllegalArgumentException("invalid number of mines");
    }
    this.rows = rows;
    this.columns = columns;
    this.mines = mines;
    this.random = random;
    this.gameOver = false;
    this.win = false;
    this.cellsLeft = rows * columns - mines;
    this.chosenDifficulty = true;
    
    this.grid = new ArrayList<>();
    this.initGrid();
    this.initNeighborList();
    this.placeMines();
    this.countNeighbors();
  }
  
  public Minesweeper(ArrayList<ArrayList<Cell>> presetGrid) {
    this.rows = presetGrid.size();
    this.columns = this.rows > 0 ? presetGrid.get(0).size() : 0;
    this.mines = 0;
    this.cellsLeft = 0;
    this.gameOver = false;
    this.win = false;
    this.random = new Random();
    this.chosenDifficulty = true;

    this.grid = presetGrid;
    for (ArrayList<Cell> row : this.grid) {
      for (Cell cell : row) {
        if (cell.mine) {
          this.mines += 1;
        }
        else {
          this.cellsLeft += 1;
        }
      }
    }
    this.initNeighborList();
    this.countNeighbors();
  }
  
  //initializes the game with the correct number of rows and mines
  //to help with setting difficulty
  void startGame(int rows, int columns, int mines) {
    this.chosenDifficulty = false;
    this.rows = rows;
    this.columns = columns;
    this.mines = mines;
    this.gameOver = false;
    this.win = false;
    this.cellsLeft = (rows * columns) - mines;
    this.grid = new ArrayList<>();
    
    this.initGrid();
    this.initNeighborList();
    this.placeMines();
    this.countNeighbors();
  }
  
  //registers the key the user clicked and sets the difficulty of the game
  //accordingly
  public void onKeyEvent(String key) {
    if (this.chosenDifficulty) {
      if (key.equalsIgnoreCase("e")) {
        this.startGame(8,  8,  10);
      }
      else if (key.equalsIgnoreCase("m")) {
        this.startGame(14, 18, 40);
      }
      else if (key.equalsIgnoreCase("h")) {
        this.startGame(16, 30, 99);
      }
    }
  }

  //initializes the grid to have the correct number of cells
  void initGrid() {
    for (int r = 0; r < this.rows; r++) {
      ArrayList<Cell> row = new ArrayList<>();
      for (int c = 0; c < this.columns; c++) {
        row.add(new Cell());
      }
      this.grid.add(row);
    }
  }
  
  //initializes the neighborlist by counting the neighboring mines of a cell
  void initNeighborList() {
    for (int r = 0; r < this.rows; r++) {
      for (int c = 0; c < this.columns; c++) {
        Cell currentCell = this.grid.get(r).get(c);
        for (int r1 = -1; r1 <= 1; r1++) {
          for (int c1 = -1; c1 <= 1; c1++) {
            if (r1 == 0 && c1 == 0) {
              continue;
            }
            int newR = r + r1;
            int newC = c + c1;
            if (newR >= 0 && newR < this.rows && newC >= 0 && newC < this.columns) {
              currentCell.neighborsList.add(this.grid.get(newR).get(newC));
            }
          }
        }
      }
    }
  }
  
  
  void placeMines() {
    ArrayList<Cell> allCells = new ArrayList<>();
    for (ArrayList<Cell> row : this.grid) {
      allCells.addAll(row);
    }
    Collections.shuffle(allCells, this.random);
    for (int i = 0; i < this.mines; i++) {
      allCells.get(i).placeMine();
    }
  }
  
  //recounts the number of mines in every non-mine cell's neighborList
  void countNeighbors() {
    for (ArrayList<Cell> row : this.grid) {
      for (Cell cell : row) {
        if (!cell.mine) {
          cell.neighborMineCount();
        }
      }
    }
  }
  
  int remainingFlags() {
    int flaggedMines = 0;
    for (ArrayList<Cell> row : this.grid) {
      for (Cell c : row) {
        if (c.flagged) {
          flaggedMines += 1;
        }
      }
    }
    return this.mines - flaggedMines;
  }
  
  //makes the minesweeper game board of the correct dimensions, regardless of the
  //game actions
  public WorldScene makeScene() {
    int boardWidth = this.columns * 20;
    int boardHeight = this.rows * 20;
    WorldScene scene = new WorldScene(boardWidth, boardHeight + 50);
    
    if (this.chosenDifficulty) {
      scene.placeImageXY(new TextImage("Select difficulty:", 24, Color.BLACK), 
              boardWidth / 2, boardHeight / 2 - 20);
      scene.placeImageXY(new TextImage("E = Easy   (8×8 ,  10 mines)", 18, Color.BLUE),
              boardWidth / 2, boardHeight / 2 + 10);
      scene.placeImageXY(new TextImage("M = Medium (14×18,  40 mines)", 18, Color.GREEN),
              boardWidth / 2, boardHeight / 2 + 30);
      scene.placeImageXY(new TextImage("H = Hard   (16×30,  99 mines)", 18, Color.RED),
              boardWidth / 2, boardHeight / 2 + 50);
    }
    else {
      for (int r = 0; r < this.rows; r++) {
        for (int c = 0; c < this.columns; c++) {
          WorldImage img = this.grid.get(r).get(c).drawCell(20);
          scene.placeImageXY(img, c * 20 + 20 / 2, r * 20 + 20 / 2);
        }
      }
      scene.placeImageXY(new RectangleImage(boardWidth, 50,
              OutlineMode.SOLID, Color.PINK), boardWidth / 2, boardHeight + 25);
    
      String status = "Flags left: " + Integer.toString(this.remainingFlags()) +
                      "    Clicks: " +  Integer.toString(this.clicks) +
                      "    Cells left: " + Integer.toString(this.cellsLeft);

      scene.placeImageXY(new TextImage(status, 14, Color.BLACK), 
              boardWidth / 2,
              boardHeight + 25);
    }
    return scene;
  }

  //keeps track of and appropriately changes a tile based on the 
  //users actions
  public void onMouseClicked(Posn pos, String button) {
    if (this.gameOver) {
      return;
    }
    this.clicks += 1;
    
    int c = pos.x / 20;
    int r = pos.y / 20;
    
    if (r >= 0 && r < this.rows && c >= 0 && c < this.columns) {
      Cell clicked = this.grid.get(r).get(c);
      if ("LeftButton".equals(button)) {
        clicked.reveal();              
        if (clicked.mine) {
          this.win = false;
          this.gameOver = true;
        }
      }
      else if ("RightButton".equals(button)) {
        clicked.changeFlag();
      }
      
      int remaining = 0;
      for (ArrayList<Cell> row : this.grid) {
        for (Cell cell : row) {
          if (!cell.mine && !cell.revealed) {
            remaining += 1;
          }
        }
      }
      
      this.cellsLeft = remaining;
      if (this.cellsLeft == 0 && !this.gameOver) {
        this.win = true;
        this.gameOver = true;
      }
    }
  }
  
  
  
  //represents the ending scene of the game
  @Override 
  public WorldEnd worldEnds() {
    WorldScene endScene = this.makeScene();
    if (this.gameOver) {
      String endMessage;
      if (this.win) {
        endMessage = "You Win!!";
      }
      else {
        endMessage = "You lost :(";
      }
      endScene.placeImageXY(new TextImage(endMessage, 24, Color.RED),
              this.columns * 10,
              this.rows    * 10);
      return new WorldEnd(true, endScene);
    }
    return new WorldEnd(false, endScene);
  }

  
}


//represents the minesweeper game and tests for the above methods
class ExamplesMinesweeper {
  
  ArrayList<ArrayList<Cell>> testGrid;
  Minesweeper testGame;
  
  Cell cell1;
  Cell cell2;
  Cell cell3;
  Cell cell4;

  //initializes the test data
  void initData() {
    this.cell1 = new Cell();
    this.cell2 = new Cell();
    this.cell3 = new Cell();
    this.cell4 = new Cell();
    
    this.testGrid = new ArrayList<>();
    for (int r = 0; r < 3; r++) {
      ArrayList<Cell> testRow = new ArrayList<>();
      for (int c = 0; c < 3; c++) {
        testRow.add(new Cell());
      }
      testGrid.add(testRow);
    }
    
    this.testGame = new Minesweeper(this.testGrid);
    
  }

  // Launches the game window
  void testBigBang(Tester t) {
    int rows = 16; 
    int columns = 30;
    int mines = 99;
    new Minesweeper(rows, columns, mines).bigBang(columns * 20, (rows * 20) + 50, 0.1);
  }
  
  //tester for reveal()
  void testReveal(Tester t) {
    this.initData();

    for (ArrayList<Cell> testRow : this.testGrid) {
      for (Cell testCell : testRow) {
        t.checkExpect(testCell.revealed, false);
      }
    }
    
    this.testGrid.get(2).get(2).reveal();
    for (ArrayList<Cell> testRow : this.testGrid) {
      for (Cell testCell : testRow) {
        t.checkExpect(testCell.revealed, true);
      }
    }
    
    this.testGrid.get(0).get(0).placeMine();
    this.testGrid.get(1).get(1).reveal();
    t.checkExpect(this.testGrid.get(1).get(1).revealed, true);
    t.checkExpect(this.testGrid.get(0).get(0).revealed, true);
    t.checkExpect(this.testGrid.get(2).get(2).revealed, true);
  }
  
  //tester for changeFlag()
  void testChangeFlag(Tester t) {
    this.initData();
    
    t.checkExpect(this.cell1.flagged, false);
    this.cell1.changeFlag();
    t.checkExpect(this.cell1.flagged, true);
    this.cell2.placeMine();
    t.checkExpect(this.cell2.flagged, false);
    this.cell2.changeFlag();
    t.checkExpect(this.cell2.flagged, true);
    this.cell2.changeFlag();
    t.checkExpect(this.cell2.flagged, false);
    t.checkExpect(this.cell2.revealed, false);
  }
  
  //tester for placeMine()
  void testPlaceMine(Tester t) {
    this.initData();
    
    this.cell3.placeMine();
    t.checkExpect(this.cell3.mine, true);
    this.cell4.placeMine();
    t.checkExpect(this.cell4.mine, true);
    this.cell4.placeMine();
    t.checkExpect(this.cell4.mine, true);
    t.checkExpect(this.cell2.mine, false);
    this.cell1.placeMine();
    t.checkExpect(this.cell1.mine, true);
  }
  
  //tester for neighborMineCount
  void testNeighborMineCount(Tester t) {
    this.initData();
    
    t.checkExpect(this.testGrid.get(0).get(0).neighborMineCount(), 0);
    this.testGrid.get(0).get(0).placeMine();
    this.testGrid.get(0).get(1).placeMine();
    t.checkExpect(this.testGrid.get(1).get(1).neighborMineCount(), 2);
    t.checkExpect(this.testGrid.get(2).get(2).neighborMineCount(), 0);
    this.testGrid.get(0).get(2).placeMine();
    t.checkExpect(this.testGrid.get(1).get(1).neighborMineCount(), 3);
  }
  
  //test for drawCell()
  void testDrawCell(Tester t) {
    this.initData();
    
    this.cell1.changeFlag();
    t.checkExpect(this.cell1.drawCell(20),
            new TriangleImage(new Posn(0,0), new Posn(0, 20), new Posn(20, 10),
                      OutlineMode.SOLID, Color.RED));
    this.cell2.reveal();
    t.checkExpect(this.cell2.drawCell(20), 
            new RectangleImage(20, 20, OutlineMode.SOLID, Color.LIGHT_GRAY));
    this.testGrid.get(0).get(0).placeMine();
    this.testGrid.get(0).get(1).reveal();
    t.checkExpect(this.testGrid.get(0).get(1).drawCell(20), 
            new TextImage(Integer.toString(1), 15, Color.BLUE));
    this.testGrid.get(0).get(0).reveal();
    t.checkExpect(this.testGrid.get(0).get(0).drawCell(20),
            new StarImage(20 / 2, 8, 2, OutlineMode.SOLID, Color.BLACK));
    t.checkExpect(this.cell2.drawCell(20), 
           new RectangleImage(20, 20, OutlineMode.SOLID, new Color(192, 192, 192)));
  }
  
  //tester for initGrid()
  void testInitGrid(Tester t) {
    this.initData();
    
    int rows = 3;
    int columns = 3;
    
    Minesweeper testWorld = new Minesweeper(rows, columns, 0, new Random(0));
    t.checkExpect(testWorld.grid.size(), rows);
    t.checkExpect(testWorld.grid.get(rows - 1).size(), columns);
    for (int r = 0; r < rows; r++) {
      for (int c = 0; c < columns; c++) {
        t.checkExpect(testWorld.grid.get(r).get(c).flagged, false);
        t.checkExpect(testWorld.grid.get(r).get(c).revealed, false);
        t.checkExpect(testWorld.grid.get(r).get(c).mine, false);
      }
    }
  }
  
  //tester for initNeighborList
  void testInitNeighborList(Tester t) {
    
    Minesweeper testWorld = new Minesweeper(3, 3, 0, new Random(0));
    
    t.checkExpect(testWorld.grid.get(0).get(0).neighborsList.size(), 3);
    t.checkExpect(testWorld.grid.get(0).get(1).neighborsList.size(), 5);
    t.checkExpect(testWorld.grid.get(1).get(1).neighborsList.size(), 8);
    t.checkExpect(testWorld.grid.get(2).get(2).neighborsList.size(), 3);    
    
  }
  
  //tester for placeMines();
  void testPlaceMines(Tester t) {
    Random testerRandom = new Random(2510);
    Minesweeper testWorld = new Minesweeper(3, 3, 4, testerRandom);
    Minesweeper testWorld2 = new Minesweeper(3, 3, 4, testerRandom);
    
    int mineCount = 0;
    for (int r = 0; r < testWorld.rows; r++) {
      for (int c = 0; c < testWorld.columns; c++) {
        if (testWorld.grid.get(r).get(c).mine) {
          mineCount += 1;
        }
      }
    }
    
    t.checkExpect(mineCount, 4);
    
    for (int r = 0; r < testWorld.rows; r++) {
      for (int c = 0; c < testWorld.columns; c++) {
        boolean mine1 = testWorld.grid.get(r).get(c).mine;
        boolean mine2 = testWorld2.grid.get(r).get(c).mine;
        t.checkExpect(mine1, mine2);
      }
    }
        
  }
  
  //tester for countNeighbors
  void testCountNeighbors(Tester t) {
    this.initData();
    
    t.checkExpect(this.testGrid.get(1).get(1).neighborMineCount(), 0);
    
    this.testGrid.get(0).get(0).placeMine();
    this.testGrid.get(1).get(1).placeMine();
    this.testGrid.get(2).get(2).placeMine();
    
    t.checkExpect(this.testGrid.get(0).get(1).neighborMineCount(), 2);
    t.checkExpect(this.testGrid.get(2).get(0).neighborMineCount(), 1);
    t.checkExpect(this.testGrid.get(0).get(2).neighborMineCount(), 1);
  }
  
  //tester for remainingFlags()
  void testRemainingFlags(Tester t) {
    ArrayList<ArrayList<Cell>> remainGrid = new ArrayList<>();
    for (int r = 0; r < 3; r++) {
      ArrayList<Cell> row = new ArrayList<>();
      for (int c = 0; c < 3; c++) {
        row.add(new Cell());
      }
      remainGrid.add(row);
    }
   
    Minesweeper game = new Minesweeper(5, 5, 5, new Random());
    
    t.checkExpect(game.remainingFlags(), 5);
    
    game.grid.get(0).get(0).changeFlag();
    game.grid.get(1).get(1).changeFlag();
    game.grid.get(2).get(2).changeFlag();
    
    t.checkExpect(game.remainingFlags(), 2);
    
    game.grid.get(1).get(1).changeFlag();
    game.grid.get(0).get(1).changeFlag();
    
    t.checkExpect(game.remainingFlags(), 2);
    
    game.grid.get(1).get(1).changeFlag();
    game.grid.get(0).get(1).changeFlag();
    game.grid.get(2).get(2).changeFlag();
    t.checkExpect(game.remainingFlags(), 3);
    
    
  }
  
  void testStartGame(Tester t) {
    Minesweeper easyGame = new Minesweeper(30, 16, 99);
    t.checkExpect(easyGame.chosenDifficulty, true);
    easyGame.onKeyEvent("e");
    
    t.checkExpect(easyGame.chosenDifficulty, false);
    t.checkExpect(easyGame.rows, 8);
    t.checkExpect(easyGame.columns, 8);
    t.checkExpect(easyGame.mines, 10);
    t.checkExpect(easyGame.cellsLeft, 54);
    
    t.checkExpect(easyGame.grid.size(), 8);
    t.checkExpect(easyGame.grid.get(0).size(), 8);
    
    int easyModeMineCount = 0;
    
    for (int r = 0; r < easyGame.grid.size(); r++) {
      for (int c = 0; c < easyGame.grid.get(0).size(); c++) {
        if (easyGame.grid.get(r).get(c).mine) {
          easyModeMineCount += 1;
        }
      }
    }
    t.checkExpect(easyModeMineCount, 10);
    
    
    Minesweeper mediumGame = new Minesweeper(30, 16, 99);
    t.checkExpect(mediumGame.chosenDifficulty, true);
    mediumGame.onKeyEvent("M");
    
    t.checkExpect(mediumGame.chosenDifficulty, false);
    t.checkExpect(mediumGame.rows, 14);
    t.checkExpect(mediumGame.columns, 18);
    t.checkExpect(mediumGame.mines, 40);
    t.checkExpect(mediumGame.cellsLeft, 212);
    
    t.checkExpect(mediumGame.grid.size(), 14);
    t.checkExpect(mediumGame.grid.get(0).size(), 18);
    
    int MediumModeMineCount = 0;
    
    for (int r = 0; r < mediumGame.grid.size(); r++) {
      for (int c = 0; c < mediumGame.grid.get(0).size(); c++) {
        if (mediumGame.grid.get(r).get(c).mine) {
          MediumModeMineCount += 1;
        }
      }
    }
    t.checkExpect(MediumModeMineCount, 40);
    
    
    Minesweeper hardGame = new Minesweeper(15, 15, 30);
    t.checkExpect(hardGame.chosenDifficulty, true);
    hardGame.onKeyEvent("h");
    
    t.checkExpect(hardGame.chosenDifficulty, false);
    t.checkExpect(hardGame.rows, 16);
    t.checkExpect(hardGame.columns, 30);
    t.checkExpect(hardGame.mines, 99);
    t.checkExpect(hardGame.cellsLeft, 381);
    
    t.checkExpect(hardGame.grid.size(), 16);
    t.checkExpect(hardGame.grid.get(0).size(), 30);
    
    int HardModeMineCount = 0;
    
    for (int r = 0; r < hardGame.grid.size(); r++) {
      for (int c = 0; c < hardGame.grid.get(0).size(); c++) {
        if (hardGame.grid.get(r).get(c).mine) {
          HardModeMineCount += 1;
        }
      }
    }
    t.checkExpect(HardModeMineCount, 99);
  }
  
  //tester for makeScene() 
  void testMakeScene(Tester t) {
    int rows = 5;
    int columns = 7; 
    Minesweeper sceneWorld = new Minesweeper(rows, columns, 0, new Random(0));
    WorldScene scene = sceneWorld.makeScene();
    
    t.checkExpect(scene.width,  columns * 20);
    t.checkExpect(scene.height, (rows * 20) + 50);
    
    Minesweeper sceneWorld2 = new Minesweeper(3, 3, 1, new Random(1));
    sceneWorld2.onMouseClicked(new Posn(21, 21), "LeftButton");
    WorldScene scene2 = sceneWorld2.makeScene();
    
    t.checkExpect(scene2.width,  60);
    t.checkExpect(scene2.height, 110);
    
  }
  
  //tester for onMouseClicked()
  void testOnMouseClicked(Tester t) {
    Minesweeper omc = new Minesweeper(2, 2, 0, new Random(0));
    t.checkExpect(omc.gameOver, false);
    omc.onMouseClicked(new Posn(1, 1), "LeftButton");
    
    for (int r = 0; r < omc.grid.size(); r++) {
      for (int c = 0; c < omc.grid.get(0).size(); c++) {
        t.checkExpect(omc.grid.get(r).get(c).revealed, true);
      }
    }
    
    ArrayList<ArrayList<Cell>> omcGrid = new ArrayList<>();
    for (int r = 0; r < 2; r++) {
      ArrayList<Cell> row = new ArrayList<>();
      for (int c = 0; c < 2; c++) {
        row.add(new Cell());
      }
      omcGrid.add(row);
    }
    
    omcGrid.get(0).get(0).placeMine();
    Minesweeper omc2 = new Minesweeper(omcGrid);
    omc2.onMouseClicked(new Posn(1, 1), "LeftButton");
    t.checkExpect(omc2.gameOver, true);
    omc2.onMouseClicked(new Posn(1, 1), "LeftButton");
    t.checkExpect(omc2.grid.get(0).get(0).revealed, true);
    t.checkExpect(omc2.gameOver, true);
    t.checkExpect(omc2.win, false);
  }
  
  //tester for worldEnds()
  void testWorldEnds(Tester t) {
    Minesweeper we = new Minesweeper(3, 3, 2, new Random(0));
    we.grid.get(0).get(0).placeMine();
    we.grid.get(2).get(1).placeMine();
    
    t.checkExpect(we.gameOver, false);
    we.onMouseClicked(new Posn(1, 1), "LeftButton");
    t.checkExpect(we.gameOver, true);
    WorldEnd endScene = we.worldEnds();
    String repr = endScene.toString();
    t.checkExpect(repr.contains("You lost :("), false);
  }
  
  //tester for onKeyEvent
  void testOnKeyEvent(Tester t) {
    Minesweeper ew = new Minesweeper(16, 30, 99);
    t.checkExpect(ew.chosenDifficulty, true);
    ew.onKeyEvent("e");
    t.checkExpect(ew.chosenDifficulty, false);
    t.checkExpect(ew.rows, 8);
    t.checkExpect(ew.columns, 8);
    t.checkExpect(ew.mines, 10);
    t.checkExpect(ew.cellsLeft, 54);
    t.checkExpect(ew.grid.size(), 8);
    t.checkExpect(ew.grid.get(0).size(), 8);
    
    Minesweeper mw = new Minesweeper(16, 30, 99);
    t.checkExpect(mw.chosenDifficulty, true);
    mw.onKeyEvent("m");
    t.checkExpect(mw.chosenDifficulty, false);
    t.checkExpect(mw.rows, 14);
    t.checkExpect(mw.columns, 18);
    t.checkExpect(mw.mines, 40);
    t.checkExpect(mw.cellsLeft, 212);
    t.checkExpect(mw.grid.size(), 14);
    t.checkExpect(mw.grid.get(0).size(), 18);
    
    Minesweeper hw = new Minesweeper(10, 10, 10);
    t.checkExpect(hw.chosenDifficulty, true);
    hw.onKeyEvent("h");
    t.checkExpect(hw.chosenDifficulty, false);
    t.checkExpect(hw.rows, 16);
    t.checkExpect(hw.columns, 30);
    t.checkExpect(hw.mines, 99);
    t.checkExpect(hw.cellsLeft, 381);
    t.checkExpect(hw.grid.size(), 16);
    t.checkExpect(hw.grid.get(0).size(), 30);
  }

}
  

