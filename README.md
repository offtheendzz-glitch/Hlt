# ENDMC-Ranks 1.0.0

Plugin chỉ xử lý phần HIỂN THỊ màu sắc. LuckPerms vẫn quản lý rank, permission,
inheritance và quyền lợi như bình thường.

## Yêu cầu
- Paper server có Java 25 (theo cấu hình build hiện tại)
- LuckPerms (khuyến nghị)
- PlaceholderAPI (để cung cấp placeholder cho TAB)
- TAB plugin (nếu muốn hiện trong TAB list)

## Build
Mở terminal tại thư mục project và chạy:

```bash
gradle build
```

JAR đầu ra: `build/libs/ENDMC-Ranks-1.0.0.jar` (tên có thể theo cấu hình Gradle).

## Cấu hình gradient
Trong `plugins/ENDMC-Ranks/config.yml`, sửa mã HEX ở `ranks.<group>.prefix`
và `ranks.<group>.name`. Ví dụ `#FFB3B3` là màu nhạt, `#FF0000` là màu đậm.
MiniMessage `<gradient:#MÀU_NHẠT:#MÀU_ĐẬM>...</gradient>` sẽ tô chuyển sắc từng ký tự.

## TAB
Trong cấu hình TAB, có thể dùng:

```yaml
tabprefix: "%endmcranks_prefix% "
tagprefix: "%endmcranks_prefix% "
customtabname: "%endmcranks_name%"
```

Cấu trúc chính xác phụ thuộc file config TAB bạn đang dùng. Nếu TAB không parse
chuỗi RGB/legacy trả về từ PlaceholderAPI, cần bật hỗ trợ RGB/hex trong TAB.

## HLT
Plugin không đọc database/API riêng của HLT. Nó lấy placeholder HLT hiện có qua
PlaceholderAPI. Mặc định đang dùng `%hlt_tier_color%` và `%hlt_tier%` theo cấu hình
HLT đã trao đổi trước đó. Có thể sửa `hlt.format` nếu placeholder thực tế khác.

## Chat
`settings.chat-format-enabled: true` bật format chat cơ bản. Nếu server đang dùng
EssentialsChat, VentureChat hoặc plugin chat khác, tắt mục này để tránh hai plugin
cùng định dạng chat; sau đó dùng `%endmcranks_prefix%`, `%endmcranks_name%` và
`%endmcranks_hlt%` trong plugin chat đó.

## Lưu ý tương thích
`AsyncPlayerChatEvent` là API chat Bukkit legacy. Với server/plugin chat dùng Paper
Adventure ChatRenderer, nên chuyển phần chat sang `io.papermc.paper.event.player.AsyncChatEvent`
để tránh xung đột. Hãy test trên bản sao server trước khi cài vào server chính.
