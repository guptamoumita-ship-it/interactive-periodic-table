import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

class Element {
    private final int atomicNumber;
    private final String symbol;
    private final String name;
    private final double atomicMass;
    private final String category;

    public Element(int atomicNumber, String symbol, String name, double atomicMass, String category) {
        this.atomicNumber = atomicNumber;
        this.symbol = symbol;
        this.name = name;
        this.atomicMass = atomicMass;
        this.category = category;
    }

    public int getAtomicNumber() { return atomicNumber; }
    public String getSymbol() { return symbol; }
    public String getName() { return name; }
    public double getAtomicMass() { return atomicMass; }
    public String getCategory() { return category; }
}

public class PeriodicTableGUI extends JFrame {
    private final Map<Integer, Element> numberMap = new HashMap<>();

    // UI Components for the Detail Card
    private JLabel symbolLabel;
    private JLabel nameLabel;
    private JLabel numberLabel;
    private JLabel massLabel;
    private JLabel categoryLabel;
    private JPanel cardColorBanner;

    public PeriodicTableGUI() {
        setTitle("Interactive Periodic Table");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1280, 680);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        if (!loadElementsFromCSV("elements.csv")) {
            JOptionPane.showMessageDialog(this,
                "Could not find 'elements.csv'. Make sure it is in the same folder.",
                "File Error", JOptionPane.ERROR_MESSAGE);
            System.exit(1);
        }

        // Left/Center: The 18-column Periodic Table Grid
        JPanel tablePanel = createPeriodicGridPanel();
        JScrollPane scrollPane = new JScrollPane(tablePanel);
        scrollPane.setBorder(new EmptyBorder(10, 10, 10, 5));
        add(scrollPane, BorderLayout.CENTER);

        // Right: The Element Details Card
        JPanel detailsPanel = createDetailsPanel();
        add(detailsPanel, BorderLayout.EAST);

        // Display Hydrogen by default on startup
        if (numberMap.containsKey(1)) {
            updateDetails(numberMap.get(1));
        }
    }

    private JPanel createPeriodicGridPanel() {
        JPanel gridPanel = new JPanel(new GridBagLayout());
        gridPanel.setBackground(new Color(245, 247, 250));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(2, 2, 2, 2);
        gbc.fill = GridBagConstraints.BOTH;

        for (int z = 1; z <= 118; z++) {
            Element el = numberMap.get(z);
            if (el == null) continue;

            int[] coords = getGridPosition(z);
            gbc.gridy = coords[0]; // Row (0-indexed)
            gbc.gridx = coords[1]; // Column (0-indexed)

            JButton btn = createElementButton(el);
            gridPanel.add(btn, gbc);
        }

        // Add placeholder markers for Lanthanides & Actinides in main table
        gbc.gridy = 5; gbc.gridx = 2;
        gridPanel.add(createPlaceholderLabel("57–71"), gbc);

        gbc.gridy = 6; gbc.gridx = 2;
        gridPanel.add(createPlaceholderLabel("89–103"), gbc);

        // Add vertical spacer row between main table (rows 0-6) and f-block (rows 8-9)
        gbc.gridy = 7; gbc.gridx = 0;
        JLabel spacer = new JLabel(" ");
        spacer.setPreferredSize(new Dimension(10, 16));
        gridPanel.add(spacer, gbc);

        return gridPanel;
    }

    private JButton createElementButton(Element el) {
        String htmlText = String.format(
            "<html><center><span style='font-size:8px;'>%d</span><br><b>%s</b></center></html>",
            el.getAtomicNumber(), el.getSymbol()
        );

        JButton button = new JButton(htmlText);
        button.setPreferredSize(new Dimension(52, 52));
        button.setMargin(new Insets(1, 1, 1, 1));
        button.setFocusPainted(false);
        button.setBackground(getCategoryColor(el.getCategory()));
        button.setOpaque(true);
        button.setBorder(BorderFactory.createLineBorder(Color.DARK_GRAY, 1));
        button.setToolTipText(el.getName());

        // Click listener to show element details
        button.addActionListener(e -> updateDetails(el));
        return button;
    }

    private JLabel createPlaceholderLabel(String text) {
        JLabel lbl = new JLabel(text, SwingConstants.CENTER);
        lbl.setFont(new Font("SansSerif", Font.PLAIN, 10));
        lbl.setForeground(Color.DARK_GRAY);
        lbl.setPreferredSize(new Dimension(52, 52));
        lbl.setBorder(BorderFactory.createDashedBorder(Color.GRAY));
        return lbl;
    }

    private JPanel createDetailsPanel() {
        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setPreferredSize(new Dimension(270, 0));
        wrapper.setBorder(new EmptyBorder(15, 5, 15, 15));

        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(200, 205, 210), 1),
            new EmptyBorder(20, 20, 20, 20)
        ));

        cardColorBanner = new JPanel();
        cardColorBanner.setMaximumSize(new Dimension(Integer.MAX_VALUE, 12));
        cardColorBanner.setAlignmentX(Component.LEFT_ALIGNMENT);

        numberLabel = new JLabel("Atomic Number: 1");
        numberLabel.setFont(new Font("SansSerif", Font.BOLD, 14));
        numberLabel.setForeground(Color.GRAY);

        symbolLabel = new JLabel("H");
        symbolLabel.setFont(new Font("SansSerif", Font.BOLD, 54));

        nameLabel = new JLabel("Hydrogen");
        nameLabel.setFont(new Font("SansSerif", Font.BOLD, 22));

        massLabel = new JLabel("Atomic Mass: 1.008 u");
        massLabel.setFont(new Font("SansSerif", Font.PLAIN, 15));

        categoryLabel = new JLabel("Category: Reactive Nonmetal");
        categoryLabel.setFont(new Font("SansSerif", Font.PLAIN, 14));

        card.add(cardColorBanner);
        card.add(Box.createVerticalStrut(15));
        card.add(numberLabel);
        card.add(Box.createVerticalStrut(5));
        card.add(symbolLabel);
        card.add(Box.createVerticalStrut(5));
        card.add(nameLabel);
        card.add(Box.createVerticalStrut(20));
        card.add(new JSeparator());
        card.add(Box.createVerticalStrut(15));
        card.add(massLabel);
        card.add(Box.createVerticalStrut(10));
        card.add(categoryLabel);

        wrapper.add(card, BorderLayout.NORTH);
        return wrapper;
    }

    private void updateDetails(Element el) {
        numberLabel.setText("Atomic Number: " + el.getAtomicNumber());
        symbolLabel.setText(el.getSymbol());
        nameLabel.setText(el.getName());
        massLabel.setText(String.format("Atomic Mass: %.4f u", el.getAtomicMass()));
        categoryLabel.setText("<html>Category: <b>" + el.getCategory() + "</b></html>");
        cardColorBanner.setBackground(getCategoryColor(el.getCategory()));
    }

    // Maps atomic number (1-118) to [row, column] in the periodic table
    private int[] getGridPosition(int z) {
        if (z == 1) return new int[]{0, 0};
        if (z == 2) return new int[]{0, 17};
        if (z >= 3 && z <= 4) return new int[]{1, z - 3};
        if (z >= 5 && z <= 10) return new int[]{1, z + 7};
        if (z >= 11 && z <= 12) return new int[]{2, z - 11};
        if (z >= 13 && z <= 18) return new int[]{2, z - 1};
        if (z >= 19 && z <= 36) return new int[]{3, z - 19};
        if (z >= 37 && z <= 54) return new int[]{4, z - 37};
        if (z >= 55 && z <= 56) return new int[]{5, z - 55};
        if (z >= 57 && z <= 71) return new int[]{8, (z - 57) + 3}; // Lanthanides row
        if (z >= 72 && z <= 86) return new int[]{5, z - 69};
        if (z >= 87 && z <= 88) return new int[]{6, z - 87};
        if (z >= 89 && z <= 103) return new int[]{9, (z - 89) + 3}; // Actinides row
        if (z >= 104 && z <= 118) return new int[]{6, z - 101};
        return new int[]{0, 0};
    }

    private Color getCategoryColor(String category) {
        switch (category) {
            case "Alkali Metal":          return new Color(255, 204, 204);
            case "Alkaline Earth Metal":  return new Color(255, 229, 204);
            case "Transition Metal":      return new Color(255, 242, 204);
            case "Post-Transition Metal": return new Color(217, 234, 211);
            case "Metalloid":             return new Color(208, 224, 227);
            case "Reactive Nonmetal":     return new Color(207, 226, 243);
            case "Halogen":               return new Color(217, 210, 233);
            case "Noble Gas":             return new Color(234, 209, 220);
            case "Lanthanide":            return new Color(244, 204, 204);
            case "Actinide":              return new Color(230, 184, 175);
            default:                      return new Color(238, 238, 238);
        }
    }

    private boolean loadElementsFromCSV(String filePath) {
        try (BufferedReader br = new BufferedReader(new FileReader(filePath))) {
            String line;
            boolean isHeader = true;

            while ((line = br.readLine()) != null) {
                if (isHeader) {
                    isHeader = false;
                    continue;
                }
                if (line.trim().isEmpty()) continue;

                String[] parts = line.split(",");
                int atomicNumber = Integer.parseInt(parts[0].trim());
                String symbol = parts[1].trim();
                String name = parts[2].trim();
                double atomicMass = Double.parseDouble(parts[3].trim());
String category = parts[4].trim();
numberMap.put(atomicNumber, new Element(atomicNumber, symbol, name, atomicMass, category));
}
return true;
} catch (IOException | NumberFormatException | ArrayIndexOutOfBoundsException e) {
return false;
}
}
public static void main(String[] args) {
SwingUtilities.invokeLater(() -> {
PeriodicTableGUI app = new PeriodicTableGUI();
app.setVisible(true);
});
}
}
