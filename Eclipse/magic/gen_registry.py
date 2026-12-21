#!/usr/bin/env python3
"""Generate SOL Magic V8 data registry (19 powers, 92 skills, 19 passives)."""
import csv
import json
import re
import unicodedata
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]  # Eclipse/
V8_DIR = ROOT / "solmagic_v8"
CSV_PATH = V8_DIR / "design" / "SOL-Magic-92-Chieu.csv"
PASSIVE_PATH = V8_DIR / "design" / "NOI-TAI-19-NANG-LUC.md"
OUT_JSON = ROOT / "resources" / "data" / "solrpg" / "solmagic" / "registry.json"
ICON_DIR = ROOT / "resources" / "assets" / "solrpg" / "textures" / "solmagic" / "icons"
TEX_ROOT = ROOT / "resources" / "assets" / "solrpg" / "textures" / "solmagic"

POWER_COLORS = {
    "Hỏa": 0xE85A2A,
    "Lôi": 0x5CC8FF,
    "Thủy": 0x2F84D6,
    "Bóng Tối": 0x6A3A9C,
    "Ánh Sáng": 0xFFE68A,
    "Băng": 0x8CDFFF,
    "Gió": 0xA8F0D8,
    "Mộc": 0x4EA84E,
    "Thạch": 0x9C866A,
    "Cắt Không Gian": 0xE8E8F0,
    "Trọng Lực": 0x7A5AD6,
    "Khe Giờ": 0xE0C87A,
    "Dịch Chuyển": 0x4FE0E8,
    "Phân Thân": 0xB0C4DE,
    "Tơ Tuyến": 0xF0F0F5,
    "Hộ Linh": 0x7EE8C0,
    "Fenrir": 0x6888A8,
    "Nemea": 0xD89B38,
    "Roc": 0x58B8D8,
}

# Explicit IDs for beast powers matching design naming
POWER_SLUG_OVERRIDE = {
    "Fenrir": "fenrir",
    "Nemea": "nemea",
    "Roc": "roc",
    "Sói": "fenrir",
    "Sư Tử": "nemea",
    "Đại Bàng": "roc",
}

CUT_MANA_BY_SLOT = [12.0, 22.0, 38.0, 50.0, 30.0]
CUT_CD_BY_SLOT = [50, 100, 180, 260, 560]

GRAV_MANA_BY_SLOT = [12.0, 20.0, 18.0, 36.0, 65.0]
GRAV_CD_BY_SLOT = [45, 110, 80, 180, 520]

DEFAULT_MANA_BY_SLOT = [12.0, 20.0, 28.0, 40.0, 55.0]
DEFAULT_CD_BY_SLOT = [45, 90, 140, 220, 480]


def slugify(text: str) -> str:
    if text in POWER_SLUG_OVERRIDE:
        return POWER_SLUG_OVERRIDE[text]
    t = text.replace("đ", "d").replace("Đ", "D")
    t = unicodedata.normalize("NFKD", t).encode("ascii", "ignore").decode("ascii")
    t = re.sub(r"[^a-zA-Z0-9]+", "_", t).strip("_").lower()
    return t


def parse_passives():
    passives = {}
    text = PASSIVE_PATH.read_text(encoding="utf-8")
    for line in text.splitlines():
        line = line.strip()
        if not line.startswith("- **"):
            continue
        m = re.match(r"^- \*\*(.+?):\*\*\s*\*\*(.+?):\*\*\s*(.+)$", line)
        if not m:
            continue
        power_label, passive_name, desc = m.group(1).strip(), m.group(2).strip(), m.group(3).strip()
        pslug = slugify(power_label)
        status = "COMPLETE"
        passives[pslug] = {
            "id": f"sol_passive_{pslug}",
            "name": passive_name,
            "description": desc,
            "status": status,
        }
    return passives


V3_POWERS = [
    {
        "id": "sol_cu_the",
        "slug": "cu_the",
        "name": "Cự Thể",
        "themeColor": 0x9E8E7C,
        "passive": {
            "id": "sol_passive_cu_the",
            "name": "Trụ Chân (đề xuất)",
            "description": "Khi đang phóng đại, giảm nhẹ đẩy lùi khi đã trụ chân; không cộng miễn choáng.",
            "status": "COMPLETE",
        },
        "skills": [
            ("Cự Hóa", 0, "Thân ~3.2 block", "Bóng & bụi gót chân", "Phình toàn thân ~3.2 block trong 8s (tự hạ ~2.4 nếu trần thấp, hủy không tốn Mana nếu vẫn vướng). Thu nhỏ sớm không reset hồi.", "Kiểm thể tích chứa hitbox trước; không xuyên trần.", 14.0, 220, "cu_hoa"),
            ("Chụp Trời", 6, "Trước ngực 0.25s", "Hai tay khép & bụi vuông", "Đón một projectile đơn giản trong 0.25s, bấm lại trong 2s để ném trả theo góc ngắm. Dạng to mở rộng cửa bắt.", "Không bắt beam, vùng phép hay chiêu boss đặc biệt; tối đa 1 vật.", 12.0, 120, "chup_troi"),
            ("Luân Thành", 12, "Lăn 10–13 block", "Cụm đá quét hai bên", "Thu người rồi lăn theo hướng ngắm; cua gấp mất đà, đụng tường dừng và có nhịp hồi. Mỗi mục tiêu trúng 1 lần.", "Không dùng cầu phát sáng; dạng to rộng hơn nhưng không bắt buộc.", 20.0, 160, "luan_thanh"),
            ("Phóng Đại Binh Khí", 20, "Theo loại vũ khí", "Cỡ phóng đại 1 nhịp", "Phóng đại vũ khí đang cầm trong 1 nhịp vung (Kiếm quạt / Thương hành lang / Rìu-Búa dập đất). Báo thiếu vũ khí trước khi tốn Mana.", "Hồi cỡ cũ sau đỉnh; không copy item.", 28.0, 220, "phong_dai_binh_khi"),
            ("Đại Hình", 28, "Thân ~8 block", "Bóng lớn & hơi vai", "Biến trực tiếp lên ~8 block trong 7s (không cần Cự Hóa). Gồng 1s, hơi áp mở màn, hao Mana duy trì, đi chậm.", "Cần không gian trần; không bất tử, không né lăn thường; tự thu nếu kẹt/hết Mana.", 45.0, 560, "dai_hinh"),
        ],
    },
    {
        "id": "sol_hat_nhan",
        "slug": "hat_nhan",
        "name": "Hạt Nhân",
        "themeColor": 0x9ED8FF,
        "passive": {
            "id": "sol_passive_hat_nhan",
            "name": "Hấp Lực (đề xuất)",
            "description": "Giảm nhẹ lực văng khi Vỏ Kìm chặn đúng đòn; không tăng tỷ lệ hấp thụ và không sinh thanh tích nhiệt.",
            "status": "COMPLETE",
        },
        "skills": [
            ("Đạn Hạch", 0, "Tầm 18 / bùng R2", "Lõi ngà + 3 hạt tro", "Bắn thẳng một đốm năng lượng theo ngắm; chạm mục tiêu hoặc tường bật quầng nhỏ.", "Không tạo vùng tồn tại, không đòi tích điểm.", 10.0, 45, "dan_hach"),
            ("Vỏ Kìm", 6, "Quanh thân ~2s", "Mảng kính tối rạn", "Bọc vỏ ngắn hấp thụ một đòn hợp lệ tới giới hạn; phần dư vẫn gây sát thương.", "Hết hạn tự tắt; không cần Đạn Hạch.", 16.0, 140, "vo_kim"),
            ("Thoát Áp", 12, "Quạt trước / lùi ≤3m", "Hai dải khí & bụi quạt", "Xả quạt áp lực về trước đẩy nhẹ, đồng thời lùi tối đa 3 block an toàn.", "Không xuyên tường, không i-frame.", 18.0, 120, "thoat_ap"),
            ("Quầng Xạ", 20, "Ngắm đất R6", "Viền lam + 2 nhịp lõi", "Đặt vùng ngắm đất, báo 0.65s rồi bung 2 nhịp cách 0.4s.", "Dư ảnh và tro ngoài mép không gây sát thương.", 30.0, 200, "quang_xa"),
            ("Tâm Bạo", 29, "Chân caster R20", "Co hạt → lặng → sóng 360°", "Khóa tâm tại chân người thi triển lúc bấm (không raycast ngắm). Gồng 1.2s, báo R20, đúng một sóng 360°.", "Di chuyển/bị ngắt trước khi bung thì hủy; không tự trúng, không phá map, không nhịp thứ 2.", 55.0, 580, "tam_bao"),
        ],
    },
    {
        "id": "sol_kiem_linh",
        "slug": "kiem_linh",
        "name": "Kiếm Linh",
        "themeColor": 0x8FA8C8,
        "passive": {
            "id": "sol_passive_kiem_linh",
            "name": "Thu Phong (đề xuất)",
            "description": "Tự áp sát nhặt đúng kiếm đang cắm giúp hồi nhẹ Mana/Stamina (có hồi nội bộ); gọi về từ xa không tính.",
            "status": "COMPLETE",
        },
        "skills": [
            ("Khai Kiếm", 0, "Tay trống / gọi về", "Chuôi ghép lưỡi thép", "Gọi thanh Kiếm Linh duy nhất vào tay trống (không đè đồ), hoặc thu hồi nếu đang bay/cắm.", "Một ID kiếm xuyên suốt tay/cắm/cất; không nhân đôi.", 8.0, 50, "khai_kiem"),
            ("Phi Kiếm", 5, "Tầm 20 block", "Vệt bạc mảnh", "Ném chính thanh kiếm đang cầm theo hướng ngắm, xuyên trúng kẻ địch và cắm ở bề mặt cuối.", "Đồng đội không nhặt thay; không sinh kiếm thứ hai.", 14.0, 80, "phi_kiem"),
            ("Bước Theo Lưỡi", 11, "4m cầm / ≤8m về kiếm", "Vệt bước thấp", "Đang cầm thì lướt–chém 4m; đang cắm thì lướt tới điểm trống an toàn tối đa 8m để thu kiếm.", "Chặn tường/lỗ trống thì hủy không tốn Mana.", 18.0, 110, "buoc_theo_luoi"),
            ("Kiếm Đỡ", 19, "Parry 0.25s", "Lắc lưỡi & 3 tia cứng", "Đưa sống kiếm ngang đón đòn hợp lệ trong 0.25s; trúng thì phản kích, hụt có nhịp khựng.", "Không miễn sát thương toàn bộ hay phản chiêu boss đặc biệt.", 14.0, 130, "kiem_do"),
            ("Kiếm Trận", 30, "Đường kính ~34 block", "3–4 làn kiếm ảnh", "Cắm kiếm thật tại tâm, báo 0.9s rồi phóng kiếm ảnh từ ngoài vào theo từng nhịp (chừa rãnh né ≥2m).", "Kiếm ảnh không rơi đồ; kết thúc/ngắt trả lại đúng thanh kiếm thật.", 52.0, 560, "kiem_tran"),
        ],
    },
    {
        "id": "sol_tu_cuc",
        "slug": "tu_cuc",
        "name": "Từ Cực",
        "themeColor": 0xD4824A,
        "passive": {
            "id": "sol_passive_tu_cuc",
            "name": "Hồi Mảnh (đề xuất)",
            "description": "Nhặt lại mảnh kim sau quãng bay hợp lệ giảm nhẹ phí lần đặt cực kế tiếp; không cộng dồn.",
            "status": "COMPLETE",
        },
        "skills": [
            ("Kim Châm", 0, "3 mảnh kim hẹp", "Cực A/B tạm", "Bắn bó 3 mảnh kim dừng tại tường; có thể đặt 1 cực tạm ở điểm chạm (tối đa 2 cực, 7s).", "Không găm block vĩnh viễn.", 10.0, 45, "kim_cham"),
            ("Đảo Cực", 6, "Quạt ngắn / bẻ tuyến", "2 nét cong đổi hướng", "Không cực vẫn tạo quạt mảnh kim ngắn. Có cực thì bẻ tuyến mảnh phép của mình qua cực.", "Không đảo đạn tùy ý của đối thủ hay cuốn đồ rơi.", 15.0, 90, "dao_cuc"),
            ("Vành Từ", 12, "Trước mặt ~2s", "Vành kim xoay cẳng tay", "Chặn tối đa 3 projectile hợp lệ hướng trước; mỗi lần chặn rụng một mảnh kèm tiếng keng.", "Không vô hiệu cận chiến hay phép vùng.", 18.0, 150, "vanh_tu"),
            ("Cầu Cực", 20, "Dài tối đa 14 block", "Mũi tên trục hai cực", "Đặt cặp cực tạm theo trục ngắm, báo mũi tên rồi phóng bó mảnh lao dọc nối hai cực.", "Chỉnh tuyến nếu đã có cực nhưng không tăng nhịp trúng.", 28.0, 180, "cau_cuc"),
            ("Thiết Triều", 29, "R16–18 (khe né 2–3m)", "2 cực + 3 dòng mảnh", "Dựng 2 cực tạm hai bên tâm chọn, tràn 2–3 dòng mảnh kim tuần tự xen khoảng rỗng né được.", "Không kéo toàn bộ mục tiêu như Trọng Lực.", 50.0, 520, "thiet_trieu"),
        ],
    },
    {
        "id": "sol_di_chat",
        "slug": "di_chat",
        "name": "Dị Chất",
        "themeColor": 0x7FA876,
        "passive": {
            "id": "sol_passive_di_chat",
            "name": "Lưu Mẫu (đề xuất)",
            "description": "Giữ mẫu vật liệu đã lưu sau khi thoát trận (không giữ buff lớp vỏ đang mặc).",
            "status": "COMPLETE",
        },
        "skills": [
            ("Lấy Mẫu", 0, "Tầm 4 block", "Vân leo lên cẳng tay", "Ghi mẫu Gỗ/Sắt/Kính từ block hợp lệ (mặc định Gỗ), không phá hay hút block.", "Chỉ lưu mẫu và nháy vỏ ngắn.", 8.0, 40, "lay_mau"),
            ("Tống Vỏ", 7, "5–8m tùy chất", "Mảnh Gỗ / Sắt / Kính", "Xả vỏ đang mặc (chưa mặc tự tạo vỏ Gỗ tạm): Gỗ dạt rộng, Sắt hẹp nặng, Kính nón mảnh.", "Xả xong mất vỏ; không trúng chồng.", 16.0, 110, "tong_vo"),
            ("Đổi Vỏ", 13, "Bọc thân 10s", "Overlay Gỗ/Sắt/Kính", "Mặc lớp đã chọn (Gỗ nhanh/kỵ lửa; Sắt bền/chậm; Kính giảm đạn/mỏng cận chiến).", "Mỗi lúc đúng một lớp; không đổi hitbox.", 18.0, 140, "doi_vo"),
            ("Truyền Vỏ", 20, "Đồng đội ≤8m / bản thân", "3 cụm mảnh bay tới", "Trao lớp vỏ mỏng đỡ một đòn cho đồng đội gần nhất trong 8m, hoặc tự bọc khi đi lẻ.", "Một người chỉ có một lớp.", 22.0, 180, "truyen_vo"),
            ("Song Chất", 30, "Luân phiên 8s / R11", "Báo đổi pha 0.5s", "Chọn 2 vật liệu luân phiên mỗi nhịp; mỗi lần chuyển pha phát xung mảnh vụn R10–12.", "Mỗi tick chỉ có đúng một bộ chỉ số hoạt động.", 48.0, 500, "song_chat"),
        ],
    },
    {
        "id": "sol_luat_an",
        "slug": "luat_an",
        "name": "Luật Ấn",
        "themeColor": 0x8C7AE6,
        "passive": {
            "id": "sol_passive_luat_an",
            "name": "Nhận Ấn (đề xuất)",
            "description": "Hiển thị biểu tượng trạng thái ấn của bản thân (chờ / đã kích); không đọc lén ngoài vùng.",
            "status": "COMPLETE",
        },
        "skills": [
            ("Ấn Qua Ranh", 0, "Đoạn ranh 6 block", "Vạch phấn ngà đứt đoạn", "Đặt ranh hữu hạn, báo 0.5s; địch tự băng qua chịu phạt nhẹ theo hồi riêng từng mục tiêu.", "Đứng yên trong vùng không tự kích; không ép đẩy để spam.", 12.0, 80, "an_qua_ranh"),
            ("Ấn Ra Đòn", 6, "Vùng R4", "Vòng khấc & đóng dấu", "Đặt vùng nhỏ; phạt khi địch bắt đầu đòn hợp lệ trong vùng mà không hủy động tác.", "Không đếm vung tay giả.", 16.0, 110, "an_ra_don"),
            ("Ấn Đổi Nấc", 12, "Đổi loại ấn", "4 góc tách rồi đóng", "Đổi ấn đang có sang kiểu luật kia (chưa có thì tự dựng ấn cơ bản) mà không reset hạn phạt.", "Không dùng để double hit.", 14.0, 100, "an_doi_nac"),
            ("Giao Luật", 20, "Hai vùng luật độc lập", "Hai ký hiệu rõ khoảng", "Đặt đồng thời 2 vùng Qua Ranh và Ra Đòn; phần giao không phạt hai lần cho cùng sự kiện.", "Không tô thành một vòng đồng nhất.", 28.0, 200, "giao_luat"),
            ("Bàn Luật Ba Cửa", 29, "Sân R18, 3 lối ≥3m", "2 cửa luật + 1 cửa mở", "Mở sân rộng có 2 cửa luật khác nhau và 1 cửa luôn an toàn. Mất niệm hoặc rời xa là ngừng.", "Boss chịu hiệu ứng giới hạn, không khóa phase.", 52.0, 560, "ban_luat_ba_cua"),
        ],
    },
    {
        "id": "sol_doi_no",
        "slug": "doi_no",
        "name": "Dời Nợ",
        "themeColor": 0xC86442,
        "passive": {
            "id": "sol_passive_doi_no",
            "name": "Sổ Nợ (đề xuất)",
            "description": "Đồng hồ nợ nhỏ hiển thị số sắp trả ở nhịp kế; không tăng giảm sát thương.",
            "status": "COMPLETE",
        },
        "skills": [
            ("Khất Đòn", 0, "Thế thủ ~1s", "Vòng nứt đồng đỏ", "Hoãn phần hữu hạn sát thương qua giáp vào 3 nhịp nợ; phần còn lại chịu ngay.", "Lưu NBT — không xóa nợ bằng thoát game, đổi bộ hay giáp.", 12.0, 120, "khat_don"),
            ("Trả Dần", 7, "Chia 6 nhịp ngắn", "Đốt sáng giảm dần", "Có nợ thì chia nhỏ thành nhiều nhịp trả hơn (không giảm tổng). Không nợ nhận trụ kháng stagger ngắn.", "Không tạo nợ ảo khi nợ bằng 0.", 14.0, 140, "tra_dan"),
            ("Bù Nợ", 13, "Cận chiến 4 block", "Vết rạn chạy từ vai", "Phản kích đỡ–trả; trúng đúng nguồn gây nợ còn tồn tại sẽ hoàn một phần nhỏ có trần.", "Không hồi HP, không chuyển nợ sang mục tiêu khác.", 18.0, 150, "bu_no"),
            ("Chia Gánh", 21, "Co-op ≤8m / solo 2 nhịp", "Hai vạch thời điểm", "Co-op hoãn hộ phần đòn sắp tới của đồng đội thành nợ của mình; solo tạo 2 cửa sổ hoãn nối nhau.", "Không truyền dây chuyền; chung trần nợ.", 26.0, 220, "chia_ganh"),
            ("Đáo Hạn", 30, "Xung R16–18", "Vòng nứt mở rộng", "Báo 0.75s rồi phát xung rộng dùng được ngay cả khi nợ = 0; nợ đang giữ cộng bonus nhỏ có trần.", "Không xóa nợ hay hồi máu; lịch trả nợ vẫn tiếp tục.", 48.0, 520, "dao_han"),
        ],
    },
]


def _make_png(path: Path, size: int, painter):
    from PIL import Image, ImageDraw
    img = Image.new("RGBA", (size, size), (0, 0, 0, 0))
    draw = ImageDraw.Draw(img)
    painter(draw, size)
    path.parent.mkdir(parents=True, exist_ok=True)
    img.save(path, "PNG")


def _rgb(c: int, a: int = 255):
    return ((c >> 16) & 255, (c >> 8) & 255, c & 255, a)


def generate_v3_assets():
    try:
        from PIL import Image, ImageDraw
    except ImportError:
        print("WARN: Pillow not available; skipping V3 PNG generation")
        return

    ICON_DIR.mkdir(parents=True, exist_ok=True)
    v3_dir = TEX_ROOT / "v3"
    v3_dir.mkdir(parents=True, exist_ok=True)

    # 35 crisp 16x16 pixel-nearest icons
    for pw in V3_POWERS:
        col = pw["themeColor"]
        dark = (((col >> 16) & 255) // 3, ((col >> 8) & 255) // 3, (col & 255) // 3, 255)
        mid = _rgb(col, 255)
        hi = (min(255, ((col >> 16) & 255) + 70), min(255, ((col >> 8) & 255) + 70), min(255, (col & 255) + 70), 255)
        for idx, sk in enumerate(pw["skills"]):
            sid = f"sol_{sk[8]}"
            def paint_icon(d, s, idx=idx, dark=dark, mid=mid, hi=hi):
                d.rectangle([1, 1, 14, 14], fill=(16, 14, 20, 230), outline=dark)
                if idx == 0:
                    d.rectangle([5, 5, 10, 10], fill=mid, outline=hi)
                    d.point([(6, 6), (9, 6)], fill=(255, 255, 255, 255))
                elif idx == 1:
                    d.ellipse([3, 3, 12, 12], outline=mid, width=2)
                    d.line([4, 11, 11, 4], fill=hi, width=1)
                elif idx == 2:
                    d.polygon([(3, 12), (8, 3), (13, 12)], fill=mid, outline=hi)
                elif idx == 3:
                    d.rectangle([2, 6, 13, 9], fill=mid, outline=hi)
                    d.rectangle([6, 2, 9, 13], fill=mid, outline=hi)
                else:
                    d.ellipse([2, 2, 13, 13], fill=dark, outline=hi)
                    d.ellipse([5, 5, 10, 10], fill=mid, outline=(255, 255, 255, 255))
            _make_png(ICON_DIR / f"{sid}.png", 16, paint_icon)

    # V3 particle / decal textures
    _make_png(v3_dir / "nuclear_core_32.png", 32, lambda d, s: (
        d.ellipse([2, 2, 29, 29], fill=(158, 216, 255, 90)),
        d.ellipse([6, 6, 25, 25], fill=(220, 240, 255, 180)),
        d.ellipse([10, 10, 21, 21], fill=(255, 252, 240, 255)),
    ))
    _make_png(v3_dir / "nuclear_ring_64.png", 64, lambda d, s: (
        d.arc([3, 3, 60, 60], 10, 80, fill=(158, 216, 255, 230), width=4),
        d.arc([3, 3, 60, 60], 100, 170, fill=(240, 248, 255, 255), width=3),
        d.arc([3, 3, 60, 60], 190, 260, fill=(158, 216, 255, 230), width=4),
        d.arc([3, 3, 60, 60], 280, 350, fill=(240, 248, 255, 255), width=3),
    ))
    _make_png(v3_dir / "nuclear_ash_16.png", 16, lambda d, s: (
        d.rectangle([3, 3, 12, 12], fill=(180, 188, 198, 210), outline=(96, 104, 118, 255)),
    ))
    _make_png(v3_dir / "pole_a.png", 16, lambda d, s: (
        d.polygon([(8, 2), (14, 14), (2, 14)], fill=(212, 130, 74, 245), outline=(255, 214, 160, 255)),
    ))
    _make_png(v3_dir / "pole_b.png", 16, lambda d, s: (
        d.rectangle([2, 2, 13, 13], fill=(104, 136, 156, 245), outline=(196, 224, 240, 255)),
        d.rectangle([6, 6, 9, 9], fill=(40, 56, 68, 255)),
    ))
    _make_png(v3_dir / "seal_cross.png", 16, lambda d, s: (
        d.line([2, 8, 5, 8], fill=(240, 232, 210, 255), width=2),
        d.line([10, 8, 14, 8], fill=(240, 232, 210, 255), width=2),
        d.line([8, 2, 8, 14], fill=(140, 122, 230, 255), width=2),
    ))
    _make_png(v3_dir / "seal_attack.png", 16, lambda d, s: (
        d.ellipse([2, 2, 13, 13], outline=(240, 232, 210, 255), width=2),
        d.line([4, 4, 11, 11], fill=(140, 122, 230, 255), width=2),
    ))
    _make_png(v3_dir / "seal_safe.png", 16, lambda d, s: (
        d.rectangle([4, 2, 11, 14], outline=(190, 240, 200, 255), width=2),
        d.rectangle([6, 5, 9, 13], fill=(120, 210, 150, 90)),
    ))
    _make_png(v3_dir / "debt_ring.png", 32, lambda d, s: (
        d.ellipse([3, 3, 28, 28], outline=(200, 100, 66, 235), width=3),
        d.line([15, 2, 18, 8], fill=(255, 210, 175, 255), width=2),
        d.line([26, 15, 20, 18], fill=(40, 22, 18, 255), width=2),
    ))

    # 32x32 Kiem Linh spirit sword item texture + model
    sword_tex = ROOT / "resources" / "assets" / "solrpg" / "textures" / "item" / "kiem_linh_sword.png"
    def paint_sword(d, s):
        # Diagonal slender steel blade (dark spine, silver edge, pale cyan rim)
        for i in range(18):
            x, y = 10 + i, 21 - i
            d.rectangle([x, y, x + 2, y + 1], fill=(48, 56, 68, 255))
            d.point([(x + 1, y - 1), (x + 2, y - 1)], fill=(196, 210, 226, 255))
            d.point([(x + 2, y)], fill=(138, 198, 238, 255))
        # Guard
        d.line([6, 18, 14, 26], fill=(116, 130, 150, 255), width=2)
        d.line([7, 19, 13, 25], fill=(168, 214, 244, 255), width=1)
        # Hilt & pommel
        d.line([4, 27, 9, 22], fill=(42, 46, 56, 255), width=2)
        d.rectangle([2, 27, 4, 29], fill=(160, 206, 240, 255))
    _make_png(sword_tex, 32, paint_sword)

    sword_model = ROOT / "resources" / "assets" / "solrpg" / "models" / "item" / "kiem_linh_sword.json"
    sword_model.parent.mkdir(parents=True, exist_ok=True)
    sword_model.write_text(json.dumps({
        "parent": "minecraft:item/handheld",
        "textures": {"layer0": "solrpg:item/kiem_linh_sword"}
    }, indent=2), encoding="utf-8")


def build_registry():
    passives = parse_passives()
    powers_order = []
    powers_map = {}

    with CSV_PATH.open("r", encoding="utf-8-sig", newline="") as f:
        reader = csv.DictReader(f)
        for row in reader:
            pname = row["Năng lực"].strip()
            pslug = slugify(pname)
            pid = f"sol_{pslug}"
            if pid not in powers_map:
                powers_order.append(pid)
                powers_map[pid] = {
                    "id": pid,
                    "slug": pslug,
                    "name": pname,
                    "themeColor": POWER_COLORS.get(pname, 0xD8C496),
                    "awakeningPool": True,
                    "passive": passives.get(pslug, {
                        "id": f"sol_passive_{pslug}",
                        "name": "Chưa rõ",
                        "description": "",
                        "status": "DATA_REGISTERED",
                    }),
                    "skills": [],
                }
            skills = powers_map[pid]["skills"]
            slot = len(skills)
            sname = row["Chiêu"].strip()
            sslug = slugify(sname)
            sid = f"sol_{sslug}"
            unlock_level = int(row["Cấp"].strip())
            is_cut = pslug == "cat_khong_gian"
            is_grav = pslug == "trong_luc"
            if is_cut:
                mana = CUT_MANA_BY_SLOT[slot]
                cd_ticks = CUT_CD_BY_SLOT[slot]
            elif is_grav:
                mana = GRAV_MANA_BY_SLOT[slot]
                cd_ticks = GRAV_CD_BY_SLOT[slot]
            else:
                mana = DEFAULT_MANA_BY_SLOT[min(slot, 4)]
                cd_ticks = DEFAULT_CD_BY_SLOT[min(slot, 4)]
            status = "COMPLETE"

            extra_raw = (row.get("Tài nguyên bổ sung V8") or "").strip()
            extra_tex = [x.strip() for x in extra_raw.split(";") if x.strip()]

            def to_rl(rel: str) -> str:
                if not rel:
                    return ""
                if rel.startswith("textures/"):
                    return "textures/solmagic/" + rel[len("textures/"):]
                return rel

            skills.append({
                "id": sid,
                "slug": sslug,
                "slot": slot,
                "name": sname,
                "unlockLevel": unlock_level,
                "impactRange": row["Phạm vi tác động (block)"].strip(),
                "visualRange": row["Phạm vi hình riêng (block)"].strip(),
                "effect": row["Hiệu ứng"].strip(),
                "mechanics": row["Cơ chế và giới hạn"].strip(),
                "manaCost": mana,
                "cooldownTicks": cd_ticks,
                "status": status,
                "texturePrimary": to_rl(row["Texture chính/tham chiếu"].strip()),
                "textureSecondary": to_rl(row["Atlas chung hoặc lớp phụ V8"].strip()),
                "textureExtras": [to_rl(x) for x in extra_tex],
                "icon": f"solrpg:textures/solmagic/icons/{sid}.png",
            })

    powers = [powers_map[pid] for pid in powers_order]
    for pw in V3_POWERS:
        v3_skills = []
        for idx, (sname, ulv, ir, vr, eff, mech, mana, cd_t, sslug) in enumerate(pw["skills"]):
            sid = f"sol_{sslug}"
            v3_skills.append({
                "id": sid,
                "slug": sslug,
                "slot": idx,
                "name": sname,
                "unlockLevel": ulv,
                "impactRange": ir,
                "visualRange": vr,
                "effect": eff,
                "mechanics": mech,
                "manaCost": mana,
                "cooldownTicks": cd_t,
                "status": "COMPLETE",
                "texturePrimary": "",
                "textureSecondary": "",
                "textureExtras": [],
                "icon": f"solrpg:textures/solmagic/icons/{sid}.png",
            })
        powers.append({
            "id": pw["id"],
            "slug": pw["slug"],
            "name": pw["name"],
            "themeColor": pw["themeColor"],
            "awakeningPool": False,
            "passive": pw["passive"],
            "skills": v3_skills,
        })
    total_skills = sum(len(p["skills"]) for p in powers)
    complete_skills = sum(1 for p in powers for s in p["skills"] if s["status"] == "COMPLETE")
    complete_passives = sum(1 for p in powers if p["passive"]["status"] == "COMPLETE")

    reg = {
        "schema": "sol.magic.v8.registry",
        "counts": {
            "powers": len(powers),
            "skills": total_skills,
            "passives": len(powers),
            "completeSkills": complete_skills,
            "dataRegisteredSkills": total_skills - complete_skills,
            "completePassives": complete_passives,
        },
        "powers": powers,
    }
    OUT_JSON.parent.mkdir(parents=True, exist_ok=True)
    OUT_JSON.write_text(json.dumps(reg, ensure_ascii=False, indent=2), encoding="utf-8")
    return reg


def main():
    generate_v3_assets()
    reg = build_registry()
    print(f"Generated {OUT_JSON}")
    print(f"Counts: {reg['counts']}")



if __name__ == "__main__":
    main()
