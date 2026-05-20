package pemilihan_jurusan;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.event.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.text.DecimalFormat;

/**
 * NilaiAkademikForm - versi yang disesuaikan untuk tabel nilai_siswa_smkn8_bekasi
 */
public class NilaiAkademikForm extends javax.swing.JFrame {

    private DefaultTableModel tableModel;
    private final DecimalFormat df = new DecimalFormat("#.##");
    private static final String TBL = "nilai_siswa_smkn8_bekasi";
    private boolean editMode = false;

    public NilaiAkademikForm() {
        initComponents();
        setupTableModel();
        loadAllNilai();
        loadNisnCombo();
        enableEditing(false);
    }

    private void setupTableModel() {
        tableModel = new DefaultTableModel(
                new Object[]{"NISN", "Nama", "Sem1", "Sem2", "Sem3", "Sem4", "Sem5", "Rata-rata"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        // Pastikan variabel JTable di GUI memang bernama tblNilai. Jika berbeda, ubah di sini.
        tblNilai.setModel(tableModel);
        tblNilai.setRowHeight(24);

        DefaultTableCellRenderer center = new DefaultTableCellRenderer();
        center.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        for (int i = 2; i <= 6; i++) {
            tblNilai.getColumnModel().getColumn(i).setCellRenderer(center);
        }
        tblNilai.getColumnModel().getColumn(0).setPreferredWidth(120);
        tblNilai.getColumnModel().getColumn(1).setPreferredWidth(320);
    }

    private void enableEditing(boolean enable) {
        txtsmt1.setEditable(enable);
        txtsmt2.setEditable(enable);
        txtsmt3.setEditable(enable);
        txtsmt4.setEditable(enable);
        txtsmt5.setEditable(enable);
    }

    private void clearInputFields() {
        txtsmt1.setText("");
        txtsmt2.setText("");
        txtsmt3.setText("");
        txtsmt4.setText("");
        txtsmt5.setText("");
        if (lblNamaSiswa != null) lblNamaSiswa.setText("Nama: -");
    }

    private void selectNisnInCombo(String nisn) {
        for (int i = 0; i < cbNisnSiswa.getItemCount(); i++) {
            String v = cbNisnSiswa.getItemAt(i);
            if (v != null && (v.equals(nisn) || v.startsWith(nisn + " - "))) {
                cbNisnSiswa.setSelectedIndex(i);
                return;
            }
        }
    }

    private void loadNisnCombo() {
        cbNisnSiswa.removeAllItems();
        String sql = "SELECT nis, nama_siswa FROM " + TBL + " ORDER BY nis";
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement p = c.prepareStatement(sql);
             ResultSet r = p.executeQuery()) {
            while (r.next()) {
                cbNisnSiswa.addItem(r.getString("nis") + " - " + r.getString("nama_siswa"));
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Gagal memuat list siswa: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void loadAllNilai() {
        tableModel.setRowCount(0);
        String sql = "SELECT nis, nama_siswa, rata_rata_smt1, rata_rata_smt2, rata_rata_smt3, rata_rata_smt4, rata_rata_smt5 "
                + "FROM " + TBL + " ORDER BY nis";
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement p = c.prepareStatement(sql);
             ResultSet r = p.executeQuery()) {
            while (r.next()) {
                Object sem1 = r.getObject("rata_rata_smt1");
                Object sem2 = r.getObject("rata_rata_smt2");
                Object sem3 = r.getObject("rata_rata_smt3");
                Object sem4 = r.getObject("rata_rata_smt4");
                Object sem5 = r.getObject("rata_rata_smt5");
                double sum = 0; int cnt = 0;
                Double d1 = sem1 != null ? ((Number) sem1).doubleValue() : null;
                Double d2 = sem2 != null ? ((Number) sem2).doubleValue() : null;
                Double d3 = sem3 != null ? ((Number) sem3).doubleValue() : null;
                Double d4 = sem4 != null ? ((Number) sem4).doubleValue() : null;
                Double d5 = sem5 != null ? ((Number) sem5).doubleValue() : null;
                if (d1 != null) { sum += d1; cnt++; }
                if (d2 != null) { sum += d2; cnt++; }
                if (d3 != null) { sum += d3; cnt++; }
                if (d4 != null) { sum += d4; cnt++; }
                if (d5 != null) { sum += d5; cnt++; }
                String rata = cnt > 0 ? df.format(sum / cnt) : "";
                tableModel.addRow(new Object[]{
                        r.getString("nis"),
                        r.getString("nama_siswa"),
                        d1 != null ? df.format(d1) : "",
                        d2 != null ? df.format(d2) : "",
                        d3 != null ? df.format(d3) : "",
                        d4 != null ? df.format(d4) : "",
                        d5 != null ? df.format(d5) : "",
                        rata
                });
            }
            // update jumlah label jika ada (jmldata sesuai file kamu)
            if (jmldata != null) jmldata.setText("Jumlah Data: " + tableModel.getRowCount());
        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Gagal load nilai: " + ex.getMessage());
        }
    }

    private void loadNilaiSiswa(String nis) {
        if (nis == null || nis.isEmpty()) return;
        String sql = "SELECT * FROM " + TBL + " WHERE nis = ?";
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement p = c.prepareStatement(sql)) {
            p.setString(1, nis);
            try (ResultSet r = p.executeQuery()) {
                if (r.next()) {
                    Object o1 = r.getObject("rata_rata_smt1");
                    Object o2 = r.getObject("rata_rata_smt2");
                    Object o3 = r.getObject("rata_rata_smt3");
                    Object o4 = r.getObject("rata_rata_smt4");
                    Object o5 = r.getObject("rata_rata_smt5");
                    txtsmt1.setText(o1 != null ? df.format(((Number)o1).doubleValue()) : "");
                    txtsmt2.setText(o2 != null ? df.format(((Number)o2).doubleValue()) : "");
                    txtsmt3.setText(o3 != null ? df.format(((Number)o3).doubleValue()) : "");
                    txtsmt4.setText(o4 != null ? df.format(((Number)o4).doubleValue()) : "");
                    txtsmt5.setText(o5 != null ? df.format(((Number)o5).doubleValue()) : "");
                    if (lblNamaSiswa != null) lblNamaSiswa.setText("Nama: " + r.getString("nama_siswa"));
                } else {
                    clearInputFields();
                }
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Gagal load detail nilai: " + ex.getMessage());
        }
    }

    private Double parseNilaiField(javax.swing.JTextField f) {
        if (f == null) return null;
        String s = f.getText().trim();
        if (s.isEmpty()) return null;
        try {
            double v = Double.parseDouble(s);
            if (v < 0 || v > 100) {
                JOptionPane.showMessageDialog(this, "Nilai harus antara 0 - 100", "Error", JOptionPane.ERROR_MESSAGE);
                return null;
            }
            return v;
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Format nilai tidak valid: " + s, "Error", JOptionPane.ERROR_MESSAGE);
            return null;
        }
    }

    private void simpanNilaiAction() {
        String selected = (String) cbNisnSiswa.getSelectedItem();
        if (selected == null) {
            JOptionPane.showMessageDialog(this, "Pilih siswa (NIS) terlebih dahulu.", "Info", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        String nis = selected.contains(" - ") ? selected.split(" - ")[0].trim() : selected.trim();
        Double v1 = parseNilaiField(txtsmt1);
        Double v2 = parseNilaiField(txtsmt2);
        Double v3 = parseNilaiField(txtsmt3);
        Double v4 = parseNilaiField(txtsmt4);
        Double v5 = parseNilaiField(txtsmt5);

        String sql = "UPDATE " + TBL + " SET rata_rata_smt1 = ?, rata_rata_smt2 = ?, rata_rata_smt3 = ?, rata_rata_smt4 = ?, rata_rata_smt5 = ? WHERE nis = ?";
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement p = c.prepareStatement(sql)) {
            p.setObject(1, v1);
            p.setObject(2, v2);
            p.setObject(3, v3);
            p.setObject(4, v4);
            p.setObject(5, v5);
            p.setString(6, nis);
            int upd = p.executeUpdate();
            if (upd > 0) JOptionPane.showMessageDialog(this, "Nilai tersimpan.");
            else JOptionPane.showMessageDialog(this, "Tidak ada baris yang diperbarui. Cek NIS.");
            loadAllNilai();
            loadNilaiSiswa(nis);
        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Gagal simpan nilai: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void hapusNilaiSemesterAction(String nis, int semester) {
        if (nis == null || nis.isEmpty()) return;
        if (semester < 1 || semester > 5) return;
        String kolom = "rata_rata_smt" + semester;
        String sql = "UPDATE " + TBL + " SET " + kolom + " = NULL WHERE nis = ?";
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement p = c.prepareStatement(sql)) {
            p.setString(1, nis);
            p.executeUpdate();
            JOptionPane.showMessageDialog(this, "Nilai semester " + semester + " dihapus.");
            loadAllNilai();
            loadNilaiSiswa(nis);
        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Gagal hapus nilai: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jPanel1 = new javax.swing.JPanel();
        tblNilai1 = new javax.swing.JScrollPane();
        tblNilai = new javax.swing.JTable();
        lblNISNSiswa = new javax.swing.JLabel();
        cbNisnSiswa = new javax.swing.JComboBox<>();
        lblNamaSiswa = new javax.swing.JLabel();
        LblInput = new javax.swing.JLabel();
        LblSemester1 = new javax.swing.JLabel();
        LblSemester2 = new javax.swing.JLabel();
        LblSemester3 = new javax.swing.JLabel();
        LblSemester4 = new javax.swing.JLabel();
        LblSemester5 = new javax.swing.JLabel();
        txtsmt1 = new javax.swing.JTextField();
        txtsmt2 = new javax.swing.JTextField();
        txtsmt3 = new javax.swing.JTextField();
        txtsmt4 = new javax.swing.JTextField();
        txtsmt5 = new javax.swing.JTextField();
        btntambah = new javax.swing.JButton();
        btnedit = new javax.swing.JButton();
        btnhapus = new javax.swing.JButton();
        btnsimpan = new javax.swing.JButton();
        btnreset = new javax.swing.JButton();
        jmldata = new javax.swing.JLabel();
        btntutup = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        tblNilai1.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                tblNilai1MouseClicked(evt);
            }
        });

        tblNilai.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null}
            },
            new String [] {
                "NISN", "Nama", "sem 1", "sem 2", "sem 3", "sem 4", "sem 5", "Rata-Rata"
            }
        ));
        tblNilai1.setViewportView(tblNilai);

        lblNISNSiswa.setText("NISN Siswa");

        cbNisnSiswa.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { " " }));
        cbNisnSiswa.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                cbNisnSiswaActionPerformed(evt);
            }
        });

        lblNamaSiswa.setText("Nama :");

        LblInput.setText("input rata-rata tiap semester");

        LblSemester1.setText("Semester 1");

        LblSemester2.setText("Semester 2");

        LblSemester3.setText("Semester 3");

        LblSemester4.setText("Semester 4");

        LblSemester5.setText("Semester 5");

        txtsmt1.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtsmt1ActionPerformed(evt);
            }
        });

        txtsmt2.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtsmt2ActionPerformed(evt);
            }
        });

        txtsmt3.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtsmt3ActionPerformed(evt);
            }
        });

        txtsmt4.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtsmt4ActionPerformed(evt);
            }
        });

        txtsmt5.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtsmt5ActionPerformed(evt);
            }
        });

        btntambah.setText("Tambah");
        btntambah.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btntambahActionPerformed(evt);
            }
        });

        btnedit.setText("Edit");
        btnedit.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btneditActionPerformed(evt);
            }
        });

        btnhapus.setText("Hapus");
        btnhapus.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnhapusActionPerformed(evt);
            }
        });

        btnsimpan.setText("Simpan");
        btnsimpan.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnsimpanActionPerformed(evt);
            }
        });

        btnreset.setText("Reset");
        btnreset.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnresetActionPerformed(evt);
            }
        });

        jmldata.setText("Jumlah Data : X");

        btntutup.setText("Tutup");
        btntutup.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btntutupActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addComponent(tblNilai1, javax.swing.GroupLayout.PREFERRED_SIZE, 501, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(28, 28, 28)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(cbNisnSiswa, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(lblNamaSiswa, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                            .addComponent(btntutup, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                .addComponent(lblNISNSiswa, javax.swing.GroupLayout.PREFERRED_SIZE, 70, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addComponent(LblInput, javax.swing.GroupLayout.PREFERRED_SIZE, 161, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGroup(jPanel1Layout.createSequentialGroup()
                                    .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                                        .addComponent(LblSemester5, javax.swing.GroupLayout.DEFAULT_SIZE, 68, Short.MAX_VALUE)
                                        .addComponent(LblSemester4, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                        .addComponent(LblSemester3, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                        .addComponent(LblSemester2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                        .addComponent(LblSemester1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                                    .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                    .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                                        .addComponent(txtsmt5, javax.swing.GroupLayout.PREFERRED_SIZE, 1, Short.MAX_VALUE)
                                        .addComponent(txtsmt4, javax.swing.GroupLayout.PREFERRED_SIZE, 1, Short.MAX_VALUE)
                                        .addComponent(txtsmt3, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.PREFERRED_SIZE, 1, Short.MAX_VALUE)
                                        .addComponent(txtsmt2, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.PREFERRED_SIZE, 1, Short.MAX_VALUE)
                                        .addComponent(txtsmt1, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.PREFERRED_SIZE, 45, javax.swing.GroupLayout.PREFERRED_SIZE))
                                    .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                    .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                        .addComponent(btnedit, javax.swing.GroupLayout.PREFERRED_SIZE, 99, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addComponent(btntambah, javax.swing.GroupLayout.PREFERRED_SIZE, 99, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addComponent(btnhapus, javax.swing.GroupLayout.PREFERRED_SIZE, 99, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addComponent(btnsimpan, javax.swing.GroupLayout.PREFERRED_SIZE, 99, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addComponent(btnreset, javax.swing.GroupLayout.PREFERRED_SIZE, 99, javax.swing.GroupLayout.PREFERRED_SIZE)))))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 15, Short.MAX_VALUE)))
                .addContainerGap())
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jmldata, javax.swing.GroupLayout.PREFERRED_SIZE, 90, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(tblNilai1, javax.swing.GroupLayout.PREFERRED_SIZE, 259, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addComponent(lblNISNSiswa)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(cbNisnSiswa, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(lblNamaSiswa)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(LblInput)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(LblSemester1)
                            .addComponent(txtsmt1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(btntambah))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(LblSemester2)
                            .addComponent(txtsmt2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(btnedit))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(LblSemester3)
                            .addComponent(txtsmt3, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(btnhapus))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(LblSemester4)
                            .addComponent(txtsmt4, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(btnsimpan))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(LblSemester5)
                            .addComponent(txtsmt5, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(btnreset))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btntutup)))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(jmldata)
                .addContainerGap())
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void txtsmt5ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtsmt5ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtsmt5ActionPerformed

    private void txtsmt1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtsmt1ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtsmt1ActionPerformed

    private void txtsmt3ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtsmt3ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtsmt3ActionPerformed

    private void btntambahActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btntambahActionPerformed
    clearInputFields();
    enableEditing(true);
    editMode = false;
    }//GEN-LAST:event_btntambahActionPerformed

    private void tblNilai1MouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_tblNilai1MouseClicked
        int r = tblNilai.getSelectedRow();
        if (r >= 0) {
            String nis = String.valueOf(tableModel.getValueAt(r, 0));
            // pilih di combobox sesuai nis
            for (int i = 0; i < cbNisnSiswa.getItemCount(); i++) {
                String v = cbNisnSiswa.getItemAt(i);
                if (v != null && v.startsWith(nis)) {
                    cbNisnSiswa.setSelectedIndex(i);
                    break;
                }
            }
        }
    }//GEN-LAST:event_tblNilai1MouseClicked

    private void cbNisnSiswaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cbNisnSiswaActionPerformed
        String sel = (String) cbNisnSiswa.getSelectedItem();
        if (sel != null) {
            String nis = sel.contains(" - ") ? sel.split(" - ")[0].trim() : sel.trim();
            loadNilaiSiswa(nis);
        }
    }//GEN-LAST:event_cbNisnSiswaActionPerformed

    private void txtsmt2ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtsmt2ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtsmt2ActionPerformed

    private void txtsmt4ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtsmt4ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtsmt4ActionPerformed

    private void btneditActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btneditActionPerformed
    enableEditing(true);
    editMode = true;
    }//GEN-LAST:event_btneditActionPerformed

    private void btnhapusActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnhapusActionPerformed
        String selected = (String) cbNisnSiswa.getSelectedItem();
        if (selected == null) {
            JOptionPane.showMessageDialog(this, "Pilih siswa terlebih dahulu.", "Info", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        String nis = selected.contains(" - ") ? selected.split(" - ")[0].trim() : selected.trim();
        String sem = JOptionPane.showInputDialog(this, "Hapus semester berapa? (1-5)", "Hapus Nilai", JOptionPane.QUESTION_MESSAGE);
        if (sem == null || sem.trim().isEmpty()) return;
        int semester;
        try {
            semester = Integer.parseInt(sem.trim());
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Semester tidak valid (1-5).", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(this, "Anda yakin ingin menghapus nilai semester " + semester + " untuk NIS " + nis + "?", "Konfirmasi Hapus", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) return;
        hapusNilaiSemesterAction(nis, semester); 
    }//GEN-LAST:event_btnhapusActionPerformed

    private void btnsimpanActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnsimpanActionPerformed
        simpanNilaiAction();
        enableEditing(false);
        editMode = false;
    }//GEN-LAST:event_btnsimpanActionPerformed

    private void btnresetActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnresetActionPerformed
        clearInputFields();
    enableEditing(false);
    editMode = false;
    }//GEN-LAST:event_btnresetActionPerformed

    private void btntutupActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btntutupActionPerformed
        this.dispose();
    new DashboardAdminForm("Admin", "admin_user").setVisible(true);
    }//GEN-LAST:event_btntutupActionPerformed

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
            java.util.logging.Logger.getLogger(NilaiAkademikForm.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(NilaiAkademikForm.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(NilaiAkademikForm.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(NilaiAkademikForm.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new NilaiAkademikForm().setVisible(true);
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JLabel LblInput;
    private javax.swing.JLabel LblSemester1;
    private javax.swing.JLabel LblSemester2;
    private javax.swing.JLabel LblSemester3;
    private javax.swing.JLabel LblSemester4;
    private javax.swing.JLabel LblSemester5;
    private javax.swing.JButton btnedit;
    private javax.swing.JButton btnhapus;
    private javax.swing.JButton btnreset;
    private javax.swing.JButton btnsimpan;
    private javax.swing.JButton btntambah;
    private javax.swing.JButton btntutup;
    private javax.swing.JComboBox<String> cbNisnSiswa;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JLabel jmldata;
    private javax.swing.JLabel lblNISNSiswa;
    private javax.swing.JLabel lblNamaSiswa;
    private javax.swing.JTable tblNilai;
    private javax.swing.JScrollPane tblNilai1;
    private javax.swing.JTextField txtsmt1;
    private javax.swing.JTextField txtsmt2;
    private javax.swing.JTextField txtsmt3;
    private javax.swing.JTextField txtsmt4;
    private javax.swing.JTextField txtsmt5;
    // End of variables declaration//GEN-END:variables
}
