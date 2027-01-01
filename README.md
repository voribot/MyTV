# MyTV · 家庭电视订阅

在 TVBox 中配置一次，日后在本仓库维护频道和片单。直播清单收录 **17 个央视频道和 36 个卫视频道**。点播页收录《大雄兔》《辛特尔》《钢铁之泪》三部开放授权短片，另有一条 MP4 测试片段。

## 电视上填这个地址

```text
https://raw.githubusercontent.com/voribot/MyTV/main/config.json
```

1. 先记下电视上原来的地址。如果已有独立的直播源，它可能优先于综合配置。
2. 在 TVBox 的「设置 → 配置地址」或「点播接口」中填上面的地址，保存并刷新。
3. 进入「直播 → 家庭直播」，打开频道列表后选择「央视」或「各地卫视」。进入「家庭影院 → 我的片单 → 选集」切换影片。
4. 如果应用要求单独填写直播接口，再填下面的地址。不同版本的菜单名称和接口支持程度可能不同。

```text
https://raw.githubusercontent.com/voribot/MyTV/main/live.m3u
```

部分旧版客户端只识别 TXT 格式。若 M3U 频道列表空白，可在直播接口中试用以下地址。

```text
https://raw.githubusercontent.com/voribot/MyTV/main/live.txt
```

如果将本仓库复制到其他平台，支持相对路径的客户端可使用同一目录中的 `config-local.json`。它会从当前平台读取相邻的 `live.m3u` 和 `movies.json`。

## 在这里更新

| 文件 | 用途 | 编辑入口 |
| --- | --- | --- |
| [live.m3u](./live.m3u) | 直播分组、台名和播放地址 | [修改频道](https://github.com/voribot/MyTV/edit/main/live.m3u) |
| [live.txt](./live.txt) | TXT 兼容清单，修改直播时请同步维护 | [修改 TXT](https://github.com/voribot/MyTV/edit/main/live.txt) |
| [movies.json](./movies.json) | 我的片单，每部影片对应一个选集 | [修改片单](https://github.com/voribot/MyTV/edit/main/movies.json) |
| [config.json](./config.json) | 总配置，日常无需修改 | [修改接口](https://github.com/voribot/MyTV/edit/main/config.json) |

**本仓库公开，任何人都能查看文件和提交历史。** 只添加有权公开分享的链接。不要写入账号、密码、Cookie、令牌、私人视频或带私人签名的播放地址。

### 直播

在 GitHub 打开 `live.m3u`，点铅笔编辑，保留第一行 `#EXTM3U`。每个频道占两行。第一行写分组和台名，第二行放有权使用且允许公开的播放直链。下方的 example.org 是格式占位符，需替换。

```m3u
#EXTM3U
#EXTINF:-1 group-title="本地频道",频道一
https://media.example.org/one/index.m3u8
#EXTINF:-1 group-title="本地频道",频道二
https://media.example.org/two/index.m3u8
```

有现成 M3U 清单时可以直接用其内容覆盖 `live.m3u`。单个频道的 HLS 分片列表请用上面的两行格式引用其网址。

### 点播

打开「家庭影院 → 我的片单 → 选集」。当前配置不使用第三方 JAR，不提供全网电影搜索。

把 `movies.json` 中的 `vod_play_url` 改成下面的格式，保留英文双引号。每一部写成 `片名$播放直链`，两部之间用英文 `#` 分隔。整串放在同一行，片名中避开 `$` 和 `#`，地址中不要包含未编码的 `#`。换掉示例影片后也可以修改 `vod_content` 中的简介。

```text
影片一$https://media.example.org/one.mp4#影片二$https://media.example.org/two.m3u8
```

静态文件把所有影片放在同一个合集里，使用“选集”来挑电影。保持 `list` 里只有一个合集。GitHub 静态文件对不同影片 ID 返回相同内容，多加几张电影卡片可能始终打开第一部。若已有自建或获授权的兼容 MacCMS JSON 点播接口，可把 `config.json` 里该站点的 `api` 改成接口完整地址，保留 `type: 1`。接口支持搜索时将 `searchable` 和 `quickSearch` 设为 1。视频平台的普通网页链接通常不能直接播。

### 让电视读到更新

提交修改，等缓存刷新，再在电视端刷新配置或重新进入直播、点播页面。仍看不到时，退出并重新打开应用。无需每次改电视里的地址。先在手机检查对应的 Raw 文件有没有更新，再判断是 GitHub 缓存、应用缓存还是源本身的问题。

## 如果只有一边能用

- **列表空白**。用与电视同一 Wi-Fi 下的手机打开 [总配置](https://raw.githubusercontent.com/voribot/MyTV/main/config.json)、[直播清单](https://raw.githubusercontent.com/voribot/MyTV/main/live.m3u) 和 [电影清单](https://raw.githubusercontent.com/voribot/MyTV/main/movies.json)。若均能读取，检查应用是否支持含 `lives` 的配置与 `type` 为 1 的 JSON 点播接口。
- **有频道、播放黑屏**。先试示例，再检查自己的直链是否过期、需要登录或只能在指定网络内播放。播放受电视解码能力和网络影响。
- **家庭网络无法访问 Raw**。可以把三个文件一起放到电视可访问的家庭服务器上，将 `config.json` 中的两条完整网址改为新的位置，再更换电视上的总配置地址。

## 直播来源和测试说明

频道地址参考 [TVBox_live](https://github.com/Supprise0901/TVBox_live/blob/main/live.txt)、[TV1](https://github.com/xiongjian83/TV1/blob/master/output/ipv4/result.m3u)、[iptv-sources](https://github.com/best-fan/iptv-sources/blob/main/cn_all.m3u8) 等公开目录。仅收录更新时可读取 HLS 清单、视频分片有响应的地址。台名依据公开目录标注。可用性受网络、地区、播出安排和上游服务影响。这份清单手动维护，没有附带节目预告或录制内容。

## 格式参考与演示来源

- [影视配置说明](https://github.com/HerbertHe/FongMi-TV/blob/fongmi/docs/CONFIG.md) · [相对路径处理](https://github.com/HerbertHe/FongMi-TV/blob/fongmi/app/src/main/java/com/fongmi/android/tv/api/Decoder.java) · [点播请求逻辑](https://github.com/HerbertHe/FongMi-TV/blob/fongmi/app/src/main/java/com/fongmi/android/tv/api/SiteApi.java)
- [GitHub 的 Raw 按钮说明](https://docs.github.com/zh/repositories/working-with-files/using-files/viewing-and-understanding-files)
- [hls.js 测试流](https://github.com/video-dev/hls.js/blob/master/demo/basic-usage.html) · [MDN 的 MP4 示例](https://developer.mozilla.org/en-US/docs/Web/HTML/Reference/Elements/video)
- [Big Buck Bunny](https://peach.blender.org/about/) © 2008 Blender Foundation / www.bigbuckbunny.org，采用 [CC BY 3.0](https://creativecommons.org/licenses/by/3.0/) 授权。模板仅引用外部测试网址，未打包视频、第三方插件或解析服务。

- [Sintel](https://durian.blender.org/) © 2010 和 [Tears of Steel](https://mango.blender.org/about/) © 2012 Blender Foundation / www.blender.org，采用 [CC BY 3.0](https://creativecommons.org/licenses/by/3.0/) 授权。链接为 THEOplayer 和 Unified Streaming 的公开演示流。
