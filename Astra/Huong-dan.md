# Astra • Thái Dương

## Chọn đúng nhánh

- sol-Astra.zip dùng checkout Eclipse/dist096, 0.9.6-alpha. Chơi tiếp chiến dịch sol. Bản này có 8 Ấn cần câu cà rốt. Giữ nguyên seal0–7, key0–7, cơ chế đánh dấu và boss. CMD 63819 dự phòng, không có 14 tuyến nội vùng trong checkout. Sao Kim dùng Netherite Monstrosity, Hải Vương dùng Leviathan, Mặt Trời dùng Ignis. Lõi thay hình và tên phần thưởng dawn.
- ashes-Astra.zip dùng đúng baseline 0.6.2-alpha. Chọn bản này nếu cần 22 tuyến Ấn kèn, Leviathan ở Sao Kim và Arbiter ở Mặt Trời. Cấp Lõi một lần qua c9/award. Không chuyển save giữa hai nhánh.
- Hai bảng TSV đi kèm ghi model, vật phẩm, tag và CMD. Số 1–8 lần lượt là Thủy, Kim, Hỏa, Mộc, Thổ, Thiên Vương, Hải Vương, Trái Đất. 11–17 và 21–27 là hai nhóm tuyến nội vùng của bảy chương đầu.

## Cài đặt và chơi

Import một ZIP bằng CurseForge → Minecraft → Import. Dùng Java 21, Minecraft 1.21.1 và NeoForge 21.1.265. Mỗi người vào Options → Resource Packs, bật Astra.zip ở trên các gói thay model vật phẩm, bấm Done. Máy chủ dùng cùng phiên bản datapack Paxi với người chơi. Không cần shader.

Cầm Tinh Cầu đúng sao ở tay chính. Dùng /trigger nap set 99 để xem số đã nạp và tọa độ còn thiếu. Với sol, tọa độ bắt đầu bằng ~ tính từ marker hub, bấm chuột phải vào cổng tương ứng. Với ashes, về Tu viện bằng /trigger ho_so set 12. Đứng trong bán kính 4 block quanh tọa độ bệ và bấm dòng tên hoặc dùng /trigger nap set 1 cho Sao Thủy, thay 1 bằng số bệ. Bản ashes cần cầm đúng chìa khi đi từ Tu viện. Đủ 8 sẽ sang Mặt Trời. Trạng thái riêng của từng người nằm trong tag ast1–ast8 và ast_sun, dựa vào tiến độ td hoặc hs_stage. Đèn có sẵn là trang trí chung theo chương. Xem số nạp cá nhân trong chat. Không tạo item_display chung.

## Nâng cấp và hoàn tác

Thoát game, dừng server rồi sao lưu cả instance, world, playerdata, data và advancements. Import vào hồ sơ mới. Chỉ chép bản sao world cùng nhánh vào saves. Không thay options.txt của hồ sơ cũ. Lần đầu vào, td từ 80 hoặc hs_stage từ 9 của bản cũ sẽ giữ quyền vào Mặt Trời. Tài khoản đã mở được hiển thị tương đương 8/8.

- Cầm riêng một Huy hiệu cũ và chạy /trigger nap set 98. Cần đã qua chương và chưa nạp. Bản ashes kiểm tên gốc cùng lore gốc, bản sol kiểm tag medal. Giấy đổi tên bằng đe không đủ điều kiện.
- Cầm chìa hoặc Ấn cũ chưa có CMD và dùng /trigger nap set 99. Chỉ sửa CMD khi đúng tag. Vật cũ vẫn dùng được nếu bỏ qua bước này.
- Mất Tinh Cầu thì dùng /trigger nap set 11 đến 18 tương ứng bệ 1 đến 8. Không cần đấu lại. Bản ashes dùng 21 đến 28 để xin lại chìa của chương hiện tại đã thắng. Bản sol dùng /trigger tdmenu set 7. Cất đồ ngoài túi vẫn có thể xin lại, nhưng mỗi bệ chỉ ghi một lần.
- Hoàn tác bằng cách đóng game và phục hồi toàn bộ bản sao trước nâng cấp cùng modpack cũ. Không mở world đã ghi dữ liệu mới bằng phiên bản cũ.
## Nghiệm thu trên bản sao

Đã chạy client Java 21, Minecraft 1.21.1, NeoForge 21.1.265, không dùng shader pack, với server tích hợp. Dùng bộ mod thử cục bộ và probe riêng, không đóng gói probe. Ảnh trong Anh là PNG nguyên bản từ client. Không chép save vào ZIP.

- Cả hai ZIP qua kiểm tra CRC, manifest giữ danh sách mod, ID quest giữ nguyên, 19 model có texture và override. Đã rà model carrier trong các JAR cục bộ. solrpg.jar có echo_shard 801–809, đã gộp và đặt ngưỡng trả về model thường. Pack bên thứ ba ưu tiên cao hơn có thể che model.
- Strata trên sol đã thử chìa sai, nâng chìa cũ và qua cổng. Đã gọi hàm nạp trong client, kiểm 7/8, 8/8, sol:nhat và tải lại world. Ảnh sol.png có giấy CMD 63809 vẫn là giấy. drop.png dùng thực thể vật phẩm thả tạo bằng lệnh.
- SecondSeed trên ashes đã thử chuyển giấy cũ, thêm CMD cho kèn giữ instrument, gọi nav/use tạo waypoint và khoảng cách, từ chối chìa sai, dùng chìa cũ sang unbound:mercury, xin lại Tinh Cầu, kiểm tra cấp Lõi một lần khi gọi award hai lần. 19.png dùng lệnh cấp trực tiếp để đối chiếu hình. nav.png ghi lại khoảng cách, sun.png là Tu viện trong unbound:low_sun.
- Dùng lệnh dựng trạng thái và gọi hàm thắng. Chưa chơi xuyên suốt các trận boss, chưa xác nhận chuột phải và âm thanh cả 22 tuyến, cột sáng tại đích từng tuyến, co-op đồng thời, người vào muộn, FPS hoặc import từ ứng dụng CurseForge. Môi trường thử ashes thiếu một số mod phụ nên có cảnh báo item quest thiếu. Lần thử thiếu Unbound không dịch chuyển được, đã thêm Unbound và GeckoLib rồi thử lại. Không thay mod trong manifest.
- Lượt thử cuối ashes đã lấy lại từng Tinh Cầu và dùng /trigger nap tại cả tám tọa độ. Các mốc 1–8 khớp, 7/8 bị chặn ở archive, 8/8 đến unbound:low_sun.
- Ảnh first-person.png có Tinh Cầu ở thanh nhanh nhưng không thấy model cầm tay trong góc nhìn thứ nhất. Chưa xác định nguyên nhân. Hình trên nhân vật trong túi đồ và vật thả đã hiển thị.
