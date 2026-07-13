# Parametric Generation of Conic Curves
**Computer Graphics — Semester 4**

## Cara Menjalankan
**Persyaratan:** Java 11+ terinstall

```
# Linux / macOS
bash run.sh

# Windows
run.bat

# Atau langsung:
java -jar ConicCurves.jar
```

---

## Struktur Program

```
src/
├── Main.java           — Entry point
├── MainFrame.java      — Jendela utama + header
├── ConicCanvas.java    — Base canvas (koordinat kartesian, grid, axes)
├── SliderPanel.java    — Komponen slider interaktif (reusable)
├── CirclePanel.java    — Tab Lingkaran
├── EllipsePanel.java   — Tab Elips
├── ParabolaPanel.java  — Tab Parabola
└── HyperbolaPanel.java — Tab Hiperbola
```

---

## Algoritma Parametrik (sesuai PPT)

### Program Implementation Algorithm (4 tahap):

1. **Initialization** — Mendefinisikan titik pusat, konstanta kurva, dan rentang parameter
2. **Iteration** — Looping dari parameter awal ke akhir dengan step kecil
3. **Calculation** — Menghitung koordinat (x, y) menggunakan rumus parametrik
4. **Rendering** — Memplot titik dan menghubungkan garis antara titik berurutan

---

### Rumus Parametrik per Kurva

| Kurva     | Parameter       | Persamaan X             | Persamaan Y             |
|-----------|-----------------|-------------------------|-------------------------|
| Lingkaran | θ ∈ [0, 2π]    | xc + r·cos(θ)           | yc + r·sin(θ)           |
| Elips     | θ ∈ [0, 2π]    | xc + a·cos(θ)           | yc + b·sin(θ)           |
| Parabola  | t ∈ [t1, t2]   | xp + a·t²               | yp + 2·a·t              |
| Hiperbola | θ ∈ (-π/2,π/2) | xc + a·sec(θ)           | yc + b·tan(θ)           |

---

## Fitur UI (Rubrik H1 — UI/Input)

- **Slider interaktif** untuk SEMUA parameter setiap kurva
- **Real-time rendering** — kurva diupdate langsung saat slider bergerak
- **4 tab** terpisah untuk 4 jenis kurva
- **Tampilan parameter aktif** di atas canvas

## Visualisasi Koordinat (Rubrik H2)

- **Sistem koordinat kartesian** dengan sumbu X dan Y di tengah canvas
- **Grid** dengan interval setiap unit
- **Tick marks dan label numerik** pada kedua sumbu
- **Konversi koordinat**: x_pixel = originX + x_cart × scale; y_pixel = originY − y_cart × scale

## Estetika UI (Rubrik H3)

- Dark theme sesuai desain PPT (navy blue background)
- Warna kurva kontras (cyan, hijau, oranye)
- Titik koordinat divisualisasikan (kuning/emas)
- Info parameter ditampilkan di dalam canvas
- Asymptote ditampilkan untuk hiperbola
- Titik-titik khusus (vertex, foci, center) ditandai dengan warna berbeda

---

## Analisis Trade-off (Rubrik F3)

### Δθ / Step Kecil (misal 0.01–0.05):
- ✅ Kurva sangat halus (smooth)
- ✅ Akurasi geometri tinggi
- ❌ Komputasi lebih berat (lebih banyak iterasi)
- ❌ Waktu render lebih lama

### Δθ / Step Besar (misal 0.5–1.0 radian):
- ✅ Komputasi ringan dan cepat
- ❌ Kurva tampak seperti **poligon** (polygon artifacts)
- ❌ Kehilangan presisi matematis
- ❌ Untuk elips/lingkaran: hanya ~6 titik dari 0 hingga 2π

**Nilai optimal:** Δθ ≈ 0.05 radian (≈ 126 titik per kurva tertutup) memberikan visual halus dengan beban komputasi yang masih ringan.

---

## Karakteristik Kurva

### Lingkaran (e = 0)
- a = b = r (kasus spesial elips)
- Sepenuhnya simetris

### Elips (0 < e < 1)
- a ≠ b; jika a = b → lingkaran
- Dua fokus pada ±c = ±√(a²−b²)

### Parabola (e = 1)
- Kurva terbuka dengan parameter linear t
- Vertex di (xp, yp), a mengontrol lebar

### Hiperbola (e > 1)
- Dua cabang, menggunakan sec(θ) dan tan(θ)
- Asimtot: y = ±(b/a)·x
- c = √(a² + b²)
