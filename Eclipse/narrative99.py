# Executed at the end of story99.py (after quests99.py) during forge.py --crown.
# Integrates:
#   1. Patchouli ("Hồ Sơ Tro Tàn") external book with 6 categories & 24 progressive entries
#   2. Traveler's Titles Paxi resourcepack ("sol_titles") for 10 realms & 8 biomes
#   3. Cinematic Dialogue + full COT-TRUYEN.md narrative overhaul (24 clues, 3-Act NPCs,
#      confrontation & secret-question branches, 9 boss-pair phase lines, 8 Miên letters, unified ending)

import re as _re
import shutil as _shutil

# PILLAR A: PATCHOULI BOOK ("Hồ Sơ Tro Tàn")
# ==============================================================================
pb = ov / 'patchouli_books/ho_so_tro_tan'
if pb.exists():
    _shutil.rmtree(pb)

wr(pb / 'book.json', js({
    'name': 'Hồ Sơ Tro Tàn',
    'subtitle': 'Ngai Mặt Trời • Biên Niên Bát Chung',
    'landing_text': 'Ghi chép chính thức của Tu Viện Quang Miện về kỷ nguyên Bát Chung Hiệp Ước, Bệnh Tro Tàn của Mặt Trời đang tắt dần, cùng toàn bộ lời chứng và thư từ thất lạc qua chín cõi.$(br2)Mỗi khi bạn khám phá di tích, đọc bia ký ức hoặc hạ Hộ Vệ, các trang hồ sơ mới sẽ tự động mở khóa tại đây.',
    'book_texture': 'patchouli:textures/gui/book_brown.png',
    'model': 'patchouli:book_brown',
    'use_resource_pack': True,
    'show_progress': True,
    'show_toasts': True,
    'version': 1,
    'creative_tab': 'minecraft:tools_and_utilities'
}))

pb_cats = [
    ('gioi_thieu', 0, 'minecraft:ochre_froglight', 'Biên Niên & Cửu Tộc', 'Kỷ nguyên Bát Chung Hiệp Ước, Bệnh Tro Tàn của Mặt Trời và nguồn gốc chín chủng tộc.'),
    ('nhan_vat', 1, 'minecraft:writable_book', 'Hồ Sơ Nhân Vật', 'Ghi chép về Dẫn Đường, Aurelius và Kael.'),
    ('hoi_1', 2, 'minecraft:polished_basalt', 'Hồi I • Lòng Tin & Vết Lệch', 'Sao Thủy, Sao Kim và Sao Hỏa — ba cõi đầu tiên với những vết lệch nhỏ trong lời kể.'),
    ('hoi_2', 3, 'minecraft:amethyst_block', 'Hồi II • Vết Nứt & Nghi Ngờ', 'Sao Mộc, Sao Thổ và Sao Thiên Vương — khi ngọn đèn Tu Viện sáng gắt trên nỗi lạnh của các cõi.'),
    ('hoi_3', 4, 'minecraft:shroomlight', 'Hồi III • Sự Thật & Ngai Mặt Trời', 'Sao Hải Vương, Trái Đất, Đài Thiêu Nhật và cái kết Bình Minh Tự Do.'),
    ('thu_cua_mien', 5, 'minecraft:paper', 'Tám Bức Thư Của Miên', 'Tám bức thư thất lạc của một người đưa thư cố tìm đường về nhà ở Trái Đất.'),
]

valid_cats = set()
for cid, snum, icon, name, desc in pb_cats:
    valid_cats.add(cid)
    wr(pb / f'en_us/categories/{cid}.json', js({
        'name': name,
        'description': desc,
        'icon': icon,
        'sortnum': snum
    }))

def pb_entry(cat, fname, name, icon, pages, adv_name=None, sortnum=0):
    assert cat in valid_cats, f'Unknown category {cat}'
    obj = {
        'name': name,
        'icon': icon,
        'category': f'patchouli:{cat}',
        'sortnum': sortnum,
        'pages': pages
    }
    if adv_name:
        short = adv_name.split(':', 1)[1] if ':' in adv_name else adv_name
        assert (root / f'advancement/{short}.json').exists(), f'Missing advancement sol:{short}'
        obj['advancement'] = f'sol:{short}'
    wr(pb / f'en_us/entries/{cat}/{fname}.json', js(obj))

# gioi_thieu (3)
pb_entry('gioi_thieu', 'bat_chung', 'Bát Chung & Bệnh Tro Tàn', 'minecraft:bell', [
    {
        'type': 'patchouli:text',
        'title': 'Bát Chung Hiệp Ước',
        'text': 'Thuở hệ Thái Dương mới định hình, cổ thần $(bold)Sol-Aureon$() hợp sức cùng thợ đúc cổ đại rèn nên $(bold)Tám Chiếc Chuông Neo$() đặt tại tám hành tinh.$(br2)Mỗi chiếc chuông là van cộng hưởng hai chiều: truyền hơi ấm từ Mặt Trời xuống và đưa nhịp sống tám cõi phản hồi ngược lên giữ lõi Mặt Trời ổn định.'
    },
    {
        'type': 'patchouli:text',
        'title': 'Bệnh Tro Tàn',
        'text': 'Qua hàng vạn năm, lõi Mặt Trời hóa tro và tắt dần. Thay vì chia sẻ phần lửa cuối, Sol-Aureon âm thầm tháo lưỡi chuông và rút lõi tám cõi để giữ một $(bold)Bình Minh Vĩnh Cửu$() cho riêng mình.$(br2)Phát hiện ra âm mưu, tám vị Hộ Vệ khóa cổng Tu Viện, tách tám chìa giấu xuống Overworld và nhốt chân thân Ngài tại cõi Mặt Trời.'
    }
], adv_name='sol:q80', sortnum=0)

pb_entry('gioi_thieu', 'cuu_toc', 'Cửu Tộc & Tiến Hóa 3 Cấp', 'solrpg:corona_catalyst', [
    {
        'type': 'patchouli:text',
        'title': 'Cửu Tộc Bát Chung (1–5)',
        'text': '$(li)$(bold)1. Người$(): Ý chí Quang Miện (+XP, Bất Khuất).$(li)$(bold)2. Điểu Tộc$(): Tầng gió Sao Mộc (Rơi chậm, Công trên không).$(li)$(bold)3. Người Lùn$(): Phường đúc Bát Chung (Thấp 0.85x, Đào nhanh Y<56, Xuyên giáp).$(li)$(bold)4. Tộc Băng$(): Đêm cực Sao Thiên Vương (Làm chậm & Phản băng).$(li)$(bold)5. Thạch Tộc$(): Vành đai Sao Thổ (Cao lớn, Giáp đá & Kháng hất).'
    },
    {
        'type': 'patchouli:text',
        'title': 'Cửu Tộc Bát Chung (6–9)',
        'text': '$(li)$(bold)6. Triều Tộc$(): Vực thẳm Sao Hải Vương (Bá chủ dưới nước).$(li)$(bold)7. Tinh Linh$(): Tai dài Mộc Tâm (+Mana, +Công cung/phép, Tia ma lực).$(li)$(bold)8. Ác Quỷ$(): Lò lưu huỳnh Sao Kim (Sừng, Cánh dơi, Hút máu & Hắc Viêm).$(li)$(bold)9. Long Tộc$(): Huyết mạch Cổ Long (Sừng/Cánh rồng, Long Nộ & Long Tức).'
    },
    {
        'type': 'patchouli:text',
        'title': 'Đặc tính và tiến hóa',
        'text': 'Mỗi tộc có $(bold)3 cấp tiến hóa$() kèm ngoại hình 3D V3.2 và Thánh Vật riêng:$(br)$(li)$(bold)Cấp 2$(): 4 Tinh Chất Huyết Thống (hoặc Kết Tinh Quang Miện / Vật phẩm nâng cấp tộc) + Hồi I (hoặc Cấp 12).$(li)$(bold)Cấp 3$(): 8 Tinh Chất Huyết Thống (hoặc Lõi Bình Minh Cổ Đại / Vật phẩm nâng cấp tộc) + Hồi II (hoặc Cấp 25).$(br2)Đặc tính tộc tự áp dụng theo cấp tiến hóa. Thánh Vật ghi nhận cấp huyết thống.'
    }
], adv_name=None, sortnum=1)

pb_entry('gioi_thieu', 'hai_ten_tren_chuong', 'Hai Cái Tên Trên Chuông', 'minecraft:name_tag', [
    {
        'type': 'patchouli:text',
        'title': 'Ghi Chép Của Aurelius',
        'text': 'Đêm trước khi lữ hành tỉnh dậy tại Tu Viện, trên chiếc chuông đồng lưu danh tám Hộ Vệ bất ngờ hiện thêm một cái tên thứ hai khắc đè bên dưới từng dòng.$(br2)Nét khắc cháy sém như nung bằng lửa Mặt Trời. Từ đó, mỗi đại điện đều có $(bold)hai kẻ canh giữ$(): Kẻ Giữ Ấn (Vỏ Ấn) và Chủ Điện.'
    }
], adv_name='sol:q1', sortnum=2)

# nhan_vat (3)
pb_entry('nhan_vat', 'dan_duong', 'Hộ Vệ Dẫn Đường', 'minecraft:ochre_froglight', [
    {
        'type': 'patchouli:text',
        'title': 'Lời Hứa Giữ Hộ',
        'text': 'Tu sĩ áo vàng tro nhờ ta tìm tám chìa khóa. Ông bảo mình đã lập lời thề, không thể rời Tu Viện. Ta quên hỏi ông đã thề với ai.'
    }
], adv_name='sol:q1', sortnum=0)

pb_entry('nhan_vat', 'aurelius_kael', 'Aurelius & Kael', 'minecraft:iron_sword', [
    {
        'type': 'patchouli:text',
        'title': 'Aurelius • Người Chép Sử',
        'text': 'Người giữ cuốn Hồi Âm tại Tu Viện. Ông là người đầu tiên phát hiện nét chữ khắc tên thứ hai trên chuông đồng trùng khớp từng đường dao với sổ ký nhận của Dẫn Đường.'
    },
    {
        'type': 'patchouli:text',
        'title': 'Kael • Thầy Giữ Kiếm',
        'text': 'Người truyền dạy Guard, Roll và Parrying. Khi kiểm tra vết chém của các Kẻ Giữ Ấn, Kael nhận ra đó là kiếm pháp cấm vệ Tu Viện cũ bị rèn lại làm khóa sắt.'
    }
], adv_name='sol:q50', sortnum=1)

pb_entry('nhan_vat', 'chan_tuong_sol', 'Chân Tướng Sol-Aureon', 'mowziesmobs:sol_visage', [
    {
        'type': 'patchouli:text',
        'title': 'Vua Nhật Thực',
        'text': 'Hộ Vệ Dẫn Đường chính là hóa thân của cổ thần $(bold)Sol-Aureon$(). Vì lời nguyền trói thần, Ngài cần một phàm nhân mở tám cổng và gom đủ tám Huy Hiệu để rút cạn tám cõi về Đài Thiêu Nhật.$(br2)Chỉ còn mảnh lương tri $(bold)Bóng Cũ$() bị bỏ lại nơi Tu Viện bốc cháy.'
    }
], adv_name='sol:q80', sortnum=2)

# hoi_1 (3)
pb_entry('hoi_1', 'c1_sao_thuy', 'I • Sao Thủy: Lò Chuông Câm', 'minecraft:polished_basalt', [
    {
        'type': 'patchouli:text',
        'title': 'Chìa & Lời Chứng Nhân',
        'text': '$(bold)Chìa Overworld:$() Người Đóng Cửa tại Hầm Tro Xưởng Đúc (X384 Z128).$(br2)$(bold)Sổ Bà Giữ Lò:$() Hôm chuông ngân cuối cùng, thợ đúc vẫn đang rót vàng; có người áo trắng Tu Viện đứng sau ống khói.$(br)$(bold)Bia Xưởng Đúc:$() Chuông sắt treo sau khi vàng nguội; người áo trắng rời đi mang bọc vải kêu leng keng.'
    },
    {
        'type': 'patchouli:text',
        'title': 'Giếng & Lời Chứng Hộ Vệ',
        'text': '$(bold)Vết Khắc Giếng:$() Quả chuông đồng đã treo sẵn mới kêu hôm ấy. Xoay hai gương đủ 2/2 rồi Thu sáng.$(br2)$(bold)Harbinger • Vệ Tinh Cháy:$() "Ta từng gửi một tiếng chuông cầu cứu. Người hứa giữ hộ đã tới rất nhanh... rồi mang đi cả lưỡi chuông."'
    }
], adv_name='sol:q10', sortnum=0)

pb_entry('hoi_1', 'c2_sao_kim', 'II • Sao Kim: Địa Cung Hổ Phách', 'minecraft:honeycomb_block', [
    {
        'type': 'patchouli:text',
        'title': 'Chìa & Lời Chứng Nhân',
        'text': '$(bold)Chìa Overworld:$() Kẻ Đếm Hơi Thở tại Đền Đồng Gỉ (X-480 Z256).$(br2)$(bold)Sổ Thợ Van:$() Sứ giả Tu Viện khuyên khóa van trên.$(br)$(bold)Bia Nhà Trẻ:$() Bể nước sạch ở đáy vẫn vơi đi từng đêm dù chẳng ai dùng.'
    },
    {
        'type': 'patchouli:text',
        'title': 'Đáy Bể & Lời Chứng Hộ Vệ',
        'text': '$(bold)Nhật Ký Đáy Bể:$() Có đường ống đồng mới hàn nối thẳng ngược lên cổng Tu Viện.$(br2)$(bold)Nether Gauntlet:$() "Hắn không chỉ lấy nước trong bể — hắn cân cả phần hơi đã bốc lên trời để làm mát lò của mình."'
    }
], adv_name='sol:q20', sortnum=1)

pb_entry('hoi_1', 'c3_sao_hoa', 'III • Sao Hỏa: Hạm Điện Sa Phong', 'minecraft:red_sandstone', [
    {
        'type': 'patchouli:text',
        'title': 'Chìa & Lời Chứng Nhân',
        'text': '$(bold)Chìa Overworld:$() Chiến Thú Cờ Rách tại Doanh Trại Cát Đỏ (X192 Z-640).$(br2)$(bold)Sổ Trinh Sát:$() Người về nhà buộc cờ đỏ tay trái.$(br)$(bold)Bia Cứu Hộ:$() Mọi lá cờ mới bị khâu ngược, chỉ thẳng về cổng quay lại Tu Viện.'
    },
    {
        'type': 'patchouli:text',
        'title': 'Giếng Băng & Lời Chứng Hộ Vệ',
        'text': '$(bold)Giếng Băng:$() Khoan lấy lõi băng trước; theo bão từ đông bấm Cờ trắng → Cờ đỏ → Bơm nước.$(br2)$(bold)Wroughtnaut:$() "Tất cả những lá cờ hồi hương mà hắn cắm đều chỉ về một mái nhà duy nhất."'
    }
], adv_name='sol:q30', sortnum=2)

# hoi_2 (3)
pb_entry('hoi_2', 'c4_sao_moc', 'IV • Sao Mộc: Pháo Đài Lôi Tích', 'minecraft:amethyst_block', [
    {
        'type': 'patchouli:text',
        'title': 'Chìa & Lời Chứng Nhân',
        'text': '$(bold)Chìa Overworld:$() Kẻ Cuồng Hỏa tại Đỉnh Sét Cháy (X720 Z430) — tro từ lò Tu Viện.$(br2)$(bold)Sổ Thợ Sét:$() Vị khách Tu Viện ghi tên từng người vào sổ đồng.$(br)$(bold)Bia Tháp Sấm:$() Tên ai vừa được đọc lên thì cột thu sét cạnh nhà người ấy tắt ngấm.'
    },
    {
        'type': 'patchouli:text',
        'title': 'Mạch Giếng & Lời Chứng Hộ Vệ',
        'text': '$(bold)Mạch Giếng:$() Thắp sáng cả ba cột thu sét (111).$(br2)$(bold)Night Lich:$() "Tên ta vừa rời khỏi môi hắn — thì sấm lập tức lìa tháp, bay ngược về phía Mặt Trời."'
    }
], adv_name='sol:q40', sortnum=0)

pb_entry('hoi_2', 'c5_sao_tho', 'V • Sao Thổ: Vương Điện Vành Đai', 'minecraft:gold_block', [
    {
        'type': 'patchouli:text',
        'title': 'Chìa & Lời Chứng Nhân',
        'text': '$(bold)Chìa Overworld:$() Vệ Binh Lửa Tàn tại Hầm Mộ Tro Vàng (X-820 Z-320).$(br2)$(bold)Sổ Gác Lăng:$() Bóng vành đai quét từ tây sang đông qua mộ vua ở lượt thứ hai.$(br)$(bold)Bia Thợ Đá:$() Có lỗ tròn bị khoét sạch giữa vành đai.'
    },
    {
        'type': 'patchouli:text',
        'title': 'Đồng Hồ & Lời Chứng Hộ Vệ',
        'text': '$(bold)Đồng Hồ Giếng:$() Đưa cả hai vành 4 nấc về số 0 rồi bấm Khớp vòng.$(br2)$(bold)Obsidilith:$() "Đường kính lỗ khuyết vừa khít ngọn đèn khổng lồ treo giữa trần Tu Viện."'
    }
], adv_name='sol:q50', sortnum=1)

pb_entry('hoi_2', 'c6_sao_thien_vuong', 'VI • Sao Thiên Vương: Cung Tuyết Tâm', 'minecraft:blue_ice', [
    {
        'type': 'patchouli:text',
        'title': 'Chìa & Lời Chứng Nhân',
        'text': '$(bold)Chìa Overworld:$() Kẻ Quên Bình Minh tại Hầm Băng Lệch Trục (X-210 Z920).$(br2)$(bold)Sổ Cực Quang:$() Đèn lam tắt đúng hôm đèn thứ năm ở Tu Viện sáng.$(br)$(bold)Bia Làng Tuyết:$() Lửa trên kia đang hút ngược hơi ấm từ dưới này lên.'
    },
    {
        'type': 'patchouli:text',
        'title': 'Thiên Cầu & Lời Chứng Hộ Vệ',
        'text': '$(bold)Vết Khắc Băng:$() Tích Bình minh x2 làm tan băng, xoay Thiên cầu rồi trả ánh sáng cho Đêm cực.$(br2)$(bold)Frostmaw:$() "Mỗi lần đèn Tu Viện bừng sáng — ở ngoài biên lại có một ngôi làng quên mất bình minh."'
    }
], adv_name='sol:q60', sortnum=2)

# hoi_3 (4)
pb_entry('hoi_3', 'c7_sao_hai_vuong', 'VII • Sao Hải Vương: Điện Triều Thẳm', 'minecraft:dark_prismarine', [
    {
        'type': 'patchouli:text',
        'title': 'Chìa & Lời Chứng Nhân',
        'text': '$(bold)Chìa Overworld:$() Kẻ Gác Triều Đen tại Vòm Biển Cạn (X970 Z-610).$(br2)$(bold)Sổ Thủy Triều:$() Bậc bốn ngập, bậc sáu gãy — còn bậc năm khô ráo.$(br)$(bold)Danh Sách Đen:$() Mật lệnh thứ tự ngắt lửa bảy cõi, kết thúc ở Trái Đất.'
    },
    {
        'type': 'patchouli:text',
        'title': 'Cân Áp & Lời Chứng Hộ Vệ',
        'text': '$(bold)Bia Cân Áp:$() Mở Cửa tây khi Gió tây → Cửa đông khi Gió đông → Cân áp lúc Gió lặng.$(br2)$(bold)Scylla:$() "Ta nghe bảy tiếng chuông gọi đi mà chưa một tiếng quay về. Đừng giao tám Huy Hiệu vào tay hắn."'
    }
], adv_name='sol:q70', sortnum=0)

pb_entry('hoi_3', 'c8_trai_dat', 'VIII • Trái Đất: Thánh Đường Mộc Tâm', 'minecraft:moss_block', [
    {
        'type': 'patchouli:text',
        'title': 'Chìa & Lời Chứng Nhân',
        'text': '$(bold)Chìa Overworld:$() Cổ Tượng Giữ Rễ tại Rễ Đá Cuối Cùng (X-1100 Z620).$(br2)$(bold)Sổ Thánh Đường:$() Cột giữa còn nguyên rễ già ôm lời thề đầu tiên.$(br)$(bold)Bia Lời Thề Gốc:$() Tám chiếc chuông có thể tự nuôi nhau nếu dám cắt đứt ngai vàng cũ.'
    },
    {
        'type': 'patchouli:text',
        'title': 'Ủy Thác & Biến Cố Chuyển Cõi',
        'text': '$(bold)Bia Mùa Sinh Trưởng:$() Kênh nước → Gieo → Kênh nước lần 2 nở hoa hồng → Thu quả.$(br2)$(bold)Hộ Vệ Trái Đất:$() "Dẫn Đường chính là Sol-Aureon! Ta trao Huy Hiệu Thứ Tám để ngươi giữ quyền cắt lệnh!"'
    }
], adv_name='sol:q80', sortnum=1)

pb_entry('hoi_3', 'c9_mat_troi', 'IX • Cõi Mặt Trời: Đài Thiêu Nhật', 'minecraft:shroomlight', [
    {
        'type': 'patchouli:text',
        'title': 'Bóng Cũ & Bốn Vọng Âm',
        'text': 'Tu Viện bị kéo sang cõi lửa $(bold)sol:nhat$(). Tại sảnh chỉ còn $(bold)Bóng Cũ$() — mảnh lương tri cuối cùng của Sol-Aureon.$(br2)$(li)Vọng âm I: Kho hàng trăm lưỡi chuông bị ném vào lò.$(li)Vọng âm II: Sổ quặng còn in mờ tên người sống.'
    },
    {
        'type': 'patchouli:text',
        'title': 'Bốn Vọng Âm (tiếp)',
        'text': '$(li)Vọng âm III: Mặt gương đen không phản chiếu ai ngoài tro.$(li)Vọng âm IV: Bức thư bỏ trống ngày trở về của Miên rơi cạnh bậc thềm Đài Thiêu Nhật.'
    }
], adv_name='sol:enter_sun', sortnum=2)

pb_entry('hoi_3', 'binh_minh_tu_do', 'Bình Minh Tự Do', 'minecraft:nether_star', [
    {
        'type': 'patchouli:text',
        'title': 'Tám Chiếc Chuông Đồng Nhịp',
        'text': 'Khi Ignis và Umvuthi • Sol-Aureon ngã xuống, lửa từ ngai vỡ tan thành tám dải sáng bay về từng quỹ đạo.$(br2)Tám chiếc chuông đồng loạt ngân vang cùng một nhịp từ Sao Thủy đến Trái Đất. Không còn vị thần nào giữ hộ ngày mai — bình minh từ nay thuộc về cả tám cõi.'
    }
], adv_name='sol:q81', sortnum=3)

# Grant Patchouli book in starter_kit and add sol:book_ho_so + tdmenu 8
fn('book_ho_so', 'execute unless items entity @s container.* patchouli:guide_book[patchouli:book="patchouli:ho_so_tro_tan"] run give @s patchouli:guide_book[patchouli:book="patchouli:ho_so_tro_tan"]')

sk_cur = get98('starter_kit')
assert 'give @s ftbquests:book' in sk_cur
fn('starter_kit', sk_cur.replace(
    'give @s ftbquests:book',
    'give @s ftbquests:book\ngive @s patchouli:guide_book[patchouli:book="patchouli:ho_so_tro_tan"]',
    1
))

menu_cur = get98('menu')
menu_cur = menu_cur.replace('{"text":" [Xin chìa] ","color":"aqua","clickEvent":{"action":"run_command","value":"/trigger tdmenu set 7"}}]',
                            '{"text":" [Xin chìa] ","color":"aqua","clickEvent":{"action":"run_command","value":"/trigger tdmenu set 7"}},{"text":" [Hồ Sơ Tro Tàn] ","color":"gold","clickEvent":{"action":"run_command","value":"/trigger tdmenu set 8"}}]')
menu_cur = menu_cur.replace('scoreboard players set @s tdmenu 0',
                            'execute if score @s tdmenu matches 8 run function sol:book_ho_so\nscoreboard players set @s tdmenu 0')
fn('menu', menu_cur)

# ==============================================================================
# PILLAR B: TRAVELER'S TITLES PAXI RESOURCEPACK ("sol_titles")
# ==============================================================================
tt_rp = ov / 'config/paxi/resourcepacks/sol_titles'
if tt_rp.exists():
    _shutil.rmtree(tt_rp)

wr(tt_rp / 'pack.mcmeta', js({'pack': {'pack_format': 34, 'description': "Throne Of Sol • Traveler's Titles (10 Realms)"}}))

tt_lang = {
    'travelerstitles.sol.tuvien': 'Tu Viện Quang Miện',
    'travelerstitles.sol.tuvien.color': 'ffdf61',
    'travelerstitles.sol.thuy': 'Sao Thủy • Thành Nhật Thực',
    'travelerstitles.sol.thuy.color': 'ffa036',
    'travelerstitles.sol.kim': 'Sao Kim • Địa Cung Hổ Phách',
    'travelerstitles.sol.kim.color': 'f47631',
    'travelerstitles.sol.hoa': 'Sao Hỏa • Hạm Điện Sa Phong',
    'travelerstitles.sol.hoa.color': 'ef5031',
    'travelerstitles.sol.moc': 'Sao Mộc • Pháo Đài Lôi Tích',
    'travelerstitles.sol.moc.color': 'bd75ff',
    'travelerstitles.sol.tho': 'Sao Thổ • Vương Điện Vành Đai',
    'travelerstitles.sol.tho.color': 'ffcd77',
    'travelerstitles.sol.bang': 'Sao Thiên Vương • Cung Tuyết Tâm',
    'travelerstitles.sol.bang.color': '75eaff',
    'travelerstitles.sol.hai': 'Sao Hải Vương • Điện Triều Thẳm',
    'travelerstitles.sol.hai.color': '578bff',
    'travelerstitles.sol.nhat': 'Mặt Trời • Đài Thiêu Nhật',
    'travelerstitles.sol.nhat.color': 'ff4526',
    'travelerstitles.minecraft.overworld': 'Trái Đất • Hạ Giới',
    'travelerstitles.minecraft.overworld.color': '6bef9a',
}
sol_biomes_lang = {
    'biome.sol.thuy': 'Hẻm Nhật Thực',
    'biome.sol.kim': 'Biển Mây Hổ Phách',
    'biome.sol.hoa': 'Thung Lũng Gió Đỏ',
    'biome.sol.moc': 'Mắt Bão Lôi Tích',
    'biome.sol.tho': 'Vành Đai Tro Vàng',
    'biome.sol.bang': 'Đêm Cực Tuyết Tâm',
    'biome.sol.hai': 'Vực Biển Triều Đen',
    'biome.sol.nhat': 'Lò Lửa Quang Miện',
}
for lc in ('en_us', 'vi_vn'):
    wr(tt_rp / f'assets/travelerstitles/lang/{lc}.json', js(tt_lang))
    wr(tt_rp / f'assets/sol/lang/{lc}.json', js(sol_biomes_lang))
wr(ov / 'config/paxi/resourcepack_load_order.json', js({'loadOrder': ['sol_titles']}))

# ==============================================================================
exec((R/'canon99.py').read_text(encoding='utf8'))

