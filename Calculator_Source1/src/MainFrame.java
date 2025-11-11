import java.awt.EventQueue;

import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;
import javax.swing.JTextField;
import javax.swing.JButton;
import java.awt.event.ActionListener;
import java.awt.event.ActionEvent;
import javax.swing.SwingConstants;

import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.math.BigDecimal;

public class MainFrame extends JFrame {

	private static final long serialVersionUID = 1L;
	private JPanel contentPane;
	private JTextField tbxResult = new JTextField();
	private JButton btnBackSpace = new JButton("BackSpace");
	private JButton btnCE = new JButton("CE");
	private JButton btnC = new JButton("C");
	private JButton btnZero = new JButton("0");
	private JButton btnOne = new JButton("1");
	private JButton btnTwo = new JButton("2");
	private JButton btnThree = new JButton("3");
	private JButton btnFour = new JButton("4");
	private JButton btnFive = new JButton("5");
	private JButton btnSix = new JButton("6");
	private JButton btnSeven = new JButton("7");
	private JButton btnEight = new JButton("8");
	private JButton btnNine = new JButton("9");
	private JButton btnChangeSign = new JButton("+/-");;
	private JButton btnDot = new JButton(".");
	private JButton btnDivide = new JButton("/");
	private JButton btnMultiPlus = new JButton("*");
	private JButton btnMinus = new JButton("-");
	private JButton btnPlus = new JButton("+");
	private JButton btnSqrt = new JButton("sqrt");
	private JButton btnPercent = new JButton("%");
	private JButton btnFractions = new JButton("1/x");
	private JButton btnReturn = new JButton("=");
	private JButton btnMC = new JButton("MC");
	private JButton btnMR = new JButton("MR");
	private JButton btnMS = new JButton("MS");
	private JButton btnMplus = new JButton("M+");
	private double memory = 0;

	/**
	 * Launch the application.
	 */
	public static void main(String[] args) {
		EventQueue.invokeLater(new Runnable() {
			public void run() {
				try {
					MainFrame frame = new MainFrame();
					frame.setVisible(true);
				} catch (Exception e) {
					e.printStackTrace();
				}
			}
		});
	}

	public void enterKey(String value) {
		String answer = tbxResult.getText() + value;
		tbxResult.setText(answer);
		return;
	}

	public String getFront() {
		return tbxResult.getText().replaceAll("[\\d.]+$", "");
	}

	public String getLastNum() {
		return tbxResult.getText().replaceAll(".*?([\\d.]+)$", "$1");
	}

	public String getCleanNum(double value) {
		if (value % 1 == 0) {
			return Integer.toString((int) value);
		} else {
			return Double.toString(value);
		}
	}
	public void calc() {
		String sign = "";
		String[] num = { "", "" };
		int i = 0;
		BigDecimal result = new BigDecimal("0");

		if (tbxResult.getText().contains("--")) {
			String answer = tbxResult.getText().replaceAll("--", "+");
			tbxResult.setText(answer);
		}

		Pattern signPattern = Pattern.compile("[^-?\\d+(\\.\\d+)?]");
		Matcher signMatcher = signPattern.matcher(tbxResult.getText());
		if (signMatcher.find()) {
			sign = signMatcher.group();
		}

		Pattern numPattern = Pattern.compile("-?\\d+(\\.\\d+)?");
		Matcher numMatcher = numPattern.matcher(tbxResult.getText());
		while (numMatcher.find()) {
			num[i] = numMatcher.group();
			i++;
		}

		if (num[1].equals("")) {
			return;
		}

		BigDecimal num1 = new BigDecimal(num[0]);
		BigDecimal num2 = new BigDecimal(num[1]);

		if ((num[1].charAt(0) == '-') && sign.equals("")) {
			BigDecimal answer = num1.add(num2);
			tbxResult.setText(answer.toString());
			return;
		}
		if (sign.equals("")) {
			sign = "+";
		}

		switch (sign) {
		case "+": result = num1.add(num2); break;
		case "-": result = num1.subtract(num2); break;
		case "*": result = num1.multiply(num2); break;
		case "/": result = num1.divide(num2, 10, BigDecimal.ROUND_DOWN); break;
		default: System.out.println("ERROR");break;
		}
		double answer = result.doubleValue();
		tbxResult.setText(getCleanNum(answer));
		return;
	}
	

	/**
	 * Create the frame.
	 */
	public MainFrame() {
		setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		setBounds(100, 100, 456, 261);
		contentPane = new JPanel();
		contentPane.setBorder(new EmptyBorder(5, 5, 5, 5));
		setContentPane(contentPane);
		contentPane.setLayout(null);

		tbxResult.setHorizontalAlignment(SwingConstants.RIGHT);
		tbxResult.setBounds(12, 23, 418, 21);
		contentPane.add(tbxResult);
		tbxResult.setColumns(10);
		
		btnBackSpace.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				int fullLength = tbxResult.getText().length();
				String answer = tbxResult.getText().substring(0, fullLength - 1);
				tbxResult.setText(answer);
			}
		});
		btnBackSpace.setBounds(86, 54, 103, 23);
		contentPane.add(btnBackSpace);
		
		btnCE.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				tbxResult.setText(getFront());
			}
		});
		btnCE.setBounds(207, 54, 103, 23);
		contentPane.add(btnCE);
		
		btnC.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				tbxResult.setText("");
			}
		});
		btnC.setBounds(327, 54, 103, 23);
		contentPane.add(btnC);
		
		btnChangeSign.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				int fullLength = getFront().length();
				String lastNumWithSign = tbxResult.getText().replaceAll(".*?([-\\d.]+)$", "$1");
				String answer = "";

				if (lastNumWithSign.charAt(0) == '-') {
					answer = getFront().substring(0, fullLength - 1) + getLastNum();
				} else {
					answer = getFront() + "-" + getLastNum();
				}
				tbxResult.setText(answer);
			}
		});
		btnChangeSign.setBounds(154, 186, 60, 23);
		contentPane.add(btnChangeSign);
		
		btnSqrt.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				double lastNum = Double.parseDouble(getLastNum());
				double sqrt = Math.sqrt(lastNum);
				String answer = getFront() + getCleanNum(sqrt);
				tbxResult.setText(answer);
			}
		});
		btnSqrt.setBounds(370, 87, 60, 23);
		contentPane.add(btnSqrt);
		
		btnPercent.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				double percent = Double.parseDouble(getLastNum()) * 0.01;
				int fullLength = getFront().length();
				String front = getFront().substring(0, fullLength - 1);

				if (getFront().substring(fullLength - 1, fullLength).equals("*")) {
					String reAnswer = getFront() + getCleanNum(percent * Double.parseDouble(front));
					tbxResult.setText(reAnswer);
					return;
				}

				double much = Double.parseDouble(front) * percent;
				String answer = getFront() + getCleanNum(much);
				tbxResult.setText(answer);
			}
		});
		btnPercent.setBounds(370, 120, 60, 23);
		contentPane.add(btnPercent);
		
		btnFractions.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				double fractions = 1 / Double.parseDouble(getLastNum());
				String answer = getFront() + getCleanNum(fractions);
				tbxResult.setText(answer);
			}
		});
		btnFractions.setBounds(370, 153, 60, 23);
		contentPane.add(btnFractions);
		
		btnMC.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				memory = 0;
			}
		});
		btnMC.setBounds(12, 86, 60, 23);
		contentPane.add(btnMC);
		
		btnMR.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				String answer = memory == 0 ? "" : getCleanNum(memory);
				enterKey(answer);
			}
		});
		btnMR.setBounds(12, 119, 60, 23);
		contentPane.add(btnMR);
		
		btnMS.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				memory = Double.parseDouble(getLastNum());
			}
		});
		btnMS.setBounds(12, 152, 60, 23);
		contentPane.add(btnMS);
		
		btnMplus.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				memory += Double.parseDouble(getLastNum());
			}
		});
		btnMplus.setBounds(12, 185, 60, 23);
		contentPane.add(btnMplus);
		
		btnReturn.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				calc();
			}
		});
		btnReturn.setBounds(370, 186, 60, 23);
		contentPane.add(btnReturn);
		
		btnDot.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				enterKey(".");
			}
		});
		btnDot.setBounds(226, 186, 60, 23);
		contentPane.add(btnDot);
		
		btnDivide.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				calc();
				enterKey("/");
			}
		});
		btnDivide.setBounds(298, 87, 60, 23);
		contentPane.add(btnDivide);
		
		btnMultiPlus.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				calc();
				enterKey("*");
			}
		});
		btnMultiPlus.setBounds(298, 120, 60, 23);
		contentPane.add(btnMultiPlus);
		
		btnMinus.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				calc();
				enterKey("-");
			}
		});
		btnMinus.setBounds(298, 153, 60, 23);
		contentPane.add(btnMinus);
		
		btnPlus.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				calc();
				enterKey("+");
			}
		});
		btnPlus.setBounds(298, 186, 60, 23);
		contentPane.add(btnPlus);
		
		btnZero.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				enterKey("0");
			}
		});
		btnZero.setBounds(86, 186, 60, 23);
		contentPane.add(btnZero);
		
		btnOne.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				enterKey("1");
			}
		});
		btnOne.setBounds(86, 153, 60, 23);
		contentPane.add(btnOne);

		btnTwo.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				enterKey("2");
			}
		});
		btnTwo.setBounds(154, 153, 60, 23);
		contentPane.add(btnTwo);

		btnThree.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				enterKey("3");
			}
		});
		btnThree.setBounds(226, 153, 60, 23);
		contentPane.add(btnThree);

		btnFour.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				enterKey("4");
			}
		});
		btnFour.setBounds(86, 120, 60, 23);
		contentPane.add(btnFour);

		btnFive.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				enterKey("5");
			}
		});
		btnFive.setBounds(155, 120, 60, 23);
		contentPane.add(btnFive);

		btnSix.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				enterKey("6");
			}
		});
		btnSix.setBounds(226, 120, 60, 23);
		contentPane.add(btnSix);

		btnSeven.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				enterKey("7");
			}
		});
		btnSeven.setBounds(86, 87, 60, 23);
		contentPane.add(btnSeven);

		btnEight.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				enterKey("8");
			}
		});
		btnEight.setBounds(155, 87, 60, 23);
		contentPane.add(btnEight);

		btnNine.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				enterKey("9");
			}
		});
		btnNine.setBounds(226, 87, 60, 23);
		contentPane.add(btnNine);

	}
}
