import javax.swing.JOptionPane;
import javax.swing.ButtonGroup;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.awt.event.KeyEvent;
import java.awt.event.KeyAdapter;

public class MainFrame extends javax.swing.JFrame {
    
    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(MainFrame.class.getName());

    public MainFrame() {
        initComponents();
        setupRadioButtons();
        setupKeyboardInput();
        refreshBaseButtons();
    }

    
    private final DecimalFormat fmt = new DecimalFormat("0.###############");
    private double memory = 0.0;
    private boolean fresh = true;
    private boolean expMode = false;
    private final List<Double> stats = new ArrayList<>();

    
    private void setupRadioButtons() {
        ButtonGroup baseGroup = new ButtonGroup();
        baseGroup.add(rbtHex);
        baseGroup.add(rbtDec);
        baseGroup.add(rbtOct);
        baseGroup.add(rbtBin);
        
        ButtonGroup angleGroup = new ButtonGroup();
        angleGroup.add(rbtDegrees);
        angleGroup.add(rbtRadians);
        angleGroup.add(rbtGrads);
        
        
        rbtHex.addActionListener(e -> refreshBaseButtons());
        rbtDec.addActionListener(e -> refreshBaseButtons());
        rbtOct.addActionListener(e -> refreshBaseButtons());
        rbtBin.addActionListener(e -> refreshBaseButtons());
    }

    
    private void setupKeyboardInput() {
        txtInput.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                int key = e.getKeyCode();
                if (key == KeyEvent.VK_ENTER) {
                    btnEqActionPerformed(null);
                } else if (key == KeyEvent.VK_ESCAPE) {
                    btnCActionPerformed(null);
                } else if (key == KeyEvent.VK_BACK_SPACE) {
                    btnBackspaceActionPerformed(null);
                    e.consume();
                }
            }
        });
    }

    
    private String getText() {
        return txtInput.getText().trim();
    }

    private void setText(String s) {
        txtInput.setText(s);
        txtInput.requestFocusInWindow(); 
    }

    private void append(String s) {
        if (fresh) {
            txtInput.setText(s.trim()); 
            fresh = false;
        } else {
            String current = getText();
            txtInput.setText(current + s); 
        }
        txtInput.requestFocusInWindow();
    }

    private void appendDigit(String d) {
        String t = getText();
        if (fresh || "0.".equals(t) || "0".equals(t)) {
            setText(d);  
            fresh = false;
        } else {
            append(d);  
        }
    }

    private void appendOp(String op) {
        String t = getText();
        if (t.isEmpty()) return;  
        if (t.endsWith(" ") || t.endsWith("(")) return;  
        append(" " + op.trim() + " ");  
        fresh = false;
    }

    
    private double parseLastValue() throws Exception {
        String t = getText();
        if (t.isEmpty() || t.trim().isEmpty()) {
            throw new Exception("입력값이 없습니다.");
        }
        
        String[] tokens = t.split("\\s+");  
        String lastToken = tokens[tokens.length - 1].trim();  
        
        if (lastToken.isEmpty()) {
            throw new Exception("유효한 숫자가 없습니다.");
        }
        
        if (lastToken.equalsIgnoreCase("pi")) {
            return Math.PI;     
        }
        
        
        if (isHex()) {
            return (double) Long.parseLong(lastToken, 16);  
        } else if (isOct()) {
            return (double) Long.parseLong(lastToken, 8);   
        } else if (isBin()) {
            return (double) Long.parseLong(lastToken, 2);   
        }
        
        return Double.parseDouble(lastToken);  
    }

    
    private void applyUnaryOperator(java.util.function.Function<Double, Double> func) {
        try {
            double v = parseLastValue();  
            double result = func.apply(v);
            updateDisplayFormat(result);
        } catch (Exception ex) {
            showErr(ex);
            setText("Error");
            fresh = true;
        }
    }

    
    private void backspace() {
        String t = getText();
        if (t == null || t.isEmpty() || t.equals("0.")) {
            setText("0.");
            fresh = true;
            return;
        }
        
        if (t.length() > 0) {
            setText(t.substring(0, t.length() - 1));
        }
        
        if (getText().trim().isEmpty()) {
            setText("0.");
            fresh = true;
        }
    }

    
    private void showErr(Exception ex) {
        logger.log(Level.WARNING, "계산 오류: " + ex.getMessage());
        JOptionPane.showMessageDialog(this, ex.getMessage(), "오류", JOptionPane.ERROR_MESSAGE);
    }

    
    private boolean isHex() { return rbtHex.isSelected(); }
    private boolean isDec() { return rbtDec.isSelected(); }
    private boolean isOct() { return rbtOct.isSelected(); }
    private boolean isBin() { return rbtBin.isSelected(); }

    
    private void refreshBaseButtons() {
        boolean hex = isHex();
        boolean oct = isOct();
        boolean bin = isBin();
        boolean dec = isDec();

        btnA.setEnabled(hex);
        btnB.setEnabled(hex);
        btnC_hex.setEnabled(hex);
        btnD.setEnabled(hex);
        btnE.setEnabled(hex);
        btnF.setEnabled(hex);

        btn8.setEnabled(!(oct || bin));
        btn9.setEnabled(!(oct || bin));

        btn2.setEnabled(!bin);
        btn3.setEnabled(!bin);
        btn4.setEnabled(!bin);
        btn5.setEnabled(!bin);
        btn6.setEnabled(!bin);
        btn7.setEnabled(!bin);

        btnDot.setEnabled(dec);
        
        
        boolean enableSci = dec;
        btnSin.setEnabled(enableSci);
        btnCos.setEnabled(enableSci);
        btnTan.setEnabled(enableSci);
        btnLn.setEnabled(enableSci);
        btnLog.setEnabled(enableSci);
        btnExp.setEnabled(enableSci);
        btnPi.setEnabled(enableSci);
    }

    
    private void updateDisplayFormat(double v) {
        if (Double.isNaN(v) || Double.isInfinite(v)) {
            setText("Error");
            fresh = true;
        } else {
            if (isHex()) {
                setText(Long.toHexString((long)v).toUpperCase());
            } else if (isOct()) {
                setText(Long.toOctalString((long)v));
            } else if (isBin()) {
                setText(Long.toBinaryString((long)v));
            } else {
                setText(expMode ? String.format("%1.10E", v) : fmt.format(v));
            }
            fresh = true;
        }
    }

    
    private double toRadians(double value) {
        if (rbtDegrees.isSelected()) {
            return Math.toRadians(value);
        } else if (rbtGrads.isSelected()) {
            return value * Math.PI / 200.0;
        }
        return value;
    }

    
    private double evaluate(String expr) throws Exception {
        expr = expr.replaceAll("\\s+", "");
        if (expr.isEmpty()) return 0.0;
        
        expr = expr.replaceAll("pi", String.valueOf(Math.PI));
        
        
        while (expr.contains("(")) {
            int end = expr.indexOf(")");
            if (end == -1) throw new Exception("괄호가 맞지 않습니다.");
            int start = expr.lastIndexOf("(", end);
            String sub = expr.substring(start + 1, end);
            double result = evaluateSimple(sub);
            expr = expr.substring(0, start) + result + expr.substring(end + 1);
        }
        
        return evaluateSimple(expr);
    }

    private double evaluateSimple(String expr) throws Exception {
        List<Double> numbers = new ArrayList<>();
        List<Character> ops = new ArrayList<>();
        
        StringBuilder num = new StringBuilder();
        for (int i = 0; i < expr.length(); i++) {
            char c = expr.charAt(i);
            
            if (Character.isDigit(c) || c == '.') {
                num.append(c);
            } else if (c == '+' || c == '-' || c == '*' || c == '/' || c == '^' || c == '%') {
                if (num.length() > 0) {
                    numbers.add(Double.parseDouble(num.toString()));
                    num.setLength(0);
                } else if (c == '-' && i == 0) {
                    num.append(c);
                    continue;
                }
                ops.add(c);
            }
        }
        if (num.length() > 0) {
            numbers.add(Double.parseDouble(num.toString()));
        }
        
        if (numbers.isEmpty()) return 0.0;
        
        
        for (int priority = 0; priority < 2; priority++) {
            for (int i = 0; i < ops.size(); i++) {
                char op = ops.get(i);
                boolean process = false;
                
                if (priority == 0 && (op == '^' || op == '%')) process = true;
                if (priority == 1 && (op == '*' || op == '/')) process = true;
                
                if (process) {
                    double a = numbers.get(i);
                    double b = numbers.get(i + 1);
                    double result = 0;
                    
                    switch (op) {
                        case '^': result = Math.pow(a, b); break;
                        case '%': result = a % b; break;
                        case '*': result = a * b; break;
                        case '/': 
                            if (b == 0) throw new Exception("0으로 나눌 수 없습니다.");
                            result = a / b; 
                            break;
                    }
                    
                    numbers.set(i, result);
                    numbers.remove(i + 1);
                    ops.remove(i);
                    i--;
                }
            }
        }
        
        
        double result = numbers.get(0);
        for (int i = 0; i < ops.size(); i++) {
            char op = ops.get(i);
            double b = numbers.get(i + 1);
            
            if (op == '+') result += b;
            else if (op == '-') result -= b;
        }
        
        return result;
    }

    
    private double factorial(double n) throws Exception {
        if (n < 0 || n != (long)n) {
            throw new Exception("팩토리얼은 음이 아닌 정수만 가능합니다.");
        }
        if (n > 170) {
            throw new Exception("팩토리얼 값이 너무 큽니다.");
        }
        if (n == 0) return 1;
        long result = 1;
        for (long i = 1; i <= n; i++) result *= i;
        return result;
    }

    
    private String toDmsString(double deg) {
        int d = (int)Math.floor(deg);
        double mfull = (deg - d) * 60.0;
        int m = (int)Math.floor(mfull);
        double s = (mfull - m) * 60.0;
        return d + "° " + m + "′ " + new DecimalFormat("0.####").format(s) + "″";
    }

    
    private void addToStats() {
        try {
            double val = parseLastValue();
            stats.add(val);
            JOptionPane.showMessageDialog(this, "통계에 추가됨: " + val, "Dat", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception ex) {
            showErr(ex);
        }
    }

    private void showAverage() {
        if (stats.isEmpty()) {
            JOptionPane.showMessageDialog(this, "통계 데이터가 없습니다.", "Ave", JOptionPane.WARNING_MESSAGE);
            return;
        }
        double sum = 0;
        for (double v : stats) sum += v;
        double avg = sum / stats.size();
        updateDisplayFormat(avg);
    }

    private void showSum() {
        if (stats.isEmpty()) {
            JOptionPane.showMessageDialog(this, "통계 데이터가 없습니다.", "Sum", JOptionPane.WARNING_MESSAGE);
            return;
        }
        double sum = 0;
        for (double v : stats) sum += v;
        updateDisplayFormat(sum);
    }

    private void showStdDev() {
        if (stats.size() < 2) {
            JOptionPane.showMessageDialog(this, "표준편차 계산에는 최소 2개의 데이터가 필요합니다.", "S", JOptionPane.WARNING_MESSAGE);
            return;
        }
        double sum = 0;
        for (double v : stats) sum += v;
        double avg = sum / stats.size();
        
        double variance = 0;
        for (double v : stats) {
            variance += Math.pow(v - avg, 2);
        }
        variance /= (stats.size() - 1);
        
        updateDisplayFormat(Math.sqrt(variance));
    }

    private void clearStats() {
        stats.clear();
        JOptionPane.showMessageDialog(this, "통계 데이터가 초기화되었습니다.", "Sta", JOptionPane.INFORMATION_MESSAGE);
    }
    
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        btnAve = new javax.swing.JButton();
        btnSum = new javax.swing.JButton();
        btnMPlus = new javax.swing.JButton();
        btnPi = new javax.swing.JButton();
        btn7 = new javax.swing.JButton();
        btn4 = new javax.swing.JButton();
        btn1 = new javax.swing.JButton();
        btn0 = new javax.swing.JButton();
        btnA = new javax.swing.JButton();
        btnS = new javax.swing.JButton();
        btn8 = new javax.swing.JButton();
        btnDat = new javax.swing.JButton();
        btn9 = new javax.swing.JButton();
        btnFE = new javax.swing.JButton();
        btnDiv = new javax.swing.JButton();
        btnDms = new javax.swing.JButton();
        btnSin = new javax.swing.JButton();
        btnCos = new javax.swing.JButton();
        btnTan = new javax.swing.JButton();
        btnOpen = new javax.swing.JButton();
        btnExp = new javax.swing.JButton();
        btnPow = new javax.swing.JButton();
        btnMod = new javax.swing.JButton();
        btnAnd = new javax.swing.JButton();
        btn5 = new javax.swing.JButton();
        btn6 = new javax.swing.JButton();
        btnMul = new javax.swing.JButton();
        btnOr = new javax.swing.JButton();
        btnXor = new javax.swing.JButton();
        btn2 = new javax.swing.JButton();
        btn3 = new javax.swing.JButton();
        btnMinus = new javax.swing.JButton();
        btnLsh = new javax.swing.JButton();
        btnNot = new javax.swing.JButton();
        btnEq = new javax.swing.JButton();
        btnDot = new javax.swing.JButton();
        btnInt = new javax.swing.JButton();
        btnPlus = new javax.swing.JButton();
        btnPlusMinus = new javax.swing.JButton();
        btnD = new javax.swing.JButton();
        btnC_hex = new javax.swing.JButton();
        btnF = new javax.swing.JButton();
        txtInput = new javax.swing.JTextField();
        rbtHex = new javax.swing.JRadioButton();
        rbtDec = new javax.swing.JRadioButton();
        rbtOct = new javax.swing.JRadioButton();
        rbtBin = new javax.swing.JRadioButton();
        rbtDegrees = new javax.swing.JRadioButton();
        btnB = new javax.swing.JButton();
        btnE = new javax.swing.JButton();
        btnPow3 = new javax.swing.JButton();
        btnPow2 = new javax.swing.JButton();
        btnClose = new javax.swing.JButton();
        btnLn = new javax.swing.JButton();
        btnLog = new javax.swing.JButton();
        btnFact = new javax.swing.JButton();
        btnInv = new javax.swing.JButton();
        rbtRadians = new javax.swing.JRadioButton();
        btnMC = new javax.swing.JButton();
        rbtGrads = new javax.swing.JRadioButton();
        btnMR = new javax.swing.JButton();
        chkInv = new javax.swing.JCheckBox();
        btnMS = new javax.swing.JButton();
        chkHyp = new javax.swing.JCheckBox();
        btnBackspace = new javax.swing.JButton();
        btnCE = new javax.swing.JButton();
        btnC = new javax.swing.JButton();
        btnSta = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        btnAve.setText("Ave");
        btnAve.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnAveActionPerformed(evt);
            }
        });

        btnSum.setText("Sum");
        btnSum.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnSumActionPerformed(evt);
            }
        });

        btnMPlus.setText("M+");
        btnMPlus.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnMPlusActionPerformed(evt);
            }
        });

        btnPi.setText("pi");
        btnPi.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnPiActionPerformed(evt);
            }
        });

        btn7.setText("7");
        btn7.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn7ActionPerformed(evt);
            }
        });

        btn4.setText("4");
        btn4.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn4ActionPerformed(evt);
            }
        });

        btn1.setText("1");
        btn1.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn1ActionPerformed(evt);
            }
        });

        btn0.setText("0");
        btn0.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn0ActionPerformed(evt);
            }
        });

        btnA.setText("A");
        btnA.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnAActionPerformed(evt);
            }
        });

        btnS.setText("s");
        btnS.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnSActionPerformed(evt);
            }
        });

        btn8.setText("8");
        btn8.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn8ActionPerformed(evt);
            }
        });

        btnDat.setText("Dat");
        btnDat.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnDatActionPerformed(evt);
            }
        });

        btn9.setText("9");
        btn9.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn9ActionPerformed(evt);
            }
        });

        btnFE.setText("F-E");
        btnFE.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnFEActionPerformed(evt);
            }
        });

        btnDiv.setText("/");
        btnDiv.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnDivActionPerformed(evt);
            }
        });

        btnDms.setText("dms");
        btnDms.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnDmsActionPerformed(evt);
            }
        });

        btnSin.setText("sin");
        btnSin.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnSinActionPerformed(evt);
            }
        });

        btnCos.setText("cos");
        btnCos.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnCosActionPerformed(evt);
            }
        });

        btnTan.setText("tan");
        btnTan.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnTanActionPerformed(evt);
            }
        });

        btnOpen.setText("(");
        btnOpen.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnOpenActionPerformed(evt);
            }
        });

        btnExp.setText("Exp");
        btnExp.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnExpActionPerformed(evt);
            }
        });

        btnPow.setText("x^y");
        btnPow.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnPowActionPerformed(evt);
            }
        });

        btnMod.setText("Mod");
        btnMod.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnModActionPerformed(evt);
            }
        });

        btnAnd.setText("And");
        btnAnd.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnAndActionPerformed(evt);
            }
        });

        btn5.setText("5");
        btn5.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn5ActionPerformed(evt);
            }
        });

        btn6.setText("6");
        btn6.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn6ActionPerformed(evt);
            }
        });

        btnMul.setText("*");
        btnMul.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnMulActionPerformed(evt);
            }
        });

        btnOr.setText("Or");
        btnOr.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnOrActionPerformed(evt);
            }
        });

        btnXor.setText("Xor");
        btnXor.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnXorActionPerformed(evt);
            }
        });

        btn2.setText("2");
        btn2.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn2ActionPerformed(evt);
            }
        });

        btn3.setText("3");
        btn3.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn3ActionPerformed(evt);
            }
        });

        btnMinus.setText("-");
        btnMinus.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnMinusActionPerformed(evt);
            }
        });

        btnLsh.setText("Lsh");
        btnLsh.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnLshActionPerformed(evt);
            }
        });

        btnNot.setText("Not");
        btnNot.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnNotActionPerformed(evt);
            }
        });

        btnEq.setText("=");
        btnEq.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnEqActionPerformed(evt);
            }
        });

        btnDot.setText(".");
        btnDot.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnDotActionPerformed(evt);
            }
        });

        btnInt.setText("Int");
        btnInt.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnIntActionPerformed(evt);
            }
        });

        btnPlus.setText("+");
        btnPlus.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnPlusActionPerformed(evt);
            }
        });

        btnPlusMinus.setText("+/-");
        btnPlusMinus.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnPlusMinusActionPerformed(evt);
            }
        });

        btnD.setText("D");
        btnD.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnDActionPerformed(evt);
            }
        });

        btnC_hex.setText("C");
        btnC_hex.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnC_hexActionPerformed(evt);
            }
        });

        btnF.setText("F");
        btnF.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnFActionPerformed(evt);
            }
        });

        txtInput.setEditable(false);
        txtInput.setFont(new java.awt.Font("맑은 고딕", 0, 20)); // NOI18N
        txtInput.setHorizontalAlignment(javax.swing.JTextField.RIGHT);
        txtInput.setText("0.");

        rbtHex.setText("Hex");

        rbtDec.setSelected(true);
        rbtDec.setText("Dec");

        rbtOct.setText("Oct");

        rbtBin.setText("Bin");

        rbtDegrees.setSelected(true);
        rbtDegrees.setText("Degrees");

        btnB.setText("B");
        btnB.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnBActionPerformed(evt);
            }
        });

        btnE.setText("E");
        btnE.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnEActionPerformed(evt);
            }
        });

        btnPow3.setText("x^3");
        btnPow3.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnPow3ActionPerformed(evt);
            }
        });

        btnPow2.setText("x^2");
        btnPow2.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnPow2ActionPerformed(evt);
            }
        });

        btnClose.setText(")");
        btnClose.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnCloseActionPerformed(evt);
            }
        });

        btnLn.setText("In");
        btnLn.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnLnActionPerformed(evt);
            }
        });

        btnLog.setText("log");
        btnLog.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnLogActionPerformed(evt);
            }
        });

        btnFact.setText("n!");
        btnFact.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnFactActionPerformed(evt);
            }
        });

        btnInv.setText("1/x");
        btnInv.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnInvActionPerformed(evt);
            }
        });

        rbtRadians.setText("Radians");

        btnMC.setText("MC");
        btnMC.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnMCActionPerformed(evt);
            }
        });

        rbtGrads.setText("Grads");

        btnMR.setText("MR");
        btnMR.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnMRActionPerformed(evt);
            }
        });

        chkInv.setText("inv");

        btnMS.setText("MS");
        btnMS.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnMSActionPerformed(evt);
            }
        });

        chkHyp.setText("hyp");

        btnBackspace.setText("Backspace");
        btnBackspace.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnBackspaceActionPerformed(evt);
            }
        });

        btnCE.setText("CE");
        btnCE.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnCEActionPerformed(evt);
            }
        });

        btnC.setText("C");
        btnC.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnCActionPerformed(evt);
            }
        });

        btnSta.setText("Sta");
        btnSta.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnStaActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(21, 21, 21)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(btnDat, javax.swing.GroupLayout.PREFERRED_SIZE, 55, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(btnTan, javax.swing.GroupLayout.PREFERRED_SIZE, 53, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btnPow2, javax.swing.GroupLayout.PREFERRED_SIZE, 53, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btnInv, javax.swing.GroupLayout.PREFERRED_SIZE, 53, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(btnPi, javax.swing.GroupLayout.PREFERRED_SIZE, 53, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(btnA, javax.swing.GroupLayout.PREFERRED_SIZE, 53, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btnB, javax.swing.GroupLayout.PREFERRED_SIZE, 53, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btnC_hex, javax.swing.GroupLayout.PREFERRED_SIZE, 53, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btnD, javax.swing.GroupLayout.PREFERRED_SIZE, 53, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btnE, javax.swing.GroupLayout.PREFERRED_SIZE, 59, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btnF, javax.swing.GroupLayout.PREFERRED_SIZE, 1, Short.MAX_VALUE))
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(btnS, javax.swing.GroupLayout.PREFERRED_SIZE, 55, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(btnCos, javax.swing.GroupLayout.PREFERRED_SIZE, 53, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btnPow3, javax.swing.GroupLayout.PREFERRED_SIZE, 53, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btnFact, javax.swing.GroupLayout.PREFERRED_SIZE, 53, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(btnMPlus, javax.swing.GroupLayout.PREFERRED_SIZE, 53, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(btn0, javax.swing.GroupLayout.PREFERRED_SIZE, 53, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btnPlusMinus, javax.swing.GroupLayout.PREFERRED_SIZE, 53, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btnDot, javax.swing.GroupLayout.PREFERRED_SIZE, 53, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btnPlus, javax.swing.GroupLayout.PREFERRED_SIZE, 53, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btnEq, javax.swing.GroupLayout.PREFERRED_SIZE, 59, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btnInt, javax.swing.GroupLayout.PREFERRED_SIZE, 1, Short.MAX_VALUE))
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(btnSum, javax.swing.GroupLayout.PREFERRED_SIZE, 55, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(btnSin, javax.swing.GroupLayout.PREFERRED_SIZE, 53, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btnPow, javax.swing.GroupLayout.PREFERRED_SIZE, 53, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btnLog, javax.swing.GroupLayout.PREFERRED_SIZE, 53, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(btnMS, javax.swing.GroupLayout.PREFERRED_SIZE, 53, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(btn1, javax.swing.GroupLayout.PREFERRED_SIZE, 53, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btn2, javax.swing.GroupLayout.PREFERRED_SIZE, 53, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btn3, javax.swing.GroupLayout.PREFERRED_SIZE, 53, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btnMinus, javax.swing.GroupLayout.PREFERRED_SIZE, 53, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btnLsh, javax.swing.GroupLayout.PREFERRED_SIZE, 59, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btnNot, javax.swing.GroupLayout.PREFERRED_SIZE, 1, Short.MAX_VALUE))
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(btnAve, javax.swing.GroupLayout.PREFERRED_SIZE, 55, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(btnDms, javax.swing.GroupLayout.PREFERRED_SIZE, 53, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btnExp, javax.swing.GroupLayout.PREFERRED_SIZE, 53, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btnLn, javax.swing.GroupLayout.PREFERRED_SIZE, 53, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(btnMR, javax.swing.GroupLayout.PREFERRED_SIZE, 53, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(btn4, javax.swing.GroupLayout.PREFERRED_SIZE, 53, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btn5, javax.swing.GroupLayout.PREFERRED_SIZE, 53, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btn6, javax.swing.GroupLayout.PREFERRED_SIZE, 53, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btnMul, javax.swing.GroupLayout.PREFERRED_SIZE, 53, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btnOr, javax.swing.GroupLayout.PREFERRED_SIZE, 59, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btnXor, javax.swing.GroupLayout.PREFERRED_SIZE, 1, Short.MAX_VALUE))
                    .addComponent(txtInput)
                    .addGroup(layout.createSequentialGroup()
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                            .addGroup(layout.createSequentialGroup()
                                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(rbtHex)
                                    .addComponent(chkInv))
                                .addGap(68, 68, 68)
                                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addGroup(layout.createSequentialGroup()
                                        .addComponent(chkHyp)
                                        .addGap(175, 175, 175)
                                        .addComponent(btnBackspace, javax.swing.GroupLayout.PREFERRED_SIZE, 97, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                                        .addGap(0, 0, Short.MAX_VALUE)
                                        .addComponent(rbtOct)
                                        .addGap(34, 34, 34)
                                        .addComponent(rbtBin)
                                        .addGap(36, 36, 36)
                                        .addComponent(rbtDegrees)
                                        .addGap(62, 62, 62)))
                                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addGroup(layout.createSequentialGroup()
                                        .addComponent(rbtRadians)
                                        .addGap(46, 46, 46))
                                    .addComponent(btnCE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)))
                            .addGroup(layout.createSequentialGroup()
                                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                                    .addGroup(layout.createSequentialGroup()
                                        .addComponent(rbtDec)
                                        .addGap(60, 60, 60))
                                    .addGroup(layout.createSequentialGroup()
                                        .addComponent(btnSta, javax.swing.GroupLayout.PREFERRED_SIZE, 55, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                        .addComponent(btnFE, javax.swing.GroupLayout.PREFERRED_SIZE, 53, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                        .addComponent(btnOpen, javax.swing.GroupLayout.PREFERRED_SIZE, 53, javax.swing.GroupLayout.PREFERRED_SIZE)))
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(btnClose, javax.swing.GroupLayout.PREFERRED_SIZE, 53, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                .addComponent(btnMC, javax.swing.GroupLayout.PREFERRED_SIZE, 53, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                .addComponent(btn7, javax.swing.GroupLayout.PREFERRED_SIZE, 53, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(btn8, javax.swing.GroupLayout.PREFERRED_SIZE, 53, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(btn9, javax.swing.GroupLayout.PREFERRED_SIZE, 53, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(btnDiv, javax.swing.GroupLayout.PREFERRED_SIZE, 53, javax.swing.GroupLayout.PREFERRED_SIZE)))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                            .addGroup(layout.createSequentialGroup()
                                .addComponent(btnMod, javax.swing.GroupLayout.PREFERRED_SIZE, 58, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(btnAnd, javax.swing.GroupLayout.PREFERRED_SIZE, 58, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                .addComponent(rbtGrads)
                                .addComponent(btnC, javax.swing.GroupLayout.PREFERRED_SIZE, 113, javax.swing.GroupLayout.PREFERRED_SIZE)))))
                .addContainerGap(20, Short.MAX_VALUE))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(21, 21, 21)
                .addComponent(txtInput, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(rbtHex)
                    .addComponent(rbtDec)
                    .addComponent(rbtOct)
                    .addComponent(rbtBin)
                    .addComponent(rbtDegrees)
                    .addComponent(rbtRadians)
                    .addComponent(rbtGrads))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(chkInv)
                    .addComponent(chkHyp)
                    .addComponent(btnBackspace)
                    .addComponent(btnC)
                    .addComponent(btnCE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnSta)
                    .addComponent(btnFE)
                    .addComponent(btnOpen)
                    .addComponent(btnClose)
                    .addComponent(btnMC)
                    .addComponent(btn7)
                    .addComponent(btn8)
                    .addComponent(btn9)
                    .addComponent(btnDiv)
                    .addComponent(btnMod)
                    .addComponent(btnAnd))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnAve)
                    .addComponent(btnDms)
                    .addComponent(btnExp)
                    .addComponent(btnLn)
                    .addComponent(btnMR)
                    .addComponent(btn4)
                    .addComponent(btn5)
                    .addComponent(btn6)
                    .addComponent(btnMul)
                    .addComponent(btnOr)
                    .addComponent(btnXor))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnSum)
                    .addComponent(btnSin)
                    .addComponent(btnPow)
                    .addComponent(btnLog)
                    .addComponent(btnMS)
                    .addComponent(btn1)
                    .addComponent(btn2)
                    .addComponent(btn3)
                    .addComponent(btnMinus)
                    .addComponent(btnLsh)
                    .addComponent(btnNot))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnS)
                    .addComponent(btnCos)
                    .addComponent(btnPow3)
                    .addComponent(btnFact)
                    .addComponent(btnMPlus)
                    .addComponent(btn0)
                    .addComponent(btnPlusMinus)
                    .addComponent(btnDot)
                    .addComponent(btnPlus)
                    .addComponent(btnEq)
                    .addComponent(btnInt))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnDat)
                    .addComponent(btnTan)
                    .addComponent(btnPow2)
                    .addComponent(btnInv)
                    .addComponent(btnPi)
                    .addComponent(btnA)
                    .addComponent(btnB)
                    .addComponent(btnC_hex)
                    .addComponent(btnD)
                    .addComponent(btnE)
                    .addComponent(btnF))
                .addContainerGap(18, Short.MAX_VALUE))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    
    
    private void btn0ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn0ActionPerformed
        appendDigit("0");
    }//GEN-LAST:event_btn0ActionPerformed

    private void btn1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn1ActionPerformed
        appendDigit("1");
    }//GEN-LAST:event_btn1ActionPerformed

    private void btn2ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn2ActionPerformed
        appendDigit("2");
    }//GEN-LAST:event_btn2ActionPerformed

    private void btn3ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn3ActionPerformed
        appendDigit("3");
    }//GEN-LAST:event_btn3ActionPerformed

    private void btn4ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn4ActionPerformed
        appendDigit("4");
    }//GEN-LAST:event_btn4ActionPerformed

    private void btn5ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn5ActionPerformed
        appendDigit("5"); 
    }//GEN-LAST:event_btn5ActionPerformed

    private void btn6ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn6ActionPerformed
        appendDigit("6");
    }//GEN-LAST:event_btn6ActionPerformed

    private void btn7ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn7ActionPerformed
        appendDigit("7");
    }//GEN-LAST:event_btn7ActionPerformed

    private void btn8ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn8ActionPerformed
        appendDigit("8");
    }//GEN-LAST:event_btn8ActionPerformed

    private void btn9ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn9ActionPerformed
        appendDigit("9");
    }//GEN-LAST:event_btn9ActionPerformed

    
    
    private void btnAActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnAActionPerformed
        appendDigit("A");
    }//GEN-LAST:event_btnAActionPerformed

    private void btnBActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnBActionPerformed
        appendDigit("B");
    }//GEN-LAST:event_btnBActionPerformed

    private void btnC_hexActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnC_hexActionPerformed
        appendDigit("C");
    }//GEN-LAST:event_btnC_hexActionPerformed

    private void btnDActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnDActionPerformed
        appendDigit("D");
    }//GEN-LAST:event_btnDActionPerformed

    private void btnEActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnEActionPerformed
        appendDigit("E");
    }//GEN-LAST:event_btnEActionPerformed

    private void btnFActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnFActionPerformed
        appendDigit("F");
    }//GEN-LAST:event_btnFActionPerformed

    
    
    private void btnDotActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnDotActionPerformed
        append(".");
    }//GEN-LAST:event_btnDotActionPerformed

    
    
    private void btnPlusActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnPlusActionPerformed
        appendOp("+");
    }//GEN-LAST:event_btnPlusActionPerformed

    private void btnMinusActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnMinusActionPerformed
        appendOp("-");
    }//GEN-LAST:event_btnMinusActionPerformed

    private void btnMulActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnMulActionPerformed
        appendOp("*");
    }//GEN-LAST:event_btnMulActionPerformed

    private void btnDivActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnDivActionPerformed
        appendOp("/");
    }//GEN-LAST:event_btnDivActionPerformed

    private void btnModActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnModActionPerformed
        appendOp("%");
    }//GEN-LAST:event_btnModActionPerformed

    private void btnPowActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnPowActionPerformed
        appendOp("^");
    }//GEN-LAST:event_btnPowActionPerformed

    
    
    private void btnOpenActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnOpenActionPerformed
        append("("); fresh = false;
    }//GEN-LAST:event_btnOpenActionPerformed

    private void btnCloseActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCloseActionPerformed
        append(")"); fresh = false;
    }//GEN-LAST:event_btnCloseActionPerformed

    
    
    private void btnEqActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnEqActionPerformed
        try {
            String expr = getText();
            double result = evaluate(expr);
            updateDisplayFormat(result);
        } catch (Exception ex) {
            showErr(ex);
            setText("Error");
            fresh = true;
        }
    }//GEN-LAST:event_btnEqActionPerformed

    
    
    private void btnCActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCActionPerformed
        setText("0.");
        fresh = true;
    }//GEN-LAST:event_btnCActionPerformed

    private void btnCEActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCEActionPerformed
        setText("0.");
        fresh = true;
    }//GEN-LAST:event_btnCEActionPerformed

    private void btnBackspaceActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnBackspaceActionPerformed
        backspace();
    }//GEN-LAST:event_btnBackspaceActionPerformed

    
    
    private void btnPlusMinusActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnPlusMinusActionPerformed
        applyUnaryOperator(v -> -v);
    }//GEN-LAST:event_btnPlusMinusActionPerformed

    
    
    private void btnSinActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSinActionPerformed
        applyUnaryOperator(v -> {
            if (chkInv.isSelected()) {
                return chkHyp.isSelected() ? Math.log(v + Math.sqrt(v*v + 1)) : Math.asin(v);
            }
            return chkHyp.isSelected() ? Math.sinh(toRadians(v)) : Math.sin(toRadians(v));
        });
    }//GEN-LAST:event_btnSinActionPerformed

    private void btnCosActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCosActionPerformed
        applyUnaryOperator(v -> {
            if (chkInv.isSelected()) {
                return chkHyp.isSelected() ? Math.log(v + Math.sqrt(v*v - 1)) : Math.acos(v);
            }
            return chkHyp.isSelected() ? Math.cosh(toRadians(v)) : Math.cos(toRadians(v));
        });
    }//GEN-LAST:event_btnCosActionPerformed

    private void btnTanActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnTanActionPerformed
        applyUnaryOperator(v -> {
            if (chkInv.isSelected()) {
                return chkHyp.isSelected() ? 0.5 * Math.log((1+v)/(1-v)) : Math.atan(v);
            }
            return chkHyp.isSelected() ? Math.tanh(toRadians(v)) : Math.tan(toRadians(v));
        });
    }//GEN-LAST:event_btnTanActionPerformed

    
    
    private void btnLnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnLnActionPerformed
        applyUnaryOperator(v -> {
            if (chkInv.isSelected()) return Math.exp(v);
            return Math.log(v);
        });
    }//GEN-LAST:event_btnLnActionPerformed

    private void btnLogActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnLogActionPerformed
        applyUnaryOperator(v -> {
            if (chkInv.isSelected()) return Math.pow(10, v);
            return Math.log10(v);
        });
    }//GEN-LAST:event_btnLogActionPerformed

    
    
    private void btnPow2ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnPow2ActionPerformed
        applyUnaryOperator(v -> {
            if (chkInv.isSelected()) return Math.sqrt(v);
            return v * v;
        });
    }//GEN-LAST:event_btnPow2ActionPerformed

    private void btnPow3ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnPow3ActionPerformed
        applyUnaryOperator(v -> {
            if (chkInv.isSelected()) return Math.cbrt(v);
            return v * v * v;
        });
    }//GEN-LAST:event_btnPow3ActionPerformed

    
    
    private void btnInvActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnInvActionPerformed
        applyUnaryOperator(v -> {
            if (v == 0) throw new ArithmeticException("0으로 나눌 수 없습니다.");
            return 1.0 / v;
        });
    }//GEN-LAST:event_btnInvActionPerformed

    
    
    private void btnFactActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnFactActionPerformed
        applyUnaryOperator(v -> {
            try {
                return factorial(v);
            } catch (Exception e) {
                throw new RuntimeException(e.getMessage());
            }
        });
    }//GEN-LAST:event_btnFactActionPerformed

    
    
    private void btnIntActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnIntActionPerformed
        applyUnaryOperator(v -> Math.floor(v));
    }//GEN-LAST:event_btnIntActionPerformed

    
    
    private void btnPiActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnPiActionPerformed
        if (fresh || getText().equals("0.")) {
            setText(fmt.format(Math.PI));
        } else {
            append(fmt.format(Math.PI));
        }
        fresh = false;
    }//GEN-LAST:event_btnPiActionPerformed

    
    
    private void btnFEActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnFEActionPerformed
        expMode = !expMode;
        try {
            double val = parseLastValue();
            updateDisplayFormat(val);
        } catch (Exception ex) {
        }
    }//GEN-LAST:event_btnFEActionPerformed

    
    
    private void btnExpActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnExpActionPerformed
        append("E");
        fresh = false;
    }//GEN-LAST:event_btnExpActionPerformed

    
    
    private void btnDmsActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnDmsActionPerformed
        try {
            double deg = parseLastValue();
            String dmsStr = toDmsString(deg);
            JOptionPane.showMessageDialog(this, dmsStr, "DMS 변환", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception ex) {
            showErr(ex);
        }
    }//GEN-LAST:event_btnDmsActionPerformed

    private void btnMCActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnMCActionPerformed
        memory = 0.0;
        JOptionPane.showMessageDialog(this, "메모리 초기화", "MC", JOptionPane.INFORMATION_MESSAGE);
    }//GEN-LAST:event_btnMCActionPerformed

    private void btnMRActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnMRActionPerformed
        updateDisplayFormat(memory);
    }//GEN-LAST:event_btnMRActionPerformed

    private void btnMSActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnMSActionPerformed
        try {
            memory = parseLastValue();
            JOptionPane.showMessageDialog(this, "메모리 저장: " + fmt.format(memory), "MS", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception ex) {
            showErr(ex);
        }
    }//GEN-LAST:event_btnMSActionPerformed

    private void btnMPlusActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnMPlusActionPerformed
        try {
            memory += parseLastValue();
            JOptionPane.showMessageDialog(this, "메모리 추가: " + fmt.format(memory), "M+", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception ex) {
            showErr(ex);
        }
    }//GEN-LAST:event_btnMPlusActionPerformed

    
    
    private void btnStaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnStaActionPerformed
        clearStats();
    }//GEN-LAST:event_btnStaActionPerformed

    private void btnDatActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnDatActionPerformed
        addToStats();
    }//GEN-LAST:event_btnDatActionPerformed

    private void btnAveActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnAveActionPerformed
        showAverage();
    }//GEN-LAST:event_btnAveActionPerformed

    private void btnSumActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSumActionPerformed
        showSum();
    }//GEN-LAST:event_btnSumActionPerformed

    private void btnSActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSActionPerformed
        showStdDev();
    }//GEN-LAST:event_btnSActionPerformed

    
    
    private void btnAndActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnAndActionPerformed
        try {
            String expr = getText();
            if (expr.isEmpty()) return;
            
            String[] parts = expr.split("\\s+");
            if (parts.length < 1) return;
            
            long a = (long) parseLastValue();
            append(" & ");
            fresh = false;
            
            
            JOptionPane.showMessageDialog(this, "다음 숫자 입력 후 = 버튼을 누르세요", "And", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception ex) {
            showErr(ex);
        }
    }//GEN-LAST:event_btnAndActionPerformed

    private void btnOrActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnOrActionPerformed
        try {
            long a = (long) parseLastValue();
            append(" | ");
            fresh = false;
            JOptionPane.showMessageDialog(this, "다음 숫자 입력 후 = 버튼을 누르세요", "Or", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception ex) {
            showErr(ex);
        }
    }//GEN-LAST:event_btnOrActionPerformed

    private void btnXorActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnXorActionPerformed
        try {
            long a = (long) parseLastValue();
            append(" XOR ");
            fresh = false;
            JOptionPane.showMessageDialog(this, "다음 숫자 입력 후 = 버튼을 누르세요", "Xor", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception ex) {
            showErr(ex);
        }
    }//GEN-LAST:event_btnXorActionPerformed

    private void btnNotActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnNotActionPerformed
        try {
            long a = (long) parseLastValue();
            long result = ~a;
            updateDisplayFormat((double) result);
        } catch (Exception ex) {
            showErr(ex);
        }
    }//GEN-LAST:event_btnNotActionPerformed

    private void btnLshActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnLshActionPerformed
        try {
            long a = (long) parseLastValue();
            append(" << ");
            fresh = false;
            JOptionPane.showMessageDialog(this, "이동할 비트 수 입력 후 = 버튼을 누르세요", "Lsh", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception ex) {
            showErr(ex);
        }
    }//GEN-LAST:event_btnLshActionPerformed

    
    
    public static void main(String args[]) {
        
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ReflectiveOperationException | javax.swing.UnsupportedLookAndFeelException ex) {
            logger.log(java.util.logging.Level.SEVERE, null, ex);
        }
        
        java.awt.EventQueue.invokeLater(() -> new MainFrame().setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btn0;
    private javax.swing.JButton btn1;
    private javax.swing.JButton btn2;
    private javax.swing.JButton btn3;
    private javax.swing.JButton btn4;
    private javax.swing.JButton btn5;
    private javax.swing.JButton btn6;
    private javax.swing.JButton btn7;
    private javax.swing.JButton btn8;
    private javax.swing.JButton btn9;
    private javax.swing.JButton btnA;
    private javax.swing.JButton btnAnd;
    private javax.swing.JButton btnAve;
    private javax.swing.JButton btnB;
    private javax.swing.JButton btnBackspace;
    private javax.swing.JButton btnC;
    private javax.swing.JButton btnCE;
    private javax.swing.JButton btnC_hex;
    private javax.swing.JButton btnClose;
    private javax.swing.JButton btnCos;
    private javax.swing.JButton btnD;
    private javax.swing.JButton btnDat;
    private javax.swing.JButton btnDiv;
    private javax.swing.JButton btnDms;
    private javax.swing.JButton btnDot;
    private javax.swing.JButton btnE;
    private javax.swing.JButton btnEq;
    private javax.swing.JButton btnExp;
    private javax.swing.JButton btnF;
    private javax.swing.JButton btnFE;
    private javax.swing.JButton btnFact;
    private javax.swing.JButton btnInt;
    private javax.swing.JButton btnInv;
    private javax.swing.JButton btnLn;
    private javax.swing.JButton btnLog;
    private javax.swing.JButton btnLsh;
    private javax.swing.JButton btnMC;
    private javax.swing.JButton btnMPlus;
    private javax.swing.JButton btnMR;
    private javax.swing.JButton btnMS;
    private javax.swing.JButton btnMinus;
    private javax.swing.JButton btnMod;
    private javax.swing.JButton btnMul;
    private javax.swing.JButton btnNot;
    private javax.swing.JButton btnOpen;
    private javax.swing.JButton btnOr;
    private javax.swing.JButton btnPi;
    private javax.swing.JButton btnPlus;
    private javax.swing.JButton btnPlusMinus;
    private javax.swing.JButton btnPow;
    private javax.swing.JButton btnPow2;
    private javax.swing.JButton btnPow3;
    private javax.swing.JButton btnS;
    private javax.swing.JButton btnSin;
    private javax.swing.JButton btnSta;
    private javax.swing.JButton btnSum;
    private javax.swing.JButton btnTan;
    private javax.swing.JButton btnXor;
    private javax.swing.JCheckBox chkHyp;
    private javax.swing.JCheckBox chkInv;
    private javax.swing.JRadioButton rbtBin;
    private javax.swing.JRadioButton rbtDec;
    private javax.swing.JRadioButton rbtDegrees;
    private javax.swing.JRadioButton rbtGrads;
    private javax.swing.JRadioButton rbtHex;
    private javax.swing.JRadioButton rbtOct;
    private javax.swing.JRadioButton rbtRadians;
    private javax.swing.JTextField txtInput;
    // End of variables declaration//GEN-END:variables
}
