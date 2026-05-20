package pemilihan_jurusan;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class JurusanForm extends javax.swing.JFrame {
private DefaultTableModel tableModel;
private int selectedId = -1; // id jurusan yang dipilih
private static final String TBL = "jurusan_rekomendasi"; // sesuaikan nama tabel

    public JurusanForm() {
        initComponents();
        setupTable();
        loadDataJurusan();
    }
    
private void setupTable() {
    tableModel = new DefaultTableModel(
        new Object[]{"ID", "Nama Jurusan", "Deskripsi"}, 0
    ) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    tblJurusan.setModel(tableModel);
    tblJurusan.setRowHeight(24);

    DefaultTableCellRenderer center = new DefaultTableCellRenderer();
    center.setHorizontalAlignment(DefaultTableCellRenderer.CENTER);
    tblJurusan.getColumnModel().getColumn(0).setCellRenderer(center);

    tblJurusan.getColumnModel().getColumn(0).setPreferredWidth(50);
    tblJurusan.getColumnModel().getColumn(1).setPreferredWidth(200);
    tblJurusan.getColumnModel().getColumn(2).setPreferredWidth(500);
    // Sembunyikan kolom ID (kolom index 0)
tblJurusan.getColumnModel().getColumn(0).setMinWidth(0);
tblJurusan.getColumnModel().getColumn(0).setMaxWidth(0);
tblJurusan.getColumnModel().getColumn(0).setWidth(0);
}

private void loadDataJurusan() {
    tableModel.setRowCount(0);
    String sql = "SELECT id, nama_jurusan, deskripsi FROM " + TBL;

    try (Connection c = DatabaseConnection.getConnection();
         PreparedStatement p = c.prepareStatement(sql);
         ResultSet r = p.executeQuery()) {

        while (r.next()) {
            tableModel.addRow(new Object[]{
                r.getInt("id"),
                r.getString("nama_jurusan"),
                r.getString("deskripsi")
            });
        }
        lblJumlahData.setText("Jumlah data: " + tableModel.getRowCount());

    } catch (SQLException e) {
        JOptionPane.showMessageDialog(this, e.getMessage());
    }
}

private boolean isDuplicateNama(String nama) {
    String sql = "SELECT id FROM " + TBL + " WHERE nama_jurusan = ? AND id <> ?";
    try (Connection c = DatabaseConnection.getConnection();
         PreparedStatement p = c.prepareStatement(sql)) {
        p.setString(1, nama);
        p.setInt(2, selectedId);
        try (ResultSet r = p.executeQuery()) {
            return r.next();
        }
    } catch (SQLException e) {
        return false;
    }
}

private void resetForm() {
    txtNamaJurusan.setText("");
    txtDeskripsi.setText("");
    selectedId = -1;
    tblJurusan.clearSelection();
}

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jScrollPane1 = new javax.swing.JScrollPane();
        tblJurusan = new javax.swing.JTable();
        lblJumlahData = new javax.swing.JLabel();
        lblNamaJurusan = new javax.swing.JLabel();
        txtNamaJurusan = new javax.swing.JTextField();
        lblDeskripsi = new javax.swing.JLabel();
        txtDeskripsi = new javax.swing.JTextField();
        btnTambah = new javax.swing.JButton();
        btnEdit = new javax.swing.JButton();
        btnHapus = new javax.swing.JButton();
        btnReset = new javax.swing.JButton();
        btnTutup = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        tblJurusan.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null},
                {null, null},
                {null, null},
                {null, null}
            },
            new String [] {
                "Nama_Jurusan", "Deskripsi"
            }
        ));
        tblJurusan.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                tblJurusanMouseClicked(evt);
            }
        });
        jScrollPane1.setViewportView(tblJurusan);

        lblJumlahData.setText("Jumlah Data : X");

        lblNamaJurusan.setText("Nama Jurusan :");

        txtNamaJurusan.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtNamaJurusanActionPerformed(evt);
            }
        });

        lblDeskripsi.setText("Deskripsi :");

        txtDeskripsi.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtDeskripsiActionPerformed(evt);
            }
        });

        btnTambah.setText("Tambah");
        btnTambah.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnTambahActionPerformed(evt);
            }
        });

        btnEdit.setText("Edit");
        btnEdit.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnEditActionPerformed(evt);
            }
        });

        btnHapus.setText("Hapus");
        btnHapus.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnHapusActionPerformed(evt);
            }
        });

        btnReset.setText("Reset");
        btnReset.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnResetActionPerformed(evt);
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
                    .addComponent(jScrollPane1)
                    .addGroup(layout.createSequentialGroup()
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(layout.createSequentialGroup()
                                .addComponent(lblNamaJurusan, javax.swing.GroupLayout.PREFERRED_SIZE, 90, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(txtNamaJurusan, javax.swing.GroupLayout.PREFERRED_SIZE, 194, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addComponent(lblJumlahData, javax.swing.GroupLayout.PREFERRED_SIZE, 99, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(lblDeskripsi)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(txtDeskripsi)
                            .addGroup(layout.createSequentialGroup()
                                .addComponent(btnTambah, javax.swing.GroupLayout.DEFAULT_SIZE, 75, Short.MAX_VALUE)
                                .addGap(18, 18, 18)
                                .addComponent(btnEdit, javax.swing.GroupLayout.PREFERRED_SIZE, 73, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                .addComponent(btnHapus, javax.swing.GroupLayout.PREFERRED_SIZE, 73, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(18, 18, 18)
                                .addComponent(btnReset, javax.swing.GroupLayout.PREFERRED_SIZE, 73, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                .addComponent(btnTutup, javax.swing.GroupLayout.PREFERRED_SIZE, 73, javax.swing.GroupLayout.PREFERRED_SIZE)))))
                .addContainerGap())
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 257, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblNamaJurusan)
                    .addComponent(txtNamaJurusan, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblDeskripsi)
                    .addComponent(txtDeskripsi, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 49, Short.MAX_VALUE)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblJumlahData)
                    .addComponent(btnTambah)
                    .addComponent(btnEdit)
                    .addComponent(btnHapus)
                    .addComponent(btnReset)
                    .addComponent(btnTutup))
                .addGap(11, 11, 11))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void txtNamaJurusanActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtNamaJurusanActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtNamaJurusanActionPerformed

    private void txtDeskripsiActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtDeskripsiActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtDeskripsiActionPerformed

    private void btnTambahActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnTambahActionPerformed
    String nama = txtNamaJurusan.getText().trim();
    String deskripsi = txtDeskripsi.getText().trim();

    if (nama.isEmpty() || deskripsi.isEmpty()) {
        JOptionPane.showMessageDialog(this, "Nama jurusan dan deskripsi wajib diisi");
        return;
    }

    if (isDuplicateNama(nama)) {
        JOptionPane.showMessageDialog(this, "Nama jurusan sudah ada");
        return;
    }

    String sql = "INSERT INTO " + TBL + " (nama_jurusan, deskripsi) VALUES (?, ?)";

    try (Connection c = DatabaseConnection.getConnection();
         PreparedStatement p = c.prepareStatement(sql)) {

        p.setString(1, nama);
        p.setString(2, deskripsi);
        p.executeUpdate();

        JOptionPane.showMessageDialog(this, "Data berhasil ditambahkan");
        loadDataJurusan();
        resetForm();

    } catch (SQLException e) {
        JOptionPane.showMessageDialog(this, e.getMessage());
    }
    }//GEN-LAST:event_btnTambahActionPerformed

    private void btnEditActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnEditActionPerformed
    if (selectedId == -1) {
        JOptionPane.showMessageDialog(this, "Pilih data terlebih dahulu");
        return;
    }

    String nama = txtNamaJurusan.getText().trim();
    String deskripsi = txtDeskripsi.getText().trim();

    if (nama.isEmpty() || deskripsi.isEmpty()) {
        JOptionPane.showMessageDialog(this, "Nama jurusan dan deskripsi wajib diisi");
        return;
    }

    if (isDuplicateNama(nama)) {
        JOptionPane.showMessageDialog(this, "Nama jurusan sudah ada");
        return;
    }

    String sql = "UPDATE " + TBL + " SET nama_jurusan=?, deskripsi=? WHERE id=?";

    try (Connection c = DatabaseConnection.getConnection();
         PreparedStatement p = c.prepareStatement(sql)) {

        p.setString(1, nama);
        p.setString(2, deskripsi);
        p.setInt(3, selectedId);
        p.executeUpdate();

        JOptionPane.showMessageDialog(this, "Data berhasil diupdate");
        loadDataJurusan();
        resetForm();

    } catch (SQLException e) {
        JOptionPane.showMessageDialog(this, e.getMessage());
    }
    }//GEN-LAST:event_btnEditActionPerformed

    private void btnHapusActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnHapusActionPerformed
    if (selectedId == -1) {
        JOptionPane.showMessageDialog(this, "Pilih data terlebih dahulu");
        return;
    }

    int confirm = JOptionPane.showConfirmDialog(
        this, "Yakin hapus data ini?", "Konfirmasi",
        JOptionPane.YES_NO_OPTION
    );

    if (confirm == JOptionPane.YES_OPTION) {
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement p = c.prepareStatement(
                 "DELETE FROM " + TBL + " WHERE id=?")) {
            p.setInt(1, selectedId);
            p.executeUpdate();
            loadDataJurusan();
            resetForm();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        }
    }
    }//GEN-LAST:event_btnHapusActionPerformed

    private void btnResetActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnResetActionPerformed
    resetForm();
    }//GEN-LAST:event_btnResetActionPerformed

    private void btnTutupActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnTutupActionPerformed
    this.dispose();
    new DashboardAdminForm("Admin", "admin").setVisible(true);
    }//GEN-LAST:event_btnTutupActionPerformed

    private void tblJurusanMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_tblJurusanMouseClicked
    int row = tblJurusan.getSelectedRow();
    if (row >= 0) {
        selectedId = Integer.parseInt(tableModel.getValueAt(row, 0).toString());
        txtNamaJurusan.setText(tableModel.getValueAt(row, 1).toString());
        txtDeskripsi.setText(tableModel.getValueAt(row, 2).toString());
    }
    }//GEN-LAST:event_tblJurusanMouseClicked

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
            java.util.logging.Logger.getLogger(JurusanForm.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(JurusanForm.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(JurusanForm.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(JurusanForm.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new JurusanForm().setVisible(true);
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnEdit;
    private javax.swing.JButton btnHapus;
    private javax.swing.JButton btnReset;
    private javax.swing.JButton btnTambah;
    private javax.swing.JButton btnTutup;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JLabel lblDeskripsi;
    private javax.swing.JLabel lblJumlahData;
    private javax.swing.JLabel lblNamaJurusan;
    private javax.swing.JTable tblJurusan;
    private javax.swing.JTextField txtDeskripsi;
    private javax.swing.JTextField txtNamaJurusan;
    // End of variables declaration//GEN-END:variables
}
