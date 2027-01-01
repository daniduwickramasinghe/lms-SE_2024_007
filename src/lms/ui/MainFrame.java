
package lms.ui;

import lms.exception.DataAccessException;
import lms.exception.ItemNotAvailableException;
import lms.exception.MemberNotFoundException;
import lms.model.*;
import lms.service.LibraryController;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class MainFrame extends JFrame {

    private final LibraryController controller;
    private final DefaultTableModel tableModel;
    private final JTable table;

    private final JTextField idField = new JTextField(12);
    private final JTextField titleField = new JTextField(12);
    private final JTextField detailField = new JTextField(12);
    private final JComboBox<String> typeBox =
            new JComboBox<>(new String[]{"Book", "DVD", "Magazine"});
    private final JComboBox<String> memberBox = new JComboBox<>();

    private final JButton addButton = new JButton("Add Item");
    private final JButton borrowButton = new JButton("Borrow");
    private final JButton returnButton = new JButton("Return");
    private final JButton reportButton = new JButton("Loan Report");
    private final JButton borrowedBooksButton = new JButton("Borrowed Books");
    private final JButton newMemberButton = new JButton("New Member...");
    private final JButton loanHistoryButton = new JButton("Loan History");

    private final JTextField searchField = new JTextField(16);
    private final JButton searchButton = new JButton("Search");

    private final JLabel statusLabel = new JLabel(" Ready");

    public MainFrame(LibraryController controller) {
        super("Library Management System");
        this.controller = controller;

        String[] columns = {"ID", "Title", "Type", "Detail", "Status"};

        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int col) {
                return false;
            }
        };

        table = new JTable(tableModel);
        table.setRowHeight(24);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getColumnModel().getColumn(1).setPreferredWidth(200);
        table.getColumnModel().getColumn(3).setPreferredWidth(140);
        table.getColumnModel().getColumn(4).setPreferredWidth(190);

        JPanel form = new JPanel(new GridLayout(0, 2, 6, 8));
        form.setBorder(BorderFactory.createTitledBorder("New item"));
        form.add(new JLabel("Type:"));
        form.add(typeBox);
        form.add(new JLabel("ID:"));
        form.add(idField);
        form.add(new JLabel("Title:"));
        form.add(titleField);
        form.add(new JLabel("Detail:"));
        form.add(detailField);
        form.add(new JLabel(""));
        form.add(addButton);

        JPanel west = new JPanel(new BorderLayout(5, 10));
        west.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 4));
        west.setPreferredSize(new Dimension(340, 0));
        west.add(form, BorderLayout.NORTH);

        JPanel extraButtons = new JPanel(new GridLayout(3, 1, 6, 8));
        extraButtons.setBorder(BorderFactory.createTitledBorder("Library Options"));
        extraButtons.add(newMemberButton);
        extraButtons.add(loanHistoryButton);
        extraButtons.add(borrowedBooksButton);

        west.add(extraButtons, BorderLayout.CENTER);

        JLabel heading = new JLabel(
                "Library Management System",
                SwingConstants.CENTER
        );
        heading.setFont(heading.getFont().deriveFont(Font.BOLD, 20f));
        heading.setBorder(BorderFactory.createEmptyBorder(10, 0, 6, 0));

        JPanel searchBar = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 2));
        searchBar.add(new JLabel("Search:"));
        searchBar.add(searchField);
        searchBar.add(searchButton);

        JPanel north = new JPanel(new BorderLayout());
        north.add(heading, BorderLayout.NORTH);
        north.add(searchBar, BorderLayout.CENTER);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 6));
        buttons.add(new JLabel("Member:"));
        buttons.add(memberBox);
        buttons.add(borrowButton);
        buttons.add(returnButton);
        buttons.add(reportButton);

        JPanel south = new JPanel(new BorderLayout());
        south.add(statusLabel, BorderLayout.WEST);
        south.add(buttons, BorderLayout.EAST);

        setLayout(new BorderLayout());
        add(north, BorderLayout.NORTH);
        add(west, BorderLayout.WEST);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(south, BorderLayout.SOUTH);

        wireEvents();

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1400, 480);
        setLocationRelativeTo(null);

        loadMembers();
        refreshTable();
    }

    private void wireEvents() {
        addButton.addActionListener(e -> onAdd());
        borrowButton.addActionListener(e -> onBorrow());
        returnButton.addActionListener(e -> onReturn());
        searchButton.addActionListener(e -> refreshTable());
        searchField.addActionListener(e -> refreshTable());
        newMemberButton.addActionListener(e -> onNewMember());
        loanHistoryButton.addActionListener(e -> showLoanHistory());

        reportButton.addActionListener(e ->
                JOptionPane.showMessageDialog(
                        this,
                        controller.loanReport(),
                        "Loan report",
                        JOptionPane.INFORMATION_MESSAGE
                )
        );

        borrowedBooksButton.addActionListener(e -> {
            List<String> titles = controller.borrowedBookTitles();

            String message = titles.isEmpty()
                    ? "No borrowed books."
                    : String.join("\n", titles);

            JOptionPane.showMessageDialog(
                    this,
                    message,
                    "Borrowed Books",
                    JOptionPane.INFORMATION_MESSAGE
            );
        });
    }

    private void onAdd() {
        try {
            controller.addItem(
                    (String) typeBox.getSelectedItem(),
                    idField.getText().trim(),
                    titleField.getText(),
                    detailField.getText()
            );

            setStatus("Added " + titleField.getText().trim());

            idField.setText("");
            titleField.setText("");
            detailField.setText("");

            refreshTable();

        } catch (DataAccessException ex) {
            showError("Database Error", ex.getMessage());
        } catch (IllegalArgumentException ex) {
            showError("Cannot add item", ex.getMessage());
        }
    }

    private void onNewMember() {
        JComboBox<String> memberType =
                new JComboBox<>(new String[]{"Student", "Staff"});

        JTextField memberId = new JTextField(12);
        JTextField memberName = new JTextField(12);

        JPanel panel = new JPanel(new GridLayout(0, 2, 6, 8));
        panel.add(new JLabel("Member type:"));
        panel.add(memberType);
        panel.add(new JLabel("Member ID:"));
        panel.add(memberId);
        panel.add(new JLabel("Name:"));
        panel.add(memberName);

        int result = JOptionPane.showConfirmDialog(
                this,
                panel,
                "New Member",
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE
        );

        if (result == JOptionPane.OK_OPTION) {
            try {
                String type = (String) memberType.getSelectedItem();
                String id = memberId.getText().trim();
                String name = memberName.getText().trim();

                controller.addMember(type, id, name);

                loadMembers();
                setStatus("Added member " + name);

                JOptionPane.showMessageDialog(
                        this,
                        "Member added successfully.",
                        "Success",
                        JOptionPane.INFORMATION_MESSAGE
                );

            } catch (DataAccessException ex) {
                showError("Database Error", ex.getMessage());
            } catch (IllegalArgumentException ex) {
                showError("Cannot add member", ex.getMessage());
            }
        }
    }

    private void showLoanHistory() {
        try {
            List<String[]> history = controller.loanHistory();

            String[] columns = {
                    "Borrowed At",
                    "Item Title",
                    "Member Name",
                    "Returned At"
            };

            DefaultTableModel historyModel =
                    new DefaultTableModel(columns, 0) {
                        @Override
                        public boolean isCellEditable(int row, int col) {
                            return false;
                        }
                    };

            for (String[] record : history) {
                historyModel.addRow(record);
            }

            JTable historyTable = new JTable(historyModel);
            historyTable.setRowHeight(24);

            JScrollPane scrollPane = new JScrollPane(historyTable);
            scrollPane.setPreferredSize(new Dimension(700, 300));

            JOptionPane.showMessageDialog(
                    this,
                    scrollPane,
                    "Loan History",
                    JOptionPane.INFORMATION_MESSAGE
            );

        } catch (DataAccessException ex) {
            showError("Database Error", ex.getMessage());
        }
    }

    private void onBorrow() {
        String itemId = selectedItemId();
        if (itemId == null) return;

        String selectedMember = (String) memberBox.getSelectedItem();

        if (selectedMember == null) {
            showError("Cannot borrow", "Select a member first.");
            return;
        }

        String memberId = selectedMember.split(" - ")[0];

        try {
            controller.borrow(itemId, memberId);
            setStatus(itemId + " borrowed by " + memberId);
            refreshTable();

        } catch (DataAccessException ex) {
            showError("Database Error", ex.getMessage());
        } catch (ItemNotAvailableException ex) {
            showError("Cannot borrow", ex.getMessage());
        } catch (MemberNotFoundException ex) {
            showError("Unknown member", ex.getMessage());
        }
    }

    private void onReturn() {
        String itemId = selectedItemId();
        if (itemId == null) return;

        try {
            controller.giveBack(itemId);
            setStatus(itemId + " returned");
            refreshTable();

        } catch (DataAccessException ex) {
            showError("Database Error", ex.getMessage());
        } catch (ItemNotAvailableException ex) {
            showError("Cannot return", ex.getMessage());
        }
    }

    private String selectedItemId() {
        int row = table.getSelectedRow();

        if (row < 0) {
            JOptionPane.showMessageDialog(
                    this,
                    "Select a row in the table first.",
                    "Nothing selected",
                    JOptionPane.INFORMATION_MESSAGE
            );
            return null;
        }

        return (String) tableModel.getValueAt(row, 0);
    }

    private void showError(String title, String message) {
        JOptionPane.showMessageDialog(
                this,
                message,
                title,
                JOptionPane.WARNING_MESSAGE
        );

        setStatus(title + ": " + message);
    }

    private void setStatus(String text) {
        statusLabel.setText(" " + text);
    }

    private void loadMembers() {
        memberBox.removeAllItems();

        for (Member m : controller.getMembers()) {
            memberBox.addItem(m.getMemberId() + " - " + m.getName());
        }
    }

    private void refreshTable() {
        tableModel.setRowCount(0);

        for (LibraryItem item : controller.search(searchField.getText())) {
            tableModel.addRow(new Object[]{
                    item.getId(),
                    item.getTitle(),
                    item.getClass().getSimpleName(),
                    detailOf(item),
                    item.isBorrowed()
                            ? "On loan: " + item.getBorrower().getName()
                            : "Available"
            });
        }
    }

    private String detailOf(LibraryItem item) {
        if (item instanceof Book b) return b.getAuthor();
        if (item instanceof DVD d) return d.getDurationMinutes() + " min";
        if (item instanceof Magazine m) return "Issue " + m.getIssueNumber();
        return "";
    }
}
