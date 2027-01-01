# MyTV · 家庭电视订阅

在 TVBox 的「设置 → 配置地址」或「点播接口」填写下面的地址并刷新。选择首页站点「量子影视」或「非凡影视」即可搜索和选片。旧版配置的「家庭影院」仍保留为短片测试站。

```text
https://raw.githubusercontent.com/voribot/MyTV/main/config.json
```

## 点播

- **量子影视**为首选，**非凡影视**为备用。两个站点选自小马影视配置中列出的 JSON 数据接口，只取 m3u8 线路。支持分类、搜索、详情和选集。未加载第三方 JAR 或解析脚本。
- 如果点播页仍显示「我的片单」，请在首页选择站点，切换到「量子影视」。一些版本会记住上次打开的站点。看到空白时，请检查是否把综合配置填到了只接收直播清单的输入框。
- 搜索有结果但播放出错时，可在另一站重新搜索同一片名。部分影片的上游地址返回 403 或 404。目录数量不代表可播片数。第三方站点的目录及播放服务由各自运营方维护，可能有广告或不适合儿童的内容。请按授权范围使用。
- 「家庭影院 → 我的片单 → 选集」保留三部开放授权短片和一段测试视频。它单独读取 [movies.json](./movies.json)，仅用于验证基础播放，不提供搜索。

## 直播

- **家庭直播**保留原来的 17 个央视频道和 36 个卫视频道。
- **卫视备用和地方台**提供 36 条补充线路，含卫视备用、地方影视、少儿等。打开直播后切换直播源即可。第二条浙江卫视标示为「②」。部分客户端只读取第一份清单，这时可用下列合并 TXT。
- 在本次测试网络下，补充线路连续三轮返回了 MPEG-TS 分片头，且直播序号递增。测试并未验证每个台标、全天稳定性或电视解码。补充线路来自小马与小林配置中的公开清单，以及公开频道目录。地方台标注另参考 [公开频道表](https://github.com/chuanzhuo/blog/blob/main/tvm.txt)。

| 文件 | 用途 |
| --- | --- |
| [config.json](https://raw.githubusercontent.com/voribot/MyTV/main/config.json) | 电视使用的主配置 |
| [live.m3u](https://raw.githubusercontent.com/voribot/MyTV/main/live.m3u) | 原有央视与卫视 |
| [live-backup.m3u](https://raw.githubusercontent.com/voribot/MyTV/main/live-backup.m3u) | 备用线路和新增频道 |
| [live.txt](https://raw.githubusercontent.com/voribot/MyTV/main/live.txt) | 两份清单合并的 TXT，供只接受单一地址的旧版使用 |
| [config-local.json](./config-local.json) | 支持相对路径的客户端可从同一目录读取三份本地清单 |

## 更新办法

修改对应的 M3U 并同步维护合并的 TXT。每个频道一行名称与分组，下一行放直播直链。静态片单在 `movies.json` 的 `vod_play_url` 中维护，每项按 `片名$直链` 编写，多个选集用英文 `#` 分隔。更换搜索站点时同时更新两份配置的 `sites`。仓库公开，请勿提交账号、Cookie、私人令牌或签名链接。

在电视上刷新配置并切换站点。若界面仍是旧版，退出后重新打开应用，或在同一网络下核对总配置中能否看到「量子影视」。

## 直播来源和测试说明

频道地址参考 [TVBox_live](https://github.com/Supprise0901/TVBox_live/blob/main/live.txt)、[TV1](https://github.com/xiongjian83/TV1/blob/master/output/ipv4/result.m3u)、[iptv-sources](https://github.com/best-fan/iptv-sources/blob/main/cn_all.m3u8) 等公开目录。仅收录更新时可读取 HLS 清单、视频分片有响应的地址。台名依据公开目录标注。可用性受网络、地区、播出安排和上游服务影响。这份清单手动维护，没有附带节目预告或录制内容。

补充参考 [iptv-org](https://github.com/iptv-org/iptv)、[小马](https://szyyds.cn/tv/x.json) 与 [小林](https://github.com/xiaolinshao/linshao/blob/main/1.json) 公开清单。

## 格式参考与演示来源

- [影视配置说明](https://github.com/HerbertHe/FongMi-TV/blob/fongmi/docs/CONFIG.md) · [相对路径处理](https://github.com/HerbertHe/FongMi-TV/blob/fongmi/app/src/main/java/com/fongmi/android/tv/api/Decoder.java) · [点播请求逻辑](https://github.com/HerbertHe/FongMi-TV/blob/fongmi/app/src/main/java/com/fongmi/android/tv/api/SiteApi.java)
- [GitHub 的 Raw 按钮说明](https://docs.github.com/zh/repositories/working-with-files/using-files/viewing-and-understanding-files)
- [hls.js 测试流](https://github.com/video-dev/hls.js/blob/master/demo/basic-usage.html) · [MDN 的 MP4 示例](https://developer.mozilla.org/en-US/docs/Web/HTML/Reference/Elements/video)
- [Big Buck Bunny](https://peach.blender.org/about/) © 2008 Blender Foundation / www.bigbuckbunny.org，采用 [CC BY 3.0](https://creativecommons.org/licenses/by/3.0/) 授权。模板仅引用外部测试网址，未打包视频、第三方插件或解析服务。

- [Sintel](https://durian.blender.org/) © 2010 和 [Tears of Steel](https://mango.blender.org/about/) © 2012 Blender Foundation / www.blender.org，采用 [CC BY 3.0](https://creativecommons.org/licenses/by/3.0/) 授权。链接为 THEOplayer 和 Unified Streaming 的公开演示流。
