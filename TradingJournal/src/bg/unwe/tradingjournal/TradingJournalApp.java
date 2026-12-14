package bg.unwe.tradingjournal;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Container;
import java.awt.Dialog;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.Window;
import java.awt.event.KeyEvent;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Vector;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableModel;

public class TradingJournalApp {
    private static final String HEADER_TEXT =
            "Тема: Trading Journal | Викторио Борислав Славчев - 24180206";

    private JScrollPane scrollPane;
    private JTable table;

    private static class ReadOnlyTableModel extends DefaultTableModel {
        ReadOnlyTableModel(Vector<Vector<String>> data, Vector<String> columns) {
            super(data, columns);
        }

        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    }

    private static class InstrumentItem {
        final int id;
        final String symbol;

        InstrumentItem(int id, String symbol) {
            this.id = id;
            this.symbol = symbol;
        }

        @Override
        public String toString() {
            return symbol;
        }
    }

    public JMenuBar createMenuBar() {
        JMenuBar menuBar = new JMenuBar();

        JMenu fileMenu = new JMenu("File");
        fileMenu.setMnemonic(KeyEvent.VK_F);
        JMenuItem exitItem = new JMenuItem("Exit", KeyEvent.VK_X);
        exitItem.addActionListener(e -> System.exit(0));
        fileMenu.add(exitItem);
        menuBar.add(fileMenu);

        JMenu dataMenu = new JMenu("Data");
        dataMenu.setMnemonic(KeyEvent.VK_D);

        JMenuItem createItem = new JMenuItem("Create new", KeyEvent.VK_N);
        createItem.addActionListener(e -> createNew());
        dataMenu.add(createItem);

        JMenuItem deleteItem = new JMenuItem("Delete row", KeyEvent.VK_D);
        deleteItem.addActionListener(e -> deleteRow());
        dataMenu.add(deleteItem);

        JMenuItem refreshItem = new JMenuItem("Refresh table", KeyEvent.VK_R);
        refreshItem.addActionListener(e -> refreshTable());
        dataMenu.add(refreshItem);

        menuBar.add(dataMenu);
        return menuBar;
    }

    public Container createContentPane() {
        JPanel contentPane = new JPanel(new BorderLayout());
        contentPane.setOpaque(true);

        JLabel headerLabel = new JLabel(HEADER_TEXT, SwingConstants.CENTER);
        headerLabel.setFont(new Font("SansSerif", Font.BOLD, 14));
        headerLabel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        contentPane.add(headerLabel, BorderLayout.NORTH);

        table = new JTable(selectData());
        table.setPreferredScrollableViewportSize(new Dimension(800, 250));
        table.setFillsViewportHeight(true);
        scrollPane = new JScrollPane(table);
        contentPane.add(scrollPane, BorderLayout.CENTER);

        return contentPane;
    }

    private TableModel selectData() {
        Vector<String> columnNames = new Vector<>();
        columnNames.add("ID");
        columnNames.add("Symbol");
        columnNames.add("Direction");
        columnNames.add("Entry");
        columnNames.add("Exit");
        columnNames.add("Qty");
        columnNames.add("Date");
        columnNames.add("Profit");
        columnNames.add("Notes");

        Vector<Vector<String>> data = new Vector<>();

        String sql = "select id, symbol, direction, entry_price, exit_price, "
                + "qty, trade_date, profit, notes from v_trades order by id";

        try (Connection conn = Db.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                Vector<String> row = new Vector<>();
                row.add(rs.getInt("id") + "");
                row.add(rs.getString("symbol"));
                row.add(rs.getString("direction"));
                row.add(formatPrice(rs.getBigDecimal("entry_price")));
                row.add(formatPrice(rs.getBigDecimal("exit_price")));
                row.add(rs.getInt("qty") + "");
                row.add(rs.getString("trade_date"));
                row.add(rs.getBigDecimal("profit")
                        .setScale(2, RoundingMode.HALF_UP).toPlainString());
                row.add(rs.getString("notes"));
                data.add(row);
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(scrollPane, ex.toString());
        }

        return new ReadOnlyTableModel(data, columnNames);
    }

    private static String formatPrice(BigDecimal price) {
        return price.stripTrailingZeros().toPlainString();
    }

    private void refreshTable() {
        table.setModel(selectData());
    }

    private List<InstrumentItem> loadInstruments() {
        List<InstrumentItem> items = new ArrayList<>();
        String sql = "select id, symbol from instruments order by symbol";

        try (Connection conn = Db.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                items.add(new InstrumentItem(rs.getInt("id"), rs.getString("symbol")));
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(scrollPane, ex.toString());
        }
        return items;
    }

    private void createNew() {
        List<InstrumentItem> instruments = loadInstruments();
        if (instruments.isEmpty()) {
            JOptionPane.showMessageDialog(scrollPane,
                    "There are no instruments in the database yet.");
            return;
        }

        Window owner = SwingUtilities.getWindowAncestor(table);
        JDialog dialog = new JDialog(owner, "Create new trade",
                Dialog.ModalityType.APPLICATION_MODAL);
        dialog.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);

        JComboBox<InstrumentItem> cbInstrument =
                new JComboBox<>(instruments.toArray(new InstrumentItem[0]));
        JComboBox<String> cbDirection = new JComboBox<>(new String[] {"BUY", "SELL"});
        JTextField tfEntry = new JTextField(10);
        JTextField tfExit = new JTextField(10);
        JTextField tfQty = new JTextField(10);
        JTextField tfDate = new JTextField(LocalDate.now().toString(), 10);
        JTextField tfNotes = new JTextField(20);

        JPanel form = new JPanel(new GridLayout(0, 2, 8, 8));
        form.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        form.add(new JLabel("Instrument"));
        form.add(cbInstrument);
        form.add(new JLabel("Direction"));
        form.add(cbDirection);
        form.add(new JLabel("Entry price"));
        form.add(tfEntry);
        form.add(new JLabel("Exit price"));
        form.add(tfExit);
        form.add(new JLabel("Quantity"));
        form.add(tfQty);
        form.add(new JLabel("Date (yyyy-MM-dd)"));
        form.add(tfDate);
        form.add(new JLabel("Notes (optional)"));
        form.add(tfNotes);

        JButton btnSave = new JButton("Save");
        JButton btnCancel = new JButton("Cancel");
        btnCancel.addActionListener(e -> dialog.dispose());
        btnSave.addActionListener(e -> {
            try {
                InstrumentItem instrument = (InstrumentItem) cbInstrument.getSelectedItem();
                String direction = (String) cbDirection.getSelectedItem();
                BigDecimal entry = new BigDecimal(tfEntry.getText().trim().replace(',', '.'));
                BigDecimal exit = new BigDecimal(tfExit.getText().trim().replace(',', '.'));
                int qty = Integer.parseInt(tfQty.getText().trim());
                LocalDate date = LocalDate.parse(tfDate.getText().trim());
                String notes = tfNotes.getText().trim();

                if (entry.signum() <= 0 || exit.signum() <= 0) {
                    JOptionPane.showMessageDialog(dialog, "Prices must be greater than 0.");
                    return;
                }
                if (qty <= 0) {
                    JOptionPane.showMessageDialog(dialog, "Quantity must be greater than 0.");
                    return;
                }
                if (notes.length() > 200) {
                    JOptionPane.showMessageDialog(dialog,
                            "Notes can be at most 200 characters.");
                    return;
                }

                if (insertTrade(dialog, instrument.id, direction, entry, exit,
                        qty, date, notes)) {
                    dialog.dispose();
                    refreshTable();
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(dialog,
                        "Entry price, exit price and quantity must be valid numbers.");
            } catch (DateTimeParseException ex) {
                JOptionPane.showMessageDialog(dialog,
                        "Date must be in the format yyyy-MM-dd, e.g. 2026-12-12.");
            }
        });

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttons.add(btnCancel);
        buttons.add(btnSave);

        dialog.add(form, BorderLayout.CENTER);
        dialog.add(buttons, BorderLayout.SOUTH);
        dialog.pack();
        dialog.setLocationRelativeTo(owner);
        dialog.setVisible(true);
    }

    private boolean insertTrade(Component parent, int instrumentId, String direction,
            BigDecimal entry, BigDecimal exit, int qty, LocalDate date, String notes) {
        String sql = "insert into trades (instrument_id, direction, entry_price, "
                + "exit_price, qty, trade_date, notes) values (?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = Db.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, instrumentId);
            pstmt.setString(2, direction);
            pstmt.setBigDecimal(3, entry.setScale(5, RoundingMode.HALF_UP));
            pstmt.setBigDecimal(4, exit.setScale(5, RoundingMode.HALF_UP));
            pstmt.setInt(5, qty);
            pstmt.setDate(6, java.sql.Date.valueOf(date));
            if (notes.isEmpty()) {
                pstmt.setNull(7, Types.NVARCHAR);
            } else {
                pstmt.setString(7, notes);
            }
            pstmt.executeUpdate();
            return true;
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(parent, ex.toString());
        }
        return false;
    }

    private void deleteRow() {
        int viewRow = table.getSelectedRow();
        if (viewRow < 0) {
            JOptionPane.showMessageDialog(scrollPane, "Select a trade in the table first.");
            return;
        }

        int row = table.convertRowIndexToModel(viewRow);
        int id = Integer.parseInt(table.getModel().getValueAt(row, 0).toString());
        String symbol = table.getModel().getValueAt(row, 1).toString();

        int answer = JOptionPane.showConfirmDialog(scrollPane,
                "Delete trade #" + id + " (" + symbol + ")?",
                "Confirm delete", JOptionPane.YES_NO_OPTION);
        if (answer != JOptionPane.YES_OPTION) {
            return;
        }

        String sql = "delete from trades where id = ?";
        try (Connection conn = Db.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            pstmt.executeUpdate();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(scrollPane, ex.toString());
        }
        refreshTable();
    }

    private static void createAndShowGUI() {
        JFrame frame = new JFrame(HEADER_TEXT);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        TradingJournalApp app = new TradingJournalApp();
        frame.setJMenuBar(app.createMenuBar());
        frame.setContentPane(app.createContentPane());

        frame.pack();
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(TradingJournalApp::createAndShowGUI);
    }
}