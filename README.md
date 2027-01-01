# MyTV · 家庭电视订阅

将这个地址保存到 TVBox 的「设置 → 配置地址」或「点播接口」。原来的直播地址可以保留。

```text
https://raw.githubusercontent.com/voribot/MyTV/main/config.json
```

## 找一部剧

在搜索页选择「全部站点」或勾选新增的「魔都影视」和「IK 影视」。只在某个站点内搜索时，先切换到对应站点。输入 **大明王朝1449**，选 2004 年版、40 集。先试魔都，遇到播放错误再换 IK。

如果首页只有旧的三个站点，可试 [同一份配置的刷新地址](https://raw.githubusercontent.com/voribot/MyTV/main/config.json?v=tv3)，保存后退出并重开 TVBox。GitHub 只托管配置，电视需要自行连接各片库和视频服务器。

## 片库与搜索

七个入口对应六个片库，都启用了普通搜索和快速搜索。原来三个站点的标识、默认首页顺序和直播清单保持不变。搜索范围由客户端和各片库决定。

| 站点 | 用途和实测情况 |
| --- | --- |
| 量子影视 V2 | 原来的默认站点 |
| 魔都影视 | 从欧歌配置提取。上述剧集的 40 份播放清单均已读取，抽查了第 1、6、10、20、30、40 集开头和中段的视频分片头 |
| IK 影视 | 来自小盒子 4K 和柠檬。上述剧集的第 1、20、40 集均读到了视频分片头 |
| 非凡影视 V2 | 保留原有片库 |
| 虎牙影视 | 来自刘备。可搜国产剧，样本清单和分片有响应，还需电视验证解码 |
| 电影天堂 · 备用 | 来自小马。上述剧集有 40 集目录，部分播放地址在本次测试中返回 403 |
| 家庭影院 V2 | 非凡的 XML 兼容入口，供保留旧站点选择的客户端使用 |

这些检查仅反映更新时的测试网络，没有逐集完整播放。第三方目录、广告和播放地址由各站维护，可能包含不适合儿童的内容。请按授权范围使用。原演示短片仍保存在 [movies.json](./movies.json)，不参与搜索。

## 小马秒播与饭太硬

支持 [多线路格式](https://github.com/bkhq/tvbox/blob/main/docs/CONFIG.md) 的客户端可以另选 [routes.json](https://raw.githubusercontent.com/voribot/MyTV/main/routes.json)。默认项仍是 MyTV。想用其他线路时，在客户端内单独切换。

- 小马配置列出厂长、文采、原创和比特四个「秒播」站点。它们依赖上游插件，不能当作普通 JSON 片库合并搜索。
- 饭太硬使用用户提供的 .net 域名的 HTTPS 地址。当前能收到响应，未能作为普通 JSON 验证，能否加载取决于客户端。
- 这两条外部配置可能让播放器下载并运行第三方代码，也可能切换首页和直播。只有信任其维护者时才选用。本次没有执行这些插件。日常使用上面的总配置即可，它不加载第三方 JAR。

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
| [config-local.json](./config-local.json) | 支持相对路径的客户端可从同一目录读取两份直播清单 |

## 更新办法

修改对应的 M3U 并同步维护合并的 TXT。每个频道一行名称与分组，下一行放直播直链。静态片单在 `movies.json` 的 `vod_play_url` 中维护，每项按 `片名$直链` 编写，多个选集用英文 `#` 分隔。更换搜索站点时同时更新两份配置的 `sites`。仓库公开，请勿提交账号、Cookie、私人令牌或签名链接。

在电视上刷新配置并切换站点。若界面仍是旧版，请按上面的刷新步骤操作。

## 直播来源和测试说明

频道地址参考 [TVBox_live](https://github.com/Supprise0901/TVBox_live/blob/main/live.txt)、[TV1](https://github.com/xiongjian83/TV1/blob/master/output/ipv4/result.m3u)、[iptv-sources](https://github.com/best-fan/iptv-sources/blob/main/cn_all.m3u8) 等公开目录。仅收录更新时可读取 HLS 清单、视频分片有响应的地址。台名依据公开目录标注。可用性受网络、地区、播出安排和上游服务影响。这份清单手动维护，没有附带节目预告或录制内容。

补充参考 [iptv-org](https://github.com/iptv-org/iptv)、[小马](https://szyyds.cn/tv/x.json) 与 [小林](https://github.com/xiaolinshao/linshao/blob/main/1.json) 公开清单。

## 格式参考与演示来源

- [影视配置说明](https://github.com/HerbertHe/FongMi-TV/blob/fongmi/docs/CONFIG.md) · [相对路径处理](https://github.com/HerbertHe/FongMi-TV/blob/fongmi/app/src/main/java/com/fongmi/android/tv/api/Decoder.java) · [点播请求逻辑](https://github.com/HerbertHe/FongMi-TV/blob/fongmi/app/src/main/java/com/fongmi/android/tv/api/SiteApi.java)
- [GitHub 的 Raw 按钮说明](https://docs.github.com/zh/repositories/working-with-files/using-files/viewing-and-understanding-files)
- [hls.js 测试流](https://github.com/video-dev/hls.js/blob/master/demo/basic-usage.html) · [MDN 的 MP4 示例](https://developer.mozilla.org/en-US/docs/Web/HTML/Reference/Elements/video)
- [Big Buck Bunny](https://peach.blender.org/about/) © 2008 Blender Foundation / www.bigbuckbunny.org，采用 [CC BY 3.0](https://creativecommons.org/licenses/by/3.0/) 授权。模板仅引用外部测试网址，未打包视频、第三方插件或解析服务。

- [Sintel](https://durian.blender.org/) © 2010 和 [Tears of Steel](https://mango.blender.org/about/) © 2012 Blender Foundation / www.blender.org，采用 [CC BY 3.0](https://creativecommons.org/licenses/by/3.0/) 授权。链接为 THEOplayer 和 Unified Streaming 的公开演示流。
