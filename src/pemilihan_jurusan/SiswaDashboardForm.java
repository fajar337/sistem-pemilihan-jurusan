package pemilihan_jurusan;

import com.toedter.calendar.JDateChooser;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.sql.*;
import java.text.SimpleDateFormat;
import java.util.Date;

public class SiswaDashboardForm extends javax.swing.JFrame {

    private String namaSiswaLogin;
    private String usernameSiswaLogin;
    private String nisnSiswaLogin;
    private String rolePengguna;
    private DefaultTableModel tableModel;
    private final SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");

    public SiswaDashboardForm(String nama, String username) {
        this.namaSiswaLogin = nama;
        this.usernameSiswaLogin = username;
        this.rolePengguna = "SISWA";

        initComponents();
        initStatusCombo();
        setTitle("Dashboard Siswa - " + nama);

        ambilNISNSiswa();
        setupTabel();
        muatDataSiswa();
        setupFormSiswa();
        disableForm();
    }

    public SiswaDashboardForm(String namaSiswa, String usernameSiswa, String nisnSiswa) {
        this.namaSiswaLogin = namaSiswa;
        this.usernameSiswaLogin = usernameSiswa;
        this.nisnSiswaLogin = nisnSiswa;
        this.rolePengguna = "ADMIN";

        initComponents();
        initStatusCombo();

        if (nisnSiswa == null) setTitle("Manajemen Siswa");
        else setTitle("Manajemen Siswa - " + namaSiswa);

        setupTabel();
        if (nisnSiswa == null) {
            setupFormAdmin();
            disableForm();
        } else {
            muatDataSatuSiswa(nisnSiswa);
            setupFormAdmin();
            disableForm();
        }
    }

    // -----------------------------
    // INIT STATUS COMBO
    // -----------------------------
    private void initStatusCombo() {
        if (cmbStatusAktif != null) {
            cmbStatusAktif.setModel(new DefaultComboBoxModel<>(new String[]{"Aktif", "Nonaktif"}));
        }
    }

    // -----------------------------
    // AMBIL NISN SISWA LOGIN
    // -----------------------------
    private void ambilNISNSiswa() {
        String sql = "SELECT nisn FROM siswa WHERE username = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, usernameSiswaLogin);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) nisnSiswaLogin = rs.getString("nisn");
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Gagal mengambil NISN siswa!");
            e.printStackTrace();
        }
    }

    // -----------------------------
    // SETUP TABEL
    // -----------------------------
    private void setupTabel() {
        tableModel = new DefaultTableModel();
        tableModel.addColumn("NISN");
        tableModel.addColumn("Nama");
        tableModel.addColumn("Username");
        tableModel.addColumn("Email");
        tableModel.addColumn("Kelas");
        tableModel.addColumn("Jenis Kelamin");
        tableModel.addColumn("Tanggal Lahir");
        tableModel.addColumn("Alamat");
        tableModel.addColumn("Status");

        tblDataSiswa.setModel(tableModel);
        tblDataSiswa.getTableHeader().setReorderingAllowed(false);
    }

    // -----------------------------
    // MUAT DATA 1 SISWA LOGIN
    // -----------------------------
    private void muatDataSiswa() {
        tableModel.setRowCount(0);

        String sql = "SELECT * FROM siswa WHERE nisn = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, nisnSiswaLogin);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    masukkanBarisTabel(rs);
                    isiForm(rs);
                }
            }

            updateJumlahDataLabel();

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Gagal memuat data siswa!");
            e.printStackTrace();
        }
    }

    // -----------------------------
    // MUAT SEMUA DATA (ADMIN)
    // -----------------------------
    private void muatSemuaDataSiswa() {
        tableModel.setRowCount(0);

        String sql = "SELECT * FROM siswa";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) masukkanBarisTabel(rs);

            updateJumlahDataLabel();

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Gagal memuat semua data siswa!");
            e.printStackTrace();
        }
    }

    // -----------------------------
    // MUAT 1 SISWA (ADMIN EDIT)
    // -----------------------------
    private void muatDataSatuSiswa(String nisn) {

        String sql = "SELECT * FROM siswa WHERE nisn = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, nisn);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) isiForm(rs);
            }

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Gagal memuat data siswa!");
            e.printStackTrace();
        }
    }

    // -----------------------------
    // MASUKKAN KE TABEL
    // -----------------------------
    private void masukkanBarisTabel(ResultSet rs) throws SQLException {
        tableModel.addRow(new Object[]{
                rs.getString("nisn"),
                rs.getString("nama_lengkap"),
                rs.getString("username"),
                rs.getString("email"),
                rs.getString("kelas"),
                rs.getString("jenis_kelamin"),
                rs.getString("tanggal_lahir"),
                rs.getString("alamat"),
                rs.getString("status_aktif")
        });
    }

    // -----------------------------
    // ISI FORM DARI RESULTSET
    // -----------------------------
    private void isiForm(ResultSet rs) throws SQLException {

        txtNISN.setText(rs.getString("nisn"));
        txtNamaLengkap.setText(rs.getString("nama_lengkap"));
        txtUsername.setText(rs.getString("username"));
        txtEmail.setText(rs.getString("email"));
        txtAreaAlamat.setText(rs.getString("alamat"));

        cmbJenisKelamin.setSelectedItem(rs.getString("jenis_kelamin"));
        cmbStatusAktif.setSelectedItem(rs.getString("status_aktif"));

        String tgl = rs.getString("tanggal_lahir");
        if (tgl != null && !tgl.isEmpty()) {
            try { dateChooserTanggalLahir.setDate(sdf.parse(tgl)); }
            catch (Exception ex) { dateChooserTanggalLahir.setDate(null); }
        } else {
            dateChooserTanggalLahir.setDate(null);
        }

        txtPassword.setText("");
    }

        private void simpanPerubahan() {

        String nisn = txtNISN.getText().trim();
        String nama = txtNamaLengkap.getText().trim();
        String user = txtUsername.getText().trim();
        String pass = txtPassword.getText().trim();
        String email = txtEmail.getText().trim();
        String jk = (String) cmbJenisKelamin.getSelectedItem();
        String status = (String) cmbStatusAktif.getSelectedItem();
        String alamat = txtAreaAlamat.getText().trim();
        String tgl = null;

        if (dateChooserTanggalLahir.getDate() != null)
            tgl = sdf.format(dateChooserTanggalLahir.getDate());

        if (nama.isEmpty() || user.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Nama dan Username wajib diisi!");
            return;
        }

        StringBuilder sql = new StringBuilder();
        sql.append("UPDATE siswa SET nama_lengkap=?, username=?, email=?, jenis_kelamin=?, tanggal_lahir=?, alamat=?, status_aktif=?");
        if (!pass.isEmpty()) sql.append(", password=?");
        sql.append(" WHERE nisn=?");

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {

            int i = 1;
            ps.setString(i++, nama);
            ps.setString(i++, user);
            ps.setString(i++, email);
            ps.setString(i++, jk);
            ps.setString(i++, tgl);
            ps.setString(i++, alamat);
            ps.setString(i++, status);

            if (!pass.isEmpty())
                ps.setString(i++, pass);

            ps.setString(i, nisn);

            int rows = ps.executeUpdate();
            if (rows > 0) JOptionPane.showMessageDialog(this, "Data berhasil diperbarui!");
            else JOptionPane.showMessageDialog(this, "Tidak ada perubahan.");

            if (rolePengguna.equals("ADMIN"))
                muatSemuaDataSiswa();
            else
                muatDataSiswa();

            disableForm();

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Gagal menyimpan perubahan!");
            e.printStackTrace();
        }
    }

    // -----------------------------
    // FORM STATE
    // -----------------------------
    private void disableForm() {
        txtNamaLengkap.setEditable(false);
        txtUsername.setEditable(false);
        txtPassword.setEditable(false);
        txtEmail.setEditable(false);
        txtAreaAlamat.setEditable(false);
        cmbJenisKelamin.setEnabled(false);
        cmbStatusAktif.setEnabled(false);
        dateChooserTanggalLahir.setEnabled(false);
    }

    private void enableForm() {
        txtNamaLengkap.setEditable(true);
        txtUsername.setEditable(true);
        txtPassword.setEditable(true);
        txtEmail.setEditable(true);
        txtAreaAlamat.setEditable(true);
        cmbJenisKelamin.setEnabled(true);
        cmbStatusAktif.setEnabled(true);
        dateChooserTanggalLahir.setEnabled(true);
    }

    private void setupFormSiswa() {
        btnTambah.setVisible(false);
        btnHapus.setVisible(false);
        txtCariSiswa.setVisible(false);
        btnCari.setVisible(false);
        lblJumlahData.setVisible(false);
    }

    private void setupFormAdmin() {
        btnTambah.setVisible(true);
        btnHapus.setVisible(true);
        txtCariSiswa.setVisible(true);
        btnCari.setVisible(true);
        lblJumlahData.setVisible(true);
        muatSemuaDataSiswa();
    }

    private void updateJumlahDataLabel() {
        lblJumlahData.setText("Jumlah Data: " + tableModel.getRowCount());
    }

    private void resetForm() {
    txtNamaLengkap.setText("");
    txtUsername.setText("");
    txtPassword.setText("");
    txtEmail.setText("");
    cmbJenisKelamin.setSelectedIndex(0);
    cmbStatusAktif.setSelectedIndex(0);
    dateChooserTanggalLahir.setDate(null);
    txtAreaAlamat.setText("");
}

    private void cariSiswa(String keyword) {
    tableModel.setRowCount(0);

    String sql = "SELECT * FROM siswa WHERE "
               + "nisn LIKE ? OR "
               + "nama_lengkap LIKE ? OR "
               + "username LIKE ?";

    try (Connection conn = DatabaseConnection.getConnection();
         PreparedStatement ps = conn.prepareStatement(sql)) {

        String cari = "%" + keyword + "%";
        ps.setString(1, cari);
        ps.setString(2, cari);
        ps.setString(3, cari);

        ResultSet rs = ps.executeQuery();
        while (rs.next()) {
            masukkanBarisTabel(rs);
        }

        updateJumlahDataLabel();

    } catch (SQLException e) {
        JOptionPane.showMessageDialog(this, "Gagal mencari data siswa!");
        e.printStackTrace();
    }
}

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jLabel4 = new javax.swing.JLabel();
        jPanel1 = new javax.swing.JPanel();
        lblCariSiswa = new javax.swing.JLabel();
        txtCariSiswa = new javax.swing.JTextField();
        btnCari = new javax.swing.JButton();
        jScrollPane1 = new javax.swing.JScrollPane();
        tblDataSiswa = new javax.swing.JTable();
        btnImportExcel = new javax.swing.JButton();
        lblNISN = new javax.swing.JLabel();
        lblNamaLengkap = new javax.swing.JLabel();
        lblUsername = new javax.swing.JLabel();
        lblPassword = new javax.swing.JLabel();
        lblJenisKelamin = new javax.swing.JLabel();
        lblTanggalLahir = new javax.swing.JLabel();
        lblAlamat = new javax.swing.JLabel();
        lblEmail = new javax.swing.JLabel();
        lblStatusAktif = new javax.swing.JLabel();
        txtNISN = new javax.swing.JTextField();
        txtNamaLengkap = new javax.swing.JTextField();
        txtUsername = new javax.swing.JTextField();
        txtPassword = new javax.swing.JPasswordField();
        cmbJenisKelamin = new javax.swing.JComboBox<>();
        txtAreaAlamat1 = new javax.swing.JScrollPane();
        txtAreaAlamat = new javax.swing.JTextArea();
        txtEmail = new javax.swing.JTextField();
        cmbStatusAktif = new javax.swing.JComboBox<>();
        dateChooserTanggalLahir = new com.toedter.calendar.JDateChooser();
        jPanel2 = new javax.swing.JPanel();
        btnTambah = new javax.swing.JButton();
        btnEdit = new javax.swing.JButton();
        btnHapus = new javax.swing.JButton();
        btnReset = new javax.swing.JButton();
        btnTutup = new javax.swing.JButton();
        lblJumlahData = new javax.swing.JLabel();

        jLabel4.setText("jLabel4");

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        lblCariSiswa.setText("Nama Siswa");

        txtCariSiswa.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtCariSiswaActionPerformed(evt);
            }
        });

        btnCari.setText("Cari");
        btnCari.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnCariActionPerformed(evt);
            }
        });

        jScrollPane1.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                jScrollPane1MouseClicked(evt);
            }
        });

        tblDataSiswa.setAutoCreateRowSorter(true);
        tblDataSiswa.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null}
            },
            new String [] {
                "NISN", "Nama", "Username", "JK", "Tanggal Lahir", "Email", "Aktif"
            }
        ));
        tblDataSiswa.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
        tblDataSiswa.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                tblDataSiswaMouseClicked(evt);
            }
        });
        jScrollPane1.setViewportView(tblDataSiswa);

        btnImportExcel.setText("Import");

        lblNISN.setText("NISN");

        lblNamaLengkap.setText("Nama Lengkap");

        lblUsername.setText("Username");

        lblPassword.setText("Password");

        lblJenisKelamin.setText("Jenis Kelamin");

        lblTanggalLahir.setText("Tanggal Lahir");

        lblAlamat.setText("Alamat");

        lblEmail.setText("Email");

        lblStatusAktif.setText("Status Aktif");

        cmbJenisKelamin.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "L", "P" }));

        txtAreaAlamat.setColumns(20);
        txtAreaAlamat.setRows(5);
        txtAreaAlamat1.setViewportView(txtAreaAlamat);

        cmbStatusAktif.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Aktif", "Tidak" }));

        dateChooserTanggalLahir.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                dateChooserTanggalLahirMouseClicked(evt);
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

        lblJumlahData.setText("Jumlah Data: 0");

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(lblJumlahData)
                .addGap(236, 236, 236)
                .addComponent(btnTambah)
                .addGap(18, 18, 18)
                .addComponent(btnEdit)
                .addGap(20, 20, 20)
                .addComponent(btnHapus)
                .addGap(18, 18, 18)
                .addComponent(btnReset)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(btnTutup))
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel2Layout.createSequentialGroup()
                .addContainerGap(12, Short.MAX_VALUE)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnTambah)
                    .addComponent(btnEdit)
                    .addComponent(btnHapus)
                    .addComponent(btnReset)
                    .addComponent(btnTutup)
                    .addComponent(lblJumlahData))
                .addContainerGap())
        );

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addGroup(jPanel1Layout.createSequentialGroup()
                                .addComponent(lblCariSiswa)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                .addComponent(txtCariSiswa, javax.swing.GroupLayout.PREFERRED_SIZE, 336, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(btnCari)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(btnImportExcel))
                            .addComponent(jScrollPane1))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addComponent(lblNISN, javax.swing.GroupLayout.PREFERRED_SIZE, 37, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(lblNamaLengkap, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(lblUsername, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(lblPassword, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(lblJenisKelamin, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(lblTanggalLahir, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(lblAlamat, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(lblEmail, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(lblStatusAktif, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                            .addComponent(txtNISN, javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(txtAreaAlamat1, javax.swing.GroupLayout.PREFERRED_SIZE, 0, Short.MAX_VALUE)
                            .addComponent(txtNamaLengkap, javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(txtUsername, javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(txtPassword, javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(txtEmail, javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(dateChooserTanggalLahir, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, 181, Short.MAX_VALUE)
                            .addComponent(cmbJenisKelamin, javax.swing.GroupLayout.Alignment.LEADING, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(cmbStatusAktif, javax.swing.GroupLayout.Alignment.LEADING, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                        .addGap(0, 0, Short.MAX_VALUE))
                    .addComponent(jPanel2, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addContainerGap())
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblCariSiswa)
                    .addComponent(txtCariSiswa, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnCari)
                    .addComponent(btnImportExcel)
                    .addComponent(lblNISN)
                    .addComponent(txtNISN, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(lblNamaLengkap)
                            .addComponent(txtNamaLengkap, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(18, 18, 18)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(lblUsername)
                            .addComponent(txtUsername, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(18, 18, 18)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(lblPassword)
                            .addComponent(txtPassword, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(18, 18, 18)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(lblJenisKelamin)
                            .addComponent(cmbJenisKelamin, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(18, 18, 18)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                            .addComponent(lblTanggalLahir)
                            .addComponent(dateChooserTanggalLahir, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(jPanel1Layout.createSequentialGroup()
                                .addGap(18, 18, 18)
                                .addComponent(lblAlamat))
                            .addGroup(jPanel1Layout.createSequentialGroup()
                                .addGap(9, 9, 9)
                                .addComponent(txtAreaAlamat1, javax.swing.GroupLayout.PREFERRED_SIZE, 47, javax.swing.GroupLayout.PREFERRED_SIZE)))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(lblEmail)
                            .addComponent(txtEmail, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(18, 18, 18)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(lblStatusAktif)
                            .addComponent(cmbStatusAktif, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))
                    .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 0, Short.MAX_VALUE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jPanel2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(7, Short.MAX_VALUE))
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        jPanel1.getAccessibleContext().setAccessibleName("Data Siswa");

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void dateChooserTanggalLahirMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_dateChooserTanggalLahirMouseClicked
        // TODO add your handling code here:
    }//GEN-LAST:event_dateChooserTanggalLahirMouseClicked

    private void btnTambahActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnTambahActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_btnTambahActionPerformed

    private void btnEditActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnEditActionPerformed
        if ("Edit".equals(btnEdit.getText())) {
            btnEdit.setText("Simpan");
            enableForm(); // Ini akan set txtPassword.setEditable(true) dan setEchoChar('*')
            // Kosongkan field password agar bisa diisi ulang jika ingin diganti
            if (txtPassword != null) {
                 txtPassword.setText(""); // <-- TAMBAHKAN INI
            }
        } else { // "Simpan"
            simpanPerubahan();
            btnEdit.setText("Edit");
            disableForm(); // Ini akan set txtPassword.setEditable(false) dan setEchoChar('\0')
        }
    }//GEN-LAST:event_btnEditActionPerformed

    private void btnResetActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnResetActionPerformed
       resetForm();
    }//GEN-LAST:event_btnResetActionPerformed

    private void btnTutupActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnTutupActionPerformed
        this.dispose();
        new DashboardAdminForm().setVisible(true);
    }//GEN-LAST:event_btnTutupActionPerformed

    private void jScrollPane1MouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jScrollPane1MouseClicked
        // TODO add your handling code here:
    }//GEN-LAST:event_jScrollPane1MouseClicked

    private void tblDataSiswaMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_tblDataSiswaMouseClicked
        int row = tblDataSiswa.getSelectedRow();
        if (row < 0) return;

        txtNISN.setText(tableModel.getValueAt(row, 0).toString());
        txtNamaLengkap.setText(tableModel.getValueAt(row, 1).toString());
        txtUsername.setText(tableModel.getValueAt(row, 2).toString());
        txtEmail.setText(tableModel.getValueAt(row, 3).toString());
        cmbJenisKelamin.setSelectedItem(tableModel.getValueAt(row, 5).toString());
        txtAreaAlamat.setText(tableModel.getValueAt(row, 7).toString());

        String status = tableModel.getValueAt(row, 8).toString();
        cmbStatusAktif.setSelectedItem(status);

        try {
            String tgl = tableModel.getValueAt(row, 6).toString();
            if (tgl != null && !tgl.isEmpty())
                dateChooserTanggalLahir.setDate(sdf.parse(tgl));
        } catch (Exception ex) {
            dateChooserTanggalLahir.setDate(null);
        }

        txtPassword.setText("");
    }//GEN-LAST:event_tblDataSiswaMouseClicked

    private void txtCariSiswaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtCariSiswaActionPerformed

    }//GEN-LAST:event_txtCariSiswaActionPerformed

    private void btnCariActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCariActionPerformed
    cariSiswa(txtCariSiswa.getText().trim());
    }//GEN-LAST:event_btnCariActionPerformed
private String ambilPasswordDariDatabase(String nisn) {
        String password = null;
        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;

        try {
            conn = DatabaseConnection.getConnection();
            String query = "SELECT password FROM siswa WHERE nisn = ?";
            stmt = conn.prepareStatement(query);
            stmt.setString(1, nisn);
            rs = stmt.executeQuery();

            if (rs.next()) {
                password = rs.getString("password");
            }
        } catch (SQLException e) {
            System.err.println("Error saat mengambil password: " + e.getMessage());
            e.printStackTrace();
        } finally {
            try {
                if (rs != null) rs.close();
                if (stmt != null) stmt.close();
                // Jangan tutup conn jika menggunakan connection pooling
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
        return password;
    }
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
            java.util.logging.Logger.getLogger(SiswaDashboardForm.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(SiswaDashboardForm.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(SiswaDashboardForm.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(SiswaDashboardForm.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new SiswaDashboardForm("Siswa", "Siswa Tester").setVisible(true);
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnCari;
    private javax.swing.JButton btnEdit;
    private javax.swing.JButton btnHapus;
    private javax.swing.JButton btnImportExcel;
    private javax.swing.JButton btnReset;
    private javax.swing.JButton btnTambah;
    private javax.swing.JButton btnTutup;
    private javax.swing.JComboBox<String> cmbJenisKelamin;
    private javax.swing.JComboBox<String> cmbStatusAktif;
    private com.toedter.calendar.JDateChooser dateChooserTanggalLahir;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JLabel lblAlamat;
    private javax.swing.JLabel lblCariSiswa;
    private javax.swing.JLabel lblEmail;
    private javax.swing.JLabel lblJenisKelamin;
    private javax.swing.JLabel lblJumlahData;
    private javax.swing.JLabel lblNISN;
    private javax.swing.JLabel lblNamaLengkap;
    private javax.swing.JLabel lblPassword;
    private javax.swing.JLabel lblStatusAktif;
    private javax.swing.JLabel lblTanggalLahir;
    private javax.swing.JLabel lblUsername;
    private javax.swing.JTable tblDataSiswa;
    private javax.swing.JTextArea txtAreaAlamat;
    private javax.swing.JScrollPane txtAreaAlamat1;
    private javax.swing.JTextField txtCariSiswa;
    private javax.swing.JTextField txtEmail;
    private javax.swing.JTextField txtNISN;
    private javax.swing.JTextField txtNamaLengkap;
    private javax.swing.JPasswordField txtPassword;
    private javax.swing.JTextField txtUsername;
    // End of variables declaration//GEN-END:variables
}
