# HỒ SƠ TRO TÀN: NGAI MẶT TRỜI — HỆ THỐNG NHẠC NỀN & NHẠC BOSS (`sol_music`)

Thư mục `Eclipse/music/` là nơi chứa các file nhạc `.ogg` (Ogg Vorbis) không bản quyền.
Khi chạy `python Eclipse/forge.py --crown`, script `Eclipse/music99.py` sẽ tự động đóng gói tất cả file `.ogg` trong đây vào Paxi Resource Pack `sol_music`.

## 1. Danh sách file `.ogg` cần bỏ vào đúng đường dẫn

### A. Nhạc nền phát lâu lâu (thư mục `Eclipse/music/ambient/`)
- `Eclipse/music/ambient/abbey.ogg`
  - Khu vực: **Tu Viện Quang Miện** (`sol:tuvien`)
  - Gợi ý: *Celestial* (Scott Buckley) hoặc *Last Embrace* (PeriTune)
- `Eclipse/music/ambient/inner.ogg`
  - Khu vực: **Hành tinh vòng trong** (Sao Thủy `sol:thuy`, Sao Kim `sol:kim`, Sao Hỏa `sol:hoa`)
  - Gợi ý: *Shadows and Dust* / *Incantation* (Scott Buckley) hoặc *Free 8 Fantasy Exploration* (alkakrab)
- `Eclipse/music/ambient/outer.ogg`
  - Khu vực: **Hành tinh vòng ngoài** (Sao Mộc `sol:moc`, Sao Thổ `sol:tho`, Sao Thiên Vương `sol:bang`, Sao Hải Vương `sol:hai`)
  - Gợi ý: *The Long Dark* (Scott Buckley) hoặc *Dark Moon* (PeriTune)
- `Eclipse/music/ambient/earth.ogg`
  - Khu vực: **Trái Đất / Phế tích lấy Chìa** (`minecraft:overworld`)
  - Gợi ý: *RainDrop* (PeriTune) hoặc *Free Fantasy Medieval Ambient* (alkakrab)
- `Eclipse/music/ambient/sun.ogg`
  - Khu vực: **Đài Thiêu Nhật / Cõi Mặt Trời** (`sol:nhat`)
  - Gợi ý: *Aphelion* (Scott Buckley) hoặc *Dark Standoff* (Kevin MacLeod)

### B. Nhạc đánh Boss (thư mục `Eclipse/music/boss/`)
- `Eclipse/music/boss/seal.ogg`
  - Dùng cho: **Kẻ Giữ Ấn / Vỏ Ấn** (Boss 1 của mỗi Đại Điện)
  - Gợi ý: *Eclipsed Desolation* hoặc *Shadowforge Convergence* (alkakrab Vol. 1)
- `Eclipse/music/boss/keeper_p1.ogg`
  - Dùng cho: **Chủ Điện — Phase 1** (8 hành tinh)
  - Gợi ý: *Abyssal Tyrant* / *Ruinlord Ascendant* (alkakrab Vol. 2, Phase 1 loop) hoặc *Juggernaut* (Scott Buckley)
- `Eclipse/music/boss/keeper_p2.ogg`
  - Dùng cho: **Chủ Điện — Phase 2** (khi Boss dưới 50% máu và gọi viện binh)
  - Gợi ý: bản Phase 2 loop tương ứng của alkakrab Vol. 2 hoặc *Simulacra* / *Eyes In The Void* (Scott Buckley)
- `Eclipse/music/boss/sun_p1.ogg`
  - Dùng cho: **Sol-Aureon / Vua Nhật Thực — Phase 1** (`sol:nhat`)
  - Gợi ý: *Twilight of the Harbinger* (alkakrab Vol. 2) hoặc *Final Battle of the Dark Wizards* (Kevin MacLeod)
- `Eclipse/music/boss/sun_p2.ogg`
  - Dùng cho: **Sol-Aureon / Vua Nhật Thực — Phase 2+** (`sol:nhat`, khi viện binh/Phase 2 kích hoạt)
  - Gợi ý: *Soulrend Sovereign* (alkakrab Vol. 2, Phase 2) hoặc *EpicBattle* / *Demise* (PeriTune)

### C. Nhạc có lời / hợp xướng phát lâu lâu (thư mục `Eclipse/music/vocal/`)
Hệ thống sẽ tự chọn ngẫu nhiên khoảng **20% cơ hội** (~1 trong 5 lần phát nhạc nền) để phát một bản nhạc có lời bất kỳ trong thư mục `Eclipse/music/vocal/` (ví dụ `vocal1.ogg`, `vocal2.ogg`, `vocal3.ogg` — hỗ trợ bỏ bao nhiêu file `.ogg` tùy ý, `music99.py` sẽ tự quét hết):
- **PeriTune (`peritune.com`, CC-BY 4.0):**
  - *Tsumugu Kiseki (紡ぐ軌跡)* — Có lời tiếng Nhật đầy đủ + bản hòa âm RPG sử thi
  - *Dream_and_Reality* / *MoonForest* / *Cold_Light* / *Ritual* — Giọng hát/hợp xướng ngôn ngữ cổ ảo diệu, hợp không khí Tu Viện & Sao Hải Vương
- **Alexander Nakarada (`creatorchords.com`, CC-BY 4.0):**
  - *The Parting Glass (Vocal Version)* — Giọng hát mộc mạc, buồn sâu lắng (hợp Trái Đất / Hậu chiến)
  - *Evig Fred (Eternal Peace)* / *Landskab* — Giọng hát & hợp xướng Bắc Âu u tối
- **Scott Buckley (`scottbuckley.com.au`, CC-BY 4.0):**
  - *Ride The Wind* / *What We Don't Say* / *Sentinel* / *Song Of The Forge* — Giọng nữ truyền cảm & hợp xướng hùng tráng

### D. Nhạc thắng Boss (tùy chọn — đặt ngay tại `Eclipse/music/`)
- `Eclipse/music/victory.ogg`
  - Phát ngắn khi hạ xong Chủ Điện của mỗi cõi.

## 2. Chuyển đổi sang `.ogg` chuẩn cho Minecraft
Minecraft yêu cầu định dạng **Ogg Vorbis (`.ogg`)**, khuyến nghị 44.1kHz, chất lượng `-q:a 4` (~128kbps) để modpack nhẹ:

```bash
ffmpeg -i input.mp3 -c:a libvorbis -q:a 4 output.ogg
```

## 3. Lưu ý bản quyền
- Điền tên bài hát và tác giả vào `Eclipse/music/CREDITS.txt` nếu dùng nhạc **CC-BY 4.0** (Scott Buckley, PeriTune, Kevin MacLeod, Alexander Nakarada).
- Nhạc **alkakrab** (gói miễn phí trên `alkakrab.itch.io`) hoặc **CC0** trên `opengameart.org` có thể dùng thương mại miễn phí; vẫn nên ghi tên tác giả trong `CREDITS.txt`.
