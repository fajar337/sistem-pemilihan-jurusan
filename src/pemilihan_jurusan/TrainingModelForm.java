package pemilihan_jurusan;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.util.*;
import java.sql.*;
import java.io.*;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

/**
 * Training Model C4.5 Manual (Tanpa WEKA)
 * Skripsi-friendly
 */
public class TrainingModelForm extends javax.swing.JFrame {

    public TrainingModelForm() {
        initComponents();
        initButtonGroup();
    }
    private void initButtonGroup() {
    bgTrainingOption.add(rbFullTraining);
    bgTrainingOption.add(rbSplit);
    }    
      /* ======================
       ===== DATA MODEL =====
       ====================== */

    class DataRecord {
        Map<String, String> attributes = new HashMap<>();
        String label;
    }

    class TreeNode {
        String attribute;
        String label;
        Map<String, TreeNode> children = new HashMap<>();

        boolean isLeaf() {
            return label != null;
        }
    }

    /* ======================
       ===== DATASET =========
       ====================== */

    private List<DataRecord> getDatasetFromTable(String labelColumn) {
        List<DataRecord> data = new ArrayList<>();
        DefaultTableModel model = (DefaultTableModel) tblDataset.getModel();

        for (int i = 0; i < model.getRowCount(); i++) {
            DataRecord r = new DataRecord();
            for (int j = 0; j < model.getColumnCount(); j++) {
                String col = model.getColumnName(j);
                String val = model.getValueAt(i, j) != null
                        ? model.getValueAt(i, j).toString().trim()
                        : "";

                if (col.equals(labelColumn)) r.label = val;
                else r.attributes.put(col, val);
            }
            data.add(r);
        }
        return data;
    }

    /* ======================
       ===== ENTROPY =========
       ====================== */

    private double entropy(List<DataRecord> data) {
        Map<String, Integer> count = new HashMap<>();
        for (DataRecord d : data)
            count.put(d.label, count.getOrDefault(d.label, 0) + 1);

        double e = 0;
        for (int c : count.values()) {
            double p = (double) c / data.size();
            e -= p * (Math.log(p) / Math.log(2));
        }
        return e;
    }

    private double informationGain(List<DataRecord> data, String attr) {
        double total = entropy(data);
        Map<String, List<DataRecord>> split = new HashMap<>();

        for (DataRecord d : data)
            split.computeIfAbsent(d.attributes.get(attr), k -> new ArrayList<>()).add(d);

        double rem = 0;
        for (List<DataRecord> s : split.values())
            rem += ((double) s.size() / data.size()) * entropy(s);

        return total - rem;
    }

    private double splitInfo(List<DataRecord> data, String attr) {
        Map<String, Integer> count = new HashMap<>();
        for (DataRecord d : data)
            count.put(d.attributes.get(attr),
                    count.getOrDefault(d.attributes.get(attr), 0) + 1);

        double si = 0;
        for (int c : count.values()) {
            double p = (double) c / data.size();
            si -= p * (Math.log(p) / Math.log(2));
        }
        return si;
    }

    private double gainRatio(List<DataRecord> data, String attr) {
        double si = splitInfo(data, attr);
        return si == 0 ? 0 : informationGain(data, attr) / si;
    }

    private String bestAttribute(List<DataRecord> data) {
        String best = null;
        double max = -1;

        for (String attr : data.get(0).attributes.keySet()) {
            double gr = gainRatio(data, attr);
            if (!Double.isNaN(gr) && gr > max) {
                max = gr;
                best = attr;
            }
        }
        return best;
    }

    /* ======================
       ===== TREE ============
       ====================== */

    private boolean isHomogeneous(List<DataRecord> data) {
        String lbl = data.get(0).label;
        for (DataRecord d : data)
            if (!lbl.equals(d.label)) return false;
        return true;
    }

    private String majorityLabel(List<DataRecord> data) {
        Map<String, Integer> c = new HashMap<>();
        for (DataRecord d : data)
            c.put(d.label, c.getOrDefault(d.label, 0) + 1);

        return Collections.max(c.entrySet(), Map.Entry.comparingByValue()).getKey();
    }

    private TreeNode buildTree(List<DataRecord> data, Set<String> attrs) {
        TreeNode node = new TreeNode();

        if (data.isEmpty()) {
            node.label = "Tidak Diketahui";
            return node;
        }

        if (isHomogeneous(data)) {
            node.label = data.get(0).label;
            return node;
        }

        if (attrs.isEmpty()) {
            node.label = majorityLabel(data);
            return node;
        }

        String best = bestAttribute(data);
        if (best == null) {
            node.label = majorityLabel(data);
            return node;
        }

        node.attribute = best;
        Map<String, List<DataRecord>> split = new HashMap<>();

        for (DataRecord d : data) {
            String v = d.attributes.get(best);
            if (v == null || v.isEmpty()) v = "UNKNOWN";
            split.computeIfAbsent(v, k -> new ArrayList<>()).add(d);
        }

        if (split.size() == 1) {
            node.label = majorityLabel(data);
            return node;
        }

        Set<String> remain = new HashSet<>(attrs);
        remain.remove(best);

        for (String v : split.keySet())
            node.children.put(v, buildTree(split.get(v), remain));

        return node;
    }

    /* ======================
       ===== RULE ============
       ====================== */

    private void generateRules(TreeNode n, String rule, List<String> rules) {
        if (n.isLeaf()) {
            rules.add(rule + " THEN Jurusan = " + n.label);
            return;
        }
        for (String v : n.children.keySet())
            generateRules(n.children.get(v),
                    rule + " IF " + n.attribute + " = " + v,
                    rules);
    }

    /* ======================
       ===== METRIC ==========
       ====================== */

    private String classify(TreeNode n, DataRecord d) {
        if (n.isLeaf()) return n.label;
        TreeNode c = n.children.get(d.attributes.get(n.attribute));
        return c == null ? n.label : classify(c, d);
    }

    private double accuracy(TreeNode t, List<DataRecord> d) {
        int c = 0;
        for (DataRecord r : d)
            if (classify(t, r).equals(r.label)) c++;
        return (double) c / d.size() * 100;
    }

    private double precision(TreeNode t, List<DataRecord> d) {
        int tp = 0, fp = 0;
        for (DataRecord r : d)
            if (classify(t, r).equals(r.label)) tp++;
            else fp++;
        return tp + fp == 0 ? 0 : (double) tp / (tp + fp);
    }

    private double recall(TreeNode t, List<DataRecord> d) {
        int tp = 0, fn = 0;
        for (DataRecord r : d)
            if (classify(t, r).equals(r.label)) tp++;
            else fn++;
        return tp + fn == 0 ? 0 : (double) tp / (tp + fn);
    }

    private double f1(double p, double r) {
        return p + r == 0 ? 0 : 2 * p * r / (p + r);
    }

    /* ======================
       ===== DB SAVE =========
       ====================== */

private void simpanModelDanRule(
        double acc, double prec, double rec, double f1,
        List<String> rules, String deskripsi
) throws SQLException {

    Connection c = DatabaseConnection.getConnection();
    c.setAutoCommit(false); // 🔒 TRANSAKSI

    try {
        // =============================
        // 1️⃣ SIMPAN MODEL
        // =============================
        String sqlModel =
            "INSERT INTO model_training " +
            "(nama_model, algoritma, akurasi, precision_val, recall_val, f1_score, jumlah_rule, deskripsi_model) " +
            "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

        int modelId;

        try (PreparedStatement p = c.prepareStatement(sqlModel, Statement.RETURN_GENERATED_KEYS)) {
            p.setString(1, "Model C4.5 Rekomendasi Jurusan");
            p.setString(2, "C4.5");
            p.setDouble(3, acc);
            p.setDouble(4, prec);
            p.setDouble(5, rec);
            p.setDouble(6, f1);
            p.setInt(7, rules.size());
            p.setString(8, deskripsi);
            p.executeUpdate();

            ResultSet rs = p.getGeneratedKeys();
            if (!rs.next()) {
                throw new SQLException("Gagal mengambil ID model");
            }
            modelId = rs.getInt(1);
        }

        // =============================
        // 2️⃣ SIMPAN RULE
        // =============================
        String sqlRule =
            "INSERT INTO rule_c45 (model_id, rule_text, hasil_jurusan) VALUES (?, ?, ?)";

        try (PreparedStatement p = c.prepareStatement(sqlRule)) {
            for (String r : rules) {
                String hasil = r.substring(r.lastIndexOf("=") + 1).trim();
                p.setInt(1, modelId);
                p.setString(2, r);
                p.setString(3, hasil);
                p.addBatch();
            }
            p.executeBatch();
        }

        c.commit(); // ✅ BERHASIL

    } catch (SQLException ex) {
        c.rollback(); // ❌ GAGAL → BATALKAN SEMUA
        throw ex;
    } finally {
        c.setAutoCommit(true);
    }
}

private void loadCSV(File f) throws Exception {
    BufferedReader br = new BufferedReader(new FileReader(f));
    DefaultTableModel model = new DefaultTableModel();
    String line;
    boolean header = true;

    while ((line = br.readLine()) != null) {
        String[] row = line.split(",");
        if (header) {
            for (String c : row) model.addColumn(c.trim());
            header = false;
        } else {
            model.addRow(row);
        }
    }
    br.close();
    tblDataset.setModel(model);
}

private void loadExcel(File f) throws Exception {
    Workbook wb = new XSSFWorkbook(new FileInputStream(f));
    Sheet sh = wb.getSheetAt(0);
    DefaultTableModel model = new DefaultTableModel();
    boolean header = true;

    for (Row r : sh) {
        Vector<String> row = new Vector<>();
        for (Cell c : r) {
            c.setCellType(CellType.STRING);
            row.add(c.getStringCellValue());
        }
        if (header) {
            for (String h : row) model.addColumn(h);
            header = false;
        } else {
            model.addRow(row);
        }
    }
    wb.close();
    tblDataset.setModel(model);
}

private void loadARFFToTable(File file) {
    try (BufferedReader br = new BufferedReader(new FileReader(file))) {

        DefaultTableModel model = new DefaultTableModel();
        String line;
        boolean dataSection = false;

        while ((line = br.readLine()) != null) {
            line = line.trim();

            if (line.isEmpty() || line.startsWith("%")) continue;

            if (line.toLowerCase().startsWith("@attribute")) {
                String[] parts = line.split("\\s+");
                model.addColumn(parts[1]);
            }

            if (line.toLowerCase().startsWith("@data")) {
                dataSection = true;
                continue;
            }

            if (dataSection && !line.startsWith("@")) {
                model.addRow(line.split(","));
            }
        }

        tblDataset.setModel(model);
    } catch (IOException e) {
        JOptionPane.showMessageDialog(this,
                "Gagal membaca ARFF: " + e.getMessage(),
                "Error", JOptionPane.ERROR_MESSAGE);
    }
}

private void simpanModelKeFile(List<String> rules, double akurasi) {
    JFileChooser chooser = new JFileChooser();
    chooser.setSelectedFile(new File("model_c45.txt"));

    if (chooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
        try (FileWriter fw = new FileWriter(chooser.getSelectedFile())) {

            fw.write("MODEL C4.5 REKOMENDASI JURUSAN\n");
            fw.write("Akurasi : " + String.format("%.2f", akurasi) + " %\n");
            fw.write("Jumlah Rule : " + rules.size() + "\n\n");

            for (String r : rules) {
                fw.write(r + "\n");
            }

            JOptionPane.showMessageDialog(this, "Model berhasil disimpan ke file!");
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this,
                    "Gagal simpan file: " + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        bgTrainingOption = new javax.swing.ButtonGroup();
        btnUploadCSV = new javax.swing.JButton();
        btnUploadARFF = new javax.swing.JButton();
        jScrollPaneDataset = new javax.swing.JScrollPane();
        tblDataset = new javax.swing.JTable();
        lblStatusTraining = new javax.swing.JLabel();
        lblDatasetInfo = new javax.swing.JLabel();
        rbFullTraining = new javax.swing.JRadioButton();
        rbSplit = new javax.swing.JRadioButton();
        txtSplitPersen = new javax.swing.JTextField();
        jLabel1 = new javax.swing.JLabel();
        btnLatihModel = new javax.swing.JButton();
        lblAkurasi = new javax.swing.JLabel();
        lblPrecision = new javax.swing.JLabel();
        lblRecall = new javax.swing.JLabel();
        lblF1 = new javax.swing.JLabel();
        lblJumlahNode = new javax.swing.JLabel();
        lbDeskripsiModel = new javax.swing.JLabel();
        jScrollPaneDeskripsi = new javax.swing.JScrollPane();
        txtDeskripsiModel = new javax.swing.JTextArea();
        btnSimpanDB = new javax.swing.JButton();
        btnSimpanFile = new javax.swing.JButton();
        btnResetModel = new javax.swing.JButton();
        btnTutup = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        btnUploadCSV.setText("Upload Dataset .csv/.xlsx");
        btnUploadCSV.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnUploadCSVActionPerformed(evt);
            }
        });

        btnUploadARFF.setText("Upload Dataset .arff");
        btnUploadARFF.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnUploadARFFActionPerformed(evt);
            }
        });

        tblDataset.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null}
            },
            new String [] {
                "Title 1", "Title 2", "Title 3", "Title 4"
            }
        ));
        jScrollPaneDataset.setViewportView(tblDataset);

        lblStatusTraining.setText("Status : Status Training");

        lblDatasetInfo.setText("Dataset Info : Dataset tersedia / tidak + jumlah data");

        rbFullTraining.setText("Gunakan seluruh dataset untuk training");

        rbSplit.setText("Split dataset");

        jLabel1.setText("%");

        btnLatihModel.setText("Latih Model");
        btnLatihModel.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnLatihModelActionPerformed(evt);
            }
        });

        lblAkurasi.setText("Akurasi : %");

        lblPrecision.setText("Precision : %");

        lblRecall.setText("Recall : %");

        lblF1.setText("F1 Score : %");

        lblJumlahNode.setText("Jumlah Node :");

        lbDeskripsiModel.setText("Deskripsi Model");

        txtDeskripsiModel.setColumns(20);
        txtDeskripsiModel.setRows(5);
        jScrollPaneDeskripsi.setViewportView(txtDeskripsiModel);

        btnSimpanDB.setText("Simpan Model ke DB");
        btnSimpanDB.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnSimpanDBActionPerformed(evt);
            }
        });

        btnSimpanFile.setText("Simpan Model ke File");
        btnSimpanFile.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnSimpanFileActionPerformed(evt);
            }
        });

        btnResetModel.setText("Reset Model");
        btnResetModel.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnResetModelActionPerformed(evt);
            }
        });

        btnTutup.setText("Tutup");
        btnTutup.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnTutupActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(layout.createSequentialGroup()
                                .addComponent(jScrollPaneDataset, javax.swing.GroupLayout.PREFERRED_SIZE, 520, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addGroup(layout.createSequentialGroup()
                                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                                            .addComponent(lblAkurasi, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                            .addComponent(lblPrecision, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                            .addComponent(lblRecall, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                            .addComponent(lblF1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                            .addComponent(lblJumlahNode, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                            .addComponent(rbSplit, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, 98, Short.MAX_VALUE)
                                            .addComponent(lbDeskripsiModel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                        .addComponent(txtSplitPersen, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                        .addComponent(jLabel1)
                                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                            .addComponent(btnLatihModel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                            .addComponent(btnResetModel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                            .addGroup(layout.createSequentialGroup()
                                                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                                                    .addComponent(btnSimpanDB, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                                    .addComponent(btnSimpanFile, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                                                .addGap(0, 0, Short.MAX_VALUE))))
                                    .addComponent(jScrollPaneDeskripsi)
                                    .addGroup(layout.createSequentialGroup()
                                        .addComponent(rbFullTraining)
                                        .addGap(0, 0, Short.MAX_VALUE))))
                            .addGroup(layout.createSequentialGroup()
                                .addComponent(lblDatasetInfo, javax.swing.GroupLayout.PREFERRED_SIZE, 289, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                .addComponent(btnTutup, javax.swing.GroupLayout.PREFERRED_SIZE, 108, javax.swing.GroupLayout.PREFERRED_SIZE)))
                        .addContainerGap())
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(btnUploadCSV)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btnUploadARFF)
                        .addGap(30, 30, 30)
                        .addComponent(lblStatusTraining)
                        .addGap(29, 390, Short.MAX_VALUE))))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnUploadCSV)
                    .addComponent(btnUploadARFF)
                    .addComponent(lblStatusTraining)
                    .addComponent(rbFullTraining))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jScrollPaneDataset, javax.swing.GroupLayout.DEFAULT_SIZE, 374, Short.MAX_VALUE)
                    .addGroup(layout.createSequentialGroup()
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(rbSplit)
                            .addComponent(txtSplitPersen, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel1)
                            .addComponent(btnLatihModel))
                        .addGap(18, 18, 18)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(lblAkurasi)
                            .addComponent(btnSimpanDB))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(lblPrecision)
                            .addComponent(btnSimpanFile))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(lblRecall)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(lblF1)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(lblJumlahNode)
                            .addComponent(btnResetModel))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(lbDeskripsiModel)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jScrollPaneDeskripsi)))
                .addGap(18, 18, 18)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(lblDatasetInfo)
                    .addComponent(btnTutup))
                .addGap(14, 14, 14))
        );

        getAccessibleContext().setAccessibleName("TRAINING MODEL KLASIFIKASI (C4.5) ");

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void btnUploadARFFActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnUploadARFFActionPerformed
    JFileChooser chooser = new JFileChooser();
    chooser.setDialogTitle("Pilih File ARFF");

    if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
        loadARFFToTable(chooser.getSelectedFile());
    }
    }//GEN-LAST:event_btnUploadARFFActionPerformed

    private void btnUploadCSVActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnUploadCSVActionPerformed
        JFileChooser fc = new JFileChooser();
        fc.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter(
                "CSV / Excel", "csv", "xlsx"));

        if (fc.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            try {
                File f = fc.getSelectedFile();
                if (f.getName().endsWith(".csv")) loadCSV(f);
                else loadExcel(f);
                JOptionPane.showMessageDialog(this, "Dataset berhasil dimuat!");
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }//GEN-LAST:event_btnUploadCSVActionPerformed

    private void btnLatihModelActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnLatihModelActionPerformed
        String target = JOptionPane.showInputDialog(this, "Nama kolom TARGET:");
        if (target == null || target.isEmpty()) return;

        List<DataRecord> data = getDatasetFromTable(target);
        data.removeIf(d -> d.label == null || d.label.isEmpty());

        if (data.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Dataset tidak memiliki label!");
            return;
        }

        TreeNode tree = buildTree(data, data.get(0).attributes.keySet());
        List<String> rules = new ArrayList<>();
        generateRules(tree, "", rules);

        double acc = accuracy(tree, data);
        double p = precision(tree, data);
        double r = recall(tree, data);
        double f = f1(p, r);

        lblStatusTraining.setText("Status: Training selesai");
        lblAkurasi.setText("Akurasi: " + String.format("%.2f", acc) + " %");
        lblPrecision.setText("Precision: " + String.format("%.2f", p));
        lblRecall.setText("Recall: " + String.format("%.2f", r));
        lblF1.setText("F1 Score: " + String.format("%.2f", f));
        lblJumlahNode.setText("Jumlah Rule: " + rules.size());

        StringBuilder sb = new StringBuilder();
        for (String x : rules) sb.append(x).append("\n");
        txtDeskripsiModel.setText(sb.toString());
    }//GEN-LAST:event_btnLatihModelActionPerformed

    private void btnSimpanDBActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSimpanDBActionPerformed
    try {
        String target = JOptionPane.showInputDialog(this, "Nama kolom TARGET:");
        if (target == null || target.isEmpty()) return;

        List<DataRecord> data = getDatasetFromTable(target);
        data.removeIf(d -> d.label == null || d.label.isEmpty());

        if (data.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Dataset tidak memiliki label!");
            return;
        }

        Set<String> attrs = data.get(0).attributes.keySet();
        TreeNode tree = buildTree(data, attrs);

        List<String> rules = new ArrayList<>();
        generateRules(tree, "", rules);

        double acc = accuracy(tree, data);
        double prec = precision(tree, data);
        double rec = recall(tree, data);
        double f1 = f1(prec, rec);

        String deskripsi = txtDeskripsiModel.getText();

        simpanModelDanRule(acc, prec, rec, f1, rules, deskripsi);

        JOptionPane.showMessageDialog(this, "Model & Rule berhasil disimpan ke DATABASE!");

    } catch (SQLException ex) {
        ex.printStackTrace();
        JOptionPane.showMessageDialog(this,
            "Gagal simpan DB:\n" + ex.getMessage(),
            "Error", JOptionPane.ERROR_MESSAGE);
    }
    }//GEN-LAST:event_btnSimpanDBActionPerformed

    private void btnSimpanFileActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSimpanFileActionPerformed
    String labelCol = JOptionPane.showInputDialog(this, "Masukkan nama kolom TARGET:");
    if (labelCol == null || labelCol.isEmpty()) return;

    List<DataRecord> dataset = getDatasetFromTable(labelCol);
    Set<String> attributes = dataset.get(0).attributes.keySet();

    TreeNode tree = buildTree(dataset, attributes);

    List<String> rules = new ArrayList<>();
    generateRules(tree, "", rules);

    double acc = accuracy(tree, dataset);

    simpanModelKeFile(rules, acc);
    }//GEN-LAST:event_btnSimpanFileActionPerformed

    private void btnResetModelActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnResetModelActionPerformed
        ((DefaultTableModel) tblDataset.getModel()).setRowCount(0);
        txtDeskripsiModel.setText("");
        lblStatusTraining.setText("Status: -");
        lblJumlahNode.setText("Jumlah Rule: -");
        lblAkurasi.setText("Akurasi: -");
    }//GEN-LAST:event_btnResetModelActionPerformed

    private void btnTutupActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnTutupActionPerformed
        this.dispose();
        new DashboardAdminForm("Admin", "admin").setVisible(true);
    }//GEN-LAST:event_btnTutupActionPerformed

    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
        /* Set the Nimbus look and feel */
        //<editor-fold defaultstate="collapsed" desc=" Look and feel setting code (optional) ">
        /* If Nimbus (introduced in Java SE 6) is not available, stay with the default look and feel.
         * For details see http://download.oracle.com/javase/tutorial/uiswing/lookandfeel/plaf.html 
         */
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ClassNotFoundException ex) {
            java.util.logging.Logger.getLogger(TrainingModelForm.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(TrainingModelForm.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(TrainingModelForm.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(TrainingModelForm.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new TrainingModelForm().setVisible(true);
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.ButtonGroup bgTrainingOption;
    private javax.swing.JButton btnLatihModel;
    private javax.swing.JButton btnResetModel;
    private javax.swing.JButton btnSimpanDB;
    private javax.swing.JButton btnSimpanFile;
    private javax.swing.JButton btnTutup;
    private javax.swing.JButton btnUploadARFF;
    private javax.swing.JButton btnUploadCSV;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JScrollPane jScrollPaneDataset;
    private javax.swing.JScrollPane jScrollPaneDeskripsi;
    private javax.swing.JLabel lbDeskripsiModel;
    private javax.swing.JLabel lblAkurasi;
    private javax.swing.JLabel lblDatasetInfo;
    private javax.swing.JLabel lblF1;
    private javax.swing.JLabel lblJumlahNode;
    private javax.swing.JLabel lblPrecision;
    private javax.swing.JLabel lblRecall;
    private javax.swing.JLabel lblStatusTraining;
    private javax.swing.JRadioButton rbFullTraining;
    private javax.swing.JRadioButton rbSplit;
    private javax.swing.JTable tblDataset;
    private javax.swing.JTextArea txtDeskripsiModel;
    private javax.swing.JTextField txtSplitPersen;
    // End of variables declaration//GEN-END:variables
}
