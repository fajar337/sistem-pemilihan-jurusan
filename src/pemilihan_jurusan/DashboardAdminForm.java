package pemilihan_jurusan;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

/**
 * DashboardAdminForm - versi diperbarui agar logo selalu muncul ulang
 */
public class DashboardAdminForm extends javax.swing.JFrame {
    private String namaAdmin;
    private String usernameAdmin;
    private Image originalLogoImage; // gambar asli logo

    // ----------------- Konstruktor utama (dengan parameter) -----------------
    public DashboardAdminForm(String nama, String username) {
        this.namaAdmin = nama;
        this.usernameAdmin = username;

        initComponents();               // generated UI initialization (NetBeans)
        // Setup icons (aman jika resource tidak ditemukan)
        setupScaledIcon(jButton1, "/pemilihan_jurusan/icons/data-siswa.png", 24, 24);
        setupScaledIcon(jButton2, "/pemilihan_jurusan/icons/minat-bakat.png", 24, 24);
        setupScaledIcon(jButton3, "/pemilihan_jurusan/icons/nilai-akademik.png", 24, 24);
        setupScaledIcon(jButton4, "/pemilihan_jurusan/icons/jurusan-pt.png", 24, 24);
        setupScaledIcon(jButton5, "/pemilihan_jurusan/icons/training-model.png", 24, 24);
        setupScaledIcon(jButton6, "/pemilihan_jurusan/icons/evaluasi-model.png", 24, 24);
        setupScaledIcon(jButton7, "/pemilihan_jurusan/icons/rekomendasi-jurusan.png", 24, 24);
        setupScaledIcon(jButton8, "/pemilihan_jurusan/icons/laporan-sistem.png", 24, 24);

        setupDashboard();
        loadLogoImage();

        // Pastikan logo di-resize setiap kali frame di-resize
        this.addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent e) {
                resizeLogoImage();
            }
        });

        // Pastikan resize juga dipanggil saat window dibuka atau diaktifkan
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowOpened(WindowEvent e) {
                SwingUtilities.invokeLater(() -> resizeLogoImage());
            }

            @Override
            public void windowActivated(WindowEvent e) {
                SwingUtilities.invokeLater(() -> resizeLogoImage());
            }
        });

        // (opsional) menjadikan tooltip agar UX lebih baik
        jButton1.setToolTipText("Data Siswa");
        jButton2.setToolTipText("Minat & Bakat");
        jButton3.setToolTipText("Nilai Akademik");
        jButton4.setToolTipText("Data Jurusan PT");
        jButton5.setToolTipText("Training Model");
        jButton6.setToolTipText("Evaluasi Model");
        jButton7.setToolTipText("Rekomendasi Jurusan");
        jButton8.setToolTipText("Laporan Sistem");
    }

    // ----------------- Konstruktor default (harus ada) -----------------
    public DashboardAdminForm() {
        initComponents();
        setTitle("Dashboard Admin");
        // lakukan setup icon & logo juga agar identik dengan konstruktor ber-parameter
        setupScaledIcon(jButton1, "/pemilihan_jurusan/icons/data-siswa.png", 24, 24);
        setupScaledIcon(jButton2, "/pemilihan_jurusan/icons/minat-bakat.png", 24, 24);
        setupScaledIcon(jButton3, "/pemilihan_jurusan/icons/nilai-akademik.png", 24, 24);
        setupScaledIcon(jButton4, "/pemilihan_jurusan/icons/jurusan-pt.png", 24, 24);
        setupScaledIcon(jButton5, "/pemilihan_jurusan/icons/training-model.png", 24, 24);
        setupScaledIcon(jButton6, "/pemilihan_jurusan/icons/evaluasi-model.png", 24, 24);
        setupScaledIcon(jButton7, "/pemilihan_jurusan/icons/rekomendasi-jurusan.png", 24, 24);
        setupScaledIcon(jButton8, "/pemilihan_jurusan/icons/laporan-sistem.png", 24, 24);

        setupDashboard();
        loadLogoImage();

        this.addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent e) {
                resizeLogoImage();
            }
        });

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowOpened(WindowEvent e) {
                SwingUtilities.invokeLater(() -> resizeLogoImage());
            }

            @Override
            public void windowActivated(WindowEvent e) {
                SwingUtilities.invokeLater(() -> resizeLogoImage());
            }
        });
    }

    // ----------------- Utility: set icon scaled untuk tombol -----------------
    private void setupScaledIcon(javax.swing.JButton button, String imagePath, int width, int height) {
        if (button == null) return;
        java.net.URL imageURL = getClass().getResource(imagePath);
        if (imageURL == null) {
            System.err.println("⚠️ File gambar tombol tidak ditemukan di: " + imagePath);
            return;
        }
        Image originalImage = new javax.swing.ImageIcon(imageURL).getImage();
        Image scaledImage = originalImage.getScaledInstance(width, height, Image.SCALE_SMOOTH);
        button.setIcon(new javax.swing.ImageIcon(scaledImage));
    }

    // ----------------- Setup tampilan dashboard -----------------
    private void setupDashboard() {
        if (jLabelAdminInfo != null) {
            jLabelAdminInfo.setText((namaAdmin != null ? namaAdmin : "Admin") + " (" + (usernameAdmin != null ? usernameAdmin : "") + ")");
        }
        if (jPanel3 != null) {
            jPanel3.revalidate();
        }
    }

    // ----------------- Load & resize logo robust -----------------
    private void loadLogoImage() {
        java.net.URL logoURL = getClass().getResource("/pemilihan_jurusan/icons/logo.png");
        if (logoURL != null) {
            originalLogoImage = new ImageIcon(logoURL).getImage();
            // Panggil resize setelah layout selesai
            SwingUtilities.invokeLater(() -> resizeLogoImage());
        } else {
            System.err.println("⚠️ File logo.png tidak ditemukan di: /pemilihan_jurusan/icons/logo.png");
        }
    }

    private void resizeLogoImage() {
        if (originalLogoImage == null || jLabelLogo == null) return;
        int width = jLabelLogo.getWidth();
        int height = jLabelLogo.getHeight();
        if (width <= 0 || height <= 0) return;
        Image scaled = originalLogoImage.getScaledInstance(width, height, Image.SCALE_SMOOTH);
        jLabelLogo.setIcon(new ImageIcon(scaled));
    }
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jToolBar1 = new javax.swing.JToolBar();
        jButton1 = new javax.swing.JButton();
        jButton2 = new javax.swing.JButton();
        jButton3 = new javax.swing.JButton();
        jButton4 = new javax.swing.JButton();
        jButton5 = new javax.swing.JButton();
        jButton6 = new javax.swing.JButton();
        jButton7 = new javax.swing.JButton();
        jButton8 = new javax.swing.JButton();
        jPanel1 = new javax.swing.JPanel();
        jPanel3 = new javax.swing.JPanel();
        jLabelTitle = new javax.swing.JLabel();
        jLabelSubtitle = new javax.swing.JLabel();
        jLabelLogo = new javax.swing.JLabel();
        jPanel2 = new javax.swing.JPanel();
        btnLogout = new javax.swing.JButton();
        jLabelAdminInfo = new javax.swing.JLabel();
        jMenuBar1 = new javax.swing.JMenuBar();
        menuFile = new javax.swing.JMenu();
        menuMasterData = new javax.swing.JMenu();
        menuTraining = new javax.swing.JMenu();
        menuPrediksi = new javax.swing.JMenu();
        menuLaporan = new javax.swing.JMenu();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setTitle("Dashboard Admin - Pemilihan Jurusan");
        setPreferredSize(new java.awt.Dimension(850, 438));

        jToolBar1.setRollover(true);

        jButton1.setText("Data Siswa");
        jButton1.setBorderPainted(false);
        jButton1.setContentAreaFilled(false);
        jButton1.setFocusPainted(false);
        jButton1.setFocusable(false);
        jButton1.setHorizontalTextPosition(javax.swing.SwingConstants.CENTER);
        jButton1.setVerticalTextPosition(javax.swing.SwingConstants.BOTTOM);
        jButton1.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton1ActionPerformed(evt);
            }
        });
        jToolBar1.add(jButton1);

        jButton2.setText("Minat Bakat");
        jButton2.setBorderPainted(false);
        jButton2.setContentAreaFilled(false);
        jButton2.setFocusPainted(false);
        jButton2.setFocusable(false);
        jButton2.setHorizontalTextPosition(javax.swing.SwingConstants.CENTER);
        jButton2.setVerticalTextPosition(javax.swing.SwingConstants.BOTTOM);
        jButton2.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton2ActionPerformed(evt);
            }
        });
        jToolBar1.add(jButton2);

        jButton3.setText("Nilai Akademik");
        jButton3.setBorderPainted(false);
        jButton3.setContentAreaFilled(false);
        jButton3.setFocusPainted(false);
        jButton3.setFocusable(false);
        jButton3.setHorizontalTextPosition(javax.swing.SwingConstants.CENTER);
        jButton3.setVerticalTextPosition(javax.swing.SwingConstants.BOTTOM);
        jButton3.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton3ActionPerformed(evt);
            }
        });
        jToolBar1.add(jButton3);

        jButton4.setText("Jurusan PT");
        jButton4.setBorderPainted(false);
        jButton4.setContentAreaFilled(false);
        jButton4.setFocusPainted(false);
        jButton4.setFocusable(false);
        jButton4.setHorizontalTextPosition(javax.swing.SwingConstants.CENTER);
        jButton4.setVerticalTextPosition(javax.swing.SwingConstants.BOTTOM);
        jButton4.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton4ActionPerformed(evt);
            }
        });
        jToolBar1.add(jButton4);

        jButton5.setText("Training Model");
        jButton5.setBorderPainted(false);
        jButton5.setContentAreaFilled(false);
        jButton5.setFocusPainted(false);
        jButton5.setFocusable(false);
        jButton5.setHorizontalTextPosition(javax.swing.SwingConstants.CENTER);
        jButton5.setVerticalTextPosition(javax.swing.SwingConstants.BOTTOM);
        jButton5.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton5ActionPerformed(evt);
            }
        });
        jToolBar1.add(jButton5);

        jButton6.setText("Evaluasi Model");
        jButton6.setBorderPainted(false);
        jButton6.setContentAreaFilled(false);
        jButton6.setFocusPainted(false);
        jButton6.setFocusable(false);
        jButton6.setHorizontalTextPosition(javax.swing.SwingConstants.CENTER);
        jButton6.setVerticalTextPosition(javax.swing.SwingConstants.BOTTOM);
        jButton6.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton6ActionPerformed(evt);
            }
        });
        jToolBar1.add(jButton6);

        jButton7.setText("Rekomendasi Jurusan");
        jButton7.setBorderPainted(false);
        jButton7.setContentAreaFilled(false);
        jButton7.setFocusPainted(false);
        jButton7.setFocusable(false);
        jButton7.setHorizontalTextPosition(javax.swing.SwingConstants.CENTER);
        jButton7.setVerticalTextPosition(javax.swing.SwingConstants.BOTTOM);
        jButton7.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton7ActionPerformed(evt);
            }
        });
        jToolBar1.add(jButton7);

        jButton8.setText("Laporan Sistem");
        jButton8.setBorderPainted(false);
        jButton8.setContentAreaFilled(false);
        jButton8.setFocusPainted(false);
        jButton8.setFocusable(false);
        jButton8.setHorizontalTextPosition(javax.swing.SwingConstants.CENTER);
        jButton8.setVerticalTextPosition(javax.swing.SwingConstants.BOTTOM);
        jButton8.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton8ActionPerformed(evt);
            }
        });
        jToolBar1.add(jButton8);

        jPanel1.setBackground(new java.awt.Color(0, 128, 200));
        jPanel1.setLayout(new java.awt.BorderLayout());

        jPanel3.setBackground(new java.awt.Color(0, 128, 200));

        jLabelTitle.setFont(new java.awt.Font("Arial", 1, 16)); // NOI18N
        jLabelTitle.setForeground(new java.awt.Color(255, 255, 255));
        jLabelTitle.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabelTitle.setText("SISTEM PENDUKUNG KEPUTUSAN");

        jLabelSubtitle.setFont(new java.awt.Font("Arial", 0, 12)); // NOI18N
        jLabelSubtitle.setForeground(new java.awt.Color(255, 255, 255));
        jLabelSubtitle.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabelSubtitle.setText("REKOMENDASI JURUSAN PERGURUAN TINGGI");

        jLabelLogo.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabelLogo.setText("jLabel3");

        javax.swing.GroupLayout jPanel3Layout = new javax.swing.GroupLayout(jPanel3);
        jPanel3.setLayout(jPanel3Layout);
        jPanel3Layout.setHorizontalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                        .addGroup(jPanel3Layout.createSequentialGroup()
                            .addGap(266, 266, 266)
                            .addComponent(jLabelSubtitle))
                        .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel3Layout.createSequentialGroup()
                            .addGap(260, 260, 260)
                            .addComponent(jLabelTitle)))
                    .addGroup(jPanel3Layout.createSequentialGroup()
                        .addGap(289, 289, 289)
                        .addComponent(jLabelLogo, javax.swing.GroupLayout.PREFERRED_SIZE, 210, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addContainerGap(308, Short.MAX_VALUE))
        );
        jPanel3Layout.setVerticalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addGap(24, 24, 24)
                .addComponent(jLabelTitle)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jLabelSubtitle)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jLabelLogo, javax.swing.GroupLayout.DEFAULT_SIZE, 204, Short.MAX_VALUE)
                .addGap(33, 33, 33))
        );

        jPanel1.add(jPanel3, java.awt.BorderLayout.CENTER);

        btnLogout.setText("Logout");
        btnLogout.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnLogoutActionPerformed(evt);
            }
        });

        jLabelAdminInfo.setFont(new java.awt.Font("Arial", 1, 12)); // NOI18N
        jLabelAdminInfo.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);
        jLabelAdminInfo.setText("Admin: Admin Tester");

        menuFile.setText("File");
        jMenuBar1.add(menuFile);

        menuMasterData.setText("Master Data");
        jMenuBar1.add(menuMasterData);

        menuTraining.setText("Training");
        jMenuBar1.add(menuTraining);

        menuPrediksi.setText("Prediksi");
        jMenuBar1.add(menuPrediksi);

        menuLaporan.setText("Laporan");
        jMenuBar1.add(menuLaporan);

        setJMenuBar(jMenuBar1);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addComponent(jToolBar1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabelAdminInfo)
                    .addGroup(layout.createSequentialGroup()
                        .addGap(26, 26, 26)
                        .addComponent(btnLogout)))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jPanel2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
            .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jPanel2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(jLabelAdminInfo)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btnLogout))
                    .addComponent(jToolBar1, javax.swing.GroupLayout.PREFERRED_SIZE, 53, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, 318, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void jButton1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton1ActionPerformed
        // dispose current dashboard and open new SiswaDashboardForm
        this.dispose();
        SiswaDashboardForm s = new SiswaDashboardForm("Admin", "admin_user", null);
        // pastikan pack/location sebelum visible (opsional)
        s.pack();
        s.setLocationRelativeTo(null);
        s.setVisible(true);
    }//GEN-LAST:event_jButton1ActionPerformed

    private void jButton2ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton2ActionPerformed
        this.dispose();
        MinatBakatForm m = new MinatBakatForm();
        m.pack();
        m.setLocationRelativeTo(null);
        m.setVisible(true);
    }//GEN-LAST:event_jButton2ActionPerformed

    private void jButton3ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton3ActionPerformed
            this.dispose();
        NilaiAkademikForm m = new NilaiAkademikForm();
        m.pack();
        m.setLocationRelativeTo(null);
        m.setVisible(true);
    }//GEN-LAST:event_jButton3ActionPerformed

    private void jButton4ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton4ActionPerformed
        this.dispose();
        JurusanForm m = new JurusanForm();
        m.pack();
        m.setLocationRelativeTo(null);
        m.setVisible(true);
    }//GEN-LAST:event_jButton4ActionPerformed

    private void jButton5ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton5ActionPerformed
        this.dispose();
        TrainingModelForm m = new TrainingModelForm();
        m.pack();
        m.setLocationRelativeTo(null);
        m.setVisible(true);
    }//GEN-LAST:event_jButton5ActionPerformed

    private void jButton6ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton6ActionPerformed
        this.dispose();
        EvaluasiModelForm m = new EvaluasiModelForm();
        m.pack();
        m.setLocationRelativeTo(null);
        m.setVisible(true);
    }//GEN-LAST:event_jButton6ActionPerformed

    private void jButton7ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton7ActionPerformed
        this.dispose();
        RekomendasiJurusanForm m = new RekomendasiJurusanForm();
        m.pack();
        m.setLocationRelativeTo(null);
        m.setVisible(true);
    }//GEN-LAST:event_jButton7ActionPerformed

    private void jButton8ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton8ActionPerformed
        this.dispose();
        LaporanSistemForm m = new LaporanSistemForm();
        m.pack();
        m.setLocationRelativeTo(null);
        m.setVisible(true);
    }//GEN-LAST:event_jButton8ActionPerformed

    private void btnLogoutActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnLogoutActionPerformed
    this.dispose();
new LoginForm().setVisible(true);
    }//GEN-LAST:event_btnLogoutActionPerformed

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
            java.util.logging.Logger.getLogger(DashboardAdminForm.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(DashboardAdminForm.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(DashboardAdminForm.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(DashboardAdminForm.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new DashboardAdminForm("Admin", "Admin Tester").setVisible(true);
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnLogout;
    private javax.swing.JButton jButton1;
    private javax.swing.JButton jButton2;
    private javax.swing.JButton jButton3;
    private javax.swing.JButton jButton4;
    private javax.swing.JButton jButton5;
    private javax.swing.JButton jButton6;
    private javax.swing.JButton jButton7;
    private javax.swing.JButton jButton8;
    private javax.swing.JLabel jLabelAdminInfo;
    private javax.swing.JLabel jLabelLogo;
    private javax.swing.JLabel jLabelSubtitle;
    private javax.swing.JLabel jLabelTitle;
    private javax.swing.JMenuBar jMenuBar1;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JToolBar jToolBar1;
    private javax.swing.JMenu menuFile;
    private javax.swing.JMenu menuLaporan;
    private javax.swing.JMenu menuMasterData;
    private javax.swing.JMenu menuPrediksi;
    private javax.swing.JMenu menuTraining;
    // End of variables declaration//GEN-END:variables
}
