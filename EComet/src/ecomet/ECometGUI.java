package ecomet;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class ECometGUI extends JFrame {
    /**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	private final ProductDAO productDAO = new ProductDAO();
    private final OrderDAO orderDAO = new OrderDAO();
    private final Cart cart = Cart.getInstance();
    private final User currentUser; // NEW

    private JTable productTable;
    private DefaultTableModel productModel;
    private JTextArea cartArea;
    private JButton addToCartBtn, checkoutBtn, refreshBtn;

    // NEW constructor that accepts a logged-in user
    public ECometGUI(User user) {
        super("E-Comet - Cart Management");
        this.currentUser = user;
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(900, 620);
        setLocationRelativeTo(null);
    }

    public void init() throws AppException {
        JPanel main = new JPanel(new BorderLayout(8,8));
        productModel = new DefaultTableModel(new Object[]{"ID", "Name", "Price", "Stock"}, 0) {
            /**
			 * 
			 */
			private static final long serialVersionUID = 1L;

			public boolean isCellEditable(int r, int c) { return false; }
        };
        productTable = new JTable(productModel);
        JScrollPane productScroll = new JScrollPane(productTable);

        loadProducts();

        JPanel right = new JPanel(new BorderLayout(8,8));
        cartArea = new JTextArea(12, 28);
        cartArea.setEditable(false);
        right.add(new JScrollPane(cartArea), BorderLayout.CENTER);

        // welcome label showing current user
        String uname = currentUser != null ? currentUser.getUsername() : "guest";
        JLabel welcome = new JLabel("Welcome, " + uname + "    ");
        welcome.setBorder(BorderFactory.createEmptyBorder(6,6,6,6));
        right.add(welcome, BorderLayout.NORTH);

        JPanel controls = new JPanel();
        addToCartBtn = new JButton("Add to Cart");
        checkoutBtn = new JButton("Checkout");
        refreshBtn = new JButton("Refresh");
        controls.add(addToCartBtn);
        controls.add(checkoutBtn);
        controls.add(refreshBtn);
        right.add(controls, BorderLayout.SOUTH);

        main.add(productScroll, BorderLayout.CENTER);
        main.add(right, BorderLayout.EAST);
        add(main);

        // Actions
        addToCartBtn.addActionListener(e -> onAddToCart());
        checkoutBtn.addActionListener(e -> onCheckout());
        refreshBtn.addActionListener(e -> {
            try { loadProducts(); } catch (AppException ex) { showError(ex); }
        });

        // Start autosave thread
        Thread saver = new Thread(new CartAutoSaver(cart));
        saver.setDaemon(true);
        saver.start();

        // update cart area periodically via Swing Timer
        Timer t = new Timer(700, ev -> refreshCartArea());
        t.start();

        setVisible(true);
    }

    private void loadProducts() throws AppException {
        productModel.setRowCount(0);
        List<Product> list = productDAO.findAll();
        for (Product p : list) {
            productModel.addRow(new Object[]{p.getId(), p.getName(), p.getPrice(), p.getStock()});
        }
    }

    private void onAddToCart() {
        int r = productTable.getSelectedRow();
        if (r == -1) { JOptionPane.showMessageDialog(this, "Select a product first"); return; }
        int id = (int) productModel.getValueAt(r, 0);
        try {
            Product p = productDAO.findById(id);
            if (p == null) { showError(new AppException("Product not found")); return; }
            String qtyStr = JOptionPane.showInputDialog(this, "Quantity:", "1");
            if (qtyStr == null) return;
            int qty = Integer.parseInt(qtyStr.trim());
            if (qty <= 0) { JOptionPane.showMessageDialog(this, "Invalid qty"); return; }
            // Optional stock check (simple)
            if (qty > p.getStock()) {
                JOptionPane.showMessageDialog(this, "Only " + p.getStock() + " left in stock.");
                return;
            }
            cart.addToCart(new CartItem(p, qty));
            refreshCartArea();
        } catch (AppException | NumberFormatException ex) {
            showError(ex);
        }
    }

    private void onCheckout() {
        try {
            if (cart.isEmpty()) { JOptionPane.showMessageDialog(this, "Cart is empty"); return; }
            int userId = currentUser != null ? currentUser.getId() : 1; // use logged-in user
            orderDAO.createOrder(userId, cart);
            cart.clear();
            refreshCartArea();
            loadProducts(); // refresh stock
            JOptionPane.showMessageDialog(this, "Order placed successfully!");
        } catch (AppException ex) {
            showError(ex);
        }
    }

    private void refreshCartArea() {
        StringBuilder sb = new StringBuilder();
        double total = 0;
        for (CartItem it : cart.getItems()) {
            sb.append(it.getProduct().getName())
              .append(" x").append(it.getQty())
              .append(" = ").append(it.getQty() * it.getProduct().getPrice())
              .append("\n");
            total += it.getQty() * it.getProduct().getPrice();
        }
        sb.append("\nTotal: ").append(total);
        cartArea.setText(sb.toString());
    }

    private void showError(Exception ex) {
        ex.printStackTrace();
        JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
    }
}
