import javax.swing.*;
import javax.swing.border.*;
import javax.swing.event.*;
import java.awt.*;
import java.awt.event.*;
import java.math.BigInteger;
import java.util.*;
import java.util.List;
import java.util.ArrayList;

/**
 * NumTheory Explorer - Java Swing Edition
 * Interactive number theory toolbox with BigInteger support.
 */
public class NumTheoryExplorer extends JFrame {
    private JTabbedPane tabbedPane;

    public NumTheoryExplorer() {
        super("NumTheory Explorer");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1100, 700);
        setLocationRelativeTo(null);

        // Set look and feel to system default
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) { /* ignore */ }

        // Main tabbed pane
        tabbedPane = new JTabbedPane();
        tabbedPane.setFont(new Font("SansSerif", Font.PLAIN, 14));

        // Add tabs
        tabbedPane.addTab("GCD & Inverse", new GCDPanel());
        tabbedPane.addTab("CRT Solver", new CRTPanel());
        tabbedPane.addTab("RSA Demo", new RSAPanel());
        tabbedPane.addTab("Prime Tools", new PrimePanel());

        add(tabbedPane);

        // Status bar
        JPanel statusPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        statusPanel.setBackground(new Color(240, 240, 240));
        statusPanel.setBorder(BorderFactory.createEmptyBorder(4, 8, 4, 8));
        JLabel statusLabel = new JLabel("✓ Using Java BigInteger – accurate for arbitrarily large numbers.");
        statusLabel.setFont(new Font("SansSerif", Font.PLAIN, 12));
        statusLabel.setForeground(Color.DARK_GRAY);
        statusPanel.add(statusLabel);
        add(statusPanel, BorderLayout.SOUTH);
    }

    // ------------------------------------------------------------------------
    // Math Utilities (BigInteger)
    // ------------------------------------------------------------------------
    static class MathUtils {
        // GCD
        static BigInteger gcd(BigInteger a, BigInteger b) {
            return a.gcd(b);
        }

        // Extended Euclidean Algorithm
        static class ExtendedGcdResult {
            BigInteger gcd, x, y;
            ExtendedGcdResult(BigInteger gcd, BigInteger x, BigInteger y) {
                this.gcd = gcd; this.x = x; this.y = y;
            }
        }

        static ExtendedGcdResult extendedGcd(BigInteger a, BigInteger b) {
            BigInteger old_r = a, r = b;
            BigInteger old_s = BigInteger.ONE, s = BigInteger.ZERO;
            BigInteger old_t = BigInteger.ZERO, t = BigInteger.ONE;

            while (!r.equals(BigInteger.ZERO)) {
                BigInteger quotient = old_r.divide(r);
                BigInteger temp = r;
                r = old_r.subtract(quotient.multiply(r));
                old_r = temp;

                temp = s;
                s = old_s.subtract(quotient.multiply(s));
                old_s = temp;

                temp = t;
                t = old_t.subtract(quotient.multiply(t));
                old_t = temp;
            }
            return new ExtendedGcdResult(old_r, old_s, old_t);
        }

        // Modular inverse
        static BigInteger modInverse(BigInteger a, BigInteger m) {
            try {
                ExtendedGcdResult eg = extendedGcd(a, m);
                if (!eg.gcd.equals(BigInteger.ONE)) return null;
                return eg.x.mod(m).add(m).mod(m);
            } catch (Exception e) {
                return null;
            }
        }

        // Modular exponentiation
        static BigInteger modPow(BigInteger base, BigInteger exp, BigInteger mod) {
            return base.modPow(exp, mod);
        }

        // Primality test (certainty 10 is sufficient for demo)
        static boolean isPrime(BigInteger n) {
            return n.isProbablePrime(10);
        }

        // Factorization using trial division (limited to ~1e12 for performance)
        static List<BigInteger> factorize(BigInteger n) {
            List<BigInteger> factors = new ArrayList<>();
            if (n.compareTo(BigInteger.ONE) <= 0) return factors;

            BigInteger two = BigInteger.valueOf(2);
            while (n.mod(two).equals(BigInteger.ZERO)) {
                factors.add(two);
                n = n.divide(two);
            }

            BigInteger f = BigInteger.valueOf(3);
            while (f.multiply(f).compareTo(n) <= 0) {
                while (n.mod(f).equals(BigInteger.ZERO)) {
                    factors.add(f);
                    n = n.divide(f);
                }
                f = f.add(two);
            }
            if (n.compareTo(BigInteger.ONE) > 0) {
                factors.add(n);
            }
            return factors;
        }
    }

    // ------------------------------------------------------------------------
    // UI Components (Reusable)
    // ------------------------------------------------------------------------
    static class CardPanel extends JPanel {
        CardPanel(String title, Icon icon) {
            setLayout(new BorderLayout());
            setBackground(Color.WHITE);
            setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createEmptyBorder(8, 8, 8, 8),
                    BorderFactory.createLineBorder(new Color(226, 232, 240))
            ));

            // Header
            JPanel header = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 8));
            header.setBackground(new Color(248, 250, 252));
            header.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(226, 232, 240)));
            if (icon != null) {
                JLabel iconLabel = new JLabel(icon);
                iconLabel.setForeground(new Color(37, 99, 235));
                header.add(iconLabel);
            }
            JLabel titleLabel = new JLabel(title);
            titleLabel.setFont(new Font("SansSerif", Font.BOLD, 14));
            titleLabel.setForeground(new Color(30, 41, 59));
            header.add(titleLabel);
            add(header, BorderLayout.NORTH);

            // Content panel
            JPanel content = new JPanel();
            content.setBackground(Color.WHITE);
            add(content, BorderLayout.CENTER);
        }

        public JPanel getContentPanel() {
            return (JPanel) ((BorderLayout) getLayout()).getLayoutComponent(BorderLayout.CENTER);
        }
    }

    static class ResultBox extends JPanel {
        ResultBox(String label, String value, String subtext) {
            setLayout(new BorderLayout());
            setBackground(new Color(248, 250, 252));
            setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(new Color(226, 232, 240)),
                    BorderFactory.createEmptyBorder(12, 12, 12, 12)
            ));

            JLabel labelLbl = new JLabel(label.toUpperCase());
            labelLbl.setFont(new Font("SansSerif", Font.BOLD, 10));
            labelLbl.setForeground(new Color(100, 116, 139));
            add(labelLbl, BorderLayout.NORTH);

            JLabel valueLbl = new JLabel(value != null ? value : "-");
            valueLbl.setFont(new Font("Monospaced", Font.BOLD, 18));
            valueLbl.setForeground(new Color(30, 41, 59));
            valueLbl.setHorizontalAlignment(SwingConstants.CENTER);
            add(valueLbl, BorderLayout.CENTER);

            if (subtext != null) {
                JLabel subLbl = new JLabel(subtext);
                subLbl.setFont(new Font("SansSerif", Font.PLAIN, 10));
                subLbl.setForeground(new Color(100, 116, 139));
                subLbl.setHorizontalAlignment(SwingConstants.CENTER);
                add(subLbl, BorderLayout.SOUTH);
            }
        }
    }

    // ------------------------------------------------------------------------
    // Module 1: GCD & Modular Inverse
    // ------------------------------------------------------------------------
    class GCDPanel extends JPanel implements ActionListener {
        private JTextField fieldA, fieldB;
        private JLabel gcdVal, coeffX, coeffY, invVal, invSubtext, equationLabel;
        private JPanel invPanel;

        GCDPanel() {
            setLayout(new GridBagLayout());
            setBackground(new Color(241, 245, 249));
            GridBagConstraints gbc = new GridBagConstraints();
            gbc.insets = new Insets(12, 12, 12, 12);
            gbc.fill = GridBagConstraints.BOTH;
            gbc.weightx = 1.0;
            gbc.weighty = 1.0;

            // Left card: Input
            CardPanel inputCard = new CardPanel("Input Parameters", UIManager.getIcon("FileView.computerIcon")); // placeholder
            JPanel inputContent = inputCard.getContentPanel();
            inputContent.setLayout(new GridBagLayout());
            GridBagConstraints g = new GridBagConstraints();
            g.insets = new Insets(8, 8, 8, 8);
            g.fill = GridBagConstraints.HORIZONTAL;
            g.weightx = 1.0;

            fieldA = new JTextField("120", 15);
            fieldB = new JTextField("23", 15);
            styleTextField(fieldA);
            styleTextField(fieldB);

            g.gridx = 0; g.gridy = 0; g.gridwidth = 1;
            inputContent.add(createLabeledField("Number A", fieldA), g);
            g.gridx = 1;
            inputContent.add(createLabeledField("Number B (Modulus)", fieldB), g);

            JPanel infoBox = new JPanel();
            infoBox.setBackground(new Color(239, 246, 255));
            infoBox.setBorder(BorderFactory.createLineBorder(new Color(191, 219, 254)));
            infoBox.setLayout(new BoxLayout(infoBox, BoxLayout.Y_AXIS));
            JLabel info1 = new JLabel("Calculates GCD(A, B) and solves Ax + By = GCD.");
            info1.setFont(new Font("SansSerif", Font.PLAIN, 12));
            info1.setForeground(new Color(30, 64, 175));
            JLabel info2 = new JLabel("If GCD is 1, also finds A⁻¹ (mod B).");
            info2.setFont(new Font("SansSerif", Font.PLAIN, 12));
            info2.setForeground(new Color(30, 64, 175));
            infoBox.add(info1);
            infoBox.add(info2);
            g.gridx = 0; g.gridy = 1; g.gridwidth = 2;
            inputContent.add(infoBox, g);

            gbc.gridx = 0; gbc.gridy = 0; gbc.gridheight = 2;
            add(inputCard, gbc);

            // Right card: Results
            CardPanel resultCard = new CardPanel("Results", UIManager.getIcon("FileView.fileIcon"));
            JPanel resultContent = resultCard.getContentPanel();
            resultContent.setLayout(new GridBagLayout());
            GridBagConstraints r = new GridBagConstraints();
            r.insets = new Insets(8, 8, 8, 8);
            r.fill = GridBagConstraints.HORIZONTAL;
            r.weightx = 1.0;

            gcdVal = new JLabel("-");
            coeffX = new JLabel("-");
            coeffY = new JLabel("-");
            invVal = new JLabel("-");
            invSubtext = new JLabel("GCD must be 1");

            r.gridx = 0; r.gridy = 0; r.gridwidth = 2;
            resultContent.add(new ResultBox("Greatest Common Divisor", "-", null), r);

            r.gridy = 1; r.gridwidth = 1;
            resultContent.add(new ResultBox("Coeff X", "-", "Matches A"), r);
            r.gridx = 1;
            resultContent.add(new ResultBox("Coeff Y", "-", "Matches B"), r);

            r.gridx = 0; r.gridy = 2; r.gridwidth = 2;
            invPanel = new JPanel(new BorderLayout());
            invPanel.add(new ResultBox("Modular Inverse of A mod B", "-", "GCD must be 1"), BorderLayout.CENTER);
            resultContent.add(invPanel, r);

            gbc.gridx = 1; gbc.gridy = 0; gbc.gridheight = 1;
            add(resultCard, gbc);

            // Bottom card: Equation Visualizer
            CardPanel eqCard = new CardPanel("Equation Visualizer", UIManager.getIcon("FileView.hardDriveIcon"));
            JPanel eqContent = eqCard.getContentPanel();
            eqContent.setLayout(new FlowLayout());
            equationLabel = new JLabel("Enter valid integers to see the identity");
            equationLabel.setFont(new Font("Monospaced", Font.PLAIN, 16));
            equationLabel.setForeground(new Color(100, 116, 139));
            eqContent.add(equationLabel);
            gbc.gridx = 0; gbc.gridy = 1; gbc.gridwidth = 2;
            add(eqCard, gbc);

            // Add listeners
            fieldA.addActionListener(this);
            fieldB.addActionListener(this);
            fieldA.getDocument().addDocumentListener(new DocumentListener() {
                public void changedUpdate(DocumentEvent e) { compute(); }
                public void removeUpdate(DocumentEvent e) { compute(); }
                public void insertUpdate(DocumentEvent e) { compute(); }
            });
            fieldB.getDocument().addDocumentListener(new DocumentListener() {
                public void changedUpdate(DocumentEvent e) { compute(); }
                public void removeUpdate(DocumentEvent e) { compute(); }
                public void insertUpdate(DocumentEvent e) { compute(); }
            });

            compute();
        }

        private void styleTextField(JTextField tf) {
            tf.setFont(new Font("Monospaced", Font.PLAIN, 14));
            tf.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(new Color(203, 213, 225)),
                    BorderFactory.createEmptyBorder(8, 12, 8, 12)
            ));
        }

        private JPanel createLabeledField(String label, JTextField field) {
            JPanel p = new JPanel(new BorderLayout(4, 4));
            p.setBackground(Color.WHITE);
            JLabel lbl = new JLabel(label);
            lbl.setFont(new Font("SansSerif", Font.BOLD, 11));
            lbl.setForeground(new Color(71, 85, 105));
            p.add(lbl, BorderLayout.NORTH);
            p.add(field, BorderLayout.CENTER);
            return p;
        }

        private void compute() {
            try {
                String sa = fieldA.getText().trim();
                String sb = fieldB.getText().trim();
                if (sa.isEmpty() || sb.isEmpty()) return;

                BigInteger a = new BigInteger(sa);
                BigInteger b = new BigInteger(sb);

                MathUtils.ExtendedGcdResult eg = MathUtils.extendedGcd(a, b);
                BigInteger gcd = eg.gcd;
                BigInteger x = eg.x;
                BigInteger y = eg.y;

                // Update result boxes
                updateResultBox(gcdVal, gcd.toString());
                updateResultBox(coeffX, x.toString());
                updateResultBox(coeffY, y.toString());

                // Modular inverse
                BigInteger inv = null;
                if (gcd.equals(BigInteger.ONE) && b.compareTo(BigInteger.ONE) > 0) {
                    inv = MathUtils.modInverse(a, b);
                }
                if (inv != null) {
                    invPanel.removeAll();
                    invPanel.add(new ResultBox("Modular Inverse of A mod B", inv.toString(),
                            a + " × " + inv + " ≡ 1 (mod " + b + ")"), BorderLayout.CENTER);
                    invPanel.setBackground(Color.WHITE);
                } else {
                    invPanel.removeAll();
                    invPanel.add(new ResultBox("Modular Inverse of A mod B", "Does not exist",
                            "GCD must be 1"), BorderLayout.CENTER);
                }
                invPanel.revalidate();
                invPanel.repaint();

                // Equation
                equationLabel.setText(String.format("%s × (%s) + %s × (%s) = %s",
                        a.toString(), x.toString(), b.toString(), y.toString(), gcd.toString()));
                equationLabel.setFont(new Font("Monospaced", Font.BOLD, 14));
                equationLabel.setForeground(new Color(30, 41, 59));

            } catch (Exception e) {
                // Clear on error
                updateResultBox(gcdVal, "-");
                updateResultBox(coeffX, "-");
                updateResultBox(coeffY, "-");
                invPanel.removeAll();
                invPanel.add(new ResultBox("Modular Inverse of A mod B", "-", "Invalid input"), BorderLayout.CENTER);
                invPanel.revalidate();
                equationLabel.setText("Enter valid integers to see the identity");
            }
        }

        private void updateResultBox(JLabel label, String text) {
            label.setText(text);
            // Need to find parent ResultBox and update its value label
            Container parent = label.getParent();
            while (parent != null && !(parent instanceof ResultBox)) {
                parent = parent.getParent();
            }
            if (parent instanceof ResultBox) {
                // Hack: update the value label inside ResultBox
                Component[] comps = ((ResultBox) parent).getComponents();
                for (Component c : comps) {
                    if (c instanceof JLabel && ((JLabel) c).getFont().getSize() == 18) {
                        ((JLabel) c).setText(text);
                        break;
                    }
                }
            }
        }

        @Override
        public void actionPerformed(ActionEvent e) {
            compute();
        }
    }

    // ------------------------------------------------------------------------
    // Module 2: CRT Solver (simplified with dynamic rows)
    // ------------------------------------------------------------------------
    class CRTPanel extends JPanel {
        private List<EquationRow> rows = new ArrayList<>();
        private JPanel equationsPanel;
        private JLabel solutionX, solutionM, errorMsg;

        CRTPanel() {
            setLayout(new BorderLayout());
            setBackground(new Color(241, 245, 249));

            // Main split: left (equations) and right (solution)
            JPanel leftPanel = new JPanel(new BorderLayout());
            leftPanel.setBackground(new Color(241, 245, 249));
            CardPanel eqCard = new CardPanel("System of Congruences", null);
            equationsPanel = eqCard.getContentPanel();
            equationsPanel.setLayout(new BoxLayout(equationsPanel, BoxLayout.Y_AXIS));
            leftPanel.add(eqCard, BorderLayout.CENTER);

            JButton addBtn = new JButton("+ Add Congruence");
            addBtn.setFont(new Font("SansSerif", Font.PLAIN, 12));
            addBtn.addActionListener(e -> addRow("", ""));
            leftPanel.add(addBtn, BorderLayout.SOUTH);

            // Right panel: Solution
            CardPanel solCard = new CardPanel("Solution", null);
            JPanel solContent = solCard.getContentPanel();
            solContent.setLayout(new GridBagLayout());
            GridBagConstraints g = new GridBagConstraints();
            g.insets = new Insets(8, 8, 8, 8);
            g.fill = GridBagConstraints.HORIZONTAL;
            g.weightx = 1.0;

            solutionX = new JLabel("-");
            solutionM = new JLabel("-");
            errorMsg = new JLabel(" ");
            errorMsg.setForeground(Color.RED);

            g.gridy = 0;
            solContent.add(new ResultBox("Smallest Positive Solution (x)", "-", null), g);
            g.gridy = 1;
            solContent.add(new ResultBox("Modulus (M)", "-", null), g);
            g.gridy = 2;
            JPanel generalPanel = new JPanel();
            generalPanel.setBackground(new Color(239, 246, 255));
            generalPanel.setBorder(BorderFactory.createLineBorder(new Color(191, 219, 254)));
            JLabel generalLabel = new JLabel("General Solution: x ≡ ? (mod ?)");
            generalLabel.setFont(new Font("SansSerif", Font.PLAIN, 12));
            generalPanel.add(generalLabel);
            solContent.add(generalPanel, g);
            g.gridy = 3;
            solContent.add(errorMsg, g);

            JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, leftPanel, solCard);
            split.setResizeWeight(0.6);
            add(split, BorderLayout.CENTER);

            // Add initial rows after UI is set up
            addRow("2", "3");
            addRow("3", "5");
            addRow("2", "7");

            updateSolution();
        }

        class EquationRow {
            JPanel panel;
            JTextField aField, mField;
            JButton removeBtn;
            BigInteger a, m;
            EquationRow(String aVal, String mVal) {
                panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
                panel.setBackground(Color.WHITE);
                JLabel xLabel = new JLabel("x ≡");
                xLabel.setFont(new Font("Monospaced", Font.BOLD, 14));
                panel.add(xLabel);

                aField = new JTextField(aVal, 8);
                styleField(aField);
                panel.add(aField);

                panel.add(new JLabel("(mod"));

                mField = new JTextField(mVal, 8);
                styleField(mField);
                panel.add(mField);

                panel.add(new JLabel(")"));

                removeBtn = new JButton("✕");
                removeBtn.setFont(new Font("SansSerif", Font.BOLD, 12));
                removeBtn.setForeground(Color.GRAY);
                removeBtn.setBorderPainted(false);
                removeBtn.setContentAreaFilled(false);
                removeBtn.addActionListener(e -> {
                    if (rows.size() > 1) {
                        equationsPanel.remove(panel);
                        rows.remove(this);
                        equationsPanel.revalidate();
                        equationsPanel.repaint();
                        updateSolution();
                    }
                });
                panel.add(removeBtn);

                // Listeners
                DocumentListener dl = new DocumentListener() {
                    public void changedUpdate(DocumentEvent e) { updateSolution(); }
                    public void removeUpdate(DocumentEvent e) { updateSolution(); }
                    public void insertUpdate(DocumentEvent e) { updateSolution(); }
                };
                aField.getDocument().addDocumentListener(dl);
                mField.getDocument().addDocumentListener(dl);
            }
        }

        private void styleField(JTextField tf) {
            tf.setFont(new Font("Monospaced", Font.PLAIN, 14));
            tf.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(new Color(203, 213, 225)),
                    BorderFactory.createEmptyBorder(6, 10, 6, 10)
            ));
        }

        private void addRow(String a, String m) {
            EquationRow row = new EquationRow(a, m);
            rows.add(row);
            equationsPanel.add(row.panel);
            equationsPanel.revalidate();
            equationsPanel.repaint();
            updateSolution();
        }

        private void updateSolution() {
            errorMsg.setText(" ");
            try {
                List<BigInteger> mods = new ArrayList<>();
                List<BigInteger> rems = new ArrayList<>();
                for (EquationRow row : rows) {
                    String aStr = row.aField.getText().trim();
                    String mStr = row.mField.getText().trim();
                    if (aStr.isEmpty() || mStr.isEmpty()) {
                        setSolutionEmpty();
                        return;
                    }
                    BigInteger a = new BigInteger(aStr);
                    BigInteger m = new BigInteger(mStr);
                    if (m.compareTo(BigInteger.ZERO) <= 0) throw new Exception("Modulus must be positive");
                    rems.add(a);
                    mods.add(m);
                }

                // Check pairwise coprime
                for (int i = 0; i < mods.size(); i++) {
                    for (int j = i + 1; j < mods.size(); j++) {
                        if (!mods.get(i).gcd(mods.get(j)).equals(BigInteger.ONE)) {
                            errorMsg.setText("Moduli must be pairwise coprime. GCD(" + mods.get(i) + ", " + mods.get(j) + ") ≠ 1");
                            setSolutionEmpty();
                            return;
                        }
                    }
                }

                // CRT
                BigInteger M = BigInteger.ONE;
                for (BigInteger m : mods) M = M.multiply(m);

                BigInteger x = BigInteger.ZERO;
                for (int i = 0; i < mods.size(); i++) {
                    BigInteger Mi = M.divide(mods.get(i));
                    BigInteger inv = MathUtils.modInverse(Mi, mods.get(i));
                    if (inv == null) throw new Exception("Inverse failed");
                    x = x.add(rems.get(i).multiply(Mi).multiply(inv)).mod(M);
                }

                // Update UI
                updateResultLabel(solutionX, x.toString());
                updateResultLabel(solutionM, M.toString());
                Component[] comps = ((JPanel) ((CardPanel) ((JSplitPane) getComponent(0)).getRightComponent()).getContentPanel()).getComponents();
                for (Component c : comps) {
                    if (c instanceof JPanel) {
                        for (Component cc : ((JPanel) c).getComponents()) {
                            if (cc instanceof JLabel) {
                                JLabel l = (JLabel) cc;
                                if (l.getText().startsWith("General Solution:")) {
                                    l.setText("General Solution: x ≡ " + x + " (mod " + M + ")");
                                }
                            }
                        }
                    }
                }

            } catch (Exception e) {
                setSolutionEmpty();
                if (!errorMsg.getText().startsWith("Moduli must be")) {
                    errorMsg.setText("Invalid input or no solution");
                }
            }
        }

        private void setSolutionEmpty() {
            updateResultLabel(solutionX, "-");
            updateResultLabel(solutionM, "-");
            Component[] comps = ((JPanel) ((CardPanel) ((JSplitPane) getComponent(0)).getRightComponent()).getContentPanel()).getComponents();
            for (Component c : comps) {
                if (c instanceof JPanel) {
                    for (Component cc : ((JPanel) c).getComponents()) {
                        if (cc instanceof JLabel) {
                            JLabel l = (JLabel) cc;
                            if (l.getText().startsWith("General Solution:")) {
                                l.setText("General Solution: x ≡ ? (mod ?)");
                            }
                        }
                    }
                }
            }
        }

        private void updateResultLabel(JLabel resultLabel, String text) {
            resultLabel.setText(text);
            Container parent = resultLabel.getParent();
            while (parent != null && !(parent instanceof ResultBox)) parent = parent.getParent();
            if (parent instanceof ResultBox) {
                for (Component c : ((ResultBox) parent).getComponents()) {
                    if (c instanceof JLabel && ((JLabel) c).getFont().getSize() == 18) {
                        ((JLabel) c).setText(text);
                    }
                }
            }
        }
    }

    // ------------------------------------------------------------------------
    // Module 3: RSA Demo
    // ------------------------------------------------------------------------
    class RSAPanel extends JPanel {
        private JTextField pField, qField, msgField;
        private JLabel pubKeyLabel, privKeyLabel, modulusLabel, phiLabel;
        private JTextArea cipherArea, plainArea;
        private JButton generateBtn, encryptBtn, decryptBtn;
        private BigInteger n, e, d, phi;

        RSAPanel() {
            setLayout(new GridBagLayout());
            setBackground(new Color(241, 245, 249));
            GridBagConstraints gbc = new GridBagConstraints();
            gbc.insets = new Insets(12, 12, 12, 12);
            gbc.fill = GridBagConstraints.BOTH;
            gbc.weightx = 1.0;
            gbc.weighty = 1.0;

            // Left: Key Generation
            CardPanel keyCard = new CardPanel("Key Generation", null);
            JPanel keyContent = keyCard.getContentPanel();
            keyContent.setLayout(new GridBagLayout());
            GridBagConstraints g = new GridBagConstraints();
            g.insets = new Insets(8, 8, 8, 8);
            g.fill = GridBagConstraints.HORIZONTAL;
            g.weightx = 0.5;

            pField = new JTextField("61", 8);
            qField = new JTextField("53", 8);
            styleField(pField);
            styleField(qField);

            g.gridx = 0; g.gridy = 0;
            keyContent.add(createLabeledField("Prime P", pField), g);
            g.gridx = 1;
            keyContent.add(createLabeledField("Prime Q", qField), g);

            generateBtn = new JButton("Generate Keys");
            generateBtn.setFont(new Font("SansSerif", Font.BOLD, 12));
            generateBtn.setBackground(new Color(37, 99, 235));
            generateBtn.setForeground(Color.WHITE);
            generateBtn.addActionListener(e -> generateKeys());
            g.gridx = 0; g.gridy = 1; g.gridwidth = 2;
            keyContent.add(generateBtn, g);

            pubKeyLabel = new JLabel(" ");
            privKeyLabel = new JLabel(" ");
            modulusLabel = new JLabel(" ");
            phiLabel = new JLabel(" ");

            JPanel keyDisplay = new JPanel(new GridLayout(2, 1, 4, 4));
            keyDisplay.setBorder(BorderFactory.createTitledBorder("Keys"));
            keyDisplay.add(createKeyPanel("Public (e, n)", pubKeyLabel, new Color(219, 234, 254)));
            keyDisplay.add(createKeyPanel("Private (d, n)", privKeyLabel, new Color(237, 233, 254)));
            g.gridy = 2;
            keyContent.add(keyDisplay, g);

            JPanel paramPanel = new JPanel(new FlowLayout());
            paramPanel.add(new JLabel("N = "));
            paramPanel.add(modulusLabel);
            paramPanel.add(new JLabel("  φ(N) = "));
            paramPanel.add(phiLabel);
            g.gridy = 3;
            keyContent.add(paramPanel, g);

            gbc.gridx = 0; gbc.gridy = 0; gbc.gridheight = 2;
            add(keyCard, gbc);

            // Right: Operations
            CardPanel opCard = new CardPanel("Operations", null);
            JPanel opContent = opCard.getContentPanel();
            opContent.setLayout(new GridBagLayout());
            g = new GridBagConstraints();
            g.insets = new Insets(8, 8, 8, 8);
            g.fill = GridBagConstraints.HORIZONTAL;
            g.weightx = 1.0;

            msgField = new JTextField(20);
            styleField(msgField);
            JPanel msgPanel = new JPanel(new BorderLayout(8, 8));
            msgPanel.add(new JLabel("Message (Number or Text)"), BorderLayout.NORTH);
            msgPanel.add(msgField, BorderLayout.CENTER);
            encryptBtn = new JButton("Encrypt");
            encryptBtn.setFont(new Font("SansSerif", Font.BOLD, 12));
            encryptBtn.setBackground(new Color(37, 99, 235));
            encryptBtn.setForeground(Color.WHITE);
            encryptBtn.addActionListener(e -> encrypt());
            msgPanel.add(encryptBtn, BorderLayout.EAST);
            g.gridx = 0; g.gridy = 0;
            opContent.add(msgPanel, g);

            cipherArea = new JTextArea(3, 20);
            cipherArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
            cipherArea.setEditable(false);
            cipherArea.setBorder(BorderFactory.createTitledBorder("Ciphertext"));
            g.gridy = 1;
            opContent.add(new JScrollPane(cipherArea), g);

            decryptBtn = new JButton("Decrypt with Private Key");
            decryptBtn.setFont(new Font("SansSerif", Font.BOLD, 12));
            decryptBtn.addActionListener(e -> decrypt());
            g.gridy = 2;
            opContent.add(decryptBtn, g);

            plainArea = new JTextArea(2, 20);
            plainArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
            plainArea.setEditable(false);
            plainArea.setBorder(BorderFactory.createTitledBorder("Decrypted"));
            g.gridy = 3;
            opContent.add(new JScrollPane(plainArea), g);

            gbc.gridx = 1; gbc.gridy = 0;
            add(opCard, gbc);

            // Bottom: Explanation
            CardPanel infoCard = new CardPanel("How it works", null);
            JPanel infoContent = infoCard.getContentPanel();
            infoContent.setLayout(new BoxLayout(infoContent, BoxLayout.Y_AXIS));
            JLabel l1 = new JLabel("1. Key Gen: n = p·q, φ(n) = (p-1)(q-1). Choose e coprime to φ. Compute d = e⁻¹ mod φ.");
            JLabel l2 = new JLabel("2. Encryption: c = m^e mod n (using public key).");
            JLabel l3 = new JLabel("3. Decryption: m = c^d mod n (using private key).");
            l1.setFont(new Font("SansSerif", Font.PLAIN, 12));
            l2.setFont(new Font("SansSerif", Font.PLAIN, 12));
            l3.setFont(new Font("SansSerif", Font.PLAIN, 12));
            infoContent.add(l1);
            infoContent.add(l2);
            infoContent.add(l3);
            gbc.gridx = 0; gbc.gridy = 2; gbc.gridwidth = 2; gbc.gridheight = 1;
            add(infoCard, gbc);

            generateKeys();
        }

        private void styleField(JTextField tf) {
            tf.setFont(new Font("Monospaced", Font.PLAIN, 14));
            tf.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(new Color(203, 213, 225)),
                    BorderFactory.createEmptyBorder(8, 12, 8, 12)
            ));
        }

        private JPanel createLabeledField(String label, JTextField field) {
            JPanel p = new JPanel(new BorderLayout(4, 4));
            p.setBackground(Color.WHITE);
            JLabel lbl = new JLabel(label);
            lbl.setFont(new Font("SansSerif", Font.BOLD, 11));
            lbl.setForeground(new Color(71, 85, 105));
            p.add(lbl, BorderLayout.NORTH);
            p.add(field, BorderLayout.CENTER);
            return p;
        }

        private JPanel createKeyPanel(String title, JLabel valueLabel, Color bg) {
            JPanel p = new JPanel(new BorderLayout());
            p.setBackground(bg);
            p.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(bg.darker()),
                    BorderFactory.createEmptyBorder(8, 8, 8, 8)
            ));
            JLabel titleLbl = new JLabel(title);
            titleLbl.setFont(new Font("SansSerif", Font.BOLD, 10));
            titleLbl.setForeground(new Color(30, 64, 175));
            p.add(titleLbl, BorderLayout.NORTH);
            valueLabel.setFont(new Font("Monospaced", Font.PLAIN, 12));
            p.add(valueLabel, BorderLayout.CENTER);
            return p;
        }

        private void generateKeys() {
            try {
                BigInteger p = new BigInteger(pField.getText().trim());
                BigInteger q = new BigInteger(qField.getText().trim());
                if (!MathUtils.isPrime(p) || !MathUtils.isPrime(q) || p.equals(q)) {
                    JOptionPane.showMessageDialog(this, "P and Q must be distinct primes.");
                    return;
                }
                n = p.multiply(q);
                phi = p.subtract(BigInteger.ONE).multiply(q.subtract(BigInteger.ONE));

                // Choose e
                BigInteger eCandidate = BigInteger.valueOf(65537);
                if (eCandidate.compareTo(phi) >= 0 || !eCandidate.gcd(phi).equals(BigInteger.ONE)) {
                    eCandidate = BigInteger.valueOf(3);
                    while (!eCandidate.gcd(phi).equals(BigInteger.ONE)) {
                        eCandidate = eCandidate.add(BigInteger.TWO);
                    }
                }
                e = eCandidate;
                d = MathUtils.modInverse(e, phi);
                if (d == null) throw new Exception("Inverse not found");

                pubKeyLabel.setText("(" + e + ", " + n + ")");
                privKeyLabel.setText("(" + d + ", " + n + ")");
                modulusLabel.setText(n.toString());
                phiLabel.setText(phi.toString());
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Invalid primes: " + ex.getMessage());
            }
        }

        private void encrypt() {
            if (n == null || e == null) {
                JOptionPane.showMessageDialog(this, "Generate keys first.");
                return;
            }
            String msg = msgField.getText().trim();
            if (msg.isEmpty()) return;
            try {
                if (msg.matches("\\d+")) {
                    BigInteger m = new BigInteger(msg);
                    if (m.compareTo(n) >= 0) {
                        JOptionPane.showMessageDialog(this, "Message must be smaller than N = " + n);
                        return;
                    }
                    BigInteger c = m.modPow(e, n);
                    cipherArea.setText(c.toString());
                } else {
                    // Text -> ASCII codes
                    StringBuilder sb = new StringBuilder();
                    for (char ch : msg.toCharArray()) {
                        BigInteger m = BigInteger.valueOf(ch);
                        BigInteger c = m.modPow(e, n);
                        sb.append(c).append(",");
                    }
                    if (sb.length() > 0) sb.setLength(sb.length() - 1);
                    cipherArea.setText(sb.toString());
                }
                plainArea.setText("");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Encryption error: " + ex.getMessage());
            }
        }

        private void decrypt() {
            if (n == null || d == null) {
                JOptionPane.showMessageDialog(this, "Generate keys first.");
                return;
            }
            String cipher = cipherArea.getText().trim();
            if (cipher.isEmpty()) return;
            try {
                if (cipher.contains(",")) {
                    String[] parts = cipher.split(",");
                    StringBuilder sb = new StringBuilder();
                    for (String p : parts) {
                        BigInteger c = new BigInteger(p.trim());
                        BigInteger m = c.modPow(d, n);
                        sb.append((char) m.intValue());
                    }
                    plainArea.setText(sb.toString());
                } else {
                    BigInteger c = new BigInteger(cipher);
                    BigInteger m = c.modPow(d, n);
                    plainArea.setText(m.toString());
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Decryption error: " + ex.getMessage());
            }
        }
    }

    // ------------------------------------------------------------------------
    // Module 4: Prime Tools
    // ------------------------------------------------------------------------
    class PrimePanel extends JPanel {
        private JTextField numField;
        private JLabel resultIcon, resultTitle, resultDetail;
        private JPanel factorPanel;
        private JLabel timeLabel;

        PrimePanel() {
            setLayout(new GridBagLayout());
            setBackground(new Color(241, 245, 249));
            GridBagConstraints gbc = new GridBagConstraints();
            gbc.insets = new Insets(12, 12, 12, 12);
            gbc.fill = GridBagConstraints.HORIZONTAL;
            gbc.weightx = 1.0;

            // Input card
            CardPanel inputCard = new CardPanel("Prime Analysis", null);
            JPanel inputContent = inputCard.getContentPanel();
            inputContent.setLayout(new GridBagLayout());
            GridBagConstraints g = new GridBagConstraints();
            g.insets = new Insets(8, 8, 8, 8);
            g.fill = GridBagConstraints.HORIZONTAL;
            g.weightx = 0.8;

            numField = new JTextField(20);
            styleField(numField);
            g.gridx = 0; g.gridy = 0; g.gridwidth = 2;
            inputContent.add(createLabeledField("Enter Number", numField), g);

            JButton analyzeBtn = new JButton("Analyze");
            analyzeBtn.setFont(new Font("SansSerif", Font.BOLD, 12));
            analyzeBtn.setBackground(new Color(37, 99, 235));
            analyzeBtn.setForeground(Color.WHITE);
            analyzeBtn.addActionListener(e -> analyze());
            g.gridx = 2; g.gridwidth = 1;
            inputContent.add(analyzeBtn, g);

            gbc.gridx = 0; gbc.gridy = 0;
            add(inputCard, gbc);

            // Result card
            CardPanel resultCard = new CardPanel("Result", null);
            JPanel resultContent = resultCard.getContentPanel();
            resultContent.setLayout(new BoxLayout(resultContent, BoxLayout.Y_AXIS));

            JPanel headerPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 4));
            headerPanel.setBackground(Color.WHITE);
            resultIcon = new JLabel();
            resultTitle = new JLabel(" ");
            resultTitle.setFont(new Font("SansSerif", Font.BOLD, 18));
            headerPanel.add(resultIcon);
            headerPanel.add(resultTitle);
            resultContent.add(headerPanel);

            resultDetail = new JLabel(" ");
            resultDetail.setFont(new Font("SansSerif", Font.PLAIN, 14));
            resultContent.add(resultDetail);

            factorPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 8));
            factorPanel.setBackground(Color.WHITE);
            factorPanel.setBorder(BorderFactory.createTitledBorder("Prime Factorization"));
            resultContent.add(factorPanel);

            timeLabel = new JLabel(" ");
            timeLabel.setFont(new Font("SansSerif", Font.ITALIC, 11));
            resultContent.add(timeLabel);

            gbc.gridy = 1;
            add(resultCard, gbc);
        }

        private void styleField(JTextField tf) {
            tf.setFont(new Font("Monospaced", Font.PLAIN, 14));
            tf.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(new Color(203, 213, 225)),
                    BorderFactory.createEmptyBorder(8, 12, 8, 12)
            ));
        }

        private JPanel createLabeledField(String label, JTextField field) {
            JPanel p = new JPanel(new BorderLayout(4, 4));
            p.setBackground(Color.WHITE);
            JLabel lbl = new JLabel(label);
            lbl.setFont(new Font("SansSerif", Font.BOLD, 11));
            lbl.setForeground(new Color(71, 85, 105));
            p.add(lbl, BorderLayout.NORTH);
            p.add(field, BorderLayout.CENTER);
            return p;
        }

        private void analyze() {
            try {
                String input = numField.getText().trim();
                if (input.isEmpty()) return;
                BigInteger n = new BigInteger(input);
                long start = System.currentTimeMillis();

                boolean prime = MathUtils.isPrime(n);
                long end = System.currentTimeMillis();
                String time = (end - start) + " ms";

                if (prime) {
                    resultIcon.setIcon(UIManager.getIcon("OptionPane.informationIcon"));
                    resultTitle.setText("Prime Number");
                    resultDetail.setText(n + " is prime.");
                    factorPanel.removeAll();
                    factorPanel.setVisible(false);
                } else {
                    resultIcon.setIcon(UIManager.getIcon("OptionPane.warningIcon"));
                    resultTitle.setText("Composite Number");
                    resultDetail.setText(n + " is composite.");
                    factorPanel.setVisible(true);
                    factorPanel.removeAll();

                    // Factorize (limit size for performance)
                    if (n.compareTo(new BigInteger("1000000000000")) < 0) {
                        List<BigInteger> factors = MathUtils.factorize(n);
                        for (BigInteger f : factors) {
                            JLabel lbl = new JLabel(f.toString());
                            lbl.setFont(new Font("Monospaced", Font.PLAIN, 14));
                            lbl.setBorder(BorderFactory.createCompoundBorder(
                                    BorderFactory.createLineBorder(new Color(203, 213, 225)),
                                    BorderFactory.createEmptyBorder(6, 12, 6, 12)
                            ));
                            lbl.setBackground(new Color(241, 245, 249));
                            lbl.setOpaque(true);
                            factorPanel.add(lbl);
                        }
                    } else {
                        JLabel warn = new JLabel("Number too large for browser demo factorization (N > 10^12)");
                        warn.setForeground(new Color(180, 83, 9));
                        factorPanel.add(warn);
                    }
                }
                timeLabel.setText("Analysis time: " + time);
                factorPanel.revalidate();
                factorPanel.repaint();

            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(this, "Invalid integer.");
            }
        }
    }

    // ------------------------------------------------------------------------
    // Main method
    // ------------------------------------------------------------------------
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new NumTheoryExplorer().setVisible(true);
        });
    }
}