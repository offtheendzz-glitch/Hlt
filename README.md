# ENDMC Gradient 1.1.0

Plugin hien thi prefix va ten gradient theo primary group LuckPerms. Khong thay doi rank, permission hay quyen loi LuckPerms. HLT doc placeholder nhu cu.

## Yeu cau
- Paper API phu hop voi server va Java 25 (toolchain trong project).
- LuckPerms 5.4 API.
- PlaceholderAPI 2.11.6.
- TAB va LPC neu muon dung placeholder tren cac giao dien do.

## PlaceholderAPI
- `%endmcgradient_prefix%` / `%endmcgradient_tagprefix%`: prefix gradient.
- `%endmcgradient_name%` / `%endmcgradient_tagname%`: ten gradient.
- `%endmcgradient_group%`: primary group LuckPerms.
- `%endmcgradient_hlt%`: HLT format trong config.

## LPC
De `settings.chat-format-enabled: false` vi LPC dang quan ly chat. Trong `plugins/LPC/config.yml`, giu duy nhat mot dong `chat-format`:

```yaml
chat-format: "%endmcgradient_prefix% %endmcgradient_name% %hlt_display%&8 » &f{message}"
```

Neu placeholder gradient chua hien thi, chay `/papi parse me %endmcgradient_prefix%` va `/papi parse me %endmcgradient_name%`. Khong xoa `{prefix}{name}` khoi format cu cho den khi hai placeholder tren tra ve dung ket qua.

## TAB
Co the dung `%endmcgradient_tagprefix%` cho `tagprefix` va `%endmcgradient_tagname%` cho `customtagname` neu TAB version cua ban ho tro custom nametag. Gradient tren ten phia tren dau can TAB nametag mode tuong thich; placeholder don thuan khong tu bat che do do.

## Build
GitHub Actions build voi JDK 25 va Gradle 9.2.1. JAR dau ra: `build/libs/ENDMC-Gradient-1.1.0.jar`.

## Luu y
Source package nay chua duoc compile/test tren server ENDMC. Build bang GitHub Actions truoc khi cai dat.
