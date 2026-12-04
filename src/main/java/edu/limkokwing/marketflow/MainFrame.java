package edu.limkokwing.marketflow;

import javax.swing.*;
import javax.swing.event.*;
import javax.swing.table.TableRowSorter;
import java.awt.*;
import java.awt.event.*;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.function.Consumer;
import static edu.limkokwing.marketflow.Domain.*;

/** All UI mutations are on Swing's EDT; database work executes in SwingWorker. */
public final class MainFrame extends JFrame {
    private static final Color CANVAS = new Color(243, 246, 250);
    private static final Color NAVY = new Color(24, 42, 62);
    private static final Color TEAL = new Color(18, 105, 125);
    private static final Color INK = new Color(28, 43, 61);
    private static final Color MUTED = new Color(104, 120, 139);
    private static final Color LINE = new Color(220, 228, 236);
    private final Store store;
    private final Cart cart = new Cart();
    final JTabbedPane tabs = new JTabbedPane();
    final Tables.Products productModel = new Tables.Products();
    final Tables.CartLines cartModel = new Tables.CartLines();
    final Tables.Sales salesModel = new Tables.Sales();
    final JTable products = table(productModel,"Product inventory");
    final JTable cartTable = table(cartModel,"Shopping cart");
    final JTable salesTable = table(salesModel,"Sales history");
    final JTextField search = new JTextField(22);
    private final JCheckBox archived = new JCheckBox("Include archived");
    private final JCheckBox lowStock = new JCheckBox("Low stock only");
    private final JComboBox<String> category = new JComboBox<>(new String[]{"All categories"});
    private final JSpinner quantity = new JSpinner(new SpinnerNumberModel(1,1,1_000_000,1));
    final JSpinner discount = new JSpinner(new SpinnerNumberModel(0,0,50,1));
    final JTextField tendered = new JTextField("0.00",9);
    private final JRadioButton cash = new JRadioButton("Cash",true), card = new JRadioButton("Card");
    private final JLabel total = new JLabel("Total: SLE 0.00"), subtotal = new JLabel("Subtotal: SLE 0.00");
    private final JLabel status = new JLabel("Connecting to database…"), overview = new JLabel("Loading inventory…");
    private final JPanel workspace = new JPanel(new BorderLayout(12,12));
    private final TableRowSorter<Tables.Products> sorter = new TableRowSorter<>(productModel);
    private boolean busy;
    private Receipt lastReceipt;
    static final int HISTORY_PAGE_SIZE = 50;
    private final java.util.Deque<Long> historyCursors = new java.util.ArrayDeque<>();
    private long historyCursor;
    private boolean hasOlderSales;
    private final JLabel historySummary = new JLabel("Loading sales history…");
    private JButton olderSales, newerSales;

    public MainFrame(Store store) {
        super("MarketFlow | Retail Point of Sale"); this.store=store;
        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
        setMinimumSize(new Dimension(1000,680)); setSize(1240,800); setLocationRelativeTo(null);
        workspace.setBackground(CANVAS);
        workspace.setBorder(BorderFactory.createEmptyBorder(18,22,14,22));
        JLabel title=new JLabel("MARKETFLOW"); title.setFont(new Font("SansSerif",Font.BOLD,25)); title.setForeground(Color.WHITE);
        JLabel descriptor=new JLabel("RETAIL OPERATIONS  /  POINT OF SALE");
        descriptor.setFont(new Font("SansSerif",Font.BOLD,10)); descriptor.setForeground(new Color(180,205,218));
        JPanel brand=new JPanel(); brand.setOpaque(false); brand.setLayout(new BoxLayout(brand,BoxLayout.Y_AXIS));
        brand.add(title); brand.add(Box.createVerticalStrut(3)); brand.add(descriptor);
        overview.setForeground(new Color(220,232,239));
        JPanel heading=new JPanel(new BorderLayout(8,8)); heading.setBackground(NAVY);
        heading.setBorder(BorderFactory.createEmptyBorder(15,20,14,20));
        heading.add(brand,BorderLayout.NORTH); heading.add(overview,BorderLayout.SOUTH);
        workspace.add(heading,BorderLayout.NORTH);
        tabs.addTab("1  Checkout", new CheckoutPanel().build()); tabs.addTab("2  Sales history", new HistoryPanel().build()); tabs.addTab("3  Help & accessibility", new HelpPanel().build());
        tabs.setBackground(CANVAS); tabs.setForeground(INK); tabs.setOpaque(false);
        workspace.add(tabs,BorderLayout.CENTER); workspace.add(status,BorderLayout.SOUTH); setContentPane(workspace);
        status.setForeground(MUTED);
        status.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createMatteBorder(1,0,0,0,LINE),BorderFactory.createEmptyBorder(9,2,0,2)));
        products.setRowSorter(sorter);
        // Polymorphism: JTable calls getTableCellRendererComponent() on whichever renderer subclass is installed.
        Renderers.MoneyCellRenderer money=new Renderers.MoneyCellRenderer();
        for(JTable t:List.of(products,cartTable,salesTable))t.setDefaultRenderer(BigDecimal.class,money);
        products.getColumnModel().getColumn(6).setCellRenderer(new Renderers.StatusCellRenderer());
        salesTable.setAutoCreateRowSorter(true);
        cartTable.setAutoCreateRowSorter(true);
        search.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e){filter();} public void removeUpdate(DocumentEvent e){filter();} public void changedUpdate(DocumentEvent e){filter();}
        });
        category.addItemListener(e->{if(e.getStateChange()==ItemEvent.SELECTED)filter();});
        lowStock.addItemListener(e->filter()); archived.addActionListener(e->refresh());
        discount.addChangeListener(e->updateCart());
        card.addItemListener(e->tendered.setEnabled(cash.isSelected() && !busy));
        products.addMouseListener(new MouseAdapter(){@Override public void mouseClicked(MouseEvent e){if(e.getClickCount()==2 && !busy)addSelected();}});
        addWindowListener(new WindowAdapter(){@Override public void windowClosing(WindowEvent e){
            if(busy){message("Please wait for the current operation to finish.");return;}
            if(cart.lines().isEmpty() || JOptionPane.showConfirmDialog(MainFrame.this,"Discard the current cart and exit?","Exit",JOptionPane.YES_NO_OPTION)==JOptionPane.YES_OPTION)dispose();
        }});
        shortcut("control F","focus-search",()->{tabs.setSelectedIndex(0);search.requestFocusInWindow();});
        shortcut("F5","refresh",()->{if(!busy)refresh();});
        shortcut("control ENTER","complete-sale",()->{if(!busy)completeSale();});
        shortcut("alt 1","checkout-tab",()->tabs.setSelectedIndex(0)); shortcut("alt 2","history-tab",()->tabs.setSelectedIndex(1));
        accessible(search,"Search products","Filter by product name or SKU; Control F focuses search.");
        accessible(category,"Category filter","Select a product category."); accessible(quantity,"Quantity","Number of units to add.");
        accessible(discount,"Discount percentage","Between zero and fifty percent."); accessible(tendered,"Cash tendered","Amount received from customer in SLE.");
        accessible(status,"Operation status","Reports database and validation outcomes."); accessible(tabs,"Workspace sections","Use Alt 1 and Alt 2 to switch sections.");
        refresh();
    }
    private JPanel checkoutPanel() {
        JPanel catalog=new JPanel(new BorderLayout(8,8));
        catalog.setBackground(Color.WHITE); catalog.setBorder(cardBorder());
        JPanel filters=new JPanel(new FlowLayout(FlowLayout.LEFT,8,0)); filters.setBackground(Color.WHITE);
        JLabel label=new JLabel("Search");label.setLabelFor(search); filters.add(label); filters.add(search); filters.add(category);
        JPanel options=new JPanel(new FlowLayout(FlowLayout.LEFT)); options.setBackground(Color.WHITE); options.add(lowStock);options.add(archived);
        JPanel top=new JPanel(new BorderLayout());top.setBackground(Color.WHITE);top.add(filters,BorderLayout.NORTH);top.add(options,BorderLayout.SOUTH);
        catalog.add(top,BorderLayout.NORTH); catalog.add(new JScrollPane(products),BorderLayout.CENTER);
        JPanel actions=new JPanel(new FlowLayout(FlowLayout.LEFT)); actions.setBackground(Color.WHITE);
        actions.add(labelFor("Qty",quantity));actions.add(quantity); actions.add(primary("Add to cart",KeyEvent.VK_A,this::addSelected));
        actions.add(primary("New product",KeyEvent.VK_N,()->editProduct(null)));
        actions.add(button("Edit",KeyEvent.VK_E,()->{Product p=selectedProduct();if(p!=null)editProduct(p);}));
        actions.add(danger("Archive",KeyEvent.VK_R,this::archiveSelected));actions.add(button("Refresh",KeyEvent.VK_F, this::refresh));
        catalog.add(actions,BorderLayout.SOUTH);
        JPanel basket=new JPanel(new BorderLayout(8,8));
        basket.setBackground(Color.WHITE); basket.setBorder(cardBorder());
        JLabel title=new JLabel("CURRENT SALE");title.setFont(title.getFont().deriveFont(Font.BOLD,16f));title.setForeground(NAVY);basket.add(title,BorderLayout.NORTH);
        basket.add(new JScrollPane(cartTable),BorderLayout.CENTER);
        JPanel pay=new JPanel(new GridLayout(0,1,4,8)); pay.setBackground(Color.WHITE);
        JPanel remove=new JPanel(new FlowLayout(FlowLayout.LEFT)); remove.setBackground(Color.WHITE);
        remove.add(danger("Remove item",KeyEvent.VK_M,()->{int r=cartTable.getSelectedRow();if(r>=0){cart.remove(cartModel.row(cartTable.convertRowIndexToModel(r)).product().id());updateCart();}else message("Select a cart item first.");}));
        remove.add(danger("Clear cart",KeyEvent.VK_L,()->{if(cart.lines().isEmpty() || JOptionPane.showConfirmDialog(this,"Clear all cart items?","Clear cart",JOptionPane.YES_NO_OPTION)==JOptionPane.YES_OPTION){cart.clear();updateCart();}}));
        pay.add(remove);pay.add(subtotal);
        JPanel discountRow=new JPanel(new FlowLayout(FlowLayout.LEFT));discountRow.setBackground(Color.WHITE);discountRow.add(labelFor("Discount %",discount));discountRow.add(discount);pay.add(discountRow);
        total.setFont(new Font("SansSerif",Font.BOLD,23));total.setForeground(NAVY);pay.add(total);
        JPanel method=new JPanel(new FlowLayout(FlowLayout.LEFT));method.setBackground(Color.WHITE);ButtonGroup group=new ButtonGroup();group.add(cash);group.add(card);method.add(cash);method.add(card);method.add(labelFor("Tendered SLE",tendered));method.add(tendered);pay.add(method);
        pay.add(primary("Complete sale  /  Ctrl+Enter",KeyEvent.VK_C,this::completeSale));
        basket.add(pay,BorderLayout.SOUTH);
        JSplitPane split=new JSplitPane(JSplitPane.HORIZONTAL_SPLIT,catalog,basket);split.setResizeWeight(0.60);split.setDividerLocation(700);
        split.setBorder(null);split.setOpaque(false);split.setDividerSize(10);split.setBackground(CANVAS);
        JPanel panel=new JPanel(new BorderLayout());panel.setBackground(CANVAS);panel.add(split);return panel;
    }
    private JComponent historyContent() {
        JPanel panel=new JPanel(new BorderLayout(12,12)); panel.setBackground(CANVAS);
        accessible(historySummary,"History page status","Current page and number of loaded sales. Refresh returns to newest sales.");
        panel.add(historySummary,BorderLayout.NORTH);
        panel.add(new JScrollPane(salesTable),BorderLayout.CENTER);
        return panel;
    }
    private JComponent historyActions() {
        JPanel actions=new JPanel(new FlowLayout(FlowLayout.LEFT));
        actions.add(primary("View receipt",KeyEvent.VK_V,()->{int r=salesTable.getSelectedRow();if(r<0){message("Select a sale first.");return;}long id=salesModel.row(salesTable.convertRowIndexToModel(r)).id();work(()->store.receipt(id),this::showReceipt);}));
        actions.add(button("Export page CSV",KeyEvent.VK_X,this::exportSales)); actions.add(button("Refresh history",KeyEvent.VK_H,this::refresh));
        newerSales=button("Newer sales",KeyEvent.VK_W,this::newerHistory);
        olderSales=button("Older sales",KeyEvent.VK_O,this::olderHistory);
        newerSales.setEnabled(false);olderSales.setEnabled(false);actions.add(newerSales);actions.add(olderSales);
        return actions;
    }
    void olderHistory() {
        if(busy || !hasOlderSales || salesModel.getRowCount()==0)return;
        long cursor=salesModel.row(salesModel.getRowCount()-1).id();
        work(()->store.salesPage(cursor,HISTORY_PAGE_SIZE),page->{historyCursors.push(historyCursor);historyCursor=cursor;showHistory(page);});
    }
    void newerHistory() {
        if(busy || historyCursors.isEmpty())return;
        long cursor=historyCursors.peek();
        work(()->store.salesPage(cursor,HISTORY_PAGE_SIZE),page->{historyCursors.pop();historyCursor=cursor;showHistory(page);});
    }
    private void showHistory(Store.SalesPage page) {
        salesModel.setRows(page.rows());hasOlderSales=page.hasOlder();
        historySummary.setText("Page "+(historyCursors.size()+1)+" • "+page.rows().size()+" sales • Newest first by default • Export saves this page only");
        historyButtons();status.setText("Sales history loaded. Refresh history returns to the newest page.");
    }
    private void historyButtons(){if(olderSales!=null){olderSales.setEnabled(!busy&&hasOlderSales);newerSales.setEnabled(!busy&&!historyCursors.isEmpty());}}
    private JComponent helpContent() {
        JTextArea help=new JTextArea("MARKETFLOW — QUICK GUIDE\n\n1. Search or filter products. Select a row, choose quantity, and Add to cart.\n2. Choose discount and Cash or Card. For cash, enter the amount received.\n3. Complete sale. Stock and receipt are saved in one database transaction.\n4. Use Sales history to re-open old receipts or export CSV.\n5. New product / Edit manage inventory; Archive preserves past receipts.\n\nKEYBOARD\nCtrl+F: Search    F5: Refresh    Ctrl+Enter: Checkout\nAlt+1: Checkout tab    Alt+2: Sales history\nTab / Shift+Tab: Move focus    Space: Toggle checkbox/radio button\nUse button mnemonics with Alt and the underlined letter (platform dependent).\n\nACCESSIBILITY & OPENNESS\nNamed Swing accessible contexts, visible focus, scalable fonts, high contrast,\nkeyboard-operable tables and forms. Status messages do not rely on color.\nNo customer personal data is collected. Source is MIT licensed.\n\nThis is an academic, single-operator POS, not a production payment processor.\nCard is a recorded payment method only; no card data is collected or charged.\nDiscount is a demonstration policy; taxes are not calculated.\nDatabase credentials stay on your computer. See docs/ for details.");
        help.setEditable(false);help.setLineWrap(true);help.setWrapStyleWord(true);help.setBackground(Color.WHITE);help.setForeground(INK);help.setBorder(BorderFactory.createEmptyBorder(20,20,20,20));accessible(help,"User guide","Application instructions and accessibility shortcuts.");
        return new JScrollPane(help);
    }
    private JComponent accessibilityOptions() {
        JPanel options=new JPanel(new FlowLayout(FlowLayout.LEFT)); options.setBackground(CANVAS);
        JCheckBox contrast=new JCheckBox("High contrast");contrast.addItemListener(e->{Color bg=contrast.isSelected()?Color.BLACK:new Color(245,247,250),fg=contrast.isSelected()?Color.WHITE:new Color(22,38,53);recolor(workspace,bg,fg);});
        JComboBox<String> scale=new JComboBox<>(new String[]{"Standard text","Large text","Extra large text"});scale.addActionListener(e->{resizeFonts(workspace,scale.getSelectedIndex()==0?14:scale.getSelectedIndex()==1?17:20);revalidate();});
        accessible(scale,"Text size","Choose standard, large or extra large text.");
        options.add(contrast);options.add(scale);return options;
    }
    private void filter() {
        String term=search.getText().trim().toLowerCase(java.util.Locale.ROOT);Object selected=category.getSelectedItem();
        sorter.setRowFilter(new RowFilter<>(){public boolean include(Entry<? extends Tables.Products,? extends Integer> entry){
            Product p=productModel.row(entry.getIdentifier());return (p.sku()+" "+p.name()).toLowerCase(java.util.Locale.ROOT).contains(term)
                && (selected==null || selected.equals("All categories") || selected.equals(p.category())) && (!lowStock.isSelected() || p.stock()<=p.reorderLevel());
        }});
    }
    private Product selectedProduct() {int r=products.getSelectedRow();if(r<0){message("Select a product first.");return null;}return productModel.row(products.convertRowIndexToModel(r));}
    void addSelected() { try {quantity.commitEdit();Product p=selectedProduct();if(p!=null){cart.add(p,(int)quantity.getValue());updateCart();status.setText("Added "+p.name()+" to cart.");}}catch(Exception e){error(e);} }
    private void updateCart() {cartModel.setRows(cart.lines());subtotal.setText("Subtotal: SLE "+cart.subtotal());total.setText("Total: SLE "+cart.total((int)discount.getValue()));}
    private void archiveSelected() {Product p=selectedProduct();if(p!=null && JOptionPane.showConfirmDialog(this,"Archive "+p.name()+"? Historical receipts remain available.","Archive product",JOptionPane.YES_NO_OPTION)==JOptionPane.YES_OPTION)work(()->{store.archive(p.id());return true;},v->refresh());}
    private void editProduct(Product p) {
        JTextField sku=new JTextField(p==null?"":p.sku()), name=new JTextField(p==null?"":p.name()), cat=new JTextField(p==null?"General":p.category()), price=new JTextField(p==null?"0.00":p.price().toPlainString());
        JSpinner stock=new JSpinner(new SpinnerNumberModel(p==null?0:p.stock(),0,1_000_000,1)), reorder=new JSpinner(new SpinnerNumberModel(p==null?5:p.reorderLevel(),0,1_000_000,1));
        JCheckBox active=new JCheckBox("Active / available for sale",p==null||p.active());
        JPanel form=new JPanel(new GridLayout(0,2,12,12));
        addField(form,"SKU",sku);addField(form,"Product name",name);addField(form,"Category",cat);addField(form,"Price (SLE)",price);addField(form,"Stock units",stock);addField(form,"Reorder level",reorder);form.add(new JLabel("Availability"));form.add(active);
        while(JOptionPane.showConfirmDialog(this,form,p==null?"New product":"Edit product",JOptionPane.OK_CANCEL_OPTION,JOptionPane.PLAIN_MESSAGE)==JOptionPane.OK_OPTION){
            try {stock.commitEdit();reorder.commitEdit();Product value=new Product(p==null?0:p.id(),sku.getText(),name.getText(),cat.getText(),new BigDecimal(price.getText().trim()),(int)stock.getValue(),(int)reorder.getValue(),active.isSelected());
                work(()->{store.save(value,p);return true;},v->refresh());return;
            }catch(Exception e){error(e);}
        }
    }
    void completeSale() {
        try {discount.commitEdit();if(cart.lines().isEmpty())throw new IllegalArgumentException("Add at least one product before checkout.");
            Payment payment=cash.isSelected()?Payment.CASH:Payment.CARD;
            BigDecimal amount=payment==Payment.CASH?money(new BigDecimal(tendered.getText().trim())):cart.total((int)discount.getValue());
            if(amount.compareTo(cart.total((int)discount.getValue()))<0)throw new IllegalArgumentException("Cash tendered is less than the total.");
            if(JOptionPane.showConfirmDialog(this,"Save this sale for SLE "+cart.total((int)discount.getValue())+" using "+payment+"?","Confirm checkout",JOptionPane.YES_NO_OPTION)!=JOptionPane.YES_OPTION)return;
            List<Line> snapshot=cart.lines();int percent=(int)discount.getValue();
            work(()->store.checkout(snapshot,percent,payment,amount),receipt->{lastReceipt=receipt;cart.clear();discount.setValue(0);tendered.setText("0.00");updateCart();refresh();showReceipt(receipt);});
        }catch(Exception e){error(e);}
    }
    private void showReceipt(Receipt receipt) {
        JTextArea text=new JTextArea(receipt.text(),22,65);text.setFont(new Font("Monospaced",Font.PLAIN,13));text.setEditable(false);text.setCaretPosition(0);accessible(text,"Receipt details","Persisted sale items, totals and change.");
        JDialog dialog=new JDialog(this,"Receipt #"+receipt.sale().id(),false);dialog.setLayout(new BorderLayout(8,8));dialog.add(new JScrollPane(text));
        JPanel actions=new JPanel(new FlowLayout(FlowLayout.RIGHT));
        actions.add(button("Save TXT",KeyEvent.VK_S,()->saveText(receipt.text(),"receipt-"+receipt.sale().id()+".txt")));
        actions.add(button("Print",KeyEvent.VK_P,()->{try{text.print();}catch(Exception e){error(e);}}));
        actions.add(button("Close",KeyEvent.VK_O,dialog::dispose));dialog.add(actions,BorderLayout.SOUTH);dialog.pack();dialog.setLocationRelativeTo(this);dialog.setVisible(true);
    }
    private void exportSales() {
        StringBuilder csv=new StringBuilder("Receipt,Date,Subtotal,DiscountPercent,Total,Payment,Tendered,Change\r\n");
        for(int i=0;i<salesModel.getRowCount();i++){Sale s=salesModel.row(i);csv.append(s.id()).append(',').append(s.createdAt()).append(',').append(s.subtotal()).append(',').append(s.discountPercent()).append(',').append(s.total()).append(',').append(s.payment()).append(',').append(s.tendered()).append(',').append(s.change()).append("\r\n");}
        saveText(csv.toString(),"marketflow-sales.csv");
    }
    private void saveText(String text,String name) {
        JFileChooser chooser=new JFileChooser();chooser.setSelectedFile(new java.io.File(name));
        if(chooser.showSaveDialog(this)==JFileChooser.APPROVE_OPTION){java.nio.file.Path path=chooser.getSelectedFile().toPath();
            if(Files.exists(path) && JOptionPane.showConfirmDialog(this,"Replace existing file?","Overwrite",JOptionPane.YES_NO_OPTION)!=JOptionPane.YES_OPTION)return;
            work(()->{Files.writeString(path,text,StandardCharsets.UTF_8);return true;},v->status.setText("Saved "+path.getFileName()));
        }
    }
    private record Snapshot(List<Product> products,Store.SalesPage sales) {}
    public void refresh() {
        if(busy)return;boolean include=archived.isSelected();Object previous=category.getSelectedItem();
        work(()->new Snapshot(store.products(include),store.salesPage(0,HISTORY_PAGE_SIZE)),data->{productModel.setRows(data.products());historyCursors.clear();historyCursor=0;showHistory(data.sales());
            category.removeAllItems();category.addItem("All categories");data.products().stream().map(Product::category).distinct().sorted().forEach(category::addItem);
            category.setSelectedItem(previous);if(category.getSelectedIndex()<0)category.setSelectedIndex(0);filter();
            long active=data.products().stream().filter(Product::active).count(),low=data.products().stream().filter(p->p.active()&&p.stock()<=p.reorderLevel()).count();
            overview.setText(active+" active products  •  "+low+" need restocking  •  SLE currency  •  MySQL persistence");
            status.setText("Database connected. Inventory and latest sales loaded.");});
    }
    private <T> void work(Callable<T> job,Consumer<T> success) {
        if(busy)return;busy=true;enableTree(workspace,false);status.setText("Working… Please wait.");
        new SwingWorker<T,Void>(){protected T doInBackground()throws Exception{return job.call();}
            protected void done(){busy=false;enableTree(workspace,true);tendered.setEnabled(cash.isSelected());try{success.accept(get());}catch(Exception e){Throwable cause=e.getCause()==null?e:e.getCause();error(cause);}finally{historyButtons();}}
        }.execute();
    }
    private void error(Throwable e) {
        String text=e.getMessage()==null?e.getClass().getSimpleName():e.getMessage();
        if(e instanceof java.sql.SQLIntegrityConstraintViolationException)text="SKU already exists or a database constraint was violated. Use a unique SKU and valid values.";
        else if(e instanceof java.sql.SQLException) {
            String detail=text.toLowerCase(java.util.Locale.ROOT);
            text=(detail.contains("connection refused")||detail.contains("communications link failure")
                ?"MarketFlow cannot reach MySQL. Run scripts/setup.ps1 (Windows) or bash scripts/setup.sh (macOS/Linux), then retry. "
                :"Database operation failed. Check Docker/database and config.properties. ")+text;
        }
        status.setText("Error: "+text);JOptionPane.showMessageDialog(this,text,"Operation not completed",JOptionPane.ERROR_MESSAGE);
    }
    private void message(String text){status.setText(text);JOptionPane.showMessageDialog(this,text,"MarketFlow",JOptionPane.INFORMATION_MESSAGE);}
    private JButton button(String text,int mnemonic,Runnable action){return wire(new PosButton.NeutralButton(text,mnemonic),action);}
    private JButton primary(String text,int mnemonic,Runnable action){return wire(new PosButton.PrimaryButton(text,mnemonic),action);}
    private JButton danger(String text,int mnemonic,Runnable action){return wire(new PosButton.DangerButton(text,mnemonic),action);}
    private JButton wire(PosButton button,Runnable action){button.addActionListener(e->{if(!busy)action.run();});return button;}
    private void shortcut(String key,String name,Runnable action){getRootPane().getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke(key),name);getRootPane().getActionMap().put(name,new AbstractAction(){public void actionPerformed(ActionEvent e){action.run();}});}
    private static JTable table(javax.swing.table.TableModel model,String name){
        JTable table=new JTable(model);table.setRowHeight(36);table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setFillsViewportHeight(true);table.setShowVerticalLines(false);table.setShowHorizontalLines(true);
        table.setGridColor(new Color(235,239,244));table.setIntercellSpacing(new Dimension(0,1));
        table.setBackground(Color.WHITE);table.setForeground(INK);table.setSelectionBackground(TEAL);table.setSelectionForeground(Color.WHITE);
        table.setRowMargin(0);table.getTableHeader().setReorderingAllowed(false);
        table.getTableHeader().setPreferredSize(new Dimension(0,38));
        table.getTableHeader().setBackground(new Color(235,240,246));
        table.getTableHeader().setForeground(new Color(60,76,95));
        table.getTableHeader().setFont(table.getTableHeader().getFont().deriveFont(Font.BOLD,12f));
        accessible(table,name,"Use arrow keys to select a row.");return table;
    }
    private static javax.swing.border.Border cardBorder(){
        return BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(LINE),BorderFactory.createEmptyBorder(14,14,14,14));
    }
    private static void accessible(JComponent c,String name,String description){c.getAccessibleContext().setAccessibleName(name);c.getAccessibleContext().setAccessibleDescription(description);}
    private static JLabel labelFor(String name,JComponent field){JLabel label=new JLabel(name);label.setLabelFor(field);return label;}
    private static void addField(JPanel panel,String name,JComponent field){JLabel label=new JLabel(name);label.setLabelFor(field);accessible(field,name,"Enter "+name);panel.add(label);panel.add(field);}
    private static void enableTree(Component c,boolean enabled){c.setEnabled(enabled);if(c instanceof Container box)for(Component child:box.getComponents())enableTree(child,enabled);}
    private static void recolor(Component c,Color bg,Color fg){c.setBackground(bg);c.setForeground(fg);if(c instanceof JTable t){t.getTableHeader().setBackground(bg);t.getTableHeader().setForeground(fg);}if(c instanceof Container box)for(Component child:box.getComponents())recolor(child,bg,fg);}
    private static void resizeFonts(Component c,int size){
        if(c instanceof JComponent j && c.getFont()!=null){
            Font base=(Font)j.getClientProperty("marketflow.baseFont");
            if(base==null){base=c.getFont();j.putClientProperty("marketflow.baseFont",base);}
            c.setFont(base.deriveFont(base.getSize2D()*size/14f));
        }
        if(c instanceof JTable t){t.setRowHeight(size+18);resizeFonts(t.getTableHeader(),size);}
        if(c instanceof Container box)for(Component child:box.getComponents())resizeFonts(child,size);
    }

    /** Checkout tab: overrides createContent() only, so it inherits the default (no) footer. */
    private final class CheckoutPanel extends PosPanel {
        CheckoutPanel(){super("Checkout","Search products, build the cart and complete a sale.");}
        @Override protected JComponent createContent(){return checkoutPanel();}
    }
    /** Sales history tab: overrides both createContent() and createFooter(). */
    private final class HistoryPanel extends PosPanel {
        HistoryPanel(){super("Sales history","Browse saved sales, re-open receipts and export CSV.");}
        @Override protected JComponent createContent(){return historyContent();}
        @Override protected JComponent createFooter(){return historyActions();}
    }
    /** Help tab: the footer holds the high-contrast and text-size options. */
    private final class HelpPanel extends PosPanel {
        HelpPanel(){super("Help and accessibility","User guide, keyboard shortcuts, high contrast and text size.");}
        @Override protected JComponent createContent(){return helpContent();}
        @Override protected JComponent createFooter(){return accessibilityOptions();}
    }
    boolean isBusy(){return busy;} Receipt lastReceipt(){return lastReceipt;}
}