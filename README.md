# ENDMC Gradient

Plugin mở rộng màu chat cho LPC 3.7.2, lấy prefix/primary group từ LuckPerms và render bằng Adventure MiniMessage.

## Yêu cầu
- Paper 1.21.11, Java 25
- LuckPerms 5.x
- LPC 3.7.2

## Build
```bash
gradle clean build
```
JAR: `build/libs/ENDMC-Gradient-1.0.0.jar`

## Cài đặt
1. Giữ `LPC-3.7.2.jar` và LuckPerms.
2. Chép `ENDMC-Gradient-1.0.0.jar` vào `plugins/`.
3. Khởi động server để tạo `plugins/ENDMC-Gradient/config.yml`.
4. Chỉnh màu trong config rồi chạy `/endmcgradient reload`.

## Cấu hình màu
Dùng cú pháp MiniMessage:
- Màu đơn: `<#FF1744>text</#FF1744>`
- Gradient: `<gradient:#FF1744:#A855F7>text</gradient>`
- Đậm: `<bold>text</bold>`

Có thể cấu hình riêng theo primary group trong `groups:`.

## Lưu ý kỹ thuật
LPC 3.7.2 dùng `LegacyComponentSerializer` để parse format chat; serializer này không hiểu tag MiniMessage `<gradient>`. Vì vậy addon đăng ký renderer ở MONITOR để thay phần trình bày cuối cùng bằng Adventure Components. LPC vẫn được cài và LuckPerms vẫn là nguồn prefix/group. Hãy thử trên server test trước khi đưa lên server chính.

Addon hiện dùng prefix của LuckPerms và tên Minecraft. Các metadata `username-color`/`message-color` hiện có trong LPC không được đọc lại vì chúng là legacy color string; màu được quản lý tập trung trong config ENDMC Gradient.


## Rank gradients

The default config includes gradients for `owner`, `king`, `legend`, `hero`, `elite`, `mvpplus`, `mvp`, `vipplus`, `vip`, and `default`. The group key must match the LuckPerms primary group (lowercase). Edit `plugins/ENDMC-Gradient/config.yml`, then run `/endmcgradient reload` or restart. This plugin supplies the final chat renderer; TAB remains responsible for tablist, nametag, and scoreboard.
