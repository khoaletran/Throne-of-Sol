# 1.1.4 Mob Balance – Tiêu chuẩn

Áp dụng trong world bật Sites, với người chơi đã khởi tạo hệ thống RPG. Threat.hit dùng MobBalance.java để chọn một dòng duy nhất theo nguồn triệu hồi và khu vực. DMG là hệ số trên sát thương đến bước LivingDamageEvent.Pre. HP là độ bền hiệu dụng khi người chơi gây sát thương, xử lý bằng cách chia sát thương nhận vào. Thanh máu gốc có thể vẫn hiển thị cùng giá trị. Không ép sát thương tối thiểu xuyên giáp.

## Bảng hệ số solo

Mỗi ô ghi HP / DMG. Cấp sàn là mốc chọn bảng, không nhân thêm 7% HP hoặc 3% DMG mỗi cấp. Dungeon, Tinh anh, Thủ lĩnh lần lượt cộng 1, 2, 3 cấp vào mốc, trần 50.

| Vùng | Cấp | Thường | Dungeon | Tinh anh | Thủ lĩnh | DMG Hộ Vệ | DMG Boss |
|---|---:|---|---|---|---|---:|---:|
| Trái Đất tự nhiên | 1 | 1/.65 | 1.15/.75 | 1.6/.85 | 2.2/.95 | — | — |
| Thủy | 3 | 1.1/.75 | 1.3/.85 | 1.8/.95 | 2.5/1.05 | .75 | .80 |
| Kim | 7 | 1.25/.85 | 1.5/.95 | 2.1/1.05 | 2.9/1.15 | .80 | .85 |
| Hỏa | 12 | 1.45/.95 | 1.7/1.05 | 2.4/1.15 | 3.3/1.25 | .85 | .90 |
| Mộc | 17 | 1.65/1.05 | 1.95/1.15 | 2.7/1.25 | 3.7/1.35 | .90 | .95 |
| Thổ | 23 | 1.9/1.15 | 2.2/1.25 | 3/1.35 | 4.1/1.45 | .95 | 1 |
| Thiên Vương | 29 | 2.15/1.25 | 2.45/1.35 | 3.3/1.45 | 4.5/1.55 | 1 | 1.05 |
| Hải Vương | 35 | 2.4/1.35 | 2.7/1.45 | 3.6/1.55 | 5/1.65 | 1.05 | 1.10 |
| Trái Đất chinh phục | 41 | — | 3/1.55 | 4/1.65 | 6/1.75 | 1.1 | 1.12 |
| Mặt Trời | 50 | 3/1.55 | 3.3/1.65 | — | — | — | 1.12 |

## Nhận diện

- Trái Đất giữ quái tự nhiên cấp 1 độc lập với td. Hầm phụ dùng sol_force hoặc sol_raider. Quân canh sol_sentry dùng sol_wave_0 đến sol_wave_7 do Ritual gắn theo chương. Chỉ quân sự kiện mới được chọn dòng chinh phục. Quái không có nhãn trong công trình bên thứ ba vẫn theo môi trường tự nhiên.
- Zombie con có HP .85 và DMG .60. Nhện và nhện hang .60 DMG. Creeper, Witch và Pillager .75. Enderman và Ravager .85. Mob trung lập .80. Warden, Wither và Ender Dragon giữ 1. Boss ngoài tuyến từ nhóm mod nhận diện trong Threat có ít nhất 100 HP dùng .90 DMG. Hiệu ứng môi trường hoặc độc mất thông tin chủ nguồn không đi qua bảng.
- Viện binh cohort của boss dùng .75/.65, quân sol_guard_add của Hộ Vệ dùng .80/.70. Giữ mốc độ bền Hộ Vệ 280–1800 và Boss 430–3300, hệ số phá ấn keyboss .72. Giữ cơ chế riêng từng pha.
- Quái sự kiện mới ở Tiêu chuẩn nhận sol_base_stats khi thuộc nhóm Tinh anh hoặc Thủ lĩnh, bỏ cộng thuộc tính tại lúc sinh và hệ số ngẫu nhiên trong Threat. Quái cũ đã cộng chỉ số giữ nguyên thuộc tính, không nhân thêm HP theo hàng Tinh anh hoặc Thủ lĩnh. Quân canh cũ thiếu nhãn chương ở Trái Đất dùng mức hầm phụ.

## Tổ đội

Không tăng hệ số nền theo số người online. Tính người đã giao chiến còn sống trong 64 khối, cùng chiều và đủ điều kiện. Độ bền tăng 18% mỗi người thêm, riêng boss và Hộ Vệ 105%. DMG thường giữ nguyên, Tinh anh và Thủ lĩnh tăng 3%, Hộ Vệ và Boss tăng 5% mỗi người thêm, tính tối đa 5 người thêm cho DMG. Giữ công thức cũ ở các độ khó khác.
