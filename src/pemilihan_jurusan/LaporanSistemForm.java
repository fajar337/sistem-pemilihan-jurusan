package pemilihan_jurusan;

import java.sql.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.io.File;
import java.io.FileOutputStream;
import javax.swing.JFileChooser;

// Excel
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

// PDF
import com.itextpdf.text.*;
import com.itextpdf.text.pdf.*;
import com.itextpdf.text.Document;
import com.itextpdf.text.PageSize;
import com.itextpdf.text.Paragraph;
import com.itextpdf.text.Font;
import com.itextpdf.text.FontFactory;
import com.itextpdf.text.Element;
import com.itextpdf.text.Image;
import com.itextpdf.text.BaseColor;

import com.itextpdf.text.pdf.PdfWriter;
import com.itextpdf.text.pdf.PdfPTable;
import com.itextpdf.text.pdf.PdfPCell;
import com.itextpdf.text.pdf.draw.LineSeparator;


// Chart
import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import org.jfree.data.category.DefaultCategoryDataset;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

public class LaporanSistemForm extends javax.swing.JFrame {

    public LaporanSistemForm() {
        initComponents();
        initButtonGroup();
    }

    private void initButtonGroup() {
    buttonGroupLaporan.add(rbSiswa);
    buttonGroupLaporan.add(rbNilai);
    buttonGroupLaporan.add(rbMinat);
    buttonGroupLaporan.add(rbJurusan);
    buttonGroupLaporan.add(rbRekomendasi);
    buttonGroupLaporan.add(rbStatistik);
    buttonGroupLaporan.add(rbModel);
    buttonGroupLaporan.add(rbPerbandingan);
    buttonGroupLaporan.add(rbAnalisis);
}

    private void loadLaporanSiswa() {
        DefaultTableModel m = new DefaultTableModel(
            new Object[]{"NISN","Nama","JK","Kelas"},0);
        tblLaporan.setModel(m);

        String sql = "SELECT nisn,nama_lengkap,jenis_kelamin,kelas FROM siswa";

        try (Connection c = DatabaseConnection.getConnection();
             Statement s = c.createStatement();
             ResultSet r = s.executeQuery(sql)) {

            while (r.next()) {
                m.addRow(new Object[]{
                    r.getString("nisn"),
                    r.getString("nama_lengkap"),
                    r.getString("jenis_kelamin"),
                    r.getString("kelas")
                });
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        }
    }

    private void loadLaporanNilai() {
        DefaultTableModel m = new DefaultTableModel(
            new Object[]{"NISN","Nama","MTK","Rata-rata"},0);
        tblLaporan.setModel(m);

        String sql =
            "SELECT s.nisn,s.nama_lengkap,n.mtk_smt1,n.rata_rata_smt1 " +
            "FROM siswa s JOIN nilai_siswa_smkn8_bekasi n ON s.nisn=n.nis";

        try (Connection c = DatabaseConnection.getConnection();
             Statement s = c.createStatement();
             ResultSet r = s.executeQuery(sql)) {

            while (r.next()) {
                m.addRow(new Object[]{
                    r.getString("nisn"),
                    r.getString("nama_lengkap"),
                    r.getDouble("mtk_smt1"),
                    r.getDouble("rata_rata_smt1")
                });
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        }
    }

private void loadLaporanMinat() {
    DefaultTableModel m = new DefaultTableModel(
        new Object[]{"ID", "Nama Minat", "Keterangan"}, 0
    );
    tblLaporan.setModel(m);

    String sql = "SELECT id, nama, keterangan FROM master_minat_bakat";

    try (Connection c = DatabaseConnection.getConnection();
         Statement s = c.createStatement();
         ResultSet r = s.executeQuery(sql)) {

        while (r.next()) {
            m.addRow(new Object[]{
                r.getInt("id"),
                r.getString("nama"),
                r.getString("keterangan")
            });
        }

    } catch (SQLException e) {
        JOptionPane.showMessageDialog(this, e.getMessage(), "DB Error", JOptionPane.ERROR_MESSAGE);
    }
}


    private void loadLaporanJurusan() {
        DefaultTableModel m = new DefaultTableModel(
            new Object[]{"ID","Nama Jurusan","Deskripsi"},0);
        tblLaporan.setModel(m);

        String sql = "SELECT id,nama_jurusan,deskripsi FROM jurusan_rekomendasi";

        try (Connection c = DatabaseConnection.getConnection();
             Statement s = c.createStatement();
             ResultSet r = s.executeQuery(sql)) {

            while (r.next()) {
                m.addRow(new Object[]{
                    r.getInt("id"),
                    r.getString("nama_jurusan"),
                    r.getString("deskripsi")
                });
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        }
    }

    private void loadLaporanRekomendasi() {
        DefaultTableModel m = new DefaultTableModel(
            new Object[]{"NISN","Nama","Minat","Jurusan","Tanggal"},0);
        tblLaporan.setModel(m);

        String sql =
            "SELECT nisn,nama_siswa,minat_bakat,jurusan_rekomendasi,created_at " +
            "FROM hasil_rekomendasi_jurusan";

        try (Connection c = DatabaseConnection.getConnection();
             Statement s = c.createStatement();
             ResultSet r = s.executeQuery(sql)) {

            while (r.next()) {
                m.addRow(new Object[]{
                    r.getString("nisn"),
                    r.getString("nama_siswa"),
                    r.getString("minat_bakat"),
                    r.getString("jurusan_rekomendasi"),
                    r.getTimestamp("created_at")
                });
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        }
    }

    private void loadStatistikRekomendasi() {
        DefaultTableModel m = new DefaultTableModel(
            new Object[]{"Jurusan","Jumlah"},0);
        tblLaporan.setModel(m);

        String sql =
            "SELECT jurusan_rekomendasi,COUNT(*) jumlah " +
            "FROM hasil_rekomendasi_jurusan GROUP BY jurusan_rekomendasi";

        try (Connection c = DatabaseConnection.getConnection();
             Statement s = c.createStatement();
             ResultSet r = s.executeQuery(sql)) {

            while (r.next()) {
                m.addRow(new Object[]{
                    r.getString("jurusan_rekomendasi"),
                    r.getInt("jumlah")
                });
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        }
    }

    private void loadStatistikModel() {
        DefaultTableModel m = new DefaultTableModel(
            new Object[]{"Model","Akurasi","Precision","Recall","F1"},0);
        tblLaporan.setModel(m);

        String sql =
            "SELECT deskripsi_model,akurasi,precision_val,recall_val,f1_score " +
            "FROM model_training";

        try (Connection c = DatabaseConnection.getConnection();
             Statement s = c.createStatement();
             ResultSet r = s.executeQuery(sql)) {

            while (r.next()) {
                m.addRow(new Object[]{
                    r.getString("deskripsi_model"),
                    r.getDouble("akurasi"),
                    r.getDouble("precision_val"),
                    r.getDouble("recall_val"),
                    r.getDouble("f1_score")
                });
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        }
    }

    private void loadAnalisisMinat() {
        DefaultTableModel m = new DefaultTableModel(
            new Object[]{"Minat","Jumlah"},0);
        tblLaporan.setModel(m);

        String sql =
            "SELECT minat_bakat,COUNT(*) jumlah " +
            "FROM hasil_rekomendasi_jurusan GROUP BY minat_bakat";

        try (Connection c = DatabaseConnection.getConnection();
             Statement s = c.createStatement();
             ResultSet r = s.executeQuery(sql)) {

            while (r.next()) {
                m.addRow(new Object[]{
                    r.getString("minat_bakat"),
                    r.getInt("jumlah")
                });
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        }
    }

    /* =====================================================
       GRAFIK
       ===================================================== */
    private void tampilkanGrafikRekomendasi() {
        DefaultCategoryDataset dataset = new DefaultCategoryDataset();

        String sql =
            "SELECT jurusan_rekomendasi,COUNT(*) jumlah " +
            "FROM hasil_rekomendasi_jurusan GROUP BY jurusan_rekomendasi";

        try (Connection c = DatabaseConnection.getConnection();
             Statement s = c.createStatement();
             ResultSet r = s.executeQuery(sql)) {

            while (r.next()) {
                dataset.addValue(
                    r.getInt("jumlah"),
                    "Jumlah",
                    r.getString("jurusan_rekomendasi")
                );
            }

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
            return;
        }

        JFreeChart chart = ChartFactory.createBarChart(
            "Statistik Rekomendasi Jurusan",
            "Jurusan",
            "Jumlah Siswa",
            dataset
        );

        ChartPanel panel = new ChartPanel(chart);
        JOptionPane.showMessageDialog(this, panel, "Grafik", JOptionPane.PLAIN_MESSAGE);
    }
    
private void buatHeaderPDF(Document doc) throws Exception {

    Font fSekolah = FontFactory.getFont(FontFactory.TIMES_BOLD, 14);
    Font fAlamat  = FontFactory.getFont(FontFactory.TIMES_ROMAN, 10);

    // ===== TABEL 3 KOLOM =====
    PdfPTable header = new PdfPTable(3);
    header.setWidthPercentage(100);
    header.setWidths(new float[]{1, 4, 1}); // kiri - tengah - kanan

    // ===== LOGO (KOLOM KIRI) =====
    PdfPCell cellLogo;
    try {
        Image logo = Image.getInstance("src/pemilihan_jurusan/icons/logo.png");
        logo.scaleAbsolute(60, 60);
        cellLogo = new PdfPCell(logo);
    } catch (Exception e) {
        cellLogo = new PdfPCell(new Phrase(""));
    }
    cellLogo.setBorder(Rectangle.NO_BORDER);
    cellLogo.setHorizontalAlignment(Element.ALIGN_LEFT);
    cellLogo.setVerticalAlignment(Element.ALIGN_MIDDLE);
    header.addCell(cellLogo);

    // ===== TEKS SEKOLAH (KOLOM TENGAH – CENTER HALAMAN) =====
    Paragraph sekolah = new Paragraph(
        "SMK NEGERI 8 KOTA BEKASI\n", fSekolah
    );
    sekolah.setAlignment(Element.ALIGN_CENTER);
    sekolah.add(new Phrase(
        "Jl. Bojong Asih No.11 Kota Bekasi",
        fAlamat
    ));

    PdfPCell cellText = new PdfPCell(sekolah);
    cellText.setBorder(Rectangle.NO_BORDER);
    cellText.setHorizontalAlignment(Element.ALIGN_CENTER);
    cellText.setVerticalAlignment(Element.ALIGN_MIDDLE);
    header.addCell(cellText);

    // ===== KOLOM KANAN KOSONG (PENYEIMBANG) =====
    PdfPCell cellEmpty = new PdfPCell(new Phrase(""));
    cellEmpty.setBorder(Rectangle.NO_BORDER);
    header.addCell(cellEmpty);

    doc.add(header);
// Tambahkan setelah doc.add(header);
doc.add(new Paragraph("\n")); // jarak ke bawah sebelum garis

// GARIS PEMISAH
LineSeparator garis = new LineSeparator();
garis.setLineWidth(1);
doc.add(garis);
}

private void isiPdfDariJTable(PdfPTable table) {

    // Header kolom
    for (int i = 0; i < tblLaporan.getColumnCount(); i++) {
        PdfPCell cell = new PdfPCell(
            new Phrase(tblLaporan.getColumnName(i))
        );
        cell.setBackgroundColor(BaseColor.LIGHT_GRAY);
        table.addCell(cell);
    }

    // Data
    for (int r = 0; r < tblLaporan.getRowCount(); r++) {
        for (int c = 0; c < tblLaporan.getColumnCount(); c++) {
            Object val = tblLaporan.getValueAt(r, c);
            table.addCell(val == null ? "" : val.toString());
        }
    }
}

private void buatFooterTtd(Document doc) throws Exception {

    Font fNormal = FontFactory.getFont(FontFactory.TIMES_ROMAN, 12);
    Font fBold   = FontFactory.getFont(FontFactory.TIMES_BOLD, 12, Font.UNDERLINE);

    // Spasi dari tabel di atas
    doc.add(new Paragraph("\n\n\n"));

    // Tabel tanda tangan (posisi kanan)
    PdfPTable ttd = new PdfPTable(1);
    ttd.setWidthPercentage(32);
    ttd.setHorizontalAlignment(Element.ALIGN_RIGHT);

    PdfPCell cell;

    // Ambil tanggal hari ini
    LocalDate today = LocalDate.now();

    // Formatter hari
    DateTimeFormatter formatterHari =
            DateTimeFormatter.ofPattern("EEEE", new Locale("id", "ID"));

    // Formatter tanggal
    DateTimeFormatter formatterTanggal =
            DateTimeFormatter.ofPattern("dd MMMM yyyy", new Locale("id", "ID"));

    // Gabung tanpa koma setelah hari
    String tanggalOtomatis =
            today.format(formatterHari) + " " +
            today.format(formatterTanggal);

    // Tempat dan tanggal
    cell = new PdfPCell(
        new Phrase("Bekasi, " + tanggalOtomatis, fNormal)
    );
    cell.setBorder(Rectangle.NO_BORDER);
    cell.setHorizontalAlignment(Element.ALIGN_CENTER);
    ttd.addCell(cell);

    // Jabatan
    cell = new PdfPCell(new Phrase("Admin", fNormal));
    cell.setBorder(Rectangle.NO_BORDER);
    cell.setHorizontalAlignment(Element.ALIGN_CENTER);
    ttd.addCell(cell);

    // Spasi untuk tanda tangan
    cell = new PdfPCell(new Phrase("\n\n\n\n"));
    cell.setBorder(Rectangle.NO_BORDER);
    ttd.addCell(cell);

    // Nama (underline)
    cell = new PdfPCell(new Phrase("Dr. Sutrisno, M.Pd", fBold));
    cell.setBorder(Rectangle.NO_BORDER);
    cell.setHorizontalAlignment(Element.ALIGN_CENTER);
    ttd.addCell(cell);

    // Tambahkan ke dokumen
    doc.add(ttd);
}

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        buttonGroupLaporan = new javax.swing.ButtonGroup();
        panelMenuLaporan = new javax.swing.JPanel();
        lblDaftarLaporan = new javax.swing.JLabel();
        rbSiswa = new javax.swing.JRadioButton();
        rbNilai = new javax.swing.JRadioButton();
        rbMinat = new javax.swing.JRadioButton();
        rbJurusan = new javax.swing.JRadioButton();
        rbRekomendasi = new javax.swing.JRadioButton();
        rbStatistik = new javax.swing.JRadioButton();
        rbModel = new javax.swing.JRadioButton();
        rbPerbandingan = new javax.swing.JRadioButton();
        rbAnalisis = new javax.swing.JRadioButton();
        btnTampilkan = new javax.swing.JButton();
        jLabel1 = new javax.swing.JLabel();
        panelTabelLaporan = new javax.swing.JPanel();
        jLabelTitle = new javax.swing.JLabel();
        JScrollPane = new javax.swing.JScrollPane();
        tblLaporan = new javax.swing.JTable();
        panelAksi = new javax.swing.JPanel();
        btnExportPDF = new javax.swing.JButton();
        btnExportExcel = new javax.swing.JButton();
        btnReset = new javax.swing.JButton();
        btnClose = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        lblDaftarLaporan.setText("Daftar Laporan");

        rbSiswa.setText("Daftar Siswa terdaftar di sistem");
        rbSiswa.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                rbSiswaActionPerformed(evt);
            }
        });

        rbNilai.setText("Daftar Nilai Akademik Siswa");
        rbNilai.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                rbNilaiActionPerformed(evt);
            }
        });

        rbMinat.setText("Daftar Pilihan Minat Bakat");
        rbMinat.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                rbMinatActionPerformed(evt);
            }
        });

        rbJurusan.setText("Daftar Jurusan Rekomendasi");
        rbJurusan.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                rbJurusanActionPerformed(evt);
            }
        });

        rbRekomendasi.setText("Rekomendasi Siswa");
        rbRekomendasi.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                rbRekomendasiActionPerformed(evt);
            }
        });

        rbStatistik.setText("Statistik Rekomendasi");
        rbStatistik.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                rbStatistikActionPerformed(evt);
            }
        });

        rbModel.setText("Statistik Model Klasifikasi");
        rbModel.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                rbModelActionPerformed(evt);
            }
        });

        rbPerbandingan.setText("Perbandingan Jurusan");
        rbPerbandingan.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                rbPerbandinganActionPerformed(evt);
            }
        });

        rbAnalisis.setText("Analisis Minat Bakat");
        rbAnalisis.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                rbAnalisisActionPerformed(evt);
            }
        });

        btnTampilkan.setText("Tampilkan");
        btnTampilkan.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnTampilkanActionPerformed(evt);
            }
        });

        jLabel1.setText("jLabel1");

        javax.swing.GroupLayout panelMenuLaporanLayout = new javax.swing.GroupLayout(panelMenuLaporan);
        panelMenuLaporan.setLayout(panelMenuLaporanLayout);
        panelMenuLaporanLayout.setHorizontalGroup(
            panelMenuLaporanLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelMenuLaporanLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(panelMenuLaporanLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(btnTampilkan, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addGroup(panelMenuLaporanLayout.createSequentialGroup()
                        .addComponent(lblDaftarLaporan, javax.swing.GroupLayout.PREFERRED_SIZE, 91, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(0, 0, Short.MAX_VALUE))
                    .addComponent(rbSiswa, javax.swing.GroupLayout.DEFAULT_SIZE, 206, Short.MAX_VALUE)
                    .addComponent(rbNilai, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(rbMinat, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(rbJurusan, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(rbRekomendasi, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(rbStatistik, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(rbModel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(rbPerbandingan, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(rbAnalisis, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addContainerGap())
            .addGroup(panelMenuLaporanLayout.createSequentialGroup()
                .addGap(83, 83, 83)
                .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 37, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        panelMenuLaporanLayout.setVerticalGroup(
            panelMenuLaporanLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelMenuLaporanLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(lblDaftarLaporan)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(rbSiswa)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(rbNilai)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(rbMinat)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(rbJurusan)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(rbRekomendasi)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(rbStatistik)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(rbModel)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(rbPerbandingan)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(rbAnalisis)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(btnTampilkan)
                .addGap(61, 61, 61)
                .addComponent(jLabel1)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        jLabelTitle.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabelTitle.setText("TITLE");
        jLabelTitle.setHorizontalTextPosition(javax.swing.SwingConstants.CENTER);

        tblLaporan.setModel(new javax.swing.table.DefaultTableModel(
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
        JScrollPane.setViewportView(tblLaporan);

        javax.swing.GroupLayout panelTabelLaporanLayout = new javax.swing.GroupLayout(panelTabelLaporan);
        panelTabelLaporan.setLayout(panelTabelLaporanLayout);
        panelTabelLaporanLayout.setHorizontalGroup(
            panelTabelLaporanLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelTabelLaporanLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(panelTabelLaporanLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(JScrollPane, javax.swing.GroupLayout.DEFAULT_SIZE, 525, Short.MAX_VALUE)
                    .addGroup(panelTabelLaporanLayout.createSequentialGroup()
                        .addComponent(jLabelTitle, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addContainerGap())))
        );
        panelTabelLaporanLayout.setVerticalGroup(
            panelTabelLaporanLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelTabelLaporanLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabelTitle)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(JScrollPane, javax.swing.GroupLayout.DEFAULT_SIZE, 390, Short.MAX_VALUE))
        );

        btnExportPDF.setText("Export PDF");
        btnExportPDF.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnExportPDFActionPerformed(evt);
            }
        });

        btnExportExcel.setText("Export Excel");
        btnExportExcel.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnExportExcelActionPerformed(evt);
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

        javax.swing.GroupLayout panelAksiLayout = new javax.swing.GroupLayout(panelAksi);
        panelAksi.setLayout(panelAksiLayout);
        panelAksiLayout.setHorizontalGroup(
            panelAksiLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelAksiLayout.createSequentialGroup()
                .addComponent(btnExportPDF, javax.swing.GroupLayout.PREFERRED_SIZE, 115, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(btnExportExcel, javax.swing.GroupLayout.PREFERRED_SIZE, 115, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 53, Short.MAX_VALUE)
                .addComponent(btnReset, javax.swing.GroupLayout.PREFERRED_SIZE, 115, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(btnClose, javax.swing.GroupLayout.PREFERRED_SIZE, 115, javax.swing.GroupLayout.PREFERRED_SIZE))
        );
        panelAksiLayout.setVerticalGroup(
            panelAksiLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelAksiLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(panelAksiLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnExportPDF)
                    .addComponent(btnExportExcel)
                    .addComponent(btnReset)
                    .addComponent(btnClose))
                .addContainerGap(8, Short.MAX_VALUE))
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(panelMenuLaporan, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(panelTabelLaporan, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addGroup(layout.createSequentialGroup()
                        .addGap(6, 6, 6)
                        .addComponent(panelAksi, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)))
                .addContainerGap())
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(panelMenuLaporan, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(panelTabelLaporan, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(panelAksi, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(0, 0, Short.MAX_VALUE)))
                .addContainerGap())
        );

        getAccessibleContext().setAccessibleName("MENU LAPORAN");

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void btnResetActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnResetActionPerformed
        buttonGroupLaporan.clearSelection();
        tblLaporan.setModel(new DefaultTableModel());
        jLabelTitle.setText("TITLE");
    }//GEN-LAST:event_btnResetActionPerformed

    private void btnExportPDFActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnExportPDFActionPerformed
    if (tblLaporan.getRowCount() == 0) {
        JOptionPane.showMessageDialog(this, "Data laporan masih kosong");
        return;
    }

    JFileChooser chooser = new JFileChooser();
    chooser.setSelectedFile(new File("laporan.pdf"));
    if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) return;

    try {
        Document doc = new Document(
            PageSize.A4,
            36, 36, 36, 36
        );

        PdfWriter.getInstance(doc, new FileOutputStream(chooser.getSelectedFile()));
        doc.open();

        // HEADER
        buatHeaderPDF(doc);

        // JUDUL
        Font fJudul = FontFactory.getFont(FontFactory.TIMES_BOLD, 12);

        String judul = "Laporan Sistem";
        if (rbSiswa.isSelected()) judul = "Laporan Data Siswa";
        else if (rbNilai.isSelected()) judul = "Laporan Nilai Akademik";
        else if (rbMinat.isSelected()) judul = "Laporan Minat & Bakat";
        else if (rbJurusan.isSelected()) judul = "Laporan Jurusan Rekomendasi";
        else if (rbRekomendasi.isSelected()) judul = "Laporan Hasil Rekomendasi Jurusan";

        doc.add(new Paragraph("\n" + judul + "\n\n", fJudul));

        // TABEL
        PdfPTable table = new PdfPTable(tblLaporan.getColumnCount());
        table.setWidthPercentage(95);
        isiPdfDariJTable(table);
        doc.add(table);

        // FOOTER (tanpa spasi tambahan)
        buatFooterTtd(doc);

        doc.close();
        JOptionPane.showMessageDialog(this, "Export PDF berhasil");

    } catch (Exception e) {
        JOptionPane.showMessageDialog(this, e.getMessage());
    }
    }//GEN-LAST:event_btnExportPDFActionPerformed

    private void btnTampilkanActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnTampilkanActionPerformed
        if (rbSiswa.isSelected()) {
            loadLaporanSiswa();
        } else if (rbNilai.isSelected()) {
            loadLaporanNilai();
        } else if (rbMinat.isSelected()) {
            loadLaporanMinat();
        } else if (rbJurusan.isSelected()) {
            loadLaporanJurusan();
        } else if (rbRekomendasi.isSelected()) {
            loadLaporanRekomendasi();
        } else if (rbStatistik.isSelected()) {
            loadStatistikRekomendasi();
            tampilkanGrafikRekomendasi();
        } else if (rbModel.isSelected()) {
            loadStatistikModel();
        } else if (rbPerbandingan.isSelected()) {
            loadStatistikRekomendasi();
        } else if (rbAnalisis.isSelected()) {
            loadAnalisisMinat();
        } else {
            JOptionPane.showMessageDialog(this, "Pilih jenis laporan terlebih dahulu");
        }
    }//GEN-LAST:event_btnTampilkanActionPerformed

    private void btnExportExcelActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnExportExcelActionPerformed
        if (tblLaporan.getRowCount() == 0) {
            JOptionPane.showMessageDialog(this, "Data laporan masih kosong");
            return;
        }

        JFileChooser chooser = new JFileChooser();
        chooser.setSelectedFile(new File("laporan.xlsx"));
        if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) return;

        try (Workbook wb = new XSSFWorkbook()) {
            Sheet sheet = wb.createSheet("Laporan");

            // Header
            Row header = sheet.createRow(0);
            for (int i = 0; i < tblLaporan.getColumnCount(); i++) {
                Cell cell = header.createCell(i);
                cell.setCellValue(tblLaporan.getColumnName(i));
            }

            // Data
            for (int r = 0; r < tblLaporan.getRowCount(); r++) {
                Row row = sheet.createRow(r + 1);
                for (int c = 0; c < tblLaporan.getColumnCount(); c++) {
                    Object val = tblLaporan.getValueAt(r, c);
                    row.createCell(c).setCellValue(val == null ? "" : val.toString());
                }
            }

            try (FileOutputStream fos = new FileOutputStream(chooser.getSelectedFile())) {
                wb.write(fos);
            }

            JOptionPane.showMessageDialog(this, "Export Excel berhasil");

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        }
    }//GEN-LAST:event_btnExportExcelActionPerformed

    private void btnCloseActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCloseActionPerformed
        this.dispose();
        new DashboardAdminForm("Admin", "admin").setVisible(true);
    }//GEN-LAST:event_btnCloseActionPerformed

    private void rbSiswaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_rbSiswaActionPerformed
    jLabelTitle.setText("Daftar Siswa Terdaftar di Sistem");
    }//GEN-LAST:event_rbSiswaActionPerformed

    private void rbNilaiActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_rbNilaiActionPerformed
    jLabelTitle.setText("Daftar Nilai Akademik Siswa");
    }//GEN-LAST:event_rbNilaiActionPerformed

    private void rbMinatActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_rbMinatActionPerformed
    jLabelTitle.setText("Daftar Pilihan Minat Bakat");
    }//GEN-LAST:event_rbMinatActionPerformed

    private void rbJurusanActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_rbJurusanActionPerformed
    jLabelTitle.setText("Daftar Jurusan Rekomendasi");
    }//GEN-LAST:event_rbJurusanActionPerformed

    private void rbRekomendasiActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_rbRekomendasiActionPerformed
    jLabelTitle.setText("Rekomendasi Jurusan Siswa");
    }//GEN-LAST:event_rbRekomendasiActionPerformed

    private void rbStatistikActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_rbStatistikActionPerformed
    jLabelTitle.setText("Statistik Rekomendasi Jurusan");
    }//GEN-LAST:event_rbStatistikActionPerformed

    private void rbModelActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_rbModelActionPerformed
    jLabelTitle.setText("Statistik Model Klasifikasi");
    }//GEN-LAST:event_rbModelActionPerformed

    private void rbPerbandinganActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_rbPerbandinganActionPerformed
    jLabelTitle.setText("Perbandingan Jurusan");
    }//GEN-LAST:event_rbPerbandinganActionPerformed

    private void rbAnalisisActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_rbAnalisisActionPerformed
    jLabelTitle.setText("Analisis Minat Bakat");
    }//GEN-LAST:event_rbAnalisisActionPerformed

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
            java.util.logging.Logger.getLogger(LaporanSistemForm.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(LaporanSistemForm.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(LaporanSistemForm.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(LaporanSistemForm.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new LaporanSistemForm().setVisible(true);
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JScrollPane JScrollPane;
    private javax.swing.JButton btnClose;
    private javax.swing.JButton btnExportExcel;
    private javax.swing.JButton btnExportPDF;
    private javax.swing.JButton btnReset;
    private javax.swing.JButton btnTampilkan;
    private javax.swing.ButtonGroup buttonGroupLaporan;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabelTitle;
    private javax.swing.JLabel lblDaftarLaporan;
    private javax.swing.JPanel panelAksi;
    private javax.swing.JPanel panelMenuLaporan;
    private javax.swing.JPanel panelTabelLaporan;
    private javax.swing.JRadioButton rbAnalisis;
    private javax.swing.JRadioButton rbJurusan;
    private javax.swing.JRadioButton rbMinat;
    private javax.swing.JRadioButton rbModel;
    private javax.swing.JRadioButton rbNilai;
    private javax.swing.JRadioButton rbPerbandingan;
    private javax.swing.JRadioButton rbRekomendasi;
    private javax.swing.JRadioButton rbSiswa;
    private javax.swing.JRadioButton rbStatistik;
    private javax.swing.JTable tblLaporan;
    // End of variables declaration//GEN-END:variables
}
