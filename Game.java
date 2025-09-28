import java.awt.*;
import java.awt.event.*;
import javax.swing.*;
import java.util.Timer;
import java.util.TimerTask;
import java.util.Arrays;
import java.util.Vector;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

class Game extends JFrame implements MouseListener {
	public static void main(String args[]) {
		Game g = new Game();
	}

	private int width = 550, height = 600; // width:視窗寬、height:視窗長、mapRow:地圖row、mapCol:地圖col。
	private JButton button[][] = new JButton[width][height]; // button
	private int bombCount;
	private JLabel bombnumber = new JLabel("目前炸彈數：" + bombCount);
	int mapRow, mapCol;

	int map[][] = new int[mapRow][mapCol];
	boolean buttonIsPress[][] = new boolean[mapRow][mapCol];
	int mapAroundBomb[][] = new int[mapRow][mapCol];
	private int direct[][] = { { 0, 0 }, { 0, 1 }, { 0, -1 }, { 1, 0 }, { -1, 0 }, { 1, 1 }, { -1, -1 }, { -1, 1 },
			{ 1, -1 } }; // 8方位。

	private int timeCount = 0; // 計時
	private int timeContinue = 1; // 1:繼續 0:停止。

	private JButton easy = new JButton("Easy");
	private JButton mid = new JButton("Middle");
	private JButton hard = new JButton("Hard");

	private JPanel buttons = new JPanel();

	Game() {
		/* 視窗。 */
		setSize(width, height);
		setResizable(true); // 設定大小為不可調整。
		setDefaultCloseOperation(EXIT_ON_CLOSE); // 關閉
		setTitle("踩地雷");
		setLocationRelativeTo(this); // 置中。

		startPage();

		setVisible(true);
	}

	private void startPage() {
		getContentPane().removeAll(); // 清除所有元件
		JPanel startPanel = new JPanel(); // 創建新的遊戲面板
		startPanel.setLayout(new BorderLayout()); // 設置遊戲面板的布局
		setContentPane(startPanel); // 設置新的內容面板
		revalidate(); // 重新驗證佈局
		repaint(); // 重繪元件

		buttons.add(easy);
		buttons.add(mid);
		buttons.add(hard);
		startPanel.add(buttons, BorderLayout.NORTH);

		JLabel rule = new JLabel();
		rule.setText("<html>遊戲規則：<br>分成 easy、medium、hard 三種遊戲難度模式<br><html>" +
				"<html>每次可選擇左鍵點擊一個格子(不能反悔)<br>或右鍵標記認為「有可能」是炸彈的格子(可以取消)<br><html>" +
				"<html>若格子上有數字,則代表其周圍8格有該數字個炸彈<br><html>" +
				"<html>當左鍵點擊到炸彈則 Lose 遊戲結束；點擊所有不是炸彈的格子則  Win<html>");
		startPanel.add(rule, BorderLayout.CENTER);

		easy.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				startGame(6, 6, 6); // 設置簡單模式的參數並開始遊戲
			}
		});
		mid.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				startGame(9, 9, 9); // 設置中等模式的參數並開始遊戲
			}
		});
		hard.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				startGame(12, 12, 12); // 設置困難模式的參數並開始遊戲
			}
		});

		setVisible(true);
	}

	private void startGame(int map_row, int map_col, int bombCount) {
		getContentPane().removeAll(); // 清除所有元件
		JPanel gamePanel = new JPanel(); // 創建新的遊戲面板
		gamePanel.setLayout(new BorderLayout()); // 設置遊戲面板的布局
		game(map_row, map_col, bombCount, gamePanel); // 開始遊戲，並將遊戲面板作為參數傳遞
		setContentPane(gamePanel); // 設置新的內容面板
		revalidate(); // 重新驗證佈局
		repaint(); // 重繪元件
	}

	private void game(int map_row, int map_col, int bomb_count, JPanel gamePanel) {
		mapRow = map_row;
		mapCol = map_col;
		bombCount = bomb_count;
		map = new int[mapRow][mapCol]; // I am a map
		buttonIsPress = new boolean[mapRow][mapCol]; // 按鈕是否按壓。
		mapAroundBomb = new int[mapRow][mapCol]; // 周圍有多少炸彈。

		/* TopBar。 */
		JPanel topPanel = new JPanel();

		bombnumber.setText("Bombs：" + bombCount); // 顯示目前標記多少炸彈。
		topPanel.add(bombnumber);

		JButton restart = new JButton("new game"); // 重新開始按鈕。
		restart.setActionCommand("r"); // 設定指令。
		restart.addMouseListener(this); // 加入監聽。
		topPanel.add(restart);

		JButton home = new JButton("home");
		home.setActionCommand("h"); // 設定指令。
		home.addMouseListener(this); // 加入監聽。
		topPanel.add(home);

		JLabel time = new JLabel("已經過時間：0"); // 時間用多久
		TimerTask timertask = new TimerTask() {
			public void run() {
				if (timeContinue == 1)
					time.setText("已經過時間： " + (timeCount++));
			}
		};
		new Timer().scheduleAtFixedRate(timertask, 0, 1000); // 1000毫秒
		topPanel.add(time);

		gamePanel.add(topPanel, BorderLayout.NORTH);

		/* 地圖按鈕。 */
		JPanel centerButtonPanel = new JPanel();
		centerButtonPanel.setLayout(new GridLayout(mapRow, mapCol));
		for (int i = 0; i < mapRow; i++) {
			for (int j = 0; j < mapCol; j++) {
				button[i][j] = new JButton();
				button[i][j].setBackground(Color.WHITE);
				button[i][j].setActionCommand(i + " " + j); // 按鈕指令。
				button[i][j].addMouseListener(this);
				centerButtonPanel.add(button[i][j]);
			}
		}
		gamePanel.add(centerButtonPanel, BorderLayout.CENTER);

		/* 設定地圖、找出座標周圍有多少炸彈 */
		setMap();
		aroundBomb();

		setVisible(true);
		// return gameBoard;
	}

	/**********************
	 * Mao:有炸彈:1、沒炸彈:0*
	 **********************/
	private void setMap() {
		int count = 0;
		while (count != bombCount) {
			int x = (int) (Math.random() * bombCount), y = (int) (Math.random() * bombCount); // 亂丟炸彈
			if (map[x][y] == 0) {
				map[x][y] = 1;
				count++;
			}
		}
	}

	/******************
	 * 判斷周圍有多少炸彈*
	 ******************/
	private void aroundBomb() {
		for (int i = 0; i < mapRow; i++) {
			for (int j = 0; j < mapCol; j++) {
				if (map[i][j] == 1) {
					mapAroundBomb[i][j] = -1; // 炸彈=-1。
				} else {
					for (int k = 0; k < direct.length; k++) {
						int row = i + direct[k][0], col = j + direct[k][1];
						if ((row >= 0 && row < mapCol && col >= 0 && col < mapCol) && map[row][col] == 1)
							mapAroundBomb[i][j]++;
					}
				}
			}
		}
	}

	// 重開
	private void restart() {
		timeCount = 1;
		timeContinue = 1;
		for (int i = 0; i < mapRow; i++)
			Arrays.fill(map[i], 0); // initial map array
		for (int i = 0; i < mapRow; i++)
			Arrays.fill(buttonIsPress[i], false); // initial buttonIsPress
		for (int i = 0; i < mapRow; i++)
			Arrays.fill(mapAroundBomb[i], 0); // initial mapAroundBomb

		for (int i = 0; i < mapRow; i++) {
			for (int j = 0; j < mapCol; j++) {
				button[i][j].setBackground(Color.WHITE);
				button[i][j].setText("");
			}
		}
		setMap();
		aroundBomb();
		bombnumber.setText("Bombs：" + bombCount);

	}

	/******************************************************
	 * BUTTON1(滑鼠左鍵)、BUTTON2(滾輪)、BUTTON3(滑鼠右鍵)*
	 ******************************************************/
	@Override
	public void mouseClicked(MouseEvent e) {
		String command[] = ((JButton) e.getSource()).getActionCommand().split(" ");
		if (command[0].equals("r")) {
			/* 重新開始 */
			restart();
		} else if (command[0].equals("h")) {
			startPage();
		} else {
			int row = Integer.parseInt(command[0]), col = Integer.parseInt(command[1]);
			if (e.getButton() == MouseEvent.BUTTON1) {
				if (map[row][col] == 1 && !buttonIsPress[row][col]) {
					// 地雷&&按鈕沒按過

					button[row][col].setBackground(Color.RED); // 設定按鈕背景為紅色。
					for (int i = 0; i < mapRow; i++)
						for (int j = 0; j < mapCol; j++)
							if (map[i][j] == 1)
								button[i][j].setText("*"); // 印出所有炸彈。
					timeContinue = 0; // 時間停止計時。
					JOptionPane.showMessageDialog(null, "你輸了!!!");
					restart(); // 重新開始。
				} else {
					if (mapAroundBomb[row][col] == 0 && !buttonIsPress[row][col]) {
						// 當按到周圍沒炸彈的按鈕則擴散，且按鈕沒按過。

						Vector<postion> vector = new Vector<postion>(); // 紀錄需要展開的
						vector.add(new postion(row, col));
						// 判斷點是否要展開，直到vector的資料都處理完。
						for (int i = 0; i < vector.size(); i++) {
							for (int j = 0; j < direct.length; j++) {
								int tempRow = direct[j][0] + vector.get(i).getRow(),
										tempCol = direct[j][1] + vector.get(i).getCol();
								if ((tempRow >= 0 && tempRow < mapRow) && (tempCol >= 0 && tempCol < mapCol)
										&& mapAroundBomb[tempRow][tempCol] == 0) {
									boolean flag = false;
									// 檢查是不是已經有資料了
									for (int k = 0; k < vector.size(); k++) {
										if (tempRow == vector.get(k).getRow() && tempCol == vector.get(k).getCol()) {
											flag = true;
											break;
										}
									}
									if (!flag)
										vector.add(new postion(tempRow, tempCol)); // 展開的點不存在，儲存起來
								}
							}
						}
						// 展開
						for (int i = 0; i < vector.size(); i++) {
							for (int j = 0; j < direct.length; j++) {
								int tempRow = direct[j][0] + vector.get(i).getRow(),
										tempCol = direct[j][1] + vector.get(i).getCol();
								if ((tempRow >= 0 && tempRow < mapRow) && (tempCol >= 0 && tempCol < mapCol)) {
									// 非0數字才印出來。
									if (mapAroundBomb[tempRow][tempCol] != 0)
										button[tempRow][tempCol]
												.setText(Integer.toString(mapAroundBomb[tempRow][tempCol]));
									button[tempRow][tempCol].setBackground(Color.GRAY);
									buttonIsPress[tempRow][tempCol] = true; // 設定按鈕為按過。
								}
							}
						}
					} else if (!buttonIsPress[row][col]) {
						// 不是炸彈也不顯示的格子

						button[row][col].setText(Integer.toString(mapAroundBomb[row][col])); // 印出數字。
						button[row][col].setBackground(Color.GRAY);
						buttonIsPress[row][col] = true; // 設定按鈕為按過。
					}
				}
			} else if (buttonIsPress[row][col] && e.getButton() == MouseEvent.BUTTON2) {
				// 取消標記的炸彈按紐。

				buttonIsPress[row][col] = false; // 取消按壓。
				button[row][col].setBackground(Color.WHITE);
				bombCount++;
				bombnumber.setText("Bombs" + bombCount);
			} else if (e.getButton() == MouseEvent.BUTTON3 && !buttonIsPress[row][col]) {
				// 標記炸彈。並判斷是否結束遊戲

				((JButton) e.getSource()).setBackground(Color.RED);
				buttonIsPress[row][col] = true;
				bombCount--;
				bombnumber.setText("Bombs：" + bombCount);

				// if (countPress == mapRow * mapCol - mapRow) {
				// timeContinue = 0;
				// JOptionPane.showMessageDialog(null, "You Win!!"); // 顯示破關訊息。
				// if (mapRow == 6) {
				// startGame(9, 9, 9);
				// } else if (mapRow == 9) {
				// startGame(12, 12, 12);
				// } else if (mapRow == 12) {
				// startPage();
				// }
				// }

				if (bombCount == 0) {
					boolean endGame = true;

					for (int i = 0; i < mapRow; i++) {
						for (int j = 0; j < mapCol; j++) {
							if (map[i][j] == 1)
								if (buttonIsPress[i][j] != true)
									endGame = false;
						}
					}
					if (endGame) {
						timeContinue = 0;
						JOptionPane.showMessageDialog(null, "You Win!!"); // 顯示破關訊息。
						if (mapRow == 6) {
							startGame(9, 9, 9);
						} else if (mapRow == 9) {
							startGame(12, 12, 12);
						} else if (mapRow == 12) {
							startPage();
						}
						// restart();
					}
				}
			}
		}
	}

	@Override
	public void mouseEntered(MouseEvent e) {

	}

	@Override
	public void mouseExited(MouseEvent e) {

	}

	@Override
	public void mousePressed(MouseEvent e) {

	}

	@Override
	public void mouseReleased(MouseEvent e) {

	}
}

class postion {
	private int row, col;

	postion(int row, int col) {
		this.row = row;
		this.col = col;
	}

	public int getRow() {
		return row;
	}

	public int getCol() {
		return col;
	}

}
