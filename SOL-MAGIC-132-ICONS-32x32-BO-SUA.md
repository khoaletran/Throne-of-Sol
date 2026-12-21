# SOL MAGIC · ĐẶC TẢ TRỌN BỘ 132 ICON PIXEL-ART 32×32 (BẢN GIAO CHO BÒ SỮA)

> **Phạm vi:** Toàn bộ **22 biểu tượng bộ (`sigils/*.png`)** + **110 icon chiêu (`icons/*.png`: 107 chiêu gốc + 3 chiêu đổi khi lên `Đại Hình`)** = **132 file PNG 32×32** khớp chính xác từng tên file trong `registry.json`.  
> **Trạng thái 4 bộ V3 (`Từ Cực`, `Dị Chất`, `Luật Ấn`, `Dời Nợ`):** Tạm hoãn — không vẽ ở gói này.

---

## 1. QUY CHUẨN MỸ THUẬT BẮT BUỘC
- **Kích thước:** Đúng **`32×32 px`**, định dạng PNG RGBA nền trong suốt.
- **Phong cách:** Dark fantasy pixel-art **pixel-nearest sắc nét** (KHÔNG blur, KHÔNG anti-alias mờ nhòe, KHÔNG chữ cái/số trên icon trừ nét ký tự La Mã rất nhỏ của Khe Giờ).
- **Bố cục an toàn:** Hình chính nằm gọn trong khung **`26×26`** ở giữa (chừa lề **`3px`** mỗi cạnh để gắn vừa vòng xoay chọn chiêu & ô HUD).
- **Viền & Tương phản:** Viền ngoài tối **`1px`** (màu đậm theo tông hệ, không dùng đen thuần quá gắt), phân tầng **`3–4 sắc độ`** (tối / trung gian / sáng / điểm nhấn chói) để thu nhỏ về `16×16` vẫn đọc rõ ngay chiêu gì.
- **Giữ nguyên tên file:** Toàn bộ đường dẫn `sigils/<tên>.png` và `icons/<tên>.png` bên dưới khớp 100% mã nguồn game.

---

## 2. PHẦN 1 — 22 BIỂU TƯỢNG ĐẠI DIỆN BỘ (`sigils/*.png`, 32×32)

| # | Tên file | Bộ | Bảng màu chính | Hình tượng biểu trưng |
|---|---|---|---|---|
| 1 | `sigils/hoa.png` | **Hỏa** | `#7A1D0C / #E85D1A / #FFD15C` | Ngọn lửa 3 lưỡi uốn xoáy lõi trắng-vàng *(CHỈ lửa thuần, KHÔNG màu lava)* |
| 2 | `sigils/loi.png` | **Lôi** | `#1B3B73 / #4BA8FF / #FFFFFF` | Tia sét zig-zag bén nhọn có 2 nhánh phụ sắc |
| 3 | `sigils/thuy.png` | **Thủy** | `#12457A / #2B8AD8 / #E8F8FF` | Đợt sóng cong chữ C có ngọn bọt trắng |
| 4 | `sigils/bong_toi.png` | **Bóng Tối** | `#0D0915 / #3B1A66 / #A855F7` | Vầng nhật thực đen tuyền viền tím sẫm |
| 5 | `sigils/anh_sang.png` | **Ánh Sáng** | `#B88618 / #FFE066 / #FFFBE0` | Ngôi sao lăng kính 4 cánh chói rực |
| 6 | `sigils/bang.png` | **Băng** | `#2B6EA8 / #7AD0F8 / #FFFFFF` | Bông tinh thể băng lục giác sắc cạnh |
| 7 | `sigils/gio.png` | **Gió** | `#4A7D73 / #BFEAE0 / #F0FFFB` | 2 luồng gió cong xoắn ốc đối nhau |
| 8 | `sigils/moc.png` | **Mộc** | `#3D2916 / #4E7A2E / #9CE855` | Chiếc lá xanh tươi quấn rễ cây cổ |
| 9 | `sigils/thach.png` | **Thạch** | `#2E2A2F / #5E5961 / #9A908A` | Khối đá bazan nứt góc cạnh viền sáng xám ấm |
| 10 | `sigils/cat_khong_gian.png` | **Cắt KG** | `#09090D / #B0B0C0 / #FF2A3C` | 2 vết rạch chéo hình X lõi đen viền trắng/đỏ cực bén |
| 11 | `sigils/trong_luc.png` | **Trọng Lực** | `#220F3B / #8A3FFC / #E2C4FF` | Hành tinh/tảng đá lơ lửng trên vòng trọng lực tím |
| 12 | `sigils/khe_gio.png` | **Khe Giờ** | `#145E6E / #4EDAE8 / #C8FCFF` | Đồng hồ cát/mặt đồng hồ xanh ngọc phát sáng |
| 13 | `sigils/dich_chuyen.png` | **Dịch Chuyển** | `#1A0E2E / #7C3AED / #D8B4FE` | Khe rách hình thoi pha lê tím |
| 14 | `sigils/phan_than.png` | **Phân Thân** | `#2E1C42 / #E85D1A / #FFD24C` | 2 bóng người chồng nhau viền lửa nổ cam-vàng |
| 15 | `sigils/to_tuyen.png` | **Tơ Tuyến** | `#5A6570 / #C8D2DC / #FFFFFF` | Mạng tơ chữ thập đan sắc bén |
| 16 | `sigils/ho_linh.png` | **Hộ Linh** | `#18505E / #42B8CC / #A8FCFF` | Mặt nạ/giáp vai hộ thần phát quang lam-ngọc |
| 17 | `sigils/fenrir.png` | **Fenrir** | `#1E3E5E / #6AC8FF / #FFFFFF` | Đầu sói băng mắt sáng lam nhìn nghiêng |
| 18 | `sigils/nemea.png` | **Nemea** | `#7A2E0E / #E08B28 / #FFE899` | Đầu sư tử bờm hoàng kim gầm uy nghiêm |
| 19 | `sigils/roc.png` | **Roc** | `#243D59 / #7DA3C7 / #E6F2FF` | Đôi cánh & đầu đại bàng bão sải sắc |
| 20 | `sigils/cu_the.png` | **Cự Thể** | `#3B3532 / #7A6B5E / #FF9E64` | Bóng người khổng lồ vươn vai bốc hơi nóng |
| 21 | `sigils/hat_nhan.png` | **Hạt Nhân** | `#1C4866 / #6AC8F0 / #F5FBFF` | Lõi trắng ngà bọc 2 quỹ đạo lam đứt gãy |
| 22 | `sigils/kiem_linh.png` | **Kiếm Linh** | `#1E2D3B / #8CE8FF / #FFFFFF` | Thanh tachi mảnh sắc đặt chéo tỏa ánh lam-bạc |

---

## 3. PHẦN 2 — TRỌN BỘ 110 ICON CHIÊU (`icons/*.png`, 32×32)

### 01 · Hỏa (`#7A1D0C / #E85D1A / #FFD15C / #FFF2B2` — KHÔNG màu lava)
- `icons/sol_hoa_dan.png` *(Lv0 Hỏa Đạn)*: Đốm cầu lửa nhỏ lao chéo kèm đuôi tia lửa gọn.
- `icons/sol_hoa_quyen.png` *(Lv5 Hỏa Quyền)*: Nắm đấm bọc ngọn lửa bùng rực đấm tới.
- `icons/sol_hoa_bo.png` *(Lv10 Hỏa Bộ)*: Bàn chân/dáng lướt nhanh để lại vệt tường lửa thấp phía sau.
- `icons/sol_hoa_cau.png` *(Lv17 Hỏa Cầu)*: Đại hỏa cầu lớn rực lõi trắng-vàng kèm 2 vòng nhiệt xoắn.
- `icons/sol_nhat_viem.png` *(Lv24 Nhật Viêm)*: Mặt trời lửa khổng lồ lao xuống trên bầu trời tối.

### 02 · Lôi (`#1B3B73 / #4BA8FF / #FFFFFF`)
- `icons/sol_dien_cham.png` *(Lv0 Điện Châm)*: Tia sét đơn mỏng nhọn phóng chéo.
- `icons/sol_loi_giang.png` *(Lv4 Lôi Giáng)*: Cột sét đa nhánh đánh thẳng từ trời xuống điểm đất nổ sáng.
- `icons/sol_thiem_bo.png` *(Lv11 Thiểm Bộ)*: Dáng lướt chớp biến mất để lại vệt zig-zag lam-trắng.
- `icons/sol_lien_loi.png` *(Lv19 Liên Lôi)*: 3 nút sáng nối với nhau bằng chuỗi tia sét gãy khúc.
- `icons/sol_thien_loi.png` *(Lv27 Thiên Lôi)*: Cụm mây giông tối trút mưa nhiều tia sét đánh xuống.

### 03 · Thủy (`#12457A / #2B8AD8 / #7CD8FA / #F0FAFF`)
- `icons/sol_roi_trieu.png` *(Lv0 Roi Triều)*: Dải roi nước uốn chữ S vẩy giọt bọt trắng.
- `icons/sol_hoi_luu.png` *(Lv4 Hồi Lưu)*: Vòng xoáy nước phẳng hút vào hố giữa.
- `icons/sol_mang_nuoc.png` *(Lv9 Màng Nước)*: Vòm khiên nước cong bán trong suốt bọc quanh nửa thân người.
- `icons/sol_trieu_dao.png` *(Lv16 Triều Đảo)*: Cột xoáy nước phun vọt thẳng lên trời tỏa bọt trắng.
- `icons/sol_song_rut.png` *(Lv23 Sóng Rút — Râu Trắng)*: 2 sóng thần cong chữ C đối mặt đập ập vào giữa.

### 04 · Bóng Tối (`#0B0712 / #2E164A / #9A4DFF`)
- `icons/sol_muc_dem.png` *(Lv0 Mực Đêm)*: Vũng mực tối loang trên mặt đất sủi bong bóng tím.
- `icons/sol_bong_moi.png` *(Lv6 Bóng Mồi)*: Hố đen xoáy hút các mũi tên/hạt nhỏ vào tâm.
- `icons/sol_lan_bong.png` *(Lv13 Lẩn Bóng)*: Bóng người chìm nửa thân xuống vũng tối dưới sàn.
- `icons/sol_doat_anh.png` *(Lv21 Đoạt Ảnh)*: Cặp bàn tay/móng bóng tối trồi từ đất chụp khóa mục tiêu.
- `icons/sol_nhat_thuc.png` *(Lv29 Nhật Thực)*: Đầm lầy đen-tím rộng có gai bóng tối trồi quanh biên.

### 05 · Ánh Sáng (`#B88618 / #FFE066 / #FFFBE0`)
- `icons/sol_tia_som.png` *(Lv0 Tia Sớm)*: Tia sáng mảnh bắn thẳng kèm sao nhỏ ở đầu.
- `icons/sol_tach_quang.png` *(Lv4 Tách Quang)*: Lăng kính tam giác sáng tách chùm 3–5 tia quạt.
- `icons/sol_xuyen_quang.png` *(Lv9 Xuyên Quang)*: Mũi thương ánh sáng dài xuyên qua 2 vòng nhẫn sáng.
- `icons/sol_man_quang.png` *(Lv17 Màn Quang)*: Mưa nhiều lưỡi quang kiếm vàng-trắng lao chéo dày đặc.
- `icons/sol_hoi_tu.png` *(Lv25 Hội Tụ)*: 3 vòng hào quang đồng tâm trên trời giáng cột quang trụ.

### 06 · Băng (`#2B6EA8 / #7AD0F8 / #FFFFFF`)
- `icons/sol_manh_suong.png` *(Lv0 Mảnh Sương)*: 3 lưỡi dao tinh thể băng nhọn phóng quạt.
- `icons/sol_han_phong.png` *(Lv6 Hàn Phong)*: Nón khí lạnh xanh nhạt thổi ra kèm bông tuyết.
- `icons/sol_truot_bang.png` *(Lv10 Trượt Băng)*: Đôi chân lướt trên dải băng sáng dài để lại tinh thể sương.
- `icons/sol_bang_toai.png` *(Lv18 Băng Toái)*: Khối băng xanh trong suốt đang nứt vỡ tung thành mảnh sắc.
- `icons/sol_dem_trang.png` *(Lv27 Đêm Trắng)*: Vương miện gai băng lớn mọc thành vòng tròn trên nền tuyết.

### 07 · Gió (`#4A7D73 / #BFEAE0 / #F0FFFB`)
- `icons/sol_luoi_gio.png` *(Lv0 Lưỡi Gió)*: Lưỡi liềm gió cong màu ngọc nhạt xoáy sắc.
- `icons/sol_doi_luong.png` *(Lv4 Đổi Luồng)*: Khiên sóng khí bán cầu bật lệch mũi tên về sau.
- `icons/sol_phong_bo.png` *(Lv8 Phong Bộ)*: Đôi cánh gió nhỏ nâng người bay lên trên luồng xoáy.
- `icons/sol_mat_xoay.png` *(Lv15 Mắt Xoáy)*: Cột lốc xoáy hình phễu dựng đứng nhiều vòng.
- `icons/sol_bao_cheo.png` *(Lv23 Bão Chéo)*: Vòng bão khổng lồ nhìn từ góc nghiêng cuốn đầy lưỡi gió.

### 08 · Mộc (`#3D2916 / #4E7A2E / #9CE855`)
- `icons/sol_hat_gai.png` *(Lv0 Hạt Gai)*: Hạt gai gỗ góc cạnh có 6 mũi nhọn xanh lá.
- `icons/sol_re_neo.png` *(Lv5 Rễ Neo)*: Rễ cây nâu sẫm uốn lượn trồi từ đất trói khóa.
- `icons/sol_vo_go.png` *(Lv10 Vỏ Gỗ)*: Tấm giáp vai vỏ gỗ thớ chéo có mầm lá xanh nhỏ.
- `icons/sol_ghep_canh.png` *(Lv18 Ghép Cành)*: Nhành roi gai dài cong vung quét ngang.
- `icons/sol_rung_thuc.png` *(Lv26 Rừng Thức)*: Bông hoa/cây cổ thụ bung nở trên thảm cỏ xanh kèm hạt hồi máu.

### 09 · Thạch (`#2E2A2F / #5E5961 / #D8A86C`)
- `icons/sol_thach_quyen.png` *(Lv0 Thạch Quyền)*: Găng tay đá bazan nứt rạn văng sỏi nhỏ.
- `icons/sol_tru_bazan.png` *(Lv5 Trụ Bazan)*: Cột đá bazan góc cạnh trồi xiên từ dưới sàn.
- `icons/sol_bam_dat.png` *(Lv9 Bám Đất)*: 2 chân trụ vững giữa vòng tảng đá nhỏ quanh gót.
- `icons/sol_doi_chan.png` *(Lv16 Dội Chấn)*: 3 vòng sóng nứt đồng tâm dạng nét đứt tỏa ra từ tâm.
- `icons/sol_dia_thanh.png` *(Lv24 Địa Thành)*: Trụ đá cao nâng người đứng trên đỉnh giữa mạng rãnh nứt địa chấn.

### 10 · Cắt Không Gian (`#09090D / #FFFFFF / #FF2A3C`)
- `icons/sol_vet_rach.png` *(Lv0 Vết Rạch)*: 1 đường cắt cong siêu mảnh lõi đen viền trắng sắc lẹm.
- `icons/sol_phan_tuyen.png` *(Lv7 Phân Tuyến)*: Khe nứt dọc dài sắc rẽ đôi khung hình.
- `icons/sol_khe_gay.png` *(Lv14 Khe Gãy)*: Đường cắt chéo từ điểm A sang điểm B có 2 chấm neo trắng.
- `icons/sol_luoi_ran.png` *(Lv22 Lưới Rạn)*: Mưa nhiều vết cắt rời rạc màu trắng-đỏ giáng chéo từ trời.
- `icons/sol_doan_gioi.png` *(Lv30 Đoạn Giới)*: Vòm đỏ-đen chằng chịt hàng loạt nhát cắt giao nhau.

### 11 · Trọng Lực (`#220F3B / #8A3FFC / #E2C4FF` — Fujitora)
- `icons/sol_ap_trong.png` *(Lv0 Áp Trọng)*: Khung vuông/đĩa tím ép mạnh xuống sàn với mũi tên hướng xuống.
- `icons/sol_keo_tam.png` *(Lv6 Kéo Tâm)*: Vòng xoáy tím có 4 mũi tên kéo gom vào giữa.
- `icons/sol_buoc_nhe.png` *(Lv11 Bước Nhẹ)*: Tảng đá bay lơ lửng trên 2 vòng trọng lực tím phát sáng.
- `icons/sol_dao_trong.png` *(Lv20 Đảo Trọng)*: Nhiều tảng đá bay ngược lên trời giữa 2 vòng tím rồi đập sập.
- `icons/sol_thien_thach_giang.png` *(Lv28 Thiên Thạch Giáng)*: Quả thiên thạch đá tím cháy lửa lao chéo từ bầu trời xuống.

### 12 · Khe Giờ (`#145E6E / #4EDAE8 / #C8FCFF` — Julius)
- `icons/sol_dau_gio.png` *(Lv0 Dấu Giờ)*: Quả cầu thời gian xanh ngọc có vòng ký tự La Mã nghiêng.
- `icons/sol_tre_nhip.png` *(Lv6 Trễ Nhịp)*: Mũi kim đồng hồ sắc lẹm phóng tới có đuôi khoen tròn.
- `icons/sol_quay_ve.png` *(Lv13 Quay Về)*: Mũi tên vòng tròn tua ngược thời gian quanh bóng người mờ.
- `icons/sol_khoanh_ngung.png` *(Lv21 Khoảnh Ngưng)*: Mặt đồng hồ dừng đứng cùng mũi tên/giọt đạn đóng băng xung quanh.
- `icons/sol_nhip_kep.png` *(Lv30 Nhịp Kép)*: Đại vòng tròn số La Mã xanh ngọc chồng 2 lớp tỏa sáng.

### 13 · Dịch Chuyển (`#1A0E2E / #7C3AED / #D8B4FE`)
- `icons/sol_nhay_buoc.png` *(Lv0 Nháy Bước)*: Dáng bước xuyên qua khe rách pha lê tím hình thoi.
- `icons/sol_dau_neo.png` *(Lv5 Dấu Neo)*: Cụm pha lê tím cắm vững trên mặt đất tỏa tia nhỏ.
- `icons/sol_dot_kich_khe.png` *(Lv12 Đột Kích Khe)*: Vết chém sáng bật ra từ khe rách tím sau lưng.
- `icons/sol_anh_tra.png` *(Lv20 Ảnh Trả)*: Vòng tím với mũi tên bắn vọt thẳng lên cao rồi bẻ ngược đập xuống.
- `icons/sol_tam_diem_lien_tram.png` *(Lv29 Tam Điểm Liên Trảm)*: Đường chớp chữ Z nối 3–5 điểm neo tím phát sáng.

### 14 · Phân Thân (`#2E1C42 / #E85D1A / #FFD24C` — Deidara)
- `icons/sol_du_than.png` *(Lv0 Ô 1 · Kích Nổ)*: Bàn tay kết ấn châm ngòi với vụ nổ cam-vàng bùng sắc sau lưng.
- `icons/sol_song_kich.png` *(Lv0 Ô 2 · Dư Thân)*: 2 bóng hình người tách đôi từ làn khói trắng-tím.
- `icons/sol_gia_the.png` *(Lv9 Ô 3 · Giả Thế)*: 2 mũi tên hoán đổi vị trí quanh 1 bóng ảnh đang nổ nhẹ.
- `icons/sol_tam_anh.png` *(Lv17 Ô 4 · Tam Ảnh)*: 3 bóng hình người đứng đội hình tam giác bao vây.
- `icons/sol_bach_anh.png` *(Lv25 Ô 5 · Cự Ảnh Nổ)*: Hình bóng phân thân khổng lồ rực nứt cam-vàng sắp nổ tung.

### 15 · Tơ Tuyến (`#5A6570 / #C8D2DC / #FFFFFF` — Doflamingo)
- `icons/sol_xa_to.png` *(Lv0 Xạ Tơ)*: 3 mũi kim tơ bạc sắc phóng thẳng song song.
- `icons/sol_keo_chi.png` *(Lv7 Kéo Chỉ)*: Sợi tơ móc chặt kéo vút vật thể về phía tay.
- `icons/sol_luoi_to.png` *(Lv11 Lưới Tơ)*: 5 sợi tơ dài sắc quét chéo hình quạt.
- `icons/sol_dan_cheo.png` *(Lv19 Đan Chéo)*: Bó 3 sợi tơ bện xoắn căng chéo góc khung hình.
- `icons/sol_thien_la.png` *(Lv28 Thiên La)*: Vòm lồng chim gồm các nan tơ trắng sắc khép xuống.

### 16 · Hộ Linh (`#18505E / #42B8CC / #A8FCFF`)
- `icons/sol_goi_linh.png` *(Lv0 Gọi Linh)*: Hình bóng hộ thần lam-ngọc đứng uy nghiêm sau vai.
- `icons/sol_giu_chot.png` *(Lv5 Giữ Chốt)*: Ấn tròn cắm đất với bóng hộ linh đứng gác phía trên.
- `icons/sol_che_chu.png` *(Lv10 Che Chủ)*: Khiên lục giác pha lê lam-ngọc dựng chắn phía trước.
- `icons/sol_hoan_linh.png` *(Lv18 Hoán Linh)*: 2 bóng mờ hoán đổi vị trí theo vòng sáng lam.
- `icons/sol_hop_linh.png` *(Lv27 Hợp Linh)*: Cặp cánh ấn linh thể phát sáng rực bung sau 2 vai người.

### 17 · Fenrir (`#1E3E5E / #6AC8FF / #FFFFFF`)
- `icons/sol_truy_dau.png` *(Lv0 Truy Dấu)*: Cặp nanh sói băng xanh sáng khóa mục tiêu.
- `icons/sol_vo_suon.png` *(Lv6 Vồ Sườn)*: Bóng sói phóng bật kèm 3 vệt vuốt băng sắc.
- `icons/sol_xe_moi.png` *(Lv14 Xé Mồi)*: Hàm sói băng ngoạm chéo tóe tia lạnh.
- `icons/sol_lang_hoa.png` *(Lv25 Lang Hóa)*: Đầu sói băng mắt rực sáng giữa cơn gió tuyết.

### 18 · Nemea (`#7A2E0E / #E08B28 / #FFE899`)
- `icons/sol_vuot_nang.png` *(Lv0 Vuốt Nặng)*: 3 vệt cào vuốt sư tử vàng-đỏ sắc mạnh.
- `icons/sol_uy_gam.png` *(Lv7 Uy Gầm)*: Vòng sóng gầm răng cưa vàng-đỏ tỏa tròn.
- `icons/sol_ap_dao.png` *(Lv16 Áp Đảo)*: Chân/móng sư tử đập sập đất bật đá nóng xung quanh.
- `icons/sol_su_hoa.png` *(Lv27 Sư Hóa)*: Đầu sư tử bờm hoàng kim tỏa giáp sáng rực.

### 19 · Roc (`#243D59 / #7DA3C7 / #E6F2FF`)
- `icons/sol_mat_san.png` *(Lv0 Mắt Săn)*: 3 chiếc lông vũ sắc bay quạt kèm ánh mắt chim ưng.
- `icons/sol_don_gio.png` *(Lv8 Đón Gió)*: Đôi cánh đại bàng vỗ bung vòng khí đẩy lên trời.
- `icons/sol_bo_xuong.png` *(Lv17 Bổ Xuống)*: Dáng đại bàng gập cánh lao chéo thẳng xuống mặt đất.
- `icons/sol_ung_hoa.png` *(Lv30 Ưng Hóa)*: Đại bàng bão sải cánh rộng rực viền xanh-trắng trên mây.

### 20 · Cự Thể / Cự Nhân (`#3B3532 / #7A6B5E / #D8F0FF / #FF9E64` — 5 gốc + 3 Đại Hình)
- `icons/sol_cu_hoa.png` *(Lv0 Cự Hóa)*: Dáng người khổng lồ phình to với 2 mũi tên nở lên.
- `icons/sol_chup_troi.png` *(Lv6 Chụp & Đập)*: Bàn tay khổng lồ chụp mạnh xuống sàn bật bụi đá.
- `icons/sol_luan_thanh.png` *(Lv12 Xung Phong Thiết Giáp)*: Vai giáp đá chữ V lao húc xuyên bụi đá 2 bên.
- `icons/sol_phong_dai_binh_khi.png` *(Lv20 Bá Quốc)*: Cột sóng khí áp xanh-bạc lao xuyên ngang với 2 vòng nén.
- `icons/sol_dai_hinh.png` *(Lv28 Đại Hình)*: Đầu & vai Titan khổng lồ bốc hơi nóng trắng-cam vút cao.
- `icons/sol_xa_hoi_dot.png` *(MỚI · Ô 2 Đại Hình — Xả Hơi Đốt)*: Các trụ hơi nước trắng-xám phun tỏa 360° rực cam nóng ở gốc.
- `icons/sol_cu_dam_dia_chan.png` *(MỚI · Ô 3 Đại Hình — Cự Dậm Địa Chấn)*: Bàn chân khổng lồ dậm nứt toác đất văng đá bazan.
- `icons/sol_ba_quoc_toi_thuong.png` *(MỚI · Ô 4 Đại Hình — Bá Quốc Tối Thượng)*: Đầu sóng khí áp cực đại viền vàng-trắng xé rãnh đất bên dưới.

### 21 · Hạt Nhân (`#1C4866 / #6AC8F0 / #F5FBFF`)
- `icons/sol_dan_hach.png` *(Lv0 Đạn Hạch)*: Lõi trắng ngà nhỏ bọc 2 mảnh vành lam đứt gãy.
- `icons/sol_vo_kim.png` *(Lv6 Vỏ Kìm)*: Các mảng kính tối chữ U có vệt rạn xanh lam.
- `icons/sol_thoat_ap.png` *(Lv12 Thoát Áp)*: 2 dải khí áp lực phụt quạt đẩy lùi về sau.
- `icons/sol_quang_xa.png` *(Lv20 Quầng Xạ)*: Đĩa sóng bung 2 tầng trắng-lam nằm ngang sát sàn.
- `icons/sol_tam_bao.png` *(Lv29 Tâm Bạo)*: Vụ nổ bán cầu 360° lõi trắng chói + vành lam sắc nét.

### 22 · Kiếm Linh (`#1E2D3B / #5E9AB8 / #C4F2FF`)
- `icons/sol_khai_kiem.png` *(Lv0 Khai Kiếm)*: Thanh kiếm mảnh lam-bạc đang kết tụ từ chuôi lên mũi.
- `icons/sol_phi_kiem.png` *(Lv5 Kiếm Khí Liên Trảm)*: 3 lưỡi kiếm khí cong bạc-lam xếp chồng bay nối tiếp.
- `icons/sol_buoc_theo_luoi.png` *(Lv11 Lướt Chém Xuyên Tâm)*: Vệt lướt chéo dài lam-trắng đâm xuyên giữa khung hình.
- `icons/sol_kiem_do.png` *(Lv19 Trảm Trực Tâm)*: 1 đường cắt thẳng lam-trắng chém bổ đôi tấm khiên/lõi đỏ.
- `icons/sol_kiem_tran.png` *(Lv30 Cự Kiếm Giáng Lâm)*: 1 thanh đại kiếm khổng lồ cắm thẳng đứng sâu xuống đất nứt.

---

## 4. QUY CÁCH ĐÓNG GÓI BÀN GIAO
```text
SOL-Magic-132-Icons-32x32.zip
├── sigils/                (đủ 22 file PNG 32×32)
├── icons/                 (đủ 110 file PNG 32×32)
├── CONTACT-SHEET-SIGILS.png   (lưới trên nền tối + nền sáng)
└── CONTACT-SHEET-ICONS.png    (lưới theo từng bộ 01→22 trên nền tối + nền sáng)
```
*(Bò Sữa có thể chia giao làm 2 lượt nếu muốn: Lượt 1 = 22 `sigils` + bộ `01→11`; Lượt 2 = bộ `12→22`.)*
