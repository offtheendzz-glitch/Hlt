# ENDMC Gradient 1.0.0

Plugin riêng để hiển thị gradient cho rank prefix và tên người chơi. LuckPerms vẫn là nguồn quản lý group, prefix/meta, permission, inheritance và quyền lợi; plugin này không cấp hoặc sửa quyền. HLT được giữ nguyên, chỉ đọc placeholder HLT qua PlaceholderAPI.

## Yêu cầu
- Paper 26.3 build tương thích, Java 25
- LuckPerms (khuyến nghị/bắt buộc để lấy primary group)
- PlaceholderAPI (để dùng placeholder trong TAB và plugin chat)

## Build
GitHub Actions sẽ build JAR tự động khi push lên GitHub. Có thể build cục bộ bằng Gradle 9+ và JDK 25:

```bash
gradle build
```

JAR: `build/libs/ENDMC-Gradient-1.0.0.jar`.

## Gradient
Sửa `plugins/ENDMC-Gradient/config.yml`, tại `ranks.<group>.prefix` và `ranks.<group>.name`. Ví dụ:

```yaml
owner:
  prefix: "<gradient:#FFB3B3:#FF0000><bold>[OWNER]</bold></gradient>"
  name: "<gradient:#FFD6D6:#FF4545>%player%</gradient>"
```

Màu đầu/cuối là HEX tự chọn. Prefix và tên có gradient riêng. Group lấy từ primary group LuckPerms.

## TAB
Sau khi cài PlaceholderAPI và plugin, dùng các placeholder này trong cấu hình TAB:

- `%endmcgradient_prefix%`
- `%endmcgradient_name%`

Ví dụ cấu hình phần tab prefix/name theo cấu trúc TAB hiện tại của bạn. Đảm bảo TAB bật hỗ trợ RGB/hex.

## Chat
Mặc định `settings.chat-format-enabled: false` để không tranh quyền định dạng với plugin chat đang cài. Trong format của plugin chat, dùng `%endmcgradient_prefix%` và `%endmcgradient_name%`. Nếu không có plugin chat khác, có thể bật `chat-format-enabled: true`.

## HLT
Không sửa hay thay thế HLT. Placeholder mặc định: `%hlt_tier_color%` và `%hlt_tier%`. Plugin cung cấp thêm `%endmcgradient_hlt%` để dùng trong TAB/chat.

## Lệnh
- `/endmcgradient reload`
- `/endmcgradient preview`

Permission quản trị: `endmcgradient.admin` (mặc định OP).
