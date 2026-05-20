package pemilihan_jurusan;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.sql.*;

public class RekomendasiJurusanForm extends javax.swing.JFrame {

    private int selectedModelId = -1;
    private String jurusanHasil = "";
    private boolean isMinatExpanded = false;

    public RekomendasiJurusanForm() {
        initComponents();
        setLocationRelativeTo(null);
        loadTabelSiswa("");
        loadMinatBakat();
        DefaultListModel<String> model = new DefaultListModel<>();
        model.addElement("Minat Bakat");

        listMinat.setModel(model);
    }

    /* ======================================================
       LOAD DATA SISWA + NILAI
       ====================================================== */
    private void loadTabelSiswa(String keyword) {

        DefaultTableModel model = new DefaultTableModel(
            new Object[]{"NISN", "Nama Lengkap", "JK", "MTK", "Rata-rata"}, 0
        );
        tblSiswa.setModel(model);

        String sql =
            "SELECT s.nisn, s.nama_lengkap, s.jenis_kelamin, " +
            "n.mtk_smt1, n.rata_rata_smt1 " +
            "FROM siswa s " +
            "JOIN nilai_siswa_smkn8_bekasi n ON s.nisn = n.nis " +
            "WHERE s.nama_lengkap LIKE ? OR s.nisn LIKE ?";

        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement p = c.prepareStatement(sql)) {

            p.setString(1, "%" + keyword + "%");
            p.setString(2, "%" + keyword + "%");

            ResultSet r = p.executeQuery();
            while (r.next()) {
                model.addRow(new Object[]{
                    r.getString("nisn"),
                    r.getString("nama_lengkap"),
                    r.getString("jenis_kelamin"),
                    r.getDouble("mtk_smt1"),
                    r.getDouble("rata_rata_smt1")
                });
            }

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "DB Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    /* ======================================================
       LOAD MASTER MINAT BAKAT
       ====================================================== */
    private void loadMinatBakat() {
        DefaultListModel<String> model = new DefaultListModel<>();

        String sql = "SELECT nama FROM master_minat_bakat ORDER BY nama";

        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement p = c.prepareStatement(sql);
             ResultSet r = p.executeQuery()) {

            while (r.next()) {
                model.addElement(r.getString("nama"));
            }
            listMinat.setModel(model);

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "DB Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    /* ======================================================
       LOAD MODEL TERBARU
       ====================================================== */
    private void loadModelTerbaru() {
        String sql =
            "SELECT id, deskripsi_model " +
            "FROM model_training " +
            "ORDER BY created_at DESC LIMIT 1";

        try (Connection c = DatabaseConnection.getConnection();
             Statement s = c.createStatement();
             ResultSet r = s.executeQuery(sql)) {

            if (r.next()) {
                selectedModelId = r.getInt("id");
                txtDetailModel.setText(r.getString("deskripsi_model"));
                JOptionPane.showMessageDialog(this, "Model berhasil dimuat");
            } else {
                JOptionPane.showMessageDialog(this, "Model belum tersedia");
            }

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "DB Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    /* ======================================================
       LEVEL NILAI
       ====================================================== */
    private String levelNilai(double nilai) {
        if (nilai >= 80) return "Tinggi";
        if (nilai >= 65) return "Sedang";
        return "Rendah";
    }

    /* ======================================================
       PREDIKSI JURUSAN
       ====================================================== */
private void prediksiJurusan(String minat, String levelMtk, String levelRata) {

    jurusanHasil = "Tidak ditemukan";

    String sql =
        "SELECT rule_text, hasil_jurusan " +
        "FROM rule_c45 WHERE model_id = ? " +
        "ORDER BY LENGTH(rule_text) DESC";

    try (Connection c = DatabaseConnection.getConnection();
         PreparedStatement p = c.prepareStatement(sql)) {

        p.setInt(1, selectedModelId);
        ResultSet r = p.executeQuery();

        while (r.next()) {

            String rule = r.getString("rule_text").toLowerCase();

            // MINAT (WAJIB)
            if (!rule.contains("minat = " + minat.toLowerCase())) continue;

            // MTK (OPSIONAL)
            if (rule.contains("mtk =") &&
                !rule.contains("mtk = " + levelMtk.toLowerCase())) continue;

            // RATA NILAI (OPSIONAL)
            if (rule.contains("rata_nilai =") &&
                !rule.contains("rata_nilai = " + levelRata.toLowerCase())) continue;

            // ⛔ ABAIKAN minat_bakat
            jurusanHasil = r.getString("hasil_jurusan");
            break;
        }

        lblHasilJurusan.setText("Jurusan Terpilih: " + jurusanHasil);

    } catch (SQLException e) {
        JOptionPane.showMessageDialog(this, e.getMessage());
    }
}


    /* ======================================================
       SIMPAN HASIL
       ====================================================== */
private void simpanRekomendasi() {

    int row = tblSiswa.getSelectedRow();
    if (row < 0 || jurusanHasil.equals("") || jurusanHasil.equals("Tidak ditemukan")) {
        JOptionPane.showMessageDialog(this, "Belum ada hasil prediksi");
        return;
    }

    String nisn  = tblSiswa.getValueAt(row, 0).toString();
    String nama  = tblSiswa.getValueAt(row, 1).toString();
    String minat = listMinat.getSelectedValue();

    String sql =
        "INSERT INTO hasil_rekomendasi_jurusan " +
        "(nisn, nama_siswa, minat_bakat, jurusan_rekomendasi, model_id) " +
        "VALUES (?, ?, ?, ?, ?)";

    try (Connection c = DatabaseConnection.getConnection();
         PreparedStatement p = c.prepareStatement(sql)) {

        p.setString(1, nisn);
        p.setString(2, nama);
        p.setString(3, minat);
        p.setString(4, jurusanHasil);
        p.setInt(5, selectedModelId);

        p.executeUpdate();

        JOptionPane.showMessageDialog(this, "Hasil rekomendasi berhasil disimpan");

    } catch (SQLException e) {
        JOptionPane.showMessageDialog(this, e.getMessage(), "DB Error", JOptionPane.ERROR_MESSAGE);
    }
}

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        lblCari = new javax.swing.JLabel();
        txtCari = new javax.swing.JTextField();
        btnCari = new javax.swing.JButton();
        scrollSiswa = new javax.swing.JScrollPane();
        tblSiswa = new javax.swing.JTable();
        lblMinat = new javax.swing.JLabel();
        scrollMinat = new javax.swing.JScrollPane();
        listMinat = new javax.swing.JList<>();
        lblSiswaTerpilih = new javax.swing.JLabel();
        btnLoadModel = new javax.swing.JButton();
        btnPrediksi = new javax.swing.JButton();
        scrollDetail = new javax.swing.JScrollPane();
        txtDetailModel = new javax.swing.JTextArea();
        lblHasilTitle = new javax.swing.JLabel();
        lblHasilJurusan = new javax.swing.JLabel();
        btnSimpan = new javax.swing.JButton();
        btnReset = new javax.swing.JButton();
        btnClose = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        lblCari.setText("Cari Siswa");

        btnCari.setText("Cari");
        btnCari.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnCariActionPerformed(evt);
            }
        });

        scrollSiswa.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                scrollSiswaMouseClicked(evt);
            }
        });

        tblSiswa.setModel(new javax.swing.table.DefaultTableModel(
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
        tblSiswa.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                tblSiswaMouseClicked(evt);
            }
        });
        scrollSiswa.setViewportView(tblSiswa);

        lblMinat.setText("Untuk Proses Prediksi Jurusan, Silahkan Pilih Minat & Bakat dari Pilihan di bawah Ini :");

        listMinat.setModel(new javax.swing.AbstractListModel<String>() {
            String[] strings = { "Minat Bakat", " " };
            public int getSize() { return strings.length; }
            public String getElementAt(int i) { return strings[i]; }
        });
        listMinat.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_INTERVAL_SELECTION);
        listMinat.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                listMinatMouseClicked(evt);
            }
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                listMinatMouseEntered(evt);
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                listMinatMouseExited(evt);
            }
        });
        scrollMinat.setViewportView(listMinat);

        lblSiswaTerpilih.setForeground(new java.awt.Color(0, 102, 255));
        lblSiswaTerpilih.setText("Silahkan Pilih Siswa");

        btnLoadModel.setText("Load Model");
        btnLoadModel.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnLoadModelActionPerformed(evt);
            }
        });

        btnPrediksi.setText("Prediksi Jurusan");
        btnPrediksi.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnPrediksiActionPerformed(evt);
            }
        });

        txtDetailModel.setColumns(20);
        txtDetailModel.setRows(5);
        scrollDetail.setViewportView(txtDetailModel);

        lblHasilTitle.setText("Hasil Prediksi Jurusan adalah:");

        lblHasilJurusan.setText("Jurusan terpilih: \"-\"");

        btnSimpan.setText("Simpan Hasil");
        btnSimpan.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnSimpanActionPerformed(evt);
            }
        });

        btnReset.setText("Reset");
        btnReset.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnResetActionPerformed(evt);
            }
        });

        btnClose.setText("Close");
        btnClose.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnCloseActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(scrollSiswa)
                    .addGroup(layout.createSequentialGroup()
                        .addContainerGap()
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(layout.createSequentialGroup()
                                .addComponent(lblCari)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(txtCari, javax.swing.GroupLayout.PREFERRED_SIZE, 598, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(btnCari, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                            .addGroup(layout.createSequentialGroup()
                                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                                    .addComponent(lblMinat, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                    .addComponent(scrollMinat))
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addGroup(layout.createSequentialGroup()
                                        .addComponent(scrollDetail, javax.swing.GroupLayout.PREFERRED_SIZE, 230, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                            .addComponent(btnSimpan, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                            .addComponent(btnReset, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                            .addComponent(btnClose, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)))
                                    .addGroup(layout.createSequentialGroup()
                                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                                            .addComponent(btnLoadModel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                            .addComponent(btnPrediksi, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                            .addComponent(lblHasilTitle, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                            .addComponent(lblHasilJurusan, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)))
                                    .addComponent(lblSiswaTerpilih, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))))))
                .addContainerGap())
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(txtCari, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnCari)
                    .addComponent(lblCari))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(scrollSiswa, javax.swing.GroupLayout.PREFERRED_SIZE, 229, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblMinat, javax.swing.GroupLayout.PREFERRED_SIZE, 16, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblSiswaTerpilih))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(scrollMinat)
                    .addGroup(layout.createSequentialGroup()
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(btnLoadModel)
                            .addComponent(lblHasilTitle))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(btnPrediksi)
                            .addComponent(lblHasilJurusan))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(scrollDetail)
                            .addGroup(layout.createSequentialGroup()
                                .addComponent(btnSimpan)
                                .addGap(26, 26, 26)
                                .addComponent(btnReset)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 27, Short.MAX_VALUE)
                                .addComponent(btnClose)))))
                .addContainerGap())
        );

        getAccessibleContext().setAccessibleName("PROSES REKOMENDASI JURUSAN");

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void btnResetActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnResetActionPerformed
        lblHasilJurusan.setText("Jurusan Terpilih: -");
        lblSiswaTerpilih.setText("Siswa Terpilih: -");
        jurusanHasil = "";
    }//GEN-LAST:event_btnResetActionPerformed

    private void btnCariActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCariActionPerformed
        loadTabelSiswa(txtCari.getText());
    }//GEN-LAST:event_btnCariActionPerformed

    private void btnLoadModelActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnLoadModelActionPerformed
        loadModelTerbaru();
    }//GEN-LAST:event_btnLoadModelActionPerformed

    private void btnPrediksiActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnPrediksiActionPerformed
        int row = tblSiswa.getSelectedRow();
        if (row < 0 || listMinat.getSelectedValue() == null) {
            JOptionPane.showMessageDialog(this, "Pilih siswa dan minat");
            return;
        }

        String nisn = tblSiswa.getValueAt(row, 0).toString();
        String nama = tblSiswa.getValueAt(row, 1).toString();
        double mtk  = Double.parseDouble(tblSiswa.getValueAt(row, 3).toString());
        double rata = Double.parseDouble(tblSiswa.getValueAt(row, 4).toString());

        lblSiswaTerpilih.setText("Siswa Terpilih: " + nama);

        prediksiJurusan(
            listMinat.getSelectedValue(),
            levelNilai(mtk),
            levelNilai(rata)
        );
    }//GEN-LAST:event_btnPrediksiActionPerformed

    private void btnSimpanActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSimpanActionPerformed
    int row = tblSiswa.getSelectedRow();
    if (row < 0) {
        JOptionPane.showMessageDialog(this, "Pilih siswa terlebih dahulu");
        return;
    }
    simpanRekomendasi();
    }//GEN-LAST:event_btnSimpanActionPerformed

    private void btnCloseActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCloseActionPerformed
        this.dispose();
        new DashboardAdminForm("Admin", "admin").setVisible(true);
    }//GEN-LAST:event_btnCloseActionPerformed

    private void scrollSiswaMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_scrollSiswaMouseClicked
        // TODO add your handling code here:
    }//GEN-LAST:event_scrollSiswaMouseClicked

    private void tblSiswaMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_tblSiswaMouseClicked
    int row = tblSiswa.getSelectedRow();
    if (row >= 0) {
        lblSiswaTerpilih.setText(
            "Siswa terpilih: " + tblSiswa.getValueAt(row, 1).toString()
        );
    }
    }//GEN-LAST:event_tblSiswaMouseClicked

    private void listMinatMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_listMinatMouseClicked
    String selected = listMinat.getSelectedValue();
    if (selected == null) return;

    DefaultListModel<String> model =
        (DefaultListModel<String>) listMinat.getModel();

    // JIKA KLIK "Minat Bakat"
    if ("Minat Bakat".equals(selected)) {

        // ===== COLLAPSE =====
        if (isMinatExpanded) {
            model.clear();
            model.addElement("Minat Bakat");
            isMinatExpanded = false;
            return;
        }

        // ===== EXPAND =====
        model.addElement("Akademik");
        model.addElement("Keterampilan");
        model.addElement("Kewirausahaan");
        model.addElement("Olahraga");
        model.addElement("Seni");
        model.addElement("Sosial");
        model.addElement("Teknik");

        isMinatExpanded = true;
        return;
    }
    }//GEN-LAST:event_listMinatMouseClicked

    private void listMinatMouseEntered(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_listMinatMouseEntered
    lblMinat.setForeground(java.awt.Color.BLACK);
    }//GEN-LAST:event_listMinatMouseEntered

    private void listMinatMouseExited(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_listMinatMouseExited
    lblMinat.setForeground(java.awt.Color.BLUE);
    }//GEN-LAST:event_listMinatMouseExited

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
            java.util.logging.Logger.getLogger(RekomendasiJurusanForm.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(RekomendasiJurusanForm.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(RekomendasiJurusanForm.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(RekomendasiJurusanForm.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new RekomendasiJurusanForm().setVisible(true);
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnCari;
    private javax.swing.JButton btnClose;
    private javax.swing.JButton btnLoadModel;
    private javax.swing.JButton btnPrediksi;
    private javax.swing.JButton btnReset;
    private javax.swing.JButton btnSimpan;
    private javax.swing.JLabel lblCari;
    private javax.swing.JLabel lblHasilJurusan;
    private javax.swing.JLabel lblHasilTitle;
    private javax.swing.JLabel lblMinat;
    private javax.swing.JLabel lblSiswaTerpilih;
    private javax.swing.JList<String> listMinat;
    private javax.swing.JScrollPane scrollDetail;
    private javax.swing.JScrollPane scrollMinat;
    private javax.swing.JScrollPane scrollSiswa;
    private javax.swing.JTable tblSiswa;
    private javax.swing.JTextField txtCari;
    private javax.swing.JTextArea txtDetailModel;
    // End of variables declaration//GEN-END:variables
}
