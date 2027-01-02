# 电影首页

这是 MyTV 的 [TVBox 站点接口](https://github.com/bkhq/tvbox/blob/main/docs/SPIDER.md) 实现，仅「电影首页」使用。源代码、初次启动时的片单和测试在此目录。电视需支持 type 3 站点和站点单独指定的 jar。

## 选片与刷新

- 首屏共 20 张海报，先放 10 部新片，再放 10 部人气影片。按片名和年份去重。
- 年度最新电影按片库标注年份、入库更新时间倒序，优先今年，并可展示上一年影片。时间取自片库，不代表院线上映时间。
- 人气影片按近期样本的 vod_hits 从高到低排序。仅使用魔都影视片库的点击量，不代表全网热度。
- 只收录 14 类电影，排除漫剧、短剧、预告、解说等。用户主动搜索时仍可查剧集。点击海报后再向片库请求详情和播放地址。
- 首次打开使用 seed.json 的片目。进入首页或分类时若缓存已过期，后台请求本年和各电影分类第一页，最多同时处理 3 个请求。更新成功后新片单会在下次加载时显示，应用缓存中保存 3 小时。没有定时服务。网络慢时仍能浏览上次的片单，播放需要网络。
- 仓库不存放视频或私密凭据。stubs 仅供编译，运行时由 Android 和 TVBox 提供对应类。

## 本地构建

在本目录准备 Python 3 和 Java 17。若 java 不在 PATH 中，可设置 TV_JAVA 为可执行文件路径。把以下依赖保存到当前目录，不要提交。

| 文件 | 来源 |
| --- | --- |
| ecj.jar | [Eclipse ECJ 3.37.0](https://repo.maven.apache.org/maven2/org/eclipse/jdt/ecj/3.37.0/ecj-3.37.0.jar) |
| android-json.jar | [Android JSON 0.0.20131108.vaadin1](https://repo.maven.apache.org/maven2/com/vaadin/external/google/android-json/0.0.20131108.vaadin1/android-json-0.0.20131108.vaadin1.jar) |
| d8.jar | [Android R8 8.3.37](https://dl.google.com/dl/android/maven2/com/android/tools/r8/8.3.37/r8-8.3.37.jar) |

在干净目录中运行 `python build.py`，脚本会编译、离线测试并生成 `build/film.jar`。此文件应当只含 classes.dex。发布时取 SHA-256 前 8 位作为文件名的一部分，并同步修改两份配置中的文件名和 MD5。先验证原始文件下载的 SHA-256，再更新入口。
