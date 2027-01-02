# MyTV · 家庭电视订阅

将这个地址保存到 TVBox 的「设置 → 配置地址」或「点播接口」。原来的直播地址可以保留。

```text
https://raw.githubusercontent.com/voribot/MyTV/main/config.json
```

## 家庭精选 V3

默认站点是 **家庭精选 V3**。如果电视左上角还显示旧站名，请在设置里保存 [家庭精选专用订阅](https://raw.githubusercontent.com/voribot/MyTV/main/family-v3.json)，彻底退出 TVBox 后重开。若客户端的首页推荐模式用的是豆瓣热播或观看历史，请改选「站点推荐」。

首页只从已核过的 59 部电影中选取 20 张不重复的海报。前六张固定，其余按天轮换。选择任何内置站点都会看到同样的栏目和海报。旧版非凡 XML 入口已移除，非凡影视仍可搜索。

| 栏目 | 代表影片 |
| --- | --- |
| 经典电影 | 阿甘正传、肖申克的救赎、活着 |
| 爱国电影 | 我和我的祖国、万里归途、夺冠 |
| 人物传记 | 钱学森、梅兰芳、黄大年 |
| 国学文化 | 孔子、大唐玄奘、茶馆 |
| 动作电影 | 红海行动、叶问、精武英雄 |
| 战争电影 | 志愿军：雄兵出击、上甘岭、高山下的花环 |

「年度最新电影」和「人气影片」使用另外核过的片单，按年份、片库更新时间或点击量排序。两个栏目都随仓库更新。首页和各分类不会自动加入片库新推送的影片，也不读取旧版推荐缓存。主动搜索仍能找到剧集，搜索结果不会被加到首页推荐。

各站点都使用本仓库的 [Android 组件和源码](./home-src/)，需要支持 TVBox 站点插件的客户端。主配置加载一个共用组件。若客户端只支持站点单独指定组件，可用 [兼容配置](https://raw.githubusercontent.com/voribot/MyTV/main/classic.json)。直播清单保持原样。

## 找一部剧

**持械入宋** 在「家庭精选 V3」或勾选该站点的全站搜索中，输入「持戒入宋」也能查到。组件同时查询魔都和暴风，按季合并。抽查通过的有暴风第六季的第 1、50、100 集，以及魔都第十一、十二季的合集。测试仅检查视频清单和分片头，早期季有连接异常。也可从 [红果短剧的剧目页](https://hongguoduanju.com/detail?series_id=7666404568275635224) 查看。主动搜索的剧集不会进入精选海报。

**大明王朝1449** 在搜索页选择「全部站点」或勾选「魔都影视」和「IK 影视」。只在某个站点内搜索时，先切换到对应站点。输入 **大明王朝1449**，选 2004 年版、40 集。先试魔都，遇到播放错误再换 IK。

## 片库与搜索

家庭精选默认使用魔都影视查询影片详情，下面七个片库仍可单独搜索或在全站搜索里勾选。搜索范围由客户端和各片库决定。

| 站点 | 用途和实测情况 |
| --- | --- |
| 暴风影视 | 可搜索电影和剧集，含《持械入宋》第六季 100 集分集版 |
| 量子影视 V2 | 原来的默认站点 |
| 魔都影视 | 从欧歌配置提取。上述剧集的 40 份播放清单均已读取，抽查了第 1、6、10、20、30、40 集开头和中段的视频分片头 |
| IK 影视 | 来自小盒子 4K 和柠檬。上述剧集的第 1、20、40 集均读到了视频分片头 |
| 非凡影视 V2 | 保留原有片库 |
| 虎牙影视 | 来自刘备。可搜国产剧，样本清单和分片有响应，还需电视验证解码 |
| 电影天堂 · 备用 | 来自小马。上述剧集有 40 集目录，部分播放地址在本次测试中返回 403 |

这些检查仅反映更新时的测试网络，没有逐集完整播放。第三方目录、广告和播放地址由各站维护，可能包含不适合儿童的内容。请按授权范围使用。原演示短片仍保存在 [movies.json](./movies.json)，不参与搜索。

## 小马秒播与饭太硬

支持 [多线路格式](https://github.com/bkhq/tvbox/blob/main/docs/CONFIG.md) 的客户端可以另选 [routes.json](https://raw.githubusercontent.com/voribot/MyTV/main/routes.json)。默认项仍是 MyTV。想用其他线路时，在客户端内单独切换。

- 小马配置列出厂长、文采、原创和比特四个「秒播」站点。它们依赖上游插件，不能当作普通 JSON 片库合并搜索。
- 饭太硬使用用户提供的 .net 域名的 HTTPS 地址。当前能收到响应，未能作为普通 JSON 验证，能否加载取决于客户端。
- 这两条外部配置可能让播放器下载并运行第三方代码，也可能切换首页和直播。只有信任其维护者时才选用。本次没有执行这些插件。日常使用上面的总配置即可，家庭精选只加载本仓库的组件。外部线路的海报由各自的维护者决定。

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
| [config-local.json](./config-local.json) | 支持相对路径的客户端可从同一目录读取首页组件和两份直播清单 |

## 更新办法

修改对应的 M3U 并同步维护合并的 TXT。每个频道一行名称与分组，下一行放直播直链。静态片单在 `movies.json` 的 `vod_play_url` 中维护，每项按 `片名$直链` 编写，多个选集用英文 `#` 分隔。更换搜索站点时同步修改组件的片库映射及配置中的 `sites`。主配置与 `family-v3.json` 保持一致，同时更新相对路径版 `config-local.json` 和单站组件版 `classic.json`。仓库公开，请勿提交账号、Cookie、私人令牌或签名链接。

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
