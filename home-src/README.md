# 电影首页

这是 MyTV 的 [TVBox 站点接口](https://github.com/bkhq/tvbox/blob/main/docs/SPIDER.md) 实现，仅「电影首页」使用。源代码、初次启动时的片单和测试在此目录。电视需支持 type 3 站点和站点单独指定的 jar。

## 选片与刷新

- 「电影首页」的海报仅来自 seed.json 中标有 section 的 59 条精选电影。六个题材各有一个固定首选，其余 14 个位置按上海日期轮换。网络返回的内容不会直接出现在首屏。
- 经典电影、爱国电影、人物传记、国学文化、动作电影、战争电影可以按题材单独打开。调整固定首选时，修改同一组中的第一条记录。
- 年度最新电影按年份和片库更新时间倒序，人气影片按近期样本中的 vod_hits 排序。只纳入今年或上一年且包含目标题材的影片。按片名、类别、标签、备注、别名和简介过滤灵异、恐怖、惊悚等内容。排除 AI 漫剧、短剧、预告和解说。
- 进入首页时检查两个动态栏目的本地缓存，过期后后台更新，成功更新后保留 3 小时。旧版缓存不会进入新版。首次打开或网络慢时可浏览内置片目，播放需要网络。

## 搜索与分集

平时使用魔都影视搜索。输入「持戒入宋」或「持械入宋」时，组件会按正式片名向魔都与暴风并行查询，按季去重，优先返回抽查过的第六、十一和十二季。第六季优先选择 100 集分集版。暴风结果使用 bf_ 前缀，详情仍回到对应片库。官方片名可查 [红果短剧](https://hongguoduanju.com/detail?series_id=7666404568275635224)。

seasons.json 仅保留这三季的片库编号、名称、海报、年份、集数与来源，便于片库查询超时时显示「缓存目录」。片库本身不可访问时，缓存目录不能替代在线播放。早期季的部分播放服务器未通过连通测试，会显示「连接异常」。可用性取决于电视网络和上游片库。

仓库不存放视频和私密凭据。stubs 仅供编译，运行时由 Android 和 TVBox 提供对应类。

## 本地构建

在本目录准备 Python 3 和 Java 17。若 java 不在 PATH 中，可设置 TV_JAVA 为可执行文件路径。把以下依赖保存到当前目录，不要提交。

| 文件 | 来源 |
| --- | --- |
| ecj.jar | [Eclipse ECJ 3.37.0](https://repo.maven.apache.org/maven2/org/eclipse/jdt/ecj/3.37.0/ecj-3.37.0.jar) |
| android-json.jar | [Android JSON 0.0.20131108.vaadin1](https://repo.maven.apache.org/maven2/com/vaadin/external/google/android-json/0.0.20131108.vaadin1/android-json-0.0.20131108.vaadin1.jar) |
| d8.jar | [Android R8 8.3.37](https://dl.google.com/dl/android/maven2/com/android/tools/r8/8.3.37/r8-8.3.37.jar) |

在干净目录中运行 `python build.py`，脚本会编译、离线测试并生成 `build/film.jar`。此文件应当只含 classes.dex。发布时取 SHA-256 前 8 位作为文件名的一部分，并同步修改两份配置中的文件名和 MD5。先验证原始文件下载的 SHA-256，再更新入口。
