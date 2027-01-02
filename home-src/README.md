# 家庭精选 V3

实现 [TVBox 站点接口](https://github.com/bkhq/tvbox/blob/main/docs/SPIDER.md)。全部站点共用同一套首页和分类。配置项 ext 只选择主动搜索的片库，不接受任意网络地址。

## 海报和分类

- 首页的两种海报请求仅从 seed.json 中带 section 的 59 部电影取片。六类各有一部固定首选，另外 14 个位置按上海日期轮换。所有片库都返回相同的 20 张海报。
- 经典电影、爱国电影、人物传记、国学文化、动作电影、战争电影只显示各自的精选片单。年度最新电影和人气影片使用片单中另外核过的 11 部电影，分别按片库标注年份和更新时间、点击量排序。
- 首页和全部分类不加载上游推荐，不读取旧版推荐缓存。要更新影片，在 seed.json 审核片名、分类、海报和片库编号后重新打包发布。旧版的自动加入新影片已关闭。
- 精选条目用 pick_ 前缀指向魔都，详情需与已选片目编号、名称一致。主动搜索的结果按实际站点取详情。测试覆盖各入口及 366 个日序的轮换。

## 搜索与分集

默认站点使用魔都，其他站点各自使用原片库。在默认站点输入「持戒入宋」或「持械入宋」时，组件会按正式片名向魔都与暴风并行查询，按季去重，优先返回抽查过的第六、十一和十二季。第六季优先选择 100 集分集版。暴风结果使用 bf_ 前缀，详情仍回到对应片库。官方片名可查 [红果短剧](https://hongguoduanju.com/detail?series_id=7666404568275635224)。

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
