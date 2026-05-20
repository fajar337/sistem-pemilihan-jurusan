package pemilihan_jurusan;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import javax.swing.JOptionPane;

/**
 *
 * @author [Nama Anda]
 */
public class LoginForm extends javax.swing.JFrame {

    /**
     * Creates new form LoginForm
     */
    public LoginForm() {
        initComponents();
            getRootPane().setDefaultButton(btnLogin);
        // Set judul jendela
        setTitle("Login to Pemilihan Jurusan");
        setupScaledImage(jLabel2, "/pemilihan_jurusan/icons/user.png");
        setupScaledIcon(btnLogin, "/pemilihan_jurusan/icons/login.png", 16, 16);
        setupScaledIcon(btnReset, "/pemilihan_jurusan/icons/reset.png", 16, 16);
        setupScaledIcon(btnExit, "/pemilihan_jurusan/icons/exit.png", 16, 16);
        // Tambahkan action listener untuk tombol Login
        btnLogin.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                handleLogin();
            }
        });
        // Tambahkan action listener untuk tombol Reset
        btnReset.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                txtUsername.setText("");
                txtPassword.setText("");
                cbRole.setSelectedIndex(0);
                chkShowPassword.setSelected(false);
                txtPassword.setEchoChar('*');
            }
        });
        // Tambahkan action listener untuk tombol Exit
        btnExit.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                System.exit(0);
            }
        });
        // Tambahkan action listener untuk checkbox Show Password
        chkShowPassword.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (chkShowPassword.isSelected()) {
                    txtPassword.setEchoChar((char) 0); // Tampilkan karakter
                } else {
                    txtPassword.setEchoChar('*'); // Sembunyikan karakter
                }
            }
        });
        
                // --- TAMBAHKAN INI UNTUK FUNGSI PINDAH FOKUS DENGAN ENTER ---
        txtUsername.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                // Ketika Enter ditekan di txtUsername, pindahkan fokus ke txtPassword
                txtPassword.requestFocusInWindow();
            }
        });
        
                // --- TAMBAHKAN INI UNTUK FUNGSI LOGIN DENGAN ENTER ---
        txtPassword.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                // Ketika Enter ditekan di txtPassword, panggil handleLogin
                handleLogin();
            }
        });
    }

    private void setupScaledIcon(javax.swing.JButton button, String imagePath, int width, int height) {
        java.net.URL imageURL = getClass().getResource(imagePath);
        if (imageURL == null) {
            System.err.println("⚠️ File gambar tombol tidak ditemukan di: " + imagePath);
            return;
        }

        java.awt.Image originalImage = new javax.swing.ImageIcon(imageURL).getImage();
        java.awt.Image scaledImage = originalImage.getScaledInstance(width, height, java.awt.Image.SCALE_SMOOTH);
        button.setIcon(new javax.swing.ImageIcon(scaledImage));
    }

    private void setupScaledImage(javax.swing.JLabel label, String imagePath) {
        // Debug: Cek apakah file ditemukan
        java.net.URL imageURL = getClass().getResource(imagePath);
        if (imageURL == null) {
            System.err.println("⚠️ File gambar tidak ditemukan di: " + imagePath);
            return; // Hentikan proses jika file tidak ditemukan
        }

        System.out.println("✅ File gambar ditemukan: " + imageURL.toString());

        // Load gambar
        java.awt.Image originalImage = new javax.swing.ImageIcon(imageURL).getImage();

        // Debug: Cek apakah gambar berhasil di-load
        if (originalImage == null) {
            System.err.println("⚠️ Gambar tidak bisa dimuat dari: " + imagePath);
            return;
        }

        System.out.println("✅ Gambar berhasil dimuat, ukuran: " + originalImage.getWidth(null) + "x" + originalImage.getHeight(null));

        // Tambahkan listener agar gambar resize saat JLabel diubah ukurannya
        label.addComponentListener(new java.awt.event.ComponentAdapter() {
            @Override
            public void componentResized(java.awt.event.ComponentEvent e) {
                if (originalImage != null) {
                    int width = label.getWidth();
                    int height = label.getHeight();
                    System.out.println("🔄 JLabel di-resize ke: " + width + "x" + height);

                    if (width > 0 && height > 0) {
                        java.awt.Image scaledImage = originalImage.getScaledInstance(
                                width, height, java.awt.Image.SCALE_SMOOTH);
                        label.setIcon(new javax.swing.ImageIcon(scaledImage));
                        System.out.println("✅ Gambar di-resize dan ditampilkan");
                    }
                }
            }
        });

        // Panggil sekali untuk pertama kali agar gambar muncul langsung
        if (label.getWidth() > 0 && label.getHeight() > 0) {
            java.awt.Image scaledImage = originalImage.getScaledInstance(
                    label.getWidth(), label.getHeight(), java.awt.Image.SCALE_SMOOTH);
            label.setIcon(new javax.swing.ImageIcon(scaledImage));
        }
    }

private void handleLogin() {
    String username = txtUsername.getText().trim();
    String password = new String(txtPassword.getPassword());
    String role = (String) cbRole.getSelectedItem();

    if (username.isEmpty() || password.isEmpty()) {
        JOptionPane.showMessageDialog(this, "Username dan Password tidak boleh kosong!", "Error", JOptionPane.ERROR_MESSAGE);
        return;
    }

    try (Connection conn = DatabaseConnection.getConnection()) {

        if ("Admin".equals(role)) {
            String sql = "SELECT username, password FROM admin WHERE username = ? AND password = ?";
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, username);
                ps.setString(2, password);  // plain text, sesuai kolom `password`
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        JOptionPane.showMessageDialog(this, "Login Berhasil sebagai Admin!");
                        this.dispose();
                        // nama admin belum ada di tabel, jadi kirim username 2x gapapa
                        new DashboardAdminForm(username, username).setVisible(true);
                    } else {
                        JOptionPane.showMessageDialog(this,
                                "Login gagal! Periksa Username, Password dan Role.",
                                "Error", JOptionPane.ERROR_MESSAGE);
                    }
                }
            }

        } else if ("Siswa".equals(role)) {

            // Ambil juga kolom status_aktif tanpa memfilter di WHERE supaya kita bisa
            // memeriksa beberapa representasi status di Java.
            String sql = "SELECT nisn, username, password, nama_lengkap, status_aktif "
                       + "FROM siswa "
                       + "WHERE username = ? AND password = ?";
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, username);
                ps.setString(2, password);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        String namaLengkap = rs.getString("nama_lengkap");
                        String status = null;
                        try {
                            // Ambil sebagai string agar cocok dengan tipe apapun di DB
                            status = rs.getString("status_aktif");
                        } catch (SQLException ex) {
                            // jika gagal, biarkan status tetap null
                        }

                        boolean aktif = false;
                        if (status != null) {
                            status = status.trim();
                            // Terima beberapa representasi "aktif"
                            if (status.equals("1")
                                || status.equalsIgnoreCase("aktif")
                                || status.equalsIgnoreCase("true")
                                || status.equalsIgnoreCase("yes")) {
                                aktif = true;
                            }
                        } else {
                            // jika kolom null, coba baca sebagai int (untuk beberapa driver)
                            try {
                                int st = rs.getInt("status_aktif");
                                if (!rs.wasNull() && st == 1) aktif = true;
                            } catch (SQLException ex) {
                                // abaikan
                            }
                        }

                        if (aktif) {
                            JOptionPane.showMessageDialog(this, "Login Berhasil sebagai Siswa!");
                            this.dispose();
                            new SiswaDashboardForm(namaLengkap, username).setVisible(true);
                        } else {
                            JOptionPane.showMessageDialog(this,
                                    "Akun belum aktif. Hubungi admin untuk aktivasi.",
                                    "Error", JOptionPane.ERROR_MESSAGE);
                        }
                    } else {
                        JOptionPane.showMessageDialog(this,
                                "Login gagal! Periksa Username, Password dan Role.",
                                "Error", JOptionPane.ERROR_MESSAGE);
                    }
                }
            }

        } else {
            JOptionPane.showMessageDialog(this, "Role tidak valid!", "Error", JOptionPane.ERROR_MESSAGE);
        }

    } catch (SQLException e) {
        e.printStackTrace();
        JOptionPane.showMessageDialog(this,
                "Terjadi kesalahan saat login: " + e.getMessage(),
                "Error", JOptionPane.ERROR_MESSAGE);
    }
}


    
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jPanel1 = new javax.swing.JPanel();
        jLabelUsername = new javax.swing.JLabel();
        txtUsername = new javax.swing.JTextField();
        jLabelPassword = new javax.swing.JLabel();
        jLabelRole = new javax.swing.JLabel();
        cbRole = new javax.swing.JComboBox<>();
        chkShowPassword = new javax.swing.JCheckBox();
        btnLogin = new javax.swing.JButton();
        btnReset = new javax.swing.JButton();
        btnExit = new javax.swing.JButton();
        jLabel1 = new javax.swing.JLabel();
        jLabel2 = new javax.swing.JLabel();
        txtPassword = new javax.swing.JPasswordField();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        jPanel1.setBorder(javax.swing.BorderFactory.createTitledBorder(null, "Login to Pemilihan Jurusan", javax.swing.border.TitledBorder.CENTER, javax.swing.border.TitledBorder.TOP));
        jPanel1.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jLabelUsername.setText("Username");
        jPanel1.add(jLabelUsername, new org.netbeans.lib.awtextra.AbsoluteConstraints(171, 24, -1, -1));

        txtUsername.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtUsernameActionPerformed(evt);
            }
        });
        jPanel1.add(txtUsername, new org.netbeans.lib.awtextra.AbsoluteConstraints(171, 46, 303, -1));

        jLabelPassword.setText("Password");
        jPanel1.add(jLabelPassword, new org.netbeans.lib.awtextra.AbsoluteConstraints(171, 80, -1, -1));

        jLabelRole.setText("Role");
        jPanel1.add(jLabelRole, new org.netbeans.lib.awtextra.AbsoluteConstraints(379, 80, 37, -1));

        cbRole.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Admin", "Siswa" }));
        jPanel1.add(cbRole, new org.netbeans.lib.awtextra.AbsoluteConstraints(381, 102, 93, -1));

        chkShowPassword.setText("Show Password");
        jPanel1.add(chkShowPassword, new org.netbeans.lib.awtextra.AbsoluteConstraints(171, 136, -1, -1));

        btnLogin.setText("Login");
        jPanel1.add(btnLogin, new org.netbeans.lib.awtextra.AbsoluteConstraints(171, 168, -1, -1));

        btnReset.setText("Reset");
        jPanel1.add(btnReset, new org.netbeans.lib.awtextra.AbsoluteConstraints(249, 168, -1, -1));

        btnExit.setText("Exit");
        jPanel1.add(btnExit, new org.netbeans.lib.awtextra.AbsoluteConstraints(326, 168, -1, -1));

        jLabel1.setText("Info Login");
        jPanel1.add(jLabel1, new org.netbeans.lib.awtextra.AbsoluteConstraints(250, 210, -1, -1));

        jLabel2.setText("jLabel2");
        jLabel2.setPreferredSize(new java.awt.Dimension(225, 183));
        jPanel1.add(jLabel2, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 20, 120, 130));
        jPanel1.add(txtPassword, new org.netbeans.lib.awtextra.AbsoluteConstraints(171, 102, 192, -1));

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, 485, Short.MAX_VALUE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, 241, Short.MAX_VALUE)
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void txtUsernameActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtUsernameActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtUsernameActionPerformed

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
            java.util.logging.Logger.getLogger(LoginForm.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(LoginForm.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(LoginForm.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(LoginForm.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new LoginForm().setVisible(true);
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnExit;
    private javax.swing.JButton btnLogin;
    private javax.swing.JButton btnReset;
    private javax.swing.JComboBox<String> cbRole;
    private javax.swing.JCheckBox chkShowPassword;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabelPassword;
    private javax.swing.JLabel jLabelRole;
    private javax.swing.JLabel jLabelUsername;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPasswordField txtPassword;
    private javax.swing.JTextField txtUsername;
    // End of variables declaration//GEN-END:variables
}
